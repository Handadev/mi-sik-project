'use client';

/**
 * MapCluster - 네이버 지도 마커 클러스터링 컴포넌트
 *
 * 여러 마커를 클러스터로 그룹화하여 표시
 * MarkerClustering 라이브러리 사용
 */

import { useEffect, useRef, useCallback } from 'react';
import { getCategoryMarkerStyle } from '@/lib/constants/markerStyles';
import type { MainCategory } from '@/types/restaurant';

// MarkerClustering 인스턴스 타입
interface MarkerClusteringInstance {
  setMap(map: naver.maps.Map | null): void;
  getMap(): naver.maps.Map | null;
  setMarkers(markers: naver.maps.Marker[]): void;
  getMarkers(): naver.maps.Marker[];
  redraw(): void;
}

export interface ClusterMarkerData {
  id: string;
  lat: number;
  lng: number;
  title?: string;
  mainCategory?: MainCategory | null;
  data?: unknown;
}

export interface ClusterIcon {
  content: string;
  size?: { width: number; height: number };
  anchor?: { x: number; y: number };
}

export interface MapClusterProps {
  /** 지도 인스턴스 */
  map: naver.maps.Map | null;
  /** 마커 데이터 배열 */
  markers: ClusterMarkerData[];
  /** 클러스터로 묶일 최소 마커 수 (기본: 2) */
  minClusterSize?: number;
  /** 클러스터링이 적용될 최대 줌 레벨 (기본: 13) */
  maxZoom?: number;
  /** 그리드 크기 (기본: 120) */
  gridSize?: number;
  /** 클러스터 클릭 시 줌 비활성화 여부 */
  disableClickZoom?: boolean;
  /** 커스텀 클러스터 아이콘 */
  icons?: ClusterIcon[];
  /** 마커 클릭 이벤트 핸들러 */
  onMarkerClick?: (markerData: ClusterMarkerData) => void;
  /** 클러스터 클릭 이벤트 핸들러 (TODO: 향후 구현 예정) */
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  onClusterClick?: (cluster: unknown) => void;
  /** 선택된 마커 ID */
  selectedMarkerId?: string | null;
  /** 호버된 마커 ID */
  hoveredMarkerId?: string | null;
}

/** 마커 상태 타입 */
type MarkerState = 'default' | 'hover' | 'selected';

/** 마커 등장 애니메이션 stagger 딜레이 (ms) */
const MARKER_STAGGER_DELAY = 50;

/**
 * 카테고리별 마커 아이콘 생성 함수
 *
 * 기본/호버: 원형 (카테고리 색 배경 + 흰 아이콘)
 * 선택:      물방울(teardrop) 핀 (카테고리 색 + 흰 원 + 아이콘)
 */
function createMarkerIcon(
  state: MarkerState,
  mainCategory?: MainCategory | null,
  animationDelay: number = 0,
): naver.maps.HtmlIcon {
  const isSelected = state === 'selected';
  const isHover = state === 'hover';

  const style = getCategoryMarkerStyle(mainCategory);
  const bgColor = style.color;
  const iconName = style.iconName;

  const animationStyle = animationDelay >= 0
    ? `animation: markerDrop 0.3s ease-out ${animationDelay}ms both;`
    : '';

  const animationKeyframes = `
    <style>
      @keyframes markerDrop {
        0% { opacity: 0; transform: translateY(-20px) scale(0.8); }
        100% { opacity: 1; transform: translateY(0) scale(1); }
      }
      @media (prefers-reduced-motion: reduce) {
        .marker-shape { animation: none !important; }
      }
    </style>`;

  // 선택 상태: 물방울(teardrop) 핀
  if (isSelected) {
    const shapeW = 40;
    const shapeH = 53;
    const innerSize = 27;
    const iconSize = 18;

    const cx = shapeW / 2;
    const r = cx - 4;
    const cy = 2 + r;
    const tipY = shapeH - 2;
    const k = 0.5523;

    const path = [
      `M${cx} ${cy - r}`,
      `C${(cx - r * k).toFixed(1)} ${cy - r} ${cx - r} ${(cy - r * k).toFixed(1)} ${cx - r} ${cy}`,
      `C${cx - r} ${(cy + r * k).toFixed(1)} ${cx} ${tipY} ${cx} ${tipY}`,
      `C${cx} ${tipY} ${cx + r} ${(cy + r * k).toFixed(1)} ${cx + r} ${cy}`,
      `C${cx + r} ${(cy - r * k).toFixed(1)} ${(cx + r * k).toFixed(1)} ${cy - r} ${cx} ${cy - r}`,
      'Z',
    ].join(' ');

    const innerTop = cy - innerSize / 2;
    const innerLeft = cx - innerSize / 2;

    return {
      content: `
        ${animationKeyframes}
        <div class="marker-shape" style="
          width: ${shapeW}px;
          height: ${shapeH}px;
          position: relative;
          filter: drop-shadow(0 4px 6px rgba(0, 0, 0, 0.15));
          transition: transform 0.2s ease;
          ${animationStyle}
        ">
          <svg viewBox="0 0 ${shapeW} ${shapeH}" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%;">
            <path d="${path}" fill="${bgColor}" />
          </svg>
          <div class="marker-inner" style="
            position: absolute;
            top: ${innerTop}px;
            left: ${innerLeft}px;
            width: ${innerSize}px;
            height: ${innerSize}px;
            background: white;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            z-index: 10;
          ">
            <span class="material-icons" style="
              color: ${bgColor};
              font-size: ${iconSize}px;
            ">${iconName}</span>
          </div>
        </div>`,
      size: new naver.maps.Size(shapeW, shapeH),
      anchor: new naver.maps.Point(shapeW / 2, shapeH),
    };
  }

  // 기본/호버 상태: 원형
  const circleSize = 30;
  const iconSize = 16;
  const hoverBorder = isHover ? 'box-shadow: 0 0 0 2px white;' : '';

  return {
    content: `
      ${animationKeyframes}
      <div class="marker-shape" style="
        width: ${circleSize}px;
        height: ${circleSize}px;
        border-radius: 50%;
        background: ${bgColor};
        display: flex;
        align-items: center;
        justify-content: center;
        filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.2));
        transition: transform 0.2s ease;
        ${hoverBorder}
        ${animationStyle}
      ">
        <span class="material-icons" style="
          color: white;
          font-size: ${iconSize}px;
        ">${iconName}</span>
      </div>`,
    size: new naver.maps.Size(circleSize, circleSize),
    anchor: new naver.maps.Point(circleSize / 2, circleSize / 2),
  };
}

// 기본 클러스터 아이콘 스타일
const DEFAULT_CLUSTER_ICONS: ClusterIcon[] = [
  {
    content: `<div style="
      background: #3b82f6;
      color: white;
      border-radius: 50%;
      width: 40px;
      height: 40px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-weight: bold;
      font-size: 14px;
      box-shadow: 0 2px 6px rgba(0,0,0,0.3);
    "></div>`,
    size: { width: 40, height: 40 },
    anchor: { x: 20, y: 20 },
  },
  {
    content: `<div style="
      background: #2563eb;
      color: white;
      border-radius: 50%;
      width: 50px;
      height: 50px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-weight: bold;
      font-size: 16px;
      box-shadow: 0 2px 6px rgba(0,0,0,0.3);
    "></div>`,
    size: { width: 50, height: 50 },
    anchor: { x: 25, y: 25 },
  },
  {
    content: `<div style="
      background: #1d4ed8;
      color: white;
      border-radius: 50%;
      width: 60px;
      height: 60px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-weight: bold;
      font-size: 18px;
      box-shadow: 0 2px 6px rgba(0,0,0,0.3);
    "></div>`,
    size: { width: 60, height: 60 },
    anchor: { x: 30, y: 30 },
  },
];

export default function MapCluster({
  map,
  markers,
  minClusterSize = 2,
  maxZoom = 13,
  gridSize = 120,
  disableClickZoom = false,
  icons = DEFAULT_CLUSTER_ICONS,
  onMarkerClick,
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  onClusterClick,
  selectedMarkerId,
  hoveredMarkerId,
}: MapClusterProps) {
  const clusteringRef = useRef<MarkerClusteringInstance | null>(null);
  const naverMarkersRef = useRef<naver.maps.Marker[]>([]);
  const listenersRef = useRef<naver.maps.MapEventListener[]>([]);
  const markerMapRef = useRef<Map<string, naver.maps.Marker>>(new Map());

  /** 마커 상태 결정 */
  const getMarkerState = useCallback(
    (markerId: string): MarkerState => {
      if (selectedMarkerId === markerId) return 'selected';
      if (hoveredMarkerId === markerId) return 'hover';
      return 'default';
    },
    [selectedMarkerId, hoveredMarkerId]
  );

  // 마커 데이터를 Naver 마커로 변환
  const createNaverMarkers = useCallback(() => {
    if (!map || !window.naver?.maps || markers.length === 0) {
      return [];
    }

    // 기존 마커 정리
    naverMarkersRef.current.forEach((marker) => {
      marker.setMap(null);
    });
    naverMarkersRef.current = [];
    markerMapRef.current.clear();

    // 기존 리스너 정리
    if (window.naver?.maps?.Event) {
      listenersRef.current.forEach((listener) => {
        naver.maps.Event.removeListener(listener);
      });
    }
    listenersRef.current = [];

    // 새 마커 생성 (stagger 애니메이션 적용)
    const naverMarkers = markers.map((markerData, index) => {
      const state = getMarkerState(markerData.id);
      // 최대 20개까지만 stagger 애니메이션 적용 (성능 고려)
      const animationDelay = index < 20 ? index * MARKER_STAGGER_DELAY : 0;
      const icon = createMarkerIcon(state, markerData.mainCategory, animationDelay);

      const marker = new naver.maps.Marker({
        position: new naver.maps.LatLng(markerData.lat, markerData.lng),
        title: markerData.title,
        icon,
      });

      // 마커 맵에 저장 (ID로 조회용)
      markerMapRef.current.set(markerData.id, marker);

      // 클릭 이벤트 등록
      if (onMarkerClick) {
        const listener = naver.maps.Event.addListener(marker, 'click', () => {
          onMarkerClick(markerData);
        });
        listenersRef.current.push(listener);
      }

      return marker;
    });

    naverMarkersRef.current = naverMarkers;
    return naverMarkers;
  }, [map, markers, onMarkerClick, getMarkerState]);

  // 클러스터 아이콘을 Naver 형식으로 변환
  const convertIcons = useCallback(() => {
    if (!window.naver?.maps) return [];

    return icons.map((icon) => ({
      content: icon.content,
      size: icon.size
        ? new naver.maps.Size(icon.size.width, icon.size.height)
        : undefined,
      anchor: icon.anchor
        ? new naver.maps.Point(icon.anchor.x, icon.anchor.y)
        : undefined,
    }));
  }, [icons]);

  // 마커 초기화 (클러스터링 또는 개별 마커)
  useEffect(() => {
    if (
      !map ||
      typeof window === 'undefined' ||
      !window.naver?.maps ||
      markers.length === 0
    ) {
      return;
    }

    const naverMarkers = createNaverMarkers();

    // MarkerClustering 라이브러리가 있으면 클러스터링 사용
    if (window.MarkerClustering) {
      const clustering = new window.MarkerClustering({
        minClusterSize,
        maxZoom,
        map,
        markers: naverMarkers,
        disableClickZoom,
        gridSize,
        icons: convertIcons(),
        indexGenerator: [10, 50, 100],
        averageCenter: true,
        stylingFunction: (clusterMarker: naver.maps.Marker, count: number) => {
          const element = clusterMarker.getElement();
          if (element) {
            const div = element.querySelector('div');
            if (div) {
              div.innerHTML = String(count);
            }
          }
        },
      });

      clusteringRef.current = clustering;
    } else {
      // MarkerClustering이 없으면 개별 마커를 직접 지도에 표시
      naverMarkers.forEach((marker) => {
        marker.setMap(map);
      });
    }

    // 클린업
    return () => {
      // 리스너 정리
      if (window.naver?.maps?.Event) {
        listenersRef.current.forEach((listener) => {
          naver.maps.Event.removeListener(listener);
        });
      }
      listenersRef.current = [];

      // 마커 정리
      naverMarkersRef.current.forEach((marker) => {
        marker.setMap(null);
      });
      naverMarkersRef.current = [];

      // 클러스터 정리
      if (clusteringRef.current) {
        clusteringRef.current.setMap(null);
        clusteringRef.current = null;
      }
    };
  }, [
    map,
    markers,
    minClusterSize,
    maxZoom,
    gridSize,
    disableClickZoom,
    createNaverMarkers,
    convertIcons,
  ]);

  // 마커 데이터 변경 시 업데이트
  useEffect(() => {
    if (markers.length > 0) {
      const naverMarkers = createNaverMarkers();

      if (clusteringRef.current) {
        // 클러스터링 사용 시
        clusteringRef.current.setMarkers(naverMarkers);
      } else if (map && window.naver?.maps) {
        // 개별 마커 사용 시 - 직접 지도에 표시
        naverMarkers.forEach((marker) => {
          marker.setMap(map);
        });
      }
    }
  }, [markers, createNaverMarkers, map]);

  // 선택/호버 상태 변경 시 해당 마커 아이콘만 업데이트 (애니메이션 없이)
  useEffect(() => {
    if (!window.naver?.maps || markerMapRef.current.size === 0) return;

    // 모든 마커의 아이콘을 현재 상태에 맞게 업데이트 (애니메이션 딜레이 -1로 비활성화)
    markers.forEach((markerData) => {
      const marker = markerMapRef.current.get(markerData.id);
      if (marker) {
        const state = getMarkerState(markerData.id);
        const icon = createMarkerIcon(state, markerData.mainCategory, -1);
        marker.setIcon(icon);
      }
    });
  }, [selectedMarkerId, hoveredMarkerId, markers, getMarkerState]);

  // 이 컴포넌트는 UI를 렌더링하지 않음
  return null;
}
