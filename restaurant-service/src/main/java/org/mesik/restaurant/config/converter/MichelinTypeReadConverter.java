package org.mesik.restaurant.config.converter;

import org.mesik.restaurant.domain.enums.MichelinType;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
public class MichelinTypeReadConverter implements Converter<String, MichelinType> {

    @Override
    public MichelinType convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }

        // enum 이름으로 변환 시도
        try {
            return MichelinType.valueOf(source);
        } catch (IllegalArgumentException ignored) {
            // 다양한 형식 처리
        }

        String normalized = source.toUpperCase().trim();

        // "THREE_STAR", "TWO_STAR", "ONE_STAR" 형식
        if (normalized.contains("THREE") || normalized.contains("3")) {
            return MichelinType.THREE_STAR;
        }
        if (normalized.contains("TWO") || normalized.equals("2") || normalized.contains("STAR_2")) {
            return MichelinType.TWO_STAR;
        }
        if (normalized.contains("ONE") || normalized.equals("1") || normalized.contains("STAR_1")) {
            return MichelinType.ONE_STAR;
        }

        // "selected", "bib_gourmand" 등 미슐랭 등급이 아닌 값은 null 반환
        return null;
    }
}
