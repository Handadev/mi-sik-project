# admin-front-service CLAUDE.md

## 1. 서비스 개요

| 항목 | 내용 |
|------|------|
| 서비스명 | admin-front-service |
| 역할 | 관리자용 대시보드 - AI 통계, 사용자/콘텐츠 관리 |
| 아키텍처 | Next.js 16+ (App Router, RSC) |
| 포트 | 3001 (기본) |

## 2. 기술 스택

| 기술 | 용도 |
|------|------|
| Next.js 16+ | React 기반 풀스택 프레임워크 |
| TypeScript | 타입 안정성 |
| Tailwind CSS | 스타일링 |
| shadcn/ui | UI 컴포넌트 라이브러리 |
| React Query (TanStack Query) | 서버 상태 관리 |
| @tanstack/react-virtual | 리스트 가상화 (사용자/리뷰 목록) |
| Recharts / ECharts | 동적 차트 렌더링 |
| Monaco Editor | 고급 텍스트 입력 (선택) |

## 3. 디렉토리 구조

```
admin-front-service/
├── app/
│   ├── (auth)/
│   │   └── login/page.tsx           # 관리자 로그인 (OTP)
│   ├── (dashboard)/
│   │   ├── page.tsx                 # 대시보드 (서비스 현황)
│   │   ├── ai-stats/
│   │   │   └── page.tsx             # AI 통계 질의 (핵심 기능)
│   │   ├── users/
│   │   │   ├── page.tsx             # 사용자 목록
│   │   │   └── [id]/page.tsx        # 사용자 상세
│   │   ├── restaurants/
│   │   │   ├── page.tsx             # 레스토랑 목록
│   │   │   └── [id]/page.tsx        # 레스토랑 상세/수정
│   │   ├── reviews/
│   │   │   ├── page.tsx             # 리뷰 목록
│   │   │   └── [id]/page.tsx        # 리뷰 상세
│   │   ├── reports/
│   │   │   ├── page.tsx             # 신고 목록
│   │   │   └── [id]/page.tsx        # 신고 처리
│   │   ├── crawling/
│   │   │   └── page.tsx             # 크롤링 상태 모니터링
│   │   └── settings/
│   │       └── page.tsx             # 시스템 설정
│   ├── layout.tsx
│   └── globals.css
├── components/
│   ├── ai-stats/
│   │   ├── QueryInput.tsx           # 자연어 입력 컴포넌트
│   │   ├── DynamicChart.tsx         # 동적 차트 렌더러
│   │   ├── QueryHistory.tsx         # 질의 히스토리
│   │   └── SuggestedQueries.tsx     # 추천 질문
│   ├── dashboard/
│   │   ├── StatsCard.tsx            # 통계 카드
│   │   ├── RecentActivity.tsx       # 최근 활동
│   │   └── QuickActions.tsx         # 빠른 작업
│   ├── common/
│   │   ├── DataTable.tsx            # 데이터 테이블
│   │   ├── Pagination.tsx           # 페이지네이션
│   │   ├── SearchInput.tsx          # 검색 입력
│   │   └── StatusBadge.tsx          # 상태 뱃지
│   └── layout/
│       ├── AdminHeader.tsx          # 헤더
│       ├── AdminSidebar.tsx         # 사이드바
│       └── AdminLayout.tsx          # 레이아웃
└── lib/
    ├── api/
    │   ├── admin.ts                 # 관리 API
    │   └── ai-stats.ts              # AI 통계 API
    └── hooks/
        └── useAIStats.ts            # AI 통계 훅
```

## 4. 주요 페이지

### 4.1 로그인 (OTP 2단계 인증)

```
Step 1: 이메일 + 비밀번호 입력
        ↓
Step 2: OTP 6자리 입력 (Google Authenticator)
        ↓
JWT 발급 → 대시보드 이동
```

**회원가입 시 OTP 등록**
- QR코드 표시 (스캔 → Google Authenticator 등록)
- OTP 검증 후 등록 완료

### 4.2 대시보드

- 서비스 현황 요약 (사용자 수, 리뷰 수, 맛집 수)
- 최근 활동 로그
- 빠른 작업 버튼

### 4.3 AI 통계 질의 (핵심 기능)

```
┌────────────────────────────────────────────────────────────────────────┐
│  📊 AI 통계 분석                                                        │
├────────────────────────────────────────────────────────────────────────┤
│  ┌────────────────────────────────────────────────────────────────┐   │
│  │ 💬 무엇이 궁금하신가요?                                         │   │
│  │ ┌────────────────────────────────────────────────────────────┐ │   │
│  │ │ 이번달 리뷰가 많이 달린 음식점 10개를 그래프로 보여줘       │ │   │
│  │ └────────────────────────────────────────────────────────────┘ │   │
│  │                                                    [분석하기] │   │
│  └────────────────────────────────────────────────────────────────┘   │
│                                                                        │
│  ┌─ 추천 질문 ─────────────────────────────────────────────────────┐   │
│  │ • 최근 일주일 신규 가입자 수 추이                               │   │
│  │ • 카테고리별 음식점 분포                                        │   │
│  │ • 이번달 평점 4.5 이상 음식점 목록                              │   │
│  └────────────────────────────────────────────────────────────────┘   │
│                                                                        │
│  ┌─ 분석 결과 ─────────────────────────────────────────────────────┐   │
│  │  📈 [DynamicChart 렌더링 영역]                                  │   │
│  └────────────────────────────────────────────────────────────────┘   │
└────────────────────────────────────────────────────────────────────────┘
```

### 4.4 사용자/콘텐츠 관리

- 데이터 테이블 (정렬, 필터, 검색)
- 상태 변경 (ACTIVE, SUSPENDED, DELETED)
- 상세 보기/수정

### 4.5 신고 처리

- 신고 목록 (PENDING, RESOLVED, DISMISSED)
- 신고 상세 (신고 사유, 대상 콘텐츠)
- 처리 (승인/기각 + 관리자 메모)

## 5. 동적 차트 렌더러 (DynamicChart)

```tsx
interface ChartSpec {
  chartType: 'bar' | 'line' | 'pie' | 'doughnut' | 'radar' | 'heatmap';
  title: string;
  data: {
    labels: string[];
    datasets: Array<{
      label: string;
      data: number[];
      backgroundColor?: string | string[];
    }>;
  };
  options?: Record<string, unknown>;
}

const DynamicChart: React.FC<{ spec: ChartSpec }> = ({ spec }) => {
  switch (spec.chartType) {
    case 'bar':
      return <BarChart data={spec.data} options={spec.options} />;
    case 'line':
      return <LineChart data={spec.data} options={spec.options} />;
    case 'pie':
      return <PieChart data={spec.data} options={spec.options} />;
    // ...
  }
};
```

### 5.1 지원 차트 유형

| chartType | 용도 |
|-----------|------|
| bar | 순위, 비교 |
| line | 시계열 추이 |
| pie | 분포 |
| doughnut | 분포 (변형) |
| radar | 다차원 비교 |
| heatmap | 패턴 분석 |

## 6. 비활성 타임아웃 처리

30분 비활동 시 자동 로그아웃:

```tsx
// 서버 응답: 401 + code: 'INACTIVE_TIMEOUT'
if (error.code === 'INACTIVE_TIMEOUT') {
  toast.error('30분간 활동이 없어 자동 로그아웃되었습니다');
  router.push('/login');
}
```

## 7. 성능 최적화

### 7.1 차트 컴포넌트 Lazy Loading

```typescript
const DynamicChart = dynamic(
  () => import('@/components/ai-stats/DynamicChart'),
  { ssr: false, loading: () => <ChartSkeleton /> }
)
```

### 7.2 리스트 가상화 (대용량 테이블)

```tsx
import { useVirtualizer } from '@tanstack/react-virtual'

// 사용자/리뷰 목록이 50개 이상일 때 가상화 적용
```

### 7.3 데이터 테이블 최적화

- 서버사이드 페이지네이션
- 디바운스 검색
- 필터 URL 반영

## 8. 보안

### 8.1 관리자 JWT 정책

| 항목 | 설정 |
|------|------|
| Access Token 만료 | 30분 |
| Refresh Token 만료 | 1일 |
| 비활성 타임아웃 | 30분 |

### 8.2 OTP 처리

- 로그인 시 OTP 입력 폼 표시
- 6자리 숫자 입력 (30초마다 갱신)
- 3회 실패 시 재로그인 필요

## 9. 테스트 규칙

### 9.1 테스트 도구

| 도구 | 용도 |
|------|------|
| Jest | 단위 테스트 |
| React Testing Library | 컴포넌트 테스트 |
| Playwright | E2E 테스트 |

### 9.2 테스트 항목

- [ ] OTP 로그인 플로우
- [ ] AI 통계 질의 및 차트 렌더링
- [ ] 데이터 테이블 정렬/필터/페이징
- [ ] 상태 변경 (사용자/콘텐츠)
- [ ] 비활성 타임아웃 동작
- [ ] 신고 처리 플로우

## 10. 개발 시 주의사항

1. **차트 SSR 비활성화**: Recharts/ECharts는 `ssr: false` 필수
2. **데이터 테이블 성능**: 서버사이드 페이지네이션 사용
3. **OTP 입력**: 숫자만 허용, 자동 포커스 이동
4. **관리자 권한**: 역할별 UI 요소 표시/숨김
5. **감사 로그**: 중요 작업 시 확인 모달 표시

## 11. 환경 변수

| 변수명 | 설명 |
|--------|------|
| `NEXT_PUBLIC_API_URL` | 백엔드 API URL |
| `NEXTAUTH_URL` | NextAuth URL |
| `NEXTAUTH_SECRET` | NextAuth 시크릿 |
| `ADMIN_SERVICE_URL` | admin-service URL |
| `STATS_SERVICE_URL` | admin-statistics-agent-service URL |

## 12. Skills 및 MCP 활용 (필수)

프론트엔드 개발 시 다음 도구들을 **적극적으로 활용**하세요.

### 12.1 vercel-react-best-practices Skill

React/Next.js 코드 작성, 리뷰, 리팩토링 시 반드시 활용합니다.

**적용 시점:**
- React 컴포넌트 작성/수정
- Next.js 페이지 및 라우팅 구현
- 데이터 페칭 로직 구현
- 번들 최적화 및 성능 개선

**사용 방법:**
```
/vercel-react-best-practices
```

**주요 가이드라인:**
- `.claude/skills/vercel-react-best-practices/rules/` 디렉토리 참조
- Server Components vs Client Components 선택 기준
- React.cache(), Suspense, Dynamic Imports 활용

### 12.2 web-design-guidelines Skill

UI 코드가 웹 인터페이스 가이드라인을 준수하는지 검토합니다.

**적용 시점:**
- UI 컴포넌트 구현 완료 후
- 접근성(A11y) 검토 필요 시
- UX 패턴 검토 필요 시

**사용 방법:**
```
/web-design-guidelines
```

**검토 항목:**
- 접근성 (aria-label, 키보드 내비게이션, 포커스 관리)
- 반응형 디자인
- 시맨틱 HTML
- 사용자 경험 패턴

### 12.3 Stitch MCP (UI 디자인 생성)

새로운 페이지나 컴포넌트 디자인이 필요할 때 AI 기반 UI 생성 도구를 활용합니다.

**적용 시점:**
- 새 페이지 디자인 시작 (대시보드, AI 통계 페이지 등)
- UI 프로토타입 필요
- 차트/테이블 레이아웃 디자인

**주요 도구:**
| 도구 | 설명 |
|------|------|
| `mcp__stitch__create_project` | 새 UI 프로젝트 생성 |
| `mcp__stitch__list_projects` | 프로젝트 목록 조회 |
| `mcp__stitch__generate_screen_from_text` | 텍스트 프롬프트로 디자인 생성 |

**예시 프롬프트:**
```
"관리자 대시보드 - 통계 카드 4개, 차트 영역, 최근 활동 테이블. 데스크톱 레이아웃"
```

> **⚠️ 토큰 만료 시:** `./scripts/refresh-stitch-token.sh` 실행 후 Claude Code 재시작

---

## 13. 참조 문서

| 문서 | 경로 |
|------|------|
| 프론트엔드 구조 | `docs/prd/06-frontend.md` - 6.1.2 |
| AI 통계 UI | `docs/prd/03-architecture.md` - 3.3.6, 3.3.9 |
| 관리자 인증 | `docs/prd/03-architecture.md` - 3.3.5 |
| 보안 요구사항 | `docs/prd/08-requirements.md` - 8.2.4 |
