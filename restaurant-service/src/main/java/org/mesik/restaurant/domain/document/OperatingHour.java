package org.mesik.restaurant.domain.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperatingHour {

    private String open;
    private String close;
    private String openWeekend;
    private String closeWeekend;
    private String dayOff;
}
