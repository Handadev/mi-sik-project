'use client'

import { useState } from 'react'
import { useRouter } from 'next/navigation'
import Link from 'next/link'
import { ArrowLeft } from 'lucide-react'

import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { ReviewForm } from '@/components/review/ReviewForm'
import type { ReviewFormData } from '@/types/review'
import type { Restaurant } from '@/types/restaurant'

interface ReviewWriteClientProps {
  restaurant: Restaurant
}

/**
 * 리뷰 작성 클라이언트 컴포넌트
 *
 * - 레스토랑 정보 헤더 표시
 * - ReviewForm 컴포넌트 통합
 * - 작성 완료 시 레스토랑 상세 페이지로 이동
 */
export function ReviewWriteClient({ restaurant }: ReviewWriteClientProps) {
  const router = useRouter()
  const [isSubmitting, setIsSubmitting] = useState(false)

  const handleSubmit = async (data: ReviewFormData) => {
    setIsSubmitting(true)
    try {
      // Mock: console.log로 제출 데이터 확인
      console.log('리뷰 제출 데이터:', {
        restaurantId: restaurant.id,
        ...data,
      })

      // TODO: 실제 API 호출
      // await submitReview(restaurant.id, data)

      // 성공 시 레스토랑 상세 페이지로 이동
      router.push(`/restaurants/${restaurant.id}`)
    } catch (error) {
      console.error('리뷰 제출 실패:', error)
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleCancel = () => {
    router.back()
  }

  return (
    <div className="flex-1 overflow-y-auto">
      {/* 상단 헤더 */}
      <div className="sticky top-0 z-10 flex items-center gap-2 border-b bg-background px-4 py-3">
        <Link href={`/restaurants/${restaurant.id}`}>
          <Button variant="ghost" size="icon" aria-label="뒤로 가기">
            <ArrowLeft className="h-5 w-5" />
          </Button>
        </Link>
        <h1 className="text-lg font-semibold">리뷰 작성</h1>
      </div>

      {/* 레스토랑 정보 헤더 */}
      <Card className="mx-4 mt-4">
        <CardHeader className="pb-3">
          <CardTitle className="text-base">{restaurant.name}</CardTitle>
        </CardHeader>
        <CardContent className="pt-0">
          <div className="flex flex-wrap gap-2">
            {restaurant.foodTypes.map((type) => (
              <Badge key={type} variant="secondary">
                {type}
              </Badge>
            ))}
          </div>
        </CardContent>
      </Card>

      {/* 리뷰 작성 폼 */}
      <div className="px-4 py-6">
        <ReviewForm
          restaurantId={restaurant.id}
          restaurantName={restaurant.name}
          onSubmit={handleSubmit}
          onCancel={handleCancel}
          isSubmitting={isSubmitting}
        />
      </div>
    </div>
  )
}
