import { Card, CardContent } from '@/components/ui/card'
import { Skeleton } from '@/components/ui/skeleton'

export function FavoritesSkeleton() {
  return (
    <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">
      {Array.from({ length: 6 }).map((_, i) => (
        <Card key={i} data-testid="favorite-skeleton">
          <CardContent className="flex gap-4 p-4">
            {/* 썸네일 스켈레톤 */}
            <Skeleton className="h-24 w-24 flex-shrink-0 rounded-lg" />

            {/* 정보 영역 스켈레톤 */}
            <div className="flex min-w-0 flex-1 flex-col">
              {/* 이름 + 버튼 */}
              <div className="flex items-start justify-between gap-2">
                <Skeleton className="h-5 w-32" />
                <Skeleton className="h-10 w-10 rounded-md" />
              </div>

              {/* 카테고리 태그 */}
              <div className="mt-1 flex gap-1">
                <Skeleton className="h-5 w-12 rounded-full" />
                <Skeleton className="h-5 w-14 rounded-full" />
              </div>

              {/* 평점 + 뱃지 */}
              <div className="mt-2 flex items-center gap-2">
                <Skeleton className="h-4 w-16" />
                <Skeleton className="h-5 w-12 rounded-full" />
              </div>

              {/* 주소 */}
              <Skeleton className="mt-auto h-3 w-full" />
            </div>
          </CardContent>
        </Card>
      ))}
    </div>
  )
}
