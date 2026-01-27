package org.mesik.user.repository;

import org.mesik.user.domain.entity.Favorite;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface FavoriteRepository extends R2dbcRepository<Favorite, Long> {

    Flux<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Mono<Boolean> existsByUserIdAndRestaurantId(Long userId, String restaurantId);

    Mono<Void> deleteByUserIdAndRestaurantId(Long userId, String restaurantId);

    Mono<Long> countByUserId(Long userId);
}
