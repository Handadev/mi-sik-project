import { Suspense } from 'react'
import { LoginForm } from '@/components/auth/LoginForm'
import type { Metadata } from 'next'

export const metadata: Metadata = {
  title: '로그인 - 맛집',
  description: '맛집 서비스 로그인',
}

function LoginFormWithSuspense() {
  return (
    <Suspense fallback={<div className="animate-pulse" role="status" aria-live="polite">로딩 중…</div>}>
      <LoginForm />
    </Suspense>
  )
}

export default function LoginPage() {
  return <LoginFormWithSuspense />
}
