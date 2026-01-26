package org.mesik.restaurant.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum Province {

    SEOUL("서울특별시", "11"),
    BUSAN("부산광역시", "26"),
    DAEGU("대구광역시", "27"),
    INCHEON("인천광역시", "28"),
    GWANGJU("광주광역시", "29"),
    DAEJEON("대전광역시", "30"),
    ULSAN("울산광역시", "31"),
    SEJONG("세종특별자치시", "36"),
    GYEONGGI("경기도", "41"),
    GANGWON("강원특별자치도", "42"),
    CHUNGBUK("충청북도", "43"),
    CHUNGNAM("충청남도", "44"),
    JEONBUK("전북특별자치도", "45"),
    JEONNAM("전라남도", "46"),
    GYEONGBUK("경상북도", "47"),
    GYEONGNAM("경상남도", "48"),
    JEJU("제주특별자치도", "50");

    private final String koreanName;
    private final String code;

    public static Province findByKoreanName(String koreanName) {
        return Arrays.stream(values())
                .filter(province -> province.getKoreanName().equals(koreanName))
                .findFirst()
                .orElse(null);
    }
}
