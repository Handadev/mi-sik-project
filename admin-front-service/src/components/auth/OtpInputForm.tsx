'use client'

import * as React from 'react'
import { useRef, useState, useCallback, useEffect } from 'react'
import { Button } from '@/components/ui/button'
import { Loader2 } from 'lucide-react'
import { cn } from '@/lib/utils'

export interface OtpInputFormProps {
  onSubmit: (otp: string) => void
  remainingTime: number
  isLoading?: boolean
  error?: string
  className?: string
}

export function OtpInputForm({
  onSubmit,
  remainingTime,
  isLoading = false,
  error,
  className,
}: OtpInputFormProps) {
  const [values, setValues] = useState<string[]>(Array(6).fill(''))
  const inputRefs = useRef<(HTMLInputElement | null)[]>([])

  const isComplete = values.every((v) => v !== '')
  const isExpired = remainingTime <= 0
  const canSubmit = isComplete && !isLoading && !isExpired

  const formatTime = (seconds: number) => {
    const mins = Math.floor(seconds / 60)
    const secs = seconds % 60
    return `${mins}:${secs.toString().padStart(2, '0')}`
  }

  const handleChange = useCallback(
    (index: number, value: string) => {
      // Only allow numeric input
      if (value && !/^\d$/.test(value)) return

      const newValues = [...values]
      newValues[index] = value
      setValues(newValues)

      // Auto-focus next input
      if (value && index < 5) {
        inputRefs.current[index + 1]?.focus()
      }
    },
    [values]
  )

  const handleKeyDown = useCallback(
    (index: number, e: React.KeyboardEvent<HTMLInputElement>) => {
      if (e.key === 'Backspace' && !values[index] && index > 0) {
        inputRefs.current[index - 1]?.focus()
      }
    },
    [values]
  )

  const handlePaste = useCallback(
    (e: React.ClipboardEvent<HTMLInputElement>) => {
      e.preventDefault()
      const pastedData = e.clipboardData.getData('text')
      const digits = pastedData.replace(/\D/g, '').slice(0, 6).split('')

      if (digits.length === 0) return

      const newValues = [...values]
      digits.forEach((digit, i) => {
        if (i < 6) newValues[i] = digit
      })
      setValues(newValues)

      // Focus the next empty input or the last input
      const nextEmptyIndex = newValues.findIndex((v) => v === '')
      const focusIndex = nextEmptyIndex === -1 ? 5 : nextEmptyIndex
      inputRefs.current[focusIndex]?.focus()
    },
    [values]
  )

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault()
    if (canSubmit) {
      onSubmit(values.join(''))
    }
  }

  // Focus first input on mount
  useEffect(() => {
    inputRefs.current[0]?.focus()
  }, [])

  return (
    <form onSubmit={handleSubmit} className={cn('space-y-6', className)}>
      <div className="space-y-2">
        <label className="text-sm font-medium text-center block">
          OTP 코드 입력
        </label>
        <div className="flex justify-center gap-2">
          {values.map((value, index) => (
            <input
              key={index}
              ref={(el) => {
                inputRefs.current[index] = el
              }}
              type="text"
              inputMode="numeric"
              autoComplete="one-time-code"
              maxLength={1}
              value={value}
              onChange={(e) => handleChange(index, e.target.value)}
              onKeyDown={(e) => handleKeyDown(index, e)}
              onPaste={handlePaste}
              aria-label={`OTP 코드 ${index + 1}번째 자리`}
              disabled={isLoading || isExpired}
              className={cn(
                'w-12 h-14 text-center text-xl font-semibold border rounded-md',
                'focus:outline-none focus:ring-2 focus:ring-primary focus:border-primary',
                'disabled:bg-muted disabled:cursor-not-allowed',
                error && 'border-destructive focus:ring-destructive'
              )}
            />
          ))}
        </div>
      </div>

      {/* Timer */}
      <div className="text-center">
        {isExpired ? (
          <p className="text-sm text-destructive">
            인증 시간이 만료되었습니다. 다시 시도해주세요.
          </p>
        ) : (
          <p className="text-sm text-muted-foreground">
            남은 시간:{' '}
            <span
              className={cn(
                'font-mono font-semibold',
                remainingTime <= 60 && 'text-destructive'
              )}
            >
              {formatTime(remainingTime)}
            </span>
          </p>
        )}
      </div>

      {/* Error message */}
      {error && (
        <p className="text-sm text-destructive text-center" role="alert">
          {error}
        </p>
      )}

      {/* Submit button */}
      <Button
        type="submit"
        className="w-full"
        disabled={!canSubmit}
      >
        {isLoading ? (
          <>
            <Loader2 className="mr-2 h-4 w-4 animate-spin" aria-hidden="true" />
            확인 중...
          </>
        ) : (
          '확인'
        )}
      </Button>
    </form>
  )
}
