# Task: Mailpit Docker 설정 및 admin-service 연결

## 메타 정보
- **생성일**: 2026-01-29
- **상태**: [x] 완료
- **우선순위**: 보통
- **관련 Phase**: 로컬 개발 환경 개선

---

## 목표

로컬 개발 환경에서 이메일 발송을 테스트할 수 있도록 Mailpit Docker 서비스를 추가하고 admin-service와 연결

---

## 작업 항목

### 1. Docker 설정
- [x] docker-compose.yml에 Mailpit 서비스 추가
  - SMTP 포트: 1025
  - Web UI 포트: 8025
  - 네트워크: matzip-network

### 2. admin-service 설정
- [x] application.yml에 spring.mail 설정 추가
  - host: localhost (로컬), mailpit (Docker 내부)
  - port: 1025
  - auth: false
  - starttls: false

### 3. 검증
- [x] Mailpit 컨테이너 실행 확인 (2026-01-30)
- [x] Web UI (localhost:8025) 접속 확인 (HTTP 200)
- [x] 이메일 발송 테스트 (SMTP → Mailpit 수신 확인)

---

## 동작 원리

1. `spring.mail.host`가 설정되면 Spring Boot auto-configuration이 `JavaMailSender` 빈 자동 생성
2. 기존 `MailConfig.java`의 MockJavaMailSender는 `@ConditionalOnProperty(matchIfMissing = true)`로 인해 비활성화됨
3. Mailpit은 SMTP 서버 역할을 하며 수신된 메일을 Web UI에서 확인 가능

---

## 검증 방법

```bash
# 1. Mailpit 실행
docker compose up mailpit -d

# 2. Web UI 확인
open http://localhost:8025

# 3. admin-service 실행 후 이메일 API 호출
# (관리자 가입 또는 이메일 인증 요청)

# 4. Mailpit Web UI에서 수신된 메일 확인
```

---

## 참고 사항

- Mailpit은 개발용 SMTP 서버로 실제 메일 발송 없이 메일 내용 확인 가능
- Docker 내부에서는 `mailpit:1025`, 로컬에서는 `localhost:1025` 사용
- 기존 MailConfig.java의 Mock은 spring.mail.host 미설정 시에만 활성화
