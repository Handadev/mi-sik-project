// Polyfills are now loaded via jest.polyfills.ts (setupFiles)
import '@testing-library/jest-dom'
import { server } from './src/__tests__/mocks/server'

// MSW Server Setup
beforeAll(() => server.listen({ onUnhandledRequest: 'error' }))
afterEach(() => server.resetHandlers())
afterAll(() => server.close())

// Create shared mock functions that can be accessed from tests
const mockPush = jest.fn()
const mockReplace = jest.fn()
const mockPrefetch = jest.fn()
const mockBack = jest.fn()
const mockForward = jest.fn()
const mockRefresh = jest.fn()

// Mock next/navigation
jest.mock('next/navigation', () => ({
  useRouter: () => ({
    push: mockPush,
    replace: mockReplace,
    prefetch: mockPrefetch,
    back: mockBack,
    forward: mockForward,
    refresh: mockRefresh,
  }),
  usePathname: () => '/',
  useSearchParams: () => new URLSearchParams(),
  redirect: jest.fn(),
}))

// Export for tests to use
;(globalThis as Record<string, unknown>).__mockRouterPush = mockPush
;(globalThis as Record<string, unknown>).__mockRouterReplace = mockReplace

// Mock environment variables
process.env.NEXT_PUBLIC_API_URL = 'http://localhost:8080'
process.env.NEXT_PUBLIC_ADMIN_API_URL = 'http://localhost:8082'
