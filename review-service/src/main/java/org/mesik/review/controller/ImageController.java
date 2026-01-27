package org.mesik.review.controller;

import lombok.RequiredArgsConstructor;
import org.mesik.review.dto.response.ApiResponse;
import org.mesik.review.dto.response.ImageUploadResponse;
import org.mesik.review.service.ImageUploadService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/images")
@RequiredArgsConstructor
public class ImageController {

    private final ImageUploadService imageUploadService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ApiResponse<ImageUploadResponse>> uploadImage(
            @RequestHeader("X-User-Id") Long userId,
            @RequestPart("file") FilePart file,
            @RequestPart("reviewId") String reviewId
    ) {
        return imageUploadService.uploadImage(userId, Long.parseLong(reviewId), file)
                .map(response -> ApiResponse.success(response, "이미지 업로드 성공"));
    }

    @DeleteMapping("/{imageId}")
    public Mono<ApiResponse<Void>> deleteImage(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long imageId
    ) {
        return imageUploadService.deleteImage(userId, imageId)
                .then(Mono.fromCallable(() -> ApiResponse.success(null, "이미지 삭제 성공")));
    }
}
