'use client'

import { useState } from 'react'
import { useRouter } from 'next/navigation'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { signOut } from 'next-auth/react'
import { AlertTriangle, Loader2 } from 'lucide-react'

import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Alert, AlertDescription } from '@/components/ui/alert'
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog'
import { FormError } from '@/components/auth/FormError'
import { accountDeleteSchema, type AccountDeleteInput } from '@/lib/validations/user'
import { deleteAccount } from '@/lib/api/user'
import { ApiClientError } from '@/lib/api/client'

interface AccountDeleteModalProps {
  open: boolean
  onOpenChange: (open: boolean) => void
}

export function AccountDeleteModal({ open, onOpenChange }: AccountDeleteModalProps) {
  const router = useRouter()
  const [apiError, setApiError] = useState<string | null>(null)

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
    reset,
  } = useForm<AccountDeleteInput>({
    resolver: zodResolver(accountDeleteSchema),
    defaultValues: {
      password: '',
      confirmText: '',
    },
  })

  const onSubmit = async (data: AccountDeleteInput) => {
    setApiError(null)

    try {
      await deleteAccount({ password: data.password })
      await signOut({ redirect: false })
      router.push('/')
    } catch (error) {
      if (error instanceof ApiClientError) {
        setApiError(error.message)
      } else {
        setApiError('회원 탈퇴 중 오류가 발생했습니다')
      }
    }
  }

  const handleClose = () => {
    reset()
    setApiError(null)
    onOpenChange(false)
  }

  return (
    <Dialog open={open} onOpenChange={handleClose}>
      <DialogContent className="sm:max-w-md">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2 text-destructive">
            <AlertTriangle className="h-5 w-5" />
            정말 탈퇴하시겠습니까?
          </DialogTitle>
          <DialogDescription>
            탈퇴 시 모든 데이터가 삭제되며 복구할 수 없습니다.
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-2 rounded-md bg-muted p-3 text-sm">
          <p className="font-medium">삭제되는 데이터:</p>
          <ul className="list-inside list-disc space-y-1 text-muted-foreground">
            <li>작성한 리뷰</li>
            <li>즐겨찾기 목록</li>
            <li>프로필 정보</li>
          </ul>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          {apiError && (
            <Alert variant="destructive">
              <AlertDescription>{apiError}</AlertDescription>
            </Alert>
          )}

          <div className="space-y-2">
            <Label htmlFor="password">비밀번호</Label>
            <Input
              id="password"
              type="password"
              autoComplete="current-password"
              {...register('password')}
            />
            <FormError message={errors.password?.message} />
          </div>

          <div className="space-y-2">
            <Label htmlFor="confirmText">확인</Label>
            <p className="text-xs text-muted-foreground">
              탈퇴를 진행하려면 &quot;탈퇴합니다&quot;를 입력해주세요
            </p>
            <Input
              id="confirmText"
              type="text"
              placeholder="탈퇴합니다"
              {...register('confirmText')}
            />
            <FormError message={errors.confirmText?.message} />
          </div>

          <DialogFooter className="gap-2 sm:gap-0">
            <Button type="button" variant="outline" onClick={handleClose}>
              취소
            </Button>
            <Button type="submit" variant="destructive" disabled={isSubmitting}>
              {isSubmitting ? (
                <>
                  <Loader2 className="mr-2 h-4 w-4 animate-spin" aria-hidden="true" />
                  처리 중…
                </>
              ) : (
                '탈퇴하기'
              )}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}
