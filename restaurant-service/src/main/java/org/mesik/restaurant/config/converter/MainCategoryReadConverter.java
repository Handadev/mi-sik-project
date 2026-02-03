package org.mesik.restaurant.config.converter;

import org.mesik.restaurant.domain.enums.MainCategory;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
public class MainCategoryReadConverter implements Converter<String, MainCategory> {

    @Override
    public MainCategory convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }

        // enum 이름으로 변환 시도
        try {
            return MainCategory.valueOf(source);
        } catch (IllegalArgumentException ignored) {
            // code로 검색
            return MainCategory.fromCode(source);
        }
    }
}
