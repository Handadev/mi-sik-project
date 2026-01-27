package org.mesik.review.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("review_likes")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewLike {

    @Id
    private Long id;

    @Column("user_id")
    private Long userId;

    @Column("review_id")
    private Long reviewId;

    @Column("created_at")
    private LocalDateTime createdAt;
}
