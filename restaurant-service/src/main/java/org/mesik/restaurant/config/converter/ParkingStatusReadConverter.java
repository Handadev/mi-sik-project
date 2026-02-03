package org.mesik.restaurant.config.converter;

import org.mesik.restaurant.domain.enums.ParkingStatus;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
public class ParkingStatusReadConverter implements Converter<String, ParkingStatus> {

    @Override
    public ParkingStatus convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }

        // enum 이름으로 변환 시도
        try {
            return ParkingStatus.valueOf(source);
        } catch (IllegalArgumentException ignored) {
            // 다양한 형식 처리
        }

        String normalized = source.toUpperCase().trim();

        if (normalized.equals("AVAILABLE") || normalized.equals("Y") || normalized.equals("YES")) {
            return ParkingStatus.AVAILABLE;
        }
        if (normalized.equals("NOT_AVAILABLE") || normalized.equals("N") || normalized.equals("NO")) {
            return ParkingStatus.NOT_AVAILABLE;
        }

        return null;
    }
}
