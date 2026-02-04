import { MapPin } from 'lucide-react'
import { cn } from '@/lib/utils'

export interface EmptyStateProps {
  message?: string
  subMessage?: string
  icon?: React.ReactNode
  className?: string
}

export function EmptyState({
  message = '이 지역에는 등록된 맛집이 없어요',
  subMessage = '다른 지역을 탐색해 보세요',
  icon,
  className,
}: EmptyStateProps) {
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
        data-testid="empty-state-icon"
        className="mb-4 text-muted-foreground"
      >
        {icon ?? <MapPin className="h-12 w-12" />}
      </div>
      <p className="text-lg font-medium text-foreground">{message}</p>
      <p className="mt-1 text-sm text-muted-foreground">{subMessage}</p>
    </div>
  )
}
