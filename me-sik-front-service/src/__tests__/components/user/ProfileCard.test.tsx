import { describe, it, expect } from '@jest/globals'
import { render, screen } from '@testing-library/react'
import { ProfileCard } from '@/components/user/ProfileCard'
import type { UserProfile } from '@/types/auth'

const mockUser: UserProfile = {
  id: '1',
  email: 'test@example.com',
  nickname: '테스트유저',
  profileImageUrl: 'https://example.com/avatar.jpg',
  provider: 'LOCAL',
  createdAt: '2026-01-15T10:00:00Z',
}

describe('ProfileCard', () => {
  it('닉네임을 표시한다', () => {
    render(<ProfileCard user={mockUser} />)
    expect(screen.getByText('테스트유저')).toBeInTheDocument()
  })

  it('이메일을 표시한다', () => {
    render(<ProfileCard user={mockUser} />)
    expect(screen.getByText('test@example.com')).toBeInTheDocument()
  })

  it('가입일을 한국어 형식으로 표시한다', () => {
    render(<ProfileCard user={mockUser} />)
    expect(screen.getByText(/2026년 1월/)).toBeInTheDocument()
  })

  it('아바타 영역이 렌더링된다', () => {
    const { container } = render(<ProfileCard user={mockUser} />)
    const avatar = container.querySelector('[data-slot="avatar"]')
    expect(avatar).toBeInTheDocument()
  })

  it('프로필 이미지가 없으면 기본 아바타를 표시한다', () => {
    const userWithoutImage = { ...mockUser, profileImageUrl: undefined }
    render(<ProfileCard user={userWithoutImage} />)
    expect(screen.getByText('테')).toBeInTheDocument() // 닉네임 첫 글자
  })

  it('GOOGLE 프로바이더일 경우 뱃지를 표시한다', () => {
    const googleUser = { ...mockUser, provider: 'GOOGLE' as const }
    render(<ProfileCard user={googleUser} />)
    expect(screen.getByText('Google')).toBeInTheDocument()
  })

  it('LOCAL 프로바이더일 경우 뱃지를 표시하지 않는다', () => {
    render(<ProfileCard user={mockUser} />)
    expect(screen.queryByText('Google')).not.toBeInTheDocument()
  })
})
