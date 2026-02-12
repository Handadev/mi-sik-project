'use client'

import { useState } from 'react'
import { SessionProvider } from 'next-auth/react'
import { QueryClient, QueryClientProvider, QueryCache, MutationCache } from '@tanstack/react-query'
import { toast } from 'sonner'
import { ApiClientError } from '@/lib/api/client'

interface ProvidersProps {
  children: React.ReactNode
}

export function Providers({ children }: ProvidersProps) {
  const [queryClient] = useState(
    () =>
      new QueryClient({
        queryCache: new QueryCache({
          onError: (error, query) => {
            if (query.meta?.skipGlobalErrorToast) return
            if (error instanceof ApiClientError && error.code === 'UNAUTHORIZED') return
            const message = error instanceof ApiClientError
              ? error.message
              : '서버 오류가 발생했습니다'
            toast.error(message, { id: `query-error-${error.message}` })
          },
        }),
        mutationCache: new MutationCache({
          onError: (error, _variables, _context, mutation) => {
            if (mutation.meta?.skipGlobalErrorToast) return
            if (error instanceof ApiClientError && error.code === 'UNAUTHORIZED') return
            const message = error instanceof ApiClientError
              ? error.message
              : '요청 처리 중 오류가 발생했습니다'
            toast.error(message, { id: `mutation-error-${error.message}` })
          },
        }),
        defaultOptions: {
          queries: {
            staleTime: 5 * 60 * 1000, // 5분 (서버 캐시 TTL과 동기화)
            gcTime: 10 * 60 * 1000,   // 10분 (가비지 컬렉션)
            retry: 1,
            refetchOnWindowFocus: false, // 창 포커스 시 자동 refetch 비활성화
          },
        },
      })
  )

  return (
    <QueryClientProvider client={queryClient}>
      <SessionProvider>{children}</SessionProvider>
    </QueryClientProvider>
  )
}
