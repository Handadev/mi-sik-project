'use client'

import * as React from 'react'
import { Header } from './Header'
import { cn } from '@/lib/utils'

export interface MainLayoutProps {
  children: React.ReactNode
  className?: string
}

export function MainLayout({
  children,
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

      {/* Main Content */}
      <main
        id="main-content"
        role="main"
        className="h-[calc(100vh-3.5rem)] overflow-hidden"
      >
        {children}
      </main>
    </div>
  )
}
