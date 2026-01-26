import type { Metadata } from 'next'

export const metadata: Metadata = {
  title: '인증 - 맛집',
  description: '맛집 서비스 로그인 및 회원가입',
}

export default function AuthLayout({
  children,
}: {
  children: React.ReactNode
}) {
  return (
    <div className="flex min-h-screen items-center justify-center bg-muted/50 px-4 py-12">
      <div className="w-full max-w-md">
        {children}
      </div>
    </div>
  )
}
