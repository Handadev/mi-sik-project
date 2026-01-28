import { describe, it, expect } from '@jest/globals'
import { render, screen } from '@testing-library/react'
import { AdminSidebar } from '@/components/layout/AdminSidebar'

describe('AdminSidebar', () => {
  describe('렌더링', () => {
    it('aside 요소를 렌더링한다', () => {
      render(<AdminSidebar />)
      expect(screen.getByRole('complementary')).toBeInTheDocument()
    })

    it('네비게이션 메뉴를 표시한다', () => {
      render(<AdminSidebar />)
      expect(screen.getByRole('navigation')).toBeInTheDocument()
    })

    it('대시보드 링크를 표시한다', () => {
      render(<AdminSidebar />)
      expect(screen.getByRole('link', { name: /대시보드/i })).toBeInTheDocument()
    })

    it('사용자 관리 링크를 표시한다', () => {
      render(<AdminSidebar />)
      expect(screen.getByRole('link', { name: /사용자 관리/i })).toBeInTheDocument()
    })

    it('레스토랑 관리 링크를 표시한다', () => {
      render(<AdminSidebar />)
      expect(screen.getByRole('link', { name: /레스토랑 관리/i })).toBeInTheDocument()
    })

    it('리뷰 관리 링크를 표시한다', () => {
      render(<AdminSidebar />)
      expect(screen.getByRole('link', { name: /리뷰 관리/i })).toBeInTheDocument()
    })

    it('신고 처리 링크를 표시한다', () => {
      render(<AdminSidebar />)
      expect(screen.getByRole('link', { name: /신고 처리/i })).toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('네비게이션에 aria-label이 있다', () => {
      render(<AdminSidebar />)
      expect(screen.getByRole('navigation')).toHaveAttribute('aria-label')
    })
  })

  describe('활성 메뉴 표시', () => {
    it('현재 경로와 일치하는 메뉴에 활성 스타일을 적용한다', () => {
      render(<AdminSidebar pathname="/users" />)
      const usersLink = screen.getByRole('link', { name: /사용자 관리/i })
      expect(usersLink).toHaveAttribute('aria-current', 'page')
    })

    it('대시보드가 현재 경로일 때 활성 표시', () => {
      render(<AdminSidebar pathname="/" />)
      const dashboardLink = screen.getByRole('link', { name: /대시보드/i })
      expect(dashboardLink).toHaveAttribute('aria-current', 'page')
    })

    it('하위 경로도 상위 메뉴를 활성 표시한다', () => {
      render(<AdminSidebar pathname="/users/123" />)
      const usersLink = screen.getByRole('link', { name: /사용자 관리/i })
      expect(usersLink).toHaveAttribute('aria-current', 'page')
    })
  })

  describe('스타일링', () => {
    it('className prop을 적용한다', () => {
      render(<AdminSidebar className="custom-class" />)
      expect(screen.getByRole('complementary')).toHaveClass('custom-class')
    })
  })
})
