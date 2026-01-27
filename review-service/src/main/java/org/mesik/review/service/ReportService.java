package org.mesik.review.service;

import org.mesik.review.dto.request.ReportCreateRequest;
import org.mesik.review.dto.response.ReportResponse;
import reactor.core.publisher.Mono;

public interface ReportService {

    Mono<ReportResponse> createReport(Long reviewId, Long reporterId, ReportCreateRequest request);
}
