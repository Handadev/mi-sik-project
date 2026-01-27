package org.mesik.crawling.service;

import com.mongodb.bulk.BulkWriteResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BulkWriteService 테스트")
class BulkWriteServiceTest {

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private BulkOperations bulkOperations;

    @Mock
    private BulkWriteResult mongoBulkWriteResult;

    private BulkWriteServiceImpl bulkWriteService;

    private static final String DEFAULT_COLLECTION = "restaurant";
    private static final String CUSTOM_COLLECTION = "custom_restaurant";

    @BeforeEach
    void setUp() {
        bulkWriteService = new BulkWriteServiceImpl(mongoTemplate);
        ReflectionTestUtils.setField(bulkWriteService, "batchSize", 1000);
    }

    @Test
    @DisplayName("신규 문서 삽입 테스트")
    void bulkUpsert_shouldInsertNewDocuments() {
        // given
        List<Restaurant> restaurants = createRestaurants(3);
        setupMocks(2, 1, 1); // inserted=2, modified=1, matched=1

        // when
        var result = bulkWriteService.bulkUpsert(restaurants);

        // then
        assertThat(result.insertedCount()).isEqualTo(2);
        assertThat(result.totalProcessed()).isEqualTo(3);
        verify(bulkOperations, times(3)).upsert(any(Query.class), any(Update.class));
        verify(bulkOperations).execute();
    }

    @Test
    @DisplayName("기존 문서 업데이트 테스트")
    void bulkUpsert_shouldUpdateExistingDocuments() {
        // given
        List<Restaurant> restaurants = createRestaurantsWithIds(5);
        setupMocks(0, 5, 5); // inserted=0, modified=5, matched=5

        // when
        var result = bulkWriteService.bulkUpsert(restaurants);

        // then
        assertThat(result.modifiedCount()).isEqualTo(5);
        assertThat(result.matchedCount()).isEqualTo(5);
        assertThat(result.insertedCount()).isEqualTo(0);
        verify(bulkOperations, times(5)).upsert(any(Query.class), any(Update.class));
    }

    @Test
    @DisplayName("배치 단위 처리 테스트 (1000개 초과시)")
    void bulkUpsert_shouldProcessInBatches() {
        // given
        ReflectionTestUtils.setField(bulkWriteService, "batchSize", 100);
        List<Restaurant> restaurants = createRestaurants(250); // 100 + 100 + 50 = 3 batches

        // 각 배치별로 다른 결과 반환
        BulkWriteResult firstBatchResult = mock(BulkWriteResult.class);
        BulkWriteResult secondBatchResult = mock(BulkWriteResult.class);
        BulkWriteResult thirdBatchResult = mock(BulkWriteResult.class);

        when(firstBatchResult.getInsertedCount()).thenReturn(50);
        when(firstBatchResult.getModifiedCount()).thenReturn(50);
        when(firstBatchResult.getMatchedCount()).thenReturn(50);
        when(firstBatchResult.getDeletedCount()).thenReturn(0);

        when(secondBatchResult.getInsertedCount()).thenReturn(50);
        when(secondBatchResult.getModifiedCount()).thenReturn(50);
        when(secondBatchResult.getMatchedCount()).thenReturn(50);
        when(secondBatchResult.getDeletedCount()).thenReturn(0);

        when(thirdBatchResult.getInsertedCount()).thenReturn(25);
        when(thirdBatchResult.getModifiedCount()).thenReturn(25);
        when(thirdBatchResult.getMatchedCount()).thenReturn(25);
        when(thirdBatchResult.getDeletedCount()).thenReturn(0);

        BulkOperations firstBulkOps = mock(BulkOperations.class);
        BulkOperations secondBulkOps = mock(BulkOperations.class);
        BulkOperations thirdBulkOps = mock(BulkOperations.class);

        when(mongoTemplate.bulkOps(any(), eq(Restaurant.class), eq(DEFAULT_COLLECTION)))
            .thenReturn(firstBulkOps, secondBulkOps, thirdBulkOps);

        when(firstBulkOps.upsert(any(Query.class), any(Update.class))).thenReturn(firstBulkOps);
        when(secondBulkOps.upsert(any(Query.class), any(Update.class))).thenReturn(secondBulkOps);
        when(thirdBulkOps.upsert(any(Query.class), any(Update.class))).thenReturn(thirdBulkOps);

        when(firstBulkOps.execute()).thenReturn(firstBatchResult);
        when(secondBulkOps.execute()).thenReturn(secondBatchResult);
        when(thirdBulkOps.execute()).thenReturn(thirdBatchResult);

        // when
        var result = bulkWriteService.bulkUpsert(restaurants);

        // then
        assertThat(result.totalProcessed()).isEqualTo(250);
        assertThat(result.insertedCount()).isEqualTo(125); // 50 + 50 + 25
        assertThat(result.modifiedCount()).isEqualTo(125);
        verify(mongoTemplate, times(3)).bulkOps(any(), eq(Restaurant.class), eq(DEFAULT_COLLECTION));
    }

    @Test
    @DisplayName("빈 목록 처리 테스트")
    void bulkUpsert_shouldHandleEmptyList() {
        // given
        List<Restaurant> emptyList = List.of();

        // when
        var result = bulkWriteService.bulkUpsert(emptyList);

        // then
        assertThat(result).isEqualTo(org.mesik.crawling.domain.dto.BulkWriteResult.empty());
        assertThat(result.insertedCount()).isZero();
        assertThat(result.modifiedCount()).isZero();
        assertThat(result.totalProcessed()).isZero();
        verify(mongoTemplate, never()).bulkOps(any(), any(Class.class), anyString());
    }

    @Test
    @DisplayName("null 목록 처리 테스트")
    void bulkUpsert_shouldHandleNullList() {
        // when
        var result = bulkWriteService.bulkUpsert(null);

        // then
        assertThat(result).isEqualTo(org.mesik.crawling.domain.dto.BulkWriteResult.empty());
        verify(mongoTemplate, never()).bulkOps(any(), any(Class.class), anyString());
    }

    @Test
    @DisplayName("결과 카운트 정확성 테스트")
    void bulkUpsert_shouldReturnCorrectCounts() {
        // given
        List<Restaurant> restaurants = createRestaurants(10);
        setupMocks(3, 7, 10); // inserted=3, modified=7, matched=10

        // when
        var result = bulkWriteService.bulkUpsert(restaurants);

        // then
        assertThat(result.insertedCount()).isEqualTo(3);
        assertThat(result.modifiedCount()).isEqualTo(7);
        assertThat(result.matchedCount()).isEqualTo(10);
        assertThat(result.deletedCount()).isZero();
        assertThat(result.totalProcessed()).isEqualTo(10);
        assertThat(result.processingTimeMs()).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("커스텀 컬렉션 테스트")
    void bulkUpsert_withCustomCollection_shouldUseSpecifiedCollection() {
        // given
        List<Restaurant> restaurants = createRestaurants(5);
        when(mongoTemplate.bulkOps(any(), eq(Restaurant.class), eq(CUSTOM_COLLECTION)))
            .thenReturn(bulkOperations);
        when(bulkOperations.upsert(any(Query.class), any(Update.class))).thenReturn(bulkOperations);
        when(bulkOperations.execute()).thenReturn(mongoBulkWriteResult);
        when(mongoBulkWriteResult.getInsertedCount()).thenReturn(5);
        when(mongoBulkWriteResult.getModifiedCount()).thenReturn(0);
        when(mongoBulkWriteResult.getMatchedCount()).thenReturn(0);
        when(mongoBulkWriteResult.getDeletedCount()).thenReturn(0);

        // when
        var result = bulkWriteService.bulkUpsert(restaurants, CUSTOM_COLLECTION);

        // then
        verify(mongoTemplate).bulkOps(any(), eq(Restaurant.class), eq(CUSTOM_COLLECTION));
        assertThat(result.totalProcessed()).isEqualTo(5);
    }

    @Test
    @DisplayName("cpId 기반 쿼리 테스트 - ID가 없는 경우")
    void bulkUpsert_shouldBuildCpIdQuery_whenIdIsNull() {
        // given
        Restaurant restaurant = Restaurant.builder()
            .cpId(Restaurant.CpId.builder()
                .blueRibbonId(123L)
                .sikSinId(456L)
                .michelinId(789L)
                .build())
            .name("Test Restaurant")
            .build();

        List<Restaurant> restaurants = List.of(restaurant);
        setupMocks(1, 0, 0);

        ArgumentCaptor<Query> queryCaptor = ArgumentCaptor.forClass(Query.class);

        // when
        bulkWriteService.bulkUpsert(restaurants);

        // then
        verify(bulkOperations).upsert(queryCaptor.capture(), any(Update.class));
        Query capturedQuery = queryCaptor.getValue();

        // Query의 문자열 표현에서 cpId 필드들이 포함되어 있는지 확인
        String queryString = capturedQuery.toString();
        assertThat(queryString).contains("cpId.blueRibbonId");
    }

    @Test
    @DisplayName("ID 기반 쿼리 테스트 - ID가 있는 경우")
    void bulkUpsert_shouldBuildIdQuery_whenIdExists() {
        // given
        Restaurant restaurant = Restaurant.builder()
            .id("existingId123")
            .name("Test Restaurant")
            .build();

        List<Restaurant> restaurants = List.of(restaurant);
        setupMocks(0, 1, 1);

        ArgumentCaptor<Query> queryCaptor = ArgumentCaptor.forClass(Query.class);

        // when
        bulkWriteService.bulkUpsert(restaurants);

        // then
        verify(bulkOperations).upsert(queryCaptor.capture(), any(Update.class));
        Query capturedQuery = queryCaptor.getValue();

        String queryString = capturedQuery.toString();
        assertThat(queryString).contains("_id");
    }

    @Test
    @DisplayName("getBatchSize가 설정된 값을 반환해야 한다")
    void getBatchSize_shouldReturnConfiguredValue() {
        // given
        ReflectionTestUtils.setField(bulkWriteService, "batchSize", 500);

        // when
        int batchSize = bulkWriteService.getBatchSize();

        // then
        assertThat(batchSize).isEqualTo(500);
    }

    private List<Restaurant> createRestaurants(int count) {
        List<Restaurant> restaurants = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            restaurants.add(Restaurant.builder()
                .cpId(Restaurant.CpId.builder()
                    .blueRibbonId((long) i)
                    .build())
                .name("Restaurant " + i)
                .address("Address " + i)
                .build());
        }
        return restaurants;
    }

    private List<Restaurant> createRestaurantsWithIds(int count) {
        List<Restaurant> restaurants = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            restaurants.add(Restaurant.builder()
                .id("id-" + i)
                .cpId(Restaurant.CpId.builder()
                    .blueRibbonId((long) i)
                    .build())
                .name("Restaurant " + i)
                .address("Address " + i)
                .build());
        }
        return restaurants;
    }

    private void setupMocks(int insertedCount, int modifiedCount, int matchedCount) {
        when(mongoTemplate.bulkOps(any(), eq(Restaurant.class), eq(DEFAULT_COLLECTION)))
            .thenReturn(bulkOperations);
        when(bulkOperations.upsert(any(Query.class), any(Update.class))).thenReturn(bulkOperations);
        when(bulkOperations.execute()).thenReturn(mongoBulkWriteResult);
        when(mongoBulkWriteResult.getInsertedCount()).thenReturn(insertedCount);
        when(mongoBulkWriteResult.getModifiedCount()).thenReturn(modifiedCount);
        when(mongoBulkWriteResult.getMatchedCount()).thenReturn(matchedCount);
        when(mongoBulkWriteResult.getDeletedCount()).thenReturn(0);
    }
}
