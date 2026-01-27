package org.mesik.crawling.domain.dto.cp;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "blueRibbon")
public record BlueRibbonRawData(
        @Id Long id,
        HeaderInfo headerInfo,
        DefaultInfo defaultInfo,
        Juso juso,
        Gps gps,
        StatusInfo statusInfo,
        List<String> foodTypes
) {
    public record HeaderInfo(
            String nameKR,
            String ribbonType
    ) {}

    public record DefaultInfo(
            String phone,
            String website,
            String websiteInstagram
    ) {}

    public record Juso(
            String roadAddrPart1,
            String jibunAddr,
            String siNm
    ) {}

    public record Gps(
            Double latitude,
            Double longitude
    ) {}

    public record StatusInfo(
            String parking,
            String menu
    ) {}
}
