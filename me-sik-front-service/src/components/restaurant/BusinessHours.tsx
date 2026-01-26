'use client'

import { useState } from 'react'
import { Clock, ChevronDown, ChevronUp } from 'lucide-react'
import { cn } from '@/lib/utils'
import { formatBusinessHours, isCurrentlyOpen, isWeekend } from '@/lib/utils/format'
import { Badge } from '@/components/ui/badge'
import type { OperatingHour } from '@/types/restaurant'

export interface BusinessHoursProps {
  operatingHour: OperatingHour | null
  collapsible?: boolean
  showStatus?: boolean
  className?: string
}

export function BusinessHours({
  operatingHour,
  collapsible = false,
  showStatus = false,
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

  // 현재 영업 상태 계산
  const getOpenStatus = () => {
    if (!showStatus) return null
    const weekend = isWeekend()
    const currentOpen = weekend ? openWeekend : open
    const currentClose = weekend ? closeWeekend : close
    return isCurrentlyOpen(currentOpen, currentClose)
  }
  const openStatus = getOpenStatus()

  const toggleExpanded = () => {
    setIsExpanded((prev) => !prev)
  }

  // 접기 가능 모드
  if (collapsible) {
    return (
      <div className={cn('space-y-2', className)}>
        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={toggleExpanded}
            className="flex flex-1 items-center justify-between text-left"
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
          {openStatus !== null && (
            <Badge variant={openStatus ? 'default' : 'secondary'}>
              {openStatus ? '영업중' : '영업종료'}
            </Badge>
          )}
        </div>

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
      <div className="flex items-center justify-between">
        <h4 className="flex items-center gap-2 text-sm font-semibold" role="heading" aria-level={4}>
          <Clock className="h-4 w-4" aria-hidden="true" />
          영업시간
        </h4>
        {openStatus !== null && (
          <Badge variant={openStatus ? 'default' : 'secondary'}>
            {openStatus ? '영업중' : '영업종료'}
          </Badge>
        )}
      </div>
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
