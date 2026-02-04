/**
 * MarkerInfoContent 컴포넌트 테스트
 */

import { describe, it, expect } from '@jest/globals'
import { render, screen } from '@testing-library/react'
import '@testing-library/jest-dom'
import MarkerInfoContent from '@/components/map/MarkerInfoContent'
import type { Restaurant } from '@/types/restaurant'

const createMockRestaurant = (overrides: Partial<Restaurant> = {}): Restaurant => ({
  id: 'rest-1',
  name: '테스트 음식점',
  address: '서울시 강남구 역삼동',
  coordinates: { longitude: 126.978, latitude: 37.5665 },
  phone: '02-1234-5678',
  foodTypes: ['한식', '분식', '백반'],
  mainCategory: 'KOREAN',
  mainCategoryLabel: '한식',
  parkingYn: null,
  valetYn: null,
  province: 'SEOUL',
  score: null,
  operatingHour: null,
  menu: null,
  distance: null,
  avgRating: 4.5,
  reviewCount: 42,
  createdAt: '2024-01-01T00:00:00Z',
  ...overrides,
})

describe('MarkerInfoContent', () => {
  describe('레스토랑 이름 표시', () => {
    it('레스토랑 이름을 표시해야 함', () => {
      const restaurant = createMockRestaurant({ name: '맛있는 집' })

      render(<MarkerInfoContent restaurant={restaurant} />)

      expect(screen.getByText('맛있는 집')).toBeInTheDocument()
    })

    it('긴 이름은 truncate 처리되어야 함', () => {
      const restaurant = createMockRestaurant({
        name: '아주 매우 정말 엄청 긴 이름을 가진 음식점입니다',
      })

      render(<MarkerInfoContent restaurant={restaurant} />)

      const nameElement = screen.getByText(
        '아주 매우 정말 엄청 긴 이름을 가진 음식점입니다'
      )
      expect(nameElement).toHaveClass('truncate')
    })
  })

  describe('카테고리 배지', () => {
    it('카테고리 배지를 최대 2개까지 표시해야 함', () => {
      const restaurant = createMockRestaurant({
        foodTypes: ['한식', '분식', '백반', '국밥'],
      })

      render(<MarkerInfoContent restaurant={restaurant} />)

      expect(screen.getByText('한식')).toBeInTheDocument()
      expect(screen.getByText('분식')).toBeInTheDocument()
      expect(screen.queryByText('백반')).not.toBeInTheDocument()
      expect(screen.queryByText('국밥')).not.toBeInTheDocument()
    })

    it('카테고리가 1개만 있으면 1개만 표시해야 함', () => {
      const restaurant = createMockRestaurant({
        foodTypes: ['일식'],
      })

      render(<MarkerInfoContent restaurant={restaurant} />)

      expect(screen.getByText('일식')).toBeInTheDocument()
    })

    it('카테고리가 없으면 배지를 표시하지 않아야 함', () => {
      const restaurant = createMockRestaurant({
        foodTypes: [],
      })

      const { container } = render(<MarkerInfoContent restaurant={restaurant} />)

      // 배지 컨테이너에 아무것도 없어야 함
      const badges = container.querySelectorAll('[data-testid="food-type-badge"]')
      expect(badges).toHaveLength(0)
    })
  })

  describe('평점 표시', () => {
    it('평점이 있으면 별점과 함께 표시해야 함', () => {
      const restaurant = createMockRestaurant({ avgRating: 4.5 })

      render(<MarkerInfoContent restaurant={restaurant} />)

      expect(screen.getByText('★')).toBeInTheDocument()
      expect(screen.getByText('4.5')).toBeInTheDocument()
    })

    it('평점이 소수점 첫째 자리까지 표시되어야 함', () => {
      const restaurant = createMockRestaurant({ avgRating: 4.123 })

      render(<MarkerInfoContent restaurant={restaurant} />)

      expect(screen.getByText('4.1')).toBeInTheDocument()
    })

    it('평점이 없으면 평점 영역을 표시하지 않아야 함', () => {
      const restaurant = createMockRestaurant({ avgRating: null })

      render(<MarkerInfoContent restaurant={restaurant} />)

      expect(screen.queryByText('★')).not.toBeInTheDocument()
    })

    it('평점이 0이면 0.0으로 표시해야 함', () => {
      const restaurant = createMockRestaurant({ avgRating: 0 })

      render(<MarkerInfoContent restaurant={restaurant} />)

      expect(screen.getByText('0.0')).toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('시맨틱 마크업을 사용해야 함', () => {
      const restaurant = createMockRestaurant()

      render(<MarkerInfoContent restaurant={restaurant} />)

      // 제목은 heading으로 표시
      const heading = screen.getByRole('heading', { level: 3 })
      expect(heading).toHaveTextContent(restaurant.name)
    })
  })
})
