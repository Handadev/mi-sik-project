package org.mesik.restaurant.dto.response;

import java.util.List;

public record CategoryResponse(
        List<CategoryItem> categories
) {

    public record CategoryItem(
            String name,
            long count
    ) {}

    public static CategoryResponse of(List<CategoryItem> categories) {
        return new CategoryResponse(categories);
    }
}
