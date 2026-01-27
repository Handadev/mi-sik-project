# review-service CLAUDE.md

## Quick Reference

| 항목 | 값 |
|------|-----|
| 포트 | 8083 (HTTP), 9093 (gRPC) |
| 아키텍처 | Spring WebFlux (Reactive) |
| DB | MariaDB (R2DBC) |
| 역할 | 리뷰 CRUD, 평점 집계, 이미지 업로드 |

---

## 구현 상태 (Phase 4)

| 기능 | 상태 | Commit |
|------|------|--------|
| 4.1 리뷰 CRUD | ✅ 완료 | 30c2aac |
| 4.2 이미지 업로드 | ✅ 완료 | 04b42e3 |
| 4.3 평점 집계 | ✅ 완료 | 44dffb0 |
| 4.5-BE 좋아요/신고 | ⏳ 대기 | - |

### 다음 작업
- `POST /api/v1/reviews/{id}/like` - 좋아요 토글
- `POST /api/v1/reviews/{id}/report` - 신고 생성

---

## 기술 스택

| 기술 | 용도 |
|------|------|
| Spring Boot 4.0.2 | 프레임워크 |
| Spring Data R2DBC | MariaDB Reactive |
| gRPC | 서비스 간 통신 |
| Thumbnailator | 이미지 리사이징 |
| Valkey (Redis) | 평점 캐시 |

---

## 디렉토리 구조

```
src/main/java/org/mesik/review/
├── controller/ReviewController.java
├── service/
│   ├── ReviewService.java
│   ├── RatingAggregationService.java
│   └── ImageUploadService.java
├── repository/ReviewRepository.java
├── domain/Review.java
├── event/                    # 이벤트 기반 평점 업데이트
├── cache/                    # Redis 캐시
└── grpc/                     # gRPC 클라이언트
```

---

## 주요 API

| Method | Endpoint | 설명 | 상태 |
|--------|----------|------|------|
| GET | /api/v1/reviews | 리뷰 목록 | ✅ |
| POST | /api/v1/reviews | 리뷰 작성 | ✅ |
| GET | /api/v1/reviews/{id} | 리뷰 상세 | ✅ |
| PUT | /api/v1/reviews/{id} | 리뷰 수정 | ✅ |
| DELETE | /api/v1/reviews/{id} | 리뷰 삭제 | ✅ |
| POST | /api/v1/images | 이미지 업로드 | ✅ |
| POST | /api/v1/reviews/{id}/like | 좋아요 | ⏳ |
| POST | /api/v1/reviews/{id}/report | 신고 | ⏳ |

---

## 핵심 로직

### 평점 집계 (이벤트 기반)

```
리뷰 CUD → ReviewEvent 발행 → RatingUpdateEventListener
    → 평균 평점 재계산 → Redis 캐시 저장
    → gRPC로 restaurant-service에 전달 (예정)
```

### 이미지 업로드

| 항목 | 값 |
|------|-----|
| 허용 형식 | jpg, jpeg, png, webp |
| 최대 크기 | 5MB |
| 리뷰당 최대 | 5개 |
| 저장 위치 | 로컬 (개발), S3 (운영) |

---

## 주의사항

1. **WebFlux**: `block()` 호출 금지
2. **권한 검증**: 수정/삭제 시 작성자 확인 필수
3. **Soft Delete**: `status = DELETED`로 처리
4. **동시성**: 좋아요 카운트 DB 레벨 처리

---

## 참조 문서

| 문서 | 경로 |
|------|------|
| API 설계 | `docs/prd/05-api.md` - 5.4 |
| 데이터 모델 | `docs/prd/04-data-model.md` - 4.1 |
