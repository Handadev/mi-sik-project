package org.mesik.review.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.review.config.StorageProperties;
import org.mesik.review.domain.ReviewImage;
import org.mesik.review.dto.response.ImageUploadResponse;
import org.mesik.review.exception.BusinessException;
import org.mesik.review.exception.ErrorCode;
import org.mesik.review.repository.ReviewImageRepository;
import org.mesik.review.repository.ReviewRepository;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.util.Arrays;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImageUploadServiceImpl implements ImageUploadService {

    private final ReviewRepository reviewRepository;
    private final ReviewImageRepository reviewImageRepository;
    private final ImageStorageService imageStorageService;
    private final ImageProcessingService imageProcessingService;
    private final StorageProperties storageProperties;

    @Override
    @Transactional
    public Mono<ImageUploadResponse> uploadImage(Long userId, Long reviewId, FilePart filePart) {
        String filename = filePart.filename();

        return Mono.defer(() -> {
            if (!isAllowedExtension(filename)) {
                return Mono.error(new BusinessException(ErrorCode.UNSUPPORTED_IMAGE_FORMAT));
            }
            return reviewRepository.findById(reviewId);
        })
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.REVIEW_NOT_FOUND)))
                .flatMap(review -> {
                    if (!review.getUserId().equals(userId)) {
                        return Mono.error(new BusinessException(ErrorCode.UNAUTHORIZED_REVIEW_ACCESS));
                    }
                    return Mono.just(review);
                })
                .flatMap(review -> checkImageCount(reviewId))
                .flatMap(count -> DataBufferUtils.join(filePart.content()))
                .flatMap(dataBuffer -> {
                    byte[] bytes = new byte[dataBuffer.readableByteCount()];
                    dataBuffer.read(bytes);
                    DataBufferUtils.release(dataBuffer);

                    if (bytes.length > storageProperties.getMaxSizeInBytes()) {
                        return Mono.error(new BusinessException(ErrorCode.IMAGE_SIZE_EXCEEDED));
                    }

                    return processAndStoreImage(bytes, filename, reviewId);
                });
    }

    private boolean isAllowedExtension(String filename) {
        String extension = getExtension(filename).toLowerCase();
        String[] allowedExtensions = storageProperties.getAllowedExtensionsArray();

        return Arrays.stream(allowedExtensions)
                .anyMatch(ext -> ext.equalsIgnoreCase(extension));
    }

    private Mono<Long> checkImageCount(Long reviewId) {
        return reviewImageRepository.countByReviewId(reviewId)
                .defaultIfEmpty(0L)
                .flatMap(count -> {
                    if (count >= storageProperties.getMaxImagesPerReview()) {
                        return Mono.error(new BusinessException(ErrorCode.IMAGE_COUNT_EXCEEDED));
                    }
                    return Mono.just(count);
                });
    }

    private Mono<ImageUploadResponse> processAndStoreImage(byte[] originalBytes, String filename, Long reviewId) {
        String subDirectory = "review-" + reviewId;
        StorageProperties.OriginalConfig original = storageProperties.getOriginal();
        StorageProperties.ThumbnailConfig thumbnail = storageProperties.getThumbnail();

        Mono<byte[]> resizedMono = imageProcessingService.resize(
                new ByteArrayInputStream(originalBytes),
                original.getMaxWidth(),
                original.getMaxHeight()
        );

        Mono<byte[]> thumbnailMono = imageProcessingService.createThumbnail(
                new ByteArrayInputStream(originalBytes),
                thumbnail.getWidth(),
                thumbnail.getHeight()
        );

        return Mono.zip(resizedMono, thumbnailMono)
                .flatMap(tuple -> {
                    byte[] resizedBytes = tuple.getT1();
                    byte[] thumbnailBytes = tuple.getT2();

                    Mono<String> originalUrlMono = imageStorageService.store(resizedBytes, filename, subDirectory + "/original");
                    Mono<String> thumbnailUrlMono = imageStorageService.store(thumbnailBytes, "thumb_" + filename, subDirectory + "/thumbnail");

                    return Mono.zip(originalUrlMono, thumbnailUrlMono);
                })
                .flatMap(urls -> {
                    String originalFileName = urls.getT1();
                    String thumbnailFileName = urls.getT2();

                    String imageUrl = imageStorageService.getUrl(originalFileName, subDirectory + "/original");
                    String thumbnailUrl = imageStorageService.getUrl(thumbnailFileName, subDirectory + "/thumbnail");

                    return getNextImageOrder(reviewId)
                            .flatMap(order -> {
                                ReviewImage reviewImage = ReviewImage.builder()
                                        .reviewId(reviewId)
                                        .imageUrl(imageUrl)
                                        .thumbnailUrl(thumbnailUrl)
                                        .imageOrder(order)
                                        .createdAt(LocalDateTime.now())
                                        .build();

                                return reviewImageRepository.save(reviewImage);
                            });
                })
                .map(ImageUploadResponse::from);
    }

    private Mono<Integer> getNextImageOrder(Long reviewId) {
        return reviewImageRepository.findMaxImageOrderByReviewId(reviewId)
                .defaultIfEmpty(0)
                .map(maxOrder -> maxOrder + 1);
    }

    @Override
    @Transactional
    public Mono<Void> deleteImage(Long userId, Long imageId) {
        return reviewImageRepository.findById(imageId)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.IMAGE_NOT_FOUND)))
                .flatMap(reviewImage -> reviewRepository.findById(reviewImage.getReviewId())
                        .flatMap(review -> {
                            if (!review.getUserId().equals(userId)) {
                                return Mono.error(new BusinessException(ErrorCode.UNAUTHORIZED_REVIEW_ACCESS));
                            }
                            return Mono.just(reviewImage);
                        })
                )
                .flatMap(reviewImage -> {
                    String subDirectory = "review-" + reviewImage.getReviewId();

                    String imageFileName = extractFileName(reviewImage.getImageUrl());
                    String thumbnailFileName = extractFileName(reviewImage.getThumbnailUrl());

                    return Mono.when(
                                    imageStorageService.delete(imageFileName, subDirectory + "/original"),
                                    imageStorageService.delete(thumbnailFileName, subDirectory + "/thumbnail")
                            )
                            .then(reviewImageRepository.deleteById(reviewImage.getId()));
                });
    }

    private String getExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot == -1) {
            return "";
        }
        return filename.substring(lastDot + 1);
    }

    private String extractFileName(String url) {
        int lastSlash = url.lastIndexOf('/');
        if (lastSlash == -1) {
            return url;
        }
        return url.substring(lastSlash + 1);
    }
}
