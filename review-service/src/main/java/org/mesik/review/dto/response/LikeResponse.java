package org.mesik.review.dto.response;

public record LikeResponse(
        Long reviewId,
        boolean liked,
        int likeCount
) {
    public static LikeResponse of(Long reviewId, boolean liked, int likeCount) {
        return new LikeResponse(reviewId, liked, likeCount);
    }
}
