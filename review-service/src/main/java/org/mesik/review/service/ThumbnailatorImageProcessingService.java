package org.mesik.review.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.mesik.review.config.StorageProperties;
import org.mesik.review.exception.BusinessException;
import org.mesik.review.exception.ErrorCode;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class ThumbnailatorImageProcessingService implements ImageProcessingService {

    private final StorageProperties storageProperties;

    @Override
    public Mono<byte[]> resize(InputStream input, int maxWidth, int maxHeight) {
        return Mono.fromCallable(() -> {
                    try {
                        BufferedImage originalImage = ImageIO.read(input);
                        if (originalImage == null) {
                            throw new BusinessException(ErrorCode.IMAGE_PROCESSING_FAILED);
                        }

                        int originalWidth = originalImage.getWidth();
                        int originalHeight = originalImage.getHeight();

                        // 원본이 최대 크기보다 작으면 리사이징 하지 않음
                        if (originalWidth <= maxWidth && originalHeight <= maxHeight) {
                            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                            Thumbnails.of(originalImage)
                                    .size(originalWidth, originalHeight)
                                    .keepAspectRatio(true)
                                    .outputFormat("jpg")
                                    .outputQuality(0.9)
                                    .toOutputStream(outputStream);
                            return outputStream.toByteArray();
                        }

                        // 비율을 유지하면서 최대 크기 이내로 리사이징
                        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                        Thumbnails.of(originalImage)
                                .size(maxWidth, maxHeight)
                                .keepAspectRatio(true)
                                .outputFormat("jpg")
                                .outputQuality(0.9)
                                .toOutputStream(outputStream);

                        log.debug("Image resized from {}x{} to fit within {}x{}",
                                originalWidth, originalHeight, maxWidth, maxHeight);
                        return outputStream.toByteArray();
                    } catch (IOException e) {
                        log.error("Failed to resize image", e);
                        throw new BusinessException(ErrorCode.IMAGE_PROCESSING_FAILED);
                    }
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<byte[]> createThumbnail(InputStream input, int width, int height) {
        return Mono.fromCallable(() -> {
                    try {
                        BufferedImage originalImage = ImageIO.read(input);
                        if (originalImage == null) {
                            throw new BusinessException(ErrorCode.IMAGE_PROCESSING_FAILED);
                        }

                        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                        Thumbnails.of(originalImage)
                                .size(width, height)
                                .keepAspectRatio(true)
                                .outputFormat("jpg")
                                .outputQuality(0.8)
                                .toOutputStream(outputStream);

                        log.debug("Thumbnail created: {}x{}", width, height);
                        return outputStream.toByteArray();
                    } catch (IOException e) {
                        log.error("Failed to create thumbnail", e);
                        throw new BusinessException(ErrorCode.IMAGE_PROCESSING_FAILED);
                    }
                })
                .subscribeOn(Schedulers.boundedElastic());
    }
}
