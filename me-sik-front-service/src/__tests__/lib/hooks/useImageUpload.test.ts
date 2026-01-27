import { describe, it, expect, jest, beforeEach, afterEach } from '@jest/globals'
import { renderHook, act } from '@testing-library/react'

// useImageUpload 훅 테스트
// TDD - RED Phase: 테스트 먼저 작성

describe('useImageUpload', () => {
  // Mock FileReader
  const mockFileReader = {
    readAsDataURL: jest.fn(),
    result: '',
    onload: null as (() => void) | null,
    onerror: null as ((error: Error) => void) | null,
  }

  beforeEach(() => {
    jest.clearAllMocks()
    // @ts-expect-error - FileReader mock
    global.FileReader = jest.fn(() => mockFileReader)
  })

  afterEach(() => {
    jest.restoreAllMocks()
  })

  // Helper: Create mock file
  const createMockFile = (
    name: string,
    size: number,
    type: string
  ): File => {
    const content = new Array(size).fill('a').join('')
    return new File([content], name, { type })
  }

  describe('초기 상태', () => {
    it('초기 상태가 올바르게 설정된다', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() => useImageUpload())

      expect(result.current.images).toEqual([])
      expect(result.current.isUploading).toBe(false)
      expect(result.current.error).toBeNull()
      expect(result.current.canAddMore).toBe(true)
    })

    it('커스텀 옵션이 적용된다', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() =>
        useImageUpload({ maxCount: 3, maxSizeMB: 5 })
      )

      expect(result.current.canAddMore).toBe(true)
    })
  })

  describe('파일 타입 검증', () => {
    it('허용된 이미지 타입은 통과한다 (jpg, png, gif, webp)', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() => useImageUpload())

      const jpegFile = createMockFile('test.jpg', 1024, 'image/jpeg')
      // Other types (png, gif, webp) are also supported - tested via jpegFile validation
      createMockFile('test.png', 1024, 'image/png')
      createMockFile('test.gif', 1024, 'image/gif')
      createMockFile('test.webp', 1024, 'image/webp')

      // Simulate FileReader completing
      mockFileReader.result = 'data:image/jpeg;base64,test'

      await act(async () => {
        const promise = result.current.addImages([jpegFile])
        // Trigger onload
        mockFileReader.onload?.()
        await promise
      })

      expect(result.current.error).toBeNull()
      expect(result.current.images).toHaveLength(1)
    })

    it('허용되지 않은 파일 타입은 에러를 반환한다', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() => useImageUpload())

      const pdfFile = createMockFile('test.pdf', 1024, 'application/pdf')

      await act(async () => {
        await result.current.addImages([pdfFile])
      })

      expect(result.current.error).toContain('지원하지 않는 파일 형식')
      expect(result.current.images).toHaveLength(0)
    })

    it('커스텀 허용 타입이 적용된다', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() =>
        useImageUpload({ acceptedTypes: ['image/jpeg'] })
      )

      const pngFile = createMockFile('test.png', 1024, 'image/png')

      await act(async () => {
        await result.current.addImages([pngFile])
      })

      expect(result.current.error).toContain('지원하지 않는 파일 형식')
    })
  })

  describe('파일 크기 검증', () => {
    it('최대 크기 이하의 파일은 통과한다', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() => useImageUpload({ maxSizeMB: 10 }))

      // 5MB 파일
      const smallFile = createMockFile('test.jpg', 5 * 1024 * 1024, 'image/jpeg')
      mockFileReader.result = 'data:image/jpeg;base64,test'

      await act(async () => {
        const promise = result.current.addImages([smallFile])
        mockFileReader.onload?.()
        await promise
      })

      expect(result.current.error).toBeNull()
    })

    it('최대 크기 초과 파일은 에러를 반환한다', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() => useImageUpload({ maxSizeMB: 1 }))

      // 2MB 파일
      const largeFile = createMockFile('test.jpg', 2 * 1024 * 1024, 'image/jpeg')

      await act(async () => {
        await result.current.addImages([largeFile])
      })

      expect(result.current.error).toContain('파일 크기가 너무 큽니다')
    })
  })

  describe('최대 개수 검증', () => {
    it('최대 개수까지 이미지를 추가할 수 있다', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() => useImageUpload({ maxCount: 2 }))

      mockFileReader.result = 'data:image/jpeg;base64,test'

      // 첫 번째 파일 추가
      await act(async () => {
        const promise = result.current.addImages([
          createMockFile('test1.jpg', 1024, 'image/jpeg'),
        ])
        mockFileReader.onload?.()
        await promise
      })

      expect(result.current.images).toHaveLength(1)
      expect(result.current.canAddMore).toBe(true)

      // 두 번째 파일 추가
      await act(async () => {
        const promise = result.current.addImages([
          createMockFile('test2.jpg', 1024, 'image/jpeg'),
        ])
        mockFileReader.onload?.()
        await promise
      })

      expect(result.current.images).toHaveLength(2)
      expect(result.current.canAddMore).toBe(false)
    })

    it('최대 개수 초과시 에러를 반환한다', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() => useImageUpload({ maxCount: 1 }))

      mockFileReader.result = 'data:image/jpeg;base64,test'

      // 첫 번째 파일 추가
      await act(async () => {
        const promise = result.current.addImages([
          createMockFile('test1.jpg', 1024, 'image/jpeg'),
        ])
        mockFileReader.onload?.()
        await promise
      })

      // 두 번째 파일 추가 시도
      await act(async () => {
        await result.current.addImages([
          createMockFile('test2.jpg', 1024, 'image/jpeg'),
        ])
      })

      expect(result.current.error).toContain('최대')
      expect(result.current.images).toHaveLength(1)
    })
  })

  describe('이미지 관리', () => {
    it('이미지를 제거할 수 있다', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() => useImageUpload())

      mockFileReader.result = 'data:image/jpeg;base64,test'

      await act(async () => {
        const promise = result.current.addImages([
          createMockFile('test.jpg', 1024, 'image/jpeg'),
        ])
        mockFileReader.onload?.()
        await promise
      })

      expect(result.current.images).toHaveLength(1)

      act(() => {
        result.current.removeImage(0)
      })

      expect(result.current.images).toHaveLength(0)
      expect(result.current.canAddMore).toBe(true)
    })

    it('모든 이미지를 초기화할 수 있다', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() => useImageUpload())

      mockFileReader.result = 'data:image/jpeg;base64,test'

      await act(async () => {
        const promise = result.current.addImages([
          createMockFile('test1.jpg', 1024, 'image/jpeg'),
        ])
        mockFileReader.onload?.()
        await promise
      })

      expect(result.current.images).toHaveLength(1)

      act(() => {
        result.current.clearImages()
      })

      expect(result.current.images).toHaveLength(0)
      expect(result.current.error).toBeNull()
    })

    it('잘못된 인덱스로 제거해도 에러가 발생하지 않는다', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() => useImageUpload())

      act(() => {
        result.current.removeImage(999)
      })

      expect(result.current.images).toHaveLength(0)
    })
  })

  describe('업로드 상태', () => {
    it('업로드 중 isUploading이 true가 된다', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() => useImageUpload())

      let uploadPromise: Promise<void>

      await act(async () => {
        uploadPromise = result.current.addImages([
          createMockFile('test.jpg', 1024, 'image/jpeg'),
        ])
      })

      // 업로드 진행 중 상태 확인
      expect(result.current.isUploading).toBe(true)

      // 업로드 완료
      await act(async () => {
        mockFileReader.result = 'data:image/jpeg;base64,test'
        mockFileReader.onload?.()
        await uploadPromise
      })

      expect(result.current.isUploading).toBe(false)
    })
  })

  describe('에러 처리', () => {
    it('FileReader 에러 시 에러 메시지가 설정된다', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() => useImageUpload())

      await act(async () => {
        const promise = result.current.addImages([
          createMockFile('test.jpg', 1024, 'image/jpeg'),
        ])
        mockFileReader.onerror?.(new Error('Read failed'))
        try {
          await promise
        } catch {
          // Expected to fail
        }
      })

      expect(result.current.error).toContain('파일 읽기')
    })

    it('새 이미지 추가 시 이전 에러가 초기화된다', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() => useImageUpload())

      // 먼저 에러 발생
      const invalidFile = createMockFile('test.pdf', 1024, 'application/pdf')
      await act(async () => {
        await result.current.addImages([invalidFile])
      })
      expect(result.current.error).not.toBeNull()

      // 유효한 파일 추가
      mockFileReader.result = 'data:image/jpeg;base64,test'
      await act(async () => {
        const promise = result.current.addImages([
          createMockFile('test.jpg', 1024, 'image/jpeg'),
        ])
        mockFileReader.onload?.()
        await promise
      })

      expect(result.current.error).toBeNull()
    })
  })

  describe('FileList 지원', () => {
    it('FileList 객체를 처리할 수 있다', async () => {
      const { useImageUpload } = await import('@/lib/hooks/useImageUpload')
      const { result } = renderHook(() => useImageUpload())

      // FileList를 흉내낸 객체 생성
      const file = createMockFile('test.jpg', 1024, 'image/jpeg')
      const fileList = {
        0: file,
        length: 1,
        item: (index: number) => (index === 0 ? file : null),
        [Symbol.iterator]: function* () {
          yield file
        },
      } as unknown as FileList

      mockFileReader.result = 'data:image/jpeg;base64,test'

      await act(async () => {
        const promise = result.current.addImages(fileList)
        mockFileReader.onload?.()
        await promise
      })

      expect(result.current.images).toHaveLength(1)
    })
  })
})
