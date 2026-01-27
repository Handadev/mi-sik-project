import type { SikSinMenuItem } from '@/types/restaurant'

/**
 * 메뉴 카테고리 분류를 위한 패턴 정의
 * key: 카테고리명, value: 메뉴명에 포함될 키워드 목록
 */
export const CATEGORY_PATTERNS: Record<string, string[]> = {
  메인: ['정식', '세트', '코스', '오마카세'],
  면류: ['국수', '라멘', '우동', '소바', '파스타'],
  밥류: ['덮밥', '볶음밥', '비빔밥', '김밥'],
  사이드: ['튀김', '샐러드', '에피타이저'],
  음료: ['커피', '음료', '주스', '차'],
}

/**
 * 메뉴명을 기반으로 카테고리를 반환합니다.
 * @param menuName 메뉴 이름
 * @returns 카테고리명 (매칭되지 않으면 '기타')
 */
export function getCategoryForMenu(menuName: string): string {
  for (const [category, patterns] of Object.entries(CATEGORY_PATTERNS)) {
    for (const pattern of patterns) {
      if (menuName.includes(pattern)) {
        return category
      }
    }
  }
  return '기타'
}

/**
 * 메뉴 배열을 카테고리별로 그룹핑합니다.
 * @param menus SikSinMenuItem 배열
 * @returns 카테고리를 key로, 해당 카테고리의 메뉴 배열을 value로 갖는 객체
 */
export function categorizeMenus(
  menus: SikSinMenuItem[]
): Record<string, SikSinMenuItem[]> {
  if (menus.length === 0) {
    return {}
  }

  const categorized: Record<string, SikSinMenuItem[]> = {}

  for (const menu of menus) {
    const category = getCategoryForMenu(menu.menuName)

    if (!categorized[category]) {
      categorized[category] = []
    }
    categorized[category].push(menu)
  }

  return categorized
}
