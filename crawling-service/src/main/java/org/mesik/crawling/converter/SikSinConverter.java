package org.mesik.crawling.converter;

import lombok.RequiredArgsConstructor;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.domain.dto.cp.SikSinRawData;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.domain.enums.MainCategory;
import org.mesik.crawling.service.CategoryMappingService;
import org.mesik.crawling.util.AddressNormalizer;
import org.mesik.crawling.util.H3IndexGenerator;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SikSinConverter implements RestaurantConverter<SikSinRawData> {

    private final H3IndexGenerator h3IndexGenerator;
    private final AddressNormalizer addressNormalizer;
    private final CategoryMappingService categoryMappingService;

    @Override
    public CpType getCpType() {
        return CpType.SIK_SIN;
    }

    @Override
    public Restaurant convert(SikSinRawData rawData) {
        if (rawData == null) {
            return null;
        }

        Restaurant.CpId cpId = Restaurant.CpId.builder()
                .sikSinId(rawData.id())
                .build();

        String address = rawData.addr2() != null ? rawData.addr2() : rawData.addr();
        String normalizedAddress = addressNormalizer.normalize(address);
        String province = normalizeProvince(rawData.province());

        GeoJsonPoint coordinates = null;
        Restaurant.H3Index h3Index = null;
        if (rawData.lat() != null && rawData.lng() != null) {
            coordinates = new GeoJsonPoint(rawData.lng(), rawData.lat());
            h3Index = h3IndexGenerator.generate(rawData.lat(), rawData.lng());
        }

        Restaurant.SikSinScore sikSinScore = Restaurant.SikSinScore.builder()
                .sikSinCount(rawData.bestOrd())
                .userScore(rawData.score())
                .build();

        String parkingYn = "Y".equalsIgnoreCase(rawData.parkingYn()) ? "AVAILABLE" : "NOT_AVAILABLE";
        String valetYn = "Y".equalsIgnoreCase(rawData.valletYn()) ? "AVAILABLE" : "NOT_AVAILABLE";

        List<String> foodTypes = rawData.hpSchCateNm() != null
                ? List.of(rawData.hpSchCateNm().split(","))
                : null;

        MainCategory mainCategory = categoryMappingService.determineMainCategory(foodTypes);

        List<Restaurant.SikSinMenuItem> sikSinMenu = null;
        if (rawData.menu() != null) {
            sikSinMenu = rawData.menu().stream()
                    .map(m -> Restaurant.SikSinMenuItem.builder()
                            .menuNm(m.menuNm())
                            .price(m.price())
                            .build())
                    .collect(Collectors.toList());
        }

        return Restaurant.builder()
                .id(UUID.randomUUID().toString())
                .cpId(cpId)
                .name(rawData.pname())
                .address(address)
                .normalizedAddress(normalizedAddress)
                .coordinates(coordinates)
                .foodTypes(foodTypes)
                .mainCategory(mainCategory)
                .parkingYn(parkingYn)
                .valetYn(valetYn)
                .province(province)
                .score(Restaurant.Score.builder()
                        .sikSinScore(sikSinScore)
                        .build())
                .h3Index(h3Index)
                .menu(Restaurant.Menu.builder()
                        .sikSinMenu(sikSinMenu)
                        .build())
                .build();
    }

    @Override
    @SuppressWarnings("unchecked")
    public SikSinRawData fromDocument(Map<String, Object> document) {
        if (document == null) {
            return null;
        }

        Long id = document.get("_id") instanceof Number num ? num.longValue() : null;
        String pname = (String) document.get("pname");
        String addr = (String) document.get("addr");
        String addr2 = (String) document.get("addr2");
        Double lat = toDouble(document.get("lat"));
        Double lng = toDouble(document.get("lng"));
        Integer bestOrd = toInteger(document.get("bestOrd"));
        Double score = toDouble(document.get("score"));
        String hpSchCateNm = (String) document.get("hpSchCateNm");
        String parkingYn = (String) document.get("parkingYn");
        String valletYn = (String) document.get("valletYn");
        String province = (String) document.get("province");

        List<SikSinRawData.MenuItem> menu = null;
        List<Map<String, Object>> menuList = (List<Map<String, Object>>) document.get("menu");
        if (menuList != null) {
            menu = menuList.stream()
                    .map(m -> new SikSinRawData.MenuItem(
                            (String) m.get("menuNm"),
                            toLong(m.get("price"))))
                    .collect(Collectors.toList());
        }

        return new SikSinRawData(id, pname, addr, addr2, lat, lng, bestOrd, score, hpSchCateNm, parkingYn, valletYn, menu, province);
    }

    private String normalizeProvince(String province) {
        if (province == null) return null;
        if (province.contains("서울")) return "SEOUL";
        if (province.contains("부산")) return "BUSAN";
        if (province.contains("인천")) return "INCHEON";
        if (province.contains("대구")) return "DAEGU";
        if (province.contains("광주")) return "GWANGJU";
        if (province.contains("대전")) return "DAEJEON";
        if (province.contains("울산")) return "ULSAN";
        if (province.contains("세종")) return "SEJONG";
        if (province.contains("경기")) return "GYEONGGI";
        if (province.contains("강원")) return "GANGWON";
        if (province.contains("충북")) return "CHUNGBUK";
        if (province.contains("충남")) return "CHUNGNAM";
        if (province.contains("전북")) return "JEONBUK";
        if (province.contains("전남")) return "JEONNAM";
        if (province.contains("경북")) return "GYEONGBUK";
        if (province.contains("경남")) return "GYEONGNAM";
        if (province.contains("제주")) return "JEJU";
        return province;
    }

    private Double toDouble(Object value) {
        if (value == null) return null;
        if (value instanceof Number num) return num.doubleValue();
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer toInteger(Object value) {
        if (value == null) return null;
        if (value instanceof Number num) return num.intValue();
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long toLong(Object value) {
        if (value == null) return null;
        if (value instanceof Number num) return num.longValue();
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
