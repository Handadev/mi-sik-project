'use client';

/**
 * useNaverMap - 네이버 지도 인스턴스 관리 훅
 *
 * 재사용 가능한 지도 로직 추출 (리팩토링)
 */

import { useEffect, useRef, useState, useCallback } from 'react';
import { DEFAULT_CENTER, DEFAULT_ZOOM, ZOOM_RANGE } from '@/lib/map';

export interface UseNaverMapOptions {
  /** 지도 컨테이너 ref */
  containerRef: React.RefObject<HTMLDivElement | null>;
  /** 지도 중심 좌표 */
  center?: { lat: number; lng: number };
  /** 줌 레벨 */
  zoom?: number;
  /** 최소 줌 레벨 */
  minZoom?: number;
  /** 최대 줌 레벨 */
  maxZoom?: number;
  /** 줌 컨트롤 표시 */
  zoomControl?: boolean;
  /** 스크립트 로드 완료 여부 */
  isScriptLoaded?: boolean;
}

export interface UseNaverMapReturn {
  /** 지도 인스턴스 */
  map: naver.maps.Map | null;
  /** 지도 준비 완료 여부 */
  isReady: boolean;
  /** 지도 중심 이동 */
  panTo: (lat: number, lng: number) => void;
  /** 줌 레벨 변경 */
  setZoom: (zoom: number) => void;
  /** 현재 줌 레벨 가져오기 */
  getZoom: () => number;
  /** 현재 중심 좌표 가져오기 */
  getCenter: () => { lat: number; lng: number } | null;
  /** 지도 bounds 가져오기 */
  getBounds: () => naver.maps.Bounds | null;
}

export default function useNaverMap({
  containerRef,
  center = DEFAULT_CENTER,
  zoom = DEFAULT_ZOOM,
  minZoom = ZOOM_RANGE.min,
  maxZoom = ZOOM_RANGE.max,
  zoomControl = true,
  isScriptLoaded = false,
}: UseNaverMapOptions): UseNaverMapReturn {
  const mapRef = useRef<naver.maps.Map | null>(null);
  const [isReady, setIsReady] = useState(false);

  // 지도 초기화
  useEffect(() => {
    if (!isScriptLoaded || !containerRef.current || mapRef.current) {
      return;
    }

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

    const map = new naver.maps.Map(containerRef.current, mapOptions);
    mapRef.current = map;
    setIsReady(true);

    return () => {
      if (mapRef.current) {
        mapRef.current.destroy();
        mapRef.current = null;
        setIsReady(false);
      }
    };
  }, [
    isScriptLoaded,
    containerRef,
    center.lat,
    center.lng,
    zoom,
    minZoom,
    maxZoom,
    zoomControl,
  ]);

  // 지도 중심 이동
  const panTo = useCallback((lat: number, lng: number) => {
    if (mapRef.current) {
      const newCenter = new naver.maps.LatLng(lat, lng);
      mapRef.current.panTo(newCenter);
    }
  }, []);

  // 줌 레벨 변경
  const setZoom = useCallback((newZoom: number) => {
    if (mapRef.current) {
      mapRef.current.setZoom(newZoom);
    }
  }, []);

  // 현재 줌 레벨 가져오기
  const getZoom = useCallback(() => {
    return mapRef.current?.getZoom() ?? DEFAULT_ZOOM;
  }, []);

  // 현재 중심 좌표 가져오기
  const getCenter = useCallback(() => {
    if (!mapRef.current) return null;
    const center = mapRef.current.getCenter() as naver.maps.LatLng;
    return { lat: center.lat(), lng: center.lng() };
  }, []);

  // 지도 bounds 가져오기
  const getBounds = useCallback(() => {
    return mapRef.current?.getBounds() ?? null;
  }, []);

  return {
    map: mapRef.current,
    isReady,
    panTo,
    setZoom,
    getZoom,
    getCenter,
    getBounds,
  };
}
