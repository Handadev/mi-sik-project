# user-service

## 빌드 및 실행

```bash
./gradlew bootRun                    # 개발 실행
./gradlew test                       # 테스트
./gradlew build                      # 빌드
```

| 항목 | 값 |
|------|-----|
| 포트 | 8081 (HTTP), 9091 (gRPC) |
| DB | MariaDB (R2DBC) |
| 캐시 | Valkey (Redis) |

## 주요 의존성

| 의존성 | 용도 |
|--------|------|
| Spring Boot 4.0.2 | 프레임워크 |
| Spring WebFlux | Reactive HTTP |
| Spring Security Reactive | 인증/인가 |
| Spring Data R2DBC | MariaDB Reactive |
| JJWT (RS256) | JWT 생성/검증 |
| gRPC Reactor stubs | 서비스 간 통신 |

## 패키지 구조

```
org.mesik.user/
├── controller/     AuthController, UserController, FavoriteController
├── service/        AuthService, UserService, JwtService, OAuthService,
│                   FavoriteService(Impl), JwtCacheService, RefreshTokenService, UserCacheService
├── repository/     UserRepository, RefreshTokenRepository, FavoriteRepository
├── domain/entity/  User, RefreshToken, Favorite
├── domain/enums/   AuthProvider, UserStatus
├── grpc/           UserServiceGrpcServer
├── cache/          UserCacheKeys
├── scheduler/      ExpiredTokenCleanupScheduler
├── config/         SecurityConfig, R2dbcConfig, RedisConfig, JwtKeyConfig ...
└── exception/      ErrorCode, BusinessException, GlobalExceptionHandler
```

## 환경 변수

| 변수 | 설명 |
|------|------|
| `JWT_PRIVATE_KEY` | RS256 서명용 개인 키 |
| `JWT_PUBLIC_KEY` | RS256 검증용 공개 키 |
| `OAUTH_GOOGLE_CLIENT_ID` | Google OAuth 클라이언트 ID |
| `OAUTH_GOOGLE_CLIENT_SECRET` | Google OAuth 클라이언트 시크릿 |
| `SPRING_R2DBC_URL` | MariaDB R2DBC URL |
| `SPRING_DATA_REDIS_HOST` | Valkey 호스트 |

## 코딩 규칙

### JWT 정책

| 토큰 | 만료 | 저장 위치 |
|------|------|----------|
| Access Token | 15분 | 프론트엔드 메모리 |
| Refresh Token | 7일 | httpOnly Cookie |

### gRPC 서버 패턴

```java
// ReactorXxxServiceGrpc.XxxServiceImplBase 확장
@GrpcService
public class UserServiceGrpcServer extends ReactorUserServiceGrpc.UserServiceImplBase {
    @Override
    public Mono<UserResponse> getUser(Mono<UserRequest> request) {
        return request.flatMap(req -> userService.findById(req.getUserId()));
    }
}
```

### 예외 처리 패턴

```java
return userRepository.findById(id)
    .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.USER_NOT_FOUND)));
```

| 코드 | HTTP | 메시지 |
|------|------|--------|
| USER_NOT_FOUND | 404 | 사용자를 찾을 수 없습니다 |
| DUPLICATE_EMAIL | 409 | 이미 사용 중인 이메일입니다 |
| INVALID_CREDENTIALS | 401 | 이메일/비밀번호가 올바르지 않습니다 |

### 주의사항

1. **WebFlux**: `block()` 호출 금지
2. **R2DBC**: JPA 사용 불가, R2DBC 레포지토리/`@Query` 사용
3. **Enum 변환**: `config/` 패키지의 R2DBC ReadConverter/WriteConverter 등록 필수
4. **민감정보**: 비밀번호, 토큰 로깅 금지
5. **비밀번호**: BCrypt (cost factor: 12)

## 참조 문서

| 문서 | 경로 |
|------|------|
| API 설계 | `docs/prd/05-api.md` - 5.1, 5.2 |
| 보안 요구사항 | `docs/prd/08-requirements.md` - 8.2 |
