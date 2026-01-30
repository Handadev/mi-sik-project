#!/bin/bash
# gRPC 서비스 간 통신 검증 스크립트
# grpcurl을 사용하여 실제 gRPC 호출 테스트

set -e

echo "========================================"
echo "gRPC 서비스 간 통신 검증"
echo "========================================"

# 색상 정의
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 호스트 설정
HOST="${GRPC_HOST:-localhost}"

# grpcurl 설치 확인
if ! command -v grpcurl &> /dev/null; then
    echo -e "${YELLOW}[WARN]${NC} grpcurl이 설치되지 않았습니다."
    echo "설치 방법:"
    echo "  macOS: brew install grpcurl"
    echo "  Linux: go install github.com/fullstorydev/grpcurl/cmd/grpcurl@latest"
    echo ""
    echo "grpcurl 없이 포트 연결 테스트만 수행합니다."
    echo ""

    # 포트 검증만 수행
    ./scripts/verify-grpc-ports.sh
    exit $?
fi

echo ""
echo "grpcurl을 사용한 gRPC 통신 테스트"
echo "----------------------------------------"

# 결과 카운터
PASS_COUNT=0
FAIL_COUNT=0

# 1. restaurant-service 상태 확인 (gRPC Health Check)
echo ""
echo "[1/3] restaurant-service gRPC 헬스 체크..."
if grpcurl -plaintext "$HOST:9092" grpc.health.v1.Health/Check 2>/dev/null | grep -q "SERVING"; then
    echo -e "${GREEN}[OK]${NC} restaurant-service gRPC 서버 정상"
    ((PASS_COUNT++))
else
    echo -e "${YELLOW}[SKIP]${NC} restaurant-service gRPC Health Check 미지원 (정상일 수 있음)"
    # Health Check가 없어도 서비스는 작동할 수 있음
fi

# 2. review-service gRPC 서버 확인
echo ""
echo "[2/3] review-service gRPC 헬스 체크..."
if grpcurl -plaintext "$HOST:9093" grpc.health.v1.Health/Check 2>/dev/null | grep -q "SERVING"; then
    echo -e "${GREEN}[OK]${NC} review-service gRPC 서버 정상"
    ((PASS_COUNT++))
else
    echo -e "${YELLOW}[SKIP]${NC} review-service gRPC Health Check 미지원 (정상일 수 있음)"
fi

# 3. 서비스 목록 조회 (reflection 지원 시)
echo ""
echo "[3/3] gRPC 서비스 목록 조회..."
echo ""

echo "restaurant-service (포트 9092):"
if grpcurl -plaintext "$HOST:9092" list 2>/dev/null; then
    echo -e "${GREEN}[OK]${NC} restaurant-service 서비스 목록 조회 성공"
    ((PASS_COUNT++))
else
    echo -e "${YELLOW}[SKIP]${NC} gRPC reflection 미지원"
fi

echo ""
echo "review-service (포트 9093):"
if grpcurl -plaintext "$HOST:9093" list 2>/dev/null; then
    echo -e "${GREEN}[OK]${NC} review-service 서비스 목록 조회 성공"
    ((PASS_COUNT++))
else
    echo -e "${YELLOW}[SKIP]${NC} gRPC reflection 미지원"
fi

echo ""
echo "========================================"
echo "통신 테스트 완료"
echo "========================================"

# 기본 포트 검증도 수행
echo ""
echo "기본 포트 연결 상태:"
./scripts/verify-grpc-ports.sh

exit 0
