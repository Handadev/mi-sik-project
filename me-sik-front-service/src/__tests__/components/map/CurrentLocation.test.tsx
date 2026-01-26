/**
 * CurrentLocation 컴포넌트 테스트 (TDD - Red)
 */

import { describe, it, expect, beforeEach, afterEach, jest } from '@jest/globals';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import '@testing-library/jest-dom';

// Geolocation Mock
const mockGeolocation = {
  getCurrentPosition: jest.fn(),
  watchPosition: jest.fn(),
  clearWatch: jest.fn(),
};

// 컴포넌트 import
import CurrentLocation from '@/components/map/CurrentLocation';

describe('CurrentLocation', () => {
  beforeEach(() => {
    jest.clearAllMocks();

    // navigator.geolocation 모킹
    Object.defineProperty(navigator, 'geolocation', {
      value: mockGeolocation,
      writable: true,
      configurable: true,
    });
  });

  afterEach(() => {
    // @ts-expect-error - 테스트 후 정리
    delete navigator.geolocation;
  });

  describe('렌더링', () => {
    it('현재 위치 버튼을 렌더링해야 함', () => {
      render(<CurrentLocation onLocationFound={jest.fn()} />);

      const button = screen.getByRole('button', { name: /현재 위치/i });
      expect(button).toBeInTheDocument();
    });

    it('아이콘을 표시해야 함', () => {
      render(<CurrentLocation onLocationFound={jest.fn()} />);

      const icon = screen.getByTestId('location-icon');
      expect(icon).toBeInTheDocument();
    });
  });

  describe('위치 획득', () => {
    it('버튼 클릭 시 위치를 요청해야 함', async () => {
      const user = userEvent.setup();
      const onLocationFound = jest.fn();

      render(<CurrentLocation onLocationFound={onLocationFound} />);

      const button = screen.getByRole('button', { name: /현재 위치/i });
      await user.click(button);

      expect(mockGeolocation.getCurrentPosition).toHaveBeenCalled();
    });

    it('위치 획득 성공 시 onLocationFound를 호출해야 함', async () => {
      const user = userEvent.setup();
      const onLocationFound = jest.fn();
      const mockPosition = {
        coords: {
          latitude: 37.5665,
          longitude: 126.978,
          accuracy: 100,
        },
      };

      mockGeolocation.getCurrentPosition.mockImplementation((success) => {
        success(mockPosition);
      });

      render(<CurrentLocation onLocationFound={onLocationFound} />);

      const button = screen.getByRole('button', { name: /현재 위치/i });
      await user.click(button);

      await waitFor(() => {
        expect(onLocationFound).toHaveBeenCalledWith({
          lat: 37.5665,
          lng: 126.978,
        });
      });
    });

    it('위치 요청 중 로딩 상태를 표시해야 함', async () => {
      const user = userEvent.setup();
      const onLocationFound = jest.fn();

      // 위치 요청을 지연시킴
      mockGeolocation.getCurrentPosition.mockImplementation(() => {
        // 응답하지 않음 (로딩 상태 유지)
      });

      render(<CurrentLocation onLocationFound={onLocationFound} />);

      const button = screen.getByRole('button', { name: /현재 위치/i });
      await user.click(button);

      const loadingIndicator = screen.getByTestId('loading-indicator');
      expect(loadingIndicator).toBeInTheDocument();
    });
  });

  describe('에러 처리', () => {
    it('권한 거부 시 onError를 호출해야 함', async () => {
      const user = userEvent.setup();
      const onLocationFound = jest.fn();
      const onError = jest.fn();

      mockGeolocation.getCurrentPosition.mockImplementation((_, error) => {
        error({ code: 1, message: 'User denied Geolocation' });
      });

      render(
        <CurrentLocation onLocationFound={onLocationFound} onError={onError} />
      );

      const button = screen.getByRole('button', { name: /현재 위치/i });
      await user.click(button);

      await waitFor(() => {
        expect(onError).toHaveBeenCalledWith(
          expect.objectContaining({
            code: 'PERMISSION_DENIED',
          })
        );
      });
    });

    it('위치 불가능 시 onError를 호출해야 함', async () => {
      const user = userEvent.setup();
      const onLocationFound = jest.fn();
      const onError = jest.fn();

      mockGeolocation.getCurrentPosition.mockImplementation((_, error) => {
        error({ code: 2, message: 'Position unavailable' });
      });

      render(
        <CurrentLocation onLocationFound={onLocationFound} onError={onError} />
      );

      const button = screen.getByRole('button', { name: /현재 위치/i });
      await user.click(button);

      await waitFor(() => {
        expect(onError).toHaveBeenCalledWith(
          expect.objectContaining({
            code: 'POSITION_UNAVAILABLE',
          })
        );
      });
    });

    it('타임아웃 시 onError를 호출해야 함', async () => {
      const user = userEvent.setup();
      const onLocationFound = jest.fn();
      const onError = jest.fn();

      mockGeolocation.getCurrentPosition.mockImplementation((_, error) => {
        error({ code: 3, message: 'Timeout' });
      });

      render(
        <CurrentLocation onLocationFound={onLocationFound} onError={onError} />
      );

      const button = screen.getByRole('button', { name: /현재 위치/i });
      await user.click(button);

      await waitFor(() => {
        expect(onError).toHaveBeenCalledWith(
          expect.objectContaining({
            code: 'TIMEOUT',
          })
        );
      });
    });
  });

  describe('Geolocation 미지원', () => {
    it('Geolocation API가 없으면 버튼을 비활성화해야 함', () => {
      // @ts-expect-error - 테스트를 위해 제거
      delete navigator.geolocation;

      render(<CurrentLocation onLocationFound={jest.fn()} />);

      const button = screen.getByRole('button', { name: /현재 위치/i });
      expect(button).toBeDisabled();
    });
  });

  describe('접근성', () => {
    it('버튼에 적절한 aria-label이 있어야 함', () => {
      render(<CurrentLocation onLocationFound={jest.fn()} />);

      const button = screen.getByRole('button', { name: /현재 위치/i });
      expect(button).toHaveAttribute('aria-label');
    });

    it('로딩 중일 때 aria-busy가 true여야 함', async () => {
      const user = userEvent.setup();

      mockGeolocation.getCurrentPosition.mockImplementation(() => {
        // 응답하지 않음
      });

      render(<CurrentLocation onLocationFound={jest.fn()} />);

      const button = screen.getByRole('button', { name: /현재 위치/i });
      await user.click(button);

      expect(button).toHaveAttribute('aria-busy', 'true');
    });
  });

  describe('스타일', () => {
    it('커스텀 className을 적용해야 함', () => {
      render(
        <CurrentLocation
          onLocationFound={jest.fn()}
          className="custom-class"
        />
      );

      const button = screen.getByRole('button', { name: /현재 위치/i });
      expect(button).toHaveClass('custom-class');
    });
  });
});
