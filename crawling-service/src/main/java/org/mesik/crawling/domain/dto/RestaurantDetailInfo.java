package org.mesik.crawling.domain.dto;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.domain.enums.MainCategory;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record RestaurantDetailInfo(
        String id,
        String name,
        String address,
        double lat,
        double lng,
        List<String> foodTypes,
        MainCategory mainCategory,
        Long blueRibbonId,
        Long sikSinId,
        Long michelinId,
        String ribbonCount,
        Integer sikSinCount,
        Double userScore,
        String michelinType,
        Boolean isGreenStar,
        Double avgRating,
        Long reviewCount
) {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public Map<String, String> toMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("name", name);
        map.put("address", address);
        map.put("lat", String.valueOf(lat));
        map.put("lng", String.valueOf(lng));
        map.put("foodTypes", foodTypesToJson(foodTypes));
        map.put("mainCategory", mainCategory != null ? mainCategory.name() : "");
        map.put("blueRibbonId", blueRibbonId != null ? String.valueOf(blueRibbonId) : "");
        map.put("sikSinId", sikSinId != null ? String.valueOf(sikSinId) : "");
        map.put("michelinId", michelinId != null ? String.valueOf(michelinId) : "");
        map.put("ribbonCount", ribbonCount != null ? ribbonCount : "");
        map.put("sikSinCount", sikSinCount != null ? String.valueOf(sikSinCount) : "");
        map.put("userScore", userScore != null ? String.valueOf(userScore) : "");
        map.put("michelinType", michelinType != null ? michelinType : "");
        map.put("isGreenStar", isGreenStar != null ? String.valueOf(isGreenStar) : "");
        map.put("avgRating", avgRating != null ? String.valueOf(avgRating) : "");
        map.put("reviewCount", reviewCount != null ? String.valueOf(reviewCount) : "");
        return map;
    }

    public static RestaurantDetailInfo fromMap(Map<String, String> map) {
        return new RestaurantDetailInfo(
                map.get("id"),
                map.get("name"),
                map.get("address"),
                Double.parseDouble(map.get("lat")),
                Double.parseDouble(map.get("lng")),
                jsonToFoodTypes(map.get("foodTypes")),
                parseMainCategory(map.get("mainCategory")),
                parseLong(map.get("blueRibbonId")),
                parseLong(map.get("sikSinId")),
                parseLong(map.get("michelinId")),
                parseString(map.get("ribbonCount")),
                parseInteger(map.get("sikSinCount")),
                parseDouble(map.get("userScore")),
                parseString(map.get("michelinType")),
                parseBoolean(map.get("isGreenStar")),
                parseDouble(map.get("avgRating")),
                parseLong(map.get("reviewCount"))
        );
    }

    public static RestaurantDetailInfo fromRestaurant(Restaurant restaurant) {
        double lat = 0.0;
        double lng = 0.0;
        if (restaurant.getCoordinates() != null) {
            lat = restaurant.getCoordinates().getY();
            lng = restaurant.getCoordinates().getX();
        }

        List<String> foodTypes = restaurant.getFoodTypes() != null
                ? restaurant.getFoodTypes()
                : Collections.emptyList();

        Long blueRibbonId = null;
        Long sikSinId = null;
        Long michelinId = null;
        if (restaurant.getCpId() != null) {
            blueRibbonId = restaurant.getCpId().getBlueRibbonId();
            sikSinId = restaurant.getCpId().getSikSinId();
            michelinId = restaurant.getCpId().getMichelinId();
        }

        String ribbonCount = null;
        Integer sikSinCount = null;
        Double userScore = null;
        String michelinType = null;
        Boolean isGreenStar = null;
        if (restaurant.getScore() != null) {
            Restaurant.Score score = restaurant.getScore();
            if (score.getBlueRibbonScore() != null) {
                ribbonCount = score.getBlueRibbonScore().getRibbonCount();
            }
            if (score.getSikSinScore() != null) {
                sikSinCount = score.getSikSinScore().getSikSinCount();
                userScore = score.getSikSinScore().getUserScore();
            }
            if (score.getMichelinScore() != null) {
                michelinType = score.getMichelinScore().getMichelinType();
                isGreenStar = score.getMichelinScore().getIsGreenStar();
            }
        }

        return new RestaurantDetailInfo(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getNormalizedAddress(),
                lat,
                lng,
                foodTypes,
                restaurant.getMainCategory(),
                blueRibbonId,
                sikSinId,
                michelinId,
                ribbonCount,
                sikSinCount,
                userScore,
                michelinType,
                isGreenStar,
                null, // avgRating - review-service에서 관리
                null  // reviewCount - review-service에서 관리
        );
    }

    public RestaurantMarkerInfo toMarkerInfo() {
        return new RestaurantMarkerInfo(
                id, name, address, lat, lng, foodTypes, mainCategory,
                blueRibbonId, sikSinId, michelinId
        );
    }

    private static String foodTypesToJson(List<String> foodTypes) {
        if (foodTypes == null || foodTypes.isEmpty()) {
            return "[]";
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(foodTypes);
        } catch (JsonProcessingException e) {
            return "[]";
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
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return MainCategory.valueOf(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static Long parseLong(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Integer parseInteger(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Double parseDouble(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Boolean parseBoolean(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        return Boolean.parseBoolean(value);
    }

    private static String parseString(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        return value;
    }
}
