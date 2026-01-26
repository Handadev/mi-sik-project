import { UserProfile } from './auth'

export type { UserProfile }

export interface UpdateProfileRequest {
  nickname?: string
  profileImageUrl?: string
}

export interface UpdateProfileResponse {
  id: string
  email: string
  nickname: string
  profileImageUrl?: string
  provider: 'LOCAL' | 'GOOGLE'
  createdAt: string
}

export interface ChangePasswordRequest {
  currentPassword: string
  newPassword: string
}

export interface DeleteAccountRequest {
  password: string
}
