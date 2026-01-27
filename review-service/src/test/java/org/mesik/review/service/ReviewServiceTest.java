package org.mesik.review.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.review.domain.Review;
import org.mesik.review.domain.enums.ReviewStatus;
import org.mesik.review.dto.request.ReviewCreateRequest;
import org.mesik.review.dto.request.ReviewUpdateRequest;
import org.mesik.review.event.ReviewEventPublisher;
import org.mesik.review.exception.BusinessException;
import org.mesik.review.exception.ErrorCode;
import org.mesik.review.repository.ReviewImageRepository;
import org.mesik.review.repository.ReviewRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReviewService 테스트")
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ReviewImageRepository reviewImageRepository;

    @Mock
    private ImageStorageService imageStorageService;

    @Mock
    private ReviewEventPublisher reviewEventPublisher;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private Review testReview;
    private ReviewCreateRequest createRequest;
    private ReviewUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {
        testReview = Review.builder()
                .id(1L)
                .userId(1L)
                .restaurantId("restaurant-1")
                .rating(5)
                .content("맛있어요!")
                .visitDate(LocalDate.now())
                .likeCount(0)
                .status(ReviewStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        createRequest = new ReviewCreateRequest(
                "restaurant-1",
                5,
                "맛있어요!",
                LocalDate.now(),
                List.of()
        );

        updateRequest = new ReviewUpdateRequest(
                4,
                "수정된 내용",
                LocalDate.now(),
                List.of()
        );
    }

    @Test
    @DisplayName("리뷰를 생성할 수 있다")
    void shouldCreateReview() {
        // given
        when(reviewRepository.existsByUserIdAndRestaurantIdAndStatus(anyLong(), anyString(), any()))
                .thenReturn(Mono.just(false));
        when(reviewRepository.save(any(Review.class)))
                .thenReturn(Mono.just(testReview));
        when(reviewImageRepository.findByReviewIdOrderByImageOrderAsc(anyLong()))
                .thenReturn(Flux.empty());

        // when & then
        StepVerifier.create(reviewService.createReview(1L, createRequest))
                .expectNextMatches(dto ->
                        dto.userId().equals(1L) &&
                                dto.restaurantId().equals("restaurant-1") &&
                                dto.rating().equals(5)
                )
                .verifyComplete();
    }

    @Test
    @DisplayName("이미 리뷰를 작성한 경우 중복 오류가 발생한다")
    void shouldThrowExceptionWhenDuplicateReview() {
        // given
        when(reviewRepository.existsByUserIdAndRestaurantIdAndStatus(anyLong(), anyString(), any()))
                .thenReturn(Mono.just(true));

        // when & then
        StepVerifier.create(reviewService.createReview(1L, createRequest))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                                ((BusinessException) throwable).getErrorCode() == ErrorCode.DUPLICATE_REVIEW
                )
                .verify();
    }

    @Test
    @DisplayName("리뷰 ID로 리뷰를 조회할 수 있다")
    void shouldGetReviewById() {
        // given
        when(reviewRepository.findById(1L))
                .thenReturn(Mono.just(testReview));
        when(reviewImageRepository.findByReviewIdOrderByImageOrderAsc(1L))
                .thenReturn(Flux.empty());

        // when & then
        StepVerifier.create(reviewService.getReview(1L))
                .expectNextMatches(dto ->
                        dto.id().equals(1L) &&
                                dto.rating().equals(5)
                )
                .verifyComplete();
    }

    @Test
    @DisplayName("존재하지 않는 리뷰 조회 시 오류가 발생한다")
    void shouldThrowExceptionWhenReviewNotFound() {
        // given
        when(reviewRepository.findById(anyLong()))
                .thenReturn(Mono.empty());

        // when & then
        StepVerifier.create(reviewService.getReview(999L))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                                ((BusinessException) throwable).getErrorCode() == ErrorCode.REVIEW_NOT_FOUND
                )
                .verify();
    }

    @Test
    @DisplayName("리뷰 작성자가 리뷰를 수정할 수 있다")
    void shouldUpdateReviewByOwner() {
        // given
        Review updatedReview = Review.builder()
                .id(1L)
                .userId(1L)
                .restaurantId("restaurant-1")
                .rating(4)
                .content("수정된 내용")
                .visitDate(LocalDate.now())
                .likeCount(0)
                .status(ReviewStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(reviewRepository.findById(1L))
                .thenReturn(Mono.just(testReview));
        when(reviewRepository.save(any(Review.class)))
                .thenReturn(Mono.just(updatedReview));
        when(reviewImageRepository.findByReviewIdOrderByImageOrderAsc(anyLong()))
                .thenReturn(Flux.empty());

        // when & then
        StepVerifier.create(reviewService.updateReview(1L, 1L, updateRequest))
                .expectNextMatches(dto ->
                        dto.rating().equals(4) &&
                                dto.content().equals("수정된 내용")
                )
                .verifyComplete();
    }

    @Test
    @DisplayName("리뷰 작성자가 아닌 경우 수정 시 권한 오류가 발생한다")
    void shouldThrowExceptionWhenNotOwnerUpdate() {
        // given
        when(reviewRepository.findById(1L))
                .thenReturn(Mono.just(testReview));

        // when & then
        StepVerifier.create(reviewService.updateReview(1L, 2L, updateRequest))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                                ((BusinessException) throwable).getErrorCode() == ErrorCode.UNAUTHORIZED_REVIEW_ACCESS
                )
                .verify();
    }

    @Test
    @DisplayName("리뷰 작성자가 리뷰를 삭제할 수 있다")
    void shouldDeleteReviewByOwner() {
        // given
        Review deletedReview = Review.builder()
                .id(1L)
                .userId(1L)
                .restaurantId("restaurant-1")
                .rating(5)
                .content("맛있어요!")
                .status(ReviewStatus.DELETED)
                .createdAt(LocalDateTime.now())
                .build();

        when(reviewRepository.findById(1L))
                .thenReturn(Mono.just(testReview));
        when(reviewImageRepository.findByReviewIdOrderByImageOrderAsc(1L))
                .thenReturn(Flux.empty());
        when(reviewImageRepository.deleteByReviewId(1L))
                .thenReturn(Mono.empty());
        when(reviewRepository.save(any(Review.class)))
                .thenReturn(Mono.just(deletedReview));

        // when & then
        StepVerifier.create(reviewService.deleteReview(1L, 1L))
                .verifyComplete();
    }

    @Test
    @DisplayName("레스토랑의 평균 평점을 계산할 수 있다")
    void shouldCalculateAverageRating() {
        // given
        when(reviewRepository.calculateAverageRatingByRestaurantId("restaurant-1", ReviewStatus.ACTIVE))
                .thenReturn(Mono.just(4.5));

        // when & then
        StepVerifier.create(reviewService.calculateAverageRating("restaurant-1"))
                .expectNext(4.5)
                .verifyComplete();
    }

    @Test
    @DisplayName("레스토랑의 리뷰 개수를 조회할 수 있다")
    void shouldGetReviewCount() {
        // given
        when(reviewRepository.countByRestaurantIdAndStatus("restaurant-1", ReviewStatus.ACTIVE))
                .thenReturn(Mono.just(10L));

        // when & then
        StepVerifier.create(reviewService.getReviewCount("restaurant-1"))
                .expectNext(10L)
                .verifyComplete();
    }
}
