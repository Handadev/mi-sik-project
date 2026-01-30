package org.mesik.restaurant.dto.response;

import org.mesik.restaurant.domain.enums.MainCategory;

import java.util.List;

public record MainCategoryResponse(
        List<MainCategoryItem> categories
) {

    public record MainCategoryItem(
            String code,
            String label,
            long count
    ) {
        public static MainCategoryItem of(MainCategory category, long count) {
            return new MainCategoryItem(category.getCode(), category.getLabel(), count);
        }
    }

    public static MainCategoryResponse of(List<MainCategoryItem> categories) {
        return new MainCategoryResponse(categories);
    }
}
