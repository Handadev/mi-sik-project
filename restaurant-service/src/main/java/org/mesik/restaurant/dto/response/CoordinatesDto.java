package org.mesik.restaurant.dto.response;

import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

public record CoordinatesDto(
        double longitude,
        double latitude
) {

    public static CoordinatesDto from(GeoJsonPoint point) {
        if (point == null) {
            return null;
        }
        return new CoordinatesDto(point.getX(), point.getY());
    }
}
