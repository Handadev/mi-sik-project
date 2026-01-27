import { notFound } from 'next/navigation'
import { getReviewById } from '@/lib/mocks/reviews'
import { ReviewDetailClient } from './ReviewDetailClient'

interface ReviewDetailPageProps {
  params: Promise<{ id: string }>
}

export default async function ReviewDetailPage({ params }: ReviewDetailPageProps) {
  const { id } = await params
  const reviewId = parseInt(id, 10)

  // 잘못된 ID 형식 체크
  if (isNaN(reviewId)) {
    notFound()
  }

  const review = getReviewById(reviewId)

  if (!review) {
    notFound()
  }

  return <ReviewDetailClient review={review} />
}
