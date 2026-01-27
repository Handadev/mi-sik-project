package org.mesik.review.dto.response;

import org.mesik.review.domain.ReviewImage;

public record ImageUploadResponse(
        Long id,
        String imageUrl,
        String thumbnailUrl,
        Integer imageOrder
) {
    public static ImageUploadResponse from(ReviewImage reviewImage) {
        return new ImageUploadResponse(
                reviewImage.getId(),
                reviewImage.getImageUrl(),
                reviewImage.getThumbnailUrl(),
                reviewImage.getImageOrder()
        );
    }
}
