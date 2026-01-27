package org.mesik.review.service;

import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Mono;

public interface ImageStorageService {

    Mono<String> store(FilePart file, String subDirectory);

    Mono<String> store(byte[] bytes, String fileName, String subDirectory);

    Mono<Void> delete(String fileName, String subDirectory);

    String getUrl(String fileName, String subDirectory);
}
