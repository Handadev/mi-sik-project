package org.mesik.review.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.review.config.StorageProperties;
import org.mesik.review.exception.BusinessException;
import org.mesik.review.exception.ErrorCode;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocalImageStorageService implements ImageStorageService {

    private final StorageProperties storageProperties;

    @Override
    public Mono<String> store(FilePart file, String subDirectory) {
        return DataBufferUtils.join(file.content())
                .flatMap(dataBuffer -> {
                    byte[] bytes = new byte[dataBuffer.readableByteCount()];
                    dataBuffer.read(bytes);
                    DataBufferUtils.release(dataBuffer);

                    String originalFilename = file.filename();
                    return store(bytes, originalFilename, subDirectory);
                });
    }

    @Override
    public Mono<String> store(byte[] bytes, String fileName, String subDirectory) {
        return Mono.fromCallable(() -> {
                    String extension = getExtension(fileName);
                    String uniqueFileName = generateUniqueFileName(extension);

                    Path directory = Path.of(storageProperties.getBasePath(), subDirectory);
                    Path filePath = directory.resolve(uniqueFileName);

                    try {
                        Files.createDirectories(directory);
                        Files.write(filePath, bytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                        log.debug("File saved: {}", filePath);
                        return uniqueFileName;
                    } catch (IOException e) {
                        log.error("Failed to save file: {}", filePath, e);
                        throw new BusinessException(ErrorCode.IMAGE_UPLOAD_FAILED);
                    }
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Void> delete(String fileName, String subDirectory) {
        return Mono.fromRunnable(() -> {
                    Path filePath = Path.of(storageProperties.getBasePath(), subDirectory, fileName);
                    try {
                        if (Files.exists(filePath)) {
                            Files.delete(filePath);
                            log.debug("File deleted: {}", filePath);
                        }
                    } catch (IOException e) {
                        log.error("Failed to delete file: {}", filePath, e);
                        // 삭제 실패는 무시 (파일이 이미 없을 수 있음)
                    }
                })
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    @Override
    public String getUrl(String fileName, String subDirectory) {
        return "/uploads/reviews/" + subDirectory + "/" + fileName;
    }

    private String getExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot == -1) {
            return "";
        }
        return fileName.substring(lastDot + 1).toLowerCase();
    }

    private String generateUniqueFileName(String extension) {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return uuid + (extension.isEmpty() ? "" : "." + extension);
    }
}
