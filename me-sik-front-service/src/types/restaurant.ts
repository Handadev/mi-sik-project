// Restaurant Types - 백엔드 RestaurantResponse DTO 기반

export type RibbonType = 'RIBBON_ONE' | 'RIBBON_TWO' | 'RIBBON_THREE'
export type MichelinType = 'ONE_STAR' | 'TWO_STAR' | 'THREE_STAR' | 'BIB_GOURMAND'
export type ParkingStatus = 'AVAILABLE' | 'NOT_AVAILABLE'
export type MainCategory =
  | 'KOREAN'
  | 'JAPANESE'
  | 'CHINESE'
  | 'WESTERN'
  | 'ASIAN'
  | 'CAFE'
  | 'MEAT'
  | 'SEAFOOD'
  | 'OTHER'
export type Province =
  | 'SEOUL'
  | 'BUSAN'
  | 'INCHEON'
  | 'DAEGU'
  | 'DAEJEON'
  | 'GWANGJU'
  | 'ULSAN'
  | 'SEJONG'
  | 'GYEONGGI'
  | 'GANGWON'
  | 'CHUNGBUK'
  | 'CHUNGNAM'
  | 'JEONBUK'
  | 'JEONNAM'
  | 'GYEONGBUK'
  | 'GYEONGNAM'
  | 'JEJU'

export interface Coordinates {
  type: 'Point'
  coordinates: [number, number] // [longitude, latitude]
}

export interface CoordinatesDto {
  longitude: number
  latitude: number
}

export interface BlueRibbonScore {
  ribbonCount: RibbonType
  description: string
}

export interface SikSinScore {
  sikSinCount: number
  userScore: number
}

export interface MichelinScore {
  michelinType: MichelinType
  description: string
  isGreenStar: boolean
}

export interface Score {
  blueRibbon: BlueRibbonScore | null
  sikSin: SikSinScore | null
  michelin: MichelinScore | null
}

export interface OperatingHour {
  open: string | null
  close: string | null
  openWeekend: string | null
  closeWeekend: string | null
  dayOff: string | null
}

export interface SikSinMenuItem {
  menuName: string
  price: number | null
}

export interface MenuInfo {
  blueRibbonMenu: string | null
  sikSinMenu: SikSinMenuItem[]
}

export interface Restaurant {
  id: string
  name: string
  address: string
  coordinates: CoordinatesDto
  phone: string | null
  foodTypes: string[]
  mainCategory: MainCategory | null
  mainCategoryLabel: string | null
  parkingYn: ParkingStatus | null
  valetYn: ParkingStatus | null
  province: Province
  score: Score | null
  operatingHour: OperatingHour | null
  menu: MenuInfo | null
  distance: number | null // 미터 단위
  avgRating: number | null
  reviewCount: number | null
  imageUrl?: string | null // 대표 이미지 URL
  createdAt: string
}

export interface RestaurantListResponse {
  restaurants: Restaurant[]
  pageInfo: PageInfo
}

export interface PageInfo {
  page: number
  size: number
  totalElements: number
  totalPages: number
  hasNext: boolean
  hasPrevious: boolean
}

export interface CategoryItem {
  name: string
  count: number
}

export type CategoryResponse = CategoryItem[]

export interface MainCategoryItem {
  code: string
  label: string
  count: number
}

export type MainCategoryResponse = MainCategoryItem[]

export interface SearchParams {
  q?: string
  category?: string
  mainCategory?: string
  minRating?: number
  sort?: 'rating' | 'distance' | 'review'
  page?: number
  size?: number
}

export interface PopularParams {
  page?: number
  size?: number
}

// Ribbon 타입별 표시 텍스트
export const RIBBON_DISPLAY: Record<RibbonType, string> = {
  RIBBON_ONE: '1리본',
  RIBBON_TWO: '2리본',
  RIBBON_THREE: '3리본',
}

// Michelin 타입별 표시 텍스트
export const MICHELIN_DISPLAY: Record<MichelinType, string> = {
  ONE_STAR: '1스타',
  TWO_STAR: '2스타',
  THREE_STAR: '3스타',
  BIB_GOURMAND: '빕 구르망',
}

// Province 표시 텍스트
export const PROVINCE_DISPLAY: Record<Province, string> = {
  SEOUL: '서울',
  BUSAN: '부산',
  INCHEON: '인천',
  DAEGU: '대구',
  DAEJEON: '대전',
  GWANGJU: '광주',
  ULSAN: '울산',
  SEJONG: '세종',
  GYEONGGI: '경기',
  GANGWON: '강원',
  CHUNGBUK: '충북',
  CHUNGNAM: '충남',
  JEONBUK: '전북',
  JEONNAM: '전남',
  GYEONGBUK: '경북',
  GYEONGNAM: '경남',
  JEJU: '제주',
}

// MainCategory 표시 텍스트
export const MAIN_CATEGORY_DISPLAY: Record<MainCategory, string> = {
  KOREAN: '한식',
  JAPANESE: '일식',
  CHINESE: '중식',
  WESTERN: '양식',
  ASIAN: '아시안',
  CAFE: '카페',
  MEAT: '고기',
  SEAFOOD: '해산물',
  OTHER: '기타',
}

// MainCategory 순서 (UI 표시용)
export const MAIN_CATEGORY_ORDER: MainCategory[] = [
  'KOREAN',
  'JAPANESE',
  'CHINESE',
  'WESTERN',
  'ASIAN',
  'CAFE',
  'MEAT',
  'SEAFOOD',
  'OTHER',
]

// Favorite Types
export interface FavoriteRestaurant extends Restaurant {
  favoritedAt: string
}

// Marker Types (지도 마커용 경량 데이터)
export interface MarkerDto {
  id: string
  name: string
  lat: number
  lng: number
  foodTypes: string[]
  mainCategory: MainCategory | null
}

export interface MarkerListResponse {
  markers: MarkerDto[]
  resolution: number
  totalCount: number
}

export interface MarkerSearchParams {
  lat: number
  lng: number
  zoom?: number
}

export interface ViewportSearchParams {
  swLat: number
  swLng: number
  neLat: number
  neLng: number
  zoom?: number
  mainCategory?: string
  minRating?: number
  sort?: 'rating' | 'distance'
  page?: number
  size?: number
}

export interface MapBounds {
  swLat: number
  swLng: number
  neLat: number
  neLng: number
}
