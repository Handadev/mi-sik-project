/**
 * markerStyles 상수 테스트 (TDD - Red)
 */

import { describe, it, expect } from '@jest/globals';
import {
  CATEGORY_MARKER_STYLES,
  DEFAULT_MARKER_STYLE,
  type CategoryMarkerStyle,
} from '@/lib/constants/markerStyles';
import type { MainCategory } from '@/types/restaurant';

const ALL_CATEGORIES: MainCategory[] = [
  'KOREAN',
  'JAPANESE',
  'CHINESE',
  'WESTERN',
  'ASIAN',
  'CAFE',
  'MEAT',
  'SEAFOOD',
  'OTHER',
];

describe('CATEGORY_MARKER_STYLES', () => {
  it('9개 MainCategory 모두에 대해 스타일이 정의되어 있어야 함', () => {
    ALL_CATEGORIES.forEach((category) => {
      expect(CATEGORY_MARKER_STYLES[category]).toBeDefined();
    });
  });

  it.each(ALL_CATEGORIES)(
    '%s 스타일에 color, iconName, label이 존재해야 함',
    (category) => {
      const style: CategoryMarkerStyle = CATEGORY_MARKER_STYLES[category];
      expect(style.color).toMatch(/^#[0-9A-Fa-f]{6}$/);
      expect(typeof style.iconName).toBe('string');
      expect(style.iconName.length).toBeGreaterThan(0);
      expect(typeof style.label).toBe('string');
      expect(style.label.length).toBeGreaterThan(0);
    }
  );

  it('각 카테고리의 색상이 모두 고유해야 함', () => {
    const colors = ALL_CATEGORIES.map((c) => CATEGORY_MARKER_STYLES[c].color);
    const uniqueColors = new Set(colors);
    expect(uniqueColors.size).toBe(colors.length);
  });

  it('Stitch 디자인과 동일한 Material Icons 이름을 사용해야 함', () => {
    expect(CATEGORY_MARKER_STYLES.KOREAN.iconName).toBe('rice_bowl');
    expect(CATEGORY_MARKER_STYLES.JAPANESE.iconName).toBe('set_meal');
    expect(CATEGORY_MARKER_STYLES.CHINESE.iconName).toBe('ramen_dining');
    expect(CATEGORY_MARKER_STYLES.WESTERN.iconName).toBe('restaurant');
    expect(CATEGORY_MARKER_STYLES.CAFE.iconName).toBe('coffee');
    expect(CATEGORY_MARKER_STYLES.MEAT.iconName).toBe('dinner_dining');
    expect(CATEGORY_MARKER_STYLES.OTHER.iconName).toBe('more_horiz');
  });
});

describe('DEFAULT_MARKER_STYLE', () => {
  it('OTHER 카테고리와 동일해야 함', () => {
    expect(DEFAULT_MARKER_STYLE).toEqual(CATEGORY_MARKER_STYLES['OTHER']);
  });
});
