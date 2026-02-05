import { create } from 'zustand'
import { persist } from 'zustand/middleware'
import type { Admin, AuthStatus } from '@/types/auth'

// Cookie utilities
const COOKIE_NAME = 'admin-access-token'
const COOKIE_MAX_AGE = 60 * 60 * 24 // 24 hours

function setCookie(name: string, value: string, maxAge: number) {
  if (typeof document === 'undefined') return
  const secure = window.location.protocol === 'https:' ? '; Secure' : ''
  document.cookie = `${name}=${value}; Path=/; Max-Age=${maxAge}; SameSite=Lax${secure}`
}

function deleteCookie(name: string) {
  if (typeof document === 'undefined') return
  document.cookie = `${name}=; Path=/; Max-Age=0`
}

interface AuthState {
  admin: Admin | null
  accessToken: string | null
  refreshToken: string | null
  tempToken: string | null
  status: AuthStatus
  otpExpiresAt: number | null

  // Actions
  setAdmin: (admin: Admin | null) => void
  setAccessToken: (accessToken: string) => void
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

      setAccessToken: (accessToken) => {
        setCookie(COOKIE_NAME, accessToken, COOKIE_MAX_AGE)
        set({
          accessToken,
          tempToken: null,
          otpExpiresAt: null,
          status: 'authenticated',
        })
      },

      setTokens: (accessToken, refreshToken) => {
        setCookie(COOKIE_NAME, accessToken, COOKIE_MAX_AGE)
        set({
          accessToken,
          refreshToken,
          tempToken: null,
          otpExpiresAt: null,
          status: 'authenticated',
        })
      },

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

      logout: () => {
        deleteCookie(COOKIE_NAME)
        set({
          admin: null,
          accessToken: null,
          refreshToken: null,
          tempToken: null,
          otpExpiresAt: null,
          status: 'unauthenticated',
        })
      },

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
      onRehydrateStorage: () => (state) => {
        if (!state) return
        // hydration 완료 후 accessToken이 있으면 authenticated 상태로 설정
        if (state.accessToken) {
          state.status = 'authenticated'
        } else {
          state.status = 'unauthenticated'
        }
      },
    }
  )
)
