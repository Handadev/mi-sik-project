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
    if (status !== 'authenticated') {
      router.push('/login')
    }
  }, [status, router])

  const handleLogout = () => {
    logout()
    router.push('/login')
  }

  if (status !== 'authenticated') {
    return null
  }

  return (
    <AdminLayout admin={admin} onLogout={handleLogout}>
      {children}
    </AdminLayout>
  )
}
