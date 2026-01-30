package org.mesik.crawling.converter;

import lombok.RequiredArgsConstructor;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.domain.dto.cp.MichelinRawData;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.domain.enums.MainCategory;
import org.mesik.crawling.service.CategoryMappingService;
import org.mesik.crawling.util.AddressNormalizer;
import org.mesik.crawling.util.H3IndexGenerator;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class MichelinConverter implements RestaurantConverter<MichelinRawData> {

    private final H3IndexGenerator h3IndexGenerator;
    private final AddressNormalizer addressNormalizer;
    private final CategoryMappingService categoryMappingService;

    @Override
    public CpType getCpType() {
        return CpType.MICHELIN;
    }

    @Override
    public Restaurant convert(MichelinRawData rawData) {
        if (rawData == null) {
            return null;
        }

        Restaurant.CpId cpId = Restaurant.CpId.builder()
                .michelinId(rawData.id())
                .build();

        String city = rawData.city() != null ? rawData.city().name() : null;
        String province = normalizeCity(city);

        GeoJsonPoint coordinates = null;
        Restaurant.H3Index h3Index = null;
        if (rawData.geoloc() != null && rawData.geoloc().lat() != null && rawData.geoloc().lng() != null) {
            coordinates = new GeoJsonPoint(rawData.geoloc().lng(), rawData.geoloc().lat());
            h3Index = h3IndexGenerator.generate(rawData.geoloc().lat(), rawData.geoloc().lng());
        }

        Restaurant.MichelinScore michelinScore = Restaurant.MichelinScore.builder()
                .michelinType(rawData.michelinAward())
                .isGreenStar(rawData.greenStar() != null && !rawData.greenStar().isBlank())
                .build();

        List<String> foodTypes = null;
        if (rawData.cuisines() != null) {
            foodTypes = rawData.cuisines().stream()
                    .map(MichelinRawData.Cuisine::label)
                    .collect(Collectors.toList());
        }

        MainCategory mainCategory = categoryMappingService.determineMainCategory(foodTypes);

        Restaurant.Site site = Restaurant.Site.builder()
                .michelinSite(rawData.url())
                .build();

        return Restaurant.builder()
                .id(UUID.randomUUID().toString())
                .cpId(cpId)
                .name(rawData.name())
                .normalizedAddress(addressNormalizer.normalize(null))
                .coordinates(coordinates)
                .site(site)
                .foodTypes(foodTypes)
                .mainCategory(mainCategory)
                .province(province)
                .score(Restaurant.Score.builder()
                        .michelinScore(michelinScore)
                        .build())
                .h3Index(h3Index)
                .build();
    }

    @Override
    @SuppressWarnings("unchecked")
    public MichelinRawData fromDocument(Map<String, Object> document) {
        if (document == null) {
            return null;
        }

        Long id = document.get("_id") instanceof Number num ? num.longValue() : null;
        String name = (String) document.get("name");
        String michelinAward = (String) document.get("michelin_award");
        String greenStar = (String) document.get("green_star");
        String url = (String) document.get("url");

        MichelinRawData.GeoLoc geoloc = null;
        Map<String, Object> geolocMap = (Map<String, Object>) document.get("_geoloc");
        if (geolocMap != null) {
            geoloc = new MichelinRawData.GeoLoc(
                    toDouble(geolocMap.get("lat")),
                    toDouble(geolocMap.get("lng")));
        }

        MichelinRawData.City city = null;
        Map<String, Object> cityMap = (Map<String, Object>) document.get("city");
        if (cityMap != null) {
            city = new MichelinRawData.City((String) cityMap.get("name"));
        }

        List<MichelinRawData.Cuisine> cuisines = null;
        List<Map<String, Object>> cuisinesList = (List<Map<String, Object>>) document.get("cuisines");
        if (cuisinesList != null) {
            cuisines = cuisinesList.stream()
                    .map(c -> new MichelinRawData.Cuisine((String) c.get("label")))
                    .collect(Collectors.toList());
        }

        return new MichelinRawData(id, name, geoloc, city, cuisines, michelinAward, greenStar, url);
    }

    private String normalizeCity(String city) {
        if (city == null) return null;
        city = city.toLowerCase();
        if (city.contains("seoul")) return "SEOUL";
        if (city.contains("busan")) return "BUSAN";
        if (city.contains("incheon")) return "INCHEON";
        if (city.contains("daegu")) return "DAEGU";
        if (city.contains("gwangju")) return "GWANGJU";
        if (city.contains("daejeon")) return "DAEJEON";
        if (city.contains("ulsan")) return "ULSAN";
        if (city.contains("sejong")) return "SEJONG";
        if (city.contains("gyeonggi")) return "GYEONGGI";
        if (city.contains("gangwon")) return "GANGWON";
        if (city.contains("jeju")) return "JEJU";
        return city.toUpperCase();
    }

    private Double toDouble(Object value) {
        if (value == null) return null;
        if (value instanceof Number num) return num.doubleValue();
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
