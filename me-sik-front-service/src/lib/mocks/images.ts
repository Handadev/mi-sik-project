// 더미 이미지 URL - Mock 데이터용

export const MOCK_PROFILE_IMAGES = [
  'https://picsum.photos/seed/user1/100/100',
  'https://picsum.photos/seed/user2/100/100',
  'https://picsum.photos/seed/user3/100/100',
  'https://picsum.photos/seed/user4/100/100',
  'https://picsum.photos/seed/user5/100/100',
]

export const MOCK_REVIEW_IMAGES = [
  'https://picsum.photos/seed/food1/400/300',
  'https://picsum.photos/seed/food2/400/300',
  'https://picsum.photos/seed/food3/400/300',
  'https://picsum.photos/seed/food4/400/300',
  'https://picsum.photos/seed/food5/400/300',
  'https://picsum.photos/seed/food6/400/300',
  'https://picsum.photos/seed/food7/400/300',
  'https://picsum.photos/seed/food8/400/300',
  'https://picsum.photos/seed/food9/400/300',
  'https://picsum.photos/seed/food10/400/300',
]

export const MOCK_RESTAURANT_IMAGES = [
  'https://picsum.photos/seed/restaurant1/800/600',
  'https://picsum.photos/seed/restaurant2/800/600',
  'https://picsum.photos/seed/restaurant3/800/600',
  'https://picsum.photos/seed/restaurant4/800/600',
  'https://picsum.photos/seed/restaurant5/800/600',
]

// 랜덤 이미지 선택 헬퍼
export function getRandomProfileImage(): string {
  return MOCK_PROFILE_IMAGES[Math.floor(Math.random() * MOCK_PROFILE_IMAGES.length)]
}

export function getRandomReviewImages(count: number): string[] {
  const shuffled = [...MOCK_REVIEW_IMAGES].sort(() => 0.5 - Math.random())
  return shuffled.slice(0, Math.min(count, MOCK_REVIEW_IMAGES.length))
}

export function getRandomRestaurantImage(): string {
  return MOCK_RESTAURANT_IMAGES[Math.floor(Math.random() * MOCK_RESTAURANT_IMAGES.length)]
}
