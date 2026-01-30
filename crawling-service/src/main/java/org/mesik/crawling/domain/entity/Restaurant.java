package org.mesik.crawling.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.mesik.crawling.domain.enums.MainCategory;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "restaurant")
@CompoundIndex(name = "idx_cp_blue_ribbon", def = "{'cpId.blueRibbonId': 1}")
@CompoundIndex(name = "idx_cp_sik_sin", def = "{'cpId.sikSinId': 1}")
@CompoundIndex(name = "idx_cp_michelin", def = "{'cpId.michelinId': 1}")
public class Restaurant {

    @Id
    private String id;

    private CpId cpId;

    @Indexed
    private String name;

    private String address;

    private String normalizedAddress;

    @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
    private GeoJsonPoint coordinates;

    private String phone;

    private Site site;

    private List<String> foodTypes;

    @Indexed
    private MainCategory mainCategory;

    private String parkingYn;

    private String valetYn;

    @Indexed
    private String province;

    private Score score;

    private OperatingHour operatingHour;

    @Indexed
    private H3Index h3Index;

    private Menu menu;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CpId {
        private Long blueRibbonId;
        private Long sikSinId;
        private Long michelinId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Site {
        private String restaurantSite;
        private String blueRibbonSite;
        private String sikSinSite;
        private String michelinSite;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Score {
        private BlueRibbonScore blueRibbonScore;
        private SikSinScore sikSinScore;
        private MichelinScore michelinScore;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BlueRibbonScore {
        private String ribbonCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SikSinScore {
        private Integer sikSinCount;
        private Double userScore;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MichelinScore {
        private String michelinType;
        private Boolean isGreenStar;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OperatingHour {
        private String open;
        private String close;
        private String openWeekend;
        private String closeWeekend;
        private String dayOff;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class H3Index {
        private String resFive;
        private String resSix;
        private String resSeven;
        private String resEight;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Menu {
        private String blueRibbonMenu;
        private List<SikSinMenuItem> sikSinMenu;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SikSinMenuItem {
        private String menuNm;
        private Long price;
    }
}
