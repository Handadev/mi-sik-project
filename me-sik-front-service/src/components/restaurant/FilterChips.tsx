'use client';

/**
 * FilterChips - 필터 칩 컴포넌트
 */

import { Clock, ParkingCircle } from 'lucide-react';
import { cn } from '@/lib/utils';

export type FilterValue = 'open' | 'parking';

interface FilterOption {
  value: FilterValue;
  label: string;
  icon: typeof Clock;
}

const FILTERS: FilterOption[] = [
  { value: 'open', label: '영업중', icon: Clock },
  { value: 'parking', label: '주차가능', icon: ParkingCircle },
];

export interface FilterChipsProps {
  activeFilters: FilterValue[];
  onToggle: (filter: FilterValue) => void;
  className?: string;
}

export function FilterChips({ activeFilters, onToggle, className }: FilterChipsProps) {
  return (
    <div
      role="group"
      aria-label="추가 필터"
      className={cn('flex gap-2', className)}
    >
      {FILTERS.map((filter) => {
        const isActive = activeFilters.includes(filter.value);
        const Icon = filter.icon;

        return (
          <button
            key={filter.value}
            type="button"
            onClick={() => onToggle(filter.value)}
            aria-pressed={isActive}
            className={cn(
              'inline-flex items-center gap-1.5 rounded-full px-3 py-1.5 text-sm font-medium transition-colors',
              'focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2',
              isActive
                ? 'bg-primary text-primary-foreground'
                : 'bg-secondary text-secondary-foreground hover:bg-secondary/80'
            )}
          >
            <Icon className="h-3.5 w-3.5" aria-hidden="true" />
            {filter.label}
          </button>
        );
      })}
    </div>
  );
}
