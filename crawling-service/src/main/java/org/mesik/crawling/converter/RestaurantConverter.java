package org.mesik.crawling.converter;

import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.domain.entity.Restaurant;

import java.util.Map;

public interface RestaurantConverter<T> {

    CpType getCpType();

    Restaurant convert(T rawData);

    T fromDocument(Map<String, Object> document);
}
