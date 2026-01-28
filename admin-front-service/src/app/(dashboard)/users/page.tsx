'use client'

import * as React from 'react'
import { useAuthStore } from '@/lib/stores/authStore'
import { getUsers, getUserById, updateUserStatus } from '@/lib/api/users'
import { UserTable } from '@/components/users/UserTable'
import { UserDetailModal } from '@/components/users/UserDetailModal'
import { UserStatusChangeDialog } from '@/components/users/UserStatusChangeDialog'
import type { User, UserDetail, UserStatus, PageInfo } from '@/types/user'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { RefreshCw, Search } from 'lucide-react'
import { toast } from 'sonner'

export default function UsersPage() {
  const { accessToken } = useAuthStore()

  const [users, setUsers] = React.useState<User[]>([])
  const [pageInfo, setPageInfo] = React.useState<PageInfo | null>(null)
  const [isLoading, setIsLoading] = React.useState(true)
  const [error, setError] = React.useState<string | null>(null)

  const [searchKeyword, setSearchKeyword] = React.useState('')
  const [statusFilter, setStatusFilter] = React.useState<string>('')
  const [currentPage, setCurrentPage] = React.useState(0)

  const [selectedUser, setSelectedUser] = React.useState<UserDetail | null>(null)
  const [isDetailOpen, setIsDetailOpen] = React.useState(false)
  const [statusChangeUser, setStatusChangeUser] = React.useState<User | null>(null)
  const [isStatusChangeOpen, setIsStatusChangeOpen] = React.useState(false)

  const fetchUsers = React.useCallback(async () => {
    if (!accessToken) return

    setIsLoading(true)
    setError(null)

    try {
      const response = await getUsers(
        {
          page: currentPage,
          size: 20,
          status: statusFilter || undefined,
          search: searchKeyword || undefined,
        },
        accessToken
      )

      if (response.success && response.data) {
        setUsers(response.data.users)
        setPageInfo(response.data.pageInfo)
      } else {
        setError(response.message || '사용자 목록을 불러오는데 실패했습니다')
      }
    } catch (err) {
      setError('사용자 목록을 불러오는데 실패했습니다')
    } finally {
      setIsLoading(false)
    }
  }, [accessToken, currentPage, statusFilter, searchKeyword])

  React.useEffect(() => {
    fetchUsers()
  }, [fetchUsers])

  const handleRowClick = async (user: User) => {
    if (!accessToken) return

    try {
      const response = await getUserById(user.id, accessToken)
      if (response.success && response.data) {
        setSelectedUser(response.data)
        setIsDetailOpen(true)
      } else {
        toast.error(response.message || '사용자 정보를 불러오는데 실패했습니다')
      }
    } catch (err) {
      toast.error('사용자 정보를 불러오는데 실패했습니다')
    }
  }

  const handleStatusChangeClick = (user: User) => {
    setStatusChangeUser(user)
    setIsStatusChangeOpen(true)
  }

  const handleStatusChange = async (userId: number, status: UserStatus, reason?: string) => {
    if (!accessToken) return

    try {
      const response = await updateUserStatus(userId, { status, reason }, accessToken)
      if (response.success) {
        toast.success('사용자 상태가 변경되었습니다')
        fetchUsers()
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
    fetchUsers()
  }

  return (
    <main className="flex-1 space-y-6 p-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">사용자 관리</h1>
        <Button onClick={fetchUsers} variant="outline" size="sm">
          <RefreshCw className="mr-2 h-4 w-4" />
          새로고침
        </Button>
      </div>

      <div className="flex flex-col gap-4 sm:flex-row sm:items-center">
        <form onSubmit={handleSearch} className="flex flex-1 gap-2">
          <Input
            type="text"
            placeholder="이메일 또는 닉네임으로 검색..."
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
          <option value="SUSPENDED">정지</option>
        </select>
      </div>

      {error && (
        <div className="flex flex-col items-center justify-center py-12 text-center">
          <p className="text-muted-foreground mb-4">{error}</p>
          <Button onClick={fetchUsers} variant="outline">
            <RefreshCw className="mr-2 h-4 w-4" />
            다시 시도
          </Button>
        </div>
      )}

      {!error && (
        <div className="rounded-lg border bg-card">
          <UserTable
            users={users}
            isLoading={isLoading}
            onRowClick={handleRowClick}
            onStatusChange={handleStatusChangeClick}
          />

          {pageInfo && pageInfo.totalPages > 1 && (
            <div className="flex items-center justify-between px-4 py-3 border-t">
              <p className="text-sm text-muted-foreground">
                총 {pageInfo.totalElements}명 중 {currentPage * 20 + 1}-
                {Math.min((currentPage + 1) * 20, pageInfo.totalElements)}명 표시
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

      <UserDetailModal
        user={selectedUser}
        isOpen={isDetailOpen}
        onClose={() => {
          setIsDetailOpen(false)
          setSelectedUser(null)
        }}
        onStatusChange={(user) => {
          setIsDetailOpen(false)
          setStatusChangeUser(user)
          setIsStatusChangeOpen(true)
        }}
      />

      <UserStatusChangeDialog
        user={statusChangeUser}
        isOpen={isStatusChangeOpen}
        onClose={() => {
          setIsStatusChangeOpen(false)
          setStatusChangeUser(null)
        }}
        onConfirm={handleStatusChange}
      />
    </main>
  )
}
