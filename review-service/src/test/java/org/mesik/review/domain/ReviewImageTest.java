package org.mesik.review.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ReviewImage Entity 테스트")
class ReviewImageTest {

    @Test
    @DisplayName("ReviewImage를 생성할 수 있다")
    void shouldCreateReviewImage() {
        // given & when
        ReviewImage reviewImage = ReviewImage.builder()
                .reviewId(1L)
                .imageUrl("https://example.com/image.jpg")
                .imageOrder(0)
                .createdAt(LocalDateTime.now())
                .build();

        // then
        assertThat(reviewImage).isNotNull();
        assertThat(reviewImage.getReviewId()).isEqualTo(1L);
        assertThat(reviewImage.getImageUrl()).isEqualTo("https://example.com/image.jpg");
        assertThat(reviewImage.getImageOrder()).isEqualTo(0);
    }

    @Test
    @DisplayName("ReviewImage의 순서를 지정할 수 있다")
    void shouldSetImageOrder() {
        // given & when
        ReviewImage image1 = ReviewImage.builder()
                .reviewId(1L)
                .imageUrl("https://example.com/image1.jpg")
                .imageOrder(0)
                .build();

        ReviewImage image2 = ReviewImage.builder()
                .reviewId(1L)
                .imageUrl("https://example.com/image2.jpg")
                .imageOrder(1)
                .build();

        // then
        assertThat(image1.getImageOrder()).isLessThan(image2.getImageOrder());
    }
}
