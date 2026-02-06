'use client'

import { useEffect } from 'react'
import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { useSession, signOut } from 'next-auth/react'
import { ChevronRight, FileText, Star, Settings, LogOut } from 'lucide-react'

import { Button } from '@/components/ui/button'
import { Card, CardContent } from '@/components/ui/card'
import { Separator } from '@/components/ui/separator'
import { ProfileCard } from '@/components/user/ProfileCard'
import type { UserProfile } from '@/types/auth'

const menuItems = [
  {
    href: '/mypage/reviews',
    icon: FileText,
    label: '내 리뷰',
    description: '작성한 리뷰 관리',
  },
  {
    href: '/mypage/favorites',
    icon: Star,
    label: '즐겨찾기',
    description: '저장한 맛집 목록',
  },
  {
    href: '/mypage/settings',
    icon: Settings,
    label: '설정',
    description: '프로필 및 계정 관리',
  },
]

export default function MyPage() {
  const router = useRouter()
  const { data: session, status } = useSession()

  if (status === 'loading') {
    return (
      <div className="flex min-h-screen items-center justify-center">
        <div className="text-muted-foreground">로딩 중...</div>
      </div>
    )
  }

  useEffect(() => {
    if (status === 'unauthenticated' || !session?.user) {
      router.push('/login')
    }
  }, [status, session, router])

  if (status === 'unauthenticated' || !session?.user) {
    return null
  }

  const user: UserProfile = {
    id: session.user.id || '',
    email: session.user.email || '',
    nickname: session.user.nickname || session.user.name || '',
    profileImageUrl: session.user.profileImageUrl || session.user.image || undefined,
    provider: (session.user.provider as 'LOCAL' | 'GOOGLE') || 'LOCAL',
    createdAt: session.user.createdAt || new Date().toISOString(),
  }

  const handleLogout = async () => {
    await signOut({ redirect: true, callbackUrl: '/' })
  }

  return (
    <div className="mx-auto max-w-md px-4 py-6">
      <h1 className="mb-6 text-2xl font-bold">마이페이지</h1>

      <ProfileCard user={user} />

      <Card className="mt-6">
        <CardContent className="p-0">
          {menuItems.map((item, index) => (
            <div key={item.href}>
              {index > 0 && <Separator />}
              <Link
                href={item.href}
                className="flex items-center justify-between p-4 transition-colors hover:bg-muted/50"
              >
                <div className="flex items-center gap-3">
                  <item.icon className="h-5 w-5 text-muted-foreground" aria-hidden="true" />
                  <div>
                    <div className="font-medium">{item.label}</div>
                    <div className="text-sm text-muted-foreground">
                      {item.description}
                    </div>
                  </div>
                </div>
                <ChevronRight className="h-5 w-5 text-muted-foreground" aria-hidden="true" />
              </Link>
            </div>
          ))}
        </CardContent>
      </Card>

      <Button
        variant="outline"
        className="mt-6 w-full"
        onClick={handleLogout}
      >
        <LogOut className="mr-2 h-4 w-4" aria-hidden="true" />
        로그아웃
      </Button>
    </div>
  )
}
