package org.mesik.restaurant.domain.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CpId {

    private Long blueRibbonId;
    private Long sikSinId;
    private Long michelinId;
}
