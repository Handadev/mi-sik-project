package org.mesik.review.dto.response;

import org.mesik.review.domain.Review;
import org.mesik.review.domain.enums.ReviewStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ReviewDetailDTO(
        Long id,
        Long userId,
        String userNickname,
        String userProfileImageUrl,
        String restaurantId,
        String restaurantName,
        Integer rating,
        String content,
        LocalDate visitDate,
        Integer likeCount,
        ReviewStatus status,
        List<String> imageUrls,
        Boolean isLiked,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static ReviewDetailDTO from(Review review) {
        return new ReviewDetailDTO(
                review.getId(),
                review.getUserId(),
                null,
                null,
                review.getRestaurantId(),
                null,
                review.getRating(),
                review.getContent(),
                review.getVisitDate(),
                review.getLikeCount(),
                review.getStatus(),
                List.of(),
                false,
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }

    public static ReviewDetailDTO from(Review review, List<String> imageUrls) {
        return new ReviewDetailDTO(
                review.getId(),
                review.getUserId(),
                null,
                null,
                review.getRestaurantId(),
                null,
                review.getRating(),
                review.getContent(),
                review.getVisitDate(),
                review.getLikeCount(),
                review.getStatus(),
                imageUrls,
                false,
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}
