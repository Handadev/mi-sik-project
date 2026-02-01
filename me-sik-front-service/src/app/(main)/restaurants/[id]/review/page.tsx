import { notFound, redirect } from 'next/navigation'
import { auth } from '@/auth'
import { getRestaurantById } from '@/lib/api/restaurant'
import { ReviewWriteClient } from './ReviewWriteClient'

interface ReviewWritePageProps {
  params: Promise<{ id: string }>
}

export default async function ReviewWritePage({ params }: ReviewWritePageProps) {
  const { id } = await params

  // 1. 인증 체크
  const session = await auth()
  if (!session?.user) {
    redirect(`/login?callbackUrl=/restaurants/${id}/review`)
  }

  // 2. 레스토랑 조회 (실제 API)
  let restaurant
  try {
    restaurant = await getRestaurantById(id)
  } catch {
    notFound()
  }

  if (!restaurant) {
    notFound()
  }

  // 3. 클라이언트 컴포넌트로 폼 렌더링
  return <ReviewWriteClient restaurant={restaurant} />
}
