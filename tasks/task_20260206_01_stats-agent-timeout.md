# 작업 일지 - 2026-02-06

## 작업 목표
- admin-statistics-agent-service의 Claude API 호출 시 InterruptedIOException 오류 해결

## 원인 분석
- **근본 원인: Gateway의 response-timeout이 5초로 설정**되어 있었음
- Claude API 응답 시간(3~10초)이 Gateway timeout(5초)을 초과
- Gateway가 먼저 연결을 끊음 → WebFlux 구독 취소 → boundedElastic 스레드 interrupt → OkHttp InterruptedIOException
- `onErrorDropped`: 이미 cancel된 구독에 에러가 전달되어 drop됨

## 작업 내역

### [x] Phase 1: Gateway 및 Claude API 타임아웃 수정
- [x] 1. Gateway ai-stats 라우트에 response-timeout 60초 설정 (metadata)
- [x] 2. OkHttp 클라이언트에 Timeout 객체 설정 (connect: 10s, read/request: 60s, write: 30s)
- [x] 3. application.yml Claude timeout 30s → 60s 증가
- [x] 4. Reactor timeout을 OkHttp timeout + 5초 여유로 설정
- [x] 5. Gateway + Stats Service Docker 이미지 빌드 및 배포

## 수정 파일
- `gateway-service/src/.../config/RouteConfig.java` - ai-stats 라우트에 RESPONSE_TIMEOUT_ATTR 60000ms 설정
- `admin-statistics-agent-service/src/.../config/ClaudeClientConfig.java` - OkHttp Timeout 객체 설정
- `admin-statistics-agent-service/src/.../service/ClaudeServiceImpl.java` - Reactor timeout 여유 +5초
- `admin-statistics-agent-service/src/.../resources/application.yml` - timeout 30s → 60s

## 메모
- Gateway 전역 response-timeout: 5초 (다른 서비스에는 적절)
- AI 통계 라우트만 60초로 확장 (Claude API 응답 대기)
- OkHttp timeout < Reactor timeout 으로 설정하여 정상 에러 경로 보장
