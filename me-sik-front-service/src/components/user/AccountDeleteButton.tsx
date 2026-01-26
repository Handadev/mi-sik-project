'use client'

import { useState } from 'react'

import { Button } from '@/components/ui/button'
import { AccountDeleteModal } from './AccountDeleteModal'

export function AccountDeleteButton() {
  const [isModalOpen, setIsModalOpen] = useState(false)

  return (
    <>
      <Button
        variant="destructive"
        className="w-full"
        onClick={() => setIsModalOpen(true)}
      >
        회원 탈퇴
      </Button>
      <AccountDeleteModal open={isModalOpen} onOpenChange={setIsModalOpen} />
    </>
  )
}
