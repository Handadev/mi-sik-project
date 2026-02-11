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

/** 스크립트 로딩 타임아웃 (밀리초) */
const SCRIPT_LOAD_TIMEOUT = 15000;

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
  /** 테스트용: 스크립트 에러 상태 시뮬레이션 */
  _testScriptError?: boolean;
  /** 테스트용: 타임아웃 상태 시뮬레이션 */
  _testTimeout?: boolean;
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
  _testScriptError = false,
  _testTimeout = false,
}: MapContainerProps) {
  const mapContainerRef = useRef<HTMLDivElement>(null);
  const mapInstanceRef = useRef<naver.maps.Map | null>(null);
  // 초기값에서 이미 로드된 스크립트 감지 (페이지 이동 후 복귀 시)
  const [isScriptLoaded, setIsScriptLoaded] = useState(() => {
    if (_testScriptLoaded) return true;
    // SSR에서는 window가 없으므로 false, 클라이언트에서 이미 로드되어 있으면 true
    return typeof window !== 'undefined' && !!window.naver?.maps;
  });
  const [isMapReady, setIsMapReady] = useState(false);
  const [error, setError] = useState<string | null>(
    _testScriptError ? '지도 스크립트를 불러오는데 실패했습니다' : null
  );

  // 스크립트 로드 완료 핸들러
  const handleScriptLoad = useCallback(() => {
    onNaverMapsLoad();
    setIsScriptLoaded(true);
    setError(null);
  }, []);

  // 스크립트 로드 에러 핸들러
  const handleScriptError = useCallback(() => {
    setError('지도 스크립트를 불러오는데 실패했습니다');
  }, []);

  // 다시 시도 핸들러
  const handleRetry = useCallback(() => {
    window.location.reload();
  }, []);

  // 타임아웃 처리
  useEffect(() => {
    // 이미 지도가 준비되었거나 에러가 있으면 타이머 불필요
    if (isMapReady || error) return;
    // 테스트 모드가 아니고 스크립트가 로드되었으면 타이머 불필요
    if (isScriptLoaded && !_testTimeout) return;

    const timer = setTimeout(() => {
      if (!isMapReady && !error) {
        setError('지도 로딩 시간이 초과되었습니다');
      }
    }, SCRIPT_LOAD_TIMEOUT);

    return () => clearTimeout(timer);
  }, [isMapReady, error, isScriptLoaded, _testTimeout]);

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
    // 외부 시스템(네이버 지도 API) 초기화 완료 후 상태 동기화
    // eslint-disable-next-line react-hooks/set-state-in-effect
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
        onError={handleScriptError}
      />

      <div
        data-testid="map-container"
        className={`relative w-full h-full ${className}`}
        style={{ minHeight: '400px' }}
        aria-label="네이버 지도"
        role="application"
      >
        {/* Naver Maps 전용 div: React가 자식을 관리하지 않아 destroy() 시 DOM 충돌 방지 */}
        <div ref={mapContainerRef} className="w-full h-full" />
        {!isMapReady && (
          <MapSkeleton
            className="absolute inset-0 z-10"
            error={error}
            onRetry={handleRetry}
          />
        )}
        {children}
      </div>
    </>
  );
}
