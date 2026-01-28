import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { UserPlus, MessageSquare, Flag, Store, LucideIcon } from 'lucide-react'

export type ActivityType = 'user_signup' | 'review_created' | 'report_submitted' | 'restaurant_added'

export interface Activity {
  id: string
  type: ActivityType
  message: string
  timestamp: string
  actor: string
}

interface RecentActivityListProps {
  activities: Activity[]
  isLoading?: boolean
  maxItems?: number
}

const iconMap: Record<ActivityType, LucideIcon> = {
  user_signup: UserPlus,
  review_created: MessageSquare,
  report_submitted: Flag,
  restaurant_added: Store,
}

const iconColorMap: Record<ActivityType, string> = {
  user_signup: 'bg-blue-100 text-blue-600',
  review_created: 'bg-green-100 text-green-600',
  report_submitted: 'bg-red-100 text-red-600',
  restaurant_added: 'bg-amber-100 text-amber-600',
}

function formatRelativeTime(timestamp: string): string {
  const date = new Date(timestamp)
  const now = new Date()
  const diff = now.getTime() - date.getTime()

  const seconds = Math.floor(diff / 1000)
  const minutes = Math.floor(seconds / 60)
  const hours = Math.floor(minutes / 60)
  const days = Math.floor(hours / 24)

  if (days > 0) return `${days}일 전`
  if (hours > 0) return `${hours}시간 전`
  if (minutes > 0) return `${minutes}분 전`
  return '방금 전'
}

function ActivitySkeleton() {
  return (
    <div data-testid="activity-list-skeleton" className="space-y-4">
      {Array.from({ length: 5 }).map((_, i) => (
        <div key={i} className="flex items-center gap-4">
          <div className="h-10 w-10 rounded-full bg-muted animate-pulse" />
          <div className="flex-1 space-y-2">
            <div className="h-4 w-3/4 bg-muted animate-pulse rounded" />
            <div className="h-3 w-1/4 bg-muted animate-pulse rounded" />
          </div>
        </div>
      ))}
    </div>
  )
}

export function RecentActivityList({
  activities,
  isLoading = false,
  maxItems = 5,
}: RecentActivityListProps) {
  if (isLoading) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>
            <h2>최근 활동</h2>
          </CardTitle>
        </CardHeader>
        <CardContent>
          <ActivitySkeleton />
        </CardContent>
      </Card>
    )
  }

  const displayActivities = activities.slice(0, maxItems)

  return (
    <Card>
      <CardHeader>
        <CardTitle>
          <h2>최근 활동</h2>
        </CardTitle>
      </CardHeader>
      <CardContent>
        {displayActivities.length === 0 ? (
          <p className="text-center text-muted-foreground py-8">
            최근 활동이 없습니다
          </p>
        ) : (
          <ul className="space-y-4" role="list">
            {displayActivities.map((activity) => {
              const IconComponent = iconMap[activity.type]
              const colorClass = iconColorMap[activity.type]

              return (
                <li
                  key={activity.id}
                  className="flex items-start gap-4"
                  role="listitem"
                >
                  <div
                    className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-full ${colorClass}`}
                    data-testid={`activity-icon-${activity.type}`}
                  >
                    <IconComponent className="h-5 w-5" aria-hidden="true" />
                  </div>
                  <div className="flex-1 min-w-0">
                    <p className="text-sm font-medium leading-none mb-1">
                      {activity.message}
                    </p>
                    <div className="flex items-center gap-2 text-xs text-muted-foreground">
                      <span>{activity.actor}</span>
                      <span>•</span>
                      <time
                        data-testid="activity-time"
                        dateTime={activity.timestamp}
                      >
                        {formatRelativeTime(activity.timestamp)}
                      </time>
                    </div>
                  </div>
                </li>
              )
            })}
          </ul>
        )}
      </CardContent>
    </Card>
  )
}
