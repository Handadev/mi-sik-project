package org.mesik.review.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("review_images")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewImage {

    @Id
    private Long id;

    @Column("review_id")
    private Long reviewId;

    @Column("image_url")
    private String imageUrl;

    @Column("thumbnail_url")
    private String thumbnailUrl;

    @Column("image_order")
    private Integer imageOrder;

    @Column("created_at")
    private LocalDateTime createdAt;
}
