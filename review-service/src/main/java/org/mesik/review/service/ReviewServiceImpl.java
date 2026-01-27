package org.mesik.review.service;

import lombok.RequiredArgsConstructor;
import org.mesik.review.domain.Review;
import org.mesik.review.domain.ReviewImage;
import org.mesik.review.domain.enums.ReviewStatus;
import org.mesik.review.dto.request.ReviewCreateRequest;
import org.mesik.review.dto.request.ReviewUpdateRequest;
import org.mesik.review.dto.response.PageInfo;
import org.mesik.review.dto.response.ReviewDTO;
import org.mesik.review.dto.response.ReviewDetailDTO;
import org.mesik.review.dto.response.ReviewListResponse;
import org.mesik.review.event.ReviewEventPublisher;
import org.mesik.review.exception.BusinessException;
import org.mesik.review.exception.ErrorCode;
import org.mesik.review.repository.ReviewImageRepository;
import org.mesik.review.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewImageRepository reviewImageRepository;
    private final ImageStorageService imageStorageService;
    private final ReviewEventPublisher reviewEventPublisher;

    @Override
    @Transactional
    public Mono<ReviewDTO> createReview(Long userId, ReviewCreateRequest request) {
        return reviewRepository.existsByUserIdAndRestaurantIdAndStatus(userId, request.restaurantId(), ReviewStatus.ACTIVE)
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new BusinessException(ErrorCode.DUPLICATE_REVIEW));
                    }

                    Review review = Review.builder()
                            .userId(userId)
                            .restaurantId(request.restaurantId())
                            .rating(request.rating())
                            .content(request.content())
                            .visitDate(request.visitDate())
                            .likeCount(0)
                            .status(ReviewStatus.ACTIVE)
                            .createdAt(LocalDateTime.now())
                            .build();

                    return reviewRepository.save(review);
                })
                .flatMap(savedReview ->
                        reviewImageRepository.findByReviewIdOrderByImageOrderAsc(savedReview.getId())
                                .map(ReviewImage::getImageUrl)
                                .collectList()
                                .map(imageUrls -> ReviewDTO.from(savedReview, imageUrls))
                )
                .doOnSuccess(dto -> reviewEventPublisher.publishCreated(
                        dto.restaurantId(), dto.id(), dto.rating()));
    }

    @Override
    public Mono<ReviewDetailDTO> getReview(Long reviewId) {
        return reviewRepository.findById(reviewId)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.REVIEW_NOT_FOUND)))
                .flatMap(review ->
                        reviewImageRepository.findByReviewIdOrderByImageOrderAsc(reviewId)
                                .map(ReviewImage::getImageUrl)
                                .collectList()
                                .map(imageUrls -> ReviewDetailDTO.from(review, imageUrls))
                );
    }

    @Override
    public Mono<ReviewListResponse> getReviewsByRestaurant(String restaurantId, Long cursorId, int size) {
        Mono<List<Review>> reviewsMono;

        if (cursorId == null || cursorId == 0) {
            reviewsMono = reviewRepository.findByRestaurantIdAndStatusFirstPage(restaurantId, ReviewStatus.ACTIVE, size)
                    .collectList();
        } else {
            reviewsMono = reviewRepository.findByRestaurantIdAndStatusWithCursor(restaurantId, ReviewStatus.ACTIVE, cursorId, size)
                    .collectList();
        }

        return reviewsMono
                .flatMap(reviews -> {
                    if (reviews.isEmpty()) {
                        return Mono.just(ReviewListResponse.of(List.of(), PageInfo.of(0, size, 0)));
                    }

                    return reviewRepository.countByRestaurantIdAndStatus(restaurantId, ReviewStatus.ACTIVE)
                            .map(total -> {
                                List<ReviewDTO> reviewDTOs = reviews.stream()
                                        .map(ReviewDTO::from)
                                        .toList();
                                return ReviewListResponse.of(reviewDTOs, PageInfo.of(0, size, total));
                            });
                });
    }

    @Override
    public Mono<ReviewListResponse> getReviewsByUser(Long userId, int page, int size) {
        return reviewRepository.findByUserIdAndStatus(userId, ReviewStatus.ACTIVE)
                .collectList()
                .map(reviews -> {
                    int skip = page * size;
                    List<ReviewDTO> pagedReviews = reviews.stream()
                            .skip(skip)
                            .limit(size)
                            .map(ReviewDTO::from)
                            .toList();
                    return ReviewListResponse.of(pagedReviews, PageInfo.of(page, size, reviews.size()));
                });
    }

    @Override
    @Transactional
    public Mono<ReviewDTO> updateReview(Long reviewId, Long userId, ReviewUpdateRequest request) {
        return reviewRepository.findById(reviewId)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.REVIEW_NOT_FOUND)))
                .flatMap(review -> {
                    if (!review.getUserId().equals(userId)) {
                        return Mono.error(new BusinessException(ErrorCode.UNAUTHORIZED_REVIEW_ACCESS));
                    }

                    Integer oldRating = review.getRating();
                    Integer newRating = request.rating() != null ? request.rating() : review.getRating();

                    Review updatedReview = Review.builder()
                            .id(review.getId())
                            .userId(review.getUserId())
                            .restaurantId(review.getRestaurantId())
                            .rating(newRating)
                            .content(request.content() != null ? request.content() : review.getContent())
                            .visitDate(request.visitDate() != null ? request.visitDate() : review.getVisitDate())
                            .likeCount(review.getLikeCount())
                            .status(review.getStatus())
                            .createdAt(review.getCreatedAt())
                            .updatedAt(LocalDateTime.now())
                            .build();

                    return reviewRepository.save(updatedReview)
                            .map(saved -> new ReviewWithOldRating(saved, oldRating));
                })
                .flatMap(reviewWithOldRating ->
                        reviewImageRepository.findByReviewIdOrderByImageOrderAsc(reviewWithOldRating.review().getId())
                                .map(ReviewImage::getImageUrl)
                                .collectList()
                                .map(imageUrls -> {
                                    ReviewDTO dto = ReviewDTO.from(reviewWithOldRating.review(), imageUrls);
                                    reviewEventPublisher.publishUpdated(
                                            dto.restaurantId(), dto.id(),
                                            reviewWithOldRating.oldRating(), dto.rating());
                                    return dto;
                                })
                );
    }

    private record ReviewWithOldRating(Review review, Integer oldRating) {}

    @Override
    @Transactional
    public Mono<Void> deleteReview(Long reviewId, Long userId) {
        return reviewRepository.findById(reviewId)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.REVIEW_NOT_FOUND)))
                .flatMap(review -> {
                    if (!review.getUserId().equals(userId)) {
                        return Mono.error(new BusinessException(ErrorCode.UNAUTHORIZED_REVIEW_ACCESS));
                    }

                    // 연관 이미지 파일 삭제
                    return deleteReviewImages(reviewId)
                            .then(Mono.just(review));
                })
                .flatMap(review -> {
                    Review deletedReview = Review.builder()
                            .id(review.getId())
                            .userId(review.getUserId())
                            .restaurantId(review.getRestaurantId())
                            .rating(review.getRating())
                            .content(review.getContent())
                            .visitDate(review.getVisitDate())
                            .likeCount(review.getLikeCount())
                            .status(ReviewStatus.DELETED)
                            .createdAt(review.getCreatedAt())
                            .updatedAt(LocalDateTime.now())
                            .build();

                    return reviewRepository.save(deletedReview)
                            .doOnSuccess(saved -> reviewEventPublisher.publishDeleted(
                                    saved.getRestaurantId(), saved.getId(), saved.getRating()));
                })
                .then();
    }

    private Mono<Void> deleteReviewImages(Long reviewId) {
        String subDirectory = "review-" + reviewId;

        return reviewImageRepository.findByReviewIdOrderByImageOrderAsc(reviewId)
                .flatMap(image -> {
                    String imageFileName = extractFileName(image.getImageUrl());
                    String thumbnailFileName = extractFileName(image.getThumbnailUrl());

                    return Mono.when(
                            imageStorageService.delete(imageFileName, subDirectory + "/original"),
                            imageStorageService.delete(thumbnailFileName, subDirectory + "/thumbnail")
                    );
                })
                .then(reviewImageRepository.deleteByReviewId(reviewId));
    }

    private String extractFileName(String url) {
        if (url == null) {
            return "";
        }
        int lastSlash = url.lastIndexOf('/');
        if (lastSlash == -1) {
            return url;
        }
        return url.substring(lastSlash + 1);
    }

    @Override
    public Mono<Double> calculateAverageRating(String restaurantId) {
        return reviewRepository.calculateAverageRatingByRestaurantId(restaurantId, ReviewStatus.ACTIVE)
                .defaultIfEmpty(0.0);
    }

    @Override
    public Mono<Long> getReviewCount(String restaurantId) {
        return reviewRepository.countByRestaurantIdAndStatus(restaurantId, ReviewStatus.ACTIVE)
                .defaultIfEmpty(0L);
    }
}
