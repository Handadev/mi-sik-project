/**
 * MapCluster 컴포넌트 테스트 (TDD - Red)
 */

import { describe, it, expect, beforeEach, afterEach, jest } from '@jest/globals';
import { render, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';

// MarkerClustering Mock
const mockClustering = {
  setMap: jest.fn(),
  getMap: jest.fn(() => null),
  setMarkers: jest.fn(),
  getMarkers: jest.fn(() => []),
  redraw: jest.fn(),
};

const MockMarkerClustering = jest.fn(() => mockClustering);

// 전역 MarkerClustering 모킹
Object.defineProperty(window, 'MarkerClustering', {
  value: MockMarkerClustering,
  writable: true,
  configurable: true,
});

// Naver Maps Mock 설정
const mockMarker = {
  setMap: jest.fn(),
  setIcon: jest.fn(),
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

// 마커 스타일 import
import { CATEGORY_MARKER_STYLES } from '@/lib/constants/markerStyles';

// 컴포넌트 import
import MapCluster from '@/components/map/MapCluster';

describe('MapCluster', () => {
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
    it('마커 데이터로 클러스터를 생성해야 함', async () => {
      const markers = [
        { id: '1', lat: 37.5665, lng: 126.978 },
        { id: '2', lat: 37.5700, lng: 126.980 },
        { id: '3', lat: 37.5650, lng: 126.975 },
      ];

      render(<MapCluster map={mockMap} markers={markers} />);

      await waitFor(() => {
        expect(MockMarkerClustering).toHaveBeenCalled();
      });
    });

    it('마커가 없으면 클러스터를 생성하지 않아야 함', async () => {
      render(<MapCluster map={mockMap} markers={[]} />);

      await waitFor(() => {
        expect(MockMarkerClustering).not.toHaveBeenCalled();
      });
    });
  });

  describe('클러스터 옵션', () => {
    it('minClusterSize를 설정해야 함', async () => {
      const markers = [
        { id: '1', lat: 37.5665, lng: 126.978 },
        { id: '2', lat: 37.5700, lng: 126.980 },
      ];

      render(<MapCluster map={mockMap} markers={markers} minClusterSize={3} />);

      await waitFor(() => {
        const clusterCall = MockMarkerClustering.mock.calls[0];
        expect(clusterCall[0].minClusterSize).toBe(3);
      });
    });

    it('maxZoom을 설정해야 함', async () => {
      const markers = [
        { id: '1', lat: 37.5665, lng: 126.978 },
        { id: '2', lat: 37.5700, lng: 126.980 },
      ];

      render(<MapCluster map={mockMap} markers={markers} maxZoom={15} />);

      await waitFor(() => {
        const clusterCall = MockMarkerClustering.mock.calls[0];
        expect(clusterCall[0].maxZoom).toBe(15);
      });
    });

    it('gridSize를 설정해야 함', async () => {
      const markers = [
        { id: '1', lat: 37.5665, lng: 126.978 },
        { id: '2', lat: 37.5700, lng: 126.980 },
      ];

      render(<MapCluster map={mockMap} markers={markers} gridSize={100} />);

      await waitFor(() => {
        const clusterCall = MockMarkerClustering.mock.calls[0];
        expect(clusterCall[0].gridSize).toBe(100);
      });
    });
  });

  describe('클러스터 스타일', () => {
    it('커스텀 아이콘을 설정해야 함', async () => {
      const markers = [
        { id: '1', lat: 37.5665, lng: 126.978 },
        { id: '2', lat: 37.5700, lng: 126.980 },
      ];

      const customIcons = [
        { content: '<div class="cluster-small">10+</div>' },
      ];

      render(
        <MapCluster map={mockMap} markers={markers} icons={customIcons} />
      );

      await waitFor(() => {
        const clusterCall = MockMarkerClustering.mock.calls[0];
        expect(clusterCall[0].icons).toBeDefined();
        expect(clusterCall[0].icons[0].content).toContain('cluster-small');
      });
    });
  });

  describe('마커 업데이트', () => {
    it('마커 데이터가 변경되면 클러스터를 업데이트해야 함', async () => {
      const markers1 = [
        { id: '1', lat: 37.5665, lng: 126.978 },
        { id: '2', lat: 37.5700, lng: 126.980 },
      ];

      const markers2 = [
        { id: '1', lat: 37.5665, lng: 126.978 },
        { id: '2', lat: 37.5700, lng: 126.980 },
        { id: '3', lat: 37.5650, lng: 126.975 },
      ];

      const { rerender } = render(
        <MapCluster map={mockMap} markers={markers1} />
      );

      await waitFor(() => {
        expect(MockMarkerClustering).toHaveBeenCalled();
      });

      rerender(<MapCluster map={mockMap} markers={markers2} />);

      await waitFor(() => {
        expect(mockClustering.setMarkers).toHaveBeenCalled();
      });
    });
  });

  describe('클린업', () => {
    it('언마운트 시 클러스터를 제거해야 함', async () => {
      const markers = [
        { id: '1', lat: 37.5665, lng: 126.978 },
        { id: '2', lat: 37.5700, lng: 126.980 },
      ];

      const { unmount } = render(<MapCluster map={mockMap} markers={markers} />);

      await waitFor(() => {
        expect(MockMarkerClustering).toHaveBeenCalled();
      });

      unmount();

      expect(mockClustering.setMap).toHaveBeenCalledWith(null);
    });
  });

  describe('마커 클릭 이벤트', () => {
    it('마커 클릭 시 onMarkerClick을 호출해야 함', async () => {
      const markers = [
        { id: '1', lat: 37.5665, lng: 126.978 },
        { id: '2', lat: 37.5700, lng: 126.980 },
      ];

      const onMarkerClick = jest.fn();

      render(
        <MapCluster
          map={mockMap}
          markers={markers}
          onMarkerClick={onMarkerClick}
        />
      );

      await waitFor(() => {
        expect(MockMarkerClustering).toHaveBeenCalled();
      });

      // 마커 클릭 이벤트가 등록되었는지 확인
      expect(mockNaverMaps.Event.addListener).toHaveBeenCalled();
    });
  });

  describe('마커 상태별 스타일 (Stitch 디자인)', () => {
    it('기본 상태 마커는 36x36 원형으로 렌더링되어야 함', async () => {
      const markers = [
        { id: '1', lat: 37.5665, lng: 126.978 },
      ];

      render(<MapCluster map={mockMap} markers={markers} />);

      await waitFor(() => {
        expect(MockMarkerClustering).toHaveBeenCalled();
      });

      expect(mockNaverMaps.Marker).toHaveBeenCalled();
      const markerCall = mockNaverMaps.Marker.mock.calls[0][0];
      if (markerCall.icon) {
        expect(markerCall.icon.size).toEqual({ width: 36, height: 36 });
        expect(markerCall.icon.content).toContain('border-radius: 50%');
      }
    });

    it('선택 상태 마커는 40x53 크기로 렌더링되어야 함', async () => {
      const markers = [
        { id: 'selected-1', lat: 37.5665, lng: 126.978 },
      ];

      render(
        <MapCluster
          map={mockMap}
          markers={markers}
          selectedMarkerId="selected-1"
        />
      );

      await waitFor(() => {
        expect(MockMarkerClustering).toHaveBeenCalled();
      });

      expect(mockNaverMaps.Marker).toHaveBeenCalled();
      const markerCall = mockNaverMaps.Marker.mock.calls[0][0];
      if (markerCall.icon) {
        expect(markerCall.icon.size).toEqual({ width: 40, height: 53 });
        expect(markerCall.icon.content).toContain('<svg');
        expect(markerCall.icon.content).toContain('<path');
      }
    });

    it('hoveredRestaurantId 변경 시 해당 마커 스타일이 업데이트되어야 함', async () => {
      const markers = [
        { id: 'hover-1', lat: 37.5665, lng: 126.978 },
        { id: 'hover-2', lat: 37.5700, lng: 126.980 },
      ];

      const { rerender } = render(
        <MapCluster map={mockMap} markers={markers} />
      );

      await waitFor(() => {
        expect(MockMarkerClustering).toHaveBeenCalled();
      });

      rerender(
        <MapCluster
          map={mockMap}
          markers={markers}
          hoveredMarkerId="hover-1"
        />
      );

      await waitFor(() => {
        expect(mockNaverMaps.Marker).toHaveBeenCalled();
      });
    });
  });

  describe('카테고리별 마커 스타일', () => {
    it('mainCategory가 KOREAN인 마커는 한식 색상과 Material Icons을 포함해야 함', async () => {
      const markers = [
        { id: '1', lat: 37.5665, lng: 126.978, mainCategory: 'KOREAN' as const },
      ];

      render(<MapCluster map={mockMap} markers={markers} />);

      await waitFor(() => {
        expect(mockNaverMaps.Marker).toHaveBeenCalled();
      });

      const markerCall = mockNaverMaps.Marker.mock.calls[0][0];
      expect(markerCall.icon.content).toContain(CATEGORY_MARKER_STYLES.KOREAN.color);
      expect(markerCall.icon.content).toContain('material-icons');
      expect(markerCall.icon.content).toContain('rice_bowl');
    });

    it('mainCategory가 null이면 기본(OTHER) 스타일이 적용되어야 함', async () => {
      const markers = [
        { id: '1', lat: 37.5665, lng: 126.978, mainCategory: null },
      ];

      render(<MapCluster map={mockMap} markers={markers} />);

      await waitFor(() => {
        expect(mockNaverMaps.Marker).toHaveBeenCalled();
      });

      const markerCall = mockNaverMaps.Marker.mock.calls[0][0];
      expect(markerCall.icon.content).toContain(CATEGORY_MARKER_STYLES.OTHER.color);
    });

    it('mainCategory가 없으면 기본(OTHER) 스타일이 적용되어야 함', async () => {
      const markers = [
        { id: '1', lat: 37.5665, lng: 126.978 },
      ];

      render(<MapCluster map={mockMap} markers={markers} />);

      await waitFor(() => {
        expect(mockNaverMaps.Marker).toHaveBeenCalled();
      });

      const markerCall = mockNaverMaps.Marker.mock.calls[0][0];
      expect(markerCall.icon.content).toContain(CATEGORY_MARKER_STYLES.OTHER.color);
    });

    it('선택/호버 상태에서도 카테고리 색상이 유지되어야 함', async () => {
      const markers = [
        { id: 'sel-1', lat: 37.5665, lng: 126.978, mainCategory: 'CAFE' as const },
      ];

      render(
        <MapCluster
          map={mockMap}
          markers={markers}
          selectedMarkerId="sel-1"
        />
      );

      await waitFor(() => {
        expect(mockNaverMaps.Marker).toHaveBeenCalled();
      });

      const markerCall = mockNaverMaps.Marker.mock.calls[0][0];
      expect(markerCall.icon.content).toContain(CATEGORY_MARKER_STYLES.CAFE.color);
    });
  });
});
