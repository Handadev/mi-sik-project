package org.mesik.restaurant.config.converter;

import org.mesik.restaurant.domain.enums.MichelinType;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

/**
 * MongoDB에 저장된 미슐랭 타입 문자열을 MichelinType enum으로 변환
 *
 * 실제 저장된 값:
 * - ONE_STAR → ONE_STAR (1스타)
 * - TWO_STARS → TWO_STAR (2스타)
 * - THREE_STARS → THREE_STAR (3스타)
 * - BIB_GOURMAND → BIB_GOURMAND (빕 구르망)
 * - selected → SELECTED (미슐랭 셀렉션)
 */
@ReadingConverter
public class MichelinTypeReadConverter implements Converter<String, MichelinType> {

    @Override
    public MichelinType convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }

        return switch (source) {
            case "ONE_STAR" -> MichelinType.ONE_STAR;
            case "TWO_STARS" -> MichelinType.TWO_STAR;
            case "THREE_STARS" -> MichelinType.THREE_STAR;
            case "BIB_GOURMAND" -> MichelinType.BIB_GOURMAND;
            case "selected" -> MichelinType.SELECTED;
            default -> null;
        };
    }
}
