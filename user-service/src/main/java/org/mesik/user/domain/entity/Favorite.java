package org.mesik.user.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("favorites")
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Favorite {

    @Id
    private Long id;

    @Column("user_id")
    private Long userId;

    @Column("restaurant_id")
    private String restaurantId;

    @Column("created_at")
    private LocalDateTime createdAt;
}
