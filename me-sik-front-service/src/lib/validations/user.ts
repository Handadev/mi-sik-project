import { z } from 'zod'

export const profileEditSchema = z.object({
  nickname: z
    .string()
    .min(2, '닉네임은 2자 이상이어야 합니다')
    .max(20, '닉네임은 20자 이하여야 합니다'),
  profileImageUrl: z
    .string()
    .url('올바른 URL 형식이 아닙니다')
    .optional()
    .or(z.literal('')),
})

export const passwordChangeSchema = z
  .object({
    currentPassword: z.string().min(1, '현재 비밀번호를 입력해주세요'),
    newPassword: z
      .string()
      .min(8, '비밀번호는 8자 이상이어야 합니다')
      .regex(
        /^(?=.*[A-Za-z])(?=.*\d)(?=.*[@$!%*#?&])/,
        '영문, 숫자, 특수문자를 포함해야 합니다'
      ),
    confirmPassword: z.string(),
  })
  .refine((data) => data.newPassword === data.confirmPassword, {
    message: '비밀번호가 일치하지 않습니다',
    path: ['confirmPassword'],
  })

export const accountDeleteSchema = z.object({
  password: z.string().min(1, '비밀번호를 입력해주세요'),
  confirmText: z
    .string()
    .refine((val) => val === '탈퇴합니다', {
      message: '"탈퇴합니다"를 정확히 입력해주세요',
    }),
})

export type ProfileEditInput = z.infer<typeof profileEditSchema>
export type PasswordChangeInput = z.infer<typeof passwordChangeSchema>
// AccountDeleteInput은 refine으로 인한 타입 추론 문제로 명시적 정의
export type AccountDeleteInput = {
  password: string
  confirmText: string
}
