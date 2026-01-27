package org.mesik.review.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.review.config.StorageProperties;
import org.mesik.review.domain.Review;
import org.mesik.review.domain.ReviewImage;
import org.mesik.review.domain.enums.ReviewStatus;
import org.mesik.review.exception.BusinessException;
import org.mesik.review.exception.ErrorCode;
import org.mesik.review.repository.ReviewImageRepository;
import org.mesik.review.repository.ReviewRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ImageUploadService 테스트")
class ImageUploadServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ReviewImageRepository reviewImageRepository;

    @Mock
    private ImageStorageService imageStorageService;

    @Mock
    private ImageProcessingService imageProcessingService;

    private ImageUploadServiceImpl imageUploadService;
    private StorageProperties storageProperties;
    private Review testReview;
    private Long userId = 1L;
    private Long reviewId = 1L;

    @BeforeEach
    void setUp() {
        storageProperties = new StorageProperties();
        storageProperties.setBasePath("/data/uploads");
        storageProperties.setAllowedExtensions("jpg,jpeg,png,webp");
        storageProperties.setMaxSize("5MB");
        storageProperties.setMaxImagesPerReview(5);

        StorageProperties.OriginalConfig original = new StorageProperties.OriginalConfig();
        original.setMaxWidth(1920);
        original.setMaxHeight(1080);
        storageProperties.setOriginal(original);

        StorageProperties.ThumbnailConfig thumbnail = new StorageProperties.ThumbnailConfig();
        thumbnail.setWidth(400);
        thumbnail.setHeight(300);
        storageProperties.setThumbnail(thumbnail);

        imageUploadService = new ImageUploadServiceImpl(
                reviewRepository,
                reviewImageRepository,
                imageStorageService,
                imageProcessingService,
                storageProperties
        );

        testReview = Review.builder()
                .id(reviewId)
                .userId(userId)
                .restaurantId("rest-1")
                .rating(5)
                .content("Good food!")
                .status(ReviewStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("허용된 형식으로 이미지 업로드 성공")
    void uploadImage_WithAllowedFormat_Success() {
        // Given
        FilePart filePart = mock(FilePart.class);
        when(filePart.filename()).thenReturn("test.jpg");

        byte[] content = new byte[1024];
        DataBuffer dataBuffer = new DefaultDataBufferFactory().wrap(content);
        when(filePart.content()).thenReturn(Flux.just(dataBuffer));

        when(reviewRepository.findById(reviewId)).thenReturn(Mono.just(testReview));
        when(reviewImageRepository.countByReviewId(reviewId)).thenReturn(Mono.just(0L));
        when(imageProcessingService.resize(any(), anyInt(), anyInt())).thenReturn(Mono.just(content));
        when(imageProcessingService.createThumbnail(any(), anyInt(), anyInt())).thenReturn(Mono.just(content));
        when(imageStorageService.store(any(byte[].class), anyString(), anyString())).thenReturn(Mono.just("uuid.jpg"));
        when(imageStorageService.getUrl(anyString(), anyString())).thenReturn("/uploads/image.jpg");
        when(reviewImageRepository.findMaxImageOrderByReviewId(reviewId)).thenReturn(Mono.just(0));

        ReviewImage savedImage = ReviewImage.builder()
                .id(1L)
                .reviewId(reviewId)
                .imageUrl("/uploads/image.jpg")
                .thumbnailUrl("/uploads/thumb.jpg")
                .imageOrder(1)
                .createdAt(LocalDateTime.now())
                .build();
        when(reviewImageRepository.save(any(ReviewImage.class))).thenReturn(Mono.just(savedImage));

        // When & Then
        StepVerifier.create(imageUploadService.uploadImage(userId, reviewId, filePart))
                .assertNext(response -> {
                    assertThat(response).isNotNull();
                    assertThat(response.id()).isEqualTo(1L);
                    assertThat(response.imageUrl()).isNotNull();
                    assertThat(response.thumbnailUrl()).isNotNull();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("허용되지 않은 형식으로 업로드 시 400 Bad Request")
    void uploadImage_WithUnsupportedFormat_ThrowsException() {
        // Given
        FilePart filePart = mock(FilePart.class);
        when(filePart.filename()).thenReturn("test.gif");

        // When & Then
        StepVerifier.create(imageUploadService.uploadImage(userId, reviewId, filePart))
                .expectErrorMatches(error ->
                        error instanceof BusinessException &&
                                ((BusinessException) error).getErrorCode() == ErrorCode.UNSUPPORTED_IMAGE_FORMAT)
                .verify();
    }

    @Test
    @DisplayName("5MB 초과 이미지 업로드 시 400 Bad Request")
    void uploadImage_ExceedsMaxSize_ThrowsException() {
        // Given
        FilePart filePart = mock(FilePart.class);
        when(filePart.filename()).thenReturn("large.jpg");

        byte[] largeContent = new byte[6 * 1024 * 1024]; // 6MB
        DataBuffer dataBuffer = new DefaultDataBufferFactory().wrap(largeContent);
        when(filePart.content()).thenReturn(Flux.just(dataBuffer));

        when(reviewRepository.findById(reviewId)).thenReturn(Mono.just(testReview));
        when(reviewImageRepository.countByReviewId(reviewId)).thenReturn(Mono.just(0L));

        // When & Then
        StepVerifier.create(imageUploadService.uploadImage(userId, reviewId, filePart))
                .expectErrorMatches(error ->
                        error instanceof BusinessException &&
                                ((BusinessException) error).getErrorCode() == ErrorCode.IMAGE_SIZE_EXCEEDED)
                .verify();
    }

    @Test
    @DisplayName("리뷰당 최대 5개 초과 시 400 Bad Request")
    void uploadImage_ExceedsMaxImages_ThrowsException() {
        // Given
        FilePart filePart = mock(FilePart.class);
        when(filePart.filename()).thenReturn("test.jpg");

        when(reviewRepository.findById(reviewId)).thenReturn(Mono.just(testReview));
        when(reviewImageRepository.countByReviewId(reviewId)).thenReturn(Mono.just(5L));

        // When & Then
        StepVerifier.create(imageUploadService.uploadImage(userId, reviewId, filePart))
                .expectErrorMatches(error ->
                        error instanceof BusinessException &&
                                ((BusinessException) error).getErrorCode() == ErrorCode.IMAGE_COUNT_EXCEEDED)
                .verify();
    }

    @Test
    @DisplayName("타인 리뷰 이미지 업로드 시 403 Forbidden")
    void uploadImage_ToOtherUserReview_ThrowsException() {
        // Given
        FilePart filePart = mock(FilePart.class);
        when(filePart.filename()).thenReturn("test.jpg");

        Review otherUserReview = Review.builder()
                .id(reviewId)
                .userId(999L) // 다른 사용자
                .restaurantId("rest-1")
                .rating(5)
                .status(ReviewStatus.ACTIVE)
                .build();

        when(reviewRepository.findById(reviewId)).thenReturn(Mono.just(otherUserReview));

        // When & Then
        StepVerifier.create(imageUploadService.uploadImage(userId, reviewId, filePart))
                .expectErrorMatches(error ->
                        error instanceof BusinessException &&
                                ((BusinessException) error).getErrorCode() == ErrorCode.UNAUTHORIZED_REVIEW_ACCESS)
                .verify();
    }

    @Test
    @DisplayName("본인 이미지 삭제 성공")
    void deleteImage_OwnImage_Success() {
        // Given
        Long imageId = 1L;
        ReviewImage reviewImage = ReviewImage.builder()
                .id(imageId)
                .reviewId(reviewId)
                .imageUrl("/uploads/reviews/review-1/original/uuid.jpg")
                .thumbnailUrl("/uploads/reviews/review-1/thumbnail/thumb_uuid.jpg")
                .imageOrder(1)
                .build();

        when(reviewImageRepository.findById(imageId)).thenReturn(Mono.just(reviewImage));
        when(reviewRepository.findById(reviewId)).thenReturn(Mono.just(testReview));
        when(imageStorageService.delete(anyString(), anyString())).thenReturn(Mono.empty());
        when(reviewImageRepository.deleteById(imageId)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(imageUploadService.deleteImage(userId, imageId))
                .verifyComplete();
    }

    @Test
    @DisplayName("타인 이미지 삭제 시 403 Forbidden")
    void deleteImage_OtherUserImage_ThrowsException() {
        // Given
        Long imageId = 1L;
        ReviewImage reviewImage = ReviewImage.builder()
                .id(imageId)
                .reviewId(reviewId)
                .imageUrl("/uploads/image.jpg")
                .thumbnailUrl("/uploads/thumb.jpg")
                .imageOrder(1)
                .build();

        Review otherUserReview = Review.builder()
                .id(reviewId)
                .userId(999L) // 다른 사용자
                .restaurantId("rest-1")
                .rating(5)
                .status(ReviewStatus.ACTIVE)
                .build();

        when(reviewImageRepository.findById(imageId)).thenReturn(Mono.just(reviewImage));
        when(reviewRepository.findById(reviewId)).thenReturn(Mono.just(otherUserReview));

        // When & Then
        StepVerifier.create(imageUploadService.deleteImage(userId, imageId))
                .expectErrorMatches(error ->
                        error instanceof BusinessException &&
                                ((BusinessException) error).getErrorCode() == ErrorCode.UNAUTHORIZED_REVIEW_ACCESS)
                .verify();
    }

    @Test
    @DisplayName("존재하지 않는 이미지 삭제 시 404 Not Found")
    void deleteImage_NotFound_ThrowsException() {
        // Given
        Long imageId = 999L;
        when(reviewImageRepository.findById(imageId)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(imageUploadService.deleteImage(userId, imageId))
                .expectErrorMatches(error ->
                        error instanceof BusinessException &&
                                ((BusinessException) error).getErrorCode() == ErrorCode.IMAGE_NOT_FOUND)
                .verify();
    }
}
