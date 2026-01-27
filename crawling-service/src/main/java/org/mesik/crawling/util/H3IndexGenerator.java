package org.mesik.crawling.util;

import com.uber.h3core.H3Core;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.domain.entity.Restaurant;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class H3IndexGenerator {

    private final H3Core h3;

    public H3IndexGenerator() {
        try {
            this.h3 = H3Core.newInstance();
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize H3Core", e);
        }
    }

    public Restaurant.H3Index generate(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            log.debug("Cannot generate H3 index: coordinates are null");
            return null;
        }

        try {
            return Restaurant.H3Index.builder()
                    .resFive(h3.latLngToCellAddress(latitude, longitude, 5))
                    .resSix(h3.latLngToCellAddress(latitude, longitude, 6))
                    .resSeven(h3.latLngToCellAddress(latitude, longitude, 7))
                    .resEight(h3.latLngToCellAddress(latitude, longitude, 8))
                    .build();
        } catch (Exception e) {
            log.warn("Failed to generate H3 index for lat={}, lng={}: {}", latitude, longitude, e.getMessage());
            return null;
        }
    }

    public String generateAtResolution(Double latitude, Double longitude, int resolution) {
        if (latitude == null || longitude == null) {
            return null;
        }

        try {
            return h3.latLngToCellAddress(latitude, longitude, resolution);
        } catch (Exception e) {
            log.warn("Failed to generate H3 index at resolution {} for lat={}, lng={}: {}",
                    resolution, latitude, longitude, e.getMessage());
            return null;
        }
    }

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
}
