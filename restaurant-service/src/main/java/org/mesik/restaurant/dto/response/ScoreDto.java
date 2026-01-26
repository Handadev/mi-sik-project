package org.mesik.restaurant.dto.response;

import org.mesik.restaurant.domain.document.Score;
import org.mesik.restaurant.domain.enums.MichelinType;
import org.mesik.restaurant.domain.enums.RibbonType;

public record ScoreDto(
        BlueRibbonScoreDto blueRibbon,
        SikSinScoreDto sikSin,
        MichelinScoreDto michelin
) {

    public record BlueRibbonScoreDto(
            RibbonType ribbonCount,
            String description
    ) {
        public static BlueRibbonScoreDto from(Score.BlueRibbonScore score) {
            if (score == null || score.getRibbonCount() == null) {
                return null;
            }
            return new BlueRibbonScoreDto(
                    score.getRibbonCount(),
                    score.getRibbonCount().getDescription()
            );
        }
    }

    public record SikSinScoreDto(
            Integer sikSinCount,
            Double userScore
    ) {
        public static SikSinScoreDto from(Score.SikSinScore score) {
            if (score == null) {
                return null;
            }
            return new SikSinScoreDto(score.getSikSinCount(), score.getUserScore());
        }
    }

    public record MichelinScoreDto(
            MichelinType michelinType,
            String description,
            Boolean isGreenStar
    ) {
        public static MichelinScoreDto from(Score.MichelinScore score) {
            if (score == null || score.getMichelinType() == null) {
                return null;
            }
            return new MichelinScoreDto(
                    score.getMichelinType(),
                    score.getMichelinType().getDescription(),
                    score.getIsGreenStar()
            );
        }
    }

    public static ScoreDto from(Score score) {
        if (score == null) {
            return null;
        }
        return new ScoreDto(
                BlueRibbonScoreDto.from(score.getBlueRibbonScore()),
                SikSinScoreDto.from(score.getSikSinScore()),
                MichelinScoreDto.from(score.getMichelinScore())
        );
    }
}
