package org.mesik.user.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.mesik.user.domain.entity.Favorite;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteDTO {

    private Long id;
    private String restaurantId;
    private LocalDateTime createdAt;

    public static FavoriteDTO from(Favorite favorite) {
        return FavoriteDTO.builder()
                .id(favorite.getId())
                .restaurantId(favorite.getRestaurantId())
                .createdAt(favorite.getCreatedAt())
                .build();
    }
}
