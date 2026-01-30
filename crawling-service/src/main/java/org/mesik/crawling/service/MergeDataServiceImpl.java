package org.mesik.crawling.service;

import org.mesik.crawling.domain.entity.Restaurant;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 레스토랑 데이터 병합 서비스 구현체
 * Null-fill 전략을 사용하여 기존 값이 없는 필드만 새 값으로 채움
 */
@Service
public class MergeDataServiceImpl implements MergeDataService {

    @Override
    public Restaurant merge(Restaurant existing, Restaurant incoming) {
        if (existing == null) {
            return incoming;
        }
        if (incoming == null) {
            return existing;
        }

        return Restaurant.builder()
                // ID는 existing 우선
                .id(existing.getId())
                // 기본 정보 - Null-fill
                .name(nullFill(existing.getName(), incoming.getName()))
                .address(nullFill(existing.getAddress(), incoming.getAddress()))
                .normalizedAddress(nullFill(existing.getNormalizedAddress(), incoming.getNormalizedAddress()))
                .phone(nullFill(existing.getPhone(), incoming.getPhone()))
                .parkingYn(nullFill(existing.getParkingYn(), incoming.getParkingYn()))
                .valetYn(nullFill(existing.getValetYn(), incoming.getValetYn()))
                .province(nullFill(existing.getProvince(), incoming.getProvince()))
                // 복합 객체 병합
                .cpId(mergeCpId(existing.getCpId(), incoming.getCpId()))
                .site(mergeSite(existing.getSite(), incoming.getSite()))
                .score(mergeScore(existing.getScore(), incoming.getScore()))
                .menu(mergeMenu(existing.getMenu(), incoming.getMenu()))
                // mainCategory
                .mainCategory(nullFill(existing.getMainCategory(), incoming.getMainCategory()))
                // 좌표 및 인덱스
                .coordinates(nullFill(existing.getCoordinates(), incoming.getCoordinates()))
                .h3Index(nullFill(existing.getH3Index(), incoming.getH3Index()))
                .operatingHour(nullFill(existing.getOperatingHour(), incoming.getOperatingHour()))
                // foodTypes 합집합
                .foodTypes(mergeFoodTypes(existing.getFoodTypes(), incoming.getFoodTypes()))
                // 타임스탬프
                .createdAt(existing.getCreatedAt()) // existing 유지
                .updatedAt(LocalDateTime.now()) // 현재 시간으로 갱신
                .build();
    }

    @Override
    public Restaurant mergeAll(List<Restaurant> restaurants) {
        if (restaurants == null || restaurants.isEmpty()) {
            return null;
        }

        Restaurant result = restaurants.getFirst();
        for (int i = 1; i < restaurants.size(); i++) {
            result = merge(result, restaurants.get(i));
        }
        return result;
    }

    @Override
    public List<String> mergeFoodTypes(List<String> existing, List<String> incoming) {
        if (existing == null && incoming == null) {
            return new ArrayList<>();
        }
        if (existing == null) {
            return new ArrayList<>(incoming);
        }
        if (incoming == null) {
            return new ArrayList<>(existing);
        }

        // LinkedHashSet으로 순서 유지하면서 중복 제거
        Set<String> merged = new LinkedHashSet<>(existing);
        merged.addAll(incoming);
        return new ArrayList<>(merged);
    }

    /**
     * Null-fill 전략: existing이 null이면 incoming 사용
     */
    private <T> T nullFill(T existing, T incoming) {
        return existing != null ? existing : incoming;
    }

    /**
     * CP ID 병합 - 각 CP별 ID를 개별적으로 병합
     */
    private Restaurant.CpId mergeCpId(Restaurant.CpId existing, Restaurant.CpId incoming) {
        if (existing == null && incoming == null) {
            return null;
        }
        if (existing == null) {
            return incoming;
        }
        if (incoming == null) {
            return existing;
        }

        return Restaurant.CpId.builder()
                .blueRibbonId(nullFill(existing.getBlueRibbonId(), incoming.getBlueRibbonId()))
                .sikSinId(nullFill(existing.getSikSinId(), incoming.getSikSinId()))
                .michelinId(nullFill(existing.getMichelinId(), incoming.getMichelinId()))
                .build();
    }

    /**
     * Site 병합 - 각 사이트별 URL을 개별적으로 병합
     */
    private Restaurant.Site mergeSite(Restaurant.Site existing, Restaurant.Site incoming) {
        if (existing == null && incoming == null) {
            return null;
        }
        if (existing == null) {
            return incoming;
        }
        if (incoming == null) {
            return existing;
        }

        return Restaurant.Site.builder()
                .restaurantSite(nullFill(existing.getRestaurantSite(), incoming.getRestaurantSite()))
                .blueRibbonSite(nullFill(existing.getBlueRibbonSite(), incoming.getBlueRibbonSite()))
                .sikSinSite(nullFill(existing.getSikSinSite(), incoming.getSikSinSite()))
                .michelinSite(nullFill(existing.getMichelinSite(), incoming.getMichelinSite()))
                .build();
    }

    /**
     * Score 병합 - 각 CP별 점수를 개별적으로 병합
     */
    private Restaurant.Score mergeScore(Restaurant.Score existing, Restaurant.Score incoming) {
        if (existing == null && incoming == null) {
            return null;
        }
        if (existing == null) {
            return incoming;
        }
        if (incoming == null) {
            return existing;
        }

        return Restaurant.Score.builder()
                .blueRibbonScore(nullFill(existing.getBlueRibbonScore(), incoming.getBlueRibbonScore()))
                .sikSinScore(nullFill(existing.getSikSinScore(), incoming.getSikSinScore()))
                .michelinScore(nullFill(existing.getMichelinScore(), incoming.getMichelinScore()))
                .build();
    }

    /**
     * Menu 병합 - 각 CP별 메뉴를 개별적으로 병합
     */
    private Restaurant.Menu mergeMenu(Restaurant.Menu existing, Restaurant.Menu incoming) {
        if (existing == null && incoming == null) {
            return null;
        }
        if (existing == null) {
            return incoming;
        }
        if (incoming == null) {
            return existing;
        }

        return Restaurant.Menu.builder()
                .blueRibbonMenu(nullFill(existing.getBlueRibbonMenu(), incoming.getBlueRibbonMenu()))
                .sikSinMenu(nullFill(existing.getSikSinMenu(), incoming.getSikSinMenu()))
                .build();
    }
}
