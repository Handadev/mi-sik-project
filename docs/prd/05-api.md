# 5. API 설계

## 5.0 공통 응답 규격

모든 마이크로서비스는 아래 공통 응답 규격을 따릅니다.

### 5.0.1 성공 응답 (ApiResponse)

```json
{
  "success": true,
  "data": { ... },
  "message": "optional message"
}
```

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| success | boolean | O | 요청 성공 여부 (항상 `true`) |
| data | T (Generic) | O | 응답 데이터 (null 가능) |
| message | string | X | 추가 메시지 (선택) |

**Java 구현**
```java
public record ApiResponse<T>(
    boolean success,
    T data,
    String message
) {
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, null);
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, data, message);
    }
}
```

### 5.0.2 에러 응답 (ApiErrorResponse)

```json
{
  "success": false,
  "code": "ERROR_CODE",
  "message": "에러 메시지",
  "timestamp": "2026-01-26T14:30:00"
}
```

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| success | boolean | O | 요청 성공 여부 (항상 `false`) |
| code | string | O | 에러 코드 (대문자 스네이크 케이스) |
| message | string | O | 사용자 친화적 에러 메시지 |
| timestamp | string | O | 에러 발생 시각 (ISO 8601) |

**Java 구현**
```java
public record ApiErrorResponse(
    boolean success,
    String code,
    String message,
    LocalDateTime timestamp
) {
    public static ApiErrorResponse of(String code, String message) {
        return new ApiErrorResponse(false, code, message, LocalDateTime.now());
    }
}
```

**공통 에러 코드**

| HTTP Status | 에러 코드 | 설명 |
|-------------|----------|------|
| 400 | VALIDATION_ERROR | 요청 데이터 유효성 검사 실패 |
| 401 | INVALID_CREDENTIALS | 인증 실패 (이메일/비밀번호 오류) |
| 401 | TOKEN_EXPIRED | 토큰 만료 |
| 401 | INVALID_TOKEN | 유효하지 않은 토큰 |
| 403 | ACCESS_DENIED | 접근 권한 없음 |
| 404 | NOT_FOUND | 리소스를 찾을 수 없음 |
| 409 | DUPLICATE_EMAIL | 이메일 중복 |
| 409 | DUPLICATE_RESOURCE | 리소스 중복 |
| 429 | RATE_LIMIT_EXCEEDED | 요청 횟수 초과 |
| 500 | INTERNAL_ERROR | 서버 내부 오류 |

### 5.0.3 페이지네이션 응답 (PageResponse)

목록 조회 API는 아래 페이지네이션 응답 규격을 사용합니다.

```json
{
  "success": true,
  "data": {
    "content": [ ... ],
    "page": {
      "number": 0,
      "size": 20,
      "totalElements": 150,
      "totalPages": 8,
      "first": true,
      "last": false,
      "hasNext": true,
      "hasPrevious": false
    }
  },
  "message": null
}
```

| 필드 | 타입 | 설명 |
|------|------|------|
| content | T[] | 데이터 목록 |
| page.number | int | 현재 페이지 번호 (0부터 시작) |
| page.size | int | 페이지당 항목 수 |
| page.totalElements | long | 전체 항목 수 |
| page.totalPages | int | 전체 페이지 수 |
| page.first | boolean | 첫 페이지 여부 |
| page.last | boolean | 마지막 페이지 여부 |
| page.hasNext | boolean | 다음 페이지 존재 여부 |
| page.hasPrevious | boolean | 이전 페이지 존재 여부 |

**Java 구현**
```java
public record PageResponse<T>(
    List<T> content,
    PageInfo page
) {
    public record PageInfo(
        int number,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last,
        boolean hasNext,
        boolean hasPrevious
    ) {
        public static PageInfo from(Page<?> page) {
            return new PageInfo(
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast(),
                page.hasNext(),
                page.hasPrevious()
            );
        }
    }

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), PageInfo.from(page));
    }
}
```

**요청 파라미터**

| 파라미터 | 타입 | 기본값 | 설명 |
|----------|------|--------|------|
| page | int | 0 | 페이지 번호 (0부터 시작) |
| size | int | 20 | 페이지당 항목 수 (최대 100) |
| sort | string | - | 정렬 기준 (예: `createdAt,desc`) |

### 5.0.4 커서 기반 페이지네이션 (CursorPageResponse)

무한 스크롤, 실시간 피드 등에서는 커서 기반 페이지네이션을 사용합니다.

```json
{
  "success": true,
  "data": {
    "content": [ ... ],
    "cursor": {
      "next": "eyJpZCI6MTAwfQ==",
      "previous": null,
      "hasNext": true,
      "hasPrevious": false
    }
  },
  "message": null
}
```

| 필드 | 타입 | 설명 |
|------|------|------|
| content | T[] | 데이터 목록 |
| cursor.next | string | 다음 페이지 커서 (Base64 인코딩) |
| cursor.previous | string | 이전 페이지 커서 |
| cursor.hasNext | boolean | 다음 데이터 존재 여부 |
| cursor.hasPrevious | boolean | 이전 데이터 존재 여부 |

**Java 구현**
```java
public record CursorPageResponse<T>(
    List<T> content,
    CursorInfo cursor
) {
    public record CursorInfo(
        String next,
        String previous,
        boolean hasNext,
        boolean hasPrevious
    ) {}
}
```

**요청 파라미터**

| 파라미터 | 타입 | 설명 |
|----------|------|------|
| cursor | string | 커서 값 (첫 요청 시 생략) |
| size | int | 조회할 항목 수 (기본 20, 최대 100) |

### 5.0.5 사용 가이드

| API 유형 | 권장 페이지네이션 |
|----------|------------------|
| 관리자 목록 (사용자, 리뷰 관리 등) | Offset 기반 (PageResponse) |
| 검색 결과, 레스토랑 목록 | Offset 기반 (PageResponse) |
| 리뷰 피드, 무한 스크롤 | Cursor 기반 (CursorPageResponse) |
| 실시간 데이터 (알림 등) | Cursor 기반 (CursorPageResponse) |

---

## 5.1 인증 API (user-service)

| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/v1/auth/signup | 회원가입 |
| POST | /api/v1/auth/login | 로그인 |
| POST | /api/v1/auth/logout | 로그아웃 |
| POST | /api/v1/auth/refresh | 토큰 갱신 |
| POST | /api/v1/auth/oauth/{provider} | 소셜 로그인 |
| POST | /api/v1/auth/password/reset | 비밀번호 재설정 요청 |
| PUT | /api/v1/auth/password/reset | 비밀번호 재설정 |

## 5.2 사용자 API (user-service)

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/v1/users/me | 내 정보 조회 |
| PUT | /api/v1/users/me | 내 정보 수정 |
| DELETE | /api/v1/users/me | 회원 탈퇴 |
| GET | /api/v1/users/{userId} | 사용자 조회 |
| GET | /api/v1/users/me/favorites | 즐겨찾기 목록 |
| POST | /api/v1/users/me/favorites/{restaurantId} | 즐겨찾기 추가 |
| DELETE | /api/v1/users/me/favorites/{restaurantId} | 즐겨찾기 삭제 |
| GET | /api/v1/users/me/reviews | 내 리뷰 목록 |

## 5.3 레스토랑 API (restaurant-service)

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/v1/restaurants | 레스토랑 목록 (필터/정렬) |
| GET | /api/v1/restaurants/{id} | 레스토랑 상세 |
| GET | /api/v1/restaurants/nearby | 주변 레스토랑 (위치 기반) |
| GET | /api/v1/restaurants/search | 키워드 검색 |
| GET | /api/v1/restaurants/{id}/menus | 메뉴 목록 |
| GET | /api/v1/restaurants/categories | 카테고리 목록 |
| GET | /api/v1/restaurants/popular | 인기 레스토랑 |

**쿼리 파라미터 예시**
```
GET /api/v1/restaurants/nearby?
    lat=37.5665&
    lng=126.9780&
    radius=1000&
    category=한식&
    minRating=4.0&
    priceRange=10000-30000&
    sort=rating&
    page=0&
    size=20
```

## 5.4 리뷰 API (review-service)

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/v1/reviews | 리뷰 목록 |
| POST | /api/v1/reviews | 리뷰 작성 |
| GET | /api/v1/reviews/{id} | 리뷰 상세 |
| PUT | /api/v1/reviews/{id} | 리뷰 수정 |
| DELETE | /api/v1/reviews/{id} | 리뷰 삭제 |
| POST | /api/v1/reviews/{id}/like | 좋아요 |
| DELETE | /api/v1/reviews/{id}/like | 좋아요 취소 |
| POST | /api/v1/reviews/{id}/report | 신고 |
| GET | /api/v1/restaurants/{restaurantId}/reviews | 레스토랑 리뷰 목록 |

## 5.5 관리자 API (admin-service)

### 관리자 인증 API (이메일 + OTP 2차 인증)
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/v1/admin/auth/signup | 관리자 회원가입 (이메일 + 비밀번호) |
| POST | /api/v1/admin/auth/verify-email | 이메일 인증 확인 |
| POST | /api/v1/admin/auth/otp/setup | OTP 등록 (QR코드 반환) |
| POST | /api/v1/admin/auth/otp/verify | OTP 코드 검증 (등록 완료) |
| POST | /api/v1/admin/auth/login | 1차 로그인 (이메일 + 비밀번호) |
| POST | /api/v1/admin/auth/login/otp | 2차 로그인 (OTP 검증 → JWT 발급) |
| POST | /api/v1/admin/auth/logout | 로그아웃 |
| POST | /api/v1/admin/auth/refresh | 토큰 갱신 |
| POST | /api/v1/admin/auth/otp/recovery | OTP 복구 요청 (이메일 발송) |
| POST | /api/v1/admin/auth/otp/reset | OTP 재등록 |

**로그인 요청/응답 예시**
```http
# Step 1: 1차 로그인
POST /api/v1/admin/auth/login
{
  "email": "admin@example.com",
  "password": "password123"
}

# 응답: OTP 입력 필요
{
  "status": "OTP_REQUIRED",
  "tempToken": "temp_xxx",  // 5분간 유효
  "message": "OTP 인증이 필요합니다"
}
```

```http
# Step 2: 2차 로그인 (OTP)
POST /api/v1/admin/auth/login/otp
{
  "tempToken": "temp_xxx",
  "otpCode": "123456"
}

# 응답: JWT 발급
{
  "accessToken": "eyJhbG...",
  "refreshToken": "eyJhbG...",
  "expiresIn": 3600
}
```

### 관리 기능 API
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/v1/admin/dashboard | 대시보드 데이터 |
| GET | /api/v1/admin/users | 사용자 목록 |
| PUT | /api/v1/admin/users/{id}/status | 사용자 상태 변경 |
| GET | /api/v1/admin/restaurants | 레스토랑 관리 목록 |
| PUT | /api/v1/admin/restaurants/{id}/status | 레스토랑 상태 변경 |
| GET | /api/v1/admin/reviews | 리뷰 관리 목록 |
| PUT | /api/v1/admin/reviews/{id}/status | 리뷰 상태 변경 |
| GET | /api/v1/admin/reports | 신고 목록 |
| PUT | /api/v1/admin/reports/{id} | 신고 처리 |

## 5.6 통계 API (admin-statistics-agent-service)

### 기본 통계 API
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/v1/statistics/overview | 전체 통계 개요 |
| GET | /api/v1/statistics/users | 사용자 통계 |
| GET | /api/v1/statistics/restaurants | 레스토랑 통계 |
| GET | /api/v1/statistics/reviews | 리뷰 통계 |
| GET | /api/v1/statistics/trends | 트렌드 분석 |
| GET | /api/v1/statistics/search-keywords | 검색어 통계 |
| POST | /api/v1/statistics/report | 리포트 생성 |

### AI 자연어 통계 API (핵심)
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/v1/ai-stats/query | 자연어 통계 질의 |
| GET | /api/v1/ai-stats/query/{queryId} | 질의 결과 조회 |
| GET | /api/v1/ai-stats/history | 질의 히스토리 |
| GET | /api/v1/ai-stats/suggestions | 추천 질문 목록 |

**자연어 통계 질의 요청/응답 예시**

```http
POST /api/v1/ai-stats/query
Content-Type: application/json
Authorization: Bearer {admin_token}

{
  "query": "이번달 리뷰가 많이 달린 음식점 10개를 그래프로 보여줘"
}
```

```json
// 응답 (성공)
{
  "queryId": "q_abc123",
  "status": "completed",
  "executionTime": 2340,
  "interpretation": "2025년 1월 기준 리뷰 수 상위 10개 음식점 조회",
  "toolsUsed": ["getRestaurantRanking"],
  "chartSpec": {
    "chartType": "bar",
    "title": "2025년 1월 리뷰 많은 음식점 TOP 10",
    "data": {
      "labels": ["맛집A", "맛집B", "맛집C", "맛집D", "맛집E",
                 "맛집F", "맛집G", "맛집H", "맛집I", "맛집J"],
      "datasets": [{
        "label": "리뷰 수",
        "data": [156, 142, 128, 98, 89, 76, 72, 68, 65, 61],
        "backgroundColor": "#3B82F6"
      }]
    },
    "options": {
      "indexAxis": "y",
      "responsive": true,
      "plugins": {
        "legend": { "display": false },
        "title": { "display": true, "text": "2025년 1월 리뷰 많은 음식점 TOP 10" }
      }
    }
  },
  "rawData": [
    { "restaurantId": "r001", "name": "맛집A", "reviewCount": 156 },
    { "restaurantId": "r002", "name": "맛집B", "reviewCount": 142 }
    // ...
  ],
  "createdAt": "2025-01-24T14:32:00Z"
}
```

```json
// 응답 (처리 불가)
{
  "queryId": "q_xyz789",
  "status": "failed",
  "error": {
    "code": "UNSUPPORTED_QUERY",
    "message": "요청하신 질의를 처리할 수 없습니다. 다른 방식으로 질문해 주세요.",
    "suggestion": "예: '이번달 리뷰가 많은 음식점 순위' 또는 '카테고리별 음식점 분포'"
  }
}
```
