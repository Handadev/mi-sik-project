import { Suspense } from 'react'
import { notFound } from 'next/navigation'
import Link from 'next/link'
import { ArrowLeft, MapPin, Phone, Share2, Star, PenLine } from 'lucide-react'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Skeleton } from '@/components/ui/skeleton'
import { MenuList, BusinessHours, FavoriteButton } from '@/components/restaurant'
import { ReviewList } from '@/components/review/ReviewList'
import { mockRestaurants } from '@/lib/mocks/restaurant'
import { getReviewsByRestaurantId } from '@/lib/mocks/reviews'
import { formatRating } from '@/lib/utils/format'
import type { Restaurant } from '@/types/restaurant'

const ribbonDisplay: Record<string, string> = {
  RIBBON_ONE: '1리본',
  RIBBON_TWO: '2리본',
  RIBBON_THREE: '3리본',
}

const michelinDisplay: Record<string, string> = {
  ONE_STAR: '1스타',
  TWO_STAR: '2스타',
  THREE_STAR: '3스타',
  BIB_GOURMAND: '빕 구르망',
}

interface PageProps {
  params: Promise<{ id: string }>
}

// Mock 함수 - 실제 API 연동 시 대체
async function getRestaurant(id: string): Promise<Restaurant | null> {
  // 실제 API 호출로 대체 예정
  const restaurant = mockRestaurants.find((r) => r.id === id)
  return restaurant || null
}

export default async function RestaurantDetailPage({ params }: PageProps) {
  const { id } = await params
  const restaurant = await getRestaurant(id)

  if (!restaurant) {
    notFound()
  }

  const {
    name,
    address,
    phone,
    foodTypes,
    score,
    menu,
    operatingHour,
    parkingYn,
    valetYn,
  } = restaurant

  const userScore = score?.sikSin?.userScore
  const blueRibbon = score?.blueRibbon
  const michelin = score?.michelin

  // 리뷰 데이터 조회
  const reviews = getReviewsByRestaurantId(id)
  const averageRating = reviews.length > 0
    ? reviews.reduce((sum, r) => sum + r.rating, 0) / reviews.length
    : 0

  return (
    <div className="flex-1 overflow-y-auto">
      {/* 상단 헤더 */}
      <div className="sticky top-0 z-10 flex items-center justify-between border-b bg-background px-4 py-3">
        <div className="flex items-center gap-2">
          <Link href="/">
            <Button variant="ghost" size="icon" aria-label="뒤로 가기">
              <ArrowLeft className="h-5 w-5" />
            </Button>
          </Link>
          <h1 className="text-lg font-semibold">{name}</h1>
        </div>
        <div className="flex items-center gap-1">
          <FavoriteButton restaurantId={id} />
          <Button variant="ghost" size="icon" aria-label="공유하기">
            <Share2 className="h-5 w-5" />
          </Button>
        </div>
      </div>

      {/* 이미지 플레이스홀더 */}
      <div className="relative h-48 w-full bg-muted md:h-64 lg:h-80">
        <div className="flex h-full w-full items-center justify-center text-muted-foreground">
          레스토랑 이미지
        </div>
      </div>

      {/* 기본 정보 */}
      <div className="px-4 py-4">
        {/* 카테고리 태그 */}
        <div className="flex flex-wrap gap-2 mb-3">
          {foodTypes.map((type) => (
            <Badge key={type} variant="secondary">
              {type}
            </Badge>
          ))}
        </div>

        {/* 평점 + 뱃지 */}
        <div className="flex flex-wrap items-center gap-3 mb-4">
          {userScore != null && (
            <div className="flex items-center gap-1">
              <span className="text-2xl font-bold">{formatRating(userScore)}</span>
              <span className="text-sm text-muted-foreground">/5.0</span>
            </div>
          )}

          {blueRibbon && (
            <Badge variant="outline" className="border-blue-500 text-blue-600">
              블루리본 {ribbonDisplay[blueRibbon.ribbonCount]}
            </Badge>
          )}

          {michelin && (
            <Badge variant="outline" className="border-red-500 text-red-600">
              미슐랭 {michelinDisplay[michelin.michelinType]}
              {michelin.isGreenStar && ' 🌿'}
            </Badge>
          )}
        </div>

        {/* 주소, 전화 */}
        <div className="space-y-2 text-sm">
          <div className="flex items-start gap-2">
            <MapPin className="h-4 w-4 mt-0.5 flex-shrink-0 text-muted-foreground" aria-hidden="true" />
            <span>{address}</span>
          </div>
          {phone && (
            <div className="flex items-center gap-2">
              <Phone className="h-4 w-4 flex-shrink-0 text-muted-foreground" aria-hidden="true" />
              <a href={`tel:${phone}`} className="text-primary hover:underline">
                {phone}
              </a>
            </div>
          )}
        </div>
      </div>

      {/* 탭 네비게이션 */}
      <Tabs defaultValue="menu" className="px-4 pb-4">
        <TabsList className="w-full justify-start">
          <TabsTrigger value="menu">메뉴</TabsTrigger>
          <TabsTrigger value="review">리뷰</TabsTrigger>
          <TabsTrigger value="info">정보</TabsTrigger>
        </TabsList>

        <TabsContent value="menu" className="mt-4">
          <Card>
            <CardContent className="pt-6">
              <Suspense fallback={<MenuListSkeleton />}>
                <MenuList menu={menu} />
              </Suspense>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="review" className="mt-4" forceMount>
          <Card>
            <CardContent className="pt-6 space-y-4">
              {/* 평균 평점 */}
              <div className="flex items-center gap-2">
                <Star className="h-5 w-5 fill-yellow-400 text-yellow-400" aria-hidden="true" />
                <span className="text-lg font-semibold" data-testid="average-rating">{averageRating.toFixed(1)}</span>
                <span className="text-muted-foreground" data-testid="review-count">({reviews.length}개 리뷰)</span>
              </div>

              {/* 리뷰 작성 버튼 */}
              <Link href={`/restaurants/${id}/review`}>
                <Button className="w-full sm:w-auto gap-2">
                  <PenLine className="h-4 w-4" aria-hidden="true" />
                  리뷰 작성하기
                </Button>
              </Link>

              {/* 리뷰 목록 */}
              <Suspense fallback={<ReviewListSkeleton />}>
                <ReviewList reviews={reviews} />
              </Suspense>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="info" className="mt-4 space-y-4">
          {/* 영업시간 */}
          <Card>
            <CardContent className="pt-6">
              <Suspense fallback={<BusinessHoursSkeleton />}>
                <BusinessHours operatingHour={operatingHour} />
              </Suspense>
            </CardContent>
          </Card>

          {/* 편의시설 */}
          <Card>
            <CardHeader>
              <CardTitle className="text-sm">편의시설</CardTitle>
            </CardHeader>
            <CardContent className="space-y-2">
              <div className="flex justify-between text-sm">
                <span className="text-muted-foreground">주차</span>
                <span>{parkingYn === 'AVAILABLE' ? '가능' : parkingYn === 'NOT_AVAILABLE' ? '불가' : '정보 없음'}</span>
              </div>
              <div className="flex justify-between text-sm">
                <span className="text-muted-foreground">발렛</span>
                <span>{valetYn === 'AVAILABLE' ? '가능' : valetYn === 'NOT_AVAILABLE' ? '불가' : '정보 없음'}</span>
              </div>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>
  )
}

function MenuListSkeleton() {
  return (
    <div className="space-y-4">
      <Skeleton className="h-4 w-24" />
      <div className="space-y-3">
        {Array.from({ length: 4 }).map((_, i) => (
          <div key={i} className="flex justify-between">
            <Skeleton className="h-4 w-32" />
            <Skeleton className="h-4 w-16" />
          </div>
        ))}
      </div>
    </div>
  )
}

function BusinessHoursSkeleton() {
  return (
    <div className="space-y-3">
      <Skeleton className="h-4 w-20" />
      <div className="space-y-2">
        {Array.from({ length: 3 }).map((_, i) => (
          <div key={i} className="flex justify-between">
            <Skeleton className="h-4 w-16" />
            <Skeleton className="h-4 w-24" />
          </div>
        ))}
      </div>
    </div>
  )
}

function ReviewListSkeleton() {
  return (
    <div className="space-y-4">
      {Array.from({ length: 3 }).map((_, i) => (
        <div key={i} className="space-y-3 rounded-xl border p-4">
          <div className="flex items-center gap-3">
            <Skeleton className="h-8 w-8 rounded-full" />
            <div className="space-y-1">
              <Skeleton className="h-4 w-20" />
              <Skeleton className="h-3 w-16" />
            </div>
          </div>
          <Skeleton className="h-16 w-full" />
          <div className="flex items-center justify-between">
            <Skeleton className="h-3 w-24" />
            <Skeleton className="h-8 w-16" />
          </div>
        </div>
      ))}
    </div>
  )
}
