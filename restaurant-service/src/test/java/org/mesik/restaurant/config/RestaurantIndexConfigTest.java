package org.mesik.restaurant.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.ReactiveIndexOperations;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("RestaurantIndexConfig 테스트")
class RestaurantIndexConfigTest {

    @Mock
    private ReactiveMongoTemplate mongoTemplate;

    @Mock
    private ReactiveIndexOperations indexOperations;

    @Captor
    private ArgumentCaptor<Index> indexCaptor;

    @Test
    @DisplayName("인덱스 생성 - H3 인덱스 생성")
    void ensureIndexes_createsH3Index() {
        // given
        given(mongoTemplate.indexOps(Restaurant.class)).willReturn(indexOperations);
        given(indexOperations.ensureIndex(any(Index.class))).willReturn(Mono.just("h3_res7_idx"));

        RestaurantIndexConfig config = new RestaurantIndexConfig(mongoTemplate);

        // when
        config.ensureIndexes();

        // then
        verify(indexOperations, atLeast(1)).ensureIndex(indexCaptor.capture());

        boolean hasH3Index = indexCaptor.getAllValues().stream()
                .anyMatch(index -> {
                    String indexInfoString = index.toString();
                    return indexInfoString.contains("h3Index.resSeven");
                });
        assertThat(hasH3Index).isTrue();
    }

    @Test
    @DisplayName("인덱스 생성 - 평점+카테고리 복합 인덱스 생성")
    void ensureIndexes_createsRatingCategoryIndex() {
        // given
        given(mongoTemplate.indexOps(Restaurant.class)).willReturn(indexOperations);
        given(indexOperations.ensureIndex(any(Index.class))).willReturn(Mono.just("rating_category_idx"));

        RestaurantIndexConfig config = new RestaurantIndexConfig(mongoTemplate);

        // when
        config.ensureIndexes();

        // then
        verify(indexOperations, atLeast(1)).ensureIndex(indexCaptor.capture());

        boolean hasRatingCategoryIndex = indexCaptor.getAllValues().stream()
                .anyMatch(index -> {
                    String indexInfoString = index.toString();
                    return indexInfoString.contains("avgRating");
                });
        assertThat(hasRatingCategoryIndex).isTrue();
    }
}
