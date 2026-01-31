package org.mesik.review.cache;

import org.mesik.review.dto.response.PageInfo;
import org.mesik.review.dto.response.ReviewDTO;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public record ReviewListCache(
        String restaurantId,
        int page,
        List<ReviewDTO> reviews,
        PageInfo pageInfo,
        LocalDateTime cachedAt
) implements Serializable {

    public static ReviewListCache of(
            String restaurantId,
            int page,
            List<ReviewDTO> reviews,
            PageInfo pageInfo) {
        return new ReviewListCache(
                restaurantId,
                page,
                reviews,
                pageInfo,
                LocalDateTime.now()
        );
    }

    public static ReviewListCache empty(String restaurantId, int page, int size) {
        return new ReviewListCache(
                restaurantId,
                page,
                List.of(),
                PageInfo.of(page, size, 0),
                LocalDateTime.now()
        );
    }
}
