'use client'

import { useState, useEffect, useMemo, useCallback, useRef } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { getMapMarkers, getViewportRestaurants } from '@/lib/api/restaurant'
import type {
  MarkerDto,
  MarkerListResponse,
  Restaurant,
  RestaurantListResponse,
  MapBounds,
} from '@/types/restaurant'
import type { ClusterMarkerData } from '@/components/map/MapCluster'

/** 줌 레벨 13을 기준으로 API를 분기합니다 */
const ZOOM_THRESHOLD = 13

/** 디바운스 딜레이 (ms) */
const DEBOUNCE_DELAY = 300

/** 쿼리 키 */
export const mapMarkerKeys = {
  all: ['mapMarkers'] as const,
  markers: (lat: number, lng: number, zoom: number) =>
    [...mapMarkerKeys.all, 'markers', lat, lng, zoom] as const,
  viewport: (bounds: MapBounds, zoom: number) =>
    [...mapMarkerKeys.all, 'viewport', bounds.swLat, bounds.swLng, bounds.neLat, bounds.neLng, zoom] as const,
}

interface MapPosition {
  lat: number
  lng: number
}

interface UseMapMarkersParams {
  center: MapPosition
  zoom: number
  bounds?: MapBounds | null
  enabled?: boolean
  /** 자동 호출 여부 (기본값: true) */
  autoFetch?: boolean
  /** 첫 마운트 시 자동 호출 여부 (autoFetch=false일 때만 유효, 기본값: false) */
  initialFetch?: boolean
}

interface UseMapMarkersResult {
  markers: MarkerDto[]
  clusterMarkers: ClusterMarkerData[]
  isLoading: boolean
  isError: boolean
  error: Error | null
  refetch: () => void
}

/**
 * 지도 마커 데이터를 효율적으로 조회하는 커스텀 훅.
 *
 * - 줌 레벨 < 13: H3 캐시 기반 `/markers` API 사용 (경량 데이터)
 * - 줌 레벨 >= 13: 기존 `/nearby` API 사용 (상세 데이터)
 * - 지도 이동 시 debounce 적용
 */
export function useMapMarkers({
  center,
  zoom,
  bounds,
  enabled = true,
  autoFetch = true,
  initialFetch = false,
}: UseMapMarkersParams): UseMapMarkersResult {
  const [debouncedCenter, setDebouncedCenter] = useState(center)
  const [debouncedZoom, setDebouncedZoom] = useState(zoom)
  const [debouncedBounds, setDebouncedBounds] = useState<MapBounds | null>(bounds ?? null)
  const [hasFetchedInitial, setHasFetchedInitial] = useState(false)
  const timeoutRef = useRef<NodeJS.Timeout | null>(null)

  // 디바운스 처리 (autoFetch가 true일 때만)
  useEffect(() => {
    if (!autoFetch) return

    if (timeoutRef.current) {
      clearTimeout(timeoutRef.current)
    }

    timeoutRef.current = setTimeout(() => {
      setDebouncedCenter(center)
      setDebouncedZoom(zoom)
      setDebouncedBounds(bounds ?? null)
    }, DEBOUNCE_DELAY)

    return () => {
      if (timeoutRef.current) {
        clearTimeout(timeoutRef.current)
      }
    }
  }, [center, zoom, bounds, autoFetch])

  // initialFetch 처리
  useEffect(() => {
    if (!autoFetch && initialFetch && !hasFetchedInitial) {
      setDebouncedCenter(center)
      setDebouncedZoom(zoom)
      setHasFetchedInitial(true)
    }
  }, [autoFetch, initialFetch, hasFetchedInitial, center, zoom])

  // 줌 레벨에 따라 API 선택
  const useMarkersApi = debouncedZoom < ZOOM_THRESHOLD

  // autoFetch=false일 때는 initialFetch가 완료된 후에만 쿼리 활성화
  const shouldFetch = autoFetch || hasFetchedInitial

  // H3 캐시 기반 마커 조회 (줌 < 13)
  const markersQuery = useQuery<MarkerListResponse>({
    queryKey: mapMarkerKeys.markers(
      debouncedCenter.lat,
      debouncedCenter.lng,
      debouncedZoom
    ),
    queryFn: () =>
      getMapMarkers({
        lat: debouncedCenter.lat,
        lng: debouncedCenter.lng,
        zoom: debouncedZoom,
      }),
    enabled: enabled && useMarkersApi && shouldFetch,
    staleTime: 30 * 1000, // 30초
  })

  // viewport API 조회 (줌 >= 13)
  const viewportQuery = useQuery<RestaurantListResponse>({
    queryKey: debouncedBounds
      ? mapMarkerKeys.viewport(debouncedBounds, debouncedZoom)
      : [...mapMarkerKeys.all, 'viewport'],
    queryFn: () =>
      getViewportRestaurants({
        swLat: debouncedBounds!.swLat,
        swLng: debouncedBounds!.swLng,
        neLat: debouncedBounds!.neLat,
        neLng: debouncedBounds!.neLng,
        zoom: debouncedZoom,
        size: 100,
      }),
    enabled: enabled && !useMarkersApi && shouldFetch && !!debouncedBounds,
    staleTime: 30 * 1000,
  })

  // Restaurant를 MarkerDto로 변환
  const convertRestaurantToMarker = useCallback(
    (restaurant: Restaurant): MarkerDto => ({
      id: restaurant.id,
      name: restaurant.name,
      lat: restaurant.coordinates.latitude,
      lng: restaurant.coordinates.longitude,
      foodTypes: restaurant.foodTypes,
      mainCategory: restaurant.mainCategory,
    }),
    []
  )

  // MarkerDto를 ClusterMarkerData로 변환
  const convertToClusterMarker = useCallback(
    (marker: MarkerDto): ClusterMarkerData => ({
      id: marker.id,
      lat: marker.lat,
      lng: marker.lng,
      title: marker.name,
      data: { foodTypes: marker.foodTypes },
    }),
    []
  )

  // 마커 데이터 통합
  const markers = useMemo(() => {
    if (useMarkersApi) {
      return markersQuery.data?.markers ?? []
    } else {
      return (
        viewportQuery.data?.restaurants.map(convertRestaurantToMarker) ?? []
      )
    }
  }, [
    useMarkersApi,
    markersQuery.data,
    viewportQuery.data,
    convertRestaurantToMarker,
  ])

  // MapCluster 컴포넌트용 변환된 마커
  const clusterMarkers = useMemo(
    () => markers.map(convertToClusterMarker),
    [markers, convertToClusterMarker]
  )

  const activeQuery = useMarkersApi ? markersQuery : viewportQuery

  // 커스텀 refetch: autoFetch=false일 때도 데이터 가져오기
  const handleRefetch = useCallback(() => {
    if (!autoFetch && !hasFetchedInitial) {
      // 최초 fetch 활성화 후 쿼리 실행
      setDebouncedCenter(center)
      setDebouncedZoom(zoom)
      setHasFetchedInitial(true)
    } else {
      // 이미 활성화된 경우 기존 refetch 사용
      activeQuery.refetch()
    }
  }, [autoFetch, hasFetchedInitial, center, zoom, activeQuery])

  return {
    markers,
    clusterMarkers,
    isLoading: activeQuery.isLoading,
    isError: activeQuery.isError,
    error: activeQuery.error,
    refetch: handleRefetch,
  }
}

/**
 * 마커 프리페치 훅.
 * 지도 이동 예측 시 미리 데이터를 로드합니다.
 */
export function usePrefetchMapMarkers() {
  const queryClient = useQueryClient()

  const prefetch = useCallback(
    (lat: number, lng: number, zoom: number) => {
      if (zoom < ZOOM_THRESHOLD) {
        queryClient.prefetchQuery({
          queryKey: mapMarkerKeys.markers(lat, lng, zoom),
          queryFn: () => getMapMarkers({ lat, lng, zoom }),
          staleTime: 30 * 1000,
        })
      }
    },
    [queryClient]
  )

  return prefetch
}
