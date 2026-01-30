package org.mesik.review.grpc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.common.grpc.PageRequest;
import org.mesik.review.domain.Review;
import org.mesik.review.domain.enums.ReportStatus;
import org.mesik.review.domain.enums.ReviewStatus;
import org.mesik.review.repository.ReportRepository;
import org.mesik.review.repository.ReviewRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReviewServiceGrpcServer 테스트")
class ReviewServiceGrpcServerTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ReportRepository reportRepository;

    private ReviewServiceGrpcServer grpcServer;

    private Review testReview;
    private Review testReview2;

    @BeforeEach
    void setUp() {
        grpcServer = new ReviewServiceGrpcServer(reviewRepository, reportRepository);

        testReview = Review.builder()
                .id(1L)
                .userId(100L)
                .restaurantId("restaurant-123")
                .rating(4)
                .content("맛있어요! 분위기도 좋고 직원분들도 친절해요.")
                .visitDate(LocalDate.of(2024, 1, 10))
                .likeCount(15)
                .status(ReviewStatus.ACTIVE)
                .createdAt(LocalDateTime.of(2024, 1, 15, 10, 30, 0))
                .updatedAt(LocalDateTime.of(2024, 1, 15, 10, 30, 0))
                .build();

        testReview2 = Review.builder()
                .id(2L)
                .userId(101L)
                .restaurantId("restaurant-123")
                .rating(5)
                .content("최고의 맛집!")
                .visitDate(LocalDate.of(2024, 1, 12))
                .likeCount(30)
                .status(ReviewStatus.ACTIVE)
                .createdAt(LocalDateTime.of(2024, 1, 16, 11, 0, 0))
                .updatedAt(LocalDateTime.of(2024, 1, 16, 11, 0, 0))
                .build();
    }

    @Nested
    @DisplayName("GetReviewStatsByRestaurant")
    class GetReviewStatsByRestaurantTest {

        @Test
        @DisplayName("레스토랑 리뷰 통계 조회 성공")
        void getReviewStatsByRestaurant_success() {
            // given
            RestaurantReviewRequest request = RestaurantReviewRequest.newBuilder()
                    .setRestaurantId("restaurant-123")
                    .build();

            when(reviewRepository.countByRestaurantIdAndStatus("restaurant-123", ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(10L));
            when(reviewRepository.calculateAverageRatingByRestaurantId("restaurant-123", ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(4.5));
            when(reviewRepository.getRatingDistribution("restaurant-123", ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(Map.of(5, 5L, 4, 3L, 3, 2L)));

            // when & then
            StepVerifier.create(grpcServer.getReviewStatsByRestaurant(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getRestaurantId()).isEqualTo("restaurant-123");
                        assertThat(response.getTotalCount()).isEqualTo(10);
                        assertThat(response.getAverageRating()).isEqualTo(4.5);
                        assertThat(response.getRating5Count()).isEqualTo(5);
                        assertThat(response.getRating4Count()).isEqualTo(3);
                        assertThat(response.getRating3Count()).isEqualTo(2);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("리뷰 없는 레스토랑 통계 조회")
        void getReviewStatsByRestaurant_noReviews() {
            // given
            RestaurantReviewRequest request = RestaurantReviewRequest.newBuilder()
                    .setRestaurantId("restaurant-empty")
                    .build();

            when(reviewRepository.countByRestaurantIdAndStatus("restaurant-empty", ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(0L));
            when(reviewRepository.calculateAverageRatingByRestaurantId("restaurant-empty", ReviewStatus.ACTIVE))
                    .thenReturn(Mono.empty());
            when(reviewRepository.getRatingDistribution("restaurant-empty", ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(Map.of()));

            // when & then
            StepVerifier.create(grpcServer.getReviewStatsByRestaurant(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getRestaurantId()).isEqualTo("restaurant-empty");
                        assertThat(response.getTotalCount()).isEqualTo(0);
                        assertThat(response.getAverageRating()).isEqualTo(0.0);
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("GetReviewCountByUser")
    class GetReviewCountByUserTest {

        @Test
        @DisplayName("사용자별 리뷰 수 조회")
        void getReviewCountByUser_success() {
            // given
            UserReviewRequest request = UserReviewRequest.newBuilder()
                    .setUserId(100L)
                    .build();

            when(reviewRepository.countByUserId(100L)).thenReturn(Mono.just(25L));

            // when & then
            StepVerifier.create(grpcServer.getReviewCountByUser(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getCount()).isEqualTo(25);
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("GetReviewCountByRestaurant")
    class GetReviewCountByRestaurantTest {

        @Test
        @DisplayName("레스토랑별 리뷰 수 조회")
        void getReviewCountByRestaurant_success() {
            // given
            RestaurantReviewRequest request = RestaurantReviewRequest.newBuilder()
                    .setRestaurantId("restaurant-123")
                    .build();

            when(reviewRepository.countByRestaurantId("restaurant-123")).thenReturn(Mono.just(42L));

            // when & then
            StepVerifier.create(grpcServer.getReviewCountByRestaurant(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getCount()).isEqualTo(42);
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("GetRecentReviews")
    class GetRecentReviewsTest {

        @Test
        @DisplayName("최근 리뷰 목록 조회")
        void getRecentReviews_success() {
            // given
            RecentReviewsRequest request = RecentReviewsRequest.newBuilder()
                    .setLimit(10)
                    .build();

            when(reviewRepository.findTopByStatusOrderByCreatedAtDesc(ReviewStatus.ACTIVE, 10))
                    .thenReturn(Flux.just(testReview, testReview2));

            // when & then
            StepVerifier.create(grpcServer.getRecentReviews(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getReviewsCount()).isEqualTo(2);
                        assertThat(response.getReviews(0).getId()).isEqualTo(1L);
                        assertThat(response.getReviews(0).getRating()).isEqualTo(4);
                        assertThat(response.getReviews(0).getContentPreview()).contains("맛있어요");
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("GetReportStats")
    class GetReportStatsTest {

        @Test
        @DisplayName("신고 통계 조회")
        void getReportStats_success() {
            // given
            EmptyRequest request = EmptyRequest.newBuilder().build();

            when(reportRepository.countByStatus(ReportStatus.PENDING)).thenReturn(Mono.just(5L));
            when(reportRepository.countByStatus(ReportStatus.RESOLVED)).thenReturn(Mono.just(20L));
            when(reportRepository.countByStatus(ReportStatus.DISMISSED)).thenReturn(Mono.just(3L));
            when(reportRepository.count()).thenReturn(Mono.just(28L));

            // when & then
            StepVerifier.create(grpcServer.getReportStats(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getPendingCount()).isEqualTo(5);
                        assertThat(response.getResolvedCount()).isEqualTo(20);
                        assertThat(response.getDismissedCount()).isEqualTo(3);
                        assertThat(response.getTotalCount()).isEqualTo(28);
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("ListReviews")
    class ListReviewsTest {

        @Test
        @DisplayName("리뷰 목록 조회 - 페이지네이션")
        void listReviews_withPagination() {
            // given
            ListReviewsRequest request = ListReviewsRequest.newBuilder()
                    .setPage(PageRequest.newBuilder()
                            .setPage(0)
                            .setSize(10)
                            .build())
                    .build();

            when(reviewRepository.findAll()).thenReturn(Flux.just(testReview, testReview2));
            when(reviewRepository.count()).thenReturn(Mono.just(2L));

            // when & then
            StepVerifier.create(grpcServer.listReviews(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getReviewsCount()).isEqualTo(2);
                        assertThat(response.getPageInfo().getTotalElements()).isEqualTo(2);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("리뷰 목록 조회 - 상태 필터")
        void listReviews_withStatusFilter() {
            // given
            ListReviewsRequest request = ListReviewsRequest.newBuilder()
                    .setPage(PageRequest.newBuilder()
                            .setPage(0)
                            .setSize(10)
                            .build())
                    .setStatusFilter("ACTIVE")
                    .build();

            when(reviewRepository.findByStatus(ReviewStatus.ACTIVE))
                    .thenReturn(Flux.just(testReview, testReview2));
            when(reviewRepository.countByStatus(ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(2L));

            // when & then
            StepVerifier.create(grpcServer.listReviews(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getReviewsCount()).isEqualTo(2);
                        assertThat(response.getReviews(0).getStatus()).isEqualTo("ACTIVE");
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("GetReviewById")
    class GetReviewByIdTest {

        @Test
        @DisplayName("리뷰 상세 조회 성공")
        void getReviewById_success() {
            // given
            ReviewIdRequest request = ReviewIdRequest.newBuilder()
                    .setReviewId(1L)
                    .build();

            when(reviewRepository.findById(1L)).thenReturn(Mono.just(testReview));

            // when & then
            StepVerifier.create(grpcServer.getReviewById(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getId()).isEqualTo(1L);
                        assertThat(response.getUserId()).isEqualTo(100L);
                        assertThat(response.getRestaurantId()).isEqualTo("restaurant-123");
                        assertThat(response.getRating()).isEqualTo(4);
                        assertThat(response.getContent()).contains("맛있어요");
                        assertThat(response.getLikeCount()).isEqualTo(15);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("리뷰 미존재 시 빈 응답")
        void getReviewById_notFound() {
            // given
            ReviewIdRequest request = ReviewIdRequest.newBuilder()
                    .setReviewId(999L)
                    .build();

            when(reviewRepository.findById(999L)).thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(grpcServer.getReviewById(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getId()).isEqualTo(0);
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("UpdateReviewStatus")
    class UpdateReviewStatusTest {

        @Test
        @DisplayName("리뷰 상태 변경 성공")
        void updateReviewStatus_success() {
            // given
            UpdateReviewStatusRequest request = UpdateReviewStatusRequest.newBuilder()
                    .setReviewId(1L)
                    .setStatus("HIDDEN")
                    .setReason("부적절한 내용")
                    .setAdminId(100L)
                    .build();

            Review updatedReview = Review.builder()
                    .id(1L)
                    .userId(100L)
                    .restaurantId("restaurant-123")
                    .rating(4)
                    .content("맛있어요!")
                    .likeCount(15)
                    .status(ReviewStatus.HIDDEN)
                    .createdAt(testReview.getCreatedAt())
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(reviewRepository.findById(1L)).thenReturn(Mono.just(testReview));
            when(reviewRepository.save(any(Review.class))).thenReturn(Mono.just(updatedReview));

            // when & then
            StepVerifier.create(grpcServer.updateReviewStatus(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getSuccess()).isTrue();
                        assertThat(response.getMessage()).contains("상태가 변경되었습니다");
                        assertThat(response.getReview().getStatus()).isEqualTo("HIDDEN");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("리뷰 미존재 시 실패")
        void updateReviewStatus_notFound() {
            // given
            UpdateReviewStatusRequest request = UpdateReviewStatusRequest.newBuilder()
                    .setReviewId(999L)
                    .setStatus("HIDDEN")
                    .setReason("테스트")
                    .setAdminId(100L)
                    .build();

            when(reviewRepository.findById(999L)).thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(grpcServer.updateReviewStatus(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getSuccess()).isFalse();
                        assertThat(response.getMessage()).contains("리뷰를 찾을 수 없습니다");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("유효하지 않은 상태 값")
        void updateReviewStatus_invalidStatus() {
            // given
            UpdateReviewStatusRequest request = UpdateReviewStatusRequest.newBuilder()
                    .setReviewId(1L)
                    .setStatus("INVALID_STATUS")
                    .setReason("테스트")
                    .setAdminId(100L)
                    .build();

            when(reviewRepository.findById(1L)).thenReturn(Mono.just(testReview));

            // when & then
            StepVerifier.create(grpcServer.updateReviewStatus(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getSuccess()).isFalse();
                        assertThat(response.getMessage()).contains("유효하지 않은 상태");
                    })
                    .verifyComplete();
        }
    }
}
