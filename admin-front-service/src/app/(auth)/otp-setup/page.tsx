'use client'

import { useState, useEffect } from 'react'
import { useRouter } from 'next/navigation'
import { Loader2 } from 'lucide-react'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { QrCodeDisplay } from '@/components/auth/QrCodeDisplay'
import { OtpInputForm } from '@/components/auth/OtpInputForm'
import { setupOtp, verifyOtpSetup } from '@/lib/api/auth'
import { useAuthStore } from '@/lib/stores/authStore'
import { ApiClientError } from '@/lib/api/client'

export default function OtpSetupPage() {
  const router = useRouter()
  const { accessToken, setStatus } = useAuthStore()

  const [qrCodeUrl, setQrCodeUrl] = useState<string | null>(null)
  const [secret, setSecret] = useState<string | null>(null)
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [isVerifying, setIsVerifying] = useState(false)
  const [verifyError, setVerifyError] = useState<string | null>(null)

  useEffect(() => {
    const fetchOtpSetup = async () => {
      if (!accessToken) {
        router.push('/login')
        return
      }

      try {
        const response = await setupOtp(accessToken)
        if (response.data) {
          setQrCodeUrl(response.data.qrCodeUrl)
          setSecret(response.data.secret)
        }
      } catch (err) {
        if (err instanceof ApiClientError) {
          setError(err.message)
        } else {
          setError('OTP 설정 정보를 가져오는데 실패했습니다')
        }
      } finally {
        setIsLoading(false)
      }
    }

    fetchOtpSetup()
  }, [accessToken, router])

  const handleVerifyOtp = async (otp: string) => {
    if (!accessToken) return

    setVerifyError(null)
    setIsVerifying(true)

    try {
      const response = await verifyOtpSetup(otp, accessToken)
      if (response.data?.verified) {
        setStatus('authenticated')
        router.push('/')
      }
    } catch (err) {
      if (err instanceof ApiClientError) {
        setVerifyError(err.message)
      } else {
        setVerifyError('OTP 확인에 실패했습니다')
      }
    } finally {
      setIsVerifying(false)
    }
  }

  if (isLoading) {
    return (
      <Card className="w-full max-w-md">
        <CardContent className="flex items-center justify-center py-12">
          <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
        </CardContent>
      </Card>
    )
  }

  if (error) {
    return (
      <Card className="w-full max-w-md">
        <CardHeader>
          <CardTitle className="text-destructive">오류 발생</CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          <p className="text-sm text-muted-foreground">{error}</p>
          <Button variant="outline" onClick={() => router.push('/login')}>
            로그인 페이지로 이동
          </Button>
        </CardContent>
      </Card>
    )
  }

  return (
    <Card className="w-full max-w-md">
      <CardHeader className="text-center">
        <CardTitle>2단계 인증 설정</CardTitle>
        <CardDescription>
          보안을 위해 OTP 인증을 설정해주세요
        </CardDescription>
      </CardHeader>
      <CardContent className="space-y-6">
        {qrCodeUrl && secret && (
          <QrCodeDisplay qrCodeUrl={qrCodeUrl} secret={secret} />
        )}

        <div className="border-t pt-6">
          <p className="text-sm text-center text-muted-foreground mb-4">
            QR 코드를 스캔한 후, 앱에 표시된 6자리 코드를 입력하세요
          </p>
          <OtpInputForm
            onSubmit={handleVerifyOtp}
            remainingTime={600}
            isLoading={isVerifying}
            error={verifyError ?? undefined}
          />
        </div>
      </CardContent>
    </Card>
  )
}
