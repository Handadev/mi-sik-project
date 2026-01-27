package org.mesik.review.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.review.config.StorageProperties;
import reactor.test.StepVerifier;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ThumbnailatorImageProcessingService 테스트")
class ImageProcessingServiceTest {

    private ThumbnailatorImageProcessingService processingService;
    private StorageProperties storageProperties;

    @BeforeEach
    void setUp() {
        storageProperties = new StorageProperties();

        StorageProperties.OriginalConfig original = new StorageProperties.OriginalConfig();
        original.setMaxWidth(1920);
        original.setMaxHeight(1080);
        storageProperties.setOriginal(original);

        StorageProperties.ThumbnailConfig thumbnail = new StorageProperties.ThumbnailConfig();
        thumbnail.setWidth(400);
        thumbnail.setHeight(300);
        storageProperties.setThumbnail(thumbnail);

        processingService = new ThumbnailatorImageProcessingService(storageProperties);
    }

    @Test
    @DisplayName("큰 이미지 리사이징 성공 (1920x1080 이내)")
    void resize_LargeImage_Success() throws IOException {
        // Given: 3000x2000 이미지 생성
        byte[] largeImage = createTestImage(3000, 2000);
        InputStream input = new ByteArrayInputStream(largeImage);

        // When & Then
        StepVerifier.create(processingService.resize(input, 1920, 1080))
                .assertNext(resizedBytes -> {
                    try {
                        BufferedImage resized = ImageIO.read(new ByteArrayInputStream(resizedBytes));
                        assertThat(resized).isNotNull();
                        // 비율 유지하면서 1920x1080 이내로 리사이징
                        assertThat(resized.getWidth()).isLessThanOrEqualTo(1920);
                        assertThat(resized.getHeight()).isLessThanOrEqualTo(1080);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("작은 이미지는 원본 유지")
    void resize_SmallImage_KeepsOriginalSize() throws IOException {
        // Given: 800x600 이미지 생성 (1920x1080보다 작음)
        byte[] smallImage = createTestImage(800, 600);
        InputStream input = new ByteArrayInputStream(smallImage);

        // When & Then
        StepVerifier.create(processingService.resize(input, 1920, 1080))
                .assertNext(resizedBytes -> {
                    try {
                        BufferedImage resized = ImageIO.read(new ByteArrayInputStream(resizedBytes));
                        assertThat(resized).isNotNull();
                        // 작은 이미지는 확대하지 않음
                        assertThat(resized.getWidth()).isLessThanOrEqualTo(800);
                        assertThat(resized.getHeight()).isLessThanOrEqualTo(600);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("썸네일 생성 성공 (400x300)")
    void createThumbnail_Success() throws IOException {
        // Given: 1200x800 이미지 생성
        byte[] originalImage = createTestImage(1200, 800);
        InputStream input = new ByteArrayInputStream(originalImage);

        // When & Then
        StepVerifier.create(processingService.createThumbnail(input, 400, 300))
                .assertNext(thumbnailBytes -> {
                    try {
                        BufferedImage thumbnail = ImageIO.read(new ByteArrayInputStream(thumbnailBytes));
                        assertThat(thumbnail).isNotNull();
                        // 비율 유지하면서 400x300 이내로 축소
                        assertThat(thumbnail.getWidth()).isLessThanOrEqualTo(400);
                        assertThat(thumbnail.getHeight()).isLessThanOrEqualTo(300);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("비율 유지 확인 - 가로가 긴 이미지")
    void resize_MaintainsAspectRatio_Landscape() throws IOException {
        // Given: 4000x1000 이미지 (4:1 비율)
        byte[] landscapeImage = createTestImage(4000, 1000);
        InputStream input = new ByteArrayInputStream(landscapeImage);

        // When & Then
        StepVerifier.create(processingService.resize(input, 1920, 1080))
                .assertNext(resizedBytes -> {
                    try {
                        BufferedImage resized = ImageIO.read(new ByteArrayInputStream(resizedBytes));
                        assertThat(resized).isNotNull();

                        // 비율 체크 (약간의 오차 허용)
                        double originalRatio = 4000.0 / 1000.0;
                        double resizedRatio = (double) resized.getWidth() / resized.getHeight();
                        assertThat(resizedRatio).isCloseTo(originalRatio, org.assertj.core.api.Assertions.within(0.1));
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("비율 유지 확인 - 세로가 긴 이미지")
    void resize_MaintainsAspectRatio_Portrait() throws IOException {
        // Given: 1000x3000 이미지 (1:3 비율)
        byte[] portraitImage = createTestImage(1000, 3000);
        InputStream input = new ByteArrayInputStream(portraitImage);

        // When & Then
        StepVerifier.create(processingService.resize(input, 1920, 1080))
                .assertNext(resizedBytes -> {
                    try {
                        BufferedImage resized = ImageIO.read(new ByteArrayInputStream(resizedBytes));
                        assertThat(resized).isNotNull();

                        // 높이 제한으로 리사이징됨
                        assertThat(resized.getHeight()).isLessThanOrEqualTo(1080);

                        // 비율 체크
                        double originalRatio = 1000.0 / 3000.0;
                        double resizedRatio = (double) resized.getWidth() / resized.getHeight();
                        assertThat(resizedRatio).isCloseTo(originalRatio, org.assertj.core.api.Assertions.within(0.1));
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .verifyComplete();
    }

    private byte[] createTestImage(int width, int height) throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(Color.BLUE);
        graphics.fillRect(0, 0, width, height);
        graphics.dispose();

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", outputStream);
        return outputStream.toByteArray();
    }
}
