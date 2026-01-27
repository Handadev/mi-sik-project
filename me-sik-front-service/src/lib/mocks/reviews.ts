import type { Review, ReviewListResponse } from '@/types/review'
import { MOCK_PROFILE_IMAGES, MOCK_REVIEW_IMAGES } from './images'

export const mockReviews: Review[] = [
  {
    id: 1,
    userId: 1,
    restaurantId: 'mock-1',
    rating: 5,
    content: '정말 맛있었어요! 오마카세 코스가 정말 훌륭했습니다. 신선한 재료와 셰프의 세심한 손길이 느껴지는 요리였어요. 특히 오토로가 입에서 살살 녹았습니다. 다음에 또 방문하고 싶네요.',
    visitDate: '2026-01-20',
    likeCount: 42,
    isLiked: false,
    images: [MOCK_REVIEW_IMAGES[0], MOCK_REVIEW_IMAGES[1], MOCK_REVIEW_IMAGES[2]],
    user: {
      id: 1,
      nickname: '맛집탐험가',
      profileImage: MOCK_PROFILE_IMAGES[0],
    },
    createdAt: '2026-01-21T10:30:00Z',
    updatedAt: '2026-01-21T10:30:00Z',
  },
  {
    id: 2,
    userId: 2,
    restaurantId: 'mock-1',
    rating: 4,
    content: '음식은 정말 맛있었는데 가격이 조금 부담스러웠어요. 그래도 특별한 날에 방문하기 좋은 곳입니다. 서비스도 친절하고 분위기도 좋았습니다.',
    visitDate: '2026-01-18',
    likeCount: 15,
    isLiked: true,
    images: [MOCK_REVIEW_IMAGES[3]],
    user: {
      id: 2,
      nickname: '미식가김씨',
      profileImage: MOCK_PROFILE_IMAGES[1],
    },
    createdAt: '2026-01-19T15:20:00Z',
    updatedAt: '2026-01-19T15:20:00Z',
  },
  {
    id: 3,
    userId: 3,
    restaurantId: 'mock-1',
    rating: 5,
    content: '최고의 스시 경험이었습니다. 예약이 어려운 편이지만 그만한 가치가 있어요.',
    visitDate: '2026-01-15',
    likeCount: 28,
    isLiked: false,
    images: [],
    user: {
      id: 3,
      nickname: '푸드러버',
      profileImage: MOCK_PROFILE_IMAGES[2],
    },
    createdAt: '2026-01-16T09:00:00Z',
    updatedAt: '2026-01-16T09:00:00Z',
  },
  {
    id: 4,
    userId: 4,
    restaurantId: 'mock-2',
    rating: 4,
    content: '명동칼국수 역시 기대를 저버리지 않네요. 칼국수 면발이 쫄깃하고 국물이 진해서 좋았습니다. 만두도 꼭 시켜보세요!',
    visitDate: '2026-01-22',
    likeCount: 8,
    isLiked: false,
    images: [MOCK_REVIEW_IMAGES[4], MOCK_REVIEW_IMAGES[5]],
    user: {
      id: 4,
      nickname: '국수매니아',
      profileImage: MOCK_PROFILE_IMAGES[3],
    },
    createdAt: '2026-01-22T12:45:00Z',
    updatedAt: '2026-01-22T12:45:00Z',
  },
  {
    id: 5,
    userId: 5,
    restaurantId: 'mock-2',
    rating: 3,
    content: '맛은 괜찮은데 웨이팅이 너무 길어요. 점심시간 피해서 가시는 걸 추천합니다.',
    visitDate: '2026-01-21',
    likeCount: 3,
    isLiked: false,
    images: [],
    user: {
      id: 5,
      nickname: '솔직한리뷰어',
      profileImage: null,
    },
    createdAt: '2026-01-21T18:00:00Z',
    updatedAt: '2026-01-21T18:00:00Z',
  },
  {
    id: 6,
    userId: 1,
    restaurantId: 'mock-3',
    rating: 4,
    content: '홍대에서 치킨 먹기 좋은 곳! 후라이드가 바삭바삭하고 양념도 맛있어요. 맥주랑 같이 먹으면 최고입니다.',
    visitDate: '2026-01-23',
    likeCount: 12,
    isLiked: true,
    images: [MOCK_REVIEW_IMAGES[6], MOCK_REVIEW_IMAGES[7], MOCK_REVIEW_IMAGES[8]],
    user: {
      id: 1,
      nickname: '맛집탐험가',
      profileImage: MOCK_PROFILE_IMAGES[0],
    },
    createdAt: '2026-01-23T21:30:00Z',
    updatedAt: '2026-01-23T21:30:00Z',
  },
  {
    id: 7,
    userId: 2,
    restaurantId: 'mock-4',
    rating: 5,
    content: '토마호크 스테이크가 정말 환상적이었습니다. 고기 굽기도 완벽하고 사이드 메뉴들도 하나같이 맛있어요. 와인 페어링도 추천합니다!',
    visitDate: '2026-01-24',
    likeCount: 35,
    isLiked: false,
    images: [MOCK_REVIEW_IMAGES[9], MOCK_REVIEW_IMAGES[0], MOCK_REVIEW_IMAGES[1]],
    user: {
      id: 2,
      nickname: '미식가김씨',
      profileImage: MOCK_PROFILE_IMAGES[1],
    },
    createdAt: '2026-01-24T20:00:00Z',
    updatedAt: '2026-01-24T20:00:00Z',
  },
  {
    id: 8,
    userId: 3,
    restaurantId: 'mock-5',
    rating: 4,
    content: '부산 본점의 맛 그대로! 국밥이 진하고 고기도 부드러워요. 새벽에도 운영해서 해장하기 좋습니다.',
    visitDate: '2026-01-25',
    likeCount: 20,
    isLiked: true,
    images: [MOCK_REVIEW_IMAGES[2]],
    user: {
      id: 3,
      nickname: '푸드러버',
      profileImage: MOCK_PROFILE_IMAGES[2],
    },
    createdAt: '2026-01-25T07:30:00Z',
    updatedAt: '2026-01-25T07:30:00Z',
  },
]

export const mockReviewListResponse: ReviewListResponse = {
  reviews: mockReviews,
  pageInfo: {
    page: 0,
    size: 20,
    totalElements: mockReviews.length,
    totalPages: 1,
    hasNext: false,
    hasPrevious: false,
  },
}

// 빈 리뷰 목록 응답
export const mockEmptyReviewResponse: ReviewListResponse = {
  reviews: [],
  pageInfo: {
    page: 0,
    size: 20,
    totalElements: 0,
    totalPages: 0,
    hasNext: false,
    hasPrevious: false,
  },
}

// 특정 레스토랑의 리뷰만 필터링
export function getReviewsByRestaurantId(restaurantId: string): Review[] {
  return mockReviews.filter((review) => review.restaurantId === restaurantId)
}

// 특정 사용자의 리뷰만 필터링
export function getReviewsByUserId(userId: number): Review[] {
  return mockReviews.filter((review) => review.userId === userId)
}

// 단일 리뷰 조회
export function getReviewById(id: number): Review | undefined {
  return mockReviews.find((review) => review.id === id)
}

// 대량 리뷰 데이터 생성 함수 (가상화 테스트용)
export function generateMockReviews(count: number, restaurantId: string = 'mock-1'): Review[] {
  const contents = [
    '정말 맛있었어요! 추천합니다.',
    '음식이 훌륭했습니다. 서비스도 좋았어요.',
    '맛은 괜찮은데 가격이 조금 비쌌어요.',
    '분위기가 좋고 음식도 맛있습니다.',
    '기대 이상이었어요. 다음에 또 올게요!',
    '평범한 맛이었습니다.',
    '친절한 서비스와 맛있는 음식!',
    '웨이팅이 길지만 그만한 가치가 있어요.',
  ]

  return Array.from({ length: count }, (_, index) => ({
    id: 100 + index,
    userId: (index % 5) + 1,
    restaurantId,
    rating: Math.floor(Math.random() * 3) + 3, // 3-5
    content: contents[index % contents.length],
    visitDate: `2026-01-${String((index % 28) + 1).padStart(2, '0')}`,
    likeCount: Math.floor(Math.random() * 50),
    isLiked: index % 3 === 0,
    images: index % 2 === 0 ? [MOCK_REVIEW_IMAGES[index % MOCK_REVIEW_IMAGES.length]] : [],
    user: {
      id: (index % 5) + 1,
      nickname: `테스트유저${(index % 5) + 1}`,
      profileImage: MOCK_PROFILE_IMAGES[index % MOCK_PROFILE_IMAGES.length],
    },
    createdAt: new Date(Date.now() - index * 3600000).toISOString(),
    updatedAt: new Date(Date.now() - index * 3600000).toISOString(),
  }))
}
