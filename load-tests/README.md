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

### 환경 변수 설정

```bash
# 다른 환경에서 실행
k6 run -e BASE_URL=http://dev-api.matzip.com load-tests/k6/scenarios/login.js
```

### 시나리오별 실행

```bash
# Smoke Test (기본 기능 검증)
k6 run --env SCENARIO=smoke load-tests/k6/scenarios/login.js

# Load Test (정상 부하)
k6 run --env SCENARIO=load load-tests/k6/scenarios/search.js

# Stress Test (한계점 테스트)
k6 run --env SCENARIO=stress load-tests/k6/scenarios/search.js

# Spike Test (급격한 트래픽)
k6 run --env SCENARIO=spike load-tests/k6/scenarios/search.js
```

### Docker로 실행

```bash
docker run --rm -v $(pwd)/load-tests:/load-tests grafana/k6 run /load-tests/k6/scenarios/login.js
```

## 테스트 시나리오

### login.js
- 로그인 API 성능 테스트
- JWT 토큰 발급 시간 측정
- 토큰을 사용한 인증 API 테스트

### search.js
- 레스토랑 목록 조회
- 위치 기반 검색 (nearby)
- 키워드 검색
- 레스토랑 상세 조회

### review.js
- 리뷰 목록 조회
- 레스토랑별 리뷰 조회
- 리뷰 작성 (인증 필요)

## 성능 목표 (Thresholds)

| 지표 | 목표값 |
|------|--------|
| p50 응답 시간 | < 100ms |
| p95 응답 시간 | < 200ms |
| p99 응답 시간 | < 500ms |
| 에러율 | < 1% |

## 결과 확인

테스트 완료 후 `results/` 디렉토리에 JSON 형식의 상세 결과가 저장됩니다.

```bash
# 결과 디렉토리 생성
mkdir -p load-tests/results

# 결과와 함께 실행
k6 run load-tests/k6/scenarios/login.js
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
│   ├── config.js           # 공통 설정
│   └── scenarios/
│       ├── login.js        # 로그인 테스트
│       ├── search.js       # 검색 테스트
│       └── review.js       # 리뷰 테스트
├── results/                # 테스트 결과 (gitignore)
└── README.md
```

## 트러블슈팅

### 연결 오류
서비스가 실행 중인지 확인하세요:
```bash
curl http://localhost:8080/actuator/health
```

### 인증 오류
테스트 계정이 생성되어 있는지 확인하세요. 테스트 환경에서는 시드 데이터로 테스트 계정을 생성해야 합니다.

### 메모리 오류
VU 수를 줄이거나 시스템 리소스를 확인하세요:
```bash
k6 run --vus 10 --duration 1m load-tests/k6/scenarios/login.js
```

## 참고 자료

- [k6 Documentation](https://k6.io/docs/)
- [k6 GitHub](https://github.com/grafana/k6)
- [Performance Testing Guide](https://k6.io/docs/test-types/)
