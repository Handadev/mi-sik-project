import { jest } from '@jest/globals'

export const mockLogout = jest.fn()
export const mockSetAdmin = jest.fn()
export const mockSetTokens = jest.fn()
export const mockSetTempToken = jest.fn()
export const mockSetStatus = jest.fn()
export const mockClearTempToken = jest.fn()
export const mockIsOtpExpired = jest.fn(() => false)
export const mockGetRemainingOtpTime = jest.fn(() => 300)

export interface MockAdmin {
  id: string
  email: string
  name: string
  role: string
  createdAt: string
}

export let mockAdminData: MockAdmin | null = null

export const setMockAdmin = (admin: MockAdmin | null) => {
  mockAdminData = admin
}

export const resetMocks = () => {
  mockAdminData = null
  mockLogout.mockClear()
  mockSetAdmin.mockClear()
  mockSetTokens.mockClear()
  mockSetTempToken.mockClear()
  mockSetStatus.mockClear()
  mockClearTempToken.mockClear()
  mockIsOtpExpired.mockClear()
  mockGetRemainingOtpTime.mockClear()
}

export const mockUseAuthStore = () => ({
  admin: mockAdminData,
  accessToken: mockAdminData ? 'mock-token' : null,
  refreshToken: null,
  tempToken: null,
  status: mockAdminData ? 'authenticated' : 'unauthenticated',
  otpExpiresAt: null,
  setAdmin: mockSetAdmin,
  setTokens: mockSetTokens,
  setTempToken: mockSetTempToken,
  setStatus: mockSetStatus,
  clearTempToken: mockClearTempToken,
  logout: mockLogout,
  isOtpExpired: mockIsOtpExpired,
  getRemainingOtpTime: mockGetRemainingOtpTime,
})
