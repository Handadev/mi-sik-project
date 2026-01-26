'use client'

import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { Loader2 } from 'lucide-react'

import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Alert, AlertDescription } from '@/components/ui/alert'
import { FormError } from '@/components/auth/FormError'
import { profileEditSchema, type ProfileEditInput } from '@/lib/validations/user'
import { updateProfile } from '@/lib/api/user'
import { ApiClientError } from '@/lib/api/client'

interface ProfileEditFormProps {
  initialNickname: string
  initialProfileImageUrl?: string
  onSuccess?: () => void
}

export function ProfileEditForm({
  initialNickname,
  initialProfileImageUrl,
  onSuccess,
}: ProfileEditFormProps) {
  const [apiError, setApiError] = useState<string | null>(null)
  const [successMessage, setSuccessMessage] = useState<string | null>(null)

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<ProfileEditInput>({
    resolver: zodResolver(profileEditSchema),
    defaultValues: {
      nickname: initialNickname,
      profileImageUrl: initialProfileImageUrl || '',
    },
  })

  const onSubmit = async (data: ProfileEditInput) => {
    setApiError(null)
    setSuccessMessage(null)

    try {
      await updateProfile({
        nickname: data.nickname,
        profileImageUrl: data.profileImageUrl || undefined,
      })

      setSuccessMessage('프로필이 수정되었습니다')
      onSuccess?.()
    } catch (error) {
      if (error instanceof ApiClientError) {
        setApiError(error.message)
      } else {
        setApiError('프로필 수정 중 오류가 발생했습니다')
      }
    }
  }

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      {apiError && (
        <Alert variant="destructive">
          <AlertDescription>{apiError}</AlertDescription>
        </Alert>
      )}

      {successMessage && (
        <Alert>
          <AlertDescription>{successMessage}</AlertDescription>
        </Alert>
      )}

      <div className="space-y-2">
        <Label htmlFor="profileImageUrl">프로필 이미지 URL</Label>
        <Input
          id="profileImageUrl"
          type="url"
          placeholder="https://example.com/image.jpg"
          autoComplete="url"
          {...register('profileImageUrl')}
        />
        <FormError message={errors.profileImageUrl?.message} />
      </div>

      <div className="space-y-2">
        <Label htmlFor="nickname">닉네임</Label>
        <Input
          id="nickname"
          type="text"
          placeholder="2~20자"
          autoComplete="nickname"
          {...register('nickname')}
        />
        <FormError message={errors.nickname?.message} />
      </div>

      <Button type="submit" className="w-full" disabled={isSubmitting}>
        {isSubmitting ? (
          <>
            <Loader2 className="mr-2 h-4 w-4 animate-spin" aria-hidden="true" />
            저장 중…
          </>
        ) : (
          '저장'
        )}
      </Button>
    </form>
  )
}
