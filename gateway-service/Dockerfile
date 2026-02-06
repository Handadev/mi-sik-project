# gateway-service Dockerfile
# Multi-stage build for optimized image size
#
# 빌드 방법 (프로젝트 루트에서):
#   docker build -f gateway-service/Dockerfile -t matzip/gateway-service .

# ============================================
# Runtime Only (pre-built JAR 사용)
# ============================================
FROM eclipse-temurin:21-jre-alpine

LABEL maintainer="matzip-team"
LABEL service="gateway-service"
LABEL description="API Gateway - JWT 인증, 라우팅, Rate Limiting"

# 보안을 위한 non-root 사용자 생성
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# curl 설치 (헬스체크용)
RUN apk add --no-cache curl tzdata

# 타임존 설정
ENV TZ=Asia/Seoul

# 로컬에서 빌드된 JAR 파일 복사
COPY gateway-service/build/libs/*.jar app.jar

# 사용자 변경
USER appuser

# 포트 노출
EXPOSE 8080

# JVM 옵션
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:InitialRAMPercentage=50.0"

# 실행
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
