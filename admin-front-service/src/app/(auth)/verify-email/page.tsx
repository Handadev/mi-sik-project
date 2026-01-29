'use client'

import { Suspense } from 'react'
import { useSearchParams } from 'next/navigation'
import Link from 'next/link'
import { Mail, Loader2 } from 'lucide-react'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Button } from '@/components/ui/button'

function VerifyEmailContent() {
  const searchParams = useSearchParams()
  const email = searchParams.get('email')

  return (
    <Card className="w-full max-w-md text-center">
      <CardHeader>
        <div className="mx-auto mb-4 w-16 h-16 rounded-full bg-primary/10 flex items-center justify-center">
          <Mail className="h-8 w-8 text-primary" aria-hidden="true" />
        </div>
        <CardTitle>이메일 인증</CardTitle>
        <CardDescription>
          {email ? (
            <>
              <span className="font-medium text-foreground">{email}</span>로 인증
              메일을 발송했습니다
            </>
          ) : (
            '인증 메일을 발송했습니다'
          )}
        </CardDescription>
      </CardHeader>
      <CardContent className="space-y-4">
        <p className="text-sm text-muted-foreground">
          이메일의 인증 링크를 클릭하여 회원가입을 완료해주세요.
          <br />
          메일을 받지 못하셨다면 스팸함을 확인해주세요.
        </p>

        <div className="pt-4">
          <Button variant="outline" asChild className="w-full">
            <Link href="/login">로그인 페이지로 이동</Link>
          </Button>
        </div>
      </CardContent>
    </Card>
  )
}

function VerifyEmailFallback() {
  return (
    <div className="flex w-full max-w-md items-center justify-center p-8">
      <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
    </div>
  )
}

export default function VerifyEmailPage() {
  return (
    <Suspense fallback={<VerifyEmailFallback />}>
      <VerifyEmailContent />
    </Suspense>
  )
}
