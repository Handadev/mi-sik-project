package org.mesik.review.service;

import lombok.RequiredArgsConstructor;
import org.mesik.review.domain.Review;
import org.mesik.review.domain.ReviewLike;
import org.mesik.review.dto.response.LikeResponse;
import org.mesik.review.exception.BusinessException;
import org.mesik.review.exception.ErrorCode;
import org.mesik.review.repository.ReviewLikeRepository;
import org.mesik.review.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewLikeServiceImpl implements ReviewLikeService {

    private final ReviewLikeRepository reviewLikeRepository;
    private final ReviewRepository reviewRepository;

    @Override
    @Transactional
    public Mono<LikeResponse> addLike(Long reviewId, Long userId) {
        return reviewRepository.findById(reviewId)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.REVIEW_NOT_FOUND)))
                .flatMap(review -> reviewLikeRepository.existsByUserIdAndReviewId(userId, reviewId)
                        .flatMap(exists -> {
                            if (exists) {
                                return Mono.error(new BusinessException(ErrorCode.ALREADY_LIKED));
                            }

                            ReviewLike like = ReviewLike.builder()
                                    .userId(userId)
                                    .reviewId(reviewId)
                                    .createdAt(LocalDateTime.now())
                                    .build();

                            return reviewLikeRepository.save(like)
                                    .then(updateLikeCount(review, 1));
                        }));
    }

    @Override
    @Transactional
    public Mono<LikeResponse> removeLike(Long reviewId, Long userId) {
        return reviewRepository.findById(reviewId)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.REVIEW_NOT_FOUND)))
                .flatMap(review -> reviewLikeRepository.findByUserIdAndReviewId(userId, reviewId)
                        .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.LIKE_NOT_FOUND)))
                        .flatMap(like -> reviewLikeRepository.delete(like)
                                .then(updateLikeCount(review, -1))));
    }

    @Override
    public Mono<LikeResponse> isLiked(Long reviewId, Long userId) {
        return reviewRepository.findById(reviewId)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.REVIEW_NOT_FOUND)))
                .flatMap(review -> reviewLikeRepository.existsByUserIdAndReviewId(userId, reviewId)
                        .map(liked -> LikeResponse.of(reviewId, liked, review.getLikeCount())));
    }

    private Mono<LikeResponse> updateLikeCount(Review review, int delta) {
        int newLikeCount = Math.max(0, review.getLikeCount() + delta);

        Review updatedReview = Review.builder()
                .id(review.getId())
                .userId(review.getUserId())
                .restaurantId(review.getRestaurantId())
                .rating(review.getRating())
                .content(review.getContent())
                .visitDate(review.getVisitDate())
                .likeCount(newLikeCount)
                .status(review.getStatus())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();

        return reviewRepository.save(updatedReview)
                .map(saved -> LikeResponse.of(saved.getId(), delta > 0, saved.getLikeCount()));
    }
}
