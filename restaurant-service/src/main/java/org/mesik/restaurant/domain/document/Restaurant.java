package org.mesik.restaurant.domain.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.mesik.restaurant.domain.enums.MainCategory;
import org.mesik.restaurant.domain.enums.ParkingStatus;
import org.mesik.restaurant.domain.enums.Province;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "restaurant")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Restaurant {

    @Id
    private String id;

    private CpId cpId;

    @TextIndexed
    private String name;

    private String address;

    @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
    private GeoJsonPoint coordinates;

    private String phone;

    private Site site;

    @Indexed
    private List<String> foodTypes;

    @Indexed
    private MainCategory mainCategory;

    private ParkingStatus parkingYn;

    private ParkingStatus valetYn;

    @Indexed
    private Province province;

    private Score score;

    private OperatingHour operatingHour;

    private H3Index h3Index;

    private Menu menu;

    @Indexed
    private Double avgRating;

    private Long reviewCount;

    private LocalDateTime ratingUpdatedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
