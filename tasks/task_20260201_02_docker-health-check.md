# 작업 일지 - 2026-02-01

## 작업 목표
- Docker Compose 환경에서 모든 서비스가 정상적으로 올라가는지 검증
- DB/캐시 연결 문제 해결

## 문제 분석

### 현재 아키텍처
```
외부 Docker Compose (doc/docker/)          본 프로젝트 Docker Compose
┌─────────────────────────────────┐        ┌─────────────────────────────────┐
│  mariadb_compose.yml            │        │  docker-compose.yml             │
│  ├─ mariadb (3306)              │◄──────►│  ├─ gateway-service             │
│                                 │        │  ├─ user-service                │
│  mongo_compose.yml              │        │  ├─ restaurant-service          │
│  ├─ docker-mongo-1 (27017)      │◄──────►│  ├─ review-service              │
│                                 │        │  ├─ crawling-service            │
│  valkey_compose.yml             │        │  ├─ admin-service               │
│  ├─ valkey (6379)               │◄──────►│  ├─ stats-service               │
│                                 │        │  ├─ me-sik-front-service        │
│  Network: docker_default        │        │  └─ admin-front-service         │
└─────────────────────────────────┘        │                                 │
                                           │  Networks:                      │
                                           │  ├─ matzip-network (내부)       │
                                           │  └─ docker_default (외부 연결)  │
                                           └─────────────────────────────────┘
```

### 발견된 문제점

| 문제 | 영향 서비스 | 설명 |
|------|------------|------|
| docker_default 네트워크 미존재 | 전체 | 외부 네트워크로 선언되어 있으나 생성 안됨 |
| 호스트 설정 불일치 | crawling, admin, stats | `host.docker.internal` 사용 (다른 서비스와 다름) |
| MongoDB 컨테이너명 하드코딩 | restaurant-service | `docker-mongo-1`로 고정됨 |
| 외부 DB 컨테이너 미실행 | 전체 | 외부 compose 파일 미실행 시 연결 실패 |

### 서비스별 DB/캐시 연결 설정 현황 (Phase 2 수정 후)

| 서비스 | MariaDB | MongoDB | Valkey | 네트워크 |
|--------|---------|---------|--------|----------|
| gateway-service | - | - | `valkey` | matzip-network + docker_default |
| user-service | `mariadb` | - | `valkey` | matzip-network + docker_default |
| restaurant-service | - | `${MONGODB_HOST:-docker-mongo-1}` | `valkey` | matzip-network + docker_default |
| review-service | `mariadb` | - | `valkey` | matzip-network + docker_default |
| crawling-service | - | `${MONGODB_HOST:-docker-mongo-1}` | `${VALKEY_HOST:-valkey}` | matzip-network + docker_default |
| admin-service | `${MARIADB_HOST:-mariadb}` | - | `${VALKEY_HOST:-valkey}` | matzip-network + docker_default |
| stats-service | - | - | `${VALKEY_HOST:-valkey}` | matzip-network + docker_default |

---

## 작업 내역

### [x] Phase 1: 외부 인프라 확인 (2026-02-01 완료)

#### 1-1: 외부 Docker Compose 확인
- [x] 1. 외부 docker-compose 파일 위치 및 내용 확인 → `/Users/handa/Desktop/project/personal/doc/docker`
- [x] 2. 외부 컨테이너 실행 상태 확인 → mariadb, docker-mongo-1, valkey 모두 Up 상태
- [x] 3. docker_default 네트워크 존재 여부 확인 → 존재함

#### 1-2: 네트워크 연결 검증
- [x] 1. 외부 컨테이너들이 docker_default 네트워크에 연결되어 있는지 확인 → 모두 연결됨
- [x] 2. 컨테이너명 확인 (mariadb, docker-mongo-1, valkey) → 예상대로 일치

**Phase 1 검증 결과:**
- 외부 인프라 컨테이너 3개 모두 정상 실행 중 (Up 3~6 days)
- 프로젝트 서비스 4개 healthy 상태: gateway, user, restaurant, review
- docker_default, matzip-network 네트워크 모두 정상

### [x] Phase 2: docker-compose.yml 수정 (2026-02-01 완료)

#### 2-1: 호스트 설정 통일
- [x] 1. 모든 서비스의 DB/캐시 호스트 설정 일관성 검토
- [x] 2. 환경변수 기반으로 유연하게 설정 가능하도록 수정
- [x] 3. MongoDB 컨테이너명 환경변수화

#### 2-2: 네트워크 설정 수정
- [x] 1. docker_default 네트워크 연결 방식 검토
- [x] 2. 필요시 네트워크 설정 수정

**Phase 2 수정 내역:**
| 서비스 | 변경 전 | 변경 후 |
|--------|---------|---------|
| crawling-service | `MONGODB_HOST: host.docker.internal`, `VALKEY_HOST: host.docker.internal`, docker_default 미연결 | `MONGODB_HOST: docker-mongo-1`, `VALKEY_HOST: valkey`, docker_default 연결 |
| admin-service | `MARIADB_HOST: host.docker.internal`, `VALKEY_HOST: host.docker.internal`, docker_default 미연결 | `MARIADB_HOST: mariadb`, `VALKEY_HOST: valkey`, docker_default 연결 |
| stats-service | `VALKEY_HOST: host.docker.internal`, docker_default 미연결 | `VALKEY_HOST: valkey`, docker_default 연결 |
| restaurant-service | MongoDB URI에 `docker-mongo-1` 하드코딩 | `${MONGODB_HOST:-docker-mongo-1}:${MONGODB_PORT:-27017}` 환경변수화 |

### [x] Phase 3: 서비스별 헬스체크 (2026-02-01 완료)

#### 3-1: 인프라 서비스 검증
- [x] 1. MariaDB 연결 테스트 → SELECT 1 응답 확인
- [x] 2. MongoDB 연결 테스트 → ping ok 응답 확인
- [x] 3. Valkey 연결 테스트 → PONG 응답 확인
- [x] 4. Mailpit 추가 시작 → admin-service mail 헬스체크용

#### 3-2: 애플리케이션 서비스 검증
- [x] 1. gateway-service 기동 확인 → healthy (8080)
- [x] 2. user-service 기동 확인 → healthy (8081, 9091)
- [x] 3. restaurant-service 기동 확인 → healthy (8082, 9092)
- [x] 4. review-service 기동 확인 → healthy (8083, 9093)
- [x] 5. crawling-service 기동 확인 → healthy (8086)
- [x] 6. admin-service 기동 확인 → healthy (8084)
- [x] 7. stats-service 기동 확인 → healthy (8085)

#### 3-3: 프론트엔드 서비스 검증
- [x] 1. me-sik-front-service 기동 확인 → HTTP 200 (3000)
- [x] 2. admin-front-service 기동 확인 → HTTP 307 (3001, 로그인 리다이렉트)

**Phase 3 수정 내역:**

| 파일 | 변경 내용 |
|------|----------|
| `.env` | MONGODB_DATABASE: matzip → matZip (대소문자 수정) |
| `crawling-service/Dockerfile` | libasound2 → libasound2t64 (Ubuntu 24.04 호환) |
| `admin-service/Dockerfile` | eclipse-temurin:21-jdk-alpine → 21-jdk (gRPC protoc 빌드 호환) |
| `admin-service/Dockerfile` | proto 파일 복사 추가 (COPY proto /proto) |
| `admin-statistics-agent-service/Dockerfile` | eclipse-temurin:21-jdk-alpine → 21-jdk |
| `admin-statistics-agent-service/Dockerfile` | proto 경로 수정 (COPY proto /proto) |
| `docker-compose.yml` | stats-service에 MariaDB 환경변수 추가 |

**추가 작업:**
- `matzip_admin` 데이터베이스 생성 (MariaDB)
- `mesik` 데이터베이스 생성 (MariaDB)
- mailpit 컨테이너 시작 (docker_default 네트워크)

### [x] Phase 4: 종합 검증

#### 4-0: RDB 테이블 검증 및 생성
- [x] 1. matzip_user 데이터베이스 테이블 확인 → users, refresh_tokens, favorites 존재
- [x] 2. matzip_review 데이터베이스 테이블 생성 → reviews, review_images, review_likes, reports
- [x] 3. matzip_admin 데이터베이스 테이블 생성 → admins, admin_login_history

#### 4-1: E2E 연결 테스트
- [x] 1. Gateway → User Service API 호출 | 53d43ee
- [x] 2. Gateway → Restaurant Service API 호출 (categories, nearby 정상 응답)
- [x] 3. Gateway → Review Service API 호출 (라우팅 수정 포함)
- [x] 4. 프론트엔드 → Gateway 연결 확인 (HTTP 200, CORS 정상)

**라우팅 수정사항:**
- `/api/v1/restaurants/*/reviews/**` 경로를 review-service로 라우팅하는 규칙 추가
- 기존 `/api/v1/restaurants/**` 보다 먼저 매칭되도록 순서 조정

---

## 검증 명령어

### 네트워크 확인
```bash
# docker_default 네트워크 확인
docker network ls | grep docker_default

# 네트워크에 연결된 컨테이너 확인
docker network inspect docker_default

# 외부 컨테이너 실행 상태
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
```

### 서비스 헬스체크
```bash
# 전체 서비스 상태
docker compose ps

# 개별 서비스 로그
docker compose logs -f [service-name]

# Actuator 헬스체크
curl http://localhost:8080/actuator/health  # gateway
curl http://localhost:8081/actuator/health  # user
curl http://localhost:8082/actuator/health  # restaurant
curl http://localhost:8083/actuator/health  # review
```

### DB/캐시 연결 테스트
```bash
# MariaDB
docker exec mariadb mysql -u root -phandaDev!1 -e "SELECT 1"

# MongoDB
docker exec docker-mongo-1 mongosh -u handa -p handaDev!1 --authenticationDatabase admin --eval "db.runCommand({ping:1})"

# Valkey
docker exec valkey valkey-cli -a handaDev!1 PING
```

---

## 메모
- 외부 Docker Compose 경로: `/Users/handa/Desktop/project/personal/doc/docker`
- 외부 compose 파일들: mariadb_compose.yml, mongo_compose.yml, valkey_compose.yml
- 비밀번호: handaDev!1 (개발 환경)
- 우선 외부 인프라 상태부터 확인 필요
