package org.mesik.review.dto.response;

import org.mesik.review.domain.Review;
import org.mesik.review.domain.enums.ReviewStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ReviewDTO(
        Long id,
        Long userId,
        String userNickname,
        String restaurantId,
        Integer rating,
        String content,
        LocalDate visitDate,
        Integer likeCount,
        ReviewStatus status,
        List<String> imageUrls,
        Boolean isLiked,
        LocalDateTime createdAt
) {

    public static ReviewDTO from(Review review) {
        return new ReviewDTO(
                review.getId(),
                review.getUserId(),
                null,
                review.getRestaurantId(),
                review.getRating(),
                review.getContent(),
                review.getVisitDate(),
                review.getLikeCount(),
                review.getStatus(),
                List.of(),
                false,
                review.getCreatedAt()
        );
    }

    public static ReviewDTO from(Review review, List<String> imageUrls) {
        return new ReviewDTO(
                review.getId(),
                review.getUserId(),
                null,
                review.getRestaurantId(),
                review.getRating(),
                review.getContent(),
                review.getVisitDate(),
                review.getLikeCount(),
                review.getStatus(),
                imageUrls,
                false,
                review.getCreatedAt()
        );
    }

    public static ReviewDTO from(Review review, List<String> imageUrls, Boolean isLiked) {
        return new ReviewDTO(
                review.getId(),
                review.getUserId(),
                null,
                review.getRestaurantId(),
                review.getRating(),
                review.getContent(),
                review.getVisitDate(),
                review.getLikeCount(),
                review.getStatus(),
                imageUrls,
                isLiked,
                review.getCreatedAt()
        );
    }
}
