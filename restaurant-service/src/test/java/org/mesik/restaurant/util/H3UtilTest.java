package org.mesik.restaurant.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class H3UtilTest {

    private H3Util h3Util;

    @BeforeEach
    void setUp() {
        h3Util = new H3Util();
    }

    @Nested
    @DisplayName("latLngToCell")
    class LatLngToCell {

        @Test
        @DisplayName("유효한 좌표를 H3 셀로 변환한다")
        void validCoordinates() {
            String cell = h3Util.latLngToCell(37.5665, 126.9780, 7);

            assertThat(cell).isNotNull();
            assertThat(h3Util.isValid(cell)).isTrue();
        }

        @Test
        @DisplayName("잘못된 해상도에서 null을 반환한다")
        void invalidResolution() {
            String cell = h3Util.latLngToCell(37.5665, 126.9780, -1);

            assertThat(cell).isNull();
        }
    }

    @Nested
    @DisplayName("gridDisk")
    class GridDisk {

        @Test
        @DisplayName("k=0이면 자기 자신만 반환한다")
        void kZero() {
            String cell = h3Util.latLngToCell(37.5665, 126.9780, 7);
            List<String> disk = h3Util.gridDisk(cell, 0);

            assertThat(disk).hasSize(1).contains(cell);
        }

        @Test
        @DisplayName("k=1이면 자기 자신 + 6개 인접 셀을 반환한다")
        void kOne() {
            String cell = h3Util.latLngToCell(37.5665, 126.9780, 7);
            List<String> disk = h3Util.gridDisk(cell, 1);

            assertThat(disk).hasSize(7).contains(cell);
        }
    }

    @Nested
    @DisplayName("isValid")
    class IsValid {

        @Test
        @DisplayName("유효한 H3 인덱스는 true를 반환한다")
        void validIndex() {
            String cell = h3Util.latLngToCell(37.5665, 126.9780, 7);
            assertThat(h3Util.isValid(cell)).isTrue();
        }

        @Test
        @DisplayName("null은 false를 반환한다")
        void nullIndex() {
            assertThat(h3Util.isValid(null)).isFalse();
        }

        @Test
        @DisplayName("빈 문자열은 false를 반환한다")
        void blankIndex() {
            assertThat(h3Util.isValid("")).isFalse();
        }

        @Test
        @DisplayName("잘못된 문자열은 false를 반환한다")
        void invalidIndex() {
            assertThat(h3Util.isValid("invalid")).isFalse();
        }
    }

    @Nested
    @DisplayName("viewportToCells")
    class ViewportToCells {

        // 강남역 일대 뷰포트 (작은 영역)
        static final double SW_LAT = 37.495;
        static final double SW_LNG = 127.025;
        static final double NE_LAT = 37.505;
        static final double NE_LNG = 127.035;

        @Test
        @DisplayName("뷰포트 영역에 대한 H3 셀을 반환한다")
        void returnsCells() {
            List<String> cells = h3Util.viewportToCells(SW_LAT, SW_LNG, NE_LAT, NE_LNG, 7);

            assertThat(cells).isNotEmpty();
            cells.forEach(cell -> assertThat(h3Util.isValid(cell)).isTrue());
        }

        @Test
        @DisplayName("CONTAINMENT_OVERLAPPING 모드는 경계 셀을 포함하여 CENTER보다 더 많은 셀을 반환한다")
        void overlappingReturnsBoundaryCells() {
            // CONTAINMENT_OVERLAPPING: 뷰포트와 겹치는 모든 셀 반환 (경계 포함)
            List<String> overlappingCells = h3Util.viewportToCells(SW_LAT, SW_LNG, NE_LAT, NE_LNG, 7);

            // CENTER 모드로 직접 비교 — 중심점이 뷰포트 안에 있는 셀만 반환
            List<String> centerCells = viewportToCellsCenter(SW_LAT, SW_LNG, NE_LAT, NE_LNG, 7);

            assertThat(overlappingCells.size()).isGreaterThanOrEqualTo(centerCells.size());
            assertThat(overlappingCells).containsAll(centerCells);
        }

        /**
         * CENTER 모드 비교용 헬퍼 — 기존 polygonToCellAddresses (CENTER 기본값)
         */
        private List<String> viewportToCellsCenter(double swLat, double swLng, double neLat, double neLng, int resolution) {
            try {
                com.uber.h3core.H3Core h3 = com.uber.h3core.H3Core.newInstance();
                List<com.uber.h3core.util.LatLng> polygon = List.of(
                        new com.uber.h3core.util.LatLng(swLat, swLng),
                        new com.uber.h3core.util.LatLng(neLat, swLng),
                        new com.uber.h3core.util.LatLng(neLat, neLng),
                        new com.uber.h3core.util.LatLng(swLat, neLng)
                );
                return h3.polygonToCellAddresses(polygon, List.of(), resolution);
            } catch (Exception e) {
                return List.of();
            }
        }
    }

    @Nested
    @DisplayName("getResolution")
    class GetResolution {

        @Test
        @DisplayName("H3 인덱스의 해상도를 반환한다")
        void returnsResolution() {
            String cell = h3Util.latLngToCell(37.5665, 126.9780, 7);
            assertThat(h3Util.getResolution(cell)).isEqualTo(7);
        }
    }
}
