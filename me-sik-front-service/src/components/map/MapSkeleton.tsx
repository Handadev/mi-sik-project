'use client';

/**
 * MapSkeleton - 지도 로딩 스켈레톤 컴포넌트
 */

interface MapSkeletonProps {
  className?: string;
}

export default function MapSkeleton({ className = '' }: MapSkeletonProps) {
  return (
    <div
      data-testid="map-skeleton"
      className={`relative bg-gray-200 animate-pulse ${className}`}
      style={{ minHeight: '400px' }}
      aria-label="지도 로딩 중"
      role="status"
    >
      <div className="absolute inset-0 flex items-center justify-center">
        <div className="text-center">
          <div className="w-12 h-12 border-4 border-gray-300 border-t-blue-500 rounded-full animate-spin mx-auto mb-3" />
          <span className="text-gray-500 text-sm">지도를 불러오는 중...</span>
        </div>
      </div>

      {/* 지도 UI 스켈레톤 */}
      <div className="absolute top-4 right-4 flex flex-col gap-2">
        <div className="w-8 h-8 bg-gray-300 rounded" />
        <div className="w-8 h-8 bg-gray-300 rounded" />
      </div>
    </div>
  );
}
