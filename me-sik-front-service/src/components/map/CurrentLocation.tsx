'use client';

/**
 * CurrentLocation - 현재 위치 버튼 컴포넌트
 *
 * Geolocation API를 사용하여 사용자의 현재 위치를 가져옴
 */

import { useState, useCallback } from 'react';
import { Locate, Loader2 } from 'lucide-react';

export interface Location {
  lat: number;
  lng: number;
}

export type LocationErrorCode =
  | 'PERMISSION_DENIED'
  | 'POSITION_UNAVAILABLE'
  | 'TIMEOUT'
  | 'NOT_SUPPORTED';

export interface LocationError {
  code: LocationErrorCode;
  message: string;
}

export interface CurrentLocationProps {
  /** 위치 획득 성공 콜백 */
  onLocationFound: (location: Location) => void;
  /** 에러 발생 콜백 */
  onError?: (error: LocationError) => void;
  /** 추가 CSS 클래스 */
  className?: string;
  /** 버튼 크기 */
  size?: 'sm' | 'md' | 'lg';
}

// 에러 코드 변환
function getErrorCode(code: number): LocationErrorCode {
  switch (code) {
    case 1:
      return 'PERMISSION_DENIED';
    case 2:
      return 'POSITION_UNAVAILABLE';
    case 3:
      return 'TIMEOUT';
    default:
      return 'POSITION_UNAVAILABLE';
  }
}

// 에러 메시지 한글화
function getErrorMessage(code: LocationErrorCode): string {
  switch (code) {
    case 'PERMISSION_DENIED':
      return '위치 권한이 거부되었습니다. 브라우저 설정에서 위치 권한을 허용해주세요.';
    case 'POSITION_UNAVAILABLE':
      return '현재 위치를 확인할 수 없습니다.';
    case 'TIMEOUT':
      return '위치 요청 시간이 초과되었습니다. 다시 시도해주세요.';
    case 'NOT_SUPPORTED':
      return '이 브라우저는 위치 서비스를 지원하지 않습니다.';
    default:
      return '위치를 가져오는 중 오류가 발생했습니다.';
  }
}

// 크기별 스타일
const sizeStyles = {
  sm: 'w-8 h-8',
  md: 'w-10 h-10',
  lg: 'w-12 h-12',
};

const iconSizes = {
  sm: 16,
  md: 20,
  lg: 24,
};

export default function CurrentLocation({
  onLocationFound,
  onError,
  className = '',
  size = 'md',
}: CurrentLocationProps) {
  const [isLoading, setIsLoading] = useState(false);

  // Geolocation 지원 여부
  const isSupported =
    typeof window !== 'undefined' && 'geolocation' in navigator;

  // 현재 위치 가져오기
  const getCurrentLocation = useCallback(() => {
    if (!isSupported) {
      onError?.({
        code: 'NOT_SUPPORTED',
        message: getErrorMessage('NOT_SUPPORTED'),
      });
      return;
    }

    setIsLoading(true);

    navigator.geolocation.getCurrentPosition(
      (position) => {
        setIsLoading(false);
        onLocationFound({
          lat: position.coords.latitude,
          lng: position.coords.longitude,
        });
      },
      (error) => {
        setIsLoading(false);
        const code = getErrorCode(error.code);
        onError?.({
          code,
          message: getErrorMessage(code),
        });
      },
      {
        enableHighAccuracy: true,
        timeout: 10000,
        maximumAge: 0,
      }
    );
  }, [isSupported, onLocationFound, onError]);

  return (
    <button
      type="button"
      onClick={getCurrentLocation}
      disabled={!isSupported || isLoading}
      aria-label="현재 위치로 이동"
      aria-busy={isLoading}
      className={`
        ${sizeStyles[size]}
        flex items-center justify-center
        bg-white rounded-lg shadow-md
        border border-gray-200
        hover:bg-gray-50 hover:border-gray-300
        disabled:opacity-50 disabled:cursor-not-allowed
        transition-all duration-200
        focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2
        ${className}
      `}
    >
      {isLoading ? (
        <Loader2
          data-testid="loading-indicator"
          className="animate-spin text-blue-500"
          size={iconSizes[size]}
        />
      ) : (
        <Locate
          data-testid="location-icon"
          className="text-gray-600"
          size={iconSizes[size]}
        />
      )}
    </button>
  );
}
