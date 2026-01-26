'use client'

import Link from 'next/link'
import { usePathname } from 'next/navigation'
import { Home, Search, Heart, User } from 'lucide-react'
import { cn } from '@/lib/utils'

interface NavItem {
  href: string
  label: string
  icon: React.ComponentType<{ className?: string }>
  matchPaths: string[]
}

const navItems: NavItem[] = [
  {
    href: '/',
    label: '홈',
    icon: Home,
    matchPaths: ['/'],
  },
  {
    href: '/search',
    label: '검색',
    icon: Search,
    matchPaths: ['/search'],
  },
  {
    href: '/mypage/favorites',
    label: '찜',
    icon: Heart,
    matchPaths: ['/mypage/favorites'],
  },
  {
    href: '/mypage',
    label: 'MY',
    icon: User,
    matchPaths: ['/mypage'],
  },
]

export function MobileNav() {
  const pathname = usePathname()

  const isActive = (item: NavItem) => {
    // 정확한 경로 매칭 (찜은 /mypage/favorites만, MY는 /mypage만)
    if (item.href === '/mypage/favorites') {
      return pathname === '/mypage/favorites'
    }
    if (item.href === '/mypage') {
      return pathname === '/mypage' || (pathname.startsWith('/mypage') && pathname !== '/mypage/favorites')
    }
    return item.matchPaths.some((path) => pathname === path)
  }

  return (
    <nav
      className="fixed bottom-0 left-0 right-0 z-50 border-t bg-background md:hidden"
      aria-label="하단 네비게이션"
    >
      <ul className="flex h-16 items-center justify-around">
        {navItems.map((item) => {
          const Icon = item.icon
          const active = isActive(item)

          return (
            <li key={item.href}>
              <Link
                href={item.href}
                className={cn(
                  'flex flex-col items-center gap-1 px-4 py-2 text-xs transition-colors',
                  active
                    ? 'text-primary'
                    : 'text-muted-foreground hover:text-foreground'
                )}
                aria-current={active ? 'page' : undefined}
              >
                <Icon
                  className={cn(
                    'h-5 w-5',
                    active && 'fill-primary/20'
                  )}
                  aria-hidden="true"
                />
                <span>{item.label}</span>
              </Link>
            </li>
          )
        })}
      </ul>
    </nav>
  )
}
