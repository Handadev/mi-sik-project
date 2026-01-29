'use client'

import * as React from 'react'
import { Suspense } from 'react'
import { Header } from './Header'
import { Sidebar } from './Sidebar'
import { cn } from '@/lib/utils'

export interface MainLayoutProps {
  children: React.ReactNode
  showSidebar?: boolean
  className?: string
}

function SidebarSkeleton({ collapsed }: { collapsed: boolean }) {
  return (
    <aside
      role="complementary"
      className={cn(
        'shrink-0 border-r bg-muted/30 h-[calc(100vh-3.5rem)] sticky top-14 animate-pulse',
        collapsed ? 'w-16' : 'w-64'
      )}
      aria-label="사이드바 로딩 중"
    />
  )
}

export function MainLayout({
  children,
  showSidebar = true,
  className,
}: MainLayoutProps) {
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
      <Header className="sticky top-0" />

      {/* Body */}
      <div className="flex">
        {/* Sidebar - Desktop: visible, Tablet: collapsed, Mobile: hidden */}
        {showSidebar && (
          <>
            {/* Desktop Sidebar */}
            <div className="hidden lg:block">
              <Suspense fallback={<SidebarSkeleton collapsed={false} />}>
                <Sidebar collapsed={false} />
              </Suspense>
            </div>
            {/* Tablet Sidebar (collapsed) */}
            <div className="hidden md:block lg:hidden">
              <Suspense fallback={<SidebarSkeleton collapsed={true} />}>
                <Sidebar collapsed={true} />
              </Suspense>
            </div>
          </>
        )}

        {/* Main Content */}
        <main
          id="main-content"
          role="main"
          className="flex-1 h-[calc(100vh-3.5rem)] overflow-hidden"
        >
          {children}
        </main>
      </div>
    </div>
  )
}
