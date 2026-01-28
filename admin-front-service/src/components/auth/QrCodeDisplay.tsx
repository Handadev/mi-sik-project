'use client'

import Image from 'next/image'
import { Card, CardContent } from '@/components/ui/card'
import { cn } from '@/lib/utils'

export interface QrCodeDisplayProps {
  qrCodeUrl: string
  secret: string
  className?: string
}

export function QrCodeDisplay({ qrCodeUrl, secret, className }: QrCodeDisplayProps) {
  return (
    <div className={cn('space-y-4', className)}>
      <div className="text-center space-y-2">
        <h3 className="text-lg font-semibold">OTP 앱 설정</h3>
        <p className="text-sm text-muted-foreground">
          Google Authenticator 또는 다른 OTP 앱에서 아래 QR 코드를 스캔하세요
        </p>
      </div>

      <Card>
        <CardContent className="flex justify-center p-6">
          {/* eslint-disable-next-line @next/next/no-img-element */}
          <img
            src={qrCodeUrl}
            alt="OTP 설정용 QR 코드"
            width={200}
            height={200}
            className="rounded-md"
          />
        </CardContent>
      </Card>

      <div className="text-center space-y-2">
        <p className="text-sm text-muted-foreground">
          QR 코드를 스캔할 수 없나요? 아래 코드를 직접 입력하세요
        </p>
        <div className="inline-block px-4 py-2 bg-muted rounded-md font-mono text-sm tracking-wide">
          {secret}
        </div>
      </div>
    </div>
  )
}
