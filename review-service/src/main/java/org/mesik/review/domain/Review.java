package org.mesik.review.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.mesik.review.domain.enums.ReviewStatus;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Table("reviews")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Review {

    @Id
    private Long id;

    @Column("user_id")
    private Long userId;

    @Column("restaurant_id")
    private String restaurantId;

    private Integer rating;

    private String content;

    @Column("visit_date")
    private LocalDate visitDate;

    @Column("like_count")
    private Integer likeCount;

    private ReviewStatus status;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Column("updated_at")
    private LocalDateTime updatedAt;
}
