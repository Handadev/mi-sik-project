package org.mesik.user.grpc;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.common.grpc.*;
import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.UserStatus;
import org.mesik.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceGrpcServer extends ReactorUserServiceGrpc.UserServiceImplBase {

    private final UserRepository userRepository;

    @Override
    public Mono<UserResponse> getUserById(Mono<UserIdRequest> request) {
        return request.flatMap(req ->
                userRepository.findById(req.getUserId())
                        .map(this::toUserResponse)
                        .defaultIfEmpty(UserResponse.newBuilder().setId(0).build())
                        .onErrorResume(e -> {
                            log.error("사용자 조회 실패: userId={}", req.getUserId(), e);
                            return Mono.just(UserResponse.newBuilder().setId(0).build());
                        })
        );
    }

    @Override
    public Mono<UsersResponse> getUsersByIds(Mono<UserIdsRequest> request) {
        return request.flatMap(req -> {
            List<Long> userIds = req.getUserIdsList();
            return userRepository.findAllById(userIds)
                    .map(this::toUserResponse)
                    .collectList()
                    .map(users -> UsersResponse.newBuilder()
                            .addAllUsers(users)
                            .build())
                    .onErrorResume(e -> {
                        log.error("복수 사용자 조회 실패: userIds={}", userIds, e);
                        return Mono.just(UsersResponse.newBuilder().build());
                    });
        });
    }

    @Override
    public Mono<ValidateUserResponse> validateUser(Mono<ValidateUserRequest> request) {
        return request.flatMap(req ->
                userRepository.findById(req.getUserId())
                        .map(user -> ValidateUserResponse.newBuilder()
                                .setValid(user.getStatus() == UserStatus.ACTIVE)
                                .setStatus(user.getStatus().name())
                                .build())
                        .defaultIfEmpty(ValidateUserResponse.newBuilder()
                                .setValid(false)
                                .setStatus("")
                                .build())
                        .onErrorResume(e -> {
                            log.error("사용자 검증 실패: userId={}", req.getUserId(), e);
                            return Mono.just(ValidateUserResponse.newBuilder()
                                    .setValid(false)
                                    .setStatus("")
                                    .build());
                        })
        );
    }

    @Override
    public Mono<ExistsUserResponse> existsUser(Mono<UserIdRequest> request) {
        return request.flatMap(req ->
                userRepository.existsById(req.getUserId())
                        .map(exists -> ExistsUserResponse.newBuilder()
                                .setExists(exists)
                                .build())
                        .onErrorResume(e -> {
                            log.error("사용자 존재 확인 실패: userId={}", req.getUserId(), e);
                            return Mono.just(ExistsUserResponse.newBuilder()
                                    .setExists(false)
                                    .build());
                        })
        );
    }

    @Override
    public Mono<DateRangeCountResponse> getUserCountByDateRange(Mono<DateRangeCountRequest> request) {
        return request.flatMap(req -> {
            LocalDate startDate = LocalDate.parse(req.getStartDate());
            LocalDate endDate = LocalDate.parse(req.getEndDate());
            String interval = req.getInterval();

            String format = switch (interval) {
                case "WEEK" -> "%Y-W%v";
                case "MONTH" -> "%Y-%m";
                default -> "%Y-%m-%d";
            };

            return userRepository.countByDateRange(
                            startDate.atStartOfDay(),
                            endDate.plusDays(1).atStartOfDay(),
                            format)
                    .collectList()
                    .map(results -> {
                        long totalCount = 0;
                        List<DateCount> counts = new ArrayList<>();
                        for (UserRepository.DateLabelCount r : results) {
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
                        log.error("기간별 가입자 수 조회 실패", e);
                        return Mono.just(DateRangeCountResponse.newBuilder().build());
                    });
        });
    }

    @Override
    public Mono<UserStatsResponse> getUserStats(Mono<EmptyRequest> request) {
        return request.flatMap(req -> {
            Mono<Long> totalMono = userRepository.count();
            Mono<Long> activeMono = userRepository.countByStatus(UserStatus.ACTIVE);

            return Mono.zip(totalMono, activeMono)
                    .map(tuple -> UserStatsResponse.newBuilder()
                            .setTotalCount(tuple.getT1())
                            .setActiveCount(tuple.getT2())
                            .build())
                    .onErrorResume(e -> {
                        log.error("사용자 통계 조회 실패", e);
                        return Mono.just(UserStatsResponse.newBuilder().build());
                    });
        });
    }

    @Override
    public Mono<ListUsersResponse> listUsers(Mono<ListUsersRequest> request) {
        return request.flatMap(req -> {
            int page = req.hasPage() ? req.getPage().getPage() : 0;
            int size = req.hasPage() ? req.getPage().getSize() : 20;
            String statusFilter = req.getStatusFilter();

            Mono<List<User>> usersMono;
            Mono<Long> countMono;

            if (statusFilter != null && !statusFilter.isEmpty()) {
                try {
                    UserStatus status = UserStatus.valueOf(statusFilter);
                    usersMono = userRepository.findByStatus(status)
                            .skip((long) page * size)
                            .take(size)
                            .collectList();
                    countMono = userRepository.countByStatus(status);
                } catch (IllegalArgumentException e) {
                    usersMono = Mono.just(List.of());
                    countMono = Mono.just(0L);
                }
            } else {
                usersMono = userRepository.findAll()
                        .skip((long) page * size)
                        .take(size)
                        .collectList();
                countMono = userRepository.count();
            }

            return Mono.zip(usersMono, countMono)
                    .map(tuple -> {
                        List<User> users = tuple.getT1();
                        long totalElements = tuple.getT2();
                        int totalPages = (int) Math.ceil((double) totalElements / size);

                        return ListUsersResponse.newBuilder()
                                .addAllUsers(users.stream()
                                        .map(this::toUserResponse)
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
                        log.error("사용자 목록 조회 실패", e);
                        return Mono.just(ListUsersResponse.newBuilder().build());
                    });
        });
    }

    @Override
    public Mono<UpdateUserStatusResponse> updateUserStatus(Mono<UpdateUserStatusRequest> request) {
        return request.flatMap(req ->
                userRepository.findById(req.getUserId())
                        .flatMap(user -> {
                            UserStatus newStatus;
                            try {
                                newStatus = UserStatus.valueOf(req.getStatus());
                            } catch (IllegalArgumentException e) {
                                return Mono.just(UpdateUserStatusResponse.newBuilder()
                                        .setSuccess(false)
                                        .setMessage("유효하지 않은 상태 값입니다: " + req.getStatus())
                                        .build());
                            }

                            User updatedUser = user.toBuilder()
                                    .status(newStatus)
                                    .updatedAt(LocalDateTime.now())
                                    .build();

                            return userRepository.save(updatedUser)
                                    .map(saved -> UpdateUserStatusResponse.newBuilder()
                                            .setSuccess(true)
                                            .setMessage("사용자 상태가 변경되었습니다")
                                            .setUser(toUserResponse(saved))
                                            .build());
                        })
                        .defaultIfEmpty(UpdateUserStatusResponse.newBuilder()
                                .setSuccess(false)
                                .setMessage("사용자를 찾을 수 없습니다: " + req.getUserId())
                                .build())
                        .onErrorResume(e -> {
                            log.error("사용자 상태 변경 실패: userId={}", req.getUserId(), e);
                            return Mono.just(UpdateUserStatusResponse.newBuilder()
                                    .setSuccess(false)
                                    .setMessage("상태 변경 중 오류가 발생했습니다: " + e.getMessage())
                                    .build());
                        })
        );
    }

    private UserResponse toUserResponse(User user) {
        UserResponse.Builder builder = UserResponse.newBuilder()
                .setId(user.getId())
                .setEmail(user.getEmail() != null ? user.getEmail() : "")
                .setNickname(user.getNickname() != null ? user.getNickname() : "")
                .setProfileImageUrl(user.getProfileImageUrl() != null ? user.getProfileImageUrl() : "")
                .setProvider(user.getProvider() != null ? user.getProvider().name() : "")
                .setStatus(user.getStatus() != null ? user.getStatus().name() : "");

        if (user.getCreatedAt() != null) {
            builder.setCreatedAt(toTimestamp(user.getCreatedAt()));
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
