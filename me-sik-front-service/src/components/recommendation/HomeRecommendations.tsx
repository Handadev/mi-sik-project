'use client'

import { useRouter } from 'next/navigation'
import { useRecommendations } from '@/lib/hooks/useRecommendations'
import useGeolocation from '@/lib/hooks/useGeolocation'
import { RecommendationSection, RecommendationSectionSkeleton } from './RecommendationSection'
import { PersonalizedList } from './PersonalizedList'

export interface HomeRecommendationsProps {
  className?: string
}

export function HomeRecommendations({ className }: HomeRecommendationsProps) {
  const router = useRouter()
  const { position } = useGeolocation()

  const {
    data,
    isLoading,
    error,
    userName,
    isAuthenticated,
  } = useRecommendations({
    lat: position?.lat,
    lng: position?.lng,
    size: 6,
  })

  const handleMoreClick = () => {
    router.push('/recommendations')
  }

  if (isLoading) {
    return <RecommendationSectionSkeleton count={3} />
  }

  const title = isAuthenticated ? '님을 위한 맛집 추천' : '인기 맛집'
  const description = isAuthenticated
    ? 'AI가 분석한 맞춤 추천이에요'
    : '지금 가장 인기있는 맛집을 확인해보세요'

  return (
    <RecommendationSection
      title={title}
      userName={userName}
      description={description}
      className={className}
    >
      <PersonalizedList
        recommendations={data?.recommendations ?? []}
        isLoading={isLoading}
        error={error?.message}
        showDistance={!!position}
        showMoreButton={data?.hasMore}
        onMoreClick={handleMoreClick}
        emptyMessage={
          isAuthenticated
            ? '아직 추천할 맛집이 없어요. 더 많은 맛집을 둘러보세요!'
            : '추천할 맛집이 없습니다'
        }
      />
    </RecommendationSection>
  )
}
