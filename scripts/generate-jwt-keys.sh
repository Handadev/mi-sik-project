#!/bin/bash

# JWT RS256 키 쌍 생성 스크립트
# RSA 2048-bit 키 쌍을 생성합니다.

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUTPUT_DIR="${1:-$SCRIPT_DIR/../keys}"

echo "=== JWT RSA 키 쌍 생성 ==="
echo "출력 디렉토리: $OUTPUT_DIR"

# 출력 디렉토리 생성
mkdir -p "$OUTPUT_DIR"

# 개인키 생성 (PKCS#8 형식)
echo "1. RSA 2048-bit 개인키 생성 중..."
openssl genpkey -algorithm RSA -out "$OUTPUT_DIR/private.pem" -pkeyopt rsa_keygen_bits:2048

# 공개키 추출
echo "2. 공개키 추출 중..."
openssl rsa -pubout -in "$OUTPUT_DIR/private.pem" -out "$OUTPUT_DIR/public.pem"

# 키 내용을 한 줄로 변환 (환경변수용)
echo "3. 환경변수용 키 생성 중..."
PRIVATE_KEY_BASE64=$(cat "$OUTPUT_DIR/private.pem" | base64 | tr -d '\n')
PUBLIC_KEY_BASE64=$(cat "$OUTPUT_DIR/public.pem" | base64 | tr -d '\n')

# .env 파일 생성
cat > "$OUTPUT_DIR/jwt.env" << EOF
# JWT 키 환경변수 (Base64 인코딩)
JWT_PRIVATE_KEY=$PRIVATE_KEY_BASE64
JWT_PUBLIC_KEY=$PUBLIC_KEY_BASE64
EOF

echo ""
echo "=== 완료 ==="
echo "생성된 파일:"
echo "  - $OUTPUT_DIR/private.pem (개인키)"
echo "  - $OUTPUT_DIR/public.pem (공개키)"
echo "  - $OUTPUT_DIR/jwt.env (환경변수 파일)"
echo ""
echo "사용법:"
echo "  source $OUTPUT_DIR/jwt.env"
echo "  또는 Docker Compose에서 env_file로 로드"
