'use client';

/**
 * MapOverlay - 네이버 지도 정보창(InfoWindow) 컴포넌트
 *
 * 맛집 미리보기 정보를 표시하는 오버레이
 */

import { useEffect, useRef, ReactNode } from 'react';
import { renderToStaticMarkup } from 'react-dom/server';

export interface OverlayPosition {
  lat: number;
  lng: number;
}

export interface MapOverlayProps {
  /** 지도 인스턴스 */
  map: naver.maps.Map | null;
  /** 오버레이 위치 */
  position: OverlayPosition;
  /** 오버레이 표시 여부 */
  isOpen: boolean;
  /** 오버레이 최대 너비 */
  maxWidth?: number;
  /** 오버레이 배경색 */
  backgroundColor?: string;
  /** 오버레이 테두리 색 */
  borderColor?: string;
  /** 오버레이 테두리 두께 */
  borderWidth?: number;
  /** 픽셀 오프셋 */
  pixelOffset?: { x: number; y: number };
  /** 앵커(화살표) 비활성화 */
  disableAnchor?: boolean;
  /** 자동 팬 비활성화 */
  disableAutoPan?: boolean;
  /** 닫기 버튼 클릭 핸들러 */
  onClose?: () => void;
  /** 오버레이 내용 */
  children: ReactNode;
}

export default function MapOverlay({
  map,
  position,
  isOpen,
  maxWidth = 300,
  backgroundColor = '#fff',
  borderColor = '#e5e7eb',
  borderWidth = 1,
  pixelOffset,
  disableAnchor = false,
  disableAutoPan = false,
  onClose,
  children,
}: MapOverlayProps) {
  const infoWindowRef = useRef<naver.maps.InfoWindow | null>(null);

  // InfoWindow 생성
  useEffect(() => {
    if (!map || typeof window === 'undefined' || !window.naver?.maps) {
      return;
    }

    // children을 HTML 문자열로 변환
    const contentHtml = renderToStaticMarkup(
      <div className="map-overlay-content">{children}</div>
    );

    // 오버레이 스타일을 포함한 wrapper
    const wrappedContent = `
      <div style="
        background: ${backgroundColor};
        border: ${borderWidth}px solid ${borderColor};
        border-radius: 8px;
        padding: 12px;
        box-shadow: 0 2px 8px rgba(0,0,0,0.15);
        max-width: ${maxWidth}px;
        position: relative;
      ">
        ${
          onClose
            ? `
          <button
            onclick="window.__mapOverlayClose && window.__mapOverlayClose()"
            style="
              position: absolute;
              top: 8px;
              right: 8px;
              background: none;
              border: none;
              cursor: pointer;
              font-size: 18px;
              color: #6b7280;
              padding: 0;
              line-height: 1;
            "
            aria-label="닫기"
          >×</button>
        `
            : ''
        }
        ${contentHtml}
      </div>
    `;

    // 닫기 버튼 핸들러 등록
    if (onClose) {
      (window as unknown as { __mapOverlayClose?: () => void }).__mapOverlayClose = onClose;
    }

    const infoWindowOptions: naver.maps.InfoWindowOptions = {
      content: wrappedContent,
      maxWidth,
      backgroundColor: 'transparent',
      borderWidth: 0,
      disableAnchor,
      disableAutoPan,
      pixelOffset: pixelOffset
        ? new naver.maps.Point(pixelOffset.x, pixelOffset.y)
        : undefined,
    };

    const infoWindow = new naver.maps.InfoWindow(infoWindowOptions);
    infoWindowRef.current = infoWindow;

    // 클린업
    return () => {
      if (infoWindowRef.current) {
        infoWindowRef.current.close();
        infoWindowRef.current = null;
      }

      // 전역 핸들러 정리
      if ((window as unknown as { __mapOverlayClose?: () => void }).__mapOverlayClose) {
        delete (window as unknown as { __mapOverlayClose?: () => void }).__mapOverlayClose;
      }
    };
  }, [
    map,
    children,
    maxWidth,
    backgroundColor,
    borderColor,
    borderWidth,
    pixelOffset,
    disableAnchor,
    disableAutoPan,
    onClose,
  ]);

  // isOpen 상태에 따라 열기/닫기
  useEffect(() => {
    if (!map || !infoWindowRef.current || !window.naver?.maps) {
      return;
    }

    const pos = new naver.maps.LatLng(position.lat, position.lng);

    if (isOpen) {
      infoWindowRef.current.open(map, pos);
    } else {
      infoWindowRef.current.close();
    }
  }, [map, isOpen, position.lat, position.lng]);

  // position 변경 시 위치 업데이트
  useEffect(() => {
    if (infoWindowRef.current && isOpen && window.naver?.maps) {
      const newPos = new naver.maps.LatLng(position.lat, position.lng);
      infoWindowRef.current.setPosition(newPos);
    }
  }, [position.lat, position.lng, isOpen]);

  // 이 컴포넌트는 UI를 렌더링하지 않음 (InfoWindow는 지도에 직접 렌더링)
  return null;
}
