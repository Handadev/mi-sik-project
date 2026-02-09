package org.mesik.restaurant.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.restaurant.cache.H3SetCacheService;
import org.mesik.restaurant.domain.enums.MainCategory;
import org.mesik.restaurant.dto.request.ViewportSearchRequest;
import org.mesik.restaurant.dto.response.CoordinatesDto;
import org.mesik.restaurant.dto.response.RestaurantListResponse;
import org.mesik.restaurant.dto.response.RestaurantResponse;
import org.mesik.restaurant.dto.response.ScoreDto;
import org.mesik.restaurant.util.H3Util;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ViewportService 테스트")
class ViewportServiceTest {

    @Mock
    private H3SetCacheService h3SetCacheService;

    @Mock
    private H3Util h3Util;

    private ViewportService viewportService;

    @BeforeEach
    void setUp() {
        viewportService = new ViewportService(h3SetCacheService, h3Util);
    }

    @Nested
    @DisplayName("getViewportRestaurants")
    class GetViewportRestaurants {

        @Test
        @DisplayName("뷰포트 내 레스토랑을 조회한다")
        void shouldGetRestaurantsInViewport() {
            // given
            ViewportSearchRequest request = new ViewportSearchRequest(
                    37.565, 126.968, 37.575, 126.978, 17, null, null, null, 0, 20
            );

            List<String> h3Cells = List.of("882830b28fffff", "882830b29fffff");
            when(h3Util.viewportToCells(37.565, 126.968, 37.575, 126.978, 8))
                    .thenReturn(h3Cells);

            List<RestaurantResponse> restaurants = List.of(
                    createResponse("r1", "맛집1", MainCategory.KOREAN),
                    createResponse("r2", "맛집2", MainCategory.JAPANESE)
            );
            when(h3SetCacheService.getRestaurantsByViewport(h3Cells, 8))
                    .thenReturn(Mono.just(restaurants));

            // when & then
            StepVerifier.create(viewportService.getViewportRestaurants(request))
                    .assertNext(response -> {
                        assertThat(response.content()).hasSize(2);
                        assertThat(response.page().totalElements()).isEqualTo(2);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("H3 셀이 비면 빈 결과를 반환한다")
        void shouldReturnEmptyWhenNoH3Cells() {
            // given
            ViewportSearchRequest request = new ViewportSearchRequest(
                    0.0, 0.0, 0.0, 0.0, 17, null, null, null, 0, 20
            );

            when(h3Util.viewportToCells(0.0, 0.0, 0.0, 0.0, 8))
                    .thenReturn(List.of());

            // when & then
            StepVerifier.create(viewportService.getViewportRestaurants(request))
                    .assertNext(response -> {
                        assertThat(response.content()).isEmpty();
                        assertThat(response.page().totalElements()).isEqualTo(0);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("카테고리 필터를 적용한다")
        void shouldFilterByCategory() {
            // given
            ViewportSearchRequest request = new ViewportSearchRequest(
                    37.5, 126.9, 37.6, 127.0, 17, "korean", null, null, 0, 20
            );

            when(h3Util.viewportToCells(37.5, 126.9, 37.6, 127.0, 8))
                    .thenReturn(List.of("cell1"));

            List<RestaurantResponse> restaurants = List.of(
                    createResponse("r1", "한식당", MainCategory.KOREAN),
                    createResponse("r2", "일식당", MainCategory.JAPANESE),
                    createResponse("r3", "김밥집", MainCategory.KOREAN)
            );
            when(h3SetCacheService.getRestaurantsByViewport(List.of("cell1"), 8))
                    .thenReturn(Mono.just(restaurants));

            // when & then
            StepVerifier.create(viewportService.getViewportRestaurants(request))
                    .assertNext(response -> {
                        assertThat(response.content()).hasSize(2);
                        assertThat(response.content()).allMatch(r -> r.mainCategory() == MainCategory.KOREAN);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("페이징을 적용한다")
        void shouldApplyPagination() {
            // given
            ViewportSearchRequest request = new ViewportSearchRequest(
                    37.5, 126.9, 37.6, 127.0, 17, null, null, null, 0, 2
            );

            when(h3Util.viewportToCells(37.5, 126.9, 37.6, 127.0, 8))
                    .thenReturn(List.of("cell1"));

            List<RestaurantResponse> restaurants = List.of(
                    createResponse("r1", "맛집1", null),
                    createResponse("r2", "맛집2", null),
                    createResponse("r3", "맛집3", null)
            );
            when(h3SetCacheService.getRestaurantsByViewport(List.of("cell1"), 8))
                    .thenReturn(Mono.just(restaurants));

            // when & then
            StepVerifier.create(viewportService.getViewportRestaurants(request))
                    .assertNext(response -> {
                        assertThat(response.content()).hasSize(2);
                        assertThat(response.page().totalElements()).isEqualTo(3);
                    })
                    .verifyComplete();
        }
    }

    private RestaurantResponse createResponse(String id, String name, MainCategory category) {
        return new RestaurantResponse(
                id, name, "주소", new CoordinatesDto(127.0, 37.5),
                null, List.of(), category,
                category != null ? category.getLabel() : null,
                null, null, null, null, null, null,
                null, null, null, null
        );
    }
}
