/**
 * 가격을 한국 원화 형식으로 포맷
 * @param price - 가격 (원)
 * @returns 포맷된 가격 문자열 (예: "₩10,000")
 */
export function formatPrice(price: number | null | undefined): string {
  if (price == null) {
    return '가격 미정'
  }

  return new Intl.NumberFormat('ko-KR', {
    style: 'currency',
    currency: 'KRW',
  }).format(price)
}

/**
 * 거리를 사람이 읽기 쉬운 형식으로 포맷
 * @param distance - 거리 (미터)
 * @returns 포맷된 거리 문자열 (예: "850m", "1.2km")
 */
export function formatDistance(distance: number | null | undefined): string {
  if (distance == null) {
    return ''
  }

  if (distance < 1000) {
    return `${Math.round(distance)}m`
  }

  const km = distance / 1000
  return `${km.toFixed(1)}km`
}

/**
 * 평점을 소수점 1자리 형식으로 포맷
 * @param rating - 평점 (0.0 ~ 5.0)
 * @returns 포맷된 평점 문자열 (예: "4.5")
 */
export function formatRating(rating: number | null | undefined): string {
  if (rating == null) {
    return '-'
  }

  return rating.toFixed(1)
}

/**
 * 날짜를 한국어 형식으로 포맷
 * @param dateString - ISO 날짜 문자열
 * @returns 포맷된 날짜 문자열 (예: "2024년 1월 15일")
 */
export function formatDate(dateString: string | null | undefined): string {
  if (!dateString) {
    return ''
  }

  const date = new Date(dateString)
  return new Intl.DateTimeFormat('ko-KR', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
  }).format(date)
}

/**
 * 영업 시간을 포맷 (예: "11:00 - 22:00")
 * @param open - 오픈 시간
 * @param close - 마감 시간
 * @returns 포맷된 영업시간 문자열
 */
export function formatBusinessHours(
  open: string | null | undefined,
  close: string | null | undefined
): string {
  if (!open && !close) {
    return '정보 없음'
  }

  if (open && close) {
    return `${open} - ${close}`
  }

  if (open) {
    return `${open} ~`
  }

  return `~ ${close}`
}

/**
 * 현재 시간 기준 영업 상태 확인
 * @param open - 오픈 시간 (HH:mm 형식)
 * @param close - 마감 시간 (HH:mm 형식)
 * @returns 영업중 여부
 */
export function isCurrentlyOpen(
  open: string | null | undefined,
  close: string | null | undefined
): boolean | null {
  if (!open || !close) {
    return null // 정보 없음
  }

  const now = new Date()
  const currentMinutes = now.getHours() * 60 + now.getMinutes()

  const [openHour, openMin] = open.split(':').map(Number)
  const [closeHour, closeMin] = close.split(':').map(Number)

  const openMinutes = openHour * 60 + openMin
  let closeMinutes = closeHour * 60 + closeMin

  // 영업 마감이 자정을 넘어가는 경우 (예: 02:00)
  if (closeMinutes < openMinutes) {
    closeMinutes += 24 * 60
    const adjustedCurrentMinutes =
      currentMinutes < openMinutes ? currentMinutes + 24 * 60 : currentMinutes
    return adjustedCurrentMinutes >= openMinutes && adjustedCurrentMinutes < closeMinutes
  }

  return currentMinutes >= openMinutes && currentMinutes < closeMinutes
}

/**
 * 오늘이 주말인지 확인
 * @returns 주말 여부 (토요일 또는 일요일)
 */
export function isWeekend(): boolean {
  const day = new Date().getDay()
  return day === 0 || day === 6
}

/**
 * 요일 이름 반환
 * @param dayIndex - 요일 인덱스 (0: 일요일, 6: 토요일)
 * @returns 한국어 요일 이름
 */
export function getDayName(dayIndex: number): string {
  const days = ['일', '월', '화', '수', '목', '금', '토']
  return days[dayIndex] || ''
}
