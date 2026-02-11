import { render, screen, fireEvent } from '@testing-library/react'
import HomePage from '@/app/(main)/page'

// Mock useGeolocation hook
const mockUseGeolocation = jest.fn()
jest.mock('@/lib/hooks/useGeolocation', () => ({
  useGeolocation: () => mockUseGeolocation(),
  DEFAULT_POSITION: { lat: 37.5665, lng: 126.978 },
}))

// Mock useMapMarkers hook
const mockUseMapMarkers = jest.fn()
jest.mock('@/lib/hooks/map/useMapMarkers', () => ({
  useMapMarkers: (params: unknown) => mockUseMapMarkers(params),
}))

// Mock useRestaurants hooks
const mockUseViewportRestaurants = jest.fn()
const mockUseSearchRestaurants = jest.fn()
jest.mock('@/lib/hooks/useRestaurants', () => ({
  useViewportRestaurants: (params: unknown) => mockUseViewportRestaurants(params),
  useSearchRestaurants: (params: unknown) => mockUseSearchRestaurants(params),
  usePrefetchRestaurantDetail: () => jest.fn(),
  useRestaurantDetail: () => ({ data: undefined, isLoading: false }),
}))

// Mock useDebounce hook
jest.mock('@/lib/hooks/useDebounce', () => ({
  useDebounce: (value: unknown) => value, // 테스트에서는 디바운스 없이 즉시 반환
}))

// Mock mapStore with selector pattern support
let mockMapStoreState = {
  isDetailPanelOpen: false,
  selectedRestaurant: null,
  hoveredRestaurantId: null,
  shouldRefreshMarkers: false,
  lastSearchCenter: null,
  mapBounds: { swLat: 37.5, swLng: 126.9, neLat: 37.6, neLng: 127.0 } as { swLat: number; swLng: number; neLat: number; neLng: number } | null,
  openDetailPanel: jest.fn(),
  closeDetailPanel: jest.fn(),
  setHoveredRestaurantId: jest.fn(),
  setShouldRefreshMarkers: jest.fn(),
  setLastSearchCenter: jest.fn(),
  setMapBounds: jest.fn(),
}

jest.mock('@/lib/stores/mapStore', () => ({
  useMapStore: (selector?: (state: typeof mockMapStoreState) => unknown) => {
    if (typeof selector === 'function') {
      return selector(mockMapStoreState)
    }
    return mockMapStoreState
  },
}))


// Mock next/dynamic - 각 dynamic import에 대해 다른 컴포넌트 반환
jest.mock('next/dynamic', () => {
  return jest.fn((importFn: () => Promise<unknown>) => {
    const importString = importFn.toString()
    // HomeRecommendations 컴포넌트인지 확인
    if (importString.includes('HomeRecommendations')) {
      const MockHomeRecommendations = () => (
        <div data-testid="home-recommendations">Mock Recommendations</div>
      )
      MockHomeRecommendations.displayName = 'MockHomeRecommendations'
      return MockHomeRecommendations
    }
    // 기본적으로 MapContainer mock 반환
    const MockMapContainer = () => <div data-testid="map-container">Mock Map</div>
    MockMapContainer.displayName = 'MockMapContainer'
    return MockMapContainer
  })
})

// Mock next/link
jest.mock('next/link', () => {
  return function MockLink({ children, href }: { children: React.ReactNode; href: string }) {
    return <a href={href}>{children}</a>
  }
})

// Mock restaurant data
jest.mock('@/lib/mocks/restaurant', () => ({
  mockRestaurants: [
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
      score: { sikSin: { userScore: 4.5 } },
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
      score: { sikSin: { userScore: 4.8 } },
      operatingHour: null,
      menu: null,
      distance: 800,
      createdAt: '2024-01-01',
    },
  ],
}))

// Mock restaurant data for useViewportRestaurants
const mockRestaurants = [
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
    score: { sikSin: { userScore: 4.5 } },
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
    score: { sikSin: { userScore: 4.8 } },
    operatingHour: null,
    menu: null,
    distance: 800,
    createdAt: '2024-01-01',
  },
]

describe('HomePage', () => {
  beforeEach(() => {
    // 기본 mock 설정
    mockUseGeolocation.mockReturnValue({
      position: { lat: 37.5665, lng: 126.978 },
      isLoading: false,
      error: null,
      retry: jest.fn(),
    })
    mockUseMapMarkers.mockReturnValue({
      clusterMarkers: [],
      isLoading: false,
      isError: false,
      error: null,
      refetch: jest.fn(),
    })
    mockUseViewportRestaurants.mockReturnValue({
      data: { restaurants: mockRestaurants, pageInfo: { page: 0, size: 20, totalElements: 2, totalPages: 1, hasNext: false, hasPrevious: false } },
      isLoading: false,
      isError: false,
      error: null,
      refetch: jest.fn(),
    })
    mockUseSearchRestaurants.mockReturnValue({
      data: { restaurants: [], pageInfo: { page: 0, size: 20, totalElements: 0, totalPages: 0, hasNext: false, hasPrevious: false } },
      isLoading: false,
      isError: false,
      error: null,
      refetch: jest.fn(),
    })
    // Reset mapStore state
    mockMapStoreState = {
      isDetailPanelOpen: false,
      selectedRestaurant: null,
      hoveredRestaurantId: null,
      shouldRefreshMarkers: false,
      lastSearchCenter: null,
      mapBounds: { swLat: 37.5, swLng: 126.9, neLat: 37.6, neLng: 127.0 },
      openDetailPanel: jest.fn(),
      closeDetailPanel: jest.fn(),
      setHoveredRestaurantId: jest.fn(),
      setShouldRefreshMarkers: jest.fn(),
      setLastSearchCenter: jest.fn(),
      setMapBounds: jest.fn(),
    }
  })

  afterEach(() => {
    jest.clearAllMocks()
  })

  describe('현재 위치 기반 지도 초기화', () => {
    it('useGeolocation 훅을 사용하여 현재 위치를 조회한다', () => {
      render(<HomePage />)
      expect(mockUseGeolocation).toHaveBeenCalled()
    })

    it('현재 위치로 useMapMarkers에 center를 전달한다', () => {
      const currentPosition = { lat: 37.1234, lng: 127.5678 }
      mockUseGeolocation.mockReturnValue({
        position: currentPosition,
        isLoading: false,
        error: null,
        retry: jest.fn(),
      })

      render(<HomePage />)

      expect(mockUseMapMarkers).toHaveBeenCalledWith(
        expect.objectContaining({ center: currentPosition })
      )
    })

    it('위치 조회 실패 시 기본 위치(서울 시청)를 사용한다', () => {
      mockUseGeolocation.mockReturnValue({
        position: { lat: 37.5665, lng: 126.978 },
        isLoading: false,
        error: { code: 1, message: 'Permission denied' },
        retry: jest.fn(),
      })

      render(<HomePage />)

      expect(mockUseMapMarkers).toHaveBeenCalledWith(
        expect.objectContaining({ center: { lat: 37.5665, lng: 126.978 } })
      )
    })

    it('위치 조회 중에도 지도를 표시한다 (기본 위치)', () => {
      mockUseGeolocation.mockReturnValue({
        position: null,
        isLoading: true,
        error: null,
        retry: jest.fn(),
      })

      render(<HomePage />)

      expect(screen.getByTestId('map-container')).toBeInTheDocument()
    })

    it('useMapMarkers에 bounds를 전달하지 않는다', () => {
      render(<HomePage />)

      expect(mockUseMapMarkers).toHaveBeenCalledWith(
        expect.not.objectContaining({ bounds: expect.anything() })
      )
    })

    it('위치가 아직 없으면 useMapMarkers는 비활성화된다', () => {
      mockUseGeolocation.mockReturnValue({
        position: null,
        isLoading: true,
        error: null,
        retry: jest.fn(),
      })

      render(<HomePage />)

      expect(mockUseMapMarkers).toHaveBeenCalledWith(
        expect.objectContaining({
          enabled: false,
        })
      )
    })
  })

  describe('레이아웃 렌더링', () => {
    it('검색바를 렌더링한다', () => {
      render(<HomePage />)
      expect(screen.getByPlaceholderText('맛집 검색...')).toBeInTheDocument()
    })

    it('검색 버튼을 렌더링한다', () => {
      render(<HomePage />)
      expect(screen.getByRole('button', { name: '검색' })).toBeInTheDocument()
    })

    it('카테고리 필터를 렌더링한다', () => {
      render(<HomePage />)
      expect(screen.getByRole('tablist', { name: '카테고리 필터' })).toBeInTheDocument()
      expect(screen.getByRole('tab', { name: '전체' })).toBeInTheDocument()
      expect(screen.getByRole('tab', { name: '한식' })).toBeInTheDocument()
      expect(screen.getByRole('tab', { name: '일식' })).toBeInTheDocument()
    })

    it('레스토랑 목록을 렌더링한다', () => {
      render(<HomePage />)
      expect(screen.getByText('테스트 한식당')).toBeInTheDocument()
      expect(screen.getByText('테스트 일식당')).toBeInTheDocument()
    })

    it('레스토랑 개수를 표시한다', () => {
      render(<HomePage />)
      expect(screen.getByText('2개의 맛집')).toBeInTheDocument()
    })

    it('지도 영역을 렌더링한다 (데스크톱)', () => {
      render(<HomePage />)
      expect(screen.getByTestId('map-container')).toBeInTheDocument()
    })

    it('모바일 지도 보기 버튼을 렌더링한다', () => {
      render(<HomePage />)
      expect(screen.getByRole('button', { name: '지도 보기' })).toBeInTheDocument()
    })
  })

  describe('검색 동작', () => {
    it('검색어 입력이 동작한다', () => {
      render(<HomePage />)
      const searchInput = screen.getByPlaceholderText('맛집 검색...')

      fireEvent.change(searchInput, { target: { value: '스시' } })
      expect(searchInput).toHaveValue('스시')
    })

    it('검색 폼 제출 시 기본 동작을 막는다', () => {
      render(<HomePage />)
      const searchButton = screen.getByRole('button', { name: '검색' })

      expect(() => {
        fireEvent.click(searchButton)
      }).not.toThrow()
    })
  })

  describe('카테고리 필터', () => {
    it('초기 로드 시 mapBounds 기반으로 viewport API가 호출된다', () => {
      render(<HomePage />)

      expect(mockUseViewportRestaurants).toHaveBeenLastCalledWith(
        expect.objectContaining({ swLat: 37.5, neLat: 37.6, mainCategory: undefined })
      )
    })

    it('카테고리 변경만으로는 viewport params가 갱신되지 않는다 (버튼 클릭 필요)', () => {
      render(<HomePage />)

      fireEvent.click(screen.getByRole('tab', { name: '한식' }))

      expect(mockUseViewportRestaurants).toHaveBeenLastCalledWith(
        expect.objectContaining({ mainCategory: undefined })
      )
    })

    it('API에서 반환된 레스토랑 목록을 표시한다', () => {
      render(<HomePage />)

      expect(screen.getByText('2개의 맛집')).toBeInTheDocument()
      expect(screen.getByText('테스트 한식당')).toBeInTheDocument()
      expect(screen.getByText('테스트 일식당')).toBeInTheDocument()
    })
  })

  describe('페이지네이션', () => {
    it('totalPages > 1이면 페이지네이션을 표시한다', () => {
      mockUseViewportRestaurants.mockReturnValue({
        data: {
          restaurants: mockRestaurants,
          pageInfo: { page: 0, size: 50, totalElements: 120, totalPages: 3, hasNext: true, hasPrevious: false },
        },
        isLoading: false,
        isError: false,
        error: null,
        refetch: jest.fn(),
      })

      render(<HomePage />)

      expect(screen.getByRole('navigation', { name: '페이지네이션' })).toBeInTheDocument()
      expect(screen.getByText('1 / 3')).toBeInTheDocument()
      expect(screen.getByRole('button', { name: '이전' })).toBeDisabled()
      expect(screen.getByRole('button', { name: '다음' })).toBeEnabled()
    })

    it('totalPages가 1이면 페이지네이션을 표시하지 않는다', () => {
      render(<HomePage />)

      expect(screen.queryByRole('navigation', { name: '페이지네이션' })).not.toBeInTheDocument()
    })

    it('다음 버튼 클릭 시 page가 증가한다', () => {
      mockUseViewportRestaurants.mockReturnValue({
        data: {
          restaurants: mockRestaurants,
          pageInfo: { page: 0, size: 50, totalElements: 120, totalPages: 3, hasNext: true, hasPrevious: false },
        },
        isLoading: false,
        isError: false,
        error: null,
        refetch: jest.fn(),
      })

      render(<HomePage />)

      fireEvent.click(screen.getByRole('button', { name: '다음' }))

      // useViewportRestaurants가 page=1로 호출됨
      expect(mockUseViewportRestaurants).toHaveBeenLastCalledWith(
        expect.objectContaining({ page: 1 })
      )
    })

    it('검색 중에는 페이지네이션을 표시하지 않는다', () => {
      mockUseViewportRestaurants.mockReturnValue({
        data: {
          restaurants: mockRestaurants,
          pageInfo: { page: 0, size: 50, totalElements: 120, totalPages: 3, hasNext: true, hasPrevious: false },
        },
        isLoading: false,
        isError: false,
        error: null,
        refetch: jest.fn(),
      })
      mockUseSearchRestaurants.mockReturnValue({
        data: { restaurants: [mockRestaurants[0]], pageInfo: { page: 0, size: 20, totalElements: 1, totalPages: 1, hasNext: false, hasPrevious: false } },
        isLoading: false,
        isError: false,
        error: null,
        refetch: jest.fn(),
      })

      render(<HomePage />)
      const searchInput = screen.getByPlaceholderText('맛집 검색...')
      fireEvent.change(searchInput, { target: { value: '맛집' } })

      expect(screen.queryByRole('navigation', { name: '페이지네이션' })).not.toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('검색 입력 필드에 적절한 type 속성이 있다', () => {
      render(<HomePage />)
      const searchInput = screen.getByPlaceholderText('맛집 검색...')
      expect(searchInput).toHaveAttribute('type', 'search')
    })

    it('검색 폼이 form 요소로 래핑되어 있다', () => {
      const { container } = render(<HomePage />)
      const form = container.querySelector('form')
      expect(form).toBeInTheDocument()
    })
  })

  describe('상세 패널', () => {
    it('isDetailPanelOpen이 false면 상세 패널이 닫혀있다', () => {
      mockMapStoreState.isDetailPanelOpen = false
      mockMapStoreState.selectedRestaurant = null
      render(<HomePage />)
      expect(screen.queryByRole('complementary')).not.toBeInTheDocument()
    })

    it('isDetailPanelOpen이 true이고 selectedRestaurant가 있으면 상세 패널을 렌더링한다', () => {
      mockMapStoreState.isDetailPanelOpen = true
      mockMapStoreState.selectedRestaurant = mockRestaurants[0]
      render(<HomePage />)
      expect(screen.getByRole('complementary')).toBeInTheDocument()
    })
  })

  describe('빈 상태 처리', () => {
    it('레스토랑이 없으면 EmptyState를 표시한다', () => {
      mockUseViewportRestaurants.mockReturnValue({
        data: { restaurants: [], pageInfo: { page: 0, size: 20, totalElements: 0, totalPages: 0, hasNext: false, hasPrevious: false } },
        isLoading: false,
        isError: false,
        error: null,
        refetch: jest.fn(),
      })
      render(<HomePage />)
      expect(screen.getByRole('status')).toBeInTheDocument()
      expect(screen.getByText('이 지역에는 등록된 맛집이 없어요')).toBeInTheDocument()
    })
  })

  describe('검색 API 연동', () => {
    it('검색어가 2글자 이상이면 검색 결과를 표시한다', () => {
      const searchResults = [
        {
          id: 'search-1',
          name: '검색된 맛집',
          address: '서울시 마포구',
          coordinates: { longitude: 127.0, latitude: 37.5 },
          phone: null,
          foodTypes: ['한식'],
          parkingYn: null,
          valetYn: null,
          province: 'SEOUL',
          score: { sikSin: { userScore: 4.0 } },
          operatingHour: null,
          menu: null,
          distance: 300,
          createdAt: '2024-01-01',
        },
      ]
      mockUseSearchRestaurants.mockReturnValue({
        data: { restaurants: searchResults, pageInfo: { page: 0, size: 20, totalElements: 1, totalPages: 1, hasNext: false, hasPrevious: false } },
        isLoading: false,
        isError: false,
        error: null,
        refetch: jest.fn(),
      })

      render(<HomePage />)
      const searchInput = screen.getByPlaceholderText('맛집 검색...')
      fireEvent.change(searchInput, { target: { value: '맛집' } })

      expect(screen.getByText('"맛집" 검색 결과 1개')).toBeInTheDocument()
      expect(screen.getByText('검색된 맛집')).toBeInTheDocument()
    })

    it('검색 결과가 없으면 FilterEmptyState를 표시한다', () => {
      mockUseSearchRestaurants.mockReturnValue({
        data: { restaurants: [], pageInfo: { page: 0, size: 20, totalElements: 0, totalPages: 0, hasNext: false, hasPrevious: false } },
        isLoading: false,
        isError: false,
        error: null,
        refetch: jest.fn(),
      })

      render(<HomePage />)
      const searchInput = screen.getByPlaceholderText('맛집 검색...')
      fireEvent.change(searchInput, { target: { value: '없는맛집' } })

      expect(screen.getByText('"없는맛집"에 대한 검색 결과가 없어요')).toBeInTheDocument()
      expect(screen.getByRole('button', { name: '필터 초기화' })).toBeInTheDocument()
    })

    it('필터 초기화 버튼 클릭 시 검색어가 초기화된다', () => {
      mockUseSearchRestaurants.mockReturnValue({
        data: { restaurants: [], pageInfo: { page: 0, size: 20, totalElements: 0, totalPages: 0, hasNext: false, hasPrevious: false } },
        isLoading: false,
        isError: false,
        error: null,
        refetch: jest.fn(),
      })

      render(<HomePage />)
      const searchInput = screen.getByPlaceholderText('맛집 검색...')
      fireEvent.change(searchInput, { target: { value: '없는맛집' } })

      const resetButton = screen.getByRole('button', { name: '필터 초기화' })
      fireEvent.click(resetButton)

      expect(searchInput).toHaveValue('')
    })

    it('검색 에러 시 ErrorState를 표시한다', () => {
      mockUseSearchRestaurants.mockReturnValue({
        data: null,
        isLoading: false,
        isError: true,
        error: new Error('Network error'),
        refetch: jest.fn(),
      })

      render(<HomePage />)
      const searchInput = screen.getByPlaceholderText('맛집 검색...')
      fireEvent.change(searchInput, { target: { value: '테스트' } })

      expect(screen.getByRole('alert')).toBeInTheDocument()
      expect(screen.getByText('문제가 발생했어요')).toBeInTheDocument()
      expect(screen.getByRole('button', { name: '다시 시도' })).toBeInTheDocument()
    })

    it('다시 시도 버튼 클릭 시 refetch를 호출한다', () => {
      const mockRefetch = jest.fn()
      mockUseSearchRestaurants.mockReturnValue({
        data: null,
        isLoading: false,
        isError: true,
        error: new Error('Network error'),
        refetch: mockRefetch,
      })

      render(<HomePage />)
      const searchInput = screen.getByPlaceholderText('맛집 검색...')
      fireEvent.change(searchInput, { target: { value: '테스트' } })

      fireEvent.click(screen.getByRole('button', { name: '다시 시도' }))

      expect(mockRefetch).toHaveBeenCalled()
    })
  })
})
