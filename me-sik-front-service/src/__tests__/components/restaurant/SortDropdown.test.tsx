/**
 * SortDropdown 컴포넌트 테스트 (TDD)
 */

import { describe, it, expect, jest } from '@jest/globals';
import { render, screen, fireEvent } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import '@testing-library/jest-dom';

import { SortDropdown, SortValue } from '@/components/restaurant/SortDropdown';

describe('SortDropdown', () => {
  const mockOnChange = jest.fn();

  beforeEach(() => {
    mockOnChange.mockClear();
  });

  describe('렌더링', () => {
    it('현재 정렬 옵션을 표시해야 함', () => {
      render(<SortDropdown value="distance" onChange={mockOnChange} />);

      expect(screen.getByText('거리순')).toBeInTheDocument();
    });

    it('평점순 옵션을 표시해야 함', () => {
      render(<SortDropdown value="rating" onChange={mockOnChange} />);

      expect(screen.getByText('평점순')).toBeInTheDocument();
    });

    it('리뷰순 옵션을 표시해야 함', () => {
      render(<SortDropdown value="review" onChange={mockOnChange} />);

      expect(screen.getByText('리뷰순')).toBeInTheDocument();
    });

    it('트리거 버튼에 ChevronDown 아이콘이 있어야 함', () => {
      render(<SortDropdown value="distance" onChange={mockOnChange} />);

      const button = screen.getByRole('button');
      expect(button.querySelector('svg')).toBeInTheDocument();
    });
  });

  describe('드롭다운 상호작용', () => {
    it('버튼 클릭 시 드롭다운이 열려야 함', async () => {
      const user = userEvent.setup();
      render(<SortDropdown value="distance" onChange={mockOnChange} />);

      const button = screen.getByRole('button');
      await user.click(button);

      // 드롭다운 메뉴가 열리면 모든 옵션이 표시됨
      expect(screen.getByRole('menuitemradio', { name: '거리순' })).toBeInTheDocument();
      expect(screen.getByRole('menuitemradio', { name: '평점순' })).toBeInTheDocument();
      expect(screen.getByRole('menuitemradio', { name: '리뷰순' })).toBeInTheDocument();
    });

    it('옵션 선택 시 onChange를 호출해야 함', async () => {
      const user = userEvent.setup();
      render(<SortDropdown value="distance" onChange={mockOnChange} />);

      // 드롭다운 열기
      const button = screen.getByRole('button');
      await user.click(button);

      // 평점순 선택
      const ratingOption = screen.getByRole('menuitemradio', { name: '평점순' });
      await user.click(ratingOption);

      expect(mockOnChange).toHaveBeenCalledWith('rating');
    });

    it('현재 선택된 옵션이 체크되어 있어야 함', async () => {
      const user = userEvent.setup();
      render(<SortDropdown value="rating" onChange={mockOnChange} />);

      const button = screen.getByRole('button');
      await user.click(button);

      const ratingOption = screen.getByRole('menuitemradio', { name: '평점순' });
      expect(ratingOption).toHaveAttribute('data-state', 'checked');
    });
  });

  describe('접근성', () => {
    it('트리거 버튼에 적절한 aria-label이 있어야 함', () => {
      render(<SortDropdown value="distance" onChange={mockOnChange} />);

      const button = screen.getByRole('button');
      expect(button).toHaveAttribute('aria-label', '정렬 옵션 선택');
    });

    it('키보드로 드롭다운을 열 수 있어야 함', async () => {
      const user = userEvent.setup();
      render(<SortDropdown value="distance" onChange={mockOnChange} />);

      const button = screen.getByRole('button');
      button.focus();
      await user.keyboard('{Enter}');

      expect(screen.getByRole('menuitemradio', { name: '거리순' })).toBeInTheDocument();
    });

    it('키보드로 옵션을 선택할 수 있어야 함', async () => {
      const user = userEvent.setup();
      render(<SortDropdown value="distance" onChange={mockOnChange} />);

      const button = screen.getByRole('button');
      button.focus();
      await user.keyboard('{Enter}');

      // 아래 화살표로 이동 후 Enter로 선택
      await user.keyboard('{ArrowDown}');
      await user.keyboard('{Enter}');

      expect(mockOnChange).toHaveBeenCalled();
    });
  });

  describe('스타일링', () => {
    it('추가 className을 적용할 수 있어야 함', () => {
      render(
        <SortDropdown
          value="distance"
          onChange={mockOnChange}
          className="custom-class"
        />
      );

      const container = screen.getByRole('button').parentElement;
      expect(container).toHaveClass('custom-class');
    });
  });
});
