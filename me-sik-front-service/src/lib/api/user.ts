import { apiClient } from './client'
import type {
  UserProfile,
  UpdateProfileRequest,
  UpdateProfileResponse,
  ChangePasswordRequest,
  DeleteAccountRequest,
} from '@/types/user'

export async function getMyProfile(): Promise<UserProfile> {
  return apiClient<UserProfile>('/api/v1/users/me')
}

export async function updateProfile(
  data: UpdateProfileRequest
): Promise<UpdateProfileResponse> {
  return apiClient<UpdateProfileResponse>('/api/v1/users/me', {
    method: 'PUT',
    body: data,
  })
}

export async function changePassword(
  data: ChangePasswordRequest
): Promise<void> {
  return apiClient<void>('/api/v1/users/me/password', {
    method: 'POST',
    body: data,
  })
}

export async function deleteAccount(data: DeleteAccountRequest): Promise<void> {
  return apiClient<void>('/api/v1/users/me', {
    method: 'DELETE',
    body: data,
  })
}
