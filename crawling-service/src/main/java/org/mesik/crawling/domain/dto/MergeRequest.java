package org.mesik.crawling.domain.dto;

import org.mesik.crawling.domain.entity.Restaurant;

/**
 * 레스토랑 병합 요청 DTO
 * @param existing 기존 레스토랑 데이터
 * @param incoming 새로 들어온 레스토랑 데이터
 */
public record MergeRequest(
        Restaurant existing,
        Restaurant incoming
) {}
