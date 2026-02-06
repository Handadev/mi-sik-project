'use client'

import { useState } from 'react'
import { useRouter } from 'next/navigation'
import { LogOut, Shield, Loader2 } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Avatar, AvatarFallback } from '@/components/ui/avatar'
import { cn } from '@/lib/utils'
import { useAuthStore } from '@/lib/stores/authStore'
import { logout as logoutApi } from '@/lib/api/auth'
import type { Admin } from '@/types/auth'

export interface AdminHeaderProps {
  className?: string
  // For testing - allows overriding store values
  admin?: Admin | null
  accessToken?: string | null
  onLogout?: () => void
  // For testing - allows mocking API call
  logoutApiCall?: (accessToken: string) => Promise<void>
}

export function AdminHeader({ className, admin: propAdmin, accessToken: propAccessToken, onLogout, logoutApiCall }: AdminHeaderProps) {
  const router = useRouter()
  const store = useAuthStore()
  const [isLoggingOut, setIsLoggingOut] = useState(false)

  const admin = propAdmin ?? store.admin
  const accessToken = propAccessToken ?? store.accessToken
  const logout = onLogout ?? store.logout
  const callLogoutApi = logoutApiCall ?? logoutApi

  const handleLogout = async () => {
    if (isLoggingOut) return

    setIsLoggingOut(true)

    try {
      if (accessToken) {
        await callLogoutApi(accessToken)
      }
    } catch (error) {
      console.error('Logout API failed:', error)
    } finally {
      logout()
      router.push('/login')
    }
  }

  const getInitials = (name: string) => {
    return name
      .split(' ')
      .map((n) => n[0])
      .join('')
      .toUpperCase()
      .slice(0, 2)
  }

  return (
    <header
      role="banner"
      className={cn(
        'h-14 border-b bg-background px-4 flex items-center justify-between z-50',
        className
      )}
    >
      {/* Logo */}
      <div className="flex items-center gap-2">
        <Shield className="h-6 w-6 text-primary" aria-hidden="true" />
        <span className="font-semibold text-lg">Admin Dashboard</span>
      </div>

      {/* User Info & Actions */}
      {admin && (
        <div className="flex items-center gap-4">
          <div className="flex items-center gap-2">
            <Avatar className="h-8 w-8">
              <AvatarFallback className="text-xs">
                {getInitials(admin.name)}
              </AvatarFallback>
            </Avatar>
            <span className="text-sm font-medium hidden sm:block">
              {admin.name}
            </span>
          </div>
          <Button
            variant="ghost"
            size="sm"
            onClick={handleLogout}
            disabled={isLoggingOut}
            aria-label="로그아웃"
            aria-busy={isLoggingOut}
          >
            {isLoggingOut ? (
              <Loader2 className="h-4 w-4 mr-2 animate-spin" aria-hidden="true" />
            ) : (
              <LogOut className="h-4 w-4 mr-2" aria-hidden="true" />
            )}
            {isLoggingOut ? '로그아웃 중...' : '로그아웃'}
          </Button>
        </div>
      )}
    </header>
  )
}
