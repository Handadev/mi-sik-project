import { notFound, redirect } from 'next/navigation'
import { auth } from '@/auth'
import { mockRestaurants } from '@/lib/mocks/restaurant'
import { ReviewWriteClient } from './ReviewWriteClient'

interface ReviewWritePageProps {
  params: Promise<{ id: string }>
}

/**
 * 리뷰 작성 페이지 (Server Component)
 *
 * 1. 인증 체크 - 로그인 안 된 경우 로그인 페이지로 리디렉션
 * 2. 레스토랑 조회 - Mock 데이터에서 조회
 * 3. 클라이언트 컴포넌트로 폼 렌더링
 */
export default async function ReviewWritePage({ params }: ReviewWritePageProps) {
  const { id } = await params

  // 1. 인증 체크
  const session = await auth()
  if (!session?.user) {
    redirect(`/login?callbackUrl=/restaurants/${id}/review`)
  }

  // 2. 레스토랑 조회 (Mock)
  const restaurant = mockRestaurants.find((r) => r.id === id)
  if (!restaurant) {
    notFound()
  }

  // 3. 클라이언트 컴포넌트로 폼 렌더링
  return <ReviewWriteClient restaurant={restaurant} />
}
