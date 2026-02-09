package org.mesik.restaurant.dto.response;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.domain.enums.MainCategory;
import org.mesik.restaurant.domain.enums.MichelinType;
import org.mesik.restaurant.domain.enums.ParkingStatus;
import org.mesik.restaurant.domain.enums.Province;
import org.mesik.restaurant.domain.enums.RibbonType;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public record RestaurantResponse(
        String id,
        String name,
        String address,
        CoordinatesDto coordinates,
        String phone,
        List<String> foodTypes,
        MainCategory mainCategory,
        String mainCategoryLabel,
        ParkingStatus parkingYn,
        ParkingStatus valetYn,
        Province province,
        ScoreDto score,
        OperatingHourDto operatingHour,
        MenuResponse menu,
        Double avgRating,
        Long reviewCount,
        Double distance,
        LocalDateTime createdAt
) {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static RestaurantResponse from(Restaurant restaurant) {
        return from(restaurant, null);
    }

    public static RestaurantResponse from(Restaurant restaurant, Double distance) {
        MainCategory mainCat = restaurant.getMainCategory();
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                CoordinatesDto.from(restaurant.getCoordinates()),
                restaurant.getPhone(),
                restaurant.getFoodTypes(),
                mainCat,
                mainCat != null ? mainCat.getLabel() : null,
                restaurant.getParkingYn(),
                restaurant.getValetYn(),
                restaurant.getProvince(),
                ScoreDto.from(restaurant.getScore()),
                OperatingHourDto.from(restaurant.getOperatingHour()),
                MenuResponse.from(restaurant.getMenu()),
                restaurant.getAvgRating(),
                restaurant.getReviewCount(),
                distance,
                restaurant.getCreatedAt()
        );
    }

    /**
     * Valkey restaurant:detail:{id} Hash에서 RestaurantResponse로 변환합니다.
     * crawling-service가 적재한 Hash 필드 구조에 맞춰 파싱합니다.
     *
     * @param detailMap Hash 필드 맵 (id, name, address, lat, lng, foodTypes, ...)
     * @return RestaurantResponse
     */
    public static RestaurantResponse fromDetailMap(Map<String, String> detailMap) {
        String id = detailMap.get("id");
        String name = detailMap.get("name");
        String address = detailMap.get("address");
        double lat = Double.parseDouble(detailMap.get("lat"));
        double lng = Double.parseDouble(detailMap.get("lng"));

        List<String> foodTypes = jsonToFoodTypes(detailMap.get("foodTypes"));
        MainCategory mainCat = parseMainCategory(detailMap.get("mainCategory"));

        ScoreDto score = buildScoreDto(detailMap);
        Double avgRating = parseDouble(detailMap.get("avgRating"));
        Long reviewCount = parseLong(detailMap.get("reviewCount"));

        return new RestaurantResponse(
                id,
                name,
                address,
                new CoordinatesDto(lng, lat),
                null,       // phone - detail Hash에 미포함
                foodTypes,
                mainCat,
                mainCat != null ? mainCat.getLabel() : null,
                null,       // parkingYn
                null,       // valetYn
                null,       // province
                score,
                null,       // operatingHour
                null,       // menu
                avgRating,
                reviewCount,
                null,       // distance
                null        // createdAt
        );
    }

    private static ScoreDto buildScoreDto(Map<String, String> map) {
        ScoreDto.BlueRibbonScoreDto blueRibbon = buildBlueRibbonScore(map.get("ribbonCount"));
        ScoreDto.SikSinScoreDto sikSin = buildSikSinScore(
                map.get("sikSinCount"), map.get("userScore"));
        ScoreDto.MichelinScoreDto michelin = buildMichelinScore(
                map.get("michelinType"), map.get("isGreenStar"));

        if (blueRibbon == null && sikSin == null && michelin == null) {
            return null;
        }
        return new ScoreDto(blueRibbon, sikSin, michelin);
    }

    private static ScoreDto.BlueRibbonScoreDto buildBlueRibbonScore(String ribbonCountStr) {
        if (ribbonCountStr == null || ribbonCountStr.isEmpty()) return null;
        try {
            int count = Integer.parseInt(ribbonCountStr);
            RibbonType ribbonType = switch (count) {
                case 1 -> RibbonType.RIBBON_ONE;
                case 2 -> RibbonType.RIBBON_TWO;
                case 3 -> RibbonType.RIBBON_THREE;
                default -> null;
            };
            if (ribbonType == null) return null;
            return new ScoreDto.BlueRibbonScoreDto(ribbonType, ribbonType.getDescription());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static ScoreDto.SikSinScoreDto buildSikSinScore(String sikSinCountStr, String userScoreStr) {
        Integer sikSinCount = parseInteger(sikSinCountStr);
        Double userScore = parseDouble(userScoreStr);
        if (sikSinCount == null && userScore == null) return null;
        return new ScoreDto.SikSinScoreDto(sikSinCount, userScore);
    }

    private static ScoreDto.MichelinScoreDto buildMichelinScore(String michelinTypeStr, String isGreenStarStr) {
        if (michelinTypeStr == null || michelinTypeStr.isEmpty()) return null;
        try {
            MichelinType michelinType = MichelinType.valueOf(michelinTypeStr);
            Boolean isGreenStar = parseBoolean(isGreenStarStr);
            return new ScoreDto.MichelinScoreDto(michelinType, michelinType.getDescription(), isGreenStar);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static List<String> jsonToFoodTypes(String json) {
        if (json == null || json.isEmpty() || "[]".equals(json)) {
            return Collections.emptyList();
        }
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            return Collections.emptyList();
        }
    }

    private static MainCategory parseMainCategory(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return MainCategory.valueOf(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static Long parseLong(String value) {
        if (value == null || value.isEmpty()) return null;
        try { return Long.parseLong(value); } catch (NumberFormatException e) { return null; }
    }

    private static Integer parseInteger(String value) {
        if (value == null || value.isEmpty()) return null;
        try { return Integer.parseInt(value); } catch (NumberFormatException e) { return null; }
    }

    private static Double parseDouble(String value) {
        if (value == null || value.isEmpty()) return null;
        try { return Double.parseDouble(value); } catch (NumberFormatException e) { return null; }
    }

    private static Boolean parseBoolean(String value) {
        if (value == null || value.isEmpty()) return null;
        return Boolean.parseBoolean(value);
    }
}
