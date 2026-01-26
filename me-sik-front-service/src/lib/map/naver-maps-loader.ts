/**
 * Naver Maps API Script Loader
 *
 * Next.js에서 Naver Maps API를 안전하게 로드하기 위한 유틸리티
 */

const NAVER_MAP_CLIENT_ID = process.env.NEXT_PUBLIC_NAVER_MAP_CLIENT_ID;
const NAVER_MAP_SCRIPT_URL = `https://oapi.map.naver.com/openapi/v3/maps.js?ncpClientId=${NAVER_MAP_CLIENT_ID}`;

// 스크립트 로딩 상태 추적
let loadPromise: Promise<void> | null = null;
let isLoaded = false;

/**
 * Naver Maps API 스크립트 URL 반환
 */
export function getNaverMapScriptUrl(): string {
  if (!NAVER_MAP_CLIENT_ID) {
    console.warn(
      '[NaverMaps] NEXT_PUBLIC_NAVER_MAP_CLIENT_ID 환경 변수가 설정되지 않았습니다.'
    );
  }
  return NAVER_MAP_SCRIPT_URL;
}

/**
 * Naver Maps API가 로드되었는지 확인
 */
export function isNaverMapsLoaded(): boolean {
  return isLoaded && typeof window !== 'undefined' && !!window.naver?.maps;
}

/**
 * Naver Maps API 로드 완료 대기
 * Script onLoad 콜백에서 호출
 */
export function onNaverMapsLoad(): void {
  isLoaded = true;
}

/**
 * Naver Maps API를 프로그래밍 방식으로 로드
 * 이미 로드되었으면 즉시 resolve
 */
export function loadNaverMapsScript(): Promise<void> {
  // 이미 로드됨
  if (isNaverMapsLoaded()) {
    return Promise.resolve();
  }

  // 로딩 중
  if (loadPromise) {
    return loadPromise;
  }

  // 서버 사이드에서는 reject
  if (typeof window === 'undefined') {
    return Promise.reject(new Error('Naver Maps는 클라이언트에서만 로드 가능'));
  }

  loadPromise = new Promise((resolve, reject) => {
    // 이미 스크립트가 존재하는지 확인
    const existingScript = document.querySelector(
      `script[src*="oapi.map.naver.com"]`
    );

    if (existingScript) {
      // 스크립트는 있지만 아직 로드 안 됨
      existingScript.addEventListener('load', () => {
        isLoaded = true;
        resolve();
      });
      existingScript.addEventListener('error', () => {
        reject(new Error('Naver Maps 스크립트 로드 실패'));
      });
      return;
    }

    // 새 스크립트 생성
    const script = document.createElement('script');
    script.src = NAVER_MAP_SCRIPT_URL;
    script.async = true;

    script.onload = () => {
      isLoaded = true;
      resolve();
    };

    script.onerror = () => {
      loadPromise = null;
      reject(new Error('Naver Maps 스크립트 로드 실패'));
    };

    document.head.appendChild(script);
  });

  return loadPromise;
}

/**
 * 서울 시청 기본 좌표 (지도 초기 중심)
 */
export const DEFAULT_CENTER = {
  lat: 37.5665,
  lng: 126.978,
};

/**
 * 기본 줌 레벨
 */
export const DEFAULT_ZOOM = 15;

/**
 * 줌 레벨 범위
 */
export const ZOOM_RANGE = {
  min: 6,
  max: 21,
};
