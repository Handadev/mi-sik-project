# admin-front-service CLAUDE.md

## Quick Reference

| 항목 | 값 |
|------|-----|
| 포트 | 3001 |
| 아키텍처 | Next.js 16+ (App Router, RSC) |
| 역할 | 관리자 대시보드 - AI 통계, 사용자/콘텐츠 관리 |

---

## 기술 스택

| 기술 | 용도 |
|------|------|
| Next.js 16+ | 풀스택 프레임워크 |
| TypeScript | 타입 안정성 |
| shadcn/ui | UI 컴포넌트 |
| Recharts / ECharts | 동적 차트 |
| React Query | 서버 상태 관리 |

---

## 주요 페이지

| 경로 | 설명 |
|------|------|
| `/login` | OTP 2단계 로그인 |
| `/` | 대시보드 |
| `/ai-stats` | AI 자연어 통계 질의 |
| `/users`, `/restaurants`, `/reviews` | 콘텐츠 관리 |
| `/reports` | 신고 처리 |

---

## AI 통계 질의

```
입력: "이번달 리뷰가 많은 음식점 10개를 그래프로 보여줘"
    ↓
Claude API Tool Use → 데이터 조회 → ChartSpec 생성
    ↓
DynamicChart 컴포넌트 렌더링
```

### 지원 차트
- `bar`: 순위, 비교
- `line`: 시계열 추이
- `pie`, `doughnut`: 분포
- `radar`: 다차원 비교

---

## 비활성 타임아웃

30분 비활동 시 자동 로그아웃:
```tsx
if (error.code === 'INACTIVE_TIMEOUT') {
  toast.error('30분간 활동이 없어 자동 로그아웃되었습니다');
  router.push('/login');
}
```

---

## 필수 Skills/MCP

### vercel-react-best-practices
```
/vercel-react-best-practices
```

### web-design-guidelines
```
/web-design-guidelines
```

### Stitch MCP
대시보드, AI 통계 페이지 디자인 시 활용

---

## 주의사항

1. **차트 SSR**: Recharts/ECharts는 `ssr: false`
2. **데이터 테이블**: 서버사이드 페이지네이션
3. **OTP 입력**: 숫자만, 자동 포커스 이동
4. **권한별 UI**: 역할에 따른 요소 표시/숨김

---

## 참조 문서

| 문서 | 경로 |
|------|------|
| 프론트엔드 구조 | `docs/prd/06-frontend.md` - 6.1.2 |
| AI 통계 UI | `docs/prd/03-architecture.md` - 3.3.6 |
