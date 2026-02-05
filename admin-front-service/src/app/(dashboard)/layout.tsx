'use client'

import * as React from 'react'
import { useEffect } from 'react'
import { useRouter } from 'next/navigation'
import { AdminLayout } from '@/components/layout/AdminLayout'
import { useAuthStore } from '@/lib/stores/authStore'

export default function DashboardLayout({
  children,
}: {
  children: React.ReactNode
}) {
  const router = useRouter()
  const { admin, status, logout } = useAuthStore()

  useEffect(() => {
    // hydration 완료 후 unauthenticated 상태면 로그인 페이지로 리디렉션
    if (status === 'unauthenticated') {
      router.push('/login')
    }
  }, [status, router])

  const handleLogout = () => {
    logout()
    router.push('/login')
  }

  // authenticated가 아닌 모든 상태에서는 로딩 또는 리디렉션 처리
  // 상태: idle(hydration 중), loading, otp_required, email_verification_required, otp_setup_required, unauthenticated
  if (status !== 'authenticated') {
    // unauthenticated 상태면 리디렉션 중이므로 아무것도 렌더링하지 않음
    if (status === 'unauthenticated') {
      return null
    }
    // 그 외 상태(idle, loading 등)는 로딩 스피너 표시
    return (
      <div className="flex h-screen items-center justify-center">
        <div className="flex flex-col items-center gap-4">
          <div className="h-8 w-8 animate-spin rounded-full border-4 border-primary border-t-transparent" />
          <p className="text-sm text-muted-foreground">로딩 중...</p>
        </div>
      </div>
    )
  }

  return (
    <AdminLayout admin={admin} onLogout={handleLogout}>
      {children}
    </AdminLayout>
  )
}
