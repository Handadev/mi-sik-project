import { render, screen, fireEvent } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { RestaurantCard } from '@/components/restaurant/RestaurantCard'
import { mockRestaurants, mockRestaurantNoMenu } from '@/lib/mocks/restaurant'

describe('RestaurantCard', () => {
  const restaurant = mockRestaurants[0] // 스시 오마카세 미도리

  describe('기본 렌더링', () => {
    it('레스토랑 이름을 렌더링한다', () => {
      render(<RestaurantCard restaurant={restaurant} />)
      expect(screen.getByText('스시 오마카세 미도리')).toBeInTheDocument()
    })

    it('카테고리 태그를 렌더링한다', () => {
      render(<RestaurantCard restaurant={restaurant} />)
      // foodTypes에서 첫 번째 태그가 렌더링되는지 확인
      const foodTypeTags = screen.getAllByTestId('food-type-tag')
      expect(foodTypeTags.length).toBeGreaterThan(0)
    })

    it('주소를 렌더링한다', () => {
      render(<RestaurantCard restaurant={restaurant} />)
      expect(screen.getByText('서울특별시 강남구 테헤란로 123')).toBeInTheDocument()
    })

    it('평점을 렌더링한다', () => {
      render(<RestaurantCard restaurant={restaurant} />)
      // 식신 userScore가 4.8
      expect(screen.getByText('4.8')).toBeInTheDocument()
    })
  })

  describe('대분류 카테고리 배지', () => {
    it('대분류 카테고리 배지를 렌더링한다', () => {
      render(<RestaurantCard restaurant={restaurant} />)
      // mainCategoryLabel이 표시되어야 함
      const categoryBadge = screen.getByTestId('main-category-badge')
      expect(categoryBadge).toHaveTextContent('일식')
    })

    it('대분류 카테고리가 없는 경우 배지를 표시하지 않는다', () => {
      const noMainCategoryRestaurant = {
        ...restaurant,
        mainCategory: null,
        mainCategoryLabel: null,
      }
      render(<RestaurantCard restaurant={noMainCategoryRestaurant} />)
      expect(screen.queryByTestId('main-category-badge')).not.toBeInTheDocument()
    })

    it('foodTypes를 세부 태그로 표시한다', () => {
      render(<RestaurantCard restaurant={restaurant} />)
      // foodTypes: ['일식', '스시', '오마카세']
      const foodTypeTags = screen.getAllByTestId('food-type-tag')
      expect(foodTypeTags.length).toBeGreaterThan(0)
    })
  })

  describe('뱃지 표시', () => {
    it('블루리본 뱃지를 표시한다', () => {
      render(<RestaurantCard restaurant={restaurant} />)
      expect(screen.getByText('3리본')).toBeInTheDocument()
    })

    it('미슐랭 뱃지를 표시한다', () => {
      render(<RestaurantCard restaurant={restaurant} />)
      expect(screen.getByText('2스타')).toBeInTheDocument()
    })

    it('그린스타 아이콘을 표시한다', () => {
      const greenStarRestaurant = mockRestaurants[3] // 이태원 스테이크 하우스
      render(<RestaurantCard restaurant={greenStarRestaurant} />)
      expect(screen.getByLabelText('그린스타')).toBeInTheDocument()
    })

    it('뱃지가 없는 경우 뱃지를 표시하지 않는다', () => {
      const noAwardRestaurant = mockRestaurants[2] // 홍대 치킨 공방
      render(<RestaurantCard restaurant={noAwardRestaurant} />)
      expect(screen.queryByText(/리본/)).not.toBeInTheDocument()
      expect(screen.queryByText(/스타/)).not.toBeInTheDocument()
    })
  })

  describe('거리 표시', () => {
    it('showDistance가 true일 때 거리를 표시한다', () => {
      render(<RestaurantCard restaurant={restaurant} showDistance />)
      const distanceEl = screen.getByTestId('distance')
      expect(distanceEl).toHaveTextContent('850m')
    })

    it('showDistance가 false일 때 거리를 표시하지 않는다', () => {
      render(<RestaurantCard restaurant={restaurant} showDistance={false} />)
      expect(screen.queryByTestId('distance')).not.toBeInTheDocument()
    })

    it('1km 이상 거리는 km 단위로 표시한다', () => {
      const farRestaurant = mockRestaurants[1] // 1200m
      render(<RestaurantCard restaurant={farRestaurant} showDistance />)
      const distanceEl = screen.getByTestId('distance')
      expect(distanceEl).toHaveTextContent('1.2km')
    })

    it('거리 정보가 없으면 거리를 표시하지 않는다', () => {
      const noDistanceRestaurant = mockRestaurants[4] // distance: null
      render(<RestaurantCard restaurant={noDistanceRestaurant} showDistance />)
      // 거리 표시 영역이 없어야 함
      expect(screen.queryByTestId('distance')).not.toBeInTheDocument()
    })
  })

  describe('즐겨찾기 버튼', () => {
    it('즐겨찾기 버튼이 렌더링된다', () => {
      render(<RestaurantCard restaurant={restaurant} />)
      expect(screen.getByRole('button', { name: /즐겨찾기/ })).toBeInTheDocument()
    })

    it('즐겨찾기 버튼 클릭 시 onFavoriteClick이 호출된다', () => {
      const handleFavorite = jest.fn()
      render(<RestaurantCard restaurant={restaurant} onFavoriteClick={handleFavorite} />)

      fireEvent.click(screen.getByRole('button', { name: /즐겨찾기/ }))
      expect(handleFavorite).toHaveBeenCalledWith('mock-1')
    })

    it('onFavoriteClick이 없을 때 클릭해도 에러가 발생하지 않는다', () => {
      render(<RestaurantCard restaurant={restaurant} />)
      expect(() => {
        fireEvent.click(screen.getByRole('button', { name: /즐겨찾기/ }))
      }).not.toThrow()
    })
  })

  describe('접근성', () => {
    it('article 요소로 렌더링되어 시맨틱 구조를 갖는다', () => {
      render(<RestaurantCard restaurant={restaurant} />)
      expect(screen.getByRole('article')).toBeInTheDocument()
    })

    it('레스토랑 이름이 heading으로 렌더링된다', () => {
      render(<RestaurantCard restaurant={restaurant} />)
      expect(screen.getByRole('heading', { name: '스시 오마카세 미도리' })).toBeInTheDocument()
    })

    it('즐겨찾기 버튼에 적절한 aria-label이 있다', () => {
      render(<RestaurantCard restaurant={restaurant} />)
      expect(screen.getByRole('button', { name: '즐겨찾기 추가' })).toBeInTheDocument()
    })
  })

  describe('커스텀 className', () => {
    it('추가 className을 적용할 수 있다', () => {
      render(<RestaurantCard restaurant={restaurant} className="custom-class" />)
      expect(screen.getByRole('article')).toHaveClass('custom-class')
    })
  })

  describe('이미지 렌더링', () => {
    it('이미지 URL이 있으면 Next.js Image를 렌더링한다', () => {
      const restaurantWithImage = {
        ...restaurant,
        imageUrl: 'https://example.com/image.jpg',
      }
      render(<RestaurantCard restaurant={restaurantWithImage} />)
      const img = screen.getByRole('img', { name: /대표 이미지/ })
      expect(img).toBeInTheDocument()
    })

    it('이미지 URL이 없으면 플레이스홀더를 표시한다', () => {
      render(<RestaurantCard restaurant={restaurant} />)
      expect(screen.getByText('이미지')).toBeInTheDocument()
    })
  })

  describe('선택 상태', () => {
    it('isSelected=true면 선택 스타일이 적용되어야 한다', () => {
      render(<RestaurantCard restaurant={restaurant} isSelected />)
      const card = screen.getByRole('article')
      expect(card).toHaveClass('border-l-4')
      expect(card).toHaveClass('border-l-blue-500')
      expect(card).toHaveClass('bg-blue-50')
    })

    it('isSelected=false면 선택 스타일이 적용되지 않아야 한다', () => {
      render(<RestaurantCard restaurant={restaurant} isSelected={false} />)
      const card = screen.getByRole('article')
      expect(card).not.toHaveClass('border-l-4')
      expect(card).not.toHaveClass('bg-blue-50')
    })

    it('isHovered=true면 호버 강조 스타일이 적용되어야 한다', () => {
      render(<RestaurantCard restaurant={restaurant} isHovered />)
      const card = screen.getByRole('article')
      expect(card).toHaveClass('bg-gray-100')
      expect(card).toHaveClass('ring-2')
      expect(card).toHaveClass('ring-blue-200')
    })

    it('isHovered=true이지만 isSelected=true면 호버 스타일이 적용되지 않아야 한다', () => {
      render(<RestaurantCard restaurant={restaurant} isSelected isHovered />)
      const card = screen.getByRole('article')
      // 선택 스타일이 우선
      expect(card).toHaveClass('bg-blue-50')
      expect(card).not.toHaveClass('bg-gray-100')
    })
  })

  describe('클릭 및 호버 이벤트', () => {
    it('카드 클릭 시 onClick이 호출되어야 한다', async () => {
      const handleClick = jest.fn()
      render(<RestaurantCard restaurant={restaurant} onClick={handleClick} />)

      const card = screen.getByRole('article')
      await userEvent.click(card)

      expect(handleClick).toHaveBeenCalledWith(restaurant)
    })

    it('마우스 진입 시 onHover(id)가 호출되어야 한다', async () => {
      const handleHover = jest.fn()
      render(<RestaurantCard restaurant={restaurant} onHover={handleHover} />)

      const card = screen.getByRole('article')
      await userEvent.hover(card)

      expect(handleHover).toHaveBeenCalledWith(restaurant.id)
    })

    it('마우스 이탈 시 onHover(null)이 호출되어야 한다', async () => {
      const handleHover = jest.fn()
      render(<RestaurantCard restaurant={restaurant} onHover={handleHover} />)

      const card = screen.getByRole('article')
      await userEvent.hover(card)
      await userEvent.unhover(card)

      expect(handleHover).toHaveBeenLastCalledWith(null)
    })

    it('onClick이 없어도 카드 클릭 시 에러가 발생하지 않는다', async () => {
      render(<RestaurantCard restaurant={restaurant} />)
      const card = screen.getByRole('article')
      await expect(userEvent.click(card)).resolves.not.toThrow()
    })
  })
})
