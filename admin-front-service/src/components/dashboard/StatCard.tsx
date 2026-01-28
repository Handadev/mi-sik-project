import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Users, Store, MessageSquare, Flag, LucideIcon } from 'lucide-react'
import { cn } from '@/lib/utils'

export type StatIconType = 'users' | 'store' | 'message-square' | 'flag'

interface StatCardProps {
  title: string
  value: number
  icon?: StatIconType
  change?: number
  isLoading?: boolean
}

const iconMap: Record<StatIconType, LucideIcon> = {
  users: Users,
  store: Store,
  'message-square': MessageSquare,
  flag: Flag,
}

function formatNumber(value: number): string {
  return value.toLocaleString('ko-KR')
}

export function StatCard({ title, value, icon, change, isLoading }: StatCardProps) {
  if (isLoading) {
    return (
      <Card data-testid="stat-card-skeleton">
        <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
          <div className="h-4 w-24 bg-muted animate-pulse rounded" />
          <div className="h-4 w-4 bg-muted animate-pulse rounded" />
        </CardHeader>
        <CardContent>
          <div className="h-8 w-32 bg-muted animate-pulse rounded mb-1" />
          <div className="h-3 w-16 bg-muted animate-pulse rounded" />
        </CardContent>
      </Card>
    )
  }

  const IconComponent = icon ? iconMap[icon] : null
  const showChange = change !== undefined && change !== 0

  const getChangeLabel = (changeValue: number): string => {
    const absValue = Math.abs(changeValue)
    return changeValue > 0
      ? `전월 대비 ${absValue}% 증가`
      : `전월 대비 ${absValue}% 감소`
  }

  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="text-sm font-medium">
          <h3>{title}</h3>
        </CardTitle>
        {IconComponent && (
          <IconComponent
            className="h-4 w-4 text-muted-foreground"
            data-testid={`stat-icon-${icon}`}
            aria-hidden="true"
          />
        )}
      </CardHeader>
      <CardContent>
        <div className="text-2xl font-bold">{formatNumber(value)}</div>
        {showChange && (
          <p
            className={cn(
              'text-xs',
              change > 0 ? 'text-green-600' : 'text-red-600'
            )}
            aria-label={getChangeLabel(change)}
          >
            {change > 0 ? '+' : ''}{change}%
          </p>
        )}
      </CardContent>
    </Card>
  )
}
