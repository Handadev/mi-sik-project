package org.mesik.restaurant.domain.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Site {

    private String restaurantSite;
    private String blueRibbonSite;
    private String sikSinSite;
    private String michelinSite;
}
