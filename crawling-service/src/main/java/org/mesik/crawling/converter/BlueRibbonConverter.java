package org.mesik.crawling.converter;

import lombok.RequiredArgsConstructor;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.domain.dto.cp.BlueRibbonRawData;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.domain.enums.MainCategory;
import org.mesik.crawling.service.CategoryMappingService;
import org.mesik.crawling.util.AddressNormalizer;
import org.mesik.crawling.util.H3IndexGenerator;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BlueRibbonConverter implements RestaurantConverter<BlueRibbonRawData> {

    private final H3IndexGenerator h3IndexGenerator;
    private final AddressNormalizer addressNormalizer;
    private final CategoryMappingService categoryMappingService;

    @Override
    public CpType getCpType() {
        return CpType.BLUE_RIBBON;
    }

    @Override
    public Restaurant convert(BlueRibbonRawData rawData) {
        if (rawData == null) {
            return null;
        }

        Restaurant.CpId cpId = Restaurant.CpId.builder()
                .blueRibbonId(rawData.id())
                .build();

        String name = rawData.headerInfo() != null ? rawData.headerInfo().nameKR() : null;
        String address = rawData.juso() != null ? rawData.juso().roadAddrPart1() : null;
        String normalizedAddress = addressNormalizer.normalize(address);
        String province = rawData.juso() != null ? normalizeProvince(rawData.juso().siNm()) : null;
        String phone = rawData.defaultInfo() != null ? rawData.defaultInfo().phone() : null;

        GeoJsonPoint coordinates = null;
        Restaurant.H3Index h3Index = null;
        if (rawData.gps() != null && rawData.gps().latitude() != null && rawData.gps().longitude() != null) {
            coordinates = new GeoJsonPoint(rawData.gps().longitude(), rawData.gps().latitude());
            h3Index = h3IndexGenerator.generate(rawData.gps().latitude(), rawData.gps().longitude());
        }

        Restaurant.BlueRibbonScore blueRibbonScore = null;
        if (rawData.headerInfo() != null && rawData.headerInfo().ribbonType() != null) {
            blueRibbonScore = Restaurant.BlueRibbonScore.builder()
                    .ribbonCount(rawData.headerInfo().ribbonType())
                    .build();
        }

        String parkingYn = null;
        String menu = null;
        if (rawData.statusInfo() != null) {
            parkingYn = extractParkingStatus(rawData.statusInfo().parking());
            menu = rawData.statusInfo().menu();
        }

        Restaurant.Site site = Restaurant.Site.builder()
                .restaurantSite(rawData.defaultInfo() != null ? rawData.defaultInfo().website() : null)
                .build();

        Restaurant.Menu menuInfo = Restaurant.Menu.builder()
                .blueRibbonMenu(menu)
                .build();

        MainCategory mainCategory = categoryMappingService.determineMainCategory(rawData.foodTypes());

        return Restaurant.builder()
                .id(UUID.randomUUID().toString())
                .cpId(cpId)
                .name(name)
                .address(address)
                .normalizedAddress(normalizedAddress)
                .coordinates(coordinates)
                .phone(phone)
                .site(site)
                .foodTypes(rawData.foodTypes())
                .mainCategory(mainCategory)
                .parkingYn(parkingYn)
                .province(province)
                .score(Restaurant.Score.builder()
                        .blueRibbonScore(blueRibbonScore)
                        .build())
                .h3Index(h3Index)
                .menu(menuInfo)
                .build();
    }

    @Override
    @SuppressWarnings("unchecked")
    public BlueRibbonRawData fromDocument(Map<String, Object> document) {
        if (document == null) {
            return null;
        }

        Long id = document.get("_id") instanceof Number num ? num.longValue() : null;

        Map<String, Object> headerInfoMap = (Map<String, Object>) document.get("headerInfo");
        BlueRibbonRawData.HeaderInfo headerInfo = headerInfoMap != null
                ? new BlueRibbonRawData.HeaderInfo(
                        (String) headerInfoMap.get("nameKR"),
                        (String) headerInfoMap.get("ribbonType"))
                : null;

        Map<String, Object> defaultInfoMap = (Map<String, Object>) document.get("defaultInfo");
        BlueRibbonRawData.DefaultInfo defaultInfo = defaultInfoMap != null
                ? new BlueRibbonRawData.DefaultInfo(
                        (String) defaultInfoMap.get("phone"),
                        (String) defaultInfoMap.get("website"),
                        (String) defaultInfoMap.get("websiteInstagram"))
                : null;

        Map<String, Object> jusoMap = (Map<String, Object>) document.get("juso");
        BlueRibbonRawData.Juso juso = jusoMap != null
                ? new BlueRibbonRawData.Juso(
                        (String) jusoMap.get("roadAddrPart1"),
                        (String) jusoMap.get("jibunAddr"),
                        (String) jusoMap.get("siNm"))
                : null;

        Map<String, Object> gpsMap = (Map<String, Object>) document.get("gps");
        BlueRibbonRawData.Gps gps = gpsMap != null
                ? new BlueRibbonRawData.Gps(
                        toDouble(gpsMap.get("latitude")),
                        toDouble(gpsMap.get("longitude")))
                : null;

        Map<String, Object> statusInfoMap = (Map<String, Object>) document.get("statusInfo");
        BlueRibbonRawData.StatusInfo statusInfo = statusInfoMap != null
                ? new BlueRibbonRawData.StatusInfo(
                        (String) statusInfoMap.get("parking"),
                        (String) statusInfoMap.get("menu"))
                : null;

        java.util.List<String> foodTypes = (java.util.List<String>) document.get("foodTypes");

        return new BlueRibbonRawData(id, headerInfo, defaultInfo, juso, gps, statusInfo, foodTypes);
    }

    private String extractParkingStatus(String parking) {
        if (parking == null) {
            return null;
        }
        if (parking.contains("가능") || parking.contains("발레") || parking.contains("파킹")) {
            return "AVAILABLE";
        }
        if (parking.contains("불가") || parking.contains("없음")) {
            return "NOT_AVAILABLE";
        }
        return null;
    }

    private String normalizeProvince(String siNm) {
        if (siNm == null) {
            return null;
        }
        if (siNm.contains("서울")) return "SEOUL";
        if (siNm.contains("부산")) return "BUSAN";
        if (siNm.contains("인천")) return "INCHEON";
        if (siNm.contains("대구")) return "DAEGU";
        if (siNm.contains("광주")) return "GWANGJU";
        if (siNm.contains("대전")) return "DAEJEON";
        if (siNm.contains("울산")) return "ULSAN";
        if (siNm.contains("세종")) return "SEJONG";
        if (siNm.contains("경기")) return "GYEONGGI";
        if (siNm.contains("강원")) return "GANGWON";
        if (siNm.contains("충북")) return "CHUNGBUK";
        if (siNm.contains("충남")) return "CHUNGNAM";
        if (siNm.contains("전북")) return "JEONBUK";
        if (siNm.contains("전남")) return "JEONNAM";
        if (siNm.contains("경북")) return "GYEONGBUK";
        if (siNm.contains("경남")) return "GYEONGNAM";
        if (siNm.contains("제주")) return "JEJU";
        return siNm;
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
}
