package org.mesik.restaurant.config.converter;

import org.mesik.restaurant.domain.enums.RibbonType;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

/**
 * MongoDB에 저장된 블루리본 타입 문자열을 RibbonType enum으로 변환
 *
 * 실제 저장된 값:
 * - RIBBON_ONE → RIBBON_ONE (리본 1개)
 * - RIBBON_TWO → RIBBON_TWO (리본 2개)
 * - RIBBON_THREE → RIBBON_THREE (리본 3개)
 */
@ReadingConverter
public class RibbonTypeReadConverter implements Converter<String, RibbonType> {

    @Override
    public RibbonType convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }

        return switch (source) {
            case "RIBBON_ONE" -> RibbonType.RIBBON_ONE;
            case "RIBBON_TWO" -> RibbonType.RIBBON_TWO;
            case "RIBBON_THREE" -> RibbonType.RIBBON_THREE;
            default -> null;
        };
    }
}
