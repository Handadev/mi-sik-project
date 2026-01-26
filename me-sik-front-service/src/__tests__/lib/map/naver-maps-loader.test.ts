/**
 * Naver Maps Loader 테스트
 */

import { describe, it, expect, beforeEach, jest } from '@jest/globals';
import {
  getNaverMapScriptUrl,
  isNaverMapsLoaded,
  onNaverMapsLoad,
  DEFAULT_CENTER,
  DEFAULT_ZOOM,
  ZOOM_RANGE,
} from '@/lib/map/naver-maps-loader';

describe('naver-maps-loader', () => {
  beforeEach(() => {
    jest.resetModules();
  });

  describe('getNaverMapScriptUrl', () => {
    it('Naver Maps API 스크립트 URL을 반환해야 함', () => {
      const url = getNaverMapScriptUrl();
      expect(url).toContain('oapi.map.naver.com');
      expect(url).toContain('ncpClientId');
    });
  });

  describe('isNaverMapsLoaded', () => {
    it('초기 상태에서는 false를 반환해야 함', () => {
      // window.naver가 없는 상태
      expect(isNaverMapsLoaded()).toBe(false);
    });
  });

  describe('onNaverMapsLoad', () => {
    it('로드 완료 시 상태를 업데이트해야 함', () => {
      // window.naver 모킹
      Object.defineProperty(window, 'naver', {
        value: {
          maps: {
            Map: jest.fn(),
            LatLng: jest.fn(),
          },
        },
        writable: true,
        configurable: true,
      });

      onNaverMapsLoad();
      expect(isNaverMapsLoaded()).toBe(true);
    });
  });

  describe('DEFAULT_CENTER', () => {
    it('서울 시청 좌표를 반환해야 함', () => {
      expect(DEFAULT_CENTER.lat).toBeCloseTo(37.5665, 2);
      expect(DEFAULT_CENTER.lng).toBeCloseTo(126.978, 2);
    });
  });

  describe('DEFAULT_ZOOM', () => {
    it('기본 줌 레벨 15를 반환해야 함', () => {
      expect(DEFAULT_ZOOM).toBe(15);
    });
  });

  describe('ZOOM_RANGE', () => {
    it('줌 범위가 올바르게 설정되어야 함', () => {
      expect(ZOOM_RANGE.min).toBe(6);
      expect(ZOOM_RANGE.max).toBe(21);
    });
  });
});
