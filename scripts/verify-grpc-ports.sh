#!/bin/bash
# gRPC 포트 검증 스크립트
# 각 서비스의 gRPC 포트가 열려 있는지 확인

set -e

echo "========================================"
echo "gRPC 포트 검증 스크립트"
echo "========================================"

# 색상 정의
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# gRPC 서비스 목록 (서비스명:포트)
SERVICES=(
    "user-service:9091"
    "restaurant-service:9092"
    "review-service:9093"
)

# 호스트 설정 (기본: localhost, Docker 환경에서는 서비스명)
HOST="${GRPC_HOST:-localhost}"

# 결과 카운터
PASS_COUNT=0
FAIL_COUNT=0

echo ""
echo "검증 호스트: $HOST"
echo "----------------------------------------"

for service in "${SERVICES[@]}"; do
    IFS=':' read -r name port <<< "$service"

    if command -v nc &> /dev/null; then
        # netcat 사용
        if nc -z -w 2 "$HOST" "$port" 2>/dev/null; then
            echo -e "${GREEN}[OK]${NC} $name gRPC port $port is open"
            ((PASS_COUNT++))
        else
            echo -e "${RED}[FAIL]${NC} $name gRPC port $port is not accessible"
            ((FAIL_COUNT++))
        fi
    elif command -v timeout &> /dev/null; then
        # timeout + bash 사용
        if timeout 2 bash -c "echo >/dev/tcp/$HOST/$port" 2>/dev/null; then
            echo -e "${GREEN}[OK]${NC} $name gRPC port $port is open"
            ((PASS_COUNT++))
        else
            echo -e "${RED}[FAIL]${NC} $name gRPC port $port is not accessible"
            ((FAIL_COUNT++))
        fi
    else
        echo -e "${YELLOW}[WARN]${NC} Cannot check $name - nc or timeout not available"
    fi
done

echo ""
echo "========================================"
echo "결과: ${PASS_COUNT} 성공, ${FAIL_COUNT} 실패"
echo "========================================"

# 실패가 있으면 종료 코드 1
if [ $FAIL_COUNT -gt 0 ]; then
    exit 1
fi

exit 0
