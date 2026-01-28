'use client'

import * as React from 'react'
import { AdminHeader } from './AdminHeader'
import { AdminSidebar } from './AdminSidebar'
import { cn } from '@/lib/utils'
import type { Admin } from '@/types/auth'

export interface AdminLayoutProps {
  children: React.ReactNode
  className?: string
  admin?: Admin | null
  onLogout?: () => void
}

export function AdminLayout({
  children,
  className,
  admin,
  onLogout,
}: AdminLayoutProps) {
  return (
    <div className={cn('min-h-screen bg-background', className)}>
      {/* Skip Link for Accessibility */}
      <a
        href="#main-content"
        className="sr-only focus:not-sr-only focus:absolute focus:top-4 focus:left-4 focus:z-[100] focus:bg-background focus:px-4 focus:py-2 focus:rounded-md focus:ring-2 focus:ring-primary"
      >
        메인 콘텐츠로 건너뛰기
      </a>

      {/* Header */}
      <AdminHeader
        className="sticky top-0"
        admin={admin}
        onLogout={onLogout}
      />

      {/* Body */}
      <div className="flex">
        {/* Sidebar */}
        <AdminSidebar />

        {/* Main Content */}
        <main
          id="main-content"
          role="main"
          className="flex-1 min-h-[calc(100vh-3.5rem)] p-6"
        >
          {children}
        </main>
      </div>
    </div>
  )
}
