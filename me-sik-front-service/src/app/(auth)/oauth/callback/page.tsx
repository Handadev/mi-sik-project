'use client'

import { Suspense, useEffect, useState } from 'react'
import { useRouter, useSearchParams } from 'next/navigation'
import { signIn } from 'next-auth/react'
import { Loader2 } from 'lucide-react'

function OAuthCallbackContent() {
  const router = useRouter()
  const searchParams = useSearchParams()
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    const code = searchParams.get('code')
    const errorParam = searchParams.get('error')

    if (errorParam) {
      setError('인증에 실패했습니다. 다시 시도해주세요.')
      return
    }

    if (!code) {
      setError('인증 코드가 없습니다.')
      return
    }

    const handleOAuthCallback = async () => {
      try {
        const result = await signIn('credentials', {
          code,
          provider: 'google',
          redirect: false,
        })

        if (result?.error) {
          setError('로그인에 실패했습니다. 다시 시도해주세요.')
          return
        }

        router.push('/')
        router.refresh()
      } catch {
        setError('로그인 처리 중 오류가 발생했습니다.')
      }
    }

    handleOAuthCallback()
  }, [searchParams, router])

  if (error) {
    return (
      <div className="flex flex-col items-center gap-4 text-center">
        <div className="text-destructive">{error}</div>
        <button
          onClick={() => router.push('/login')}
          className="text-primary hover:underline"
        >
          로그인 페이지로 돌아가기
        </button>
      </div>
    )
  }

  return (
    <div className="flex flex-col items-center gap-4 text-center" role="status" aria-live="polite">
      <Loader2 className="h-8 w-8 animate-spin text-primary" aria-hidden="true" />
      <p className="text-muted-foreground">로그인 처리 중…</p>
    </div>
  )
}

function LoadingFallback() {
  return (
    <div className="flex flex-col items-center gap-4 text-center" role="status" aria-live="polite">
      <Loader2 className="h-8 w-8 animate-spin text-primary" aria-hidden="true" />
      <p className="text-muted-foreground">로딩 중…</p>
    </div>
  )
}

export default function OAuthCallbackPage() {
  return (
    <Suspense fallback={<LoadingFallback />}>
      <OAuthCallbackContent />
    </Suspense>
  )
}
