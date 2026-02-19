# restaurant-service/domain

MongoDB Document 도메인 모델 및 Enum 정의.

## 파일 목록

### document/
| 파일 | 역할 |
|------|------|
| `Restaurant.java` | 음식점 메인 도큐먼트 (`@Document("restaurants")`) |
| `CpId.java` | CP(콘텐츠 파트너) 식별자 임베디드 객체 |
| `Score.java` | CP별 점수 임베디드 객체 |
| `H3Index.java` | H3 해상도별 인덱스 값 임베디드 객체 |
| `Menu.java` | 메뉴 정보 임베디드 객체 |
| `OperatingHour.java` | 영업 시간 임베디드 객체 |
| `SikSinMenuItem.java` | 식신 메뉴 아이템 임베디드 객체 |
| `Site.java` | 외부 URL 임베디드 객체 |

### enums/
| 파일 | 역할 |
|------|------|
| `MainCategory.java` | 음식 대카테고리 (한식, 중식, 일식 등) |
| `MichelinType.java` | 미슐랭 등급 (ONE_STAR, BIB_GOURMAND 등) |
| `ParkingStatus.java` | 주차 가능 여부 |
| `Province.java` | 지역/도 (SEOUL, BUSAN 등) |
| `RibbonType.java` | 블루리본 등급 |

## 코딩 패턴

```java
// MongoDB Document: @Document + GeoJSON Point
@Document("restaurants")
public class Restaurant {
    @Id private String id;
    private GeoJsonPoint coordinates; // 2dsphere 인덱스 필드
    private H3Index h3Index;          // H3 해상도별 인덱스
    // ...
}
```

## 주의사항

- Enum 변환: `config/converter/` 패키지의 ReadConverter 사용 (MongoDB ↔ Java Enum)
- `coordinates`: GeoJSON 형식 (`[lng, lat]` 순서), 2dsphere 인덱스 필수
- `h3Index`: 해상도 5/6/7/8 모두 저장 (줌 레벨별 캐시 조회에 사용)
