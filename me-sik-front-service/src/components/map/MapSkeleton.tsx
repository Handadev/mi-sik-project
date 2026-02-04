'use client';

/**
 * MapSkeleton - 지도 로딩 스켈레톤 및 에러 상태 컴포넌트
 */

import { AlertCircle } from 'lucide-react';
import { Button } from '@/components/ui/button';

interface MapSkeletonProps {
  className?: string;
  error?: string | null;
  onRetry?: () => void;
}

export default function MapSkeleton({ className = '', error, onRetry }: MapSkeletonProps) {
  // 에러 상태
  if (error) {
    return (
      <div
        data-testid="map-skeleton"
        className={`relative flex items-center justify-center bg-gray-100 ${className}`}
        style={{ minHeight: '400px' }}
        role="alert"
      >
        <div className="text-center p-6">
          <AlertCircle
            data-testid="error-icon"
            className="w-12 h-12 text-destructive mx-auto mb-3"
            aria-hidden="true"
          />
          <p className="text-gray-700 mb-4">{error}</p>
          {onRetry && (
            <Button onClick={onRetry} variant="outline">
              다시 시도
            </Button>
          )}
        </div>
      </div>
    );
  }

  // 로딩 상태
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
