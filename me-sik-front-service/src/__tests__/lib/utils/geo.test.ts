import { describe, it, expect } from '@jest/globals'
import { haversineDistance, isDistanceExceeded } from '@/lib/utils/geo'

describe('haversineDistance', () => {
  it('같은 좌표 사이의 거리는 0이어야 한다', () => {
    const coord = { lat: 37.5665, lng: 126.978 }
    expect(haversineDistance(coord, coord)).toBe(0)
  })

  it('서울시청-강남역 거리가 약 8.8km여야 한다', () => {
    const seoulCityHall = { lat: 37.5665, lng: 126.978 }
    const gangnamStation = { lat: 37.4979, lng: 127.0276 }

    const distance = haversineDistance(seoulCityHall, gangnamStation)

    // 약 8.8km (8800m) - 오차 범위 500m 허용
    expect(distance).toBeGreaterThan(8300)
    expect(distance).toBeLessThan(9300)
  })

  it('서울-부산 거리가 약 325km여야 한다', () => {
    const seoul = { lat: 37.5665, lng: 126.978 }
    const busan = { lat: 35.1796, lng: 129.0756 }

    const distance = haversineDistance(seoul, busan)

    // 약 325km (325000m) - 오차 범위 10km 허용
    expect(distance).toBeGreaterThan(315000)
    expect(distance).toBeLessThan(335000)
  })

  it('좌표 순서를 바꿔도 같은 거리가 나와야 한다', () => {
    const coord1 = { lat: 37.5665, lng: 126.978 }
    const coord2 = { lat: 37.4979, lng: 127.0276 }

    const distance1 = haversineDistance(coord1, coord2)
    const distance2 = haversineDistance(coord2, coord1)

    expect(distance1).toBe(distance2)
  })

  it('경도만 다른 경우에도 올바른 거리가 나와야 한다', () => {
    const coord1 = { lat: 37.5665, lng: 126.978 }
    const coord2 = { lat: 37.5665, lng: 127.078 } // 경도 0.1도 차이

    const distance = haversineDistance(coord1, coord2)

    // 약 8.8km (위도 37.5도에서 경도 0.1도 ≈ 8.8km)
    expect(distance).toBeGreaterThan(8000)
    expect(distance).toBeLessThan(9500)
  })

  it('위도만 다른 경우에도 올바른 거리가 나와야 한다', () => {
    const coord1 = { lat: 37.5665, lng: 126.978 }
    const coord2 = { lat: 37.6665, lng: 126.978 } // 위도 0.1도 차이

    const distance = haversineDistance(coord1, coord2)

    // 위도 0.1도 ≈ 약 11.1km
    expect(distance).toBeGreaterThan(10500)
    expect(distance).toBeLessThan(11700)
  })
})

describe('isDistanceExceeded', () => {
  const coord1 = { lat: 37.5665, lng: 126.978 }
  const coord2 = { lat: 37.5675, lng: 126.979 } // 약 115m 거리

  it('거리가 임계값 미만이면 false', () => {
    // 115m 거리이므로 200m 임계값 미만
    expect(isDistanceExceeded(coord1, coord2, 200)).toBe(false)
  })

  it('거리가 임계값 초과면 true', () => {
    // 115m 거리이므로 100m 임계값 초과
    expect(isDistanceExceeded(coord1, coord2, 100)).toBe(true)
  })

  it('거리가 임계값과 같으면 false', () => {
    const sameCoord = { lat: 37.5665, lng: 126.978 }
    // 같은 좌표는 거리 0이므로 임계값 0과 같음
    expect(isDistanceExceeded(sameCoord, sameCoord, 0)).toBe(false)
  })

  it('같은 좌표 사이는 어떤 양수 임계값에도 false', () => {
    const sameCoord = { lat: 37.5665, lng: 126.978 }
    expect(isDistanceExceeded(sameCoord, sameCoord, 1)).toBe(false)
    expect(isDistanceExceeded(sameCoord, sameCoord, 1000)).toBe(false)
  })
})
