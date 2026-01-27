package org.mesik.user.service;

import lombok.RequiredArgsConstructor;
import org.mesik.user.domain.entity.Favorite;
import org.mesik.user.dto.response.FavoriteDTO;
import org.mesik.user.dto.response.FavoriteListResponse;
import org.mesik.user.exception.BusinessException;
import org.mesik.user.exception.ErrorCode;
import org.mesik.user.repository.FavoriteRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private static final int MAX_FAVORITES = 100;

    private final FavoriteRepository favoriteRepository;

    @Override
    public Mono<Void> addFavorite(Long userId, String restaurantId) {
        return favoriteRepository.existsByUserIdAndRestaurantId(userId, restaurantId)
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.empty();
                    }
                    return favoriteRepository.countByUserId(userId)
                            .flatMap(count -> {
                                if (count >= MAX_FAVORITES) {
                                    return Mono.error(new BusinessException(ErrorCode.FAVORITE_LIMIT_EXCEEDED));
                                }
                                Favorite favorite = Favorite.builder()
                                        .userId(userId)
                                        .restaurantId(restaurantId)
                                        .createdAt(LocalDateTime.now())
                                        .build();
                                return favoriteRepository.save(favorite).then();
                            });
                });
    }

    @Override
    public Mono<Void> removeFavorite(Long userId, String restaurantId) {
        return favoriteRepository.deleteByUserIdAndRestaurantId(userId, restaurantId);
    }

    @Override
    public Mono<FavoriteListResponse> getFavorites(Long userId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);

        return favoriteRepository.countByUserId(userId)
                .flatMap(totalCount -> favoriteRepository
                        .findByUserIdOrderByCreatedAtDesc(userId, pageRequest)
                        .map(FavoriteDTO::from)
                        .collectList()
                        .map(favorites -> FavoriteListResponse.of(favorites, page, size, totalCount)));
    }

    @Override
    public Mono<Boolean> isFavorite(Long userId, String restaurantId) {
        return favoriteRepository.existsByUserIdAndRestaurantId(userId, restaurantId);
    }

    @Override
    public Mono<Long> getFavoriteCount(Long userId) {
        return favoriteRepository.countByUserId(userId);
    }
}
