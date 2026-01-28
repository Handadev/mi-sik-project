package org.mesik.adminstatisticsagent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI 통계 질의 요청 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiStatsRequest {

    @NotBlank(message = "질의 내용은 필수입니다")
    @Size(min = 2, max = 500, message = "질의 내용은 2자 이상 500자 이하여야 합니다")
    private String query;
}
