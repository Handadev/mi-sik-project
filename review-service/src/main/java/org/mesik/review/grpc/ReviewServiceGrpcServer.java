package org.mesik.review.grpc;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.common.grpc.*;
import org.mesik.review.domain.Review;
import org.mesik.review.domain.enums.ReportStatus;
import org.mesik.review.domain.enums.ReviewStatus;
import org.mesik.review.repository.ReportRepository;
import org.mesik.review.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceGrpcServer extends ReactorReviewServiceGrpc.ReviewServiceImplBase {

    private final ReviewRepository reviewRepository;
    private final ReportRepository reportRepository;

    @Override
    public Mono<ReviewStatsResponse> getReviewStatsByRestaurant(Mono<RestaurantReviewRequest> request) {
        return request.flatMap(req -> {
            String restaurantId = req.getRestaurantId();

            Mono<Long> countMono = reviewRepository.countByRestaurantIdAndStatus(restaurantId, ReviewStatus.ACTIVE);
            Mono<Double> avgMono = reviewRepository.calculateAverageRatingByRestaurantId(restaurantId, ReviewStatus.ACTIVE)
                    .defaultIfEmpty(0.0);
            Mono<Map<Integer, Long>> distributionMono = reviewRepository.getRatingDistribution(restaurantId, ReviewStatus.ACTIVE);

            return Mono.zip(countMono, avgMono, distributionMono)
                    .map(tuple -> {
                        long totalCount = tuple.getT1();
                        double avgRating = tuple.getT2();
                        Map<Integer, Long> distribution = tuple.getT3();

                        return ReviewStatsResponse.newBuilder()
                                .setRestaurantId(restaurantId)
                                .setTotalCount(totalCount)
                                .setAverageRating(avgRating)
                                .setRating1Count(distribution.getOrDefault(1, 0L).intValue())
                                .setRating2Count(distribution.getOrDefault(2, 0L).intValue())
                                .setRating3Count(distribution.getOrDefault(3, 0L).intValue())
                                .setRating4Count(distribution.getOrDefault(4, 0L).intValue())
                                .setRating5Count(distribution.getOrDefault(5, 0L).intValue())
                                .build();
                    })
                    .onErrorResume(e -> {
                        log.error("리뷰 통계 조회 실패: restaurantId={}", restaurantId, e);
                        return Mono.just(ReviewStatsResponse.newBuilder()
                                .setRestaurantId(restaurantId)
                                .build());
                    });
        });
    }

    @Override
    public Mono<ReviewCountResponse> getReviewCountByUser(Mono<UserReviewRequest> request) {
        return request.flatMap(req ->
                reviewRepository.countByUserId(req.getUserId())
                        .map(count -> ReviewCountResponse.newBuilder()
                                .setCount(count)
                                .build())
                        .defaultIfEmpty(ReviewCountResponse.newBuilder().setCount(0).build())
                        .onErrorResume(e -> {
                            log.error("사용자 리뷰 수 조회 실패: userId={}", req.getUserId(), e);
                            return Mono.just(ReviewCountResponse.newBuilder().setCount(0).build());
                        })
        );
    }

    @Override
    public Mono<ReviewCountResponse> getReviewCountByRestaurant(Mono<RestaurantReviewRequest> request) {
        return request.flatMap(req ->
                reviewRepository.countByRestaurantId(req.getRestaurantId())
                        .map(count -> ReviewCountResponse.newBuilder()
                                .setCount(count)
                                .build())
                        .defaultIfEmpty(ReviewCountResponse.newBuilder().setCount(0).build())
                        .onErrorResume(e -> {
                            log.error("레스토랑 리뷰 수 조회 실패: restaurantId={}", req.getRestaurantId(), e);
                            return Mono.just(ReviewCountResponse.newBuilder().setCount(0).build());
                        })
        );
    }

    @Override
    public Mono<RecentReviewsResponse> getRecentReviews(Mono<RecentReviewsRequest> request) {
        return request.flatMap(req -> {
            int limit = req.getLimit() > 0 ? req.getLimit() : 10;

            return reviewRepository.findTopByStatusOrderByCreatedAtDesc(ReviewStatus.ACTIVE, limit)
                    .map(this::toReviewSummary)
                    .collectList()
                    .map(reviews -> RecentReviewsResponse.newBuilder()
                            .addAllReviews(reviews)
                            .build())
                    .onErrorResume(e -> {
                        log.error("최근 리뷰 조회 실패", e);
                        return Mono.just(RecentReviewsResponse.newBuilder().build());
                    });
        });
    }

    @Override
    public Mono<ReportStatsResponse> getReportStats(Mono<EmptyRequest> request) {
        return request.flatMap(req -> {
            Mono<Long> pendingMono = reportRepository.countByStatus(ReportStatus.PENDING);
            Mono<Long> resolvedMono = reportRepository.countByStatus(ReportStatus.RESOLVED);
            Mono<Long> dismissedMono = reportRepository.countByStatus(ReportStatus.DISMISSED);
            Mono<Long> totalMono = reportRepository.count();

            return Mono.zip(pendingMono, resolvedMono, dismissedMono, totalMono)
                    .map(tuple -> ReportStatsResponse.newBuilder()
                            .setPendingCount(tuple.getT1())
                            .setResolvedCount(tuple.getT2())
                            .setDismissedCount(tuple.getT3())
                            .setTotalCount(tuple.getT4())
                            .build())
                    .onErrorResume(e -> {
                        log.error("신고 통계 조회 실패", e);
                        return Mono.just(ReportStatsResponse.newBuilder().build());
                    });
        });
    }

    @Override
    public Mono<OverallReviewStatsResponse> getOverallReviewStats(Mono<EmptyRequest> request) {
        return request.flatMap(req -> {
            Mono<Long> countMono = reviewRepository.countByStatus(ReviewStatus.ACTIVE);
            Mono<Double> avgMono = reviewRepository.calculateOverallAverageRating(ReviewStatus.ACTIVE)
                    .defaultIfEmpty(0.0);
            Mono<Map<Integer, Long>> distMono = reviewRepository.getOverallRatingDistribution(ReviewStatus.ACTIVE)
                    .collectMap(ReviewRepository.RatingCount::rating, ReviewRepository.RatingCount::count);

            return Mono.zip(countMono, avgMono, distMono)
                    .map(tuple -> OverallReviewStatsResponse.newBuilder()
                            .setTotalCount(tuple.getT1())
                            .setAverageRating(Math.round(tuple.getT2() * 100) / 100.0)
                            .setRating1Count(tuple.getT3().getOrDefault(1, 0L).intValue())
                            .setRating2Count(tuple.getT3().getOrDefault(2, 0L).intValue())
                            .setRating3Count(tuple.getT3().getOrDefault(3, 0L).intValue())
                            .setRating4Count(tuple.getT3().getOrDefault(4, 0L).intValue())
                            .setRating5Count(tuple.getT3().getOrDefault(5, 0L).intValue())
                            .build())
                    .onErrorResume(e -> {
                        log.error("전체 리뷰 통계 조회 실패", e);
                        return Mono.just(OverallReviewStatsResponse.newBuilder().build());
                    });
        });
    }

    @Override
    public Mono<DateRangeCountResponse> getReviewCountByDateRange(Mono<DateRangeCountRequest> request) {
        return request.flatMap(req -> {
            LocalDate startDate = LocalDate.parse(req.getStartDate());
            LocalDate endDate = LocalDate.parse(req.getEndDate());
            String interval = req.getInterval();

            String format = switch (interval) {
                case "WEEK" -> "%Y-W%v";
                case "MONTH" -> "%Y-%m";
                default -> "%Y-%m-%d";
            };

            return reviewRepository.countByDateRange(
                            startDate.atStartOfDay(),
                            endDate.plusDays(1).atStartOfDay(),
                            format)
                    .collectList()
                    .map(results -> {
                        long totalCount = 0;
                        List<DateCount> counts = new ArrayList<>();
                        for (ReviewRepository.DateLabelCount r : results) {
                            totalCount += r.cnt();
                            counts.add(DateCount.newBuilder()
                                    .setDate(r.dateLabel())
                                    .setCount(r.cnt())
                                    .build());
                        }
                        return DateRangeCountResponse.newBuilder()
                                .addAllCounts(counts)
                                .setTotalCount(totalCount)
                                .build();
                    })
                    .onErrorResume(e -> {
                        log.error("기간별 리뷰 수 조회 실패", e);
                        return Mono.just(DateRangeCountResponse.newBuilder().build());
                    });
        });
    }

    @Override
    public Mono<ListReviewsResponse> listReviews(Mono<ListReviewsRequest> request) {
        return request.flatMap(req -> {
            int page = req.hasPage() ? req.getPage().getPage() : 0;
            int size = req.hasPage() ? req.getPage().getSize() : 20;
            String statusFilter = req.getStatusFilter();

            Mono<List<Review>> reviewsMono;
            Mono<Long> countMono;

            if (statusFilter != null && !statusFilter.isEmpty()) {
                try {
                    ReviewStatus status = ReviewStatus.valueOf(statusFilter);
                    reviewsMono = reviewRepository.findByStatus(status)
                            .skip((long) page * size)
                            .take(size)
                            .collectList();
                    countMono = reviewRepository.countByStatus(status);
                } catch (IllegalArgumentException e) {
                    reviewsMono = Mono.just(List.of());
                    countMono = Mono.just(0L);
                }
            } else {
                reviewsMono = reviewRepository.findAll()
                        .skip((long) page * size)
                        .take(size)
                        .collectList();
                countMono = reviewRepository.count();
            }

            return Mono.zip(reviewsMono, countMono)
                    .map(tuple -> {
                        List<Review> reviews = tuple.getT1();
                        long totalElements = tuple.getT2();
                        int totalPages = (int) Math.ceil((double) totalElements / size);

                        return ListReviewsResponse.newBuilder()
                                .addAllReviews(reviews.stream()
                                        .map(this::toReviewSummary)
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
                        log.error("리뷰 목록 조회 실패", e);
                        return Mono.just(ListReviewsResponse.newBuilder().build());
                    });
        });
    }

    @Override
    public Mono<ReviewDetailResponse> getReviewById(Mono<ReviewIdRequest> request) {
        return request.flatMap(req ->
                reviewRepository.findById(req.getReviewId())
                        .map(this::toReviewDetailResponse)
                        .defaultIfEmpty(ReviewDetailResponse.newBuilder().setId(0).build())
                        .onErrorResume(e -> {
                            log.error("리뷰 상세 조회 실패: reviewId={}", req.getReviewId(), e);
                            return Mono.just(ReviewDetailResponse.newBuilder().setId(0).build());
                        })
        );
    }

    @Override
    public Mono<UpdateReviewStatusResponse> updateReviewStatus(Mono<UpdateReviewStatusRequest> request) {
        return request.flatMap(req ->
                reviewRepository.findById(req.getReviewId())
                        .flatMap(review -> {
                            ReviewStatus newStatus;
                            try {
                                newStatus = ReviewStatus.valueOf(req.getStatus());
                            } catch (IllegalArgumentException e) {
                                return Mono.just(UpdateReviewStatusResponse.newBuilder()
                                        .setSuccess(false)
                                        .setMessage("유효하지 않은 상태 값입니다: " + req.getStatus())
                                        .build());
                            }

                            Review updatedReview = Review.builder()
                                    .id(review.getId())
                                    .userId(review.getUserId())
                                    .restaurantId(review.getRestaurantId())
                                    .rating(review.getRating())
                                    .content(review.getContent())
                                    .visitDate(review.getVisitDate())
                                    .likeCount(review.getLikeCount())
                                    .status(newStatus)
                                    .createdAt(review.getCreatedAt())
                                    .updatedAt(LocalDateTime.now())
                                    .build();

                            return reviewRepository.save(updatedReview)
                                    .map(saved -> UpdateReviewStatusResponse.newBuilder()
                                            .setSuccess(true)
                                            .setMessage("리뷰 상태가 변경되었습니다")
                                            .setReview(toReviewSummary(saved))
                                            .build());
                        })
                        .defaultIfEmpty(UpdateReviewStatusResponse.newBuilder()
                                .setSuccess(false)
                                .setMessage("리뷰를 찾을 수 없습니다: " + req.getReviewId())
                                .build())
                        .onErrorResume(e -> {
                            log.error("리뷰 상태 변경 실패: reviewId={}", req.getReviewId(), e);
                            return Mono.just(UpdateReviewStatusResponse.newBuilder()
                                    .setSuccess(false)
                                    .setMessage("상태 변경 중 오류가 발생했습니다: " + e.getMessage())
                                    .build());
                        })
        );
    }

    private ReviewSummary toReviewSummary(Review review) {
        ReviewSummary.Builder builder = ReviewSummary.newBuilder()
                .setId(review.getId())
                .setUserId(review.getUserId())
                .setRestaurantId(review.getRestaurantId() != null ? review.getRestaurantId() : "")
                .setRating(review.getRating() != null ? review.getRating() : 0)
                .setContentPreview(truncateContent(review.getContent(), 100))
                .setLikeCount(review.getLikeCount() != null ? review.getLikeCount() : 0)
                .setStatus(review.getStatus() != null ? review.getStatus().name() : "");

        if (review.getCreatedAt() != null) {
            builder.setCreatedAt(toTimestamp(review.getCreatedAt()));
        }

        return builder.build();
    }

    private ReviewDetailResponse toReviewDetailResponse(Review review) {
        ReviewDetailResponse.Builder builder = ReviewDetailResponse.newBuilder()
                .setId(review.getId())
                .setUserId(review.getUserId())
                .setRestaurantId(review.getRestaurantId() != null ? review.getRestaurantId() : "")
                .setRating(review.getRating() != null ? review.getRating() : 0)
                .setContent(review.getContent() != null ? review.getContent() : "")
                .setLikeCount(review.getLikeCount() != null ? review.getLikeCount() : 0)
                .setStatus(review.getStatus() != null ? review.getStatus().name() : "");

        if (review.getCreatedAt() != null) {
            builder.setCreatedAt(toTimestamp(review.getCreatedAt()));
        }
        if (review.getUpdatedAt() != null) {
            builder.setUpdatedAt(toTimestamp(review.getUpdatedAt()));
        }

        return builder.build();
    }

    private String truncateContent(String content, int maxLength) {
        if (content == null) {
            return "";
        }
        if (content.length() <= maxLength) {
            return content;
        }
        return content.substring(0, maxLength) + "...";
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
