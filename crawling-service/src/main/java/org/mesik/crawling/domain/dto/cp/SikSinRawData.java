package org.mesik.crawling.domain.dto.cp;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "sikSin")
public record SikSinRawData(
        @Id Long id,
        String pname,
        String addr,
        String addr2,
        Double lat,
        Double lng,
        Integer bestOrd,
        Double score,
        String hpSchCateNm,
        String parkingYn,
        String valletYn,
        List<MenuItem> menu,
        String province
) {
    public record MenuItem(
            String menuNm,
            Long price
    ) {}
}
