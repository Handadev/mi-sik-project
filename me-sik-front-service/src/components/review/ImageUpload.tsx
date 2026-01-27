'use client'

import { useRef, useState, useCallback, useEffect } from 'react'
import { X, Upload, Loader2 } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { cn } from '@/lib/utils'
import { useImageUpload } from '@/lib/hooks/useImageUpload'

export interface ImageUploadProps {
  value?: string[]
  onChange: (images: string[]) => void
  maxCount?: number
  maxSizeMB?: number
  disabled?: boolean
  className?: string
}

/**
 * 이미지 업로드 컴포넌트
 * 드래그 앤 드롭 및 파일 선택 지원
 */
export function ImageUpload({
  value = [],
  onChange,
  maxCount = 5,
  maxSizeMB = 10,
  disabled = false,
  className,
}: ImageUploadProps) {
  const inputRef = useRef<HTMLInputElement>(null)
  const [isDragOver, setIsDragOver] = useState(false)

  const {
    images: internalImages,
    isUploading,
    error,
    addImages,
    clearImages,
  } = useImageUpload({ maxCount, maxSizeMB })

  // value prop과 내부 상태 동기화
  const images = value.length > 0 ? value : internalImages
  const showAddButton = images.length < maxCount

  // 외부 value와 동기화
  useEffect(() => {
    if (internalImages.length > 0) {
      onChange([...value, ...internalImages])
      clearImages()
    }
  }, [internalImages, onChange, value, clearImages])

  /**
   * 파일 input 열기
   */
  const openFileDialog = useCallback(() => {
    if (!disabled && inputRef.current) {
      inputRef.current.click()
    }
  }, [disabled])

  /**
   * 파일 선택 핸들러
   */
  const handleFileSelect = useCallback(
    async (e: React.ChangeEvent<HTMLInputElement>) => {
      const files = e.target.files
      if (files && files.length > 0) {
        await addImages(files)
      }
      // input 초기화 (같은 파일 다시 선택 가능하도록)
      if (inputRef.current) {
        inputRef.current.value = ''
      }
    },
    [addImages]
  )

  /**
   * 이미지 삭제 핸들러
   */
  const handleRemoveImage = useCallback(
    (index: number) => {
      if (disabled) return
      const newImages = value.filter((_, i) => i !== index)
      onChange(newImages)
    },
    [disabled, value, onChange]
  )

  /**
   * 드래그 오버 핸들러
   */
  const handleDragOver = useCallback(
    (e: React.DragEvent) => {
      e.preventDefault()
      e.stopPropagation()
      if (!disabled) {
        setIsDragOver(true)
      }
    },
    [disabled]
  )

  /**
   * 드래그 리브 핸들러
   */
  const handleDragLeave = useCallback((e: React.DragEvent) => {
    e.preventDefault()
    e.stopPropagation()
    setIsDragOver(false)
  }, [])

  /**
   * 드롭 핸들러
   */
  const handleDrop = useCallback(
    async (e: React.DragEvent) => {
      e.preventDefault()
      e.stopPropagation()
      setIsDragOver(false)

      if (disabled) return

      const files = e.dataTransfer.files
      if (files && files.length > 0) {
        await addImages(files)
      }
    },
    [disabled, addImages]
  )

  /**
   * 키보드 핸들러
   */
  const handleKeyDown = useCallback(
    (e: React.KeyboardEvent) => {
      if (e.key === 'Enter' || e.key === ' ') {
        e.preventDefault()
        openFileDialog()
      }
    },
    [openFileDialog]
  )

  const acceptedTypes = 'image/jpeg,image/png,image/gif,image/webp'

  return (
    <div className={cn('w-full', className)}>
      {/* 이미지 그리드 */}
      <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5">
        {/* 기존 이미지들 */}
        {images.map((image, index) => (
          <div
            key={`${image}-${index}`}
            className="relative aspect-square overflow-hidden rounded-lg border bg-muted"
          >
            {/* eslint-disable-next-line @next/next/no-img-element */}
            <img
              src={image}
              alt={`업로드 이미지 ${index + 1}`}
              className="h-full w-full object-cover"
            />
            <Button
              type="button"
              variant="destructive"
              size="icon"
              className="absolute right-1 top-1 h-6 w-6"
              onClick={() => handleRemoveImage(index)}
              disabled={disabled}
              aria-label="이미지 삭제"
            >
              <X className="h-4 w-4" aria-hidden="true" />
            </Button>
          </div>
        ))}

        {/* 업로드 버튼 (최대 개수 미만일 때만 표시) */}
        {showAddButton && (
          <div
            data-testid="drop-zone"
            role="button"
            tabIndex={disabled ? -1 : 0}
            aria-label="이미지 추가"
            aria-disabled={disabled}
            className={cn(
              'relative flex aspect-square cursor-pointer flex-col items-center justify-center gap-2 rounded-lg border-2 border-dashed transition-colors',
              isDragOver
                ? 'border-primary bg-primary/5'
                : 'border-muted-foreground/25 hover:border-muted-foreground/50',
              disabled && 'cursor-not-allowed opacity-50'
            )}
            onClick={openFileDialog}
            onDragOver={handleDragOver}
            onDragLeave={handleDragLeave}
            onDrop={handleDrop}
            onKeyDown={handleKeyDown}
          >
            {isUploading ? (
              <Loader2
                className="h-8 w-8 animate-spin text-muted-foreground"
                data-testid="upload-spinner"
                aria-hidden="true"
              />
            ) : (
              <>
                <Upload className="h-8 w-8 text-muted-foreground" aria-hidden="true" />
                <span className="text-xs text-muted-foreground" aria-hidden="true">
                  이미지 추가
                </span>
                <span className="text-xs text-muted-foreground" aria-hidden="true">
                  (드래그 또는 클릭)
                </span>
              </>
            )}
          </div>
        )}
      </div>

      {/* 숨겨진 파일 input */}
      <input
        ref={inputRef}
        type="file"
        accept={acceptedTypes}
        multiple
        className="hidden"
        onChange={handleFileSelect}
        disabled={disabled}
        aria-label="이미지 파일 선택"
      />

      {/* 안내 텍스트 */}
      <p className="mt-3 text-xs text-muted-foreground">
        최대 {maxCount}장, {maxSizeMB}MB 이하 (jpg, png, gif, webp)
      </p>

      {/* 에러 메시지 */}
      {error && (
        <p className="mt-2 text-sm text-destructive" role="alert">
          {error}
        </p>
      )}
    </div>
  )
}
