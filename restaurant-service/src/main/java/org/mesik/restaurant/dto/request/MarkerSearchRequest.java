package org.mesik.restaurant.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 지도 마커 조회 요청 DTO.
 */
public record MarkerSearchRequest(
        @NotNull(message = "위도는 필수입니다")
        @Min(value = -90, message = "위도는 -90 이상이어야 합니다")
        @Max(value = 90, message = "위도는 90 이하여야 합니다")
        Double lat,

        @NotNull(message = "경도는 필수입니다")
        @Min(value = -180, message = "경도는 -180 이상이어야 합니다")
        @Max(value = 180, message = "경도는 180 이하여야 합니다")
        Double lng,

        @Min(value = 1, message = "줌 레벨은 1 이상이어야 합니다")
        @Max(value = 21, message = "줌 레벨은 21 이하여야 합니다")
        Integer zoom
) {
    /**
     * 줌 레벨이 없으면 기본값 12를 반환합니다.
     */
    public int getZoomOrDefault() {
        return zoom != null ? zoom : 12;
    }
}
