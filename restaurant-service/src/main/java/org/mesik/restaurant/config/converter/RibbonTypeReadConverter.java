package org.mesik.restaurant.config.converter;

import org.mesik.restaurant.domain.enums.RibbonType;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
public class RibbonTypeReadConverter implements Converter<String, RibbonType> {

    @Override
    public RibbonType convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }

        // enum 이름으로 변환 시도
        try {
            return RibbonType.valueOf(source);
        } catch (IllegalArgumentException ignored) {
            // 다양한 형식 처리
        }

        String normalized = source.toUpperCase().trim();

        // "RIBBON_THREE", "RIBBON_TWO", "RIBBON_ONE" 형식
        if (normalized.contains("THREE") || normalized.contains("3")) {
            return RibbonType.RIBBON_THREE;
        }
        if (normalized.contains("TWO") || normalized.contains("2")) {
            return RibbonType.RIBBON_TWO;
        }
        if (normalized.contains("ONE") || normalized.contains("1")) {
            return RibbonType.RIBBON_ONE;
        }

        return null;
    }
}
