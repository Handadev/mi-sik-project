'use client';

/**
 * MapMarker - 네이버 지도 마커 컴포넌트
 *
 * 맛집 위치를 지도에 표시하는 마커 컴포넌트
 */

import { useEffect, useRef } from 'react';

export interface MarkerPosition {
  lat: number;
  lng: number;
}

export interface MarkerIcon {
  content: string;
  size?: { width: number; height: number };
  anchor?: { x: number; y: number };
}

export interface MapMarkerProps {
  /** 지도 인스턴스 */
  map: naver.maps.Map | null;
  /** 마커 위치 */
  position: MarkerPosition;
  /** 마커 제목 (툴팁) */
  title?: string;
  /** 커스텀 아이콘 */
  icon?: MarkerIcon;
  /** 클릭 가능 여부 */
  clickable?: boolean;
  /** 표시 여부 */
  visible?: boolean;
  /** 클릭 이벤트 핸들러 */
  onClick?: (marker: naver.maps.Marker) => void;
  /** 마우스오버 이벤트 핸들러 */
  onMouseOver?: (marker: naver.maps.Marker) => void;
  /** 마우스아웃 이벤트 핸들러 */
  onMouseOut?: (marker: naver.maps.Marker) => void;
  /** 마커 데이터 (클릭 이벤트 등에서 활용) */
  data?: unknown;
}

export default function MapMarker({
  map,
  position,
  title,
  icon,
  clickable = true,
  visible = true,
  onClick,
  onMouseOver,
  onMouseOut,
  data,
}: MapMarkerProps) {
  const markerRef = useRef<naver.maps.Marker | null>(null);
  const listenersRef = useRef<naver.maps.MapEventListener[]>([]);

  // 마커 생성 및 초기화
  useEffect(() => {
    if (!map || typeof window === 'undefined' || !window.naver?.maps) {
      return;
    }

    // 이미 마커가 있으면 생성하지 않음
    if (markerRef.current) {
      return;
    }

    const markerOptions: naver.maps.MarkerOptions = {
      map,
      position: new naver.maps.LatLng(position.lat, position.lng),
      title,
      clickable,
      visible,
    };

    // 커스텀 아이콘 설정
    if (icon) {
      markerOptions.icon = {
        content: icon.content,
        size: icon.size
          ? new naver.maps.Size(icon.size.width, icon.size.height)
          : undefined,
        anchor: icon.anchor
          ? new naver.maps.Point(icon.anchor.x, icon.anchor.y)
          : undefined,
      };
    }

    const marker = new naver.maps.Marker(markerOptions);
    markerRef.current = marker;

    // 이벤트 리스너 등록
    if (onClick) {
      const listener = naver.maps.Event.addListener(marker, 'click', () => {
        onClick(marker);
      });
      listenersRef.current.push(listener);
    }

    if (onMouseOver) {
      const listener = naver.maps.Event.addListener(marker, 'mouseover', () => {
        onMouseOver(marker);
      });
      listenersRef.current.push(listener);
    }

    if (onMouseOut) {
      const listener = naver.maps.Event.addListener(marker, 'mouseout', () => {
        onMouseOut(marker);
      });
      listenersRef.current.push(listener);
    }

    // 클린업
    return () => {
      // 이벤트 리스너 제거
      if (window.naver?.maps?.Event) {
        listenersRef.current.forEach((listener) => {
          naver.maps.Event.removeListener(listener);
        });
      }
      listenersRef.current = [];

      // 마커 제거
      if (markerRef.current) {
        markerRef.current.setMap(null);
        markerRef.current = null;
      }
    };
  }, [map, icon, title, clickable, visible, onClick, onMouseOver, onMouseOut]);

  // 위치 업데이트
  useEffect(() => {
    if (markerRef.current && window.naver?.maps) {
      const newPosition = new naver.maps.LatLng(position.lat, position.lng);
      markerRef.current.setPosition(newPosition);
    }
  }, [position.lat, position.lng]);

  // 가시성 업데이트
  useEffect(() => {
    if (markerRef.current) {
      markerRef.current.setVisible(visible);
    }
  }, [visible]);

  // 이 컴포넌트는 UI를 렌더링하지 않음 (마커는 지도에 직접 렌더링)
  return null;
}
