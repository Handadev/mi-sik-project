/**
 * 지리 관련 유틸리티 함수
 */

interface Coordinates {
  lat: number
  lng: number
}

const EARTH_RADIUS_METERS = 6371000

/**
 * 도(degree)를 라디안(radian)으로 변환
 */
function toRadians(degrees: number): number {
  return degrees * (Math.PI / 180)
}

/**
 * 두 좌표 사이의 거리를 미터 단위로 계산 (Haversine formula)
 *
 * Haversine 공식:
 * a = sin²(Δlat/2) + cos(lat1) * cos(lat2) * sin²(Δlng/2)
 * c = 2 * atan2(√a, √(1−a))
 * d = R * c (R = 6371000m, 지구 반지름)
 */
export function haversineDistance(coord1: Coordinates, coord2: Coordinates): number {
  const lat1 = toRadians(coord1.lat)
  const lat2 = toRadians(coord2.lat)
  const deltaLat = toRadians(coord2.lat - coord1.lat)
  const deltaLng = toRadians(coord2.lng - coord1.lng)

  const a =
    Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
    Math.cos(lat1) * Math.cos(lat2) * Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2)

  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))

  return EARTH_RADIUS_METERS * c
}

/**
 * 두 좌표 사이의 거리가 임계값을 초과하는지 확인
 * @param threshold 임계값 (미터)
 * @returns 거리가 임계값을 초과하면 true
 */
export function isDistanceExceeded(
  coord1: Coordinates,
  coord2: Coordinates,
  threshold: number
): boolean {
  return haversineDistance(coord1, coord2) > threshold
}
