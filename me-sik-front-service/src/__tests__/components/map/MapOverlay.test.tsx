/**
 * MapOverlay 컴포넌트 테스트 (TDD - Red)
 */

import { describe, it, expect, beforeEach, afterEach, jest } from '@jest/globals';
import { render, screen, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';

// InfoWindow Mock
const mockInfoWindow = {
  open: jest.fn(),
  close: jest.fn(),
  setContent: jest.fn(),
  setPosition: jest.fn(),
  getMap: jest.fn(() => null),
};

const mockNaverMaps = {
  Map: jest.fn(),
  LatLng: jest.fn((lat, lng) => ({ lat: () => lat, lng: () => lng })),
  InfoWindow: jest.fn(() => mockInfoWindow),
  Size: jest.fn((w, h) => ({ width: w, height: h })),
  Point: jest.fn((x, y) => ({ x, y })),
  Event: {
    addListener: jest.fn(() => ({ id: 'mock-listener' })),
    removeListener: jest.fn(),
  },
};

// 컴포넌트 import
import MapOverlay from '@/components/map/MapOverlay';

describe('MapOverlay', () => {
  let mockMap: naver.maps.Map;

  beforeEach(() => {
    jest.clearAllMocks();

    // window.naver 모킹
    Object.defineProperty(window, 'naver', {
      value: { maps: mockNaverMaps },
      writable: true,
      configurable: true,
    });

    mockMap = { id: 'test-map' } as unknown as naver.maps.Map;
  });

  afterEach(() => {
    // @ts-expect-error - 테스트 후 정리
    delete window.naver;
  });

  describe('렌더링', () => {
    it('InfoWindow를 생성해야 함', async () => {
      render(
        <MapOverlay
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          isOpen={true}
        >
          <div>오버레이 내용</div>
        </MapOverlay>
      );

      await waitFor(() => {
        expect(mockNaverMaps.InfoWindow).toHaveBeenCalled();
      });
    });

    it('isOpen이 true일 때 오버레이를 열어야 함', async () => {
      render(
        <MapOverlay
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          isOpen={true}
        >
          <div>오버레이 내용</div>
        </MapOverlay>
      );

      await waitFor(() => {
        expect(mockInfoWindow.open).toHaveBeenCalled();
      });
    });

    it('isOpen이 false일 때 오버레이를 닫아야 함', async () => {
      render(
        <MapOverlay
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          isOpen={false}
        >
          <div>오버레이 내용</div>
        </MapOverlay>
      );

      // InfoWindow가 생성되었지만 열리지 않아야 함
      await waitFor(() => {
        expect(mockNaverMaps.InfoWindow).toHaveBeenCalled();
      });

      expect(mockInfoWindow.open).not.toHaveBeenCalled();
    });
  });

  describe('오버레이 옵션', () => {
    it('maxWidth를 설정해야 함', async () => {
      render(
        <MapOverlay
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          isOpen={true}
          maxWidth={300}
        >
          <div>오버레이 내용</div>
        </MapOverlay>
      );

      await waitFor(() => {
        const infoWindowCall = mockNaverMaps.InfoWindow.mock.calls[0];
        expect(infoWindowCall[0].maxWidth).toBe(300);
      });
    });

    it('pixelOffset을 설정해야 함', async () => {
      render(
        <MapOverlay
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          isOpen={true}
          pixelOffset={{ x: 0, y: -10 }}
        >
          <div>오버레이 내용</div>
        </MapOverlay>
      );

      await waitFor(() => {
        expect(mockNaverMaps.Point).toHaveBeenCalledWith(0, -10);
      });
    });

    it('disableAnchor를 설정해야 함', async () => {
      render(
        <MapOverlay
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          isOpen={true}
          disableAnchor={true}
        >
          <div>오버레이 내용</div>
        </MapOverlay>
      );

      await waitFor(() => {
        const infoWindowCall = mockNaverMaps.InfoWindow.mock.calls[0];
        expect(infoWindowCall[0].disableAnchor).toBe(true);
      });
    });
  });

  describe('콘텐츠', () => {
    it('children을 콘텐츠로 렌더링해야 함', async () => {
      render(
        <MapOverlay
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          isOpen={true}
        >
          <div data-testid="overlay-content">
            <h3>맛집 이름</h3>
            <p>맛집 주소</p>
          </div>
        </MapOverlay>
      );

      await waitFor(() => {
        const infoWindowCall = mockNaverMaps.InfoWindow.mock.calls[0];
        expect(infoWindowCall[0].content).toContain('맛집 이름');
      });
    });
  });

  describe('상태 변경', () => {
    it('isOpen이 true로 변경되면 오버레이를 열어야 함', async () => {
      const { rerender } = render(
        <MapOverlay
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          isOpen={false}
        >
          <div>오버레이 내용</div>
        </MapOverlay>
      );

      expect(mockInfoWindow.open).not.toHaveBeenCalled();

      rerender(
        <MapOverlay
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          isOpen={true}
        >
          <div>오버레이 내용</div>
        </MapOverlay>
      );

      await waitFor(() => {
        expect(mockInfoWindow.open).toHaveBeenCalled();
      });
    });

    it('isOpen이 false로 변경되면 오버레이를 닫아야 함', async () => {
      const { rerender } = render(
        <MapOverlay
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          isOpen={true}
        >
          <div>오버레이 내용</div>
        </MapOverlay>
      );

      await waitFor(() => {
        expect(mockInfoWindow.open).toHaveBeenCalled();
      });

      rerender(
        <MapOverlay
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          isOpen={false}
        >
          <div>오버레이 내용</div>
        </MapOverlay>
      );

      await waitFor(() => {
        expect(mockInfoWindow.close).toHaveBeenCalled();
      });
    });

    it('position이 변경되면 위치를 업데이트해야 함', async () => {
      const { rerender } = render(
        <MapOverlay
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          isOpen={true}
        >
          <div>오버레이 내용</div>
        </MapOverlay>
      );

      await waitFor(() => {
        expect(mockInfoWindow.open).toHaveBeenCalled();
      });

      rerender(
        <MapOverlay
          map={mockMap}
          position={{ lat: 35.1796, lng: 129.0756 }}
          isOpen={true}
        >
          <div>오버레이 내용</div>
        </MapOverlay>
      );

      await waitFor(() => {
        expect(mockNaverMaps.LatLng).toHaveBeenCalledWith(35.1796, 129.0756);
      });
    });
  });

  describe('클린업', () => {
    it('언마운트 시 오버레이를 닫아야 함', async () => {
      const { unmount } = render(
        <MapOverlay
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          isOpen={true}
        >
          <div>오버레이 내용</div>
        </MapOverlay>
      );

      await waitFor(() => {
        expect(mockInfoWindow.open).toHaveBeenCalled();
      });

      unmount();

      expect(mockInfoWindow.close).toHaveBeenCalled();
    });
  });
});
