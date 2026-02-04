'use client'

/**
 * MarkerInfoContent - 마커 InfoWindow 내용 컴포넌트
 *
 * 지도 마커 클릭 시 표시되는 간략한 레스토랑 정보를 렌더링합니다.
 */

import type { Restaurant } from '@/types/restaurant'

interface MarkerInfoContentProps {
  restaurant: Restaurant
}

export default function MarkerInfoContent({ restaurant }: MarkerInfoContentProps) {
  const { name, foodTypes, avgRating } = restaurant

  // 평점 표시 (소수점 첫째 자리)
  const displayRating =
    avgRating !== null && avgRating !== undefined ? avgRating.toFixed(1) : null

  // 카테고리 최대 2개
  const displayFoodTypes = foodTypes.slice(0, 2)

  return (
    <article className="max-w-[200px] p-1">
      {/* 레스토랑 이름 */}
      <h3 className="font-semibold text-sm truncate">{name}</h3>

      {/* 카테고리 배지 */}
      {displayFoodTypes.length > 0 && (
        <div className="flex flex-wrap gap-1 mt-1">
          {displayFoodTypes.map((type) => (
            <span
              key={type}
              data-testid="food-type-badge"
              className="text-xs bg-gray-100 px-1.5 py-0.5 rounded"
            >
              {type}
            </span>
          ))}
        </div>
      )}

      {/* 평점 */}
      {displayRating !== null && (
        <div className="flex items-center gap-1 mt-1 text-sm">
          <span className="text-yellow-500">★</span>
          <span>{displayRating}</span>
        </div>
      )}
    </article>
  )
}
