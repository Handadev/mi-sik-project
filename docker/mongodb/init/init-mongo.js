// MongoDB 초기화 스크립트
// Phase 1: 프로젝트 기반 구축

// matzip 데이터베이스 사용
db = db.getSiblingDB('matzip');

// 컬렉션 생성 및 인덱스

// 1. restaurant 컬렉션 (통합 레스토랑 데이터)
db.createCollection('restaurant');
db.restaurant.createIndex({ "coordinates": "2dsphere" });
db.restaurant.createIndex({ "name": "text" });
db.restaurant.createIndex({ "cpId.blueRibbonId": 1 });
db.restaurant.createIndex({ "cpId.sikSinId": 1 });
db.restaurant.createIndex({ "cpId.michelinId": 1 });
db.restaurant.createIndex({ "h3Index.resSix": 1 });
db.restaurant.createIndex({ "province": 1 });
db.restaurant.createIndex({ "foodTypes": 1 });

// 2. 크롤링 원본 데이터 컬렉션 (임시)
db.createCollection('blueRibbon_temp');
db.blueRibbon_temp.createIndex({ "createdAt": 1 }, { expireAfterSeconds: 604800 }); // 7일 후 삭제

db.createCollection('sikSin_temp');
db.sikSin_temp.createIndex({ "createdAt": 1 }, { expireAfterSeconds: 604800 });

db.createCollection('michelin_temp');
db.michelin_temp.createIndex({ "createdAt": 1 }, { expireAfterSeconds: 604800 });

// 3. 정제된 CP 데이터 컬렉션
db.createCollection('blueRibbon');
db.blueRibbon.createIndex({ "_id": 1 });
db.blueRibbon.createIndex({ "headerInfo.nameKR": "text" });

db.createCollection('sikSin');
db.sikSin.createIndex({ "_id": 1 });
db.sikSin.createIndex({ "pname": "text" });

db.createCollection('michelin');
db.michelin.createIndex({ "_id": 1 });
db.michelin.createIndex({ "name": "text" });

// 4. 크롤링 원본 데이터 (선택적)
db.createCollection('crawl_raw_data');
db.crawl_raw_data.createIndex({ "source": 1, "sourceId": 1 });
db.crawl_raw_data.createIndex({ "status": 1 });
db.crawl_raw_data.createIndex({ "createdAt": 1 });

// 5. 개발/테스트용 샘플 레스토랑 데이터
db.restaurant.insertMany([
  {
    _id: "sample-001",
    cpId: {
      blueRibbonId: NumberLong(10001),
      sikSinId: NumberLong(20001),
      michelinId: NumberLong(30001)
    },
    name: "스시 오마카세 미도리",
    address: "서울특별시 강남구 테헤란로 123",
    coordinates: {
      type: "Point",
      coordinates: [127.0276, 37.4979]  // [longitude, latitude]
    },
    phone: "02-1234-5678",
    site: {
      restaurantSite: "https://midori-sushi.kr",
      blueRibbonSite: "https://blueribbon.co.kr/restaurant/10001",
      sikSinSite: "https://sikshin.co.kr/store/20001",
      michelinSite: "https://guide.michelin.com/kr/ko/restaurant/30001"
    },
    foodTypes: ["일식", "스시", "오마카세"],
    parkingYn: "AVAILABLE",
    valetYn: "AVAILABLE",
    province: "SEOUL",
    score: {
      blueRibbonScore: {
        ribbonCount: "RIBBON_THREE"
      },
      sikSinScore: {
        sikSinCount: 3,
        userScore: 4.8
      },
      michelinScore: {
        michelinType: "TWO_STAR",
        isGreenStar: false
      }
    },
    operatingHour: {
      open: "12:00",
      close: "22:00",
      openWeekend: "12:00",
      closeWeekend: "21:00",
      dayOff: "일요일"
    },
    h3Index: {
      resFive: "85305b2a3ffffff",
      resSix: "86305b2a7ffffff",
      resSeven: "87305b2a7ffffff",
      resEight: "88305b2a7ffffff"
    },
    menu: {
      blueRibbonMenu: "오마카세 런치 150,000원 / 오마카세 디너 250,000원",
      sikSinMenu: [
        { menuNm: "런치 오마카세", price: 150000 },
        { menuNm: "디너 오마카세", price: 250000 }
      ]
    },
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    _id: "sample-002",
    cpId: {
      blueRibbonId: NumberLong(10002),
      sikSinId: NumberLong(20002),
      michelinId: null
    },
    name: "한우명가 강남본점",
    address: "서울특별시 서초구 서초대로 456",
    coordinates: {
      type: "Point",
      coordinates: [127.0246, 37.4923]
    },
    phone: "02-2345-6789",
    site: {
      restaurantSite: "https://hanwoo-myungga.kr",
      blueRibbonSite: "https://blueribbon.co.kr/restaurant/10002",
      sikSinSite: "https://sikshin.co.kr/store/20002",
      michelinSite: null
    },
    foodTypes: ["한식", "소고기", "구이"],
    parkingYn: "AVAILABLE",
    valetYn: "NOT_AVAILABLE",
    province: "SEOUL",
    score: {
      blueRibbonScore: {
        ribbonCount: "RIBBON_TWO"
      },
      sikSinScore: {
        sikSinCount: 2,
        userScore: 4.5
      },
      michelinScore: null
    },
    operatingHour: {
      open: "11:30",
      close: "22:00",
      openWeekend: "11:30",
      closeWeekend: "22:00",
      dayOff: "월요일"
    },
    h3Index: {
      resFive: "85305b2b3ffffff",
      resSix: "86305b2b7ffffff",
      resSeven: "87305b2b7ffffff",
      resEight: "88305b2b7ffffff"
    },
    menu: {
      blueRibbonMenu: "한우 등심 세트 180,000원 / 한우 특선 250,000원",
      sikSinMenu: [
        { menuNm: "한우 등심 세트", price: 180000 },
        { menuNm: "한우 특선 코스", price: 250000 },
        { menuNm: "육회", price: 35000 }
      ]
    },
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    _id: "sample-003",
    cpId: {
      blueRibbonId: NumberLong(10003),
      sikSinId: null,
      michelinId: NumberLong(30003)
    },
    name: "라멘 이치란 홍대점",
    address: "서울특별시 마포구 홍익로 789",
    coordinates: {
      type: "Point",
      coordinates: [126.9246, 37.5563]
    },
    phone: "02-3456-7890",
    site: {
      restaurantSite: "https://ichiran.kr",
      blueRibbonSite: "https://blueribbon.co.kr/restaurant/10003",
      sikSinSite: null,
      michelinSite: "https://guide.michelin.com/kr/ko/restaurant/30003"
    },
    foodTypes: ["일식", "라멘"],
    parkingYn: "NOT_AVAILABLE",
    valetYn: "NOT_AVAILABLE",
    province: "SEOUL",
    score: {
      blueRibbonScore: {
        ribbonCount: "RIBBON_ONE"
      },
      sikSinScore: null,
      michelinScore: {
        michelinType: "ONE_STAR",
        isGreenStar: false
      }
    },
    operatingHour: {
      open: "11:00",
      close: "23:00",
      openWeekend: "11:00",
      closeWeekend: "24:00",
      dayOff: null
    },
    h3Index: {
      resFive: "85305b3a3ffffff",
      resSix: "86305b3a7ffffff",
      resSeven: "87305b3a7ffffff",
      resEight: "88305b3a7ffffff"
    },
    menu: {
      blueRibbonMenu: "이치란 라멘 15,000원",
      sikSinMenu: []
    },
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    _id: "sample-004",
    cpId: {
      blueRibbonId: null,
      sikSinId: NumberLong(20004),
      michelinId: null
    },
    name: "청담동 순대국",
    address: "서울특별시 강남구 청담동 12-3",
    coordinates: {
      type: "Point",
      coordinates: [127.0472, 37.5198]
    },
    phone: "02-4567-8901",
    site: {
      restaurantSite: null,
      blueRibbonSite: null,
      sikSinSite: "https://sikshin.co.kr/store/20004",
      michelinSite: null
    },
    foodTypes: ["한식", "국밥", "순대"],
    parkingYn: "NOT_AVAILABLE",
    valetYn: "NOT_AVAILABLE",
    province: "SEOUL",
    score: {
      blueRibbonScore: null,
      sikSinScore: {
        sikSinCount: 1,
        userScore: 4.2
      },
      michelinScore: null
    },
    operatingHour: {
      open: "06:00",
      close: "21:00",
      openWeekend: "06:00",
      closeWeekend: "21:00",
      dayOff: "일요일"
    },
    h3Index: {
      resFive: "85305b2c3ffffff",
      resSix: "86305b2c7ffffff",
      resSeven: "87305b2c7ffffff",
      resEight: "88305b2c7ffffff"
    },
    menu: {
      blueRibbonMenu: null,
      sikSinMenu: [
        { menuNm: "순대국", price: 10000 },
        { menuNm: "순대국 특", price: 12000 },
        { menuNm: "모듬 순대", price: 15000 }
      ]
    },
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    _id: "sample-005",
    cpId: {
      blueRibbonId: NumberLong(10005),
      sikSinId: NumberLong(20005),
      michelinId: NumberLong(30005)
    },
    name: "정식당",
    address: "서울특별시 강남구 도산대로 123",
    coordinates: {
      type: "Point",
      coordinates: [127.0391, 37.5247]
    },
    phone: "02-5678-9012",
    site: {
      restaurantSite: "https://jungsik.kr",
      blueRibbonSite: "https://blueribbon.co.kr/restaurant/10005",
      sikSinSite: "https://sikshin.co.kr/store/20005",
      michelinSite: "https://guide.michelin.com/kr/ko/restaurant/30005"
    },
    foodTypes: ["한식", "모던 한식", "파인다이닝"],
    parkingYn: "AVAILABLE",
    valetYn: "AVAILABLE",
    province: "SEOUL",
    score: {
      blueRibbonScore: {
        ribbonCount: "RIBBON_THREE"
      },
      sikSinScore: {
        sikSinCount: 3,
        userScore: 4.9
      },
      michelinScore: {
        michelinType: "TWO_STAR",
        isGreenStar: true
      }
    },
    operatingHour: {
      open: "12:00",
      close: "15:00",
      openWeekend: "12:00",
      closeWeekend: "15:00",
      dayOff: "일요일, 월요일"
    },
    h3Index: {
      resFive: "85305b2d3ffffff",
      resSix: "86305b2d7ffffff",
      resSeven: "87305b2d7ffffff",
      resEight: "88305b2d7ffffff"
    },
    menu: {
      blueRibbonMenu: "정식 런치 코스 120,000원 / 정식 디너 코스 200,000원",
      sikSinMenu: [
        { menuNm: "런치 코스", price: 120000 },
        { menuNm: "디너 코스", price: 200000 }
      ]
    },
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    _id: "sample-006",
    cpId: {
      blueRibbonId: NumberLong(10006),
      sikSinId: NumberLong(20006),
      michelinId: null
    },
    name: "을지로 노가리 골목 원조집",
    address: "서울특별시 중구 을지로 234",
    coordinates: {
      type: "Point",
      coordinates: [126.9910, 37.5660]
    },
    phone: "02-6789-0123",
    site: {
      restaurantSite: null,
      blueRibbonSite: "https://blueribbon.co.kr/restaurant/10006",
      sikSinSite: "https://sikshin.co.kr/store/20006",
      michelinSite: null
    },
    foodTypes: ["한식", "주점", "안주"],
    parkingYn: "NOT_AVAILABLE",
    valetYn: "NOT_AVAILABLE",
    province: "SEOUL",
    score: {
      blueRibbonScore: {
        ribbonCount: "RIBBON_ONE"
      },
      sikSinScore: {
        sikSinCount: 2,
        userScore: 4.3
      },
      michelinScore: null
    },
    operatingHour: {
      open: "17:00",
      close: "24:00",
      openWeekend: "17:00",
      closeWeekend: "24:00",
      dayOff: "일요일"
    },
    h3Index: {
      resFive: "85305b1a3ffffff",
      resSix: "86305b1a7ffffff",
      resSeven: "87305b1a7ffffff",
      resEight: "88305b1a7ffffff"
    },
    menu: {
      blueRibbonMenu: "노가리 8,000원 / 골뱅이 무침 15,000원",
      sikSinMenu: [
        { menuNm: "노가리", price: 8000 },
        { menuNm: "골뱅이 무침", price: 15000 },
        { menuNm: "두부 김치", price: 12000 }
      ]
    },
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    _id: "sample-007",
    cpId: {
      blueRibbonId: null,
      sikSinId: NumberLong(20007),
      michelinId: NumberLong(30007)
    },
    name: "밍글스",
    address: "서울특별시 강남구 논현로 123",
    coordinates: {
      type: "Point",
      coordinates: [127.0338, 37.5148]
    },
    phone: "02-7890-1234",
    site: {
      restaurantSite: "https://mingles.co.kr",
      blueRibbonSite: null,
      sikSinSite: "https://sikshin.co.kr/store/20007",
      michelinSite: "https://guide.michelin.com/kr/ko/restaurant/30007"
    },
    foodTypes: ["한식", "모던 한식", "파인다이닝"],
    parkingYn: "AVAILABLE",
    valetYn: "AVAILABLE",
    province: "SEOUL",
    score: {
      blueRibbonScore: null,
      sikSinScore: {
        sikSinCount: 3,
        userScore: 4.7
      },
      michelinScore: {
        michelinType: "TWO_STAR",
        isGreenStar: false
      }
    },
    operatingHour: {
      open: "12:00",
      close: "22:00",
      openWeekend: "12:00",
      closeWeekend: "22:00",
      dayOff: "일요일"
    },
    h3Index: {
      resFive: "85305b2e3ffffff",
      resSix: "86305b2e7ffffff",
      resSeven: "87305b2e7ffffff",
      resEight: "88305b2e7ffffff"
    },
    menu: {
      blueRibbonMenu: null,
      sikSinMenu: [
        { menuNm: "런치 코스", price: 95000 },
        { menuNm: "디너 코스", price: 165000 }
      ]
    },
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    _id: "sample-008",
    cpId: {
      blueRibbonId: NumberLong(10008),
      sikSinId: NumberLong(20008),
      michelinId: null
    },
    name: "광장시장 육회자매집",
    address: "서울특별시 종로구 창경궁로 88 광장시장",
    coordinates: {
      type: "Point",
      coordinates: [127.0099, 37.5701]
    },
    phone: "02-8901-2345",
    site: {
      restaurantSite: null,
      blueRibbonSite: "https://blueribbon.co.kr/restaurant/10008",
      sikSinSite: "https://sikshin.co.kr/store/20008",
      michelinSite: null
    },
    foodTypes: ["한식", "육회", "시장음식"],
    parkingYn: "NOT_AVAILABLE",
    valetYn: "NOT_AVAILABLE",
    province: "SEOUL",
    score: {
      blueRibbonScore: {
        ribbonCount: "RIBBON_TWO"
      },
      sikSinScore: {
        sikSinCount: 2,
        userScore: 4.4
      },
      michelinScore: null
    },
    operatingHour: {
      open: "10:00",
      close: "22:00",
      openWeekend: "10:00",
      closeWeekend: "22:00",
      dayOff: "일요일"
    },
    h3Index: {
      resFive: "85305b0a3ffffff",
      resSix: "86305b0a7ffffff",
      resSeven: "87305b0a7ffffff",
      resEight: "88305b0a7ffffff"
    },
    menu: {
      blueRibbonMenu: "육회 20,000원 / 육사시미 25,000원",
      sikSinMenu: [
        { menuNm: "육회", price: 20000 },
        { menuNm: "육사시미", price: 25000 },
        { menuNm: "육회 비빔밥", price: 15000 }
      ]
    },
    createdAt: new Date(),
    updatedAt: new Date()
  }
]);

print('MongoDB initialization completed successfully!');
print('Collections created: restaurant, blueRibbon_temp, sikSin_temp, michelin_temp, blueRibbon, sikSin, michelin, crawl_raw_data');
print('Sample data inserted: 8 restaurants');
