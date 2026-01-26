import { NextResponse } from 'next/server'
import type { NextRequest } from 'next/server'
import { auth } from '@/auth'

export async function middleware(request: NextRequest) {
  const session = await auth()
  const isAuth = !!session

  const { pathname, search, origin } = request.nextUrl

  // 미인증 사용자가 보호 라우트 접근 시 로그인 페이지로 리다이렉트
  if (!isAuth) {
    const callbackUrl = encodeURIComponent(`${pathname}${search}`)
    return NextResponse.redirect(
      new URL(`/login?callbackUrl=${callbackUrl}`, origin)
    )
  }

  return NextResponse.next()
}

export const config = {
  matcher: ['/mypage/:path*', '/reviews/write'],
}
