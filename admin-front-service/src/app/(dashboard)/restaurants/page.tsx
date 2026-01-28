'use client'

import * as React from 'react'
import { useAuthStore } from '@/lib/stores/authStore'
import { getRestaurants, getRestaurantById, updateRestaurantStatus } from '@/lib/api/restaurants'
import { RestaurantTable } from '@/components/restaurants/RestaurantTable'
import { RestaurantDetailModal } from '@/components/restaurants/RestaurantDetailModal'
import { RestaurantStatusChangeDialog } from '@/components/restaurants/RestaurantStatusChangeDialog'
import type { Restaurant, RestaurantDetail, RestaurantStatus, PageInfo } from '@/types/restaurant'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { RefreshCw, Search } from 'lucide-react'
import { toast } from 'sonner'

export default function RestaurantsPage() {
  const { accessToken } = useAuthStore()

  const [restaurants, setRestaurants] = React.useState<Restaurant[]>([])
  const [pageInfo, setPageInfo] = React.useState<PageInfo | null>(null)
  const [isLoading, setIsLoading] = React.useState(true)
  const [error, setError] = React.useState<string | null>(null)

  const [searchKeyword, setSearchKeyword] = React.useState('')
  const [statusFilter, setStatusFilter] = React.useState<string>('')
  const [categoryFilter, setCategoryFilter] = React.useState<string>('')
  const [currentPage, setCurrentPage] = React.useState(0)

  const [selectedRestaurant, setSelectedRestaurant] = React.useState<RestaurantDetail | null>(null)
  const [isDetailOpen, setIsDetailOpen] = React.useState(false)
  const [statusChangeRestaurant, setStatusChangeRestaurant] = React.useState<Restaurant | null>(null)
  const [isStatusChangeOpen, setIsStatusChangeOpen] = React.useState(false)

  const fetchRestaurants = React.useCallback(async () => {
    if (!accessToken) return

    setIsLoading(true)
    setError(null)

    try {
      const response = await getRestaurants(
        {
          page: currentPage,
          size: 20,
          status: statusFilter || undefined,
          search: searchKeyword || undefined,
          category: categoryFilter || undefined,
        },
        accessToken
      )

      if (response.success && response.data) {
        setRestaurants(response.data.restaurants)
        setPageInfo(response.data.pageInfo)
      } else {
        setError(response.message || '레스토랑 목록을 불러오는데 실패했습니다')
      }
    } catch (err) {
      setError('레스토랑 목록을 불러오는데 실패했습니다')
    } finally {
      setIsLoading(false)
    }
  }, [accessToken, currentPage, statusFilter, categoryFilter, searchKeyword])

  React.useEffect(() => {
    fetchRestaurants()
  }, [fetchRestaurants])

  const handleRowClick = async (restaurant: Restaurant) => {
    if (!accessToken) return

    try {
      const response = await getRestaurantById(restaurant.id, accessToken)
      if (response.success && response.data) {
        setSelectedRestaurant(response.data)
        setIsDetailOpen(true)
      } else {
        toast.error(response.message || '레스토랑 정보를 불러오는데 실패했습니다')
      }
    } catch (err) {
      toast.error('레스토랑 정보를 불러오는데 실패했습니다')
    }
  }

  const handleStatusChangeClick = (restaurant: Restaurant) => {
    setStatusChangeRestaurant(restaurant)
    setIsStatusChangeOpen(true)
  }

  const handleStatusChange = async (restaurantId: string, status: RestaurantStatus, reason?: string) => {
    if (!accessToken) return

    try {
      const response = await updateRestaurantStatus(restaurantId, { status, reason }, accessToken)
      if (response.success) {
        toast.success('레스토랑 상태가 변경되었습니다')
        fetchRestaurants()
      } else {
        toast.error(response.message || '상태 변경에 실패했습니다')
      }
    } catch (err) {
      toast.error('상태 변경에 실패했습니다')
    }
  }

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault()
    setCurrentPage(0)
    fetchRestaurants()
  }

  return (
    <main className="flex-1 space-y-6 p-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">레스토랑 관리</h1>
        <Button onClick={fetchRestaurants} variant="outline" size="sm">
          <RefreshCw className="mr-2 h-4 w-4" />
          새로고침
        </Button>
      </div>

      <div className="flex flex-col gap-4 sm:flex-row sm:items-center">
        <form onSubmit={handleSearch} className="flex flex-1 gap-2">
          <Input
            type="text"
            placeholder="레스토랑 이름으로 검색..."
            value={searchKeyword}
            onChange={(e) => setSearchKeyword(e.target.value)}
            className="max-w-sm"
          />
          <Button type="submit" variant="secondary">
            <Search className="mr-2 h-4 w-4" />
            검색
          </Button>
        </form>

        <select
          value={statusFilter}
          onChange={(e) => {
            setStatusFilter(e.target.value)
            setCurrentPage(0)
          }}
          className="px-3 py-2 border rounded-md bg-background"
        >
          <option value="">전체 상태</option>
          <option value="ACTIVE">활성</option>
          <option value="INACTIVE">비활성</option>
          <option value="PENDING">대기</option>
          <option value="REJECTED">거부</option>
        </select>

        <select
          value={categoryFilter}
          onChange={(e) => {
            setCategoryFilter(e.target.value)
            setCurrentPage(0)
          }}
          className="px-3 py-2 border rounded-md bg-background"
        >
          <option value="">전체 카테고리</option>
          <option value="한식">한식</option>
          <option value="중식">중식</option>
          <option value="일식">일식</option>
          <option value="양식">양식</option>
          <option value="카페">카페</option>
          <option value="분식">분식</option>
          <option value="치킨">치킨</option>
          <option value="피자">피자</option>
        </select>
      </div>

      {error && (
        <div className="flex flex-col items-center justify-center py-12 text-center">
          <p className="text-muted-foreground mb-4">{error}</p>
          <Button onClick={fetchRestaurants} variant="outline">
            <RefreshCw className="mr-2 h-4 w-4" />
            다시 시도
          </Button>
        </div>
      )}

      {!error && (
        <div className="rounded-lg border bg-card">
          <RestaurantTable
            restaurants={restaurants}
            isLoading={isLoading}
            onRowClick={handleRowClick}
            onStatusChange={handleStatusChangeClick}
          />

          {pageInfo && pageInfo.totalPages > 1 && (
            <div className="flex items-center justify-between px-4 py-3 border-t">
              <p className="text-sm text-muted-foreground">
                총 {pageInfo.totalElements}개 중 {currentPage * 20 + 1}-
                {Math.min((currentPage + 1) * 20, pageInfo.totalElements)}개 표시
              </p>
              <div className="flex gap-2">
                <Button
                  variant="outline"
                  size="sm"
                  disabled={!pageInfo.hasPrevious}
                  onClick={() => setCurrentPage((p) => p - 1)}
                >
                  이전
                </Button>
                <span className="flex items-center px-3 text-sm">
                  {currentPage + 1} / {pageInfo.totalPages}
                </span>
                <Button
                  variant="outline"
                  size="sm"
                  disabled={!pageInfo.hasNext}
                  onClick={() => setCurrentPage((p) => p + 1)}
                >
                  다음
                </Button>
              </div>
            </div>
          )}
        </div>
      )}

      <RestaurantDetailModal
        restaurant={selectedRestaurant}
        isOpen={isDetailOpen}
        onClose={() => {
          setIsDetailOpen(false)
          setSelectedRestaurant(null)
        }}
        onStatusChange={(restaurant) => {
          setIsDetailOpen(false)
          setStatusChangeRestaurant(restaurant)
          setIsStatusChangeOpen(true)
        }}
      />

      <RestaurantStatusChangeDialog
        restaurant={statusChangeRestaurant}
        isOpen={isStatusChangeOpen}
        onClose={() => {
          setIsStatusChangeOpen(false)
          setStatusChangeRestaurant(null)
        }}
        onConfirm={handleStatusChange}
      />
    </main>
  )
}
