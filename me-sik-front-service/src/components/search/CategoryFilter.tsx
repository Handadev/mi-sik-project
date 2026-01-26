'use client'

import { useCategories } from '@/lib/hooks/useRestaurants'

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
  const { data: categories, isLoading } = useCategories()

  const handleCategoryClick = (category: string) => {
    if (onCategoryChange) {
      onCategoryChange(category)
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
        {[...Array(5)].map((_, i) => (
          <div
            key={i}
            className="h-9 w-16 animate-pulse rounded-full bg-gray-200"
          />
        ))}
      </div>
    )
  }

  const allCategories = [{ name: '전체', count: 0 }, ...(categories || [])]

  return (
    <div
      className={`flex gap-2 overflow-x-auto pb-2 ${className}`}
      role="tablist"
      aria-label="카테고리 필터"
    >
      {allCategories.map((category) => {
        const isSelected =
          category.name === '전체'
            ? selectedCategory === ''
            : selectedCategory === category.name

        return (
          <button
            key={category.name}
            role="tab"
            aria-selected={isSelected}
            onClick={() =>
              handleCategoryClick(category.name === '전체' ? '' : category.name)
            }
            className={`flex shrink-0 items-center gap-1 rounded-full px-4 py-2 text-sm font-medium transition-colors ${
              isSelected
                ? 'bg-primary text-white'
                : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
            }`}
          >
            <span>{category.name}</span>
            {showCount && category.name !== '전체' && category.count > 0 && (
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
