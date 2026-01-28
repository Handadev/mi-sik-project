import { http, HttpResponse } from 'msw'

const BASE_URL = process.env.NEXT_PUBLIC_ADMIN_API_URL || 'http://localhost:8082'

// Mock data
const mockAdmin = {
  id: '1',
  email: 'admin@test.com',
  name: '테스트 관리자',
  role: 'ADMIN' as const,
  createdAt: '2026-01-01T00:00:00Z',
}

const mockUsers = [
  {
    id: 1,
    email: 'user1@test.com',
    nickname: '사용자1',
    provider: 'GOOGLE',
    status: 'ACTIVE' as const,
    createdAt: '2026-01-01T00:00:00Z',
  },
  {
    id: 2,
    email: 'user2@test.com',
    nickname: '사용자2',
    provider: 'GOOGLE',
    status: 'SUSPENDED' as const,
    createdAt: '2026-01-02T00:00:00Z',
  },
]

const mockReports = [
  {
    id: 1,
    reporterId: 1,
    reporterNickname: '신고자1',
    targetType: 'REVIEW' as const,
    targetId: '101',
    targetTitle: '신고된 리뷰',
    reason: 'SPAM' as const,
    description: '스팸 콘텐츠입니다',
    status: 'PENDING' as const,
    createdAt: '2026-01-15T10:00:00Z',
  },
  {
    id: 2,
    reporterId: 2,
    reporterNickname: '신고자2',
    targetType: 'RESTAURANT' as const,
    targetId: '201',
    targetTitle: '신고된 식당',
    reason: 'FALSE_INFO' as const,
    description: '허위 정보입니다',
    status: 'RESOLVED' as const,
    createdAt: '2026-01-16T11:00:00Z',
  },
]

// AI Stats mock data
const mockAiStatsQueryResponse = {
  queryId: 'ai-query-123',
  query: '이번달 리뷰가 많은 음식점 10개',
  answer: '이번달 리뷰가 가장 많은 음식점 순위입니다.',
  status: 'completed' as const,
  chartSpec: {
    chartType: 'bar' as const,
    title: '이번달 리뷰 많은 음식점 TOP 10',
    data: {
      labels: ['맛집1', '맛집2', '맛집3', '맛집4', '맛집5', '맛집6', '맛집7', '맛집8', '맛집9', '맛집10'],
      datasets: [{
        label: '리뷰 수',
        data: [150, 120, 100, 85, 72, 65, 58, 50, 45, 40],
        backgroundColor: ['#3B82F6'],
      }],
    },
  },
  toolUsed: 'getRestaurantRanking',
  processingTimeMs: 2345,
}

const mockAiStatsHistory = {
  items: [
    {
      queryId: 'ai-query-123',
      query: '이번달 리뷰가 많은 음식점 10개',
      status: 'completed' as const,
      createdAt: '2026-01-28T10:00:00Z',
    },
    {
      queryId: 'ai-query-122',
      query: '카테고리별 평균 평점',
      status: 'completed' as const,
      createdAt: '2026-01-28T09:30:00Z',
    },
  ],
  totalCount: 2,
  page: 0,
  size: 10,
}

const mockAiStatsSuggestions = {
  suggestions: [
    { id: 's1', text: '이번달 리뷰가 많은 음식점 10개', category: '음식점' },
    { id: 's2', text: '카테고리별 평균 평점', category: '리뷰' },
    { id: 's3', text: '최근 6개월 신규 가입자 추이', category: '사용자' },
    { id: 's4', text: '요일별 리뷰 작성 패턴', category: '리뷰' },
  ],
}

export const handlers = [
  // AI Stats handlers
  http.post(`${BASE_URL}/api/v1/ai-stats/query`, async ({ request }) => {
    const authHeader = request.headers.get('Authorization')
    if (!authHeader || !authHeader.startsWith('Bearer ')) {
      return HttpResponse.json(
        { success: false, message: '인증이 필요합니다', code: 'UNAUTHORIZED' },
        { status: 401 }
      )
    }

    const body = (await request.json()) as { query: string }
    if (!body.query || body.query.length < 2) {
      return HttpResponse.json(
        { success: false, message: '질의 내용이 너무 짧습니다', code: 'INVALID_QUERY' },
        { status: 400 }
      )
    }

    return HttpResponse.json({
      success: true,
      data: {
        ...mockAiStatsQueryResponse,
        query: body.query,
      },
    })
  }),

  http.get(`${BASE_URL}/api/v1/ai-stats/history`, ({ request }) => {
    const authHeader = request.headers.get('Authorization')
    if (!authHeader || !authHeader.startsWith('Bearer ')) {
      return HttpResponse.json(
        { success: false, message: '인증이 필요합니다', code: 'UNAUTHORIZED' },
        { status: 401 }
      )
    }

    return HttpResponse.json({
      success: true,
      data: mockAiStatsHistory,
    })
  }),

  http.get(`${BASE_URL}/api/v1/ai-stats/suggestions`, ({ request }) => {
    const authHeader = request.headers.get('Authorization')
    if (!authHeader || !authHeader.startsWith('Bearer ')) {
      return HttpResponse.json(
        { success: false, message: '인증이 필요합니다', code: 'UNAUTHORIZED' },
        { status: 401 }
      )
    }

    return HttpResponse.json({
      success: true,
      data: mockAiStatsSuggestions,
    })
  }),

  // Auth handlers
  http.post(`${BASE_URL}/api/v1/admin/auth/login`, async ({ request }) => {
    const body = (await request.json()) as { email: string; password: string }

    if (body.email === 'admin@test.com' && body.password === 'password123') {
      return HttpResponse.json({
        success: true,
        data: {
          status: 'OTP_REQUIRED',
          tempToken: 'test-temp-token-12345',
          message: 'OTP 인증이 필요합니다',
        },
      })
    }

    return HttpResponse.json(
      {
        success: false,
        message: '이메일 또는 비밀번호가 올바르지 않습니다',
        code: 'INVALID_CREDENTIALS',
      },
      { status: 401 }
    )
  }),

  http.post(`${BASE_URL}/api/v1/admin/auth/login/otp`, async ({ request }) => {
    const body = (await request.json()) as { tempToken: string; otpCode: string }

    if (body.tempToken === 'test-temp-token-12345' && body.otpCode === '123456') {
      return HttpResponse.json({
        success: true,
        data: {
          accessToken: 'test-access-token',
          refreshToken: 'test-refresh-token',
          expiresIn: 1800,
        },
      })
    }

    return HttpResponse.json(
      {
        success: false,
        message: 'OTP 코드가 올바르지 않습니다',
        code: 'INVALID_OTP',
      },
      { status: 401 }
    )
  }),

  http.post(`${BASE_URL}/api/v1/admin/auth/logout`, () => {
    return HttpResponse.json({ success: true })
  }),

  http.post(`${BASE_URL}/api/v1/admin/auth/refresh`, async ({ request }) => {
    const body = (await request.json()) as { refreshToken: string }

    if (body.refreshToken === 'test-refresh-token') {
      return HttpResponse.json({
        success: true,
        data: {
          accessToken: 'new-access-token',
          refreshToken: 'new-refresh-token',
          expiresIn: 1800,
        },
      })
    }

    return HttpResponse.json(
      { success: false, code: 'TOKEN_EXPIRED' },
      { status: 401 }
    )
  }),

  // User management handlers
  http.get(`${BASE_URL}/api/v1/admin/users`, ({ request }) => {
    const url = new URL(request.url)
    const page = parseInt(url.searchParams.get('page') || '0')
    const size = parseInt(url.searchParams.get('size') || '10')
    const status = url.searchParams.get('status')

    let filteredUsers = [...mockUsers]
    if (status) {
      filteredUsers = filteredUsers.filter(u => u.status === status)
    }

    return HttpResponse.json({
      success: true,
      data: {
        users: filteredUsers,
        pageInfo: {
          page,
          size,
          totalElements: filteredUsers.length,
          totalPages: 1,
          hasNext: false,
          hasPrevious: false,
        },
      },
    })
  }),

  http.get(`${BASE_URL}/api/v1/admin/users/:id`, ({ params }) => {
    const user = mockUsers.find(u => u.id === parseInt(params.id as string))

    if (user) {
      return HttpResponse.json({
        success: true,
        data: { ...user, reviewCount: 5, lastActivityAt: '2026-01-20T15:00:00Z' },
      })
    }

    return HttpResponse.json(
      { success: false, message: '사용자를 찾을 수 없습니다' },
      { status: 404 }
    )
  }),

  http.put(`${BASE_URL}/api/v1/admin/users/:id/status`, async ({ params, request }) => {
    const body = (await request.json()) as { status: string; reason?: string }
    const user = mockUsers.find(u => u.id === parseInt(params.id as string))

    if (user) {
      return HttpResponse.json({
        success: true,
        data: { ...user, status: body.status },
      })
    }

    return HttpResponse.json(
      { success: false, message: '사용자를 찾을 수 없습니다' },
      { status: 404 }
    )
  }),

  // Report management handlers
  http.get(`${BASE_URL}/api/v1/admin/reports`, ({ request }) => {
    const url = new URL(request.url)
    const page = parseInt(url.searchParams.get('page') || '0')
    const size = parseInt(url.searchParams.get('size') || '10')
    const status = url.searchParams.get('status')
    const targetType = url.searchParams.get('targetType')

    let filteredReports = [...mockReports]
    if (status) {
      filteredReports = filteredReports.filter(r => r.status === status)
    }
    if (targetType) {
      filteredReports = filteredReports.filter(r => r.targetType === targetType)
    }

    return HttpResponse.json({
      success: true,
      data: {
        reports: filteredReports,
        pageInfo: {
          page,
          size,
          totalElements: filteredReports.length,
          totalPages: 1,
          hasNext: false,
          hasPrevious: false,
        },
      },
    })
  }),

  http.get(`${BASE_URL}/api/v1/admin/reports/:id`, ({ params }) => {
    const report = mockReports.find(r => r.id === parseInt(params.id as string))

    if (report) {
      return HttpResponse.json({
        success: true,
        data: {
          ...report,
          processedBy: report.status !== 'PENDING' ? 1 : undefined,
          processedByName: report.status !== 'PENDING' ? '관리자' : undefined,
          processedAt: report.status !== 'PENDING' ? '2026-01-17T12:00:00Z' : undefined,
          resolutionNote: report.status !== 'PENDING' ? '처리 완료' : undefined,
          updatedAt: '2026-01-17T12:00:00Z',
        },
      })
    }

    return HttpResponse.json(
      { success: false, message: '신고를 찾을 수 없습니다' },
      { status: 404 }
    )
  }),

  http.put(`${BASE_URL}/api/v1/admin/reports/:id`, async ({ params, request }) => {
    const body = (await request.json()) as { action: string; resolutionNote?: string }
    const report = mockReports.find(r => r.id === parseInt(params.id as string))

    if (!report) {
      return HttpResponse.json(
        { success: false, message: '신고를 찾을 수 없습니다' },
        { status: 404 }
      )
    }

    if (report.status !== 'PENDING') {
      return HttpResponse.json(
        { success: false, message: '이미 처리된 신고입니다' },
        { status: 400 }
      )
    }

    const newStatus = body.action === 'RESOLVE' ? 'RESOLVED' : 'REJECTED'

    return HttpResponse.json({
      success: true,
      data: {
        ...report,
        status: newStatus,
        processedBy: 1,
        processedByName: '테스트 관리자',
        processedAt: new Date().toISOString(),
        resolutionNote: body.resolutionNote,
        updatedAt: new Date().toISOString(),
      },
    })
  }),
]

export {
  mockAdmin,
  mockUsers,
  mockReports,
  mockAiStatsQueryResponse,
  mockAiStatsHistory,
  mockAiStatsSuggestions
}
