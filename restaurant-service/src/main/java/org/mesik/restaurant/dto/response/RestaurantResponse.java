package org.mesik.restaurant.dto.response;

import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.domain.enums.MainCategory;
import org.mesik.restaurant.domain.enums.ParkingStatus;
import org.mesik.restaurant.domain.enums.Province;

import java.time.LocalDateTime;
import java.util.List;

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
}
