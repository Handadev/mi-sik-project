'use client'

import { useEffect, useState } from 'react'
import { StatCard, StatIconType } from './StatCard'
import { RecentActivityList, Activity } from './RecentActivityList'
import { ServiceStatusCard, ServiceStatus } from './ServiceStatusCard'
import { Button } from '@/components/ui/button'
import { RefreshCw } from 'lucide-react'

interface DashboardStats {
  totalUsers: number
  totalRestaurants: number
  totalReviews: number
  pendingReports: number
  userChange: number
  restaurantChange: number
  reviewChange: number
  reportChange: number
}

interface DashboardData {
  stats: DashboardStats
  recentActivities: Activity[]
  serviceStatus: ServiceStatus[]
}

function DashboardSkeleton() {
  return (
    <div data-testid="dashboard-loading" className="space-y-6">
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        {Array.from({ length: 4 }).map((_, i) => (
          <StatCard key={i} title="" value={0} isLoading />
        ))}
      </div>
      <div className="grid gap-6 md:grid-cols-2">
        <RecentActivityList activities={[]} isLoading />
        <ServiceStatusCard services={[]} isLoading />
      </div>
    </div>
  )
}

export function DashboardContent() {
  const [data, setData] = useState<DashboardData | null>(null)
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const fetchData = async () => {
    setIsLoading(true)
    setError(null)

    try {
      const response = await fetch('/api/dashboard')
      if (!response.ok) {
        throw new Error('Failed to fetch dashboard data')
      }
      const dashboardData = await response.json()
      setData(dashboardData)
    } catch (err) {
      setError('데이터를 불러오는데 실패했습니다')
    } finally {
      setIsLoading(false)
    }
  }

  useEffect(() => {
    fetchData()
  }, [])

  const statCards: { title: string; valueKey: keyof DashboardStats; changeKey: keyof DashboardStats; icon: StatIconType }[] = [
    { title: '총 사용자', valueKey: 'totalUsers', changeKey: 'userChange', icon: 'users' },
    { title: '총 맛집', valueKey: 'totalRestaurants', changeKey: 'restaurantChange', icon: 'store' },
    { title: '총 리뷰', valueKey: 'totalReviews', changeKey: 'reviewChange', icon: 'message-square' },
    { title: '대기 중 신고', valueKey: 'pendingReports', changeKey: 'reportChange', icon: 'flag' },
  ]

  return (
    <main role="main" className="flex-1 space-y-6 p-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">대시보드</h1>
      </div>

      {isLoading && <DashboardSkeleton />}

      {error && (
        <div className="flex flex-col items-center justify-center py-12 text-center">
          <p className="text-muted-foreground mb-4">{error}</p>
          <Button onClick={fetchData} variant="outline">
            <RefreshCw className="mr-2 h-4 w-4" aria-hidden="true" />
            다시 시도
          </Button>
        </div>
      )}

      {!isLoading && !error && data && (
        <>
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
            {statCards.map((card) => (
              <StatCard
                key={card.title}
                title={card.title}
                value={data.stats[card.valueKey] as number}
                change={data.stats[card.changeKey] as number}
                icon={card.icon}
              />
            ))}
          </div>

          <div className="grid gap-6 md:grid-cols-2">
            <RecentActivityList activities={data.recentActivities} />
            <ServiceStatusCard services={data.serviceStatus} />
          </div>
        </>
      )}
    </main>
  )
}
