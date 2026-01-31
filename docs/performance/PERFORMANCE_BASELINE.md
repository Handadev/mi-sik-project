# Performance Baseline

Phase 8 최적화 작업의 성능 목표 및 측정 기준을 정의합니다.

---

## 1. API 성능 목표

### 1.1 응답 시간 목표

| 지표 | 목표값 | 설명 |
|------|--------|------|
| p50 | < 100ms | 중앙값 응답 시간 |
| p95 | < 200ms | 95% 요청 응답 시간 |
| p99 | < 500ms | 99% 요청 응답 시간 |
| Max | < 2000ms | 최대 응답 시간 (서킷브레이커 트리거 전) |

### 1.2 처리량 목표

| 지표 | 목표값 | 설명 |
|------|--------|------|
| RPS (Requests/sec) | > 500 | 초당 처리 요청 수 |
| Concurrent Users | > 100 | 동시 사용자 수 |
| Error Rate | < 1% | 5xx 에러 비율 |

### 1.3 엔드포인트별 목표

| 엔드포인트 | p50 | p95 | p99 | 비고 |
|------------|-----|-----|-----|------|
| GET /api/v1/restaurants | < 50ms | < 100ms | < 200ms | 캐시 히트 시 |
| GET /api/v1/restaurants/{id} | < 30ms | < 80ms | < 150ms | 캐시 히트 시 |
| GET /api/v1/restaurants/nearby | < 100ms | < 200ms | < 400ms | H3 인덱스 활용 |
| GET /api/v1/restaurants/search | < 100ms | < 200ms | < 500ms | 텍스트 검색 |
| POST /api/v1/auth/login | < 100ms | < 200ms | < 500ms | JWT 생성 포함 |
| GET /api/v1/reviews | < 50ms | < 100ms | < 200ms | 페이지네이션 |
| POST /api/v1/reviews | < 150ms | < 300ms | < 600ms | 평점 집계 이벤트 |

---

## 2. 프론트엔드 성능 목표 (Core Web Vitals)

### 2.1 주요 지표

| 지표 | 목표값 | Good 기준 | 설명 |
|------|--------|-----------|------|
| FCP (First Contentful Paint) | < 1.5s | < 1.8s | 첫 콘텐츠 렌더링 |
| LCP (Largest Contentful Paint) | < 2.5s | < 2.5s | 가장 큰 콘텐츠 렌더링 |
| TTI (Time to Interactive) | < 3.0s | < 3.8s | 상호작용 가능 시점 |
| CLS (Cumulative Layout Shift) | < 0.1 | < 0.1 | 레이아웃 이동 점수 |
| INP (Interaction to Next Paint) | < 200ms | < 200ms | 상호작용 응답 시간 |

### 2.2 번들 크기 목표

| 항목 | 목표값 | 설명 |
|------|--------|------|
| Initial JS | < 200KB | 초기 JavaScript 번들 (gzip) |
| Initial CSS | < 50KB | 초기 CSS 번들 (gzip) |
| Total Page Weight | < 1MB | 전체 페이지 리소스 |

---

## 3. 캐시 성능 목표

### 3.1 캐시 히트율

| 캐시 계층 | 목표 히트율 | TTL | 대상 데이터 |
|-----------|-------------|-----|-------------|
| Hot | > 90% | 5분 | Rate Limit, JWT 검증 |
| Warm | > 80% | 30분 | 사용자 프로필, 레스토랑 상세 |
| Cold | > 70% | 2시간 | 인기 목록, 지역 캐시 |

### 3.2 Redis 성능

| 지표 | 목표값 | 설명 |
|------|--------|------|
| GET Latency | < 1ms | 캐시 조회 |
| SET Latency | < 2ms | 캐시 저장 |
| Connection Pool | 10-50 | 커넥션 풀 크기 |

---

## 4. 데이터베이스 성능 목표

### 4.1 MariaDB (user-service, review-service)

| 지표 | 목표값 | 설명 |
|------|--------|------|
| Query Response (p95) | < 50ms | 단순 쿼리 |
| Complex Query (p95) | < 200ms | JOIN 포함 쿼리 |
| Connection Pool | 10-20 | 커넥션 풀 크기 |

### 4.2 MongoDB (restaurant-service)

| 지표 | 목표값 | 설명 |
|------|--------|------|
| Find (p95) | < 30ms | 인덱스 사용 쿼리 |
| Aggregation (p95) | < 100ms | 집계 파이프라인 |
| Geo Query (p95) | < 50ms | 2dsphere 인덱스 활용 |

---

## 5. 측정 도구

### 5.1 백엔드 부하 테스트

- **k6**: 주요 부하 테스트 도구
- **Grafana**: 메트릭 시각화
- **Prometheus**: 메트릭 수집

### 5.2 프론트엔드 성능 측정

- **Lighthouse**: Core Web Vitals 측정
- **Chrome DevTools**: 네트워크, 렌더링 분석
- **WebPageTest**: 실제 환경 테스트

### 5.3 모니터링

- **Spring Actuator**: 애플리케이션 메트릭
- **Micrometer**: 메트릭 표준화

---

## 6. 부하 테스트 시나리오

### 6.1 Smoke Test
- 목적: 기본 기능 검증
- 부하: 1-5 VUs, 1분
- 조건: 에러율 0%

### 6.2 Load Test
- 목적: 정상 부하 처리량 검증
- 부하: 50 VUs, 10분
- 조건: p95 < 200ms, 에러율 < 1%

### 6.3 Stress Test
- 목적: 한계점 확인
- 부하: 100-500 VUs, 15분 (점진적 증가)
- 조건: 시스템 안정성 유지

### 6.4 Spike Test
- 목적: 급격한 트래픽 대응 검증
- 부하: 10 → 200 → 10 VUs
- 조건: 복구 시간 < 30초

---

## 7. 측정 체크리스트

### Phase 8 시작 전 (Baseline)
- [ ] k6 부하 테스트 실행 후 현재 성능 기록
- [ ] Lighthouse 점수 기록
- [ ] 캐시 히트율 측정 (없는 상태)
- [ ] DB 쿼리 실행 시간 측정

### Phase 8 완료 후 (Target)
- [ ] k6 부하 테스트 재실행
- [ ] Lighthouse 점수 재측정
- [ ] 캐시 히트율 확인
- [ ] 성능 개선율 문서화

---

## 8. 참고 자료

- [Google Web Vitals](https://web.dev/vitals/)
- [k6 Documentation](https://k6.io/docs/)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
