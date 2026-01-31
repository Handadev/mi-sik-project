# Load Tests

k6를 사용한 부하 테스트 환경입니다.

## 설치

### macOS
```bash
brew install k6
```

### Linux
```bash
sudo gpg -k
sudo gpg --no-default-keyring --keyring /usr/share/keyrings/k6-archive-keyring.gpg --keyserver hkp://keyserver.ubuntu.com:80 --recv-keys C5AD17C747E3415A3642D57D77C6C491D6AC1D69
echo "deb [signed-by=/usr/share/keyrings/k6-archive-keyring.gpg] https://dl.k6.io/deb stable main" | sudo tee /etc/apt/sources.list.d/k6.list
sudo apt-get update
sudo apt-get install k6
```

### Docker
```bash
docker pull grafana/k6
```

## 사전 준비

### 1. 결과 디렉토리 생성
```bash
mkdir -p load-tests/results
```

### 2. 서비스 실행 확인
```bash
# 로컬 서비스 상태 확인
curl http://localhost:8080/actuator/health

# Docker로 전체 서비스 실행 시
docker-compose up -d
```

### 3. 테스트 데이터 확인
테스트 사용자 계정이 생성되어 있어야 합니다:
- `test@example.com` / `Test123!@#`
- 또는 `load-tests/k6/data/users.json`에 정의된 계정들

## 사용법

### 기본 실행

```bash
# 로그인 테스트
k6 run load-tests/k6/scenarios/login.js

# 검색 테스트
k6 run load-tests/k6/scenarios/search.js

# 리뷰 테스트
k6 run load-tests/k6/scenarios/review.js
```

### 시나리오별 실행

```bash
# Smoke Test (기본 기능 검증, 3 VU, 1분)
k6 run --env SCENARIO=smoke load-tests/k6/scenarios/login.js

# Load Test (정상 부하, 50 VU, 9분)
k6 run --env SCENARIO=load load-tests/k6/scenarios/search.js

# Stress Test (한계점 테스트, 200 VU, 19분)
k6 run --env SCENARIO=stress load-tests/k6/scenarios/search.js

# Spike Test (급격한 트래픽, 10→200 VU)
k6 run --env SCENARIO=spike load-tests/k6/scenarios/search.js
```

### 환경 변수 설정

```bash
# 다른 환경에서 실행
k6 run -e BASE_URL=http://dev-api.matzip.com load-tests/k6/scenarios/login.js

# 시나리오와 환경 동시 지정
k6 run -e SCENARIO=load -e BASE_URL=http://staging-api.matzip.com load-tests/k6/scenarios/search.js
```

### Docker로 실행

```bash
# 기본 실행
docker run --rm -v $(pwd)/load-tests:/load-tests grafana/k6 run /load-tests/k6/scenarios/login.js

# 시나리오 지정
docker run --rm -v $(pwd)/load-tests:/load-tests grafana/k6 run -e SCENARIO=smoke /load-tests/k6/scenarios/login.js

# 호스트 네트워크 사용 (로컬 서비스 접근)
docker run --rm --network=host -v $(pwd)/load-tests:/load-tests grafana/k6 run /load-tests/k6/scenarios/login.js

# 결과 파일 저장
docker run --rm -v $(pwd)/load-tests:/load-tests grafana/k6 run /load-tests/k6/scenarios/login.js
# 결과는 load-tests/results/ 에 저장됨
```

## 테스트 시나리오

### 시나리오 설정

| 시나리오 | VU | 시간 | 목적 |
|----------|-----|------|------|
| smoke | 3 | 1분 | 기본 기능 검증 |
| load | 50 | 9분 | 정상 부하 테스트 |
| stress | 200 | 19분 | 한계점 테스트 |
| spike | 10→200 | 3.5분 | 급증 트래픽 테스트 |

### login.js
- 로그인 API 성능 테스트
- JWT 토큰 발급 시간 측정
- 토큰을 사용한 인증 API 테스트 (/users/me)
- 다중 사용자 풀 지원

### search.js
- 레스토랑 목록 조회
- 위치 기반 검색 (nearby)
- 키워드 검색 (확장된 키워드 풀)
- 레스토랑 상세 조회

### review.js
- 리뷰 목록 조회
- 레스토랑별 리뷰 조회
- 리뷰 작성 (인증 필요, 10% 비율)

## 성능 목표 (PRD 8.1)

| 지표 | 목표값 |
|------|--------|
| p50 응답 시간 | < 100ms |
| p95 응답 시간 | < 200ms |
| p99 응답 시간 | < 500ms |
| 에러율 | < 1% |
| 동시 접속자 | 1,000명 이상 |

## 결과 확인

테스트 완료 후 `results/` 디렉토리에 다음 파일이 생성됩니다:

- `{test}-{scenario}-summary.json`: 상세 JSON 결과
- `{test}-{scenario}-report-{timestamp}.html`: HTML 리포트

### 결과 분석
```bash
# P95 응답 시간 확인
cat load-tests/results/search-load-summary.json | jq '.metrics.http_req_duration.values["p(95)"]'

# 에러율 확인
cat load-tests/results/search-load-summary.json | jq '.metrics.http_req_failed.values.rate'

# HTML 리포트 열기
open load-tests/results/search-load-report-*.html
```

## Grafana 연동 (선택)

실시간 모니터링을 위해 Grafana + InfluxDB와 연동할 수 있습니다.

```bash
# InfluxDB로 메트릭 전송
k6 run --out influxdb=http://localhost:8086/k6 load-tests/k6/scenarios/login.js
```

## 디렉토리 구조

```
load-tests/
├── k6/
│   ├── config.js           # 공통 설정 (시나리오, 임계값, 유틸리티)
│   ├── data/
│   │   ├── users.json      # 테스트 사용자 풀
│   │   ├── restaurants.json # 테스트 레스토랑 ID
│   │   └── keywords.json   # 검색 키워드 확장
│   ├── utils/
│   │   └── report.js       # HTML/텍스트 리포트 생성
│   └── scenarios/
│       ├── login.js        # 로그인 테스트
│       ├── search.js       # 검색 테스트
│       └── review.js       # 리뷰 테스트
├── results/                # 테스트 결과 (gitignore)
└── README.md
```

## Rate Limiting 대응

Gateway는 60회/분 Rate Limiting이 설정되어 있습니다.

- 테스트 스크립트에 429 응답 처리 로직이 포함되어 있습니다
- 테스트 환경에서는 Rate Limiting 임계값 조정을 고려하세요
- `rate_limit_rate` 메트릭으로 Rate Limiting 발생률 확인 가능

## 트러블슈팅

### 연결 오류
서비스가 실행 중인지 확인하세요:
```bash
curl http://localhost:8080/actuator/health
```

### 인증 오류
테스트 계정이 생성되어 있는지 확인하세요:
```bash
# 테스트 계정 확인
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"Test123!@#"}'
```

### 메모리 오류
VU 수를 줄이거나 시스템 리소스를 확인하세요:
```bash
k6 run --vus 10 --duration 1m load-tests/k6/scenarios/login.js
```

### Docker 네트워크 오류
호스트 네트워크 모드 사용 또는 컨테이너 네트워크 확인:
```bash
# 호스트 네트워크 모드
docker run --rm --network=host -v $(pwd)/load-tests:/load-tests grafana/k6 run /load-tests/k6/scenarios/login.js

# Docker Compose 네트워크에 연결
docker run --rm --network=claude-mat-zip_default -v $(pwd)/load-tests:/load-tests grafana/k6 run -e BASE_URL=http://gateway-service:8080 /load-tests/k6/scenarios/login.js
```

## 테스트 실행 순서

1. **Smoke Test**: 기본 기능 동작 확인
   ```bash
   k6 run --env SCENARIO=smoke load-tests/k6/scenarios/login.js
   k6 run --env SCENARIO=smoke load-tests/k6/scenarios/search.js
   k6 run --env SCENARIO=smoke load-tests/k6/scenarios/review.js
   ```

2. **Load Test**: 정상 부하에서 성능 측정
   ```bash
   k6 run --env SCENARIO=load load-tests/k6/scenarios/search.js
   ```

3. **Stress Test**: 시스템 한계점 파악
   ```bash
   k6 run --env SCENARIO=stress load-tests/k6/scenarios/search.js
   ```

4. **Spike Test**: 급증 트래픽 대응력 확인
   ```bash
   k6 run --env SCENARIO=spike load-tests/k6/scenarios/search.js
   ```

## 참고 자료

- [k6 Documentation](https://k6.io/docs/)
- [k6 GitHub](https://github.com/grafana/k6)
- [Performance Testing Guide](https://k6.io/docs/test-types/)
- [k6 Thresholds](https://k6.io/docs/using-k6/thresholds/)
