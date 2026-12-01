
import { useState } from 'react'
import type { Product } from '../types/product'

export function useProductSelection(products: Product[]) {
  const [selectedProductIds, setSelectedProductIds] = useState<Set<string>>(
    new Set(),
  )

  function toggleProductSelection(productId: string) {
    setSelectedProductIds((current) => {
      const next = new Set(current)

      if (next.has(productId)) {
        next.delete(productId)
      } else {
        next.add(productId)
      }

      return next
    })
  }

  function toggleCurrentPageSelection(checked: boolean) {
    setSelectedProductIds((current) => {
      const next = new Set(current)

      products.forEach((product) => {
        if (checked) {
          next.add(product.id)
        } else {
          next.delete(product.id)
        }
      })

      return next
    })
  }

  function clearSelection() {
    setSelectedProductIds(new Set())
  }

  function removeFromSelection(productId: string) {
    setSelectedProductIds((current) => {
      const next = new Set(current)
      next.delete(productId)
      return next
    })
  }

  return {
    selectedProductIds,
    setSelectedProductIds,
    toggleProductSelection,
    toggleCurrentPageSelection,
    clearSelection,
    removeFromSelection,
  }
}
