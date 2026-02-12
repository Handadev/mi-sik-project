import { render, screen, waitFor } from '@testing-library/react'
import { useQuery, useMutation } from '@tanstack/react-query'
import { Providers } from '@/app/providers'
import { ApiClientError } from '@/lib/api/client'

jest.mock('sonner', () => ({
  toast: {
    success: jest.fn(),
    error: jest.fn(),
  },
}))

import { toast } from 'sonner'

jest.mock('next-auth/react', () => ({
  SessionProvider: ({ children }: { children: React.ReactNode }) => <>{children}</>,
}))

function QueryErrorComponent({ error, meta }: { error: Error; meta?: Record<string, unknown> }) {
  useQuery({
    queryKey: ['test-error', error.message],
    queryFn: () => { throw error },
    retry: false,
    meta,
  })
  return <div>query-component</div>
}

function MutationErrorComponent({ error, meta }: { error: Error; meta?: Record<string, unknown> }) {
  const mutation = useMutation({
    mutationFn: async () => { throw error },
    meta,
  })

  return (
    <button onClick={() => mutation.mutate()}>
      trigger-mutation
    </button>
  )
}

describe('Providers 전역 에러 핸들러', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('QueryCache onError', () => {
    it('ApiClientError 발생 시 toast.error를 호출한다', async () => {
      const error = new ApiClientError({ code: 'INTERNAL_ERROR', message: 'Server error' })

      render(
        <Providers>
          <QueryErrorComponent error={error} />
        </Providers>
      )

      await waitFor(() => {
        expect(toast.error).toHaveBeenCalledWith(
          error.message,
          expect.objectContaining({ id: expect.stringContaining('query-error-') })
        )
      })
    })

    it('UNAUTHORIZED 에러 시 toast를 호출하지 않는다', async () => {
      const error = new ApiClientError({ code: 'UNAUTHORIZED', message: 'Unauthorized' })

      render(
        <Providers>
          <QueryErrorComponent error={error} />
        </Providers>
      )

      await waitFor(() => {
        expect(screen.getByText('query-component')).toBeInTheDocument()
      })

      // 약간의 대기 후에도 toast가 호출되지 않았는지 확인
      await new Promise(resolve => setTimeout(resolve, 100))
      expect(toast.error).not.toHaveBeenCalled()
    })

    it('skipGlobalErrorToast meta 설정 시 toast를 호출하지 않는다', async () => {
      const error = new ApiClientError({ code: 'INTERNAL_ERROR', message: 'Server error' })

      render(
        <Providers>
          <QueryErrorComponent error={error} meta={{ skipGlobalErrorToast: true }} />
        </Providers>
      )

      await waitFor(() => {
        expect(screen.getByText('query-component')).toBeInTheDocument()
      })

      await new Promise(resolve => setTimeout(resolve, 100))
      expect(toast.error).not.toHaveBeenCalled()
    })

    it('일반 Error 발생 시 기본 메시지로 toast를 호출한다', async () => {
      const error = new Error('network failure')

      render(
        <Providers>
          <QueryErrorComponent error={error} />
        </Providers>
      )

      await waitFor(() => {
        expect(toast.error).toHaveBeenCalledWith(
          '서버 오류가 발생했습니다',
          expect.objectContaining({ id: expect.stringContaining('query-error-') })
        )
      })
    })
  })

  describe('MutationCache onError', () => {
    it('ApiClientError 발생 시 toast.error를 호출한다', async () => {
      const error = new ApiClientError({ code: 'VALIDATION_ERROR', message: 'Validation failed' })

      render(
        <Providers>
          <MutationErrorComponent error={error} />
        </Providers>
      )

      const button = screen.getByText('trigger-mutation')
      button.click()

      await waitFor(() => {
        expect(toast.error).toHaveBeenCalledWith(
          error.message,
          expect.objectContaining({ id: expect.stringContaining('mutation-error-') })
        )
      })
    })

    it('UNAUTHORIZED 에러 시 toast를 호출하지 않는다', async () => {
      const error = new ApiClientError({ code: 'UNAUTHORIZED', message: 'Unauthorized' })

      render(
        <Providers>
          <MutationErrorComponent error={error} />
        </Providers>
      )

      const button = screen.getByText('trigger-mutation')
      button.click()

      await new Promise(resolve => setTimeout(resolve, 100))
      expect(toast.error).not.toHaveBeenCalled()
    })

    it('일반 Error 발생 시 기본 메시지로 toast를 호출한다', async () => {
      const error = new Error('unexpected error')

      render(
        <Providers>
          <MutationErrorComponent error={error} />
        </Providers>
      )

      const button = screen.getByText('trigger-mutation')
      button.click()

      await waitFor(() => {
        expect(toast.error).toHaveBeenCalledWith(
          '요청 처리 중 오류가 발생했습니다',
          expect.objectContaining({ id: expect.stringContaining('mutation-error-') })
        )
      })
    })
  })
})
