package org.mesik.crawling.domain.dto.cp;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Document(collection = "michelin")
public record MichelinRawData(
        @Id Long id,
        String name,
        @Field("_geoloc") GeoLoc geoloc,
        City city,
        List<Cuisine> cuisines,
        @Field("michelin_award") String michelinAward,
        @Field("green_star") String greenStar,
        String url
) {
    public record GeoLoc(
            Double lat,
            Double lng
    ) {}

    public record City(
            String name
    ) {}

    public record Cuisine(
            String label
    ) {}
}
