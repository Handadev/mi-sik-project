import type { Config } from 'jest'
import nextJest from 'next/jest.js'

const createJestConfig = nextJest({
  dir: './',
})

const config: Config = {
  coverageProvider: 'v8',
  testEnvironment: 'jsdom',
  setupFilesAfterEnv: ['<rootDir>/jest.setup.ts'],
  moduleNameMapper: {
    '^@/(.*)$': '<rootDir>/src/$1',
  },
  testPathIgnorePatterns: [
    '<rootDir>/node_modules/',
    '<rootDir>/.next/',
    '<rootDir>/src/__tests__/utils/',
    '<rootDir>/src/__tests__/__mocks__/',
    '<rootDir>/src/__tests__/mocks/',
  ],
  collectCoverageFrom: [
    'src/**/*.{ts,tsx}',
    '!src/**/*.d.ts',
    '!src/**/index.ts',
  ],
}

// Custom config that ensures polyfills are loaded first
async function jestConfig() {
  const nextConfig = await createJestConfig(config)()
  return {
    ...nextConfig,
    setupFiles: [
      '<rootDir>/jest.polyfills.ts',
      ...(nextConfig.setupFiles || []),
    ],
    // Transform ESM packages used by MSW
    transformIgnorePatterns: [
      '/node_modules/(?!(until-async|@mswjs|msw)/)',
    ],
  }
}

export default jestConfig
