package org.mesik.crawling.domain.dto;

/**
 * MongoDB Bulk Write 작업 결과를 담는 DTO
 *
 * @param insertedCount 삽입된 문서 수
 * @param modifiedCount 수정된 문서 수
 * @param matchedCount 매칭된 문서 수
 * @param deletedCount 삭제된 문서 수
 * @param totalProcessed 총 처리된 문서 수
 * @param processingTimeMs 처리 시간 (밀리초)
 */
public record BulkWriteResult(
    int insertedCount,
    int modifiedCount,
    int matchedCount,
    int deletedCount,
    long totalProcessed,
    long processingTimeMs
) {
    /**
     * 빈 결과를 생성
     * @return 모든 값이 0인 BulkWriteResult
     */
    public static BulkWriteResult empty() {
        return new BulkWriteResult(0, 0, 0, 0, 0, 0);
    }

    /**
     * 두 결과를 합산
     * @param other 합산할 다른 결과
     * @return 합산된 새로운 BulkWriteResult
     */
    public BulkWriteResult add(BulkWriteResult other) {
        return new BulkWriteResult(
            this.insertedCount + other.insertedCount,
            this.modifiedCount + other.modifiedCount,
            this.matchedCount + other.matchedCount,
            this.deletedCount + other.deletedCount,
            this.totalProcessed + other.totalProcessed,
            this.processingTimeMs + other.processingTimeMs
        );
    }
}
