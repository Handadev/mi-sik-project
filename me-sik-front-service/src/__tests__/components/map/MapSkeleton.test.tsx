/**
 * MapSkeleton 컴포넌트 테스트 (TDD)
 */

import { describe, it, expect, jest } from '@jest/globals';
import { render, screen, fireEvent } from '@testing-library/react';
import '@testing-library/jest-dom';

import MapSkeleton from '@/components/map/MapSkeleton';

describe('MapSkeleton', () => {
  describe('로딩 상태', () => {
    it('로딩 스켈레톤을 렌더링해야 함', () => {
      render(<MapSkeleton />);

      const skeleton = screen.getByTestId('map-skeleton');
      expect(skeleton).toBeInTheDocument();
    });

    it('로딩 메시지를 표시해야 함', () => {
      render(<MapSkeleton />);

      expect(screen.getByText('지도를 불러오는 중...')).toBeInTheDocument();
    });

    it('로딩 스피너를 표시해야 함', () => {
      render(<MapSkeleton />);

      const skeleton = screen.getByTestId('map-skeleton');
      expect(skeleton).toHaveAttribute('role', 'status');
    });

    it('접근성을 위한 aria-label이 있어야 함', () => {
      render(<MapSkeleton />);

      const skeleton = screen.getByTestId('map-skeleton');
      expect(skeleton).toHaveAttribute('aria-label', '지도 로딩 중');
    });

    it('추가 className을 적용해야 함', () => {
      render(<MapSkeleton className="custom-class" />);

      const skeleton = screen.getByTestId('map-skeleton');
      expect(skeleton).toHaveClass('custom-class');
    });
  });

  describe('에러 상태', () => {
    it('에러 메시지를 표시해야 함', () => {
      render(<MapSkeleton error="지도 스크립트를 불러오는데 실패했습니다" />);

      expect(screen.getByText('지도 스크립트를 불러오는데 실패했습니다')).toBeInTheDocument();
    });

    it('에러 상태에서 role="alert"를 가져야 함', () => {
      render(<MapSkeleton error="에러 발생" />);

      const alert = screen.getByRole('alert');
      expect(alert).toBeInTheDocument();
    });

    it('에러 아이콘을 표시해야 함', () => {
      render(<MapSkeleton error="에러 발생" />);

      const errorIcon = screen.getByTestId('error-icon');
      expect(errorIcon).toBeInTheDocument();
    });

    it('에러 상태에서 로딩 스피너를 숨겨야 함', () => {
      render(<MapSkeleton error="에러 발생" />);

      expect(screen.queryByText('지도를 불러오는 중...')).not.toBeInTheDocument();
    });

    it('다시 시도 버튼을 표시해야 함', () => {
      const onRetry = jest.fn();
      render(<MapSkeleton error="에러 발생" onRetry={onRetry} />);

      const retryButton = screen.getByRole('button', { name: '다시 시도' });
      expect(retryButton).toBeInTheDocument();
    });

    it('다시 시도 버튼 클릭 시 onRetry를 호출해야 함', () => {
      const onRetry = jest.fn();
      render(<MapSkeleton error="에러 발생" onRetry={onRetry} />);

      const retryButton = screen.getByRole('button', { name: '다시 시도' });
      fireEvent.click(retryButton);

      expect(onRetry).toHaveBeenCalledTimes(1);
    });

    it('onRetry가 없으면 다시 시도 버튼을 숨겨야 함', () => {
      render(<MapSkeleton error="에러 발생" />);

      expect(screen.queryByRole('button', { name: '다시 시도' })).not.toBeInTheDocument();
    });
  });

  describe('타임아웃 에러', () => {
    it('타임아웃 에러 메시지를 표시해야 함', () => {
      render(<MapSkeleton error="지도 로딩 시간이 초과되었습니다" />);

      expect(screen.getByText('지도 로딩 시간이 초과되었습니다')).toBeInTheDocument();
    });
  });
});
