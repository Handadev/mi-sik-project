package org.mesik.review.service;

import org.junit.jupiter.api.*;
import org.mesik.review.config.StorageProperties;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("LocalImageStorageService 테스트")
class LocalImageStorageServiceTest {

    private LocalImageStorageService storageService;
    private Path tempDir;
    private StorageProperties storageProperties;

    @BeforeEach
    void setUp() throws IOException {
        tempDir = Files.createTempDirectory("test-uploads");
        storageProperties = new StorageProperties();
        storageProperties.setBasePath(tempDir.toString());
        storageProperties.setAllowedExtensions("jpg,jpeg,png,webp");
        storageProperties.setMaxSize("5MB");
        storageProperties.setMaxImagesPerReview(5);

        storageService = new LocalImageStorageService(storageProperties);
    }

    @AfterEach
    void tearDown() throws IOException {
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            // ignore
                        }
                    });
        }
    }

    @Test
    @DisplayName("FilePart 파일 저장 성공")
    void store_FilePart_Success() {
        // Given
        FilePart filePart = mock(FilePart.class);
        when(filePart.filename()).thenReturn("test-image.jpg");

        byte[] content = "test image content".getBytes();
        DataBuffer dataBuffer = new DefaultDataBufferFactory().wrap(content);
        when(filePart.content()).thenReturn(Flux.just(dataBuffer));

        String subDirectory = "review-1";

        // When & Then
        StepVerifier.create(storageService.store(filePart, subDirectory))
                .assertNext(fileName -> {
                    assertThat(fileName).isNotNull();
                    assertThat(fileName).endsWith(".jpg");

                    Path savedFile = tempDir.resolve(subDirectory).resolve(fileName);
                    assertThat(Files.exists(savedFile)).isTrue();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("byte[] 파일 저장 성공")
    void store_Bytes_Success() {
        // Given
        byte[] content = "test image content".getBytes();
        String fileName = "test-image.jpg";
        String subDirectory = "review-2";

        // When & Then
        StepVerifier.create(storageService.store(content, fileName, subDirectory))
                .assertNext(savedFileName -> {
                    assertThat(savedFileName).isNotNull();
                    assertThat(savedFileName).endsWith(".jpg");

                    Path savedFile = tempDir.resolve(subDirectory).resolve(savedFileName);
                    assertThat(Files.exists(savedFile)).isTrue();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("파일 삭제 성공")
    void delete_Success() throws IOException {
        // Given
        String subDirectory = "review-3";
        Path subDir = tempDir.resolve(subDirectory);
        Files.createDirectories(subDir);

        String fileName = "to-delete.jpg";
        Path fileToDelete = subDir.resolve(fileName);
        Files.write(fileToDelete, "content".getBytes());

        assertThat(Files.exists(fileToDelete)).isTrue();

        // When & Then
        StepVerifier.create(storageService.delete(fileName, subDirectory))
                .verifyComplete();

        assertThat(Files.exists(fileToDelete)).isFalse();
    }

    @Test
    @DisplayName("존재하지 않는 파일 삭제 시 에러 없이 완료")
    void delete_NonExistentFile_NoError() {
        // Given
        String fileName = "non-existent.jpg";
        String subDirectory = "review-4";

        // When & Then
        StepVerifier.create(storageService.delete(fileName, subDirectory))
                .verifyComplete();
    }

    @Test
    @DisplayName("URL 생성 검증")
    void getUrl_ReturnsCorrectPath() {
        // Given
        String fileName = "image.jpg";
        String subDirectory = "review-5";

        // When
        String url = storageService.getUrl(fileName, subDirectory);

        // Then
        assertThat(url).isEqualTo("/uploads/reviews/review-5/image.jpg");
    }

    @Test
    @DisplayName("디렉토리 자동 생성 확인")
    void store_CreatesDirectoryAutomatically() {
        // Given
        String subDirectory = "new-directory/nested";
        byte[] content = "content".getBytes();
        String fileName = "image.jpg";

        // When & Then
        StepVerifier.create(storageService.store(content, fileName, subDirectory))
                .assertNext(savedFileName -> {
                    Path expectedDir = tempDir.resolve(subDirectory);
                    assertThat(Files.exists(expectedDir)).isTrue();
                    assertThat(Files.isDirectory(expectedDir)).isTrue();
                })
                .verifyComplete();
    }
}
