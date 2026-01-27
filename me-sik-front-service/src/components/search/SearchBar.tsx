'use client'

import { useState, useEffect, useCallback, useRef } from 'react'
import { Search, X } from 'lucide-react'

interface SearchBarProps {
  initialValue?: string
  placeholder?: string
  onSearch?: (query: string) => void
  debounceMs?: number
  minLength?: number
  className?: string
}

export default function SearchBar({
  initialValue = '',
  placeholder = '검색어를 입력하세요',
  onSearch,
  debounceMs = 300,
  minLength = 2,
  className = '',
}: SearchBarProps) {
  const [value, setValue] = useState(initialValue)
  const debounceRef = useRef<NodeJS.Timeout | null>(null)

  const handleSearch = useCallback(
    (query: string) => {
      if (query.length >= minLength && onSearch) {
        onSearch(query)
      }
    },
    [minLength, onSearch]
  )

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const newValue = e.target.value
    setValue(newValue)

    if (debounceRef.current) {
      clearTimeout(debounceRef.current)
    }

    debounceRef.current = setTimeout(() => {
      handleSearch(newValue)
    }, debounceMs)
  }

  const handleKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === 'Enter') {
      if (debounceRef.current) {
        clearTimeout(debounceRef.current)
      }
      handleSearch(value)
    }
  }

  const handleClear = () => {
    setValue('')
    if (debounceRef.current) {
      clearTimeout(debounceRef.current)
    }
  }

  useEffect(() => {
    return () => {
      if (debounceRef.current) {
        clearTimeout(debounceRef.current)
      }
    }
  }, [])

  return (
    <div className={`relative flex items-center ${className}`}>
      <Search
        className="absolute left-3 h-5 w-5 text-gray-400"
        aria-hidden="true"
      />
      <label htmlFor="search-input" className="sr-only">
        검색
      </label>
      <input
        id="search-input"
        type="search"
        role="searchbox"
        value={value}
        onChange={handleChange}
        onKeyDown={handleKeyDown}
        placeholder={placeholder}
        className="w-full rounded-lg border border-gray-300 py-2 pl-10 pr-10 focus:border-primary focus:outline-none focus:ring-2 focus:ring-primary/20"
      />
      {value && (
        <button
          type="button"
          onClick={handleClear}
          className="absolute right-3 rounded-full p-1 hover:bg-gray-100"
          aria-label="지우기"
        >
          <X className="h-4 w-4 text-gray-400" />
        </button>
      )}
    </div>
  )
}
