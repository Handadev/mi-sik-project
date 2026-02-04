'use client'

/**
 * SearchHereButton - "여기 음식점 보기" 버튼 컴포넌트
 *
 * 지도를 일정 거리(500m) 이상 이동했을 때 표시되어
 * 현재 위치 기준으로 음식점을 재검색합니다.
 */

import { RefreshCw } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useMapStore } from '@/lib/stores/mapStore'
import { cn } from '@/lib/utils'

interface SearchHereButtonProps {
  /** 검색 실행 콜백 */
  onSearch: () => Promise<void> | void
  /** 로딩 상태 */
  isLoading?: boolean
  /** 추가 CSS 클래스 */
  className?: string
}

export default function SearchHereButton({
  onSearch,
  isLoading = false,
  className,
}: SearchHereButtonProps) {
  const shouldRefreshMarkers = useMapStore((state) => state.shouldRefreshMarkers)

  if (!shouldRefreshMarkers) return null

  return (
    <Button
      variant="secondary"
      size="sm"
      onClick={onSearch}
      disabled={isLoading}
      aria-label="현재 지도 위치에서 음식점 검색하기"
      className={cn(
        'absolute bottom-4 left-1/2 -translate-x-1/2 z-10',
        'bg-white/95 hover:bg-white shadow-lg rounded-full px-4 py-2',
        'animate-in fade-in slide-in-from-bottom-2 duration-200',
        'motion-reduce:animate-none',
        className
      )}
    >
      <RefreshCw className={cn('w-4 h-4 mr-2', isLoading && 'animate-spin')} />
      여기 음식점 보기
    </Button>
  )
}
