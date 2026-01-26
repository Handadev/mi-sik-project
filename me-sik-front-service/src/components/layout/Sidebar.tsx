'use client'

import * as React from 'react'
import { useRouter, usePathname, useSearchParams } from 'next/navigation'
import { cn } from '@/lib/utils'
import { Label } from '@/components/ui/label'

export interface SidebarProps {
  className?: string
  collapsed?: boolean
}

const CATEGORIES = [
  { value: '', label: '전체' },
  { value: 'korean', label: '한식' },
  { value: 'chinese', label: '중식' },
  { value: 'japanese', label: '일식' },
  { value: 'western', label: '양식' },
  { value: 'cafe', label: '카페' },
] as const

const SORT_OPTIONS = [
  { value: 'distance', label: '거리순' },
  { value: 'rating', label: '평점순' },
  { value: 'review', label: '리뷰순' },
] as const

const FILTERS = [
  { value: 'open', label: '영업중' },
  { value: 'parking', label: '주차가능' },
] as const

export function Sidebar({ className, collapsed = false }: SidebarProps) {
  const router = useRouter()
  const pathname = usePathname()
  const searchParams = useSearchParams()

  const currentCategory = searchParams.get('category') || ''
  const currentSort = searchParams.get('sort') || 'distance'
  const currentFilters = searchParams.getAll('filter')

  const updateParams = (key: string, value: string | null) => {
    const params = new URLSearchParams(searchParams.toString())
    if (value) {
      params.set(key, value)
    } else {
      params.delete(key)
    }
    router.push(`${pathname}?${params.toString()}`)
  }

  const toggleFilter = (filter: string) => {
    const params = new URLSearchParams(searchParams.toString())
    const filters = params.getAll('filter')

    if (filters.includes(filter)) {
      params.delete('filter')
      filters.filter((f) => f !== filter).forEach((f) => params.append('filter', f))
    } else {
      params.append('filter', filter)
    }
    router.push(`${pathname}?${params.toString()}`)
  }

  if (collapsed) {
    return (
      <aside
        role="complementary"
        className={cn(
          'w-16 shrink-0 border-r bg-muted/30 h-[calc(100vh-3.5rem)] sticky top-14',
          className
        )}
        aria-label="사이드바 (축소됨)"
      />
    )
  }

  return (
    <aside
      role="complementary"
      className={cn(
        'w-64 shrink-0 border-r bg-muted/30 h-[calc(100vh-3.5rem)] sticky top-14 overflow-y-auto',
        className
      )}
      aria-label="필터 사이드바"
    >
      <div className="p-4 space-y-6">
        {/* Category Filter */}
        <section>
          <h3 className="font-semibold text-sm mb-3" id="category-heading">
            카테고리
          </h3>
          <div
            className="space-y-2"
            role="radiogroup"
            aria-labelledby="category-heading"
          >
            {CATEGORIES.map((category) => (
              <div key={category.value} className="flex items-center gap-2">
                <input
                  type="radio"
                  id={`category-${category.value || 'all'}`}
                  name="category"
                  value={category.value}
                  checked={currentCategory === category.value}
                  onChange={() =>
                    updateParams('category', category.value || null)
                  }
                  className="h-4 w-4 border-gray-300 text-primary focus:ring-primary"
                />
                <Label htmlFor={`category-${category.value || 'all'}`}>
                  {category.label}
                </Label>
              </div>
            ))}
          </div>
        </section>

        {/* Sort Options */}
        <section>
          <h3 className="font-semibold text-sm mb-3" id="sort-heading">
            정렬
          </h3>
          <div
            className="space-y-2"
            role="radiogroup"
            aria-labelledby="sort-heading"
          >
            {SORT_OPTIONS.map((sort) => (
              <div key={sort.value} className="flex items-center gap-2">
                <input
                  type="radio"
                  id={`sort-${sort.value}`}
                  name="sort"
                  value={sort.value}
                  checked={currentSort === sort.value}
                  onChange={() => updateParams('sort', sort.value)}
                  className="h-4 w-4 border-gray-300 text-primary focus:ring-primary"
                />
                <Label htmlFor={`sort-${sort.value}`}>{sort.label}</Label>
              </div>
            ))}
          </div>
        </section>

        {/* Additional Filters */}
        <section>
          <h3 className="font-semibold text-sm mb-3" id="filter-heading">
            필터
          </h3>
          <div className="space-y-2" aria-labelledby="filter-heading">
            {FILTERS.map((filter) => (
              <div key={filter.value} className="flex items-center gap-2">
                <input
                  type="checkbox"
                  id={`filter-${filter.value}`}
                  checked={currentFilters.includes(filter.value)}
                  onChange={() => toggleFilter(filter.value)}
                  className="h-4 w-4 rounded border-gray-300 text-primary focus:ring-primary"
                />
                <Label htmlFor={`filter-${filter.value}`}>{filter.label}</Label>
              </div>
            ))}
          </div>
        </section>
      </div>
    </aside>
  )
}
