'use client'

import * as React from 'react'
import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { useSession, signOut } from 'next-auth/react'
import { Search, Heart, User, LogOut } from 'lucide-react'
import { Input } from '@/components/ui/input'
import { Button } from '@/components/ui/button'
import { cn } from '@/lib/utils'

export interface HeaderProps {
  className?: string
}

export function Header({ className }: HeaderProps) {
  const router = useRouter()
  const { data: session, status } = useSession()
  const [searchQuery, setSearchQuery] = React.useState('')

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault()
    if (searchQuery.trim()) {
      router.push(`/search?q=${searchQuery.trim()}`)
    }
  }

  const handleSignOut = async () => {
    await signOut({ callbackUrl: '/' })
  }

  return (
    <header
      role="banner"
      className={cn(
        'sticky top-0 z-50 w-full border-b bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60',
        className
      )}
    >
      <div className="flex h-14 items-center px-4 lg:px-6">
        {/* Logo */}
        <Link
          href="/"
          className="flex items-center gap-2 font-bold text-lg mr-6"
          aria-label="미식 홈"
        >
          <span className="text-xl" aria-hidden="true">
            🍜
          </span>
          <span>미식</span>
        </Link>

        {/* Search */}
        <form onSubmit={handleSearch} className="flex-1 max-w-xl">
          <div className="relative">
            <label htmlFor="header-search" className="sr-only">
              맛집 검색
            </label>
            <Search
              className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground"
              aria-hidden="true"
            />
            <Input
              id="header-search"
              type="search"
              role="searchbox"
              placeholder="맛집 검색..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="pl-9 w-full"
            />
          </div>
        </form>

        {/* Nav */}
        <nav className="ml-auto flex items-center gap-2">
          {status === 'authenticated' && session?.user ? (
            <>
              <Button variant="ghost" size="sm" asChild>
                <Link href="/favorites" aria-label="즐겨찾기">
                  <Heart className="h-4 w-4 mr-1 md:mr-2" aria-hidden="true" />
                  <span className="hidden md:inline">즐겨찾기</span>
                </Link>
              </Button>
              <Button variant="ghost" size="sm" asChild>
                <Link href="/mypage" aria-label="마이페이지">
                  <User className="h-4 w-4 mr-1 md:mr-2" aria-hidden="true" />
                  <span className="hidden md:inline">마이페이지</span>
                </Link>
              </Button>
              <Button
                variant="ghost"
                size="sm"
                onClick={handleSignOut}
                aria-label="로그아웃"
              >
                <LogOut className="h-4 w-4 mr-1 md:mr-2" aria-hidden="true" />
                <span className="hidden md:inline">로그아웃</span>
              </Button>
            </>
          ) : (
            <Button variant="default" size="sm" asChild>
              <Link href="/login" aria-label="로그인">
                로그인
              </Link>
            </Button>
          )}
        </nav>
      </div>
    </header>
  )
}
