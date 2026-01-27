package org.mesik.review.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.review.domain.enums.ReviewStatus;
import org.mesik.review.domain.enums.ReportReason;
import org.mesik.review.domain.enums.ReportStatus;
import org.mesik.review.domain.enums.ReportTargetType;
import org.mesik.review.dto.request.ReportCreateRequest;
import org.mesik.review.dto.request.ReviewCreateRequest;
import org.mesik.review.dto.request.ReviewUpdateRequest;
import org.mesik.review.dto.response.LikeResponse;
import org.mesik.review.dto.response.PageInfo;
import org.mesik.review.dto.response.ReportResponse;
import org.mesik.review.dto.response.ReviewDTO;
import org.mesik.review.dto.response.ReviewDetailDTO;
import org.mesik.review.dto.response.ReviewListResponse;
import org.mesik.review.exception.BusinessException;
import org.mesik.review.exception.ErrorCode;
import org.mesik.review.service.ReportService;
import org.mesik.review.service.ReviewLikeService;
import org.mesik.review.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@DisplayName("ReviewController 테스트")
class ReviewControllerTest {

    @Container
    @ServiceConnection
    static MariaDBContainer<?> mariaDBContainer = new MariaDBContainer<>("mariadb:11.2");

    @Autowired
    private ApplicationContext applicationContext;

    @MockitoBean
    private ReviewService reviewService;

    @MockitoBean
    private ReviewLikeService reviewLikeService;

    @MockitoBean
    private ReportService reportService;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToApplicationContext(applicationContext)
                .configureClient()
                .build();
    }

    @Test
    @DisplayName("리뷰 상세를 조회할 수 있다")
    void shouldGetReviewDetail() {
        // given
        ReviewDetailDTO reviewDetail = new ReviewDetailDTO(
                1L, 1L, "테스터", null,
                "restaurant-1", "맛집",
                5, "맛있어요!", LocalDate.now(),
                0, ReviewStatus.ACTIVE, List.of(),
                false, LocalDateTime.now(), LocalDateTime.now()
        );

        when(reviewService.getReview(1L))
                .thenReturn(Mono.just(reviewDetail));

        // when & then
        webTestClient.get()
                .uri("/api/v1/reviews/1")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.id").isEqualTo(1)
                .jsonPath("$.data.rating").isEqualTo(5);
    }

    @Test
    @DisplayName("존재하지 않는 리뷰 조회 시 404를 반환한다")
    void shouldReturn404WhenReviewNotFound() {
        // given
        when(reviewService.getReview(999L))
                .thenReturn(Mono.error(new BusinessException(ErrorCode.REVIEW_NOT_FOUND)));

        // when & then
        webTestClient.get()
                .uri("/api/v1/reviews/999")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("리뷰를 생성할 수 있다")
    void shouldCreateReview() {
        // given
        ReviewDTO reviewDTO = new ReviewDTO(
                1L, 1L, null, "restaurant-1",
                5, "맛있어요!", LocalDate.now(),
                0, ReviewStatus.ACTIVE, List.of(),
                false, LocalDateTime.now()
        );

        when(reviewService.createReview(anyLong(), any(ReviewCreateRequest.class)))
                .thenReturn(Mono.just(reviewDTO));

        // when & then
        webTestClient.post()
                .uri("/api/v1/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-User-Id", "1")
                .bodyValue("""
                        {
                            "restaurantId": "restaurant-1",
                            "rating": 5,
                            "content": "맛있어요!",
                            "visitDate": "2026-01-27"
                        }
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.rating").isEqualTo(5);
    }

    @Test
    @DisplayName("리뷰를 수정할 수 있다")
    void shouldUpdateReview() {
        // given
        ReviewDTO updatedDTO = new ReviewDTO(
                1L, 1L, null, "restaurant-1",
                4, "수정된 내용", LocalDate.now(),
                0, ReviewStatus.ACTIVE, List.of(),
                false, LocalDateTime.now()
        );

        when(reviewService.updateReview(anyLong(), anyLong(), any(ReviewUpdateRequest.class)))
                .thenReturn(Mono.just(updatedDTO));

        // when & then
        webTestClient.put()
                .uri("/api/v1/reviews/1")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-User-Id", "1")
                .bodyValue("""
                        {
                            "rating": 4,
                            "content": "수정된 내용"
                        }
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.rating").isEqualTo(4);
    }

    @Test
    @DisplayName("리뷰를 삭제할 수 있다")
    void shouldDeleteReview() {
        // given
        when(reviewService.deleteReview(anyLong(), anyLong()))
                .thenReturn(Mono.empty());

        // when & then
        webTestClient.delete()
                .uri("/api/v1/reviews/1")
                .header("X-User-Id", "1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true);
    }

    @Test
    @DisplayName("사용자의 리뷰 목록을 조회할 수 있다")
    void shouldGetUserReviews() {
        // given
        ReviewListResponse response = ReviewListResponse.of(
                List.of(new ReviewDTO(
                        1L, 1L, null, "restaurant-1",
                        5, "맛있어요!", LocalDate.now(),
                        0, ReviewStatus.ACTIVE, List.of(),
                        false, LocalDateTime.now()
                )),
                PageInfo.of(0, 10, 1)
        );

        when(reviewService.getReviewsByUser(anyLong(), anyInt(), anyInt()))
                .thenReturn(Mono.just(response));

        // when & then
        webTestClient.get()
                .uri("/api/v1/reviews/users/1")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.reviews").isArray();
    }

    @Test
    @DisplayName("좋아요를 추가할 수 있다")
    void shouldAddLike() {
        // given
        LikeResponse likeResponse = LikeResponse.of(1L, true, 11);

        when(reviewLikeService.addLike(anyLong(), anyLong()))
                .thenReturn(Mono.just(likeResponse));

        // when & then
        webTestClient.post()
                .uri("/api/v1/reviews/1/like")
                .header("X-User-Id", "2")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.liked").isEqualTo(true)
                .jsonPath("$.data.likeCount").isEqualTo(11);
    }

    @Test
    @DisplayName("좋아요를 취소할 수 있다")
    void shouldRemoveLike() {
        // given
        LikeResponse likeResponse = LikeResponse.of(1L, false, 10);

        when(reviewLikeService.removeLike(anyLong(), anyLong()))
                .thenReturn(Mono.just(likeResponse));

        // when & then
        webTestClient.delete()
                .uri("/api/v1/reviews/1/like")
                .header("X-User-Id", "2")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.liked").isEqualTo(false)
                .jsonPath("$.data.likeCount").isEqualTo(10);
    }

    @Test
    @DisplayName("좋아요 여부를 확인할 수 있다")
    void shouldCheckLikeStatus() {
        // given
        LikeResponse likeResponse = LikeResponse.of(1L, true, 10);

        when(reviewLikeService.isLiked(anyLong(), anyLong()))
                .thenReturn(Mono.just(likeResponse));

        // when & then
        webTestClient.get()
                .uri("/api/v1/reviews/1/like")
                .header("X-User-Id", "2")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.liked").isEqualTo(true)
                .jsonPath("$.data.likeCount").isEqualTo(10);
    }

    @Test
    @DisplayName("신고를 생성할 수 있다")
    void shouldCreateReport() {
        // given
        ReportResponse reportResponse = new ReportResponse(
                1L, 2L, ReportTargetType.REVIEW, 1L,
                ReportReason.SPAM, "스팸 리뷰입니다",
                ReportStatus.PENDING, LocalDateTime.now()
        );

        when(reportService.createReport(anyLong(), anyLong(), any(ReportCreateRequest.class)))
                .thenReturn(Mono.just(reportResponse));

        // when & then
        webTestClient.post()
                .uri("/api/v1/reviews/1/report")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-User-Id", "2")
                .bodyValue("""
                        {
                            "reason": "SPAM",
                            "description": "스팸 리뷰입니다"
                        }
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.reason").isEqualTo("SPAM")
                .jsonPath("$.data.status").isEqualTo("PENDING");
    }

    @Test
    @DisplayName("이미 좋아요한 리뷰에 좋아요 시 409를 반환한다")
    void shouldReturn409WhenAlreadyLiked() {
        // given
        when(reviewLikeService.addLike(anyLong(), anyLong()))
                .thenReturn(Mono.error(new BusinessException(ErrorCode.ALREADY_LIKED)));

        // when & then
        webTestClient.post()
                .uri("/api/v1/reviews/1/like")
                .header("X-User-Id", "2")
                .exchange()
                .expectStatus().isEqualTo(409);
    }
}
