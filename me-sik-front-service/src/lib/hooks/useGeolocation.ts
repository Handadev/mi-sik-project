'use client';

/**
 * useGeolocation - Geolocation API 훅
 *
 * 브라우저의 Geolocation API를 사용하여 사용자 위치를 가져오는 훅
 */

import { useState, useCallback } from 'react';

export interface GeolocationPosition {
  lat: number;
  lng: number;
  accuracy?: number;
}

export type GeolocationErrorCode =
  | 'PERMISSION_DENIED'
  | 'POSITION_UNAVAILABLE'
  | 'TIMEOUT'
  | 'NOT_SUPPORTED';

export interface GeolocationError {
  code: GeolocationErrorCode;
  message: string;
}

export interface UseGeolocationOptions {
  /** 고정밀도 사용 여부 */
  enableHighAccuracy?: boolean;
  /** 타임아웃 (ms) */
  timeout?: number;
  /** 캐시된 위치의 최대 수명 (ms) */
  maximumAge?: number;
}

export interface UseGeolocationReturn {
  /** 현재 위치 */
  position: GeolocationPosition | null;
  /** 에러 정보 */
  error: GeolocationError | null;
  /** 로딩 상태 */
  isLoading: boolean;
  /** 위치 서비스 지원 여부 */
  isSupported: boolean;
  /** 현재 위치 가져오기 */
  getCurrentPosition: () => void;
  /** 에러 초기화 */
  clearError: () => void;
}

// 에러 코드 변환
function getErrorCode(code: number): GeolocationErrorCode {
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
function getErrorMessage(code: GeolocationErrorCode): string {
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

export default function useGeolocation(
  options: UseGeolocationOptions = {}
): UseGeolocationReturn {
  const {
    enableHighAccuracy = true,
    timeout = 10000,
    maximumAge = 0,
  } = options;

  const [position, setPosition] = useState<GeolocationPosition | null>(null);
  const [error, setError] = useState<GeolocationError | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  // Geolocation 지원 여부
  const isSupported =
    typeof window !== 'undefined' && 'geolocation' in navigator;

  // 현재 위치 가져오기
  const getCurrentPosition = useCallback(() => {
    if (!isSupported) {
      setError({
        code: 'NOT_SUPPORTED',
        message: getErrorMessage('NOT_SUPPORTED'),
      });
      return;
    }

    setIsLoading(true);
    setError(null);

    navigator.geolocation.getCurrentPosition(
      (pos) => {
        setIsLoading(false);
        setPosition({
          lat: pos.coords.latitude,
          lng: pos.coords.longitude,
          accuracy: pos.coords.accuracy,
        });
      },
      (err) => {
        setIsLoading(false);
        const code = getErrorCode(err.code);
        setError({
          code,
          message: getErrorMessage(code),
        });
      },
      {
        enableHighAccuracy,
        timeout,
        maximumAge,
      }
    );
  }, [isSupported, enableHighAccuracy, timeout, maximumAge]);

  // 에러 초기화
  const clearError = useCallback(() => {
    setError(null);
  }, []);

  return {
    position,
    error,
    isLoading,
    isSupported,
    getCurrentPosition,
    clearError,
  };
}
