package org.mesik.restaurant.grpc;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.common.grpc.PageInfo;
import org.mesik.common.grpc.Timestamp;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.domain.document.Score;
import org.mesik.restaurant.domain.enums.Province;
import org.mesik.restaurant.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RestaurantServiceGrpcServer extends ReactorRestaurantServiceGrpc.RestaurantServiceImplBase {

    private final RestaurantRepository restaurantRepository;

    @Override
    public Mono<RestaurantResponse> getRestaurantById(Mono<RestaurantIdRequest> request) {
        return request.flatMap(req ->
                restaurantRepository.findById(req.getRestaurantId())
                        .map(this::toRestaurantResponse)
                        .defaultIfEmpty(RestaurantResponse.newBuilder().setId("").build())
                        .onErrorResume(e -> {
                            log.error("레스토랑 조회 실패: restaurantId={}", req.getRestaurantId(), e);
                            return Mono.just(RestaurantResponse.newBuilder().setId("").build());
                        })
        );
    }

    @Override
    public Mono<RestaurantsResponse> getRestaurantsByIds(Mono<RestaurantIdsRequest> request) {
        return request.flatMap(req -> {
            List<String> ids = req.getRestaurantIdsList();
            return restaurantRepository.findAllById(ids)
                    .map(this::toRestaurantResponse)
                    .collectList()
                    .map(restaurants -> RestaurantsResponse.newBuilder()
                            .addAllRestaurants(restaurants)
                            .build())
                    .onErrorResume(e -> {
                        log.error("복수 레스토랑 조회 실패: ids={}", ids, e);
                        return Mono.just(RestaurantsResponse.newBuilder().build());
                    });
        });
    }

    @Override
    public Mono<ExistsRestaurantResponse> existsRestaurant(Mono<RestaurantIdRequest> request) {
        return request.flatMap(req ->
                restaurantRepository.existsById(req.getRestaurantId())
                        .map(exists -> ExistsRestaurantResponse.newBuilder()
                                .setExists(exists)
                                .build())
                        .onErrorResume(e -> {
                            log.error("레스토랑 존재 확인 실패: restaurantId={}", req.getRestaurantId(), e);
                            return Mono.just(ExistsRestaurantResponse.newBuilder()
                                    .setExists(false)
                                    .build());
                        })
        );
    }

    @Override
    public Mono<RestaurantStatsResponse> getRestaurantStats(Mono<RestaurantIdRequest> request) {
        return request.flatMap(req ->
                restaurantRepository.findById(req.getRestaurantId())
                        .map(restaurant -> RestaurantStatsResponse.newBuilder()
                                .setRestaurantId(restaurant.getId())
                                .setReviewCount(restaurant.getReviewCount() != null ? restaurant.getReviewCount() : 0)
                                .setAverageRating(restaurant.getAvgRating() != null ? restaurant.getAvgRating() : 0.0)
                                .setFavoriteCount(0) // TODO: 즐겨찾기 서비스 연동 필요
                                .build())
                        .defaultIfEmpty(RestaurantStatsResponse.newBuilder()
                                .setRestaurantId(req.getRestaurantId())
                                .setReviewCount(0)
                                .setAverageRating(0.0)
                                .setFavoriteCount(0)
                                .build())
                        .onErrorResume(e -> {
                            log.error("레스토랑 통계 조회 실패: restaurantId={}", req.getRestaurantId(), e);
                            return Mono.just(RestaurantStatsResponse.newBuilder()
                                    .setRestaurantId(req.getRestaurantId())
                                    .build());
                        })
        );
    }

    @Override
    public Mono<ProvinceCountResponse> getRestaurantCountByProvince(Mono<EmptyRequest> request) {
        return request.flatMap(req ->
                restaurantRepository.findAll()
                        .collectList()
                        .map(restaurants -> {
                            Map<Province, Long> countByProvince = restaurants.stream()
                                    .filter(r -> r.getProvince() != null)
                                    .collect(Collectors.groupingBy(
                                            Restaurant::getProvince,
                                            Collectors.counting()
                                    ));

                            List<ProvinceCount> provinceCounts = countByProvince.entrySet().stream()
                                    .map(entry -> ProvinceCount.newBuilder()
                                            .setProvince(entry.getKey().name())
                                            .setCount(entry.getValue())
                                            .build())
                                    .toList();

                            return ProvinceCountResponse.newBuilder()
                                    .addAllProvinceCounts(provinceCounts)
                                    .setTotalCount(restaurants.size())
                                    .build();
                        })
                        .onErrorResume(e -> {
                            log.error("지역별 레스토랑 수 조회 실패", e);
                            return Mono.just(ProvinceCountResponse.newBuilder().build());
                        })
        );
    }

    @Override
    public Mono<ListRestaurantsResponse> listRestaurants(Mono<ListRestaurantsRequest> request) {
        return request.flatMap(req -> {
            int page = req.hasPage() ? req.getPage().getPage() : 0;
            int size = req.hasPage() ? req.getPage().getSize() : 20;
            String provinceFilter = req.getProvinceFilter();

            Mono<List<Restaurant>> restaurantsMono;
            Mono<Long> countMono;

            if (provinceFilter != null && !provinceFilter.isEmpty()) {
                try {
                    Province province = Province.valueOf(provinceFilter);
                    restaurantsMono = restaurantRepository.findByProvince(province)
                            .skip((long) page * size)
                            .take(size)
                            .collectList();
                    countMono = restaurantRepository.findByProvince(province).count();
                } catch (IllegalArgumentException e) {
                    restaurantsMono = Mono.just(List.of());
                    countMono = Mono.just(0L);
                }
            } else {
                restaurantsMono = restaurantRepository.findAll()
                        .skip((long) page * size)
                        .take(size)
                        .collectList();
                countMono = restaurantRepository.count();
            }

            return Mono.zip(restaurantsMono, countMono)
                    .map(tuple -> {
                        List<Restaurant> restaurants = tuple.getT1();
                        long totalElements = tuple.getT2();
                        int totalPages = (int) Math.ceil((double) totalElements / size);

                        return ListRestaurantsResponse.newBuilder()
                                .addAllRestaurants(restaurants.stream()
                                        .map(this::toRestaurantResponse)
                                        .toList())
                                .setPageInfo(PageInfo.newBuilder()
                                        .setPage(page)
                                        .setSize(size)
                                        .setTotalElements(totalElements)
                                        .setTotalPages(totalPages)
                                        .setHasNext(page < totalPages - 1)
                                        .setHasPrevious(page > 0)
                                        .build())
                                .build();
                    })
                    .onErrorResume(e -> {
                        log.error("레스토랑 목록 조회 실패", e);
                        return Mono.just(ListRestaurantsResponse.newBuilder().build());
                    });
        });
    }

    @Override
    public Mono<UpdateRestaurantStatusResponse> updateRestaurantStatus(Mono<UpdateRestaurantStatusRequest> request) {
        return request.map(req -> UpdateRestaurantStatusResponse.newBuilder()
                .setSuccess(false)
                .setMessage("레스토랑 상태 변경 기능은 아직 미구현입니다")
                .build());
    }

    private RestaurantResponse toRestaurantResponse(Restaurant restaurant) {
        RestaurantResponse.Builder builder = RestaurantResponse.newBuilder()
                .setId(restaurant.getId() != null ? restaurant.getId() : "")
                .setName(restaurant.getName() != null ? restaurant.getName() : "")
                .setAddress(restaurant.getAddress() != null ? restaurant.getAddress() : "")
                .setPhone(restaurant.getPhone() != null ? restaurant.getPhone() : "")
                .setProvince(restaurant.getProvince() != null ? restaurant.getProvince().name() : "");

        if (restaurant.getCoordinates() != null) {
            builder.setCoordinates(Coordinates.newBuilder()
                    .setLongitude(restaurant.getCoordinates().getX())
                    .setLatitude(restaurant.getCoordinates().getY())
                    .build());
        }

        if (restaurant.getFoodTypes() != null) {
            builder.addAllFoodTypes(restaurant.getFoodTypes());
        }

        if (restaurant.getScore() != null) {
            builder.setScore(toScoreInfo(restaurant.getScore()));
        }

        if (restaurant.getCreatedAt() != null) {
            builder.setCreatedAt(toTimestamp(restaurant.getCreatedAt()));
        }

        if (restaurant.getUpdatedAt() != null) {
            builder.setUpdatedAt(toTimestamp(restaurant.getUpdatedAt()));
        }

        return builder.build();
    }

    private ScoreInfo toScoreInfo(Score score) {
        ScoreInfo.Builder builder = ScoreInfo.newBuilder();

        if (score.getBlueRibbonScore() != null && score.getBlueRibbonScore().getRibbonCount() != null) {
            builder.setBlueRibbonScore(BlueRibbonScore.newBuilder()
                    .setRibbonCount(score.getBlueRibbonScore().getRibbonCount().name())
                    .build());
        }

        if (score.getSikSinScore() != null) {
            SikSinScore.Builder sikSinBuilder = SikSinScore.newBuilder();
            if (score.getSikSinScore().getSikSinCount() != null) {
                sikSinBuilder.setSikSinCount(score.getSikSinScore().getSikSinCount());
            }
            if (score.getSikSinScore().getUserScore() != null) {
                sikSinBuilder.setUserScore(score.getSikSinScore().getUserScore());
            }
            builder.setSikSinScore(sikSinBuilder.build());
        }

        if (score.getMichelinScore() != null && score.getMichelinScore().getMichelinType() != null) {
            builder.setMichelinScore(MichelinScore.newBuilder()
                    .setMichelinType(score.getMichelinScore().getMichelinType().name())
                    .setIsGreenStar(score.getMichelinScore().getIsGreenStar() != null
                            && score.getMichelinScore().getIsGreenStar())
                    .build());
        }

        return builder.build();
    }

    private Timestamp toTimestamp(LocalDateTime dateTime) {
        if (dateTime == null) {
            return Timestamp.getDefaultInstance();
        }
        long epochSecond = dateTime.toEpochSecond(ZoneOffset.UTC);
        int nanos = dateTime.getNano();
        return Timestamp.newBuilder()
                .setSeconds(epochSecond)
                .setNanos(nanos)
                .build();
    }
}
