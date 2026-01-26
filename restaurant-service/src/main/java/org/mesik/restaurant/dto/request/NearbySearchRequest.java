package org.mesik.restaurant.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record NearbySearchRequest(
        @NotNull(message = "위도는 필수입니다")
        @DecimalMin(value = "-90.0", message = "위도는 -90 이상이어야 합니다")
        @DecimalMax(value = "90.0", message = "위도는 90 이하이어야 합니다")
        Double lat,

        @NotNull(message = "경도는 필수입니다")
        @DecimalMin(value = "-180.0", message = "경도는 -180 이상이어야 합니다")
        @DecimalMax(value = "180.0", message = "경도는 180 이하이어야 합니다")
        Double lng,

        @Min(value = 100, message = "반경은 최소 100m 이상이어야 합니다")
        @Max(value = 10000, message = "반경은 최대 10km 이하이어야 합니다")
        Integer radius,

        String category,

        @DecimalMin(value = "0.0", message = "최소 평점은 0 이상이어야 합니다")
        @DecimalMax(value = "5.0", message = "최소 평점은 5 이하이어야 합니다")
        Double minRating,

        String priceRange,

        String sort,

        @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다")
        Integer page,

        @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다")
        @Max(value = 100, message = "페이지 크기는 100 이하이어야 합니다")
        Integer size
) {
    public NearbySearchRequest {
        if (radius == null) radius = 1000;
        if (page == null) page = 0;
        if (size == null) size = 20;
        if (sort == null) sort = "distance";
    }
}
