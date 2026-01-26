'use client'

import { useState } from 'react'
import { Clock, ChevronDown, ChevronUp } from 'lucide-react'
import { cn } from '@/lib/utils'
import { formatBusinessHours } from '@/lib/utils/format'
import type { OperatingHour } from '@/types/restaurant'

export interface BusinessHoursProps {
  operatingHour: OperatingHour | null
  collapsible?: boolean
  className?: string
}

export function BusinessHours({
  operatingHour,
  collapsible = false,
  className,
}: BusinessHoursProps) {
  const [isExpanded, setIsExpanded] = useState(!collapsible)

  if (!operatingHour) {
    return (
      <div className={cn('flex flex-col items-center justify-center py-8 text-muted-foreground', className)}>
        <Clock className="h-8 w-8 mb-2" aria-hidden="true" />
        <p>영업시간 정보가 없습니다.</p>
      </div>
    )
  }

  const { open, close, openWeekend, closeWeekend, dayOff } = operatingHour
  const weekdayHours = formatBusinessHours(open, close)
  const weekendHours = formatBusinessHours(openWeekend, closeWeekend)
  const hasDayOff = dayOff != null && dayOff.length > 0

  const toggleExpanded = () => {
    setIsExpanded((prev) => !prev)
  }

  // 접기 가능 모드
  if (collapsible) {
    return (
      <div className={cn('space-y-2', className)}>
        <button
          type="button"
          onClick={toggleExpanded}
          className="flex w-full items-center justify-between text-left"
          aria-expanded={isExpanded}
          aria-label={`영업시간 ${isExpanded ? '접기' : '펼치기'}`}
        >
          <h4 className="flex items-center gap-2 text-sm font-semibold" role="heading" aria-level={4}>
            <Clock className="h-4 w-4" aria-hidden="true" />
            영업시간
          </h4>
          {isExpanded ? (
            <ChevronUp className="h-4 w-4" aria-hidden="true" />
          ) : (
            <ChevronDown className="h-4 w-4" aria-hidden="true" />
          )}
        </button>

        {isExpanded && (
          <div className="space-y-2 pl-6">
            <div className="flex justify-between text-sm">
              <span className="text-muted-foreground">평일</span>
              <span>{weekdayHours}</span>
            </div>
            <div className="flex justify-between text-sm">
              <span className="text-muted-foreground">주말</span>
              <span>{weekendHours}</span>
            </div>
            {hasDayOff && (
              <div className="flex justify-between text-sm">
                <span className="text-muted-foreground">휴무일</span>
                <span>{dayOff}</span>
              </div>
            )}
          </div>
        )}
      </div>
    )
  }

  // 기본 모드 (항상 펼침)
  return (
    <div className={cn('space-y-3', className)}>
      <h4 className="flex items-center gap-2 text-sm font-semibold" role="heading" aria-level={4}>
        <Clock className="h-4 w-4" aria-hidden="true" />
        영업시간
      </h4>
      <div className="space-y-2 pl-6">
        <div className="flex justify-between text-sm">
          <span className="text-muted-foreground">평일</span>
          <span>{weekdayHours}</span>
        </div>
        <div className="flex justify-between text-sm">
          <span className="text-muted-foreground">주말</span>
          <span>{weekendHours}</span>
        </div>
        {hasDayOff && (
          <div className="flex justify-between text-sm">
            <span className="text-muted-foreground">휴무일</span>
            <span>{dayOff}</span>
          </div>
        )}
      </div>
    </div>
  )
}
