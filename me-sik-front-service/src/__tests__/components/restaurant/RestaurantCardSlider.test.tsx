import { render, screen, fireEvent } from '@testing-library/react'
import { RestaurantCardSlider } from '@/components/restaurant/RestaurantCardSlider'
import type { Restaurant } from '@/types/restaurant'

// Mock next/link
jest.mock('next/link', () => {
  return function MockLink({ children, href }: { children: React.ReactNode; href: string }) {
    return <a href={href}>{children}</a>
  }
})

const mockRestaurants: Restaurant[] = [
  {
    id: 'mock-1',
    name: '테스트 한식당',
    address: '서울시 강남구',
    coordinates: { longitude: 127.0, latitude: 37.5 },
    phone: null,
    foodTypes: ['한식'],
    parkingYn: null,
    valetYn: null,
    province: 'SEOUL',
    score: { blueRibbon: null, sikSin: { sikSinCount: 100, userScore: 4.5 }, michelin: null },
    operatingHour: null,
    menu: null,
    distance: 500,
    createdAt: '2024-01-01',
  },
  {
    id: 'mock-2',
    name: '테스트 일식당',
    address: '서울시 종로구',
    coordinates: { longitude: 127.0, latitude: 37.5 },
    phone: null,
    foodTypes: ['일식'],
    parkingYn: null,
    valetYn: null,
    province: 'SEOUL',
    score: { blueRibbon: null, sikSin: { sikSinCount: 80, userScore: 4.8 }, michelin: null },
    operatingHour: null,
    menu: null,
    distance: 800,
    createdAt: '2024-01-01',
  },
  {
    id: 'mock-3',
    name: '테스트 중식당',
    address: '서울시 마포구',
    coordinates: { longitude: 127.0, latitude: 37.5 },
    phone: null,
    foodTypes: ['중식'],
    parkingYn: null,
    valetYn: null,
    province: 'SEOUL',
    score: { blueRibbon: null, sikSin: { sikSinCount: 60, userScore: 4.2 }, michelin: null },
    operatingHour: null,
    menu: null,
    distance: 1200,
    createdAt: '2024-01-01',
  },
]

describe('RestaurantCardSlider', () => {
  describe('렌더링', () => {
    it('레스토랑 카드들을 렌더링한다', () => {
      render(<RestaurantCardSlider restaurants={mockRestaurants} />)
      expect(screen.getByText('테스트 한식당')).toBeInTheDocument()
      expect(screen.getByText('테스트 일식당')).toBeInTheDocument()
      expect(screen.getByText('테스트 중식당')).toBeInTheDocument()
    })

    it('슬라이더 컨테이너가 렌더링된다', () => {
      const { container } = render(<RestaurantCardSlider restaurants={mockRestaurants} />)
      expect(container.querySelector('[data-testid="slider-container"]')).toBeInTheDocument()
    })

    it('스크롤 버튼이 렌더링된다', () => {
      render(<RestaurantCardSlider restaurants={mockRestaurants} />)
      expect(screen.getByRole('button', { name: /이전/ })).toBeInTheDocument()
      expect(screen.getByRole('button', { name: /다음/ })).toBeInTheDocument()
    })
  })

  describe('Empty State', () => {
    it('레스토랑이 없으면 빈 상태를 표시한다', () => {
      render(<RestaurantCardSlider restaurants={[]} />)
      expect(screen.getByText('레스토랑이 없습니다.')).toBeInTheDocument()
    })
  })

  describe('스크롤 동작', () => {
    it('다음 버튼 클릭 시 오른쪽으로 스크롤한다', () => {
      const { container } = render(<RestaurantCardSlider restaurants={mockRestaurants} />)
      const sliderContainer = container.querySelector('[data-testid="slider-container"]')
      const scrollLeftBefore = sliderContainer?.scrollLeft ?? 0

      // 스크롤 동작을 모킹
      if (sliderContainer) {
        Object.defineProperty(sliderContainer, 'scrollBy', {
          value: jest.fn(),
          writable: true,
        })
      }

      fireEvent.click(screen.getByRole('button', { name: /다음/ }))

      // scrollBy가 호출되었는지 확인
      expect(sliderContainer?.scrollBy).toHaveBeenCalled()
    })
  })

  describe('접근성', () => {
    it('슬라이더에 적절한 role이 있다', () => {
      render(<RestaurantCardSlider restaurants={mockRestaurants} />)
      expect(screen.getByRole('region', { name: /레스토랑 슬라이더/ })).toBeInTheDocument()
    })
  })

  describe('커스텀 props', () => {
    it('title을 표시한다', () => {
      render(<RestaurantCardSlider restaurants={mockRestaurants} title="인기 맛집" />)
      expect(screen.getByText('인기 맛집')).toBeInTheDocument()
    })
  })
})
