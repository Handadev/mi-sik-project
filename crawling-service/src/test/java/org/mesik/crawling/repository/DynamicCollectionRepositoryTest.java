package org.mesik.crawling.repository;

import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.domain.CpType;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DynamicCollectionRepository 테스트")
class DynamicCollectionRepositoryTest {

    @Mock
    private MongoTemplate mongoTemplate;

    private DynamicCollectionRepository repository;

    @BeforeEach
    void setUp() {
        repository = new DynamicCollectionRepository(mongoTemplate);
    }

    @Test
    @DisplayName("temp 컬렉션에 데이터를 저장할 수 있어야 한다")
    void shouldSaveToTempCollection() {
        // given
        CpType cpType = CpType.BLUE_RIBBON;
        Long id = 123L;
        Map<String, Object> rawData = new HashMap<>();
        rawData.put("name", "Test Restaurant");

        when(mongoTemplate.exists(any(Query.class), eq("blueRibbon_temp"))).thenReturn(false);

        // when
        repository.saveToTempCollection(cpType, id, rawData);

        // then
        ArgumentCaptor<Document> documentCaptor = ArgumentCaptor.forClass(Document.class);
        verify(mongoTemplate).save(documentCaptor.capture(), eq("blueRibbon_temp"));

        Document savedDocument = documentCaptor.getValue();
        assertThat(savedDocument.getLong("_id")).isEqualTo(123L);
        assertThat(savedDocument.getString("syncStatus")).isEqualTo("PENDING");
        assertThat(savedDocument.getString("name")).isEqualTo("Test Restaurant");
    }

    @Test
    @DisplayName("ID로 문서를 조회할 수 있어야 한다")
    void shouldFindById() {
        // given
        CpType cpType = CpType.SIK_SIN;
        Long id = 456L;
        Document expectedDoc = new Document("_id", id).append("name", "Test");

        when(mongoTemplate.findById(id, Document.class, "sikSin_temp")).thenReturn(expectedDoc);

        // when
        var result = repository.findById(cpType, id);

        // then
        assertThat(result).isPresent();
        assertThat(result.get().getLong("_id")).isEqualTo(id);
    }

    @Test
    @DisplayName("상태별로 문서를 조회할 수 있어야 한다")
    void shouldFindByStatus() {
        // given
        CpType cpType = CpType.MICHELIN;

        // when
        repository.findBySyncStatus(cpType, "PENDING");

        // then
        verify(mongoTemplate).find(any(Query.class), eq(Document.class), eq("michelin_temp"));
    }

    @Test
    @DisplayName("문서 상태를 업데이트할 수 있어야 한다")
    void shouldUpdateStatus() {
        // given
        CpType cpType = CpType.BLUE_RIBBON;
        Long id = 789L;

        // when
        repository.updateSyncStatus(cpType, id, "PROCESSED");

        // then
        verify(mongoTemplate).updateFirst(any(Query.class), any(), eq("blueRibbon_temp"));
    }

    @Test
    @DisplayName("temp 컬렉션을 클리어할 수 있어야 한다")
    void shouldClearTempCollection() {
        // given
        CpType cpType = CpType.SIK_SIN;

        // when
        repository.clearTempCollection(cpType);

        // then
        verify(mongoTemplate).dropCollection("sikSin_temp");
    }
}
