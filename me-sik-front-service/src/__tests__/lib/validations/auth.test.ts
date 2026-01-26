import { describe, it, expect } from '@jest/globals'
import {
  signupSchema,
  loginSchema,
  type SignupInput,
  type LoginInput,
} from '@/lib/validations/auth'

describe('signupSchema', () => {
  const validData: SignupInput = {
    email: 'test@example.com',
    password: 'Test1234!',
    confirmPassword: 'Test1234!',
    nickname: '테스트유저',
    agreeToTerms: true,
  }

  describe('email validation', () => {
    it('유효한 이메일 형식을 허용한다', () => {
      const result = signupSchema.safeParse(validData)
      expect(result.success).toBe(true)
    })

    it('빈 이메일은 거부한다', () => {
      const result = signupSchema.safeParse({ ...validData, email: '' })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('이메일을 입력해주세요')
      }
    })

    it('잘못된 이메일 형식은 거부한다', () => {
      const result = signupSchema.safeParse({ ...validData, email: 'invalid-email' })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('올바른 이메일 형식이 아닙니다')
      }
    })
  })

  describe('password validation', () => {
    it('유효한 비밀번호를 허용한다 (8자 이상, 영문+숫자+특수문자)', () => {
      const result = signupSchema.safeParse(validData)
      expect(result.success).toBe(true)
    })

    it('8자 미만 비밀번호는 거부한다', () => {
      const result = signupSchema.safeParse({
        ...validData,
        password: 'Test1!',
        confirmPassword: 'Test1!',
      })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('비밀번호는 8자 이상이어야 합니다')
      }
    })

    it('영문이 없는 비밀번호는 거부한다', () => {
      const result = signupSchema.safeParse({
        ...validData,
        password: '12345678!',
        confirmPassword: '12345678!',
      })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('영문, 숫자, 특수문자를 포함해야 합니다')
      }
    })

    it('숫자가 없는 비밀번호는 거부한다', () => {
      const result = signupSchema.safeParse({
        ...validData,
        password: 'Testtest!',
        confirmPassword: 'Testtest!',
      })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('영문, 숫자, 특수문자를 포함해야 합니다')
      }
    })

    it('특수문자가 없는 비밀번호는 거부한다', () => {
      const result = signupSchema.safeParse({
        ...validData,
        password: 'Testtest1',
        confirmPassword: 'Testtest1',
      })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('영문, 숫자, 특수문자를 포함해야 합니다')
      }
    })
  })

  describe('confirmPassword validation', () => {
    it('비밀번호가 일치하면 통과한다', () => {
      const result = signupSchema.safeParse(validData)
      expect(result.success).toBe(true)
    })

    it('비밀번호가 일치하지 않으면 거부한다', () => {
      const result = signupSchema.safeParse({
        ...validData,
        confirmPassword: 'DifferentPassword1!',
      })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('비밀번호가 일치하지 않습니다')
      }
    })
  })

  describe('nickname validation', () => {
    it('2~20자 닉네임을 허용한다', () => {
      const result = signupSchema.safeParse(validData)
      expect(result.success).toBe(true)
    })

    it('2자 미만 닉네임은 거부한다', () => {
      const result = signupSchema.safeParse({ ...validData, nickname: '가' })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('닉네임은 2자 이상이어야 합니다')
      }
    })

    it('20자 초과 닉네임은 거부한다', () => {
      const result = signupSchema.safeParse({
        ...validData,
        nickname: '가나다라마바사아자차카타파하갸냐댜랴뱌샤야',
      })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('닉네임은 20자 이하여야 합니다')
      }
    })
  })

  describe('agreeToTerms validation', () => {
    it('약관 동의 시 통과한다', () => {
      const result = signupSchema.safeParse(validData)
      expect(result.success).toBe(true)
    })

    it('약관 미동의 시 거부한다', () => {
      const result = signupSchema.safeParse({ ...validData, agreeToTerms: false })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('이용약관에 동의해주세요')
      }
    })
  })
})

describe('loginSchema', () => {
  const validData: LoginInput = {
    email: 'test@example.com',
    password: 'anypassword',
  }

  it('유효한 로그인 데이터를 허용한다', () => {
    const result = loginSchema.safeParse(validData)
    expect(result.success).toBe(true)
  })

  it('빈 이메일은 거부한다', () => {
    const result = loginSchema.safeParse({ ...validData, email: '' })
    expect(result.success).toBe(false)
    if (!result.success) {
      expect(result.error.issues[0].message).toBe('이메일을 입력해주세요')
    }
  })

  it('잘못된 이메일 형식은 거부한다', () => {
    const result = loginSchema.safeParse({ ...validData, email: 'invalid' })
    expect(result.success).toBe(false)
    if (!result.success) {
      expect(result.error.issues[0].message).toBe('올바른 이메일 형식이 아닙니다')
    }
  })

  it('빈 비밀번호는 거부한다', () => {
    const result = loginSchema.safeParse({ ...validData, password: '' })
    expect(result.success).toBe(false)
    if (!result.success) {
      expect(result.error.issues[0].message).toBe('비밀번호를 입력해주세요')
    }
  })
})
