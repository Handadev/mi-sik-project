'use client'

import Link from 'next/link'
import { usePathname } from 'next/navigation'
import {
  LayoutDashboard,
  Users,
  Store,
  MessageSquare,
  Flag,
  BarChart2,
} from 'lucide-react'
import { cn } from '@/lib/utils'

export interface AdminSidebarProps {
  className?: string
  // For testing - allows overriding pathname
  pathname?: string
}

const MENU_ITEMS = [
  {
    href: '/',
    label: '대시보드',
    icon: LayoutDashboard,
  },
  {
    href: '/ai-stats',
    label: 'AI 통계',
    icon: BarChart2,
  },
  {
    href: '/users',
    label: '사용자 관리',
    icon: Users,
  },
  {
    href: '/restaurants',
    label: '레스토랑 관리',
    icon: Store,
  },
  {
    href: '/reviews',
    label: '리뷰 관리',
    icon: MessageSquare,
  },
  {
    href: '/reports',
    label: '신고 처리',
    icon: Flag,
  },
] as const

export function AdminSidebar({ className, pathname: propPathname }: AdminSidebarProps) {
  const routerPathname = usePathname()
  const pathname = propPathname ?? routerPathname

  const isActive = (href: string) => {
    if (href === '/') {
      return pathname === '/'
    }
    return pathname.startsWith(href)
  }

  return (
    <aside
      role="complementary"
      className={cn(
        'w-64 shrink-0 border-r bg-muted/30 h-[calc(100vh-3.5rem)] sticky top-14',
        className
      )}
    >
      <nav aria-label="관리자 메뉴" className="p-4">
        <ul className="space-y-1">
          {MENU_ITEMS.map((item) => {
            const Icon = item.icon
            const active = isActive(item.href)

            return (
              <li key={item.href}>
                <Link
                  href={item.href}
                  aria-current={active ? 'page' : undefined}
                  className={cn(
                    'flex items-center gap-3 px-3 py-2 rounded-md text-sm font-medium transition-colors',
                    active
                      ? 'bg-primary text-primary-foreground'
                      : 'text-muted-foreground hover:bg-muted hover:text-foreground'
                  )}
                >
                  <Icon className="h-4 w-4" aria-hidden="true" />
                  {item.label}
                </Link>
              </li>
            )
          })}
        </ul>
      </nav>
    </aside>
  )
}
