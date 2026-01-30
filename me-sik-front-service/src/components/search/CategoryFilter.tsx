'use client'

import { useMainCategories } from '@/lib/hooks/useRestaurants'

interface CategoryFilterProps {
  selectedCategory?: string
  onCategoryChange?: (category: string) => void
  showCount?: boolean
  className?: string
}

export default function CategoryFilter({
  selectedCategory = '',
  onCategoryChange,
  showCount = false,
  className = '',
}: CategoryFilterProps) {
  const { data: mainCategories, isLoading } = useMainCategories()

  const handleCategoryClick = (categoryCode: string) => {
    if (onCategoryChange) {
      onCategoryChange(categoryCode)
    }
  }

  if (isLoading) {
    return (
      <div
        data-testid="category-skeleton"
        className={`flex gap-2 overflow-x-auto ${className}`}
        role="tablist"
        aria-label="카테고리 필터"
      >
        {[...Array(10)].map((_, i) => (
          <div
            key={i}
            className="h-9 w-16 animate-pulse rounded-full bg-gray-200"
          />
        ))}
      </div>
    )
  }

  const allCategories = [
    { code: '', label: '전체', count: 0 },
    ...(mainCategories || []),
  ]

  return (
    <div
      className={`flex gap-2 overflow-x-auto pb-2 ${className}`}
      role="tablist"
      aria-label="카테고리 필터"
    >
      {allCategories.map((category) => {
        const isSelected = selectedCategory === category.code

        return (
          <button
            key={category.code || 'all'}
            role="tab"
            aria-selected={isSelected}
            onClick={() => handleCategoryClick(category.code)}
            className={`flex shrink-0 items-center gap-1 rounded-full px-4 py-2 text-sm font-medium transition-colors ${
              isSelected
                ? 'bg-primary text-white'
                : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
            }`}
          >
            <span>{category.label}</span>
            {showCount && category.code !== '' && category.count > 0 && (
              <span
                className={`text-xs ${isSelected ? 'text-white/80' : 'text-gray-500'}`}
              >
                ({category.count})
              </span>
            )}
          </button>
        )
      })}
    </div>
  )
}
