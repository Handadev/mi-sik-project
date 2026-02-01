'use client'

import { useRouter } from 'next/navigation'
import Link from 'next/link'
import { ArrowLeft } from 'lucide-react'

import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { ReviewForm } from '@/components/review/ReviewForm'
import { useCreateReview } from '@/lib/hooks/useReviews'
import type { ReviewFormData } from '@/types/review'
import type { Restaurant } from '@/types/restaurant'

interface ReviewWriteClientProps {
  restaurant: Restaurant
}

export function ReviewWriteClient({ restaurant }: ReviewWriteClientProps) {
  const router = useRouter()
  const createReviewMutation = useCreateReview()

  const handleSubmit = async (data: ReviewFormData) => {
    try {
      await createReviewMutation.mutateAsync({
        restaurantId: restaurant.id,
        ...data,
      })

      // 성공 시 레스토랑 상세 페이지로 이동
      router.push(`/restaurants/${restaurant.id}`)
    } catch (error) {
      console.error('리뷰 제출 실패:', error)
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
          isSubmitting={createReviewMutation.isPending}
        />
      </div>
    </div>
  )
}
