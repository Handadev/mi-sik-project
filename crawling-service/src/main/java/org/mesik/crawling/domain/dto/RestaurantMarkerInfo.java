package org.mesik.crawling.domain.dto;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.mesik.crawling.domain.entity.Restaurant;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record RestaurantMarkerInfo(
        String id,
        String name,
        String address,
        double lat,
        double lng,
        List<String> foodTypes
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
        return map;
    }

    public static RestaurantMarkerInfo fromMap(Map<String, String> map) {
        return new RestaurantMarkerInfo(
                map.get("id"),
                map.get("name"),
                map.get("address"),
                Double.parseDouble(map.get("lat")),
                Double.parseDouble(map.get("lng")),
                jsonToFoodTypes(map.get("foodTypes"))
        );
    }

    public static RestaurantMarkerInfo fromRestaurant(Restaurant restaurant) {
        double lat = 0.0;
        double lng = 0.0;
        if (restaurant.getCoordinates() != null) {
            lat = restaurant.getCoordinates().getY();
            lng = restaurant.getCoordinates().getX();
        }

        List<String> foodTypes = restaurant.getFoodTypes() != null
                ? restaurant.getFoodTypes()
                : Collections.emptyList();

        return new RestaurantMarkerInfo(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getNormalizedAddress(),
                lat,
                lng,
                foodTypes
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
}
