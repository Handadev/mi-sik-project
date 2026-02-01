# 작업 일지 - 2026-02-01

## 작업 목표
- 메인 페이지 지도 초기화 시 현재 위치 기반으로 설정
- 위경도 기반 음식점 호출 API 연동

## 작업 내역

### [x] Phase 1: 현재 위치 기반 지도 초기화 및 API 연동

#### 1-1: Geolocation 훅 구현
- [x] 1-1-1: useGeolocation 훅 테스트 작성
- [x] 1-1-2: useGeolocation 훅 구현
- [x] 1-1-3: 테스트 통과 확인 (9/9 pass)

#### 1-2: 메인 페이지 연동
- [x] 1-2-1: HomePage 테스트 작성 (위치 기반 초기화)
- [x] 1-2-2: HomePage에 현재 위치 기반 지도 초기화 적용
- [x] 1-2-3: 음식점 목록 API 연동 (useMapMarkers 활용)
- [x] 1-2-4: 테스트 통과 및 검증 (29/29 pass)

## 메모
- 기존 useMapMarkers 훅이 위경도 기반 API 호출 지원
- 위치 권한 거부 시 기본 위치(서울 시청 37.5665, 126.978) 사용
- Geolocation API: navigator.geolocation.getCurrentPosition()
