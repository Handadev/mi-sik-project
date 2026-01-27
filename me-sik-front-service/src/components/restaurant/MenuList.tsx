import { Utensils, Star } from 'lucide-react'
import { cn } from '@/lib/utils'
import { formatPrice } from '@/lib/utils/format'
import { categorizeMenus } from '@/lib/utils/menuCategorizer'
import type { MenuInfo, SikSinMenuItem } from '@/types/restaurant'

export interface MenuListProps {
  menu: MenuInfo | null
  className?: string
  groupByCategory?: boolean
}

export function MenuList({ menu, className, groupByCategory = false }: MenuListProps) {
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

  const renderMenuItems = (items: SikSinMenuItem[]) => (
    <ul role="list" className="divide-y">
      {items.map((item, index) => (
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
  )

  const categorizedMenus = hasSikSinMenu && groupByCategory
    ? categorizeMenus(menu.sikSinMenu)
    : null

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

      {/* 식신 메뉴 목록 - 카테고리 그룹핑 */}
      {hasSikSinMenu && groupByCategory && categorizedMenus && (
        <section>
          <h4 className="text-sm font-semibold mb-3">메뉴</h4>
          <div className="space-y-4">
            {Object.entries(categorizedMenus).map(([category, items]) => (
              <div key={category}>
                <h5 className="text-xs font-medium text-muted-foreground uppercase tracking-wide mb-2">
                  {category}
                </h5>
                {renderMenuItems(items)}
              </div>
            ))}
          </div>
        </section>
      )}

      {/* 식신 메뉴 목록 - 기본 방식 */}
      {hasSikSinMenu && !groupByCategory && (
        <section>
          <h4 className="text-sm font-semibold mb-3">메뉴</h4>
          {renderMenuItems(menu.sikSinMenu)}
        </section>
      )}
    </div>
  )
}
