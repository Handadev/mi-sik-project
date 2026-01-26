'use client'

import { Suspense } from 'react'
import { useSearchParams, useRouter, usePathname } from 'next/navigation'
import SearchBar from '@/components/search/SearchBar'
import CategoryFilter from '@/components/search/CategoryFilter'
import { RestaurantList } from '@/components/restaurant/RestaurantList'
import { useSearchRestaurants } from '@/lib/hooks/useRestaurants'

function SearchPageContent() {
  const router = useRouter()
  const pathname = usePathname()
  const searchParams = useSearchParams()

  const q = searchParams.get('q') || ''
  const category = searchParams.get('category') || ''
  const sort = (searchParams.get('sort') as 'rating' | 'distance' | 'review') || 'rating'
  const page = parseInt(searchParams.get('page') || '0', 10)
  const size = parseInt(searchParams.get('size') || '20', 10)

  const { data, isLoading, error } = useSearchRestaurants({
    q: q || undefined,
    category: category || undefined,
    sort,
    page,
    size,
  })

  const updateParams = (key: string, value: string | null) => {
    const params = new URLSearchParams(searchParams.toString())
    if (value) {
      params.set(key, value)
    } else {
      params.delete(key)
    }
    // 페이지 리셋
    if (key !== 'page') {
      params.delete('page')
    }
    router.push(`${pathname}?${params.toString()}`)
  }

  const handleSearch = (query: string) => {
    updateParams('q', query || null)
  }

  const handleCategoryChange = (newCategory: string) => {
    updateParams('category', newCategory || null)
  }

  const handleSortChange = (newSort: string) => {
    updateParams('sort', newSort)
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-4">
        <h1 className="text-2xl font-bold">맛집 검색</h1>

        <SearchBar
          initialValue={q}
          onSearch={handleSearch}
          placeholder="맛집 이름, 주소로 검색"
          className="max-w-xl"
        />

        <div className="flex items-center justify-between">
          <CategoryFilter
            selectedCategory={category}
            onCategoryChange={handleCategoryChange}
          />

          <div className="flex items-center gap-2">
            <label htmlFor="sort-select" className="text-sm text-gray-600">
              정렬
            </label>
            <select
              id="sort-select"
              value={sort}
              onChange={(e) => handleSortChange(e.target.value)}
              className="rounded-md border border-gray-300 px-3 py-1.5 text-sm focus:border-primary focus:outline-none focus:ring-2 focus:ring-primary/20"
            >
              <option value="rating">평점순</option>
              <option value="distance">거리순</option>
              <option value="review">리뷰순</option>
            </select>
          </div>
        </div>
      </div>

      {error ? (
        <div className="rounded-lg bg-red-50 p-4 text-red-600">
          검색 중 오류가 발생했습니다. 다시 시도해주세요.
        </div>
      ) : (
        <>
          {!isLoading && data && (
            <p className="text-sm text-gray-600">
              총 <span className="font-semibold">{data.pageInfo.totalElements}</span>개의 맛집을 찾았습니다
            </p>
          )}

          <RestaurantList
            restaurants={data?.restaurants || []}
            isLoading={isLoading}
            emptyMessage={
              q
                ? `"${q}"에 대한 검색 결과가 없습니다.`
                : '조건에 맞는 맛집이 없습니다.'
            }
          />

          {data && data.pageInfo.totalPages > 1 && (
            <div className="flex justify-center gap-2 pt-4">
              <button
                onClick={() => updateParams('page', String(page - 1))}
                disabled={!data.pageInfo.hasPrevious}
                className="rounded-md border px-4 py-2 text-sm disabled:opacity-50"
              >
                이전
              </button>
              <span className="flex items-center px-4 text-sm">
                {page + 1} / {data.pageInfo.totalPages}
              </span>
              <button
                onClick={() => updateParams('page', String(page + 1))}
                disabled={!data.pageInfo.hasNext}
                className="rounded-md border px-4 py-2 text-sm disabled:opacity-50"
              >
                다음
              </button>
            </div>
          )}
        </>
      )}
    </div>
  )
}

export default function SearchPage() {
  return (
    <Suspense
      fallback={
        <div className="space-y-6">
          <div className="h-8 w-32 animate-pulse rounded bg-gray-200" />
          <div className="h-10 w-full max-w-xl animate-pulse rounded bg-gray-200" />
          <div className="flex gap-2">
            {[...Array(5)].map((_, i) => (
              <div
                key={i}
                className="h-9 w-16 animate-pulse rounded-full bg-gray-200"
              />
            ))}
          </div>
        </div>
      }
    >
      <SearchPageContent />
    </Suspense>
  )
}
