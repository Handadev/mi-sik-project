package org.mesik.review.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.review.domain.Review;
import org.mesik.review.domain.ReviewLike;
import org.mesik.review.domain.enums.ReviewStatus;
import org.mesik.review.exception.BusinessException;
import org.mesik.review.exception.ErrorCode;
import org.mesik.review.repository.ReviewLikeRepository;
import org.mesik.review.repository.ReviewRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReviewLikeService 테스트")
class ReviewLikeServiceTest {

    @Mock
    private ReviewLikeRepository reviewLikeRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private ReviewLikeServiceImpl reviewLikeService;

    private Review testReview;
    private ReviewLike testLike;

    @BeforeEach
    void setUp() {
        testReview = Review.builder()
                .id(1L)
                .userId(1L)
                .restaurantId("restaurant-1")
                .rating(5)
                .content("맛있어요!")
                .visitDate(LocalDate.now())
                .likeCount(10)
                .status(ReviewStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        testLike = ReviewLike.builder()
                .id(1L)
                .userId(2L)
                .reviewId(1L)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("좋아요를 추가할 수 있다")
    void shouldAddLike() {
        // given
        when(reviewRepository.findById(1L))
                .thenReturn(Mono.just(testReview));
        when(reviewLikeRepository.existsByUserIdAndReviewId(2L, 1L))
                .thenReturn(Mono.just(false));
        when(reviewLikeRepository.save(any(ReviewLike.class)))
                .thenReturn(Mono.just(testLike));

        Review updatedReview = Review.builder()
                .id(1L)
                .userId(1L)
                .restaurantId("restaurant-1")
                .rating(5)
                .content("맛있어요!")
                .visitDate(LocalDate.now())
                .likeCount(11)
                .status(ReviewStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();
        when(reviewRepository.save(any(Review.class)))
                .thenReturn(Mono.just(updatedReview));

        // when & then
        StepVerifier.create(reviewLikeService.addLike(1L, 2L))
                .expectNextMatches(response ->
                        response.reviewId().equals(1L) &&
                                response.liked() &&
                                response.likeCount() == 11
                )
                .verifyComplete();
    }

    @Test
    @DisplayName("이미 좋아요한 경우 오류가 발생한다")
    void shouldThrowExceptionWhenAlreadyLiked() {
        // given
        when(reviewRepository.findById(1L))
                .thenReturn(Mono.just(testReview));
        when(reviewLikeRepository.existsByUserIdAndReviewId(2L, 1L))
                .thenReturn(Mono.just(true));

        // when & then
        StepVerifier.create(reviewLikeService.addLike(1L, 2L))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                                ((BusinessException) throwable).getErrorCode() == ErrorCode.ALREADY_LIKED
                )
                .verify();
    }

    @Test
    @DisplayName("좋아요를 취소할 수 있다")
    void shouldRemoveLike() {
        // given
        when(reviewRepository.findById(1L))
                .thenReturn(Mono.just(testReview));
        when(reviewLikeRepository.findByUserIdAndReviewId(2L, 1L))
                .thenReturn(Mono.just(testLike));
        when(reviewLikeRepository.delete(any(ReviewLike.class)))
                .thenReturn(Mono.empty());

        Review updatedReview = Review.builder()
                .id(1L)
                .userId(1L)
                .restaurantId("restaurant-1")
                .rating(5)
                .content("맛있어요!")
                .visitDate(LocalDate.now())
                .likeCount(9)
                .status(ReviewStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();
        when(reviewRepository.save(any(Review.class)))
                .thenReturn(Mono.just(updatedReview));

        // when & then
        StepVerifier.create(reviewLikeService.removeLike(1L, 2L))
                .expectNextMatches(response ->
                        response.reviewId().equals(1L) &&
                                !response.liked() &&
                                response.likeCount() == 9
                )
                .verifyComplete();
    }

    @Test
    @DisplayName("좋아요하지 않은 경우 취소 시 오류가 발생한다")
    void shouldThrowExceptionWhenLikeNotFound() {
        // given
        when(reviewRepository.findById(1L))
                .thenReturn(Mono.just(testReview));
        when(reviewLikeRepository.findByUserIdAndReviewId(2L, 1L))
                .thenReturn(Mono.empty());

        // when & then
        StepVerifier.create(reviewLikeService.removeLike(1L, 2L))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                                ((BusinessException) throwable).getErrorCode() == ErrorCode.LIKE_NOT_FOUND
                )
                .verify();
    }

    @Test
    @DisplayName("좋아요 여부를 확인할 수 있다")
    void shouldCheckLikeStatus() {
        // given
        when(reviewRepository.findById(1L))
                .thenReturn(Mono.just(testReview));
        when(reviewLikeRepository.existsByUserIdAndReviewId(2L, 1L))
                .thenReturn(Mono.just(true));

        // when & then
        StepVerifier.create(reviewLikeService.isLiked(1L, 2L))
                .expectNextMatches(response ->
                        response.reviewId().equals(1L) &&
                                response.liked() &&
                                response.likeCount() == 10
                )
                .verifyComplete();
    }

    @Test
    @DisplayName("존재하지 않는 리뷰에 좋아요하면 오류가 발생한다")
    void shouldThrowExceptionWhenReviewNotFoundOnLike() {
        // given
        when(reviewRepository.findById(anyLong()))
                .thenReturn(Mono.empty());

        // when & then
        StepVerifier.create(reviewLikeService.addLike(999L, 2L))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                                ((BusinessException) throwable).getErrorCode() == ErrorCode.REVIEW_NOT_FOUND
                )
                .verify();
    }
}
