import { SearchX } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { cn } from '@/lib/utils'

export interface FilterEmptyStateProps {
  message?: string
  onReset?: () => void
  className?: string
}

export function FilterEmptyState({
  message = '조건에 맞는 맛집이 없어요',
  onReset,
  className,
}: FilterEmptyStateProps) {
  return (
    <div
      role="status"
      aria-live="polite"
      className={cn(
        'flex flex-col items-center justify-center py-12 text-center',
        className
      )}
    >
      <div
        data-testid="filter-empty-state-icon"
        className="mb-4 text-muted-foreground"
      >
        <SearchX className="h-12 w-12" />
      </div>
      <p className="text-lg font-medium text-foreground">{message}</p>
      {onReset && (
        <Button
          variant="outline"
          onClick={onReset}
          className="mt-4"
        >
          필터 초기화
        </Button>
      )}
    </div>
  )
}
