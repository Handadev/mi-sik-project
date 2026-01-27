package org.mesik.crawling.repository;

import org.mesik.crawling.domain.entity.Restaurant;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RestaurantRepository extends MongoRepository<Restaurant, String> {

    Optional<Restaurant> findByCpIdBlueRibbonId(Long blueRibbonId);

    Optional<Restaurant> findByCpIdSikSinId(Long sikSinId);

    Optional<Restaurant> findByCpIdMichelinId(Long michelinId);
}
