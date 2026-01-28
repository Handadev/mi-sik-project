import { create } from 'zustand'
import { persist } from 'zustand/middleware'
import type { Admin, AuthStatus } from '@/types/auth'

interface AuthState {
  admin: Admin | null
  accessToken: string | null
  refreshToken: string | null
  tempToken: string | null
  status: AuthStatus
  otpExpiresAt: number | null

  // Actions
  setAdmin: (admin: Admin | null) => void
  setTokens: (accessToken: string, refreshToken: string) => void
  setTempToken: (tempToken: string, expiresInSeconds?: number) => void
  setStatus: (status: AuthStatus) => void
  clearTempToken: () => void
  logout: () => void
  isOtpExpired: () => boolean
  getRemainingOtpTime: () => number
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set, get) => ({
      admin: null,
      accessToken: null,
      refreshToken: null,
      tempToken: null,
      status: 'idle',
      otpExpiresAt: null,

      setAdmin: (admin) => set({ admin }),

      setTokens: (accessToken, refreshToken) =>
        set({
          accessToken,
          refreshToken,
          tempToken: null,
          otpExpiresAt: null,
          status: 'authenticated',
        }),

      setTempToken: (tempToken, expiresInSeconds = 300) =>
        set({
          tempToken,
          otpExpiresAt: Date.now() + expiresInSeconds * 1000,
          status: 'otp_required',
        }),

      setStatus: (status) => set({ status }),

      clearTempToken: () =>
        set({
          tempToken: null,
          otpExpiresAt: null,
        }),

      logout: () =>
        set({
          admin: null,
          accessToken: null,
          refreshToken: null,
          tempToken: null,
          otpExpiresAt: null,
          status: 'unauthenticated',
        }),

      isOtpExpired: () => {
        const { otpExpiresAt } = get()
        if (!otpExpiresAt) return true
        return Date.now() > otpExpiresAt
      },

      getRemainingOtpTime: () => {
        const { otpExpiresAt } = get()
        if (!otpExpiresAt) return 0
        const remaining = Math.max(0, otpExpiresAt - Date.now())
        return Math.ceil(remaining / 1000)
      },
    }),
    {
      name: 'admin-auth-storage',
      partialize: (state) => ({
        admin: state.admin,
        accessToken: state.accessToken,
        refreshToken: state.refreshToken,
      }),
    }
  )
)
