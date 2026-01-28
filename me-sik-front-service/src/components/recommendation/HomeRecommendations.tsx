'use client'

import { useRouter } from 'next/navigation'
import { useRecommendations } from '@/lib/hooks/useRecommendations'
import { RecommendationSection, RecommendationSectionSkeleton } from './RecommendationSection'
import { PersonalizedList } from './PersonalizedList'

export interface HomeRecommendationsProps {
  className?: string
}

export function HomeRecommendations({ className }: HomeRecommendationsProps) {
  const router = useRouter()

  const {
    data,
    isLoading,
    error,
  } = useRecommendations({ size: 6 })

  const handleMoreClick = () => {
    router.push('/search')
  }

  if (isLoading) {
    return <RecommendationSectionSkeleton count={3} />
  }

  return (
    <RecommendationSection
      title="인기 맛집"
      description="지금 가장 인기있는 맛집을 확인해보세요"
      className={className}
    >
      <PersonalizedList
        recommendations={data?.recommendations ?? []}
        isLoading={isLoading}
        error={error?.message}
        showMoreButton={data?.hasMore}
        onMoreClick={handleMoreClick}
        emptyMessage="추천할 맛집이 없습니다"
      />
    </RecommendationSection>
  )
}
