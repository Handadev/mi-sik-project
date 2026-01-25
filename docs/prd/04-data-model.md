# 4. 데이터 모델

## 4.1 MariaDB (정규화 데이터)

### users (일반 사용자)
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255),
    nickname VARCHAR(50) NOT NULL,
    profile_image_url VARCHAR(500),
    provider VARCHAR(20) DEFAULT 'LOCAL',           -- Java Enum: AuthProvider
    provider_id VARCHAR(255),
    status VARCHAR(20) DEFAULT 'ACTIVE',            -- Java Enum: UserStatus
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_email (email),
    INDEX idx_provider (provider, provider_id)
);
```

### admins (관리자 - OTP 2차 인증)
```sql
CREATE TABLE admins (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(50) NOT NULL,
    otp_secret VARCHAR(32),              -- TOTP Secret Key (Base32)
    otp_enabled BOOLEAN DEFAULT FALSE,   -- OTP 등록 완료 여부
    email_verified BOOLEAN DEFAULT FALSE,
    email_verify_token VARCHAR(255),
    email_verify_expires_at TIMESTAMP,
    role VARCHAR(20) DEFAULT 'ADMIN',               -- Java Enum: AdminRole
    status VARCHAR(20) DEFAULT 'ACTIVE',            -- Java Enum: AdminStatus
    last_login_at TIMESTAMP,
    login_fail_count INT DEFAULT 0,      -- 로그인 실패 횟수 (5회 초과 시 잠금)
    locked_until TIMESTAMP,              -- 계정 잠금 해제 시간
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_email (email),
    INDEX idx_status (status)
);
```

### admin_login_history (관리자 로그인 이력)
```sql
CREATE TABLE admin_login_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    admin_id BIGINT NOT NULL,
    login_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(45),              -- IPv6 지원
    user_agent VARCHAR(500),
    login_result VARCHAR(20) NOT NULL,              -- Java Enum: LoginResult

    FOREIGN KEY (admin_id) REFERENCES admins(id),
    INDEX idx_admin (admin_id),
    INDEX idx_login_at (login_at)
);
```

### reviews
```sql
CREATE TABLE reviews (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    restaurant_id VARCHAR(50) NOT NULL,  -- MongoDB ObjectId 참조
    rating TINYINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    content TEXT,
    visit_date DATE,
    like_count INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'ACTIVE',            -- Java Enum: ReviewStatus
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_restaurant (restaurant_id),
    INDEX idx_user (user_id),
    INDEX idx_created (created_at DESC)
);
```

### review_images
```sql
CREATE TABLE review_images (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    review_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    image_order TINYINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (review_id) REFERENCES reviews(id) ON DELETE CASCADE
);
```

### favorites
```sql
CREATE TABLE favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    restaurant_id VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE KEY uk_user_restaurant (user_id, restaurant_id),
    INDEX idx_user (user_id)
);
```

### review_likes
```sql
CREATE TABLE review_likes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    review_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (review_id) REFERENCES reviews(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_review (user_id, review_id)
);
```

### reports
```sql
CREATE TABLE reports (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reporter_id BIGINT NOT NULL,
    target_type VARCHAR(20) NOT NULL,               -- Java Enum: ReportTargetType
    target_id BIGINT NOT NULL,
    reason VARCHAR(20) NOT NULL,                    -- Java Enum: ReportReason
    description TEXT,
    status VARCHAR(20) DEFAULT 'PENDING',           -- Java Enum: ReportStatus
    admin_note TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP,

    FOREIGN KEY (reporter_id) REFERENCES users(id),
    INDEX idx_status (status),
    INDEX idx_target (target_type, target_id)
);
```

### refresh_tokens
```sql
CREATE TABLE refresh_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token VARCHAR(500) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE KEY uk_token (token),
    INDEX idx_user (user_id),
    INDEX idx_expires (expires_at)
);
```

## 4.1.1 Java Enum 정의

> **중요**: 모든 상태/타입 값은 DB의 ENUM 타입이 아닌 **Java Enum**으로 관리합니다.
> DB에는 VARCHAR로 저장하고, 애플리케이션에서 Enum으로 변환하여 사용합니다.

### user-service Enums

```java
// 인증 제공자
public enum AuthProvider {
    LOCAL,           // 이메일 가입
    GOOGLE,          // Google OAuth 전용
    LOCAL_GOOGLE     // 이메일 가입 후 Google 연동
}

// 사용자 상태
public enum UserStatus {
    ACTIVE,          // 활성
    SUSPENDED,       // 정지
    DELETED          // 탈퇴
}
```

### admin-service Enums

```java
// 관리자 역할
public enum AdminRole {
    SUPER_ADMIN,     // 최고 관리자
    ADMIN,           // 일반 관리자
    VIEWER           // 조회 전용
}

// 관리자 상태
public enum AdminStatus {
    ACTIVE,          // 활성
    SUSPENDED,       // 정지
    DELETED          // 탈퇴
}

// 로그인 결과
public enum LoginResult {
    SUCCESS,         // 성공
    FAIL_PASSWORD,   // 비밀번호 오류
    FAIL_OTP,        // OTP 오류
    LOCKED           // 계정 잠금
}
```

### review-service Enums

```java
// 리뷰 상태
public enum ReviewStatus {
    ACTIVE,          // 공개
    HIDDEN,          // 숨김 (관리자 처리)
    DELETED          // 삭제
}

// 신고 대상 타입
public enum ReportTargetType {
    REVIEW,          // 리뷰 신고
    USER             // 사용자 신고
}

// 신고 사유
public enum ReportReason {
    SPAM,            // 스팸/광고
    INAPPROPRIATE,   // 부적절한 내용
    FALSE_INFO,      // 허위 정보
    OTHER            // 기타
}

// 신고 처리 상태
public enum ReportStatus {
    PENDING,         // 대기 중
    RESOLVED,        // 처리 완료
    DISMISSED        // 기각
}
```

### R2DBC Enum 변환 설정

```java
// application.yml 또는 Converter 등록
@Configuration
public class R2dbcConfig extends AbstractR2dbcConfiguration {
    @Override
    protected List<Object> getCustomConverters() {
        return List.of(
            new EnumToStringConverter(),
            new StringToEnumConverter()
        );
    }
}
```

## 4.2 MongoDB (비정형 데이터)

### 컬렉션 구조
| 컬렉션 | 용도 | 서비스 |
|--------|------|--------|
| blueRibbon_temp | 블루리본 크롤링 원본 | crawler-service |
| sikSin_temp | 식신 크롤링 원본 | crawler-service |
| michelin_temp | 미슐랭 크롤링 원본 | crawler-service |
| blueRibbon | 블루리본 정제 데이터 | collector-service |
| sikSin | 식신 정제 데이터 | collector-service |
| michelin | 미슐랭 정제 데이터 | collector-service |
| restaurant | 통합 레스토랑 데이터 | collector-service |

### restaurant (통합 엔티티)
```javascript
{
  _id: String,                     // UUID
  cpId: {
    blueRibbonId: Long,            // 블루리본 원본 ID
    sikSinId: Long,                // 식신 원본 ID
    michelinId: Long               // 미슐랭 원본 ID
  },
  name: String,                    // 레스토랑명
  address: String,                 // 주소
  coordinates: {
    type: "Point",
    coordinates: [Number, Number]  // [longitude, latitude]
  },
  phone: String,                   // 전화번호
  site: {
    restaurantSite: String,        // 자체 웹사이트
    blueRibbonSite: String,        // 블루리본 페이지 URL
    sikSinSite: String,            // 식신 페이지 URL
    michelinSite: String           // 미슐랭 가이드 URL
  },
  foodTypes: [String],             // ["일식", "가이세키", "오마카세"]
  parkingYn: String,               // AVAILABLE, NOT_AVAILABLE
  valetYn: String,                 // AVAILABLE, NOT_AVAILABLE
  province: String,                // SEOUL, BUSAN, INCHEON, ...
  score: {
    blueRibbonScore: {
      ribbonCount: String          // RIBBON_ONE, RIBBON_TWO, RIBBON_THREE
    },
    sikSinScore: {
      sikSinCount: Number,         // 1~3 (식신 점수)
      userScore: Number            // 사용자 평점 (1.0~5.0)
    },
    michelinScore: {
      michelinType: String,        // ONE_STAR, TWO_STAR, THREE_STAR
      isGreenStar: Boolean         // 그린 스타 여부
    }
  },
  operatingHour: {
    open: String,                  // "11:00"
    close: String,                 // "22:00"
    openWeekend: String,
    closeWeekend: String,
    dayOff: String                 // 휴무일
  },
  h3Index: {
    resFive: String,               // ~5km 셀 (줌 아웃)
    resSix: String,                // ~1km 셀
    resSeven: String,              // ~200m 셀
    resEight: String               // ~40m 셀 (줌 인)
  },
  menu: {
    blueRibbonMenu: String,        // 블루리본 메뉴 정보 (텍스트)
    sikSinMenu: [{                 // 식신 메뉴 리스트
      menuNm: String,
      price: Number
    }]
  },
  createdAt: Date,
  updatedAt: Date
}

// 인덱스
db.restaurant.createIndex({ "coordinates": "2dsphere" })
db.restaurant.createIndex({ "name": "text" })
db.restaurant.createIndex({ "cpId.blueRibbonId": 1 })
db.restaurant.createIndex({ "cpId.sikSinId": 1 })
db.restaurant.createIndex({ "cpId.michelinId": 1 })
db.restaurant.createIndex({ "h3Index.resSix": 1 })
db.restaurant.createIndex({ "province": 1 })
db.restaurant.createIndex({ "foodTypes": 1 })
```

### blueRibbon (블루리본 CP 데이터)
```javascript
{
  _id: Long,                       // 블루리본 고유 ID
  headerInfo: {
    nameKR: String,                // 한글 식당명
    ribbonType: String             // RIBBON_ONE, RIBBON_TWO, RIBBON_THREE
  },
  defaultInfo: {
    phone: String,
    website: String,
    websiteInstagram: String
  },
  juso: {
    roadAddrPart1: String,         // 도로명 주소
    jibunAddr: String,             // 지번 주소
    siNm: String                   // 시/도
  },
  gps: {
    latitude: Double,
    longitude: Double
  },
  statusInfo: {
    parking: String,               // "발레 파킹", "주차 가능" 등
    menu: String                   // 메뉴 정보
  },
  foodTypes: [String]              // ["일식", "가이세키"]
}
```

### sikSin (식신 CP 데이터)
```javascript
{
  _id: Long,                       // 식신 고유 ID
  pname: String,                   // 식당명
  addr: String,                    // 주소 (지번)
  addr2: String,                   // 주소 (도로명)
  lat: Double,
  lng: Double,
  bestOrd: Number,                 // 식신 점수 (1~3)
  score: Number,                   // 사용자 평점
  hpSchCateNm: String,             // 음식 분류
  parkingYn: String,               // Y/N
  valletYn: String,                // Y/N
  menu: [{
    menuNm: String,
    price: Number
  }],
  province: String                 // 시/도
}
```

### michelin (미슐랭 CP 데이터)
```javascript
{
  _id: Long,                       // 미슐랭 고유 ID
  name: String,                    // 식당명
  _geoloc: {
    lat: Double,
    lng: Double
  },
  city: {
    name: String                   // "Seoul", "Busan"
  },
  cuisines: [{
    label: String                  // 음식 종류
  }],
  michelin_award: String,          // ONE_STAR, TWO_STAR, THREE_STAR
  green_star: String,              // 그린 스타 (null이면 없음)
  url: String                      // 미슐랭 가이드 상세 URL
}
```

### crawl_raw_data (정제 전 원본) - 선택적 사용
```javascript
{
  _id: ObjectId,
  source: String,                  // 크롤링 출처
  sourceId: String,                // 원본 ID
  rawData: Object,                 // 원본 데이터 (JSON)
  status: String,                  // PENDING, PROCESSED, FAILED
  processedAt: Date,
  restaurantId: ObjectId,          // 정제 후 연결된 레스토랑
  createdAt: Date
}
```

## 4.3 Valkey (캐시 & 임시 데이터)

### 캐시 키 설계
```
# 세션
session:{sessionId} -> JSON (user info)
TTL: 30분

# 사용자 캐시
user:{userId} -> JSON (user profile)
TTL: 1시간

# 레스토랑 캐시
restaurant:{restaurantId} -> JSON (restaurant detail)
TTL: 10분

# 검색 결과 캐시
search:{queryHash} -> JSON (search results)
TTL: 5분

# 인기 검색어
popular:search:daily -> Sorted Set (keyword -> score)
TTL: 24시간

popular:search:weekly -> Sorted Set
TTL: 7일

# 실시간 순위
ranking:restaurant:daily -> Sorted Set (restaurantId -> viewCount)
TTL: 24시간

# Rate Limiting
rate:{userId}:{endpoint} -> Counter
TTL: 1분

# 크롤링 큐
crawl:queue -> List (pending URLs)
crawl:processing -> Set (processing URLs)
crawl:completed:{date} -> Set (completed URLs)
```
