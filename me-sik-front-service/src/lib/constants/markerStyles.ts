import type { MainCategory } from '@/types/restaurant';

export interface CategoryMarkerStyle {
  color: string;
  iconName: string;
  label: string;
}

export const CATEGORY_MARKER_STYLES: Record<MainCategory, CategoryMarkerStyle> = {
  KOREAN: {
    color: '#EA2A33',
    iconName: 'rice_bowl',
    label: '한식',
  },
  JAPANESE: {
    color: '#F06292',
    iconName: 'set_meal',
    label: '일식',
  },
  CHINESE: {
    color: '#FFB300',
    iconName: 'ramen_dining',
    label: '중식',
  },
  WESTERN: {
    color: '#1E88E5',
    iconName: 'restaurant',
    label: '양식',
  },
  ASIAN: {
    color: '#26A69A',
    iconName: 'ramen_dining',
    label: '아시안',
  },
  CAFE: {
    color: '#795548',
    iconName: 'coffee',
    label: '카페',
  },
  MEAT: {
    color: '#B71C1C',
    iconName: 'dinner_dining',
    label: '고기',
  },
  SEAFOOD: {
    color: '#0277BD',
    iconName: 'set_meal',
    label: '해산물',
  },
  OTHER: {
    color: '#78909C',
    iconName: 'more_horiz',
    label: '기타',
  },
};

export const DEFAULT_MARKER_STYLE: CategoryMarkerStyle = CATEGORY_MARKER_STYLES['OTHER'];

export function getCategoryMarkerStyle(
  category: MainCategory | null | undefined
): CategoryMarkerStyle {
  if (!category) return DEFAULT_MARKER_STYLE;
  return CATEGORY_MARKER_STYLES[category] ?? DEFAULT_MARKER_STYLE;
}
