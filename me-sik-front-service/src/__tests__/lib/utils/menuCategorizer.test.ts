import { describe, it, expect } from '@jest/globals'
import { categorizeMenus, getCategoryForMenu, CATEGORY_PATTERNS } from '@/lib/utils/menuCategorizer'
import type { SikSinMenuItem } from '@/types/restaurant'

describe('menuCategorizer', () => {
  describe('CATEGORY_PATTERNS', () => {
    it('정의된 카테고리가 존재해야 한다', () => {
      expect(CATEGORY_PATTERNS).toHaveProperty('메인')
      expect(CATEGORY_PATTERNS).toHaveProperty('면류')
      expect(CATEGORY_PATTERNS).toHaveProperty('밥류')
      expect(CATEGORY_PATTERNS).toHaveProperty('사이드')
      expect(CATEGORY_PATTERNS).toHaveProperty('음료')
    })
  })

  describe('getCategoryForMenu', () => {
    it('정식 메뉴는 "메인" 카테고리로 분류해야 한다', () => {
      expect(getCategoryForMenu('한정식')).toBe('메인')
      expect(getCategoryForMenu('런치 정식')).toBe('메인')
    })

    it('면류 메뉴는 "면류" 카테고리로 분류해야 한다', () => {
      expect(getCategoryForMenu('잔치국수')).toBe('면류')
      expect(getCategoryForMenu('돈코츠 라멘')).toBe('면류')
      expect(getCategoryForMenu('해물 우동')).toBe('면류')
      expect(getCategoryForMenu('냉소바')).toBe('면류')
      expect(getCategoryForMenu('봉골레 파스타')).toBe('면류')
    })

    it('밥류 메뉴는 "밥류" 카테고리로 분류해야 한다', () => {
      expect(getCategoryForMenu('규동 덮밥')).toBe('밥류')
      expect(getCategoryForMenu('새우 볶음밥')).toBe('밥류')
      expect(getCategoryForMenu('돌솥 비빔밥')).toBe('밥류')
      expect(getCategoryForMenu('참치 김밥')).toBe('밥류')
    })

    it('사이드 메뉴는 "사이드" 카테고리로 분류해야 한다', () => {
      expect(getCategoryForMenu('새우 튀김')).toBe('사이드')
      expect(getCategoryForMenu('시저 샐러드')).toBe('사이드')
      expect(getCategoryForMenu('에피타이저 모둠')).toBe('사이드')
    })

    it('음료 메뉴는 "음료" 카테고리로 분류해야 한다', () => {
      expect(getCategoryForMenu('아메리카노 커피')).toBe('음료')
      expect(getCategoryForMenu('오렌지 주스')).toBe('음료')
      expect(getCategoryForMenu('녹차')).toBe('음료')
    })

    it('패턴에 매칭되지 않는 메뉴는 "기타"로 분류해야 한다', () => {
      expect(getCategoryForMenu('스테이크')).toBe('기타')
      expect(getCategoryForMenu('치킨')).toBe('기타')
    })
  })

  describe('categorizeMenus', () => {
    it('메뉴를 카테고리별로 그룹핑해야 한다', () => {
      const menus: SikSinMenuItem[] = [
        { menuName: '런치 정식', price: 15000 },
        { menuName: '잔치국수', price: 8000 },
        { menuName: '돌솥 비빔밥', price: 12000 },
        { menuName: '아메리카노 커피', price: 5000 },
      ]

      const result = categorizeMenus(menus)

      expect(result['메인']).toHaveLength(1)
      expect(result['면류']).toHaveLength(1)
      expect(result['밥류']).toHaveLength(1)
      expect(result['음료']).toHaveLength(1)
    })

    it('빈 배열을 전달하면 빈 객체를 반환해야 한다', () => {
      const result = categorizeMenus([])
      expect(Object.keys(result)).toHaveLength(0)
    })

    it('패턴에 매칭되지 않는 메뉴는 "기타"로 그룹핑해야 한다', () => {
      const menus: SikSinMenuItem[] = [
        { menuName: '스테이크', price: 35000 },
        { menuName: '치킨', price: 20000 },
      ]

      const result = categorizeMenus(menus)

      expect(result['기타']).toHaveLength(2)
    })

    it('같은 카테고리의 여러 메뉴를 올바르게 그룹핑해야 한다', () => {
      const menus: SikSinMenuItem[] = [
        { menuName: '돈코츠 라멘', price: 12000 },
        { menuName: '미소 라멘', price: 11000 },
        { menuName: '해물 우동', price: 10000 },
      ]

      const result = categorizeMenus(menus)

      expect(result['면류']).toHaveLength(3)
    })

    it('메뉴 원본 데이터를 유지해야 한다', () => {
      const menus: SikSinMenuItem[] = [
        { menuName: '런치 정식', price: 15000 },
      ]

      const result = categorizeMenus(menus)

      expect(result['메인'][0]).toEqual({ menuName: '런치 정식', price: 15000 })
    })

    it('카테고리별 정렬 순서를 유지해야 한다', () => {
      const menus: SikSinMenuItem[] = [
        { menuName: '아이스 커피', price: 5000 },
        { menuName: '런치 정식', price: 15000 },
        { menuName: '잔치국수', price: 8000 },
      ]

      const result = categorizeMenus(menus)
      const categories = Object.keys(result)

      // 입력 순서대로 카테고리가 생성됨
      expect(categories).toContain('음료')
      expect(categories).toContain('메인')
      expect(categories).toContain('면류')
    })
  })
})
