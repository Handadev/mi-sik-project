'use client'

import { useState, useEffect, useMemo, useCallback, useRef } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { getMapMarkers } from '@/lib/api/restaurant'
import type { MarkerDto, MarkerListResponse } from '@/types/restaurant'
import type { ClusterMarkerData } from '@/components/map/MapCluster'

/** 디바운스 딜레이 (ms) */
const DEBOUNCE_DELAY = 300

/** 쿼리 키 */
export const mapMarkerKeys = {
  all: ['mapMarkers'] as const,
  markers: (lat: number, lng: number, zoom: number) =>
    [...mapMarkerKeys.all, 'markers', lat, lng, zoom] as const,
}

interface MapPosition {
  lat: number
  lng: number
}

interface UseMapMarkersParams {
  center: MapPosition
  zoom: number
  enabled?: boolean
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
 * 지도 마커 데이터를 조회하는 커스텀 훅.
 *
 * H3 캐시 기반 `/markers` API를 사용하여 경량 마커를 조회합니다.
 * 줌 레벨과 무관하게 항상 markers API만 호출합니다.
 */
export function useMapMarkers({
  center,
  zoom,
  enabled = true,
}: UseMapMarkersParams): UseMapMarkersResult {
  const [debouncedCenter, setDebouncedCenter] = useState(center)
  const [debouncedZoom, setDebouncedZoom] = useState(zoom)
  const timeoutRef = useRef<NodeJS.Timeout | null>(null)

  // 디바운스 처리
  useEffect(() => {
    if (timeoutRef.current) {
      clearTimeout(timeoutRef.current)
    }

    timeoutRef.current = setTimeout(() => {
      setDebouncedCenter(center)
      setDebouncedZoom(zoom)
    }, DEBOUNCE_DELAY)

    return () => {
      if (timeoutRef.current) {
        clearTimeout(timeoutRef.current)
      }
    }
  }, [center, zoom])

  // H3 캐시 기반 마커 조회 (항상 활성화)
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
    enabled,
    staleTime: 30 * 1000,
  })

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

  const markers = useMemo(
    () => markersQuery.data?.markers ?? [],
    [markersQuery.data]
  )

  const clusterMarkers = useMemo(
    () => markers.map(convertToClusterMarker),
    [markers, convertToClusterMarker]
  )

  return {
    markers,
    clusterMarkers,
    isLoading: markersQuery.isLoading,
    isError: markersQuery.isError,
    error: markersQuery.error,
    refetch: markersQuery.refetch,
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
      queryClient.prefetchQuery({
        queryKey: mapMarkerKeys.markers(lat, lng, zoom),
        queryFn: () => getMapMarkers({ lat, lng, zoom }),
        staleTime: 30 * 1000,
      })
    },
    [queryClient]
  )

  return prefetch
}
