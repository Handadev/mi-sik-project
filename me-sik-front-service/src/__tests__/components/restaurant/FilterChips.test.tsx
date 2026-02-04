/**
 * FilterChips 컴포넌트 테스트 (TDD)
 */

import { describe, it, expect, jest } from '@jest/globals';
import { render, screen, fireEvent } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import '@testing-library/jest-dom';

import { FilterChips, FilterValue } from '@/components/restaurant/FilterChips';

describe('FilterChips', () => {
  const mockOnToggle = jest.fn();

  beforeEach(() => {
    mockOnToggle.mockClear();
  });

  describe('렌더링', () => {
    it('영업중 필터 칩을 렌더링해야 함', () => {
      render(<FilterChips activeFilters={[]} onToggle={mockOnToggle} />);

      expect(screen.getByText('영업중')).toBeInTheDocument();
    });

    it('주차가능 필터 칩을 렌더링해야 함', () => {
      render(<FilterChips activeFilters={[]} onToggle={mockOnToggle} />);

      expect(screen.getByText('주차가능')).toBeInTheDocument();
    });

    it('필터 칩에 아이콘이 있어야 함', () => {
      render(<FilterChips activeFilters={[]} onToggle={mockOnToggle} />);

      // Clock 아이콘 (영업중)과 ParkingCircle 아이콘 (주차가능) 확인
      const buttons = screen.getAllByRole('button');
      buttons.forEach((button) => {
        expect(button.querySelector('svg')).toBeInTheDocument();
      });
    });
  });

  describe('활성 상태', () => {
    it('활성화된 필터에 적절한 스타일이 적용되어야 함', () => {
      render(<FilterChips activeFilters={['open']} onToggle={mockOnToggle} />);

      const openButton = screen.getByRole('button', { name: /영업중/i });
      expect(openButton).toHaveAttribute('aria-pressed', 'true');
    });

    it('비활성화된 필터에 적절한 스타일이 적용되어야 함', () => {
      render(<FilterChips activeFilters={[]} onToggle={mockOnToggle} />);

      const openButton = screen.getByRole('button', { name: /영업중/i });
      expect(openButton).toHaveAttribute('aria-pressed', 'false');
    });

    it('여러 필터가 동시에 활성화될 수 있어야 함', () => {
      render(
        <FilterChips activeFilters={['open', 'parking']} onToggle={mockOnToggle} />
      );

      const openButton = screen.getByRole('button', { name: /영업중/i });
      const parkingButton = screen.getByRole('button', { name: /주차가능/i });

      expect(openButton).toHaveAttribute('aria-pressed', 'true');
      expect(parkingButton).toHaveAttribute('aria-pressed', 'true');
    });
  });

  describe('상호작용', () => {
    it('필터 클릭 시 onToggle을 호출해야 함', async () => {
      const user = userEvent.setup();
      render(<FilterChips activeFilters={[]} onToggle={mockOnToggle} />);

      const openButton = screen.getByRole('button', { name: /영업중/i });
      await user.click(openButton);

      expect(mockOnToggle).toHaveBeenCalledWith('open');
    });

    it('주차가능 필터 클릭 시 parking 값으로 onToggle 호출', async () => {
      const user = userEvent.setup();
      render(<FilterChips activeFilters={[]} onToggle={mockOnToggle} />);

      const parkingButton = screen.getByRole('button', { name: /주차가능/i });
      await user.click(parkingButton);

      expect(mockOnToggle).toHaveBeenCalledWith('parking');
    });

    it('키보드(Enter)로 필터를 토글할 수 있어야 함', async () => {
      const user = userEvent.setup();
      render(<FilterChips activeFilters={[]} onToggle={mockOnToggle} />);

      const openButton = screen.getByRole('button', { name: /영업중/i });
      openButton.focus();
      await user.keyboard('{Enter}');

      expect(mockOnToggle).toHaveBeenCalledWith('open');
    });

    it('키보드(Space)로 필터를 토글할 수 있어야 함', async () => {
      const user = userEvent.setup();
      render(<FilterChips activeFilters={[]} onToggle={mockOnToggle} />);

      const openButton = screen.getByRole('button', { name: /영업중/i });
      openButton.focus();
      await user.keyboard(' ');

      expect(mockOnToggle).toHaveBeenCalledWith('open');
    });
  });

  describe('접근성', () => {
    it('필터 그룹에 role="group"이 있어야 함', () => {
      render(<FilterChips activeFilters={[]} onToggle={mockOnToggle} />);

      expect(screen.getByRole('group')).toBeInTheDocument();
    });

    it('필터 그룹에 aria-label이 있어야 함', () => {
      render(<FilterChips activeFilters={[]} onToggle={mockOnToggle} />);

      expect(screen.getByRole('group')).toHaveAttribute('aria-label', '추가 필터');
    });

    it('각 버튼에 aria-pressed 상태가 있어야 함', () => {
      render(<FilterChips activeFilters={['open']} onToggle={mockOnToggle} />);

      const openButton = screen.getByRole('button', { name: /영업중/i });
      const parkingButton = screen.getByRole('button', { name: /주차가능/i });

      expect(openButton).toHaveAttribute('aria-pressed');
      expect(parkingButton).toHaveAttribute('aria-pressed');
    });
  });

  describe('스타일링', () => {
    it('추가 className을 적용할 수 있어야 함', () => {
      render(
        <FilterChips
          activeFilters={[]}
          onToggle={mockOnToggle}
          className="custom-class"
        />
      );

      expect(screen.getByRole('group')).toHaveClass('custom-class');
    });
  });
});
