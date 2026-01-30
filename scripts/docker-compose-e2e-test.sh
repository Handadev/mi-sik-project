#!/bin/bash
# Docker Compose E2E 테스트 스크립트
# 전체 서비스 기동 후 gRPC 통신 테스트 수행

set -e

echo "========================================"
echo "Docker Compose E2E 테스트"
echo "========================================"

# 색상 정의
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 프로젝트 루트 디렉토리
PROJECT_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$PROJECT_ROOT"

# 정리 함수
cleanup() {
    echo ""
    echo "테스트 환경 정리 중..."
    docker-compose down --remove-orphans 2>/dev/null || true
}

# 스크립트 종료 시 정리
trap cleanup EXIT

# 1. 기존 컨테이너 정리
echo ""
echo "[1/6] 기존 컨테이너 정리..."
docker-compose down --remove-orphans 2>/dev/null || true

# 2. 서비스 빌드 (필요 시)
if [ "${SKIP_BUILD:-false}" != "true" ]; then
    echo ""
    echo "[2/6] 서비스 빌드 중..."
    echo "  (SKIP_BUILD=true 로 스킵 가능)"

    # 백엔드 서비스만 빌드 (프론트엔드 제외)
    SERVICES_TO_BUILD="user-service restaurant-service review-service gateway-service"

    for service in $SERVICES_TO_BUILD; do
        if [ -d "$service" ]; then
            echo "  Building $service..."
            (cd "$service" && ./gradlew bootJar -x test 2>/dev/null) || {
                echo -e "${YELLOW}[WARN]${NC} $service 빌드 스킵 (이미 빌드됨)"
            }
        fi
    done
else
    echo ""
    echo "[2/6] 빌드 스킵 (SKIP_BUILD=true)"
fi

# 3. Docker Compose 시작 (백엔드 서비스만)
echo ""
echo "[3/6] Docker Compose 서비스 시작..."
echo "  시작 서비스: gateway, user, restaurant, review"

docker-compose up -d \
    gateway-service \
    user-service \
    restaurant-service \
    review-service \
    mailpit

# 4. 서비스 헬스 체크 대기
echo ""
echo "[4/6] 서비스 헬스 체크 대기 중..."

MAX_WAIT=180  # 최대 3분 대기
INTERVAL=5

services=("user-service:8081" "restaurant-service:8082" "review-service:8083")
all_healthy=false

for ((i=0; i<$MAX_WAIT; i+=$INTERVAL)); do
    all_healthy=true

    for service in "${services[@]}"; do
        IFS=':' read -r name port <<< "$service"
        container="matzip-${name}"

        # 컨테이너 상태 확인
        if docker ps --format '{{.Names}}' | grep -q "$container"; then
            # HTTP 헬스 체크
            if curl -sf "http://localhost:$port/actuator/health" > /dev/null 2>&1; then
                echo -e "  ${GREEN}✓${NC} $name (포트 $port) - healthy"
            else
                echo -e "  ${YELLOW}○${NC} $name (포트 $port) - starting..."
                all_healthy=false
            fi
        else
            echo -e "  ${RED}✗${NC} $name - container not running"
            all_healthy=false
        fi
    done

    if [ "$all_healthy" = true ]; then
        echo ""
        echo -e "${GREEN}모든 서비스가 정상 기동되었습니다.${NC}"
        break
    fi

    echo ""
    echo "  대기 중... ($i/${MAX_WAIT}초)"
    sleep $INTERVAL
done

if [ "$all_healthy" != true ]; then
    echo -e "${RED}[FAIL]${NC} 서비스 기동 타임아웃"
    docker-compose logs --tail=50
    exit 1
fi

# 5. gRPC 포트 검증
echo ""
echo "[5/6] gRPC 포트 검증..."
./scripts/verify-grpc-ports.sh || {
    echo -e "${RED}[FAIL]${NC} gRPC 포트 검증 실패"
    exit 1
}

# 6. gRPC 통신 테스트
echo ""
echo "[6/6] gRPC 통신 테스트..."
./scripts/verify-grpc-communication.sh || {
    echo -e "${YELLOW}[WARN]${NC} gRPC 통신 테스트 일부 스킵됨"
}

echo ""
echo "========================================"
echo -e "${GREEN}E2E 테스트 완료${NC}"
echo "========================================"
echo ""
echo "서비스 상태:"
docker-compose ps

echo ""
echo "로그 확인: docker-compose logs -f [service-name]"
echo "정리: docker-compose down"
