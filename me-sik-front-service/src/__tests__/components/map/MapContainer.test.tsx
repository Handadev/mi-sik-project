/**
 * MapContainer 컴포넌트 테스트 (TDD)
 */

import { describe, it, expect, beforeEach, afterEach, jest } from '@jest/globals';
import { render, screen, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';

// Naver Maps Mock 설정
const mockMap = {
  setCenter: jest.fn(),
  setZoom: jest.fn(),
  getCenter: jest.fn(() => ({ lat: () => 37.5665, lng: () => 126.978 })),
  getZoom: jest.fn(() => 15),
  getBounds: jest.fn(),
  destroy: jest.fn(),
  panTo: jest.fn(),
};

const mockNaverMaps = {
  Map: jest.fn(() => mockMap),
  LatLng: jest.fn((lat, lng) => ({ lat: () => lat, lng: () => lng })),
  Event: {
    addListener: jest.fn(),
    removeListener: jest.fn(),
  },
  Position: {
    TOP_RIGHT: 'TOP_RIGHT',
  },
};

// next/script 모킹
jest.mock('next/script', () => {
  return function MockScript() {
    return null;
  };
});

// 컴포넌트 import
import MapContainer from '@/components/map/MapContainer';

describe('MapContainer', () => {
  beforeEach(() => {
    jest.clearAllMocks();

    // window.naver 모킹
    Object.defineProperty(window, 'naver', {
      value: { maps: mockNaverMaps },
      writable: true,
      configurable: true,
    });
  });

  afterEach(() => {
    // @ts-expect-error - 테스트 후 정리
    delete window.naver;
  });

  describe('렌더링', () => {
    it('지도 컨테이너 div를 렌더링해야 함', () => {
      render(<MapContainer />);

      const mapElement = screen.getByTestId('map-container');
      expect(mapElement).toBeInTheDocument();
    });

    it('스크립트 로드 전 스켈레톤을 표시해야 함', () => {
      render(<MapContainer />);

      const skeleton = screen.getByTestId('map-skeleton');
      expect(skeleton).toBeInTheDocument();
    });

    it('스크립트 로드 후 지도가 초기화되어야 함', async () => {
      // _testScriptLoaded prop으로 스크립트 로드 상태 시뮬레이션
      render(<MapContainer _testScriptLoaded={true} />);

      await waitFor(() => {
        expect(mockNaverMaps.Map).toHaveBeenCalled();
      });
    });
  });

  describe('초기 위치 설정', () => {
    it('기본 좌표(서울 시청)로 지도를 초기화해야 함', async () => {
      render(<MapContainer _testScriptLoaded={true} />);

      await waitFor(() => {
        expect(mockNaverMaps.LatLng).toHaveBeenCalledWith(37.5665, 126.978);
      });
    });

    it('props로 전달된 좌표로 지도를 초기화해야 함', async () => {
      const customCenter = { lat: 35.1796, lng: 129.0756 }; // 부산

      render(<MapContainer center={customCenter} _testScriptLoaded={true} />);

      await waitFor(() => {
        expect(mockNaverMaps.LatLng).toHaveBeenCalledWith(35.1796, 129.0756);
      });
    });
  });

  describe('줌 레벨 설정', () => {
    it('기본 줌 레벨 15로 초기화해야 함', async () => {
      render(<MapContainer _testScriptLoaded={true} />);

      await waitFor(() => {
        const mapCall = mockNaverMaps.Map.mock.calls[0];
        expect(mapCall[1].zoom).toBe(15);
      });
    });

    it('props로 전달된 줌 레벨로 초기화해야 함', async () => {
      render(<MapContainer zoom={12} _testScriptLoaded={true} />);

      await waitFor(() => {
        const mapCall = mockNaverMaps.Map.mock.calls[0];
        expect(mapCall[1].zoom).toBe(12);
      });
    });
  });

  describe('지도 옵션', () => {
    it('줌 컨트롤을 표시해야 함', async () => {
      render(<MapContainer _testScriptLoaded={true} />);

      await waitFor(() => {
        const mapCall = mockNaverMaps.Map.mock.calls[0];
        expect(mapCall[1].zoomControl).toBe(true);
      });
    });

    it('최소/최대 줌 레벨을 설정해야 함', async () => {
      render(<MapContainer minZoom={8} maxZoom={18} _testScriptLoaded={true} />);

      await waitFor(() => {
        const mapCall = mockNaverMaps.Map.mock.calls[0];
        expect(mapCall[1].minZoom).toBe(8);
        expect(mapCall[1].maxZoom).toBe(18);
      });
    });
  });

  describe('이벤트 핸들러', () => {
    it('지도 클릭 이벤트를 등록해야 함', async () => {
      const onMapClick = jest.fn();

      render(<MapContainer onMapClick={onMapClick} _testScriptLoaded={true} />);

      await waitFor(() => {
        expect(mockNaverMaps.Event.addListener).toHaveBeenCalledWith(
          expect.anything(),
          'click',
          expect.any(Function)
        );
      });
    });

    it('지도 이동 완료 이벤트를 등록해야 함', async () => {
      const onBoundsChanged = jest.fn();

      render(
        <MapContainer onBoundsChanged={onBoundsChanged} _testScriptLoaded={true} />
      );

      await waitFor(() => {
        expect(mockNaverMaps.Event.addListener).toHaveBeenCalledWith(
          expect.anything(),
          'idle',
          expect.any(Function)
        );
      });
    });
  });

  describe('클린업', () => {
    it('언마운트 시 지도를 정리해야 함', async () => {
      const { unmount } = render(<MapContainer _testScriptLoaded={true} />);

      await waitFor(() => {
        expect(mockNaverMaps.Map).toHaveBeenCalled();
      });

      unmount();

      expect(mockMap.destroy).toHaveBeenCalled();
    });
  });

  describe('접근성', () => {
    it('지도 영역에 적절한 aria-label이 있어야 함', () => {
      render(<MapContainer />);

      const mapElement = screen.getByTestId('map-container');
      expect(mapElement).toHaveAttribute('aria-label', '네이버 지도');
    });

    it('지도 영역에 role="application"이 있어야 함', () => {
      render(<MapContainer />);

      const mapElement = screen.getByTestId('map-container');
      expect(mapElement).toHaveAttribute('role', 'application');
    });
  });
});
