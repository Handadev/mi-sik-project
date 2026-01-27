package org.mesik.crawling.domain.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("BulkWriteResult 테스트")
class BulkWriteResultTest {

    @Test
    @DisplayName("empty()는 모든 값이 0인 결과를 반환해야 한다")
    void empty_shouldReturnZeroValues() {
        // when
        BulkWriteResult result = BulkWriteResult.empty();

        // then
        assertThat(result.insertedCount()).isZero();
        assertThat(result.modifiedCount()).isZero();
        assertThat(result.matchedCount()).isZero();
        assertThat(result.deletedCount()).isZero();
        assertThat(result.totalProcessed()).isZero();
        assertThat(result.processingTimeMs()).isZero();
    }

    @Test
    @DisplayName("add()는 두 결과를 올바르게 합산해야 한다")
    void add_shouldCombineTwoResults() {
        // given
        BulkWriteResult first = new BulkWriteResult(10, 5, 15, 2, 20, 100);
        BulkWriteResult second = new BulkWriteResult(5, 10, 10, 3, 15, 50);

        // when
        BulkWriteResult combined = first.add(second);

        // then
        assertThat(combined.insertedCount()).isEqualTo(15);
        assertThat(combined.modifiedCount()).isEqualTo(15);
        assertThat(combined.matchedCount()).isEqualTo(25);
        assertThat(combined.deletedCount()).isEqualTo(5);
        assertThat(combined.totalProcessed()).isEqualTo(35);
        assertThat(combined.processingTimeMs()).isEqualTo(150);
    }

    @Test
    @DisplayName("add()는 empty 결과와 합산해도 원래 값을 유지해야 한다")
    void add_withEmpty_shouldReturnOriginalValues() {
        // given
        BulkWriteResult original = new BulkWriteResult(10, 5, 15, 2, 20, 100);
        BulkWriteResult empty = BulkWriteResult.empty();

        // when
        BulkWriteResult combined = original.add(empty);

        // then
        assertThat(combined.insertedCount()).isEqualTo(10);
        assertThat(combined.modifiedCount()).isEqualTo(5);
        assertThat(combined.matchedCount()).isEqualTo(15);
        assertThat(combined.deletedCount()).isEqualTo(2);
        assertThat(combined.totalProcessed()).isEqualTo(20);
        assertThat(combined.processingTimeMs()).isEqualTo(100);
    }

    @Test
    @DisplayName("record의 equals/hashCode가 올바르게 동작해야 한다")
    void recordEquality_shouldWorkCorrectly() {
        // given
        BulkWriteResult result1 = new BulkWriteResult(10, 5, 15, 2, 20, 100);
        BulkWriteResult result2 = new BulkWriteResult(10, 5, 15, 2, 20, 100);
        BulkWriteResult result3 = new BulkWriteResult(1, 2, 3, 4, 5, 6);

        // then
        assertThat(result1).isEqualTo(result2);
        assertThat(result1.hashCode()).isEqualTo(result2.hashCode());
        assertThat(result1).isNotEqualTo(result3);
    }

    @Test
    @DisplayName("toString()이 올바르게 동작해야 한다")
    void toString_shouldContainAllFields() {
        // given
        BulkWriteResult result = new BulkWriteResult(10, 5, 15, 2, 20, 100);

        // when
        String toString = result.toString();

        // then
        assertThat(toString).contains("insertedCount=10");
        assertThat(toString).contains("modifiedCount=5");
        assertThat(toString).contains("matchedCount=15");
        assertThat(toString).contains("deletedCount=2");
        assertThat(toString).contains("totalProcessed=20");
        assertThat(toString).contains("processingTimeMs=100");
    }
}
