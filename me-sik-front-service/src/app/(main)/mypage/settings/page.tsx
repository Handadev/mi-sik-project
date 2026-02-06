'use client'

import { useEffect } from 'react'
import { useRouter } from 'next/navigation'
import { useSession } from 'next-auth/react'
import { ChevronLeft } from 'lucide-react'
import Link from 'next/link'

import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Separator } from '@/components/ui/separator'
import { ProfileEditForm } from '@/components/user/ProfileEditForm'
import { PasswordChangeForm } from '@/components/user/PasswordChangeForm'
import { AccountDeleteButton } from '@/components/user/AccountDeleteButton'

export default function SettingsPage() {
  const router = useRouter()
  const { data: session, status, update } = useSession()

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

  const user = session.user
  const isLocalUser = user.provider === 'LOCAL'

  const handleProfileUpdate = async () => {
    await update()
  }

  return (
    <div className="mx-auto max-w-md px-4 py-6">
      <div className="mb-6 flex items-center gap-2">
        <Link href="/mypage">
          <Button variant="ghost" size="icon" aria-label="뒤로 가기">
            <ChevronLeft className="h-5 w-5" />
          </Button>
        </Link>
        <h1 className="text-2xl font-bold">설정</h1>
      </div>

      <div className="space-y-6">
        <Card>
          <CardHeader>
            <CardTitle className="text-lg">프로필 수정</CardTitle>
          </CardHeader>
          <CardContent>
            <ProfileEditForm
              initialNickname={user.nickname || user.name || ''}
              initialProfileImageUrl={user.profileImageUrl || user.image || ''}
              onSuccess={handleProfileUpdate}
            />
          </CardContent>
        </Card>

        {isLocalUser && (
          <>
            <Separator />
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">비밀번호 변경</CardTitle>
              </CardHeader>
              <CardContent>
                <PasswordChangeForm />
              </CardContent>
            </Card>
          </>
        )}

        {!isLocalUser && (
          <Card>
            <CardContent className="py-4">
              <p className="text-sm text-muted-foreground">
                Google 계정으로 로그인하셨습니다. 비밀번호 변경은 Google 계정에서 관리해주세요.
              </p>
            </CardContent>
          </Card>
        )}

        <Separator />

        <Card className="border-destructive/50">
          <CardHeader>
            <CardTitle className="text-lg text-destructive">회원 탈퇴</CardTitle>
          </CardHeader>
          <CardContent>
            <p className="mb-4 text-sm text-muted-foreground">
              탈퇴 시 모든 데이터가 삭제되며 복구할 수 없습니다.
            </p>
            <AccountDeleteButton />
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
