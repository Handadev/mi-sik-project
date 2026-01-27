package org.mesik.review.service;

import reactor.core.publisher.Mono;

import java.io.InputStream;

public interface ImageProcessingService {

    Mono<byte[]> resize(InputStream input, int maxWidth, int maxHeight);

    Mono<byte[]> createThumbnail(InputStream input, int width, int height);
}
