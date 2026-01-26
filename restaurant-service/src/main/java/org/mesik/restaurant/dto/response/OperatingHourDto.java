package org.mesik.restaurant.dto.response;

import org.mesik.restaurant.domain.document.OperatingHour;

public record OperatingHourDto(
        String open,
        String close,
        String openWeekend,
        String closeWeekend,
        String dayOff
) {

    public static OperatingHourDto from(OperatingHour operatingHour) {
        if (operatingHour == null) {
            return null;
        }
        return new OperatingHourDto(
                operatingHour.getOpen(),
                operatingHour.getClose(),
                operatingHour.getOpenWeekend(),
                operatingHour.getCloseWeekend(),
                operatingHour.getDayOff()
        );
    }
}
