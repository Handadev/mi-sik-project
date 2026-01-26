'use client'

import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar'
import { Card, CardContent } from '@/components/ui/card'
import type { UserProfile } from '@/types/auth'

interface ProfileCardProps {
  user: UserProfile
}

function formatJoinDate(dateString: string): string {
  const date = new Date(dateString)
  return new Intl.DateTimeFormat('ko-KR', {
    year: 'numeric',
    month: 'long',
  }).format(date)
}

export function ProfileCard({ user }: ProfileCardProps) {
  const firstChar = user.nickname.charAt(0)

  return (
    <Card>
      <CardContent className="flex items-center gap-4 p-6">
        <Avatar className="h-16 w-16">
          {user.profileImageUrl ? (
            <AvatarImage src={user.profileImageUrl} alt="프로필 이미지" />
          ) : null}
          <AvatarFallback className="text-lg">{firstChar}</AvatarFallback>
        </Avatar>
        <div className="flex flex-col gap-1">
          <div className="flex items-center gap-2">
            <span className="text-lg font-semibold">{user.nickname}</span>
            {user.provider === 'GOOGLE' && (
              <span className="rounded-full bg-blue-100 px-2 py-0.5 text-xs text-blue-700">
                Google
              </span>
            )}
          </div>
          <span className="text-sm text-muted-foreground">{user.email}</span>
          <span className="text-xs text-muted-foreground">
            {formatJoinDate(user.createdAt)} 가입
          </span>
        </div>
      </CardContent>
    </Card>
  )
}
