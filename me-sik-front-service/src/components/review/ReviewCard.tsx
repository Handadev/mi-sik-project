'use client'

import Image from 'next/image'
import { Star, ThumbsUp } from 'lucide-react'
import { Card, CardContent } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Avatar, AvatarImage, AvatarFallback } from '@/components/ui/avatar'
import { cn } from '@/lib/utils'
import { formatDate } from '@/lib/utils/format'
import type { Review } from '@/types/review'

export interface ReviewCardProps {
  review: Review
  onLikeClick?: (id: number) => void
  className?: string
}

export function ReviewCard({ review, onLikeClick, className }: ReviewCardProps) {
  const { id, rating, content, visitDate, likeCount, isLiked, images, user } = review

  const handleLikeClick = (e: React.MouseEvent) => {
    e.preventDefault()
    e.stopPropagation()
    onLikeClick?.(id)
  }

  // 최대 3장까지만 표시
  const displayImages = images.slice(0, 3)

  return (
    <Card role="article" className={cn('', className)}>
      <CardContent className="p-4">
        {/* 사용자 정보 + 별점 */}
        <div className="flex items-start justify-between gap-2">
          <div className="flex items-center gap-3">
            <Avatar>
              {user.profileImage ? (
                <AvatarImage
                  src={user.profileImage}
                  alt={`${user.nickname} 프로필`}
                  data-testid="avatar-image"
                />
              ) : null}
              <AvatarFallback>{user.nickname.charAt(0)}</AvatarFallback>
            </Avatar>
            <div>
              <p className="text-sm font-medium">{user.nickname}</p>
              {/* 별점 표시 */}
              <div
                className="mt-0.5 flex items-center gap-0.5"
                aria-label={`평점 ${rating}점`}
              >
                {Array.from({ length: 5 }).map((_, index) => (
                  <Star
                    key={index}
                    className={cn(
                      'h-3.5 w-3.5',
                      index < rating
                        ? 'fill-yellow-400 text-yellow-400'
                        : 'fill-muted text-muted'
                    )}
                    aria-hidden="true"
                  />
                ))}
              </div>
            </div>
          </div>
        </div>

        {/* 리뷰 내용 */}
        <p className="mt-3 text-sm text-foreground line-clamp-3">{content}</p>

        {/* 이미지 썸네일 */}
        {displayImages.length > 0 && (
          <div className="mt-3 flex gap-2">
            {displayImages.map((imageUrl, index) => (
              <div
                key={index}
                className="relative h-20 w-20 overflow-hidden rounded-lg bg-muted"
              >
                <Image
                  src={imageUrl}
                  alt={`리뷰 이미지 ${index + 1}`}
                  fill
                  sizes="80px"
                  className="object-cover"
                />
              </div>
            ))}
          </div>
        )}

        {/* 하단: 방문일 + 좋아요 */}
        <div className="mt-3 flex items-center justify-between">
          <div className="text-xs text-muted-foreground">
            {visitDate && <span>방문: {formatDate(visitDate)}</span>}
          </div>
          <Button
            variant="ghost"
            size="sm"
            className={cn(
              'h-8 gap-1 px-2',
              isLiked && 'text-primary'
            )}
            onClick={handleLikeClick}
            aria-label="좋아요"
            aria-pressed={isLiked}
          >
            <ThumbsUp
              className={cn('h-4 w-4', isLiked && 'fill-current')}
              aria-hidden="true"
            />
            <span className="text-xs">{likeCount}</span>
          </Button>
        </div>
      </CardContent>
    </Card>
  )
}
