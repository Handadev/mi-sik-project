'use client';

/**
 * MapContainer - 네이버 지도 컨테이너 컴포넌트
 *
 * Best Practices 적용:
 * - bundle-dynamic-imports: ssr: false로 클라이언트에서만 로드
 * - rendering-hydration-suppress-warning: 클라이언트 전용 컴포넌트
 */

import { useEffect, useRef, useCallback, useState } from 'react';
import Script from 'next/script';
import {
  getNaverMapScriptUrl,
  onNaverMapsLoad,
  DEFAULT_CENTER,
  DEFAULT_ZOOM,
  ZOOM_RANGE,
} from '@/lib/map/naver-maps-loader';
import MapSkeleton from './MapSkeleton';

export interface MapCenter {
  lat: number;
  lng: number;
}

export interface MapContainerProps {
  /** 지도 중심 좌표 */
  center?: MapCenter;
  /** 줌 레벨 (기본: 15) */
  zoom?: number;
  /** 최소 줌 레벨 */
  minZoom?: number;
  /** 최대 줌 레벨 */
  maxZoom?: number;
  /** 줌 컨트롤 표시 여부 */
  zoomControl?: boolean;
  /** 지도 클릭 이벤트 핸들러 */
  onMapClick?: (e: naver.maps.PointerEvent) => void;
  /** 지도 이동 완료 이벤트 핸들러 */
  onBoundsChanged?: (bounds: naver.maps.Bounds) => void;
  /** 지도 인스턴스 준비 완료 콜백 */
  onMapReady?: (map: naver.maps.Map) => void;
  /** 추가 CSS 클래스 */
  className?: string;
  /** 자식 요소 (마커, 오버레이 등) */
  children?: React.ReactNode;
  /** 테스트용: 스크립트 이미 로드됨 가정 */
  _testScriptLoaded?: boolean;
}

export default function MapContainer({
  center = DEFAULT_CENTER,
  zoom = DEFAULT_ZOOM,
  minZoom = ZOOM_RANGE.min,
  maxZoom = ZOOM_RANGE.max,
  zoomControl = true,
  onMapClick,
  onBoundsChanged,
  onMapReady,
  className = '',
  children,
  _testScriptLoaded = false,
}: MapContainerProps) {
  const mapContainerRef = useRef<HTMLDivElement>(null);
  const mapInstanceRef = useRef<naver.maps.Map | null>(null);
  const [isScriptLoaded, setIsScriptLoaded] = useState(_testScriptLoaded);
  const [isMapReady, setIsMapReady] = useState(false);

  // 스크립트 로드 완료 핸들러
  const handleScriptLoad = useCallback(() => {
    onNaverMapsLoad();
    setIsScriptLoaded(true);
  }, []);

  // 지도 초기화
  useEffect(() => {
    if (!isScriptLoaded || !mapContainerRef.current || mapInstanceRef.current) {
      return;
    }

    // naver.maps가 로드되었는지 확인
    if (typeof window === 'undefined' || !window.naver?.maps) {
      return;
    }

    const mapOptions: naver.maps.MapOptions = {
      center: new naver.maps.LatLng(center.lat, center.lng),
      zoom,
      minZoom,
      maxZoom,
      zoomControl,
      zoomControlOptions: {
        position: naver.maps.Position.TOP_RIGHT,
      },
      mapTypeControl: false,
      scaleControl: true,
      logoControl: true,
      mapDataControl: false,
    };

    const map = new naver.maps.Map(mapContainerRef.current, mapOptions);
    mapInstanceRef.current = map;
    setIsMapReady(true);

    // onMapReady 콜백 호출
    onMapReady?.(map);

    // 이벤트 리스너 등록
    if (onMapClick) {
      naver.maps.Event.addListener(map, 'click', onMapClick);
    }

    if (onBoundsChanged) {
      naver.maps.Event.addListener(map, 'idle', () => {
        const bounds = map.getBounds();
        onBoundsChanged(bounds);
      });
    }

    // 클린업
    return () => {
      if (mapInstanceRef.current) {
        mapInstanceRef.current.destroy();
        mapInstanceRef.current = null;
      }
    };
  }, [
    isScriptLoaded,
    center.lat,
    center.lng,
    zoom,
    minZoom,
    maxZoom,
    zoomControl,
    onMapClick,
    onBoundsChanged,
    onMapReady,
  ]);

  // center 변경 시 지도 중심 이동
  useEffect(() => {
    if (mapInstanceRef.current && isMapReady) {
      const newCenter = new naver.maps.LatLng(center.lat, center.lng);
      mapInstanceRef.current.setCenter(newCenter);
    }
  }, [center.lat, center.lng, isMapReady]);

  // zoom 변경 시 줌 레벨 변경
  useEffect(() => {
    if (mapInstanceRef.current && isMapReady) {
      mapInstanceRef.current.setZoom(zoom);
    }
  }, [zoom, isMapReady]);

  return (
    <>
      <Script
        src={getNaverMapScriptUrl()}
        strategy="afterInteractive"
        onLoad={handleScriptLoad}
      />

      <div
        ref={mapContainerRef}
        data-testid="map-container"
        className={`relative w-full h-full ${className}`}
        style={{ minHeight: '400px' }}
        aria-label="네이버 지도"
        role="application"
      >
        {!isMapReady && <MapSkeleton className="absolute inset-0" />}
        {children}
      </div>
    </>
  );
}
