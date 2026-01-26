/**
 * MapMarker 컴포넌트 테스트 (TDD - Red)
 */

import { describe, it, expect, beforeEach, afterEach, jest } from '@jest/globals';
import { render, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';

// Naver Maps Mock 설정
const mockMarker = {
  setMap: jest.fn(),
  setPosition: jest.fn(),
  setIcon: jest.fn(),
  setVisible: jest.fn(),
  getPosition: jest.fn(() => ({ lat: () => 37.5665, lng: () => 126.978 })),
};

const mockNaverMaps = {
  Map: jest.fn(),
  Marker: jest.fn(() => mockMarker),
  LatLng: jest.fn((lat, lng) => ({ lat: () => lat, lng: () => lng })),
  Event: {
    addListener: jest.fn(() => ({ id: 'mock-listener' })),
    removeListener: jest.fn(),
  },
  Size: jest.fn((w, h) => ({ width: w, height: h })),
  Point: jest.fn((x, y) => ({ x, y })),
};

// 컴포넌트 import
import MapMarker from '@/components/map/MapMarker';

describe('MapMarker', () => {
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
    it('마커를 생성해야 함', async () => {
      render(
        <MapMarker
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
        />
      );

      await waitFor(() => {
        expect(mockNaverMaps.Marker).toHaveBeenCalled();
      });
    });

    it('지정된 위치에 마커를 생성해야 함', async () => {
      const position = { lat: 35.1796, lng: 129.0756 };

      render(<MapMarker map={mockMap} position={position} />);

      await waitFor(() => {
        expect(mockNaverMaps.LatLng).toHaveBeenCalledWith(35.1796, 129.0756);
      });
    });
  });

  describe('마커 옵션', () => {
    it('title을 설정해야 함', async () => {
      render(
        <MapMarker
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          title="맛집 A"
        />
      );

      await waitFor(() => {
        const markerCall = mockNaverMaps.Marker.mock.calls[0];
        expect(markerCall[0].title).toBe('맛집 A');
      });
    });

    it('clickable 옵션을 설정해야 함', async () => {
      render(
        <MapMarker
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          clickable={true}
        />
      );

      await waitFor(() => {
        const markerCall = mockNaverMaps.Marker.mock.calls[0];
        expect(markerCall[0].clickable).toBe(true);
      });
    });

    it('visible 옵션을 설정해야 함', async () => {
      render(
        <MapMarker
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          visible={false}
        />
      );

      await waitFor(() => {
        const markerCall = mockNaverMaps.Marker.mock.calls[0];
        expect(markerCall[0].visible).toBe(false);
      });
    });
  });

  describe('커스텀 아이콘', () => {
    it('HTML 아이콘을 설정해야 함', async () => {
      const icon = {
        content: '<div class="marker-icon">맛집</div>',
        size: { width: 40, height: 40 },
        anchor: { x: 20, y: 40 },
      };

      render(
        <MapMarker
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          icon={icon}
        />
      );

      await waitFor(() => {
        const markerCall = mockNaverMaps.Marker.mock.calls[0];
        expect(markerCall[0].icon.content).toBe(
          '<div class="marker-icon">맛집</div>'
        );
      });
    });
  });

  describe('이벤트 핸들러', () => {
    it('클릭 이벤트를 등록해야 함', async () => {
      const onClick = jest.fn();

      render(
        <MapMarker
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          onClick={onClick}
        />
      );

      await waitFor(() => {
        expect(mockNaverMaps.Event.addListener).toHaveBeenCalledWith(
          expect.anything(),
          'click',
          expect.any(Function)
        );
      });
    });

    it('마우스오버 이벤트를 등록해야 함', async () => {
      const onMouseOver = jest.fn();

      render(
        <MapMarker
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          onMouseOver={onMouseOver}
        />
      );

      await waitFor(() => {
        expect(mockNaverMaps.Event.addListener).toHaveBeenCalledWith(
          expect.anything(),
          'mouseover',
          expect.any(Function)
        );
      });
    });

    it('마우스아웃 이벤트를 등록해야 함', async () => {
      const onMouseOut = jest.fn();

      render(
        <MapMarker
          map={mockMap}
          position={{ lat: 37.5665, lng: 126.978 }}
          onMouseOut={onMouseOut}
        />
      );

      await waitFor(() => {
        expect(mockNaverMaps.Event.addListener).toHaveBeenCalledWith(
          expect.anything(),
          'mouseout',
          expect.any(Function)
        );
      });
    });
  });

  describe('클린업', () => {
    it('언마운트 시 마커를 제거해야 함', async () => {
      const { unmount } = render(
        <MapMarker map={mockMap} position={{ lat: 37.5665, lng: 126.978 }} />
      );

      await waitFor(() => {
        expect(mockNaverMaps.Marker).toHaveBeenCalled();
      });

      unmount();

      expect(mockMarker.setMap).toHaveBeenCalledWith(null);
    });
  });

  describe('위치 업데이트', () => {
    it('position이 변경되면 마커 위치를 업데이트해야 함', async () => {
      const { rerender } = render(
        <MapMarker map={mockMap} position={{ lat: 37.5665, lng: 126.978 }} />
      );

      await waitFor(() => {
        expect(mockNaverMaps.Marker).toHaveBeenCalled();
      });

      // 위치 변경
      rerender(
        <MapMarker map={mockMap} position={{ lat: 35.1796, lng: 129.0756 }} />
      );

      await waitFor(() => {
        expect(mockMarker.setPosition).toHaveBeenCalled();
      });
    });
  });
});
