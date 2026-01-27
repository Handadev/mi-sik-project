package org.mesik.review.dto.response;

import java.util.List;

public record ReviewListResponse(
        List<ReviewDTO> reviews,
        PageInfo pageInfo
) {

    public static ReviewListResponse of(List<ReviewDTO> reviews, PageInfo pageInfo) {
        return new ReviewListResponse(reviews, pageInfo);
    }
}
