package org.mesik.user.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteListResponse {

    private List<FavoriteDTO> favorites;
    private int page;
    private int size;
    private long totalCount;
    private int totalPages;
    private boolean hasNext;
    private boolean hasPrevious;

    public static FavoriteListResponse of(List<FavoriteDTO> favorites, int page, int size, long totalCount) {
        int totalPages = (int) Math.ceil((double) totalCount / size);
        return FavoriteListResponse.builder()
                .favorites(favorites)
                .page(page)
                .size(size)
                .totalCount(totalCount)
                .totalPages(totalPages)
                .hasNext(page < totalPages - 1)
                .hasPrevious(page > 0)
                .build();
    }
}
