package org.mesik.user.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteStatusResponse {

    private String restaurantId;
    private boolean isFavorite;

    public static FavoriteStatusResponse of(String restaurantId, boolean isFavorite) {
        return FavoriteStatusResponse.builder()
                .restaurantId(restaurantId)
                .isFavorite(isFavorite)
                .build();
    }
}
