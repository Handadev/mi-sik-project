package org.mesik.restaurant.util;

import com.uber.h3core.H3Core;
import com.uber.h3core.PolygonToCellsFlags;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

/**
 * H3 지리공간 인덱싱 유틸리티.
 */
@Slf4j
@Component
public class H3Util {

    private final H3Core h3;

    public H3Util() {
        try {
            this.h3 = H3Core.newInstance();
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize H3Core", e);
        }
    }

    /**
     * 위경도를 지정된 해상도의 H3 인덱스로 변환합니다.
     *
     * @param latitude   위도
     * @param longitude  경도
     * @param resolution H3 해상도 (0-15)
     * @return H3 인덱스 문자열
     */
    public String latLngToCell(double latitude, double longitude, int resolution) {
        try {
            return h3.latLngToCellAddress(latitude, longitude, resolution);
        } catch (Exception e) {
            log.warn("Failed to generate H3 index at resolution {} for lat={}, lng={}: {}",
                    resolution, latitude, longitude, e.getMessage());
            return null;
        }
    }

    /**
     * H3 셀과 인접 셀의 인덱스를 반환합니다 (k-ring).
     *
     * @param h3Index H3 인덱스
     * @param k       거리 (0=자기 자신, 1=인접 셀, ...)
     * @return H3 인덱스 목록
     */
    public List<String> gridDisk(String h3Index, int k) {
        try {
            return h3.gridDisk(h3Index, k);
        } catch (Exception e) {
            log.warn("Failed to get grid disk for h3={}, k={}: {}", h3Index, k, e.getMessage());
            return List.of(h3Index);
        }
    }

    /**
     * H3 인덱스의 유효성을 검사합니다.
     *
     * @param h3Index H3 인덱스
     * @return 유효하면 true
     */
    public boolean isValid(String h3Index) {
        if (h3Index == null || h3Index.isBlank()) {
            return false;
        }
        try {
            return h3.isValidCell(h3Index);
        } catch (Exception e) {
            log.debug("Invalid H3 index format: {}", h3Index);
            return false;
        }
    }

    /**
     * 뷰포트 영역을 커버하는 H3 셀 목록을 반환합니다.
     *
     * @param swLat      남서쪽 위도
     * @param swLng      남서쪽 경도
     * @param neLat      북동쪽 위도
     * @param neLng      북동쪽 경도
     * @param resolution H3 해상도 (0-15)
     * @return H3 인덱스 목록
     */
    public List<String> viewportToCells(double swLat, double swLng, double neLat, double neLng, int resolution) {
        try {
            // 뷰포트 꼭짓점을 LatLng 리스트로 생성
            List<com.uber.h3core.util.LatLng> polygon = List.of(
                    new com.uber.h3core.util.LatLng(swLat, swLng),
                    new com.uber.h3core.util.LatLng(neLat, swLng),
                    new com.uber.h3core.util.LatLng(neLat, neLng),
                    new com.uber.h3core.util.LatLng(swLat, neLng)
            );
            return h3.polygonToCellAddressesExperimental(polygon, List.of(), resolution, PolygonToCellsFlags.containment_overlapping);
        } catch (Exception e) {
            log.warn("Failed to convert viewport to H3 cells: sw({},{}), ne({},{}), res={}: {}",
                    swLat, swLng, neLat, neLng, resolution, e.getMessage());
            return List.of();
        }
    }

    /**
     * 지도 줌 레벨을 H3 해상도로 변환합니다.
     *
     * @param zoom 지도 줌 레벨
     * @return H3 해상도 (5-8)
     */
    public static int zoomToResolution(int zoom) {
        if (zoom <= 9) return 5;
        if (zoom <= 12) return 6;
        if (zoom <= 14) return 7;
        return 8;
    }

    /**
     * H3 인덱스의 해상도를 반환합니다.
     *
     * @param h3Index H3 인덱스
     * @return 해상도 (0-15)
     */
    public int getResolution(String h3Index) {
        try {
            return h3.getResolution(h3Index);
        } catch (Exception e) {
            log.warn("Failed to get resolution for h3={}: {}", h3Index, e.getMessage());
            return -1;
        }
    }
}
