import { Suspense } from 'react'
import { Metadata } from 'next'
import { FavoritesClient } from './FavoritesClient'
import { FavoritesSkeleton } from './FavoritesSkeleton'

export const metadata: Metadata = {
  title: '즐겨찾기 - 맛집',
  description: '즐겨찾기한 맛집 목록입니다.',
}

export default function FavoritesPage() {
  return (
    <div className="container py-6">
      <h1 className="mb-6 text-2xl font-bold">즐겨찾기</h1>
      <Suspense fallback={<FavoritesSkeleton />}>
        <FavoritesClient />
      </Suspense>
    </div>
  )
}
