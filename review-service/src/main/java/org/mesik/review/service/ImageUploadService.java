package org.mesik.review.service;

import org.mesik.review.dto.response.ImageUploadResponse;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Mono;

public interface ImageUploadService {

    Mono<ImageUploadResponse> uploadImage(Long userId, Long reviewId, FilePart filePart);

    Mono<Void> deleteImage(Long userId, Long imageId);
}
