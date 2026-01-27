package org.mesik.crawling.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.config.DuplicateDetectionProperties;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.repository.RestaurantGeoRepository;
import org.mesik.crawling.repository.RestaurantRepository;
import org.mesik.crawling.util.AddressNormalizer;
import org.mesik.crawling.util.StringSimilarityUtil;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * 레스토랑 중복 감지 서비스
 * 3단계 알고리즘: 위치(Geo) -> 이름(JaroWinkler) -> 주소(Levenshtein)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DuplicateDetector {

    private final RestaurantGeoRepository geoRepository;
    private final RestaurantRepository restaurantRepository;
    private final AddressNormalizer addressNormalizer;
    private final StringSimilarityUtil similarityUtil;
    private final DuplicateDetectionProperties properties;

    /**
     * 중복 레스토랑 감지
     *
     * @param newRestaurant 신규 레스토랑
     * @return 중복 결과 (없으면 Optional.empty)
     */
    public Optional<DuplicateResult> findDuplicate(Restaurant newRestaurant) {
        // 좌표가 없으면 중복 감지 불가
        if (newRestaurant.getCoordinates() == null) {
            log.debug("Restaurant has no coordinates, skipping duplicate detection: {}", newRestaurant.getName());
            return Optional.empty();
        }

        double longitude = newRestaurant.getCoordinates().getX();
        double latitude = newRestaurant.getCoordinates().getY();

        // Step 1: Redis Geo 반경 검색
        List<String> nearbyIds = geoRepository.findNearby(
                longitude,
                latitude,
                properties.radiusMeters()
        );

        if (nearbyIds.isEmpty()) {
            log.debug("No nearby restaurants found within {}m for: {}",
                    properties.radiusMeters(), newRestaurant.getName());
            return Optional.empty();
        }

        log.debug("Found {} nearby restaurants for: {}", nearbyIds.size(), newRestaurant.getName());

        // 정규화된 주소 준비
        String normalizedNewAddress = addressNormalizer.normalize(newRestaurant.getAddress());

        // 모든 후보에 대해 유사도 계산 후 최적 후보 선택
        return nearbyIds.stream()
                .map(restaurantRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(existing -> calculateSimilarity(newRestaurant, existing, normalizedNewAddress))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .max(Comparator.comparingDouble(this::combinedScore));
    }

    /**
     * 두 레스토랑 간 유사도 계산
     */
    private Optional<DuplicateResult> calculateSimilarity(
            Restaurant newRestaurant,
            Restaurant existingRestaurant,
            String normalizedNewAddress
    ) {
        // Step 2: 이름 유사도 검사 (JaroWinkler)
        double nameSimilarity = similarityUtil.jaroWinklerSimilarity(
                newRestaurant.getName(),
                existingRestaurant.getName()
        );

        if (nameSimilarity < properties.nameSimilarityThreshold()) {
            log.trace("Name similarity {} below threshold {} for: {} vs {}",
                    nameSimilarity, properties.nameSimilarityThreshold(),
                    newRestaurant.getName(), existingRestaurant.getName());
            return Optional.empty();
        }

        // Step 3: 주소 유사도 검사 (Levenshtein)
        String normalizedExistingAddress = addressNormalizer.normalize(existingRestaurant.getAddress());
        double addressSimilarity = similarityUtil.levenshteinSimilarity(
                normalizedNewAddress,
                normalizedExistingAddress
        );

        if (addressSimilarity < properties.addressSimilarityThreshold()) {
            log.trace("Address similarity {} below threshold {} for: {} vs {}",
                    addressSimilarity, properties.addressSimilarityThreshold(),
                    normalizedNewAddress, normalizedExistingAddress);
            return Optional.empty();
        }

        log.info("Duplicate detected: '{}' matches '{}' (name: {:.2f}, address: {:.2f})",
                newRestaurant.getName(), existingRestaurant.getName(),
                nameSimilarity, addressSimilarity);

        return Optional.of(new DuplicateResult(existingRestaurant, nameSimilarity, addressSimilarity));
    }

    /**
     * 복합 유사도 점수 계산 (최적 후보 선택용)
     */
    private double combinedScore(DuplicateResult result) {
        // 이름과 주소 유사도의 가중 평균 (이름에 더 높은 가중치)
        return result.nameSimilarity() * 0.6 + result.addressSimilarity() * 0.4;
    }

    /**
     * 중복 감지 결과
     */
    public record DuplicateResult(
            Restaurant existingRestaurant,
            double nameSimilarity,
            double addressSimilarity
    ) {}
}
