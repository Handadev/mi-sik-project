import { Utensils, Star } from 'lucide-react'
import { cn } from '@/lib/utils'
import { formatPrice } from '@/lib/utils/format'
import type { MenuInfo } from '@/types/restaurant'

export interface MenuListProps {
  menu: MenuInfo | null
  className?: string
}

export function MenuList({ menu, className }: MenuListProps) {
  const hasBlueRibbonMenu = menu?.blueRibbonMenu != null && menu.blueRibbonMenu.length > 0
  const hasSikSinMenu = menu?.sikSinMenu != null && menu.sikSinMenu.length > 0
  const isEmpty = !hasBlueRibbonMenu && !hasSikSinMenu

  if (isEmpty) {
    return (
      <div className={cn('flex flex-col items-center justify-center py-8 text-muted-foreground', className)}>
        <Utensils className="h-8 w-8 mb-2" aria-hidden="true" />
        <p>메뉴 정보가 없습니다.</p>
      </div>
    )
  }

  return (
    <div className={cn('space-y-6', className)}>
      {/* 블루리본 시그니처 메뉴 */}
      {hasBlueRibbonMenu && (
        <section>
          <h4 className="flex items-center gap-2 text-sm font-semibold text-blue-600 mb-2">
            <Star className="h-4 w-4 fill-blue-500" aria-hidden="true" />
            시그니처 메뉴
          </h4>
          <p className="text-sm text-muted-foreground">{menu.blueRibbonMenu}</p>
        </section>
      )}

      {/* 식신 메뉴 목록 */}
      {hasSikSinMenu && (
        <section>
          <h4 className="text-sm font-semibold mb-3">메뉴</h4>
          <ul role="list" className="divide-y">
            {menu.sikSinMenu.map((item, index) => (
              <li
                key={`${item.menuName}-${index}`}
                className="flex items-center justify-between py-3"
              >
                <span className="text-sm">{item.menuName}</span>
                <span className="text-sm font-medium text-muted-foreground">
                  {formatPrice(item.price)}
                </span>
              </li>
            ))}
          </ul>
        </section>
      )}
    </div>
  )
}
