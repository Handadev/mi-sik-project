import { SignupForm } from '@/components/auth/SignupForm'
import type { Metadata } from 'next'

export const metadata: Metadata = {
  title: '회원가입 - 맛집',
  description: '맛집 서비스 회원가입',
}

export default function SignupPage() {
  return <SignupForm />
}
