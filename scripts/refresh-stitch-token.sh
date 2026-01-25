#!/bin/bash
# Stitch MCP 토큰 갱신 스크립트
# 토큰 만료 시 (약 1시간) 이 스크립트를 실행하세요.

set -e

PROJECT_ID="mat-zip-468010"

echo "Stitch MCP 토큰 갱신 중..."

# 새 토큰 발급
TOKEN=$(gcloud auth application-default print-access-token)

if [ -z "$TOKEN" ]; then
    echo "오류: 토큰 발급 실패. 다음 명령어로 재인증하세요:"
    echo "  gcloud auth application-default login"
    exit 1
fi

# 기존 MCP 서버 제거
claude mcp remove stitch -s user 2>/dev/null || true

# 새 토큰으로 MCP 서버 추가
claude mcp add stitch \
  --transport http https://stitch.googleapis.com/mcp \
  --header "Authorization: Bearer $TOKEN" \
  --header "X-Goog-User-Project: $PROJECT_ID" \
  -s user

echo ""
echo "Stitch MCP 토큰 갱신 완료!"
echo "Claude Code를 재시작하세요."
