package org.mesik.crawling.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.domain.dto.MergeRequest;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.service.MergeDataService;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("MergeDataController 테스트")
class MergeDataControllerTest {

    @Mock
    private MergeDataService mergeDataService;

    private MergeDataController controller;

    @BeforeEach
    void setUp() {
        controller = new MergeDataController(mergeDataService);
    }

    // === POST /api/v1/crawling/merge ===

    @Test
    @DisplayName("POST /api/v1/crawling/merge - 두 레스토랑 병합 성공")
    void merge_shouldMergeTwoRestaurants() {
        // given
        Restaurant existing = Restaurant.builder()
                .id("existing-id")
                .name("기존 맛집")
                .address("서울 강남구")
                .cpId(Restaurant.CpId.builder()
                        .blueRibbonId(100L)
                        .build())
                .build();

        Restaurant incoming = Restaurant.builder()
                .name("새 맛집")
                .phone("02-1234-5678")
                .cpId(Restaurant.CpId.builder()
                        .sikSinId(200L)
                        .build())
                .build();

        Restaurant merged = Restaurant.builder()
                .id("existing-id")
                .name("기존 맛집")
                .address("서울 강남구")
                .phone("02-1234-5678")
                .cpId(Restaurant.CpId.builder()
                        .blueRibbonId(100L)
                        .sikSinId(200L)
                        .build())
                .build();

        MergeRequest request = new MergeRequest(existing, incoming);
        when(mergeDataService.merge(any(Restaurant.class), any(Restaurant.class)))
                .thenReturn(merged);

        // when
        ResponseEntity<Restaurant> response = controller.merge(request);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo("existing-id");
        assertThat(response.getBody().getName()).isEqualTo("기존 맛집");
        assertThat(response.getBody().getPhone()).isEqualTo("02-1234-5678");
        assertThat(response.getBody().getCpId().getBlueRibbonId()).isEqualTo(100L);
        assertThat(response.getBody().getCpId().getSikSinId()).isEqualTo(200L);
    }

    @Test
    @DisplayName("POST /api/v1/crawling/merge - existing이 null인 경우")
    void merge_shouldReturnIncomingWhenExistingIsNull() {
        // given
        Restaurant incoming = Restaurant.builder()
                .name("새 맛집")
                .build();

        MergeRequest request = new MergeRequest(null, incoming);
        when(mergeDataService.merge(null, incoming)).thenReturn(incoming);

        // when
        ResponseEntity<Restaurant> response = controller.merge(request);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("새 맛집");
    }

    @Test
    @DisplayName("POST /api/v1/crawling/merge - incoming이 null인 경우")
    void merge_shouldReturnExistingWhenIncomingIsNull() {
        // given
        Restaurant existing = Restaurant.builder()
                .id("existing-id")
                .name("기존 맛집")
                .build();

        MergeRequest request = new MergeRequest(existing, null);
        when(mergeDataService.merge(existing, null)).thenReturn(existing);

        // when
        ResponseEntity<Restaurant> response = controller.merge(request);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo("existing-id");
    }

    // === POST /api/v1/crawling/merge/batch ===

    @Test
    @DisplayName("POST /api/v1/crawling/merge/batch - 여러 레스토랑 배치 병합 성공")
    void mergeBatch_shouldMergeMultipleRestaurants() {
        // given
        Restaurant r1 = Restaurant.builder()
                .id("r1-id")
                .name("맛집1")
                .cpId(Restaurant.CpId.builder()
                        .blueRibbonId(100L)
                        .build())
                .build();

        Restaurant r2 = Restaurant.builder()
                .address("서울 강남구")
                .cpId(Restaurant.CpId.builder()
                        .sikSinId(200L)
                        .build())
                .build();

        Restaurant r3 = Restaurant.builder()
                .phone("02-1234-5678")
                .cpId(Restaurant.CpId.builder()
                        .michelinId(300L)
                        .build())
                .build();

        List<Restaurant> restaurants = Arrays.asList(r1, r2, r3);

        Restaurant merged = Restaurant.builder()
                .id("r1-id")
                .name("맛집1")
                .address("서울 강남구")
                .phone("02-1234-5678")
                .cpId(Restaurant.CpId.builder()
                        .blueRibbonId(100L)
                        .sikSinId(200L)
                        .michelinId(300L)
                        .build())
                .build();

        when(mergeDataService.mergeAll(restaurants)).thenReturn(merged);

        // when
        ResponseEntity<Restaurant> response = controller.mergeBatch(restaurants);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo("r1-id");
        assertThat(response.getBody().getName()).isEqualTo("맛집1");
        assertThat(response.getBody().getAddress()).isEqualTo("서울 강남구");
        assertThat(response.getBody().getPhone()).isEqualTo("02-1234-5678");
        assertThat(response.getBody().getCpId().getBlueRibbonId()).isEqualTo(100L);
        assertThat(response.getBody().getCpId().getSikSinId()).isEqualTo(200L);
        assertThat(response.getBody().getCpId().getMichelinId()).isEqualTo(300L);
    }

    @Test
    @DisplayName("POST /api/v1/crawling/merge/batch - 빈 리스트인 경우 No Content 반환")
    void mergeBatch_shouldReturnNoContentWhenEmptyList() {
        // given
        List<Restaurant> restaurants = List.of();
        when(mergeDataService.mergeAll(restaurants)).thenReturn(null);

        // when
        ResponseEntity<Restaurant> response = controller.mergeBatch(restaurants);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(response.getBody()).isNull();
    }

    @Test
    @DisplayName("POST /api/v1/crawling/merge/batch - 하나만 있는 경우 그대로 반환")
    void mergeBatch_shouldReturnSingleRestaurant() {
        // given
        Restaurant r1 = Restaurant.builder()
                .id("r1-id")
                .name("맛집1")
                .build();

        List<Restaurant> restaurants = List.of(r1);
        when(mergeDataService.mergeAll(restaurants)).thenReturn(r1);

        // when
        ResponseEntity<Restaurant> response = controller.mergeBatch(restaurants);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo("r1-id");
    }
}
