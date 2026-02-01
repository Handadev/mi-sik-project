'use client'

import { useState, useEffect, useCallback } from 'react'
import Link from 'next/link'
import { useRouter, useSearchParams } from 'next/navigation'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { Eye, EyeOff, Loader2 } from 'lucide-react'

import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { OtpInputForm } from './OtpInputForm'
import { loginSchema, type LoginInput } from '@/lib/validations/admin-auth'
import { loginStep1, loginStep2 } from '@/lib/api/auth'
import { useAuthStore } from '@/lib/stores/authStore'
import { ApiClientError } from '@/lib/api/client'

type LoginStep = 'credentials' | 'otp'

export function LoginForm() {
  const router = useRouter()
  const searchParams = useSearchParams()
  const { setAccessToken, setTempToken, tempToken, getRemainingOtpTime, isOtpExpired } = useAuthStore()

  const [step, setStep] = useState<LoginStep>('credentials')
  const [showPassword, setShowPassword] = useState(false)
  const [apiError, setApiError] = useState<string | null>(null)
  const [otpError, setOtpError] = useState<string | null>(null)
  const [remainingTime, setRemainingTime] = useState(0)
  const [isOtpLoading, setIsOtpLoading] = useState(false)

  const callbackUrl = searchParams.get('callbackUrl') || '/'

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginInput>({
    resolver: zodResolver(loginSchema),
    defaultValues: {
      email: '',
      password: '',
    },
  })

  // Timer for OTP
  useEffect(() => {
    if (step !== 'otp') return

    const interval = setInterval(() => {
      const time = getRemainingOtpTime()
      setRemainingTime(time)

      if (time <= 0) {
        clearInterval(interval)
      }
    }, 1000)

    return () => clearInterval(interval)
  }, [step, getRemainingOtpTime])

  const onSubmitCredentials = async (data: LoginInput) => {
    setApiError(null)

    try {
      const response = await loginStep1({
        email: data.email,
        password: data.password,
      })

      if (response.data?.status === 'OTP_REQUIRED' && response.data.tempToken) {
        setTempToken(response.data.tempToken)
        setRemainingTime(300)
        setStep('otp')
      }
    } catch (error) {
      if (error instanceof ApiClientError) {
        setApiError(error.message)
      } else {
        setApiError('로그인 중 오류가 발생했습니다')
      }
    }
  }

  const onSubmitOtp = useCallback(
    async (otp: string) => {
      if (!tempToken || isOtpExpired()) {
        setOtpError('인증 시간이 만료되었습니다')
        return
      }

      setOtpError(null)
      setIsOtpLoading(true)

      try {
        const response = await loginStep2({
          tempToken,
          otpCode: otp,
        })

        // refreshToken은 httpOnly 쿠키로 전송되므로 accessToken만 확인
        if (response.data?.accessToken) {
          setAccessToken(response.data.accessToken)
          router.push(callbackUrl)
        }
      } catch (error) {
        if (error instanceof ApiClientError) {
          setOtpError(error.message)
        } else {
          setOtpError('OTP 인증 중 오류가 발생했습니다')
        }
      } finally {
        setIsOtpLoading(false)
      }
    },
    [tempToken, isOtpExpired, setAccessToken, router, callbackUrl]
  )

  const handleBackToCredentials = () => {
    setStep('credentials')
    setOtpError(null)
  }

  if (step === 'otp') {
    return (
      <Card className="w-full max-w-md">
        <CardHeader className="text-center">
          <CardTitle>OTP 인증</CardTitle>
          <CardDescription>
            인증 앱에 표시된 6자리 코드를 입력해주세요
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <OtpInputForm
            onSubmit={onSubmitOtp}
            remainingTime={remainingTime}
            isLoading={isOtpLoading}
            error={otpError ?? undefined}
          />

          <Button
            type="button"
            variant="ghost"
            className="w-full"
            onClick={handleBackToCredentials}
          >
            이전으로 돌아가기
          </Button>
        </CardContent>
      </Card>
    )
  }

  return (
    <Card className="w-full max-w-md">
      <CardHeader className="text-center">
        <CardTitle>관리자 로그인</CardTitle>
        <CardDescription>관리자 계정으로 로그인하세요</CardDescription>
      </CardHeader>
      <CardContent>
        <form onSubmit={handleSubmit(onSubmitCredentials)} className="space-y-4">
          {apiError && (
            <div
              className="rounded-md bg-destructive/10 p-3 text-sm text-destructive"
              role="alert"
            >
              {apiError}
            </div>
          )}

          <div className="space-y-2">
            <Label htmlFor="email">이메일</Label>
            <Input
              id="email"
              type="email"
              placeholder="admin@example.com"
              autoComplete="email"
              spellCheck={false}
              {...register('email')}
            />
            {errors.email && (
              <p className="text-sm text-destructive">{errors.email.message}</p>
            )}
          </div>

          <div className="space-y-2">
            <Label htmlFor="password">비밀번호</Label>
            <div className="relative">
              <Input
                id="password"
                type={showPassword ? 'text' : 'password'}
                placeholder="비밀번호를 입력하세요"
                autoComplete="current-password"
                spellCheck={false}
                {...register('password')}
              />
              <button
                type="button"
                onClick={() => setShowPassword(!showPassword)}
                className="absolute right-3 top-1/2 -translate-y-1/2 text-muted-foreground hover:text-foreground"
                aria-label={showPassword ? '비밀번호 숨김' : '비밀번호 표시'}
              >
                {showPassword ? (
                  <EyeOff className="h-4 w-4" />
                ) : (
                  <Eye className="h-4 w-4" />
                )}
              </button>
            </div>
            {errors.password && (
              <p className="text-sm text-destructive">{errors.password.message}</p>
            )}
          </div>

          <Button type="submit" className="w-full" disabled={isSubmitting}>
            {isSubmitting ? (
              <>
                <Loader2 className="mr-2 h-4 w-4 animate-spin" aria-hidden="true" />
                로그인 중...
              </>
            ) : (
              '로그인'
            )}
          </Button>

          <p className="text-center text-sm text-muted-foreground">
            계정이 없으신가요?{' '}
            <Link href="/signup" className="text-primary hover:underline">
              회원가입
            </Link>
          </p>
        </form>
      </CardContent>
    </Card>
  )
}
