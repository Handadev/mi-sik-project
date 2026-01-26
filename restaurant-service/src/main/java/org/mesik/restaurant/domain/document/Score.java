package org.mesik.restaurant.domain.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.mesik.restaurant.domain.enums.MichelinType;
import org.mesik.restaurant.domain.enums.RibbonType;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Score {

    private BlueRibbonScore blueRibbonScore;
    private SikSinScore sikSinScore;
    private MichelinScore michelinScore;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BlueRibbonScore {
        private RibbonType ribbonCount;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SikSinScore {
        private Integer sikSinCount;
        private Double userScore;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MichelinScore {
        private MichelinType michelinType;
        private Boolean isGreenStar;
    }
}
