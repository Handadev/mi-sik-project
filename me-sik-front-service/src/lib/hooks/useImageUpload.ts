'use client'

import { useState, useCallback, useMemo } from 'react'

const DEFAULT_MAX_COUNT = 5
const DEFAULT_MAX_SIZE_MB = 10
const DEFAULT_ACCEPTED_TYPES = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']

export interface UseImageUploadOptions {
  maxCount?: number
  maxSizeMB?: number
  acceptedTypes?: string[]
}

export interface UseImageUploadReturn {
  images: string[]
  isUploading: boolean
  error: string | null
  addImages: (files: FileList | File[]) => Promise<void>
  removeImage: (index: number) => void
  clearImages: () => void
  canAddMore: boolean
}

/**
 * 이미지 업로드 관리 훅
 * 파일 타입, 크기, 개수 검증 및 Base64 변환 지원
 */
export function useImageUpload(
  options: UseImageUploadOptions = {}
): UseImageUploadReturn {
  const {
    maxCount = DEFAULT_MAX_COUNT,
    maxSizeMB = DEFAULT_MAX_SIZE_MB,
    acceptedTypes = DEFAULT_ACCEPTED_TYPES,
  } = options

  const [images, setImages] = useState<string[]>([])
  const [isUploading, setIsUploading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const maxSizeBytes = maxSizeMB * 1024 * 1024

  const canAddMore = useMemo(() => images.length < maxCount, [images.length, maxCount])

  /**
   * 파일을 Base64로 변환
   */
  const fileToBase64 = useCallback((file: File): Promise<string> => {
    return new Promise((resolve, reject) => {
      const reader = new FileReader()
      reader.onload = () => {
        resolve(reader.result as string)
      }
      reader.onerror = () => {
        reject(new Error('파일 읽기에 실패했습니다.'))
      }
      reader.readAsDataURL(file)
    })
  }, [])

  /**
   * 파일 유효성 검증
   */
  const validateFile = useCallback(
    (file: File): string | null => {
      // 타입 검증
      if (!acceptedTypes.includes(file.type)) {
        const typeNames = acceptedTypes
          .map((t) => t.replace('image/', '').toUpperCase())
          .join(', ')
        return `지원하지 않는 파일 형식입니다. (${typeNames}만 허용)`
      }

      // 크기 검증
      if (file.size > maxSizeBytes) {
        return `파일 크기가 너무 큽니다. (최대 ${maxSizeMB}MB)`
      }

      return null
    },
    [acceptedTypes, maxSizeBytes, maxSizeMB]
  )

  /**
   * 이미지 추가
   */
  const addImages = useCallback(
    async (files: FileList | File[]): Promise<void> => {
      // 에러 초기화
      setError(null)

      // FileList를 배열로 변환
      const fileArray = Array.from(files)

      if (fileArray.length === 0) {
        return
      }

      // 개수 검증
      const currentCount = images.length
      const remainingSlots = maxCount - currentCount

      if (remainingSlots <= 0) {
        setError(`최대 ${maxCount}개까지만 업로드할 수 있습니다.`)
        return
      }

      // 업로드할 파일 수 제한
      const filesToUpload = fileArray.slice(0, remainingSlots)

      // 파일 유효성 검증
      for (const file of filesToUpload) {
        const validationError = validateFile(file)
        if (validationError) {
          setError(validationError)
          return
        }
      }

      setIsUploading(true)

      try {
        // 모든 파일을 Base64로 변환
        const base64Promises = filesToUpload.map((file) => fileToBase64(file))
        const base64Images = await Promise.all(base64Promises)

        setImages((prev) => [...prev, ...base64Images])
      } catch {
        setError('파일 읽기에 실패했습니다.')
      } finally {
        setIsUploading(false)
      }
    },
    [images.length, maxCount, validateFile, fileToBase64]
  )

  /**
   * 특정 인덱스의 이미지 제거
   */
  const removeImage = useCallback((index: number) => {
    setImages((prev) => {
      if (index < 0 || index >= prev.length) {
        return prev
      }
      return prev.filter((_, i) => i !== index)
    })
  }, [])

  /**
   * 모든 이미지 초기화
   */
  const clearImages = useCallback(() => {
    setImages([])
    setError(null)
  }, [])

  return {
    images,
    isUploading,
    error,
    addImages,
    removeImage,
    clearImages,
    canAddMore,
  }
}
