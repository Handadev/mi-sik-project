import { describe, it, expect } from '@jest/globals'
import {
  signupSchema,
  loginSchema,
  otpSchema,
} from '@/lib/validations/admin-auth'

describe('signupSchema', () => {
  it('유효한 데이터를 통과시킨다', () => {
    const result = signupSchema.safeParse({
      email: 'admin@example.com',
      password: 'Password1!',
      confirmPassword: 'Password1!',
      name: '홍길동',
    })
    expect(result.success).toBe(true)
  })

  it('이메일이 없으면 실패한다', () => {
    const result = signupSchema.safeParse({
      email: '',
      password: 'Password1!',
      confirmPassword: 'Password1!',
      name: '홍길동',
    })
    expect(result.success).toBe(false)
    if (!result.success) {
      expect(result.error.issues[0].message).toBe('이메일을 입력해주세요')
    }
  })

  it('이메일 형식이 잘못되면 실패한다', () => {
    const result = signupSchema.safeParse({
      email: 'invalid-email',
      password: 'Password1!',
      confirmPassword: 'Password1!',
      name: '홍길동',
    })
    expect(result.success).toBe(false)
  })

  it('비밀번호가 8자 미만이면 실패한다', () => {
    const result = signupSchema.safeParse({
      email: 'admin@example.com',
      password: 'Pass1!',
      confirmPassword: 'Pass1!',
      name: '홍길동',
    })
    expect(result.success).toBe(false)
  })

  it('비밀번호에 대문자가 없으면 실패한다', () => {
    const result = signupSchema.safeParse({
      email: 'admin@example.com',
      password: 'password1!',
      confirmPassword: 'password1!',
      name: '홍길동',
    })
    expect(result.success).toBe(false)
  })

  it('비밀번호에 소문자가 없으면 실패한다', () => {
    const result = signupSchema.safeParse({
      email: 'admin@example.com',
      password: 'PASSWORD1!',
      confirmPassword: 'PASSWORD1!',
      name: '홍길동',
    })
    expect(result.success).toBe(false)
  })

  it('비밀번호에 숫자가 없으면 실패한다', () => {
    const result = signupSchema.safeParse({
      email: 'admin@example.com',
      password: 'Password!',
      confirmPassword: 'Password!',
      name: '홍길동',
    })
    expect(result.success).toBe(false)
  })

  it('비밀번호에 특수문자가 없으면 실패한다', () => {
    const result = signupSchema.safeParse({
      email: 'admin@example.com',
      password: 'Password1',
      confirmPassword: 'Password1',
      name: '홍길동',
    })
    expect(result.success).toBe(false)
  })

  it('비밀번호 확인이 일치하지 않으면 실패한다', () => {
    const result = signupSchema.safeParse({
      email: 'admin@example.com',
      password: 'Password1!',
      confirmPassword: 'DifferentPassword1!',
      name: '홍길동',
    })
    expect(result.success).toBe(false)
    if (!result.success) {
      const confirmPasswordError = result.error.issues.find(
        (issue) => issue.path[0] === 'confirmPassword'
      )
      expect(confirmPasswordError?.message).toBe('비밀번호가 일치하지 않습니다')
    }
  })

  it('이름이 2자 미만이면 실패한다', () => {
    const result = signupSchema.safeParse({
      email: 'admin@example.com',
      password: 'Password1!',
      confirmPassword: 'Password1!',
      name: '홍',
    })
    expect(result.success).toBe(false)
  })
})

describe('loginSchema', () => {
  it('유효한 데이터를 통과시킨다', () => {
    const result = loginSchema.safeParse({
      email: 'admin@example.com',
      password: 'password123',
    })
    expect(result.success).toBe(true)
  })

  it('이메일이 없으면 실패한다', () => {
    const result = loginSchema.safeParse({
      email: '',
      password: 'password123',
    })
    expect(result.success).toBe(false)
  })

  it('비밀번호가 없으면 실패한다', () => {
    const result = loginSchema.safeParse({
      email: 'admin@example.com',
      password: '',
    })
    expect(result.success).toBe(false)
  })
})

describe('otpSchema', () => {
  it('유효한 6자리 숫자를 통과시킨다', () => {
    const result = otpSchema.safeParse({
      otpCode: '123456',
    })
    expect(result.success).toBe(true)
  })

  it('6자리가 아니면 실패한다', () => {
    const result = otpSchema.safeParse({
      otpCode: '12345',
    })
    expect(result.success).toBe(false)
  })

  it('숫자가 아니면 실패한다', () => {
    const result = otpSchema.safeParse({
      otpCode: 'abcdef',
    })
    expect(result.success).toBe(false)
  })

  it('공백이 포함되면 실패한다', () => {
    const result = otpSchema.safeParse({
      otpCode: '123 56',
    })
    expect(result.success).toBe(false)
  })
})
