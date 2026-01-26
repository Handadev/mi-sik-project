import { render, screen, fireEvent } from '@testing-library/react'
import { BusinessHours } from '@/components/restaurant/BusinessHours'
import { mockRestaurants, mockRestaurantNoHours } from '@/lib/mocks/restaurant'

describe('BusinessHours', () => {
  const operatingHour = mockRestaurants[0].operatingHour // 스시 오마카세 미도리

  describe('영업시간 표시', () => {
    it('평일 영업시간을 표시한다', () => {
      render(<BusinessHours operatingHour={operatingHour} />)
      expect(screen.getByText('12:00 - 22:00')).toBeInTheDocument()
    })

    it('주말 영업시간을 표시한다', () => {
      render(<BusinessHours operatingHour={operatingHour} />)
      expect(screen.getByText('12:00 - 21:00')).toBeInTheDocument()
    })

    it('평일/주말 레이블을 표시한다', () => {
      render(<BusinessHours operatingHour={operatingHour} />)
      expect(screen.getByText('평일')).toBeInTheDocument()
      expect(screen.getByText('주말')).toBeInTheDocument()
    })
  })

  describe('휴무일 표시', () => {
    it('휴무일 정보를 표시한다', () => {
      render(<BusinessHours operatingHour={operatingHour} />)
      expect(screen.getByText('매주 월요일')).toBeInTheDocument()
    })

    it('휴무일 레이블을 표시한다', () => {
      render(<BusinessHours operatingHour={operatingHour} />)
      expect(screen.getByText('휴무일')).toBeInTheDocument()
    })

    it('휴무일이 없는 경우 연중무휴를 표시한다', () => {
      const noHoliday = mockRestaurants[3].operatingHour // 연중무휴
      render(<BusinessHours operatingHour={noHoliday} />)
      expect(screen.getByText('연중무휴')).toBeInTheDocument()
    })

    it('휴무일 정보가 null이면 휴무일 섹션을 표시하지 않는다', () => {
      const noDayOff = mockRestaurants[2].operatingHour // dayOff: null
      render(<BusinessHours operatingHour={noDayOff} />)
      expect(screen.queryByText('휴무일')).not.toBeInTheDocument()
    })
  })

  describe('Empty State', () => {
    it('영업시간 정보가 null이면 안내 메시지를 표시한다', () => {
      render(<BusinessHours operatingHour={null} />)
      expect(screen.getByText('영업시간 정보가 없습니다.')).toBeInTheDocument()
    })
  })

  describe('접기/펼치기 기능', () => {
    it('collapsible이 true일 때 접기/펼치기 버튼을 표시한다', () => {
      render(<BusinessHours operatingHour={operatingHour} collapsible />)
      expect(screen.getByRole('button', { name: /영업시간/ })).toBeInTheDocument()
    })

    it('collapsible이 false일 때 버튼을 표시하지 않는다', () => {
      render(<BusinessHours operatingHour={operatingHour} collapsible={false} />)
      expect(screen.queryByRole('button', { name: /영업시간/ })).not.toBeInTheDocument()
    })

    it('버튼 클릭 시 상세 내용을 토글한다', () => {
      render(<BusinessHours operatingHour={operatingHour} collapsible />)

      // 초기 상태: 접혀있음 (평일/주말 상세 시간 숨김)
      expect(screen.queryByText('평일')).not.toBeInTheDocument()

      // 클릭하여 펼침
      fireEvent.click(screen.getByRole('button', { name: /영업시간/ }))
      expect(screen.getByText('평일')).toBeInTheDocument()

      // 다시 클릭하여 접음
      fireEvent.click(screen.getByRole('button', { name: /영업시간/ }))
      expect(screen.queryByText('평일')).not.toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('영업시간 섹션에 적절한 heading이 있다', () => {
      render(<BusinessHours operatingHour={operatingHour} />)
      expect(screen.getByRole('heading', { name: '영업시간' })).toBeInTheDocument()
    })
  })

  describe('커스텀 className', () => {
    it('추가 className을 적용할 수 있다', () => {
      const { container } = render(
        <BusinessHours operatingHour={operatingHour} className="custom-class" />
      )
      expect(container.firstChild).toHaveClass('custom-class')
    })
  })

  describe('영업 상태 뱃지', () => {
    beforeEach(() => {
      // Mock Date를 영업 시간 내로 설정 (평일 14:00)
      jest.useFakeTimers()
    })

    afterEach(() => {
      jest.useRealTimers()
    })

    it('영업중일 때 영업중 뱃지를 표시한다', () => {
      // 2024년 1월 15일 월요일 14:00 (영업중)
      jest.setSystemTime(new Date('2024-01-16T14:00:00'))
      render(<BusinessHours operatingHour={operatingHour} showStatus />)
      expect(screen.getByText('영업중')).toBeInTheDocument()
    })

    it('영업종료일 때 영업종료 뱃지를 표시한다', () => {
      // 2024년 1월 16일 화요일 23:00 (영업종료)
      jest.setSystemTime(new Date('2024-01-16T23:00:00'))
      render(<BusinessHours operatingHour={operatingHour} showStatus />)
      expect(screen.getByText('영업종료')).toBeInTheDocument()
    })

    it('showStatus가 false일 때 뱃지를 표시하지 않는다', () => {
      jest.setSystemTime(new Date('2024-01-16T14:00:00'))
      render(<BusinessHours operatingHour={operatingHour} showStatus={false} />)
      expect(screen.queryByText('영업중')).not.toBeInTheDocument()
      expect(screen.queryByText('영업종료')).not.toBeInTheDocument()
    })

    it('주말에는 주말 영업시간 기준으로 상태를 표시한다', () => {
      // 2024년 1월 20일 토요일 20:30 (영업종료 - 주말은 21:00까지)
      jest.setSystemTime(new Date('2024-01-20T20:30:00'))
      render(<BusinessHours operatingHour={operatingHour} showStatus />)
      expect(screen.getByText('영업중')).toBeInTheDocument()
    })
  })
})
