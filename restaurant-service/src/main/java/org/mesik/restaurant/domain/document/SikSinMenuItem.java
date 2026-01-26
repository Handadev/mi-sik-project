package org.mesik.restaurant.domain.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SikSinMenuItem {

    private String menuNm;
    private Integer price;
}
