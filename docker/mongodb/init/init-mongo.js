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

print('MongoDB initialization completed successfully!');
print('Collections created: restaurant, blueRibbon_temp, sikSin_temp, michelin_temp, blueRibbon, sikSin, michelin, crawl_raw_data');
