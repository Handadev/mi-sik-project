package org.mesik.restaurant.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ViewportSearchRequest(
        @NotNull(message = "남서쪽 위도는 필수입니다")
        @DecimalMin(value = "-90.0", message = "위도는 -90 이상이어야 합니다")
        @DecimalMax(value = "90.0", message = "위도는 90 이하이어야 합니다")
        Double swLat,

        @NotNull(message = "남서쪽 경도는 필수입니다")
        @DecimalMin(value = "-180.0", message = "경도는 -180 이상이어야 합니다")
        @DecimalMax(value = "180.0", message = "경도는 180 이하이어야 합니다")
        Double swLng,

        @NotNull(message = "북동쪽 위도는 필수입니다")
        @DecimalMin(value = "-90.0", message = "위도는 -90 이상이어야 합니다")
        @DecimalMax(value = "90.0", message = "위도는 90 이하이어야 합니다")
        Double neLat,

        @NotNull(message = "북동쪽 경도는 필수입니다")
        @DecimalMin(value = "-180.0", message = "경도는 -180 이상이어야 합니다")
        @DecimalMax(value = "180.0", message = "경도는 180 이하이어야 합니다")
        Double neLng,

        @Min(value = 1, message = "줌 레벨은 1 이상이어야 합니다")
        @Max(value = 21, message = "줌 레벨은 21 이하이어야 합니다")
        Integer zoom,

        String mainCategory,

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
    public ViewportSearchRequest {
        if (zoom == null) zoom = 14;
        if (page == null) page = 0;
        if (size == null) size = 20;
        if (sort == null) sort = "rating";
    }

    public double centerLat() {
        return (swLat + neLat) / 2.0;
    }

    public double centerLng() {
        return (swLng + neLng) / 2.0;
    }
}
