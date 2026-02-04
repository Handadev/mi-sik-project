/**
 * 지도 관련 유틸리티 함수
 */

export interface MapPosition {
  lat: number
  lng: number
}

/** panTo 애니메이션 옵션 */
interface PanOptions {
  duration?: number
  easing?: string
}

/** 상세 패널 너비의 절반 (오프셋용) */
export const DETAIL_PANEL_OFFSET = 170

/**
 * 지도를 특정 좌표로 이동시키면서 픽셀 오프셋을 적용
 *
 * @param map 네이버 지도 인스턴스
 * @param position 이동할 좌표
 * @param pixelOffsetX X축 픽셀 오프셋 (양수: 오른쪽으로, 음수: 왼쪽으로)
 * @param duration 애니메이션 지속 시간 (ms)
 */
export function panToWithOffset(
  map: naver.maps.Map,
  position: MapPosition,
  pixelOffsetX: number = 0,
  duration: number = 300
): void {
  if (!map || !window.naver?.maps) return

  const projection = map.getProjection()
  const targetLatLng = new naver.maps.LatLng(position.lat, position.lng)

  // 좌표를 픽셀로 변환
  const targetPoint = projection.fromCoordToOffset(targetLatLng)

  // 오프셋 적용 (왼쪽으로 이동하려면 음수값)
  const adjustedPoint = new naver.maps.Point(
    targetPoint.x - pixelOffsetX,
    targetPoint.y
  )

  // 픽셀을 다시 좌표로 변환
  const adjustedLatLng = projection.fromOffsetToCoord(adjustedPoint)

  // panTo 옵션
  const panOptions: PanOptions = {
    duration,
    easing: 'easeOutCubic',
  }

  map.panTo(adjustedLatLng, panOptions)
}

/**
 * 지도를 특정 좌표로 부드럽게 이동
 *
 * @param map 네이버 지도 인스턴스
 * @param position 이동할 좌표
 * @param duration 애니메이션 지속 시간 (ms)
 */
export function panTo(
  map: naver.maps.Map,
  position: MapPosition,
  duration: number = 300
): void {
  if (!map || !window.naver?.maps) return

  const targetLatLng = new naver.maps.LatLng(position.lat, position.lng)

  const panOptions: PanOptions = {
    duration,
    easing: 'easeOutCubic',
  }

  map.panTo(targetLatLng, panOptions)
}
