package org.mesik.restaurant.dto.response;

import org.mesik.restaurant.domain.document.Menu;
import org.mesik.restaurant.domain.document.SikSinMenuItem;

import java.util.Collections;
import java.util.List;

public record MenuResponse(
        String blueRibbonMenu,
        List<SikSinMenuItemDto> sikSinMenu
) {

    public record SikSinMenuItemDto(
            String menuName,
            Integer price
    ) {
        public static SikSinMenuItemDto from(SikSinMenuItem item) {
            return new SikSinMenuItemDto(item.getMenuNm(), item.getPrice());
        }
    }

    public static MenuResponse from(Menu menu) {
        if (menu == null) {
            return null;
        }

        List<SikSinMenuItemDto> sikSinMenuDtos = menu.getSikSinMenu() != null
                ? menu.getSikSinMenu().stream().map(SikSinMenuItemDto::from).toList()
                : Collections.emptyList();

        return new MenuResponse(menu.getBlueRibbonMenu(), sikSinMenuDtos);
    }
}
