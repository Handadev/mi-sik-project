package org.mesik.review.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.review.dto.response.ImageUploadResponse;
import org.mesik.review.exception.BusinessException;
import org.mesik.review.exception.ErrorCode;
import org.mesik.review.service.ImageUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@DisplayName("ImageController 테스트")
class ImageControllerTest {

    @Container
    @ServiceConnection
    static MariaDBContainer<?> mariaDBContainer = new MariaDBContainer<>("mariadb:11.2");

    @Autowired
    private ApplicationContext applicationContext;

    @MockitoBean
    private ImageUploadService imageUploadService;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToApplicationContext(applicationContext)
                .configureClient()
                .build();
    }

    @Test
    @DisplayName("이미지 업로드 성공 - 201 Created")
    void uploadImage_Success_Returns201() {
        // Given
        Long userId = 1L;
        Long reviewId = 1L;

        ImageUploadResponse response = new ImageUploadResponse(
                1L,
                "/uploads/reviews/review-1/original/uuid.jpg",
                "/uploads/reviews/review-1/thumbnail/thumb_uuid.jpg",
                1
        );

        when(imageUploadService.uploadImage(eq(userId), eq(reviewId), any()))
                .thenReturn(Mono.just(response));

        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", new ByteArrayResource(new byte[1024]) {
            @Override
            public String getFilename() {
                return "test.jpg";
            }
        }).contentType(MediaType.IMAGE_JPEG);
        builder.part("reviewId", "1");

        // When & Then
        webTestClient.post()
                .uri("/api/v1/images")
                .header("X-User-Id", String.valueOf(userId))
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .bodyValue(builder.build())
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.id").isEqualTo(1)
                .jsonPath("$.data.imageUrl").exists()
                .jsonPath("$.data.thumbnailUrl").exists();
    }

    @Test
    @DisplayName("허용되지 않은 형식 업로드 - 400 Bad Request")
    void uploadImage_UnsupportedFormat_Returns400() {
        // Given
        Long userId = 1L;

        when(imageUploadService.uploadImage(eq(userId), anyLong(), any()))
                .thenReturn(Mono.error(new BusinessException(ErrorCode.UNSUPPORTED_IMAGE_FORMAT)));

        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", new ByteArrayResource(new byte[1024]) {
            @Override
            public String getFilename() {
                return "test.gif";
            }
        }).contentType(MediaType.IMAGE_GIF);
        builder.part("reviewId", "1");

        // When & Then
        webTestClient.post()
                .uri("/api/v1/images")
                .header("X-User-Id", String.valueOf(userId))
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .bodyValue(builder.build())
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("5MB 초과 업로드 - 400 Bad Request")
    void uploadImage_ExceedsMaxSize_Returns400() {
        // Given
        Long userId = 1L;

        when(imageUploadService.uploadImage(eq(userId), anyLong(), any()))
                .thenReturn(Mono.error(new BusinessException(ErrorCode.IMAGE_SIZE_EXCEEDED)));

        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", new ByteArrayResource(new byte[1024]) {
            @Override
            public String getFilename() {
                return "large.jpg";
            }
        }).contentType(MediaType.IMAGE_JPEG);
        builder.part("reviewId", "1");

        // When & Then
        webTestClient.post()
                .uri("/api/v1/images")
                .header("X-User-Id", String.valueOf(userId))
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .bodyValue(builder.build())
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("리뷰당 이미지 5개 초과 - 400 Bad Request")
    void uploadImage_ExceedsMaxImagesPerReview_Returns400() {
        // Given
        Long userId = 1L;

        when(imageUploadService.uploadImage(eq(userId), anyLong(), any()))
                .thenReturn(Mono.error(new BusinessException(ErrorCode.IMAGE_COUNT_EXCEEDED)));

        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", new ByteArrayResource(new byte[1024]) {
            @Override
            public String getFilename() {
                return "test.jpg";
            }
        }).contentType(MediaType.IMAGE_JPEG);
        builder.part("reviewId", "1");

        // When & Then
        webTestClient.post()
                .uri("/api/v1/images")
                .header("X-User-Id", String.valueOf(userId))
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .bodyValue(builder.build())
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("이미지 삭제 성공 - 200 OK")
    void deleteImage_Success_Returns200() {
        // Given
        Long userId = 1L;
        Long imageId = 1L;

        when(imageUploadService.deleteImage(userId, imageId)).thenReturn(Mono.empty());

        // When & Then
        webTestClient.delete()
                .uri("/api/v1/images/{imageId}", imageId)
                .header("X-User-Id", String.valueOf(userId))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true);
    }

    @Test
    @DisplayName("타인 이미지 삭제 시도 - 403 Forbidden")
    void deleteImage_OtherUserImage_Returns403() {
        // Given
        Long userId = 1L;
        Long imageId = 1L;

        when(imageUploadService.deleteImage(userId, imageId))
                .thenReturn(Mono.error(new BusinessException(ErrorCode.UNAUTHORIZED_REVIEW_ACCESS)));

        // When & Then
        webTestClient.delete()
                .uri("/api/v1/images/{imageId}", imageId)
                .header("X-User-Id", String.valueOf(userId))
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    @DisplayName("존재하지 않는 이미지 삭제 - 404 Not Found")
    void deleteImage_NotFound_Returns404() {
        // Given
        Long userId = 1L;
        Long imageId = 999L;

        when(imageUploadService.deleteImage(userId, imageId))
                .thenReturn(Mono.error(new BusinessException(ErrorCode.IMAGE_NOT_FOUND)));

        // When & Then
        webTestClient.delete()
                .uri("/api/v1/images/{imageId}", imageId)
                .header("X-User-Id", String.valueOf(userId))
                .exchange()
                .expectStatus().isNotFound();
    }
}
