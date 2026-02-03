package org.mesik.restaurant.config.converter;

import org.mesik.restaurant.domain.enums.Province;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
public class ProvinceReadConverter implements Converter<String, Province> {

    @Override
    public Province convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }

        // enum 이름으로 변환 시도
        try {
            return Province.valueOf(source);
        } catch (IllegalArgumentException ignored) {
            // 한글 이름으로 검색
            Province province = Province.findByKoreanName(source);
            if (province != null) {
                return province;
            }
        }

        return null;
    }
}
