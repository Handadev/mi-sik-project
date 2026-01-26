import { AlertCircle } from 'lucide-react'
import { cn } from '@/lib/utils'

interface FormErrorProps {
  message?: string
  className?: string
}

export function FormError({ message, className }: FormErrorProps) {
  if (!message) {
    return null
  }

  return (
    <div
      role="alert"
      className={cn(
        'flex items-center gap-2 text-sm text-destructive',
        className
      )}
    >
      <AlertCircle
        className="h-4 w-4 shrink-0"
        data-testid="error-icon"
        aria-hidden="true"
      />
      <span>{message}</span>
    </div>
  )
}
