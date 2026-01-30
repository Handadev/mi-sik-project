import type { Restaurant, RestaurantListResponse } from '@/types/restaurant'

export const mockRestaurants: Restaurant[] = [
  {
    id: 'mock-1',
    name: '스시 오마카세 미도리',
    address: '서울특별시 강남구 테헤란로 123',
    coordinates: { longitude: 127.0276, latitude: 37.4979 },
    phone: '02-1234-5678',
    foodTypes: ['일식', '스시', '오마카세'],
    mainCategory: 'JAPANESE',
    mainCategoryLabel: '일식',
    parkingYn: 'AVAILABLE',
    valetYn: 'AVAILABLE',
    province: 'SEOUL',
    score: {
      blueRibbon: { ribbonCount: 'RIBBON_THREE', description: '3리본' },
      sikSin: { sikSinCount: 3, userScore: 4.8 },
      michelin: { michelinType: 'TWO_STAR', description: '2스타', isGreenStar: false },
    },
    operatingHour: {
      open: '12:00',
      close: '22:00',
      openWeekend: '12:00',
      closeWeekend: '21:00',
      dayOff: '매주 월요일',
    },
    menu: {
      blueRibbonMenu: '런치 오마카세, 디너 오마카세, 스페셜 오마카세',
      sikSinMenu: [
        { menuName: '런치 오마카세', price: 120000 },
        { menuName: '디너 오마카세', price: 250000 },
        { menuName: '스페셜 오마카세', price: 350000 },
      ],
    },
    distance: 850,
    avgRating: 4.8,
    reviewCount: 156,
    createdAt: '2024-01-15T10:00:00',
  },
  {
    id: 'mock-2',
    name: '명동칼국수',
    address: '서울특별시 중구 명동길 45',
    coordinates: { longitude: 126.9857, latitude: 37.5636 },
    phone: '02-2345-6789',
    foodTypes: ['한식', '칼국수', '만두'],
    mainCategory: 'KOREAN',
    mainCategoryLabel: '한식',
    parkingYn: 'NOT_AVAILABLE',
    valetYn: 'NOT_AVAILABLE',
    province: 'SEOUL',
    score: {
      blueRibbon: { ribbonCount: 'RIBBON_ONE', description: '1리본' },
      sikSin: { sikSinCount: 2, userScore: 4.5 },
      michelin: null,
    },
    operatingHour: {
      open: '10:00',
      close: '21:00',
      openWeekend: '10:00',
      closeWeekend: '21:00',
      dayOff: '매주 일요일',
    },
    menu: {
      blueRibbonMenu: '칼국수, 만두',
      sikSinMenu: [
        { menuName: '칼국수', price: 9000 },
        { menuName: '만두', price: 8000 },
        { menuName: '비빔칼국수', price: 10000 },
      ],
    },
    distance: 1200,
    avgRating: 4.5,
    reviewCount: 89,
    createdAt: '2024-02-10T10:00:00',
  },
  {
    id: 'mock-3',
    name: '홍대 치킨 공방',
    address: '서울특별시 마포구 홍익로 67',
    coordinates: { longitude: 126.9241, latitude: 37.5563 },
    phone: '02-3456-7890',
    foodTypes: ['치킨', '호프'],
    mainCategory: 'MEAT',
    mainCategoryLabel: '고기',
    parkingYn: 'NOT_AVAILABLE',
    valetYn: 'NOT_AVAILABLE',
    province: 'SEOUL',
    score: {
      blueRibbon: null,
      sikSin: { sikSinCount: 1, userScore: 4.2 },
      michelin: null,
    },
    operatingHour: {
      open: '16:00',
      close: '02:00',
      openWeekend: '16:00',
      closeWeekend: '03:00',
      dayOff: null,
    },
    menu: {
      blueRibbonMenu: null,
      sikSinMenu: [
        { menuName: '후라이드치킨', price: 18000 },
        { menuName: '양념치킨', price: 19000 },
        { menuName: '반반치킨', price: 19000 },
        { menuName: '치킨무', price: null },
      ],
    },
    distance: 2500,
    avgRating: 4.2,
    reviewCount: 203,
    createdAt: '2024-03-20T10:00:00',
  },
  {
    id: 'mock-4',
    name: '이태원 스테이크 하우스',
    address: '서울특별시 용산구 이태원로 89',
    coordinates: { longitude: 126.9946, latitude: 37.5347 },
    phone: '02-4567-8901',
    foodTypes: ['양식', '스테이크', '와인'],
    mainCategory: 'WESTERN',
    mainCategoryLabel: '양식',
    parkingYn: 'AVAILABLE',
    valetYn: 'AVAILABLE',
    province: 'SEOUL',
    score: {
      blueRibbon: { ribbonCount: 'RIBBON_TWO', description: '2리본' },
      sikSin: { sikSinCount: 3, userScore: 4.7 },
      michelin: { michelinType: 'ONE_STAR', description: '1스타', isGreenStar: true },
    },
    operatingHour: {
      open: '11:30',
      close: '22:00',
      openWeekend: '11:30',
      closeWeekend: '22:30',
      dayOff: '연중무휴',
    },
    menu: {
      blueRibbonMenu: '토마호크 스테이크, 립아이 스테이크',
      sikSinMenu: [
        { menuName: '토마호크 스테이크', price: 180000 },
        { menuName: '립아이 스테이크', price: 85000 },
        { menuName: '안심 스테이크', price: 75000 },
        { menuName: '시저 샐러드', price: 25000 },
      ],
    },
    distance: 1800,
    avgRating: 4.7,
    reviewCount: 312,
    createdAt: '2024-01-05T10:00:00',
  },
  {
    id: 'mock-5',
    name: '부산 돼지국밥 본점',
    address: '부산광역시 중구 광복로 123',
    coordinates: { longitude: 129.0326, latitude: 35.0998 },
    phone: '051-1234-5678',
    foodTypes: ['한식', '돼지국밥'],
    mainCategory: 'KOREAN',
    mainCategoryLabel: '한식',
    parkingYn: 'AVAILABLE',
    valetYn: 'NOT_AVAILABLE',
    province: 'BUSAN',
    score: {
      blueRibbon: { ribbonCount: 'RIBBON_ONE', description: '1리본' },
      sikSin: { sikSinCount: 2, userScore: 4.3 },
      michelin: { michelinType: 'BIB_GOURMAND', description: '빕 구르망', isGreenStar: false },
    },
    operatingHour: {
      open: '06:00',
      close: '21:00',
      openWeekend: '06:00',
      closeWeekend: '21:00',
      dayOff: '매월 첫째 월요일',
    },
    menu: {
      blueRibbonMenu: '돼지국밥, 순대국밥',
      sikSinMenu: [
        { menuName: '돼지국밥', price: 9000 },
        { menuName: '순대국밥', price: 10000 },
        { menuName: '수육', price: 25000 },
      ],
    },
    distance: null,
    avgRating: 4.3,
    reviewCount: 178,
    createdAt: '2024-02-01T10:00:00',
  },
]

// 메뉴 정보가 없는 레스토랑
export const mockRestaurantNoMenu: Restaurant = {
  id: 'mock-no-menu',
  name: '메뉴 없는 가게',
  address: '서울특별시 강남구 역삼동 123',
  coordinates: { longitude: 127.0276, latitude: 37.4979 },
  phone: '02-9999-9999',
  foodTypes: ['한식'],
  mainCategory: 'KOREAN',
  mainCategoryLabel: '한식',
  parkingYn: null,
  valetYn: null,
  province: 'SEOUL',
  score: {
    blueRibbon: null,
    sikSin: { sikSinCount: 1, userScore: 3.5 },
    michelin: null,
  },
  operatingHour: null,
  menu: null,
  distance: 500,
  avgRating: 3.5,
  reviewCount: 12,
  createdAt: '2024-04-01T10:00:00',
}

// 영업시간 정보가 없는 레스토랑
export const mockRestaurantNoHours: Restaurant = {
  id: 'mock-no-hours',
  name: '영업시간 미정 가게',
  address: '서울특별시 마포구 상암동 456',
  coordinates: { longitude: 126.8891, latitude: 37.5665 },
  phone: null,
  foodTypes: ['중식', '짜장면'],
  mainCategory: 'CHINESE',
  mainCategoryLabel: '중식',
  parkingYn: 'AVAILABLE',
  valetYn: 'NOT_AVAILABLE',
  province: 'SEOUL',
  score: {
    blueRibbon: null,
    sikSin: { sikSinCount: 1, userScore: 4.0 },
    michelin: null,
  },
  operatingHour: null,
  menu: {
    blueRibbonMenu: null,
    sikSinMenu: [
      { menuName: '짜장면', price: 7000 },
      { menuName: '짬뽕', price: 8000 },
    ],
  },
  distance: 3200,
  avgRating: 4.0,
  reviewCount: 45,
  createdAt: '2024-03-15T10:00:00',
}

export const mockRestaurantListResponse: RestaurantListResponse = {
  restaurants: mockRestaurants,
  pageInfo: {
    page: 0,
    size: 20,
    totalElements: mockRestaurants.length,
    totalPages: 1,
    hasNext: false,
    hasPrevious: false,
  },
}

// 빈 목록 응답
export const mockEmptyListResponse: RestaurantListResponse = {
  restaurants: [],
  pageInfo: {
    page: 0,
    size: 20,
    totalElements: 0,
    totalPages: 0,
    hasNext: false,
    hasPrevious: false,
  },
}

// 대량 데이터 생성 함수 (가상화 테스트용)
export function generateMockRestaurants(count: number): Restaurant[] {
  const foodTypeOptions = [
    ['한식', '국밥'],
    ['일식', '스시'],
    ['중식', '짜장면'],
    ['양식', '파스타'],
    ['치킨', '호프'],
    ['카페', '디저트'],
  ]

  const mainCategoryOptions: Array<{ code: 'KOREAN' | 'JAPANESE' | 'CHINESE' | 'WESTERN' | 'MEAT' | 'CAFE', label: string }> = [
    { code: 'KOREAN', label: '한식' },
    { code: 'JAPANESE', label: '일식' },
    { code: 'CHINESE', label: '중식' },
    { code: 'WESTERN', label: '양식' },
    { code: 'MEAT', label: '고기' },
    { code: 'CAFE', label: '카페' },
  ]

  return Array.from({ length: count }, (_, index) => {
    const mainCat = mainCategoryOptions[index % mainCategoryOptions.length]
    return {
      id: `mock-gen-${index + 1}`,
      name: `테스트 레스토랑 ${index + 1}`,
      address: `서울특별시 테스트구 테스트로 ${index + 1}`,
      coordinates: {
        longitude: 126.9 + Math.random() * 0.2,
        latitude: 37.4 + Math.random() * 0.2,
      },
      phone: `02-0000-${String(index + 1).padStart(4, '0')}`,
      foodTypes: foodTypeOptions[index % foodTypeOptions.length],
      mainCategory: mainCat.code,
      mainCategoryLabel: mainCat.label,
      parkingYn: index % 2 === 0 ? 'AVAILABLE' : 'NOT_AVAILABLE',
      valetYn: index % 3 === 0 ? 'AVAILABLE' : 'NOT_AVAILABLE',
      province: 'SEOUL' as const,
      score: {
        blueRibbon: index % 5 === 0 ? { ribbonCount: 'RIBBON_ONE' as const, description: '1리본' } : null,
        sikSin: { sikSinCount: (index % 3) + 1, userScore: 3.5 + (index % 15) * 0.1 },
        michelin: null,
      },
      operatingHour: {
        open: '10:00',
        close: '22:00',
        openWeekend: '10:00',
        closeWeekend: '23:00',
        dayOff: index % 7 === 0 ? '매주 일요일' : null,
      },
      menu: {
        blueRibbonMenu: null,
        sikSinMenu: [
          { menuName: '대표 메뉴', price: 10000 + index * 1000 },
          { menuName: '추천 메뉴', price: 12000 + index * 1000 },
        ],
      },
      distance: 100 + index * 50,
      avgRating: 3.5 + (index % 15) * 0.1,
      reviewCount: 10 + index * 5,
      createdAt: '2024-01-01T10:00:00',
    }
  })
}
