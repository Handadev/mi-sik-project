import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { cn } from '@/lib/utils'

export type ServiceStatusType = 'healthy' | 'degraded' | 'unhealthy'

export interface ServiceStatus {
  name: string
  status: ServiceStatusType
  latency: number | null
  lastChecked: string
}

interface ServiceStatusCardProps {
  services: ServiceStatus[]
  isLoading?: boolean
}

const statusConfig: Record<
  ServiceStatusType,
  { label: string; bgClass: string; textClass: string }
> = {
  healthy: {
    label: '정상',
    bgClass: 'bg-green-100',
    textClass: 'text-green-700',
  },
  degraded: {
    label: '지연',
    bgClass: 'bg-yellow-100',
    textClass: 'text-yellow-700',
  },
  unhealthy: {
    label: '오류',
    bgClass: 'bg-red-100',
    textClass: 'text-red-700',
  },
}

function formatLastChecked(timestamp: string): string {
  const date = new Date(timestamp)
  return date.toLocaleTimeString('ko-KR', {
    hour: '2-digit',
    minute: '2-digit',
  })
}

function ServiceStatusSkeleton() {
  return (
    <div data-testid="service-status-skeleton" className="space-y-3">
      {Array.from({ length: 4 }).map((_, i) => (
        <div key={i} className="flex items-center justify-between">
          <div className="h-4 w-32 bg-muted animate-pulse rounded" />
          <div className="flex items-center gap-4">
            <div className="h-5 w-12 bg-muted animate-pulse rounded-full" />
            <div className="h-4 w-12 bg-muted animate-pulse rounded" />
          </div>
        </div>
      ))}
    </div>
  )
}

export function ServiceStatusCard({
  services,
  isLoading = false,
}: ServiceStatusCardProps) {
  const lastCheckedTime = services.length > 0 ? services[0].lastChecked : null

  if (isLoading) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>
            <h2>서비스 상태</h2>
          </CardTitle>
        </CardHeader>
        <CardContent>
          <ServiceStatusSkeleton />
        </CardContent>
      </Card>
    )
  }

  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between space-y-0">
        <CardTitle>
          <h2>서비스 상태</h2>
        </CardTitle>
        {lastCheckedTime && (
          <span className="text-xs text-muted-foreground">
            마지막 확인: {formatLastChecked(lastCheckedTime)}
          </span>
        )}
      </CardHeader>
      <CardContent>
        {services.length === 0 ? (
          <p className="text-center text-muted-foreground py-8">
            등록된 서비스가 없습니다
          </p>
        ) : (
          <table className="w-full">
            <thead>
              <tr className="border-b">
                <th className="text-left py-2 text-sm font-medium text-muted-foreground">
                  서비스
                </th>
                <th className="text-center py-2 text-sm font-medium text-muted-foreground">
                  상태
                </th>
                <th className="text-right py-2 text-sm font-medium text-muted-foreground">
                  응답 시간
                </th>
              </tr>
            </thead>
            <tbody>
              {services.map((service) => {
                const config = statusConfig[service.status]
                const isSlowResponse =
                  service.latency !== null && service.latency >= 200

                return (
                  <tr key={service.name} className="border-b last:border-0">
                    <td className="py-3 text-sm font-medium">{service.name}</td>
                    <td className="py-3 text-center">
                      <span
                        className={cn(
                          'inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium',
                          config.bgClass,
                          config.textClass
                        )}
                        aria-label={`${service.name} 서비스 상태: ${config.label}`}
                      >
                        {config.label}
                      </span>
                    </td>
                    <td
                      className={cn(
                        'py-3 text-right text-sm',
                        isSlowResponse && 'text-yellow-600'
                      )}
                    >
                      {service.latency !== null ? `${service.latency}ms` : '-'}
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        )}
      </CardContent>
    </Card>
  )
}
