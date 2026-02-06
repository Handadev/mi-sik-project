# user-service 작업 일지 - 2026-02-06

## 작업 내역

### [x] Phase 1: Proto 정의
- [x] user.proto에 2개 RPC 추가
  - GetUserCountByDateRange: 기간별 가입자 수
  - GetUserStats: 사용자 통계 (전체/활성)
- [x] EmptyRequest, UserStatsResponse 메시지 타입 추가

### [x] Phase 2: gRPC 서버 구현
- [x] UserRepository에 countByDateRange 메서드 추가 (DateLabelCount record)
- [x] UserServiceGrpcServer에 getUserCountByDateRange() 구현
- [x] UserServiceGrpcServer에 getUserStats() 구현
- [x] Proto 컴파일 확인
- [x] 서비스 빌드 확인

## 메모
- MariaDB DATE_FORMAT 사용
- countByStatus(ACTIVE) 기존 메서드 활용
- R2DBC @Query 사용
