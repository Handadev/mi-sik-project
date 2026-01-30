/**
 * MongoDB 마이그레이션 스크립트: mainCategory 필드 추가
 *
 * 사용법:
 * mongosh mongodb://localhost:27017/mesik < scripts/migration/add-main-category.js
 *
 * 또는 Docker 환경에서:
 * docker exec -i mesik-mongodb mongosh mesik < scripts/migration/add-main-category.js
 */

// 카테고리 매핑 규칙
const CATEGORY_KEYWORDS = {
  KOREAN: [
    '한식', '한정식', '국밥', '백반', '찌개', '비빔밥', '삼계탕',
    '냉면', '칼국수', '족발', '보쌈', '막국수', '감자탕', '순대', '수육',
    '전골', '불고기', '설렁탕', '해장국', '곰탕', '육개장', '된장찌개',
    '김치찌개', '반찬', '쌈밥', '청국장', '추어탕', '떡', '떡국', '만둣국',
    '잔치국수', '수제비', '콩나물국', '순두부찌개', '묵', '한식당'
  ],
  JAPANESE: [
    '일식', '스시', '초밥', '라멘', '우동', '오마카세', '돈카츠',
    '일본가정식', '카이세키', '이자카야', '야키토리', '덴푸라', '소바',
    '가츠동', '규동', '텐동', '사시미', '롤', '일본', '회전초밥',
    '철판요리', '모밀', '메밀', '규카츠', '카레', '일본식카레'
  ],
  CHINESE: [
    '중식', '딤섬', '마라', '짜장면', '짬뽕', '훠궈', '양꼬치',
    '중화요리', '탕수육', '만두', '짜장', '유린기', '깐풍기',
    '라조기', '팔보채', '마파두부', '볶음밥', '울면', '군만두',
    '중국', '사천', '베이징', '상해', '광동'
  ],
  WESTERN: [
    '양식', '파스타', '스테이크', '피자', '햄버거', '프렌치', '이탈리안',
    '브런치', '비스트로', '그릴', '리조또', '샐러드', '오믈렛',
    '수프', '스프', '바게트', '와인바', '와인',
    '미국식', '유럽', '지중해', '멕시칸', '타코', '부리또'
  ],
  ASIAN: [
    '태국', '베트남', '인도', '동남아', '쌀국수', '커리', '타이',
    '분짜', '반미', '팟타이', '똠양꿍', '나시고렝', '포', '월남쌈',
    '스프링롤', '탄두리', '난', '마살라', '인도네시아', '말레이시아',
    '싱가포르', '아시아', '에스닉'
  ],
  CAFE: [
    '카페', '디저트', '베이커리', '케이크', '커피', '빵', '아이스크림',
    '마카롱', '크로와상', '타르트', '쿠키', '브라우니', '파이',
    '젤라또', '와플', '팬케이크', '티', '티룸', '차', '음료',
    '주스', '스무디', '베이글', '도넛', '페이스트리'
  ],
  MEAT: [
    '삼겹살', '갈비', '고기구이', 'BBQ', '바베큐', '한우', '소고기',
    '돼지고기', '곱창', '닭갈비', '치킨', '닭요리', '육류', '구이',
    '양고기', '오리', '오리고기', '숯불', '연탄', '무한리필',
    '정육', '정육식당', '막창', '대창', '껍데기', '뒷고기',
    '항정살', '목살', '갈매기살', '꽃등심', '안창살', '부채살'
  ],
  SEAFOOD: [
    '회', '해산물', '조개', '생선', '횟집', '해물', '굴', '새우',
    '게', '장어', '복어', '광어', '우럭', '연어', '참치', '대게',
    '킹크랩', '랍스타', '전복', '문어', '낙지', '오징어',
    '조개구이', '아귀', '가자미', '방어', '도미'
  ]
};

// 카테고리 우선순위 (인덱스가 낮을수록 높은 우선순위)
const CATEGORY_PRIORITY = [
  'KOREAN', 'JAPANESE', 'CHINESE', 'WESTERN', 'ASIAN', 'CAFE', 'MEAT', 'SEAFOOD', 'OTHER'
];

/**
 * foodType을 MainCategory로 매핑
 */
function mapToMainCategory(foodType) {
  if (!foodType || typeof foodType !== 'string') {
    return 'OTHER';
  }

  const normalizedType = foodType.trim();

  // 정확한 매칭
  for (const [category, keywords] of Object.entries(CATEGORY_KEYWORDS)) {
    for (const keyword of keywords) {
      if (normalizedType.toLowerCase() === keyword.toLowerCase()) {
        return category;
      }
    }
  }

  // 입력값이 키워드를 포함하는 경우
  for (const [category, keywords] of Object.entries(CATEGORY_KEYWORDS)) {
    for (const keyword of keywords) {
      if (normalizedType.toLowerCase().includes(keyword.toLowerCase())) {
        return category;
      }
    }
  }

  return 'OTHER';
}

/**
 * 여러 foodTypes에서 대표 MainCategory 결정
 */
function determineMainCategory(foodTypes) {
  if (!foodTypes || foodTypes.length === 0) {
    return 'OTHER';
  }

  // 각 카테고리별 빈도 계산
  const categoryCount = {};
  CATEGORY_PRIORITY.forEach(cat => categoryCount[cat] = 0);

  for (const foodType of foodTypes) {
    const category = mapToMainCategory(foodType);
    categoryCount[category] = (categoryCount[category] || 0) + 1;
  }

  // OTHER가 아닌 카테고리 중 가장 많은 빈도 찾기
  let maxCount = 0;
  for (const category of CATEGORY_PRIORITY) {
    if (category !== 'OTHER' && categoryCount[category] > maxCount) {
      maxCount = categoryCount[category];
    }
  }

  if (maxCount === 0) {
    return 'OTHER';
  }

  // 동점인 경우 우선순위가 높은 카테고리 반환
  for (const category of CATEGORY_PRIORITY) {
    if (category !== 'OTHER' && categoryCount[category] === maxCount) {
      return category;
    }
  }

  return 'OTHER';
}

// 마이그레이션 실행
print('=== mainCategory 마이그레이션 시작 ===');

const db = db.getSiblingDB('mesik');
const collection = db.getCollection('restaurant');

// mainCategory가 없는 문서 수 확인
const totalCount = collection.countDocuments({ mainCategory: { $exists: false } });
print(`마이그레이션 대상: ${totalCount}개 문서`);

if (totalCount === 0) {
  print('마이그레이션할 문서가 없습니다.');
} else {
  let processedCount = 0;
  let otherCount = 0;
  const categoryCounts = {};
  CATEGORY_PRIORITY.forEach(cat => categoryCounts[cat] = 0);

  // mainCategory가 없는 문서들을 순회하며 업데이트
  const cursor = collection.find({ mainCategory: { $exists: false } });

  while (cursor.hasNext()) {
    const doc = cursor.next();
    const foodTypes = doc.foodTypes || [];
    const mainCategory = determineMainCategory(foodTypes);

    collection.updateOne(
      { _id: doc._id },
      { $set: { mainCategory: mainCategory } }
    );

    categoryCounts[mainCategory]++;
    if (mainCategory === 'OTHER') {
      otherCount++;
    }
    processedCount++;

    if (processedCount % 100 === 0) {
      print(`처리 중: ${processedCount}/${totalCount}`);
    }
  }

  print('\n=== 마이그레이션 완료 ===');
  print(`총 처리: ${processedCount}개 문서`);
  print('\n카테고리별 분포:');
  for (const category of CATEGORY_PRIORITY) {
    const count = categoryCounts[category];
    const percentage = ((count / processedCount) * 100).toFixed(1);
    print(`  ${category}: ${count}개 (${percentage}%)`);
  }

  const otherPercentage = ((otherCount / processedCount) * 100).toFixed(1);
  print(`\nOTHER 비율: ${otherPercentage}%`);

  if (parseFloat(otherPercentage) > 10) {
    print('⚠️ 경고: OTHER 비율이 10%를 초과합니다. 키워드 매핑 개선이 필요할 수 있습니다.');
  }
}

print('\n마이그레이션 스크립트 종료');
