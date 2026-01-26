# Docker 환경 설정 가이드

claude-mat-zip 프로젝트의 Docker 환경 설정 및 사용법을 안내합니다.

## 사전 요구사항

- Docker Engine 24.0+
- Docker Compose v2.20+

버전 확인:
```bash
docker --version
docker compose version
```

## 빠른 시작

### 1. 환경 변수 설정

```bash
# 프로젝트 루트에서 실행
cp .env.example .env
```

필요에 따라 `.env` 파일의 값을 수정하세요.

### 2. 컨테이너 실행

```bash
# 개발 환경 실행
docker compose up -d

# 로그 확인
docker compose logs -f
```

### 3. 서비스 상태 확인

```bash
docker compose ps
```

## 서비스 구성

| 서비스 | 이미지 | 포트 | 설명 |
|--------|--------|------|------|
| mariadb | mariadb:11.4 | 3306 | 사용자, 리뷰, 관리자 데이터 |
| mongodb | mongo:7.0 | 27017 | 레스토랑, 크롤링 데이터 |
| valkey | valkey/valkey:8.0-alpine | 6379 | 세션, 캐시, 검색어 |

## 개발 환경 vs 프로덕션 환경

### 개발 환경 (기본)

```bash
docker compose up -d
```

- 리소스 제한 없음
- 기본 비밀번호 사용 가능
- 재시작 정책: unless-stopped

### 프로덕션 환경

```bash
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

- 리소스 제한 적용
- 환경 변수 비밀번호 필수
- 재시작 정책: always
- 로그 로테이션 설정

## 데이터베이스 접속

### MariaDB

```bash
# CLI 접속
docker exec -it matzip-mariadb mariadb -u root -p

# 또는 호스트에서 직접 접속
mariadb -h localhost -P 3306 -u root -p
```

### MongoDB

```bash
# CLI 접속
docker exec -it matzip-mongodb mongosh -u root -p

# 또는 호스트에서 직접 접속
mongosh "mongodb://root:matzip123@localhost:27017"
```

### Valkey (Redis CLI 호환)

```bash
# CLI 접속
docker exec -it matzip-valkey valkey-cli -a matzip123

# 또는 redis-cli 사용
redis-cli -h localhost -p 6379 -a matzip123
```

## 초기화 스크립트

### MariaDB

`docker/mariadb/init/` 디렉토리의 SQL 파일들이 알파벳 순으로 실행됩니다:

1. `01_create_databases.sql` - 데이터베이스 생성
2. `02_matzip_user.sql` - 사용자 테이블
3. `03_matzip_review.sql` - 리뷰 테이블
4. `04_matzip_admin.sql` - 관리자 테이블

### MongoDB

`docker/mongodb/init/init-mongo.js`가 컬렉션 및 인덱스를 생성합니다:

- restaurant (통합 레스토랑)
- blueRibbon, sikSin, michelin (CP별 데이터)
- 크롤링 임시 컬렉션

## 데이터 관리

### 볼륨 확인

```bash
docker volume ls | grep matzip
```

### 데이터 백업

```bash
# MariaDB 백업
docker exec matzip-mariadb mariadb-dump -u root -p --all-databases > backup.sql

# MongoDB 백업
docker exec matzip-mongodb mongodump --out /data/backup
docker cp matzip-mongodb:/data/backup ./mongodb-backup
```

### 데이터 초기화

```bash
# 주의: 모든 데이터가 삭제됩니다
docker compose down -v
docker compose up -d
```

## 네트워크

모든 서비스는 `matzip-network` 브릿지 네트워크에서 통신합니다.

```bash
# 네트워크 확인
docker network inspect matzip-network
```

서비스 간 통신 시 컨테이너 이름 사용:
- `mariadb:3306`
- `mongodb:27017`
- `valkey:6379`

## 문제 해결

### 포트 충돌

```bash
# 사용 중인 포트 확인
lsof -i :3306
lsof -i :27017
lsof -i :6379

# .env에서 포트 변경
MARIADB_PORT=3307
```

### 헬스체크 실패

```bash
# 헬스 상태 확인
docker inspect --format='{{.State.Health.Status}}' matzip-mariadb

# 로그 확인
docker compose logs mariadb
```

### 초기화 스크립트 재실행

초기화 스크립트는 볼륨이 비어있을 때만 실행됩니다:

```bash
# 특정 서비스 볼륨만 삭제 후 재생성
docker compose down
docker volume rm matzip-mariadb-data
docker compose up -d mariadb
```

## 유용한 명령어

```bash
# 모든 컨테이너 중지
docker compose stop

# 특정 서비스만 재시작
docker compose restart mariadb

# 리소스 사용량 확인
docker stats

# 로그 실시간 확인 (최근 100줄부터)
docker compose logs -f --tail=100

# 컨테이너 쉘 접속
docker exec -it matzip-mariadb bash
```
