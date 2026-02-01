package org.mesik.restaurant.repository;

import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.domain.enums.Province;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface RestaurantRepository extends ReactiveMongoRepository<Restaurant, String> {

    Flux<Restaurant> findByNameContaining(String name);

    Flux<Restaurant> findByProvince(Province province);

    Flux<Restaurant> findByFoodTypesContaining(String foodType);

    Mono<Restaurant> findByCpIdBlueRibbonId(Long blueRibbonId);

    Mono<Restaurant> findByCpIdSikSinId(Long sikSinId);

    Mono<Restaurant> findByCpIdMichelinId(Long michelinId);

    Flux<Restaurant> findByH3IndexResFive(String h3ResFive);

    Flux<Restaurant> findByH3IndexResSix(String h3ResSix);

    Flux<Restaurant> findByH3IndexResSeven(String h3ResSeven);

    Flux<Restaurant> findByH3IndexResEight(String h3ResEight);
}
