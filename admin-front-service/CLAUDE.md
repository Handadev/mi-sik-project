# admin-front-service

## 빌드 및 실행

```bash
npm run dev                          # 개발 서버 (포트 3001)
npm run build                        # 프로덕션 빌드
npm test                             # Jest 테스트
npm run lint                         # ESLint
```

| 항목 | 값 |
|------|-----|
| 포트 | 3001 |
| 아키텍처 | Next.js 16+ (App Router, RSC) |

## 주요 의존성

| 의존성 | 용도 |
|--------|------|
| Next.js 16+ | 풀스택 프레임워크 |
| TypeScript | 타입 안정성 |
| shadcn/ui | UI 컴포넌트 |
| Recharts / ECharts | 동적 차트 |
| React Query (TanStack) | 서버 상태 관리 |

## 패키지 구조

```
src/
├── app/
│   ├── login/               OTP 2단계 로그인
│   ├── (dashboard)/
│   │   ├── page.tsx         대시보드 홈
│   │   ├── ai-stats/        AI 자연어 통계 질의
│   │   ├── users/           사용자 관리
│   │   ├── restaurants/     음식점 관리
│   │   ├── reviews/         리뷰 관리
│   │   └── reports/         신고 처리
└── components/
    ├── chart/               DynamicChart (ChartSpec 렌더링)
    ├── ai-stats/            AI 질의 입력, 결과 표시
    └── layout/              어드민 레이아웃, 사이드바
```

## 코딩 규칙

### 관리자 인증 흐름

```
Step 1: 이메일 + 비밀번호 → tempToken
Step 2: tempToken + OTP 6자리 → Access Token + Refresh Token
비활성 30분 → 자동 로그아웃 (INACTIVE_TIMEOUT 에러 처리)
```

### AI 통계 질의 흐름

```
입력: "이번달 리뷰가 많은 음식점 10개를 그래프로 보여줘"
    → POST /api/v1/ai-stats/query
    → ChartSpec 응답 수신
    → DynamicChart 컴포넌트 렌더링
```

### 지원 차트 타입

| 타입 | 용도 |
|------|------|
| `bar` | 순위, 비교 |
| `line` | 시계열 추이 |
| `pie`, `doughnut` | 분포 |
| `radar` | 다차원 비교 |

### 주의사항

1. **차트 SSR**: Recharts/ECharts는 `ssr: false` 필수
2. **데이터 테이블**: 서버사이드 페이지네이션 적용
3. **OTP 입력**: 숫자만 허용, 자동 포커스 이동 구현
4. **권한별 UI**: SUPER_ADMIN, ADMIN, VIEWER 역할별 요소 표시/숨김

## 참조 문서

| 문서 | 경로 |
|------|------|
| 프론트엔드 구조 | `docs/prd/06-frontend.md` - 6.1.2 |
| AI 통계 UI | `docs/prd/03-architecture.md` - 3.3.6 |
