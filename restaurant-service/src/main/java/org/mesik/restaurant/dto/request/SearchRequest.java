package org.mesik.restaurant.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record SearchRequest(
        @Size(min = 2, max = 100, message = "검색어는 2자 이상 100자 이하이어야 합니다")
        String q,

        String category,

        String mainCategory,

        String province,

        @DecimalMin(value = "0.0", message = "최소 평점은 0 이상이어야 합니다")
        @DecimalMax(value = "5.0", message = "최소 평점은 5 이하이어야 합니다")
        Double minRating,

        String sort,

        @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다")
        Integer page,

        @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다")
        @Max(value = 100, message = "페이지 크기는 100 이하이어야 합니다")
        Integer size
) {
    public SearchRequest {
        if (page == null) page = 0;
        if (size == null) size = 20;
        if (sort == null) sort = "rating";
    }
}
