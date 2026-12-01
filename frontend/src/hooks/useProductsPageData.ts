
import { useCallback, useEffect, useState } from 'react'
import { attributeService } from '../services/attributeService'
import { categoryService } from '../services/categoryService'
import { dictionaryValueService } from '../services/dictionaryValueService'
import type { ProductPage } from '../services/productService'
import { productService } from '../services/productService'
import type { Attribute } from '../types/attribute'
import type { Category } from '../types/category'
import type { DictionaryValue } from '../types/dictionaryValue'
import type { Product } from '../types/product'

export function useProductsPageData(urlParams: string) {
  const [products, setProducts] = useState<Product[]>([])
  const [productPage, setProductPage] = useState<ProductPage | null>(null)

  const [categories, setCategories] = useState<Category[]>([])
  const [attributes, setAttributes] = useState<Attribute[]>([])
  const [dictionaryValues, setDictionaryValues] = useState<
    Record<string, DictionaryValue[]>
  >({})

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const loadData = useCallback(async () => {
    const params = new URLSearchParams(urlParams)
    const page = Math.max(
      0,
      Number.parseInt(params.get('page') ?? '0', 10) || 0,
    )

    const status = params.get('status')
    const sort = params.get('sortBy')
    const sortDirection = params.get('direction')

    try {
      await Promise.resolve()

      setLoading(true)
      setError(null)

      const [productsData, categoriesData, attributesData] =
        await Promise.all([
          productService.getAll({
            query: params.get('query') || undefined,
            categoryId: params.get('categoryId') || undefined,
            status:
              status === 'DRAFT' || status === 'ACTIVE'
                ? status
                : undefined,
            attributeId: params.get('attributeId') || undefined,
            dictionaryValueId:
              params.get('dictionaryValueId') || undefined,
            page,
            size: 50,
            sortBy: sort === 'name' ? 'name' : 'updatedAt',
            direction: sortDirection === 'ASC' ? 'ASC' : 'DESC',
          }),
          categoryService.getAll(),
          attributeService.getAll(),
        ])

      setProducts(productsData.content)
      setProductPage(productsData)
      setCategories(categoriesData)
      setAttributes(attributesData)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load data.')
    } finally {
      setLoading(false)
    }
  }, [urlParams])

  useEffect(() => {
    const timeoutId = window.setTimeout(() => {
      void loadData()
    }, 0)

    return () => window.clearTimeout(timeoutId)
  }, [loadData])

  useEffect(() => {
    async function loadDictionaryValues() {
      const dictionaryIds = [
        ...new Set(
          attributes
            .filter(
              (attribute) =>
                attribute.type === 'DICTIONARY' && attribute.dictionaryId,
            )
            .map((attribute) => attribute.dictionaryId!),
        ),
      ]

      const entries = await Promise.all(
        dictionaryIds.map(async (dictionaryId) => {
          const response =
            await dictionaryValueService.getAll(dictionaryId)

          return [dictionaryId, response] as const
        }),
      )

      setDictionaryValues(Object.fromEntries(entries))
    }

    if (attributes.length > 0) {
      void loadDictionaryValues().catch(() => {
        setError('Failed to load dictionary values.')
      })
    }
  }, [attributes])

  return {
    products,
    productPage,
    categories,
    attributes,
    dictionaryValues,
    setDictionaryValues,
    loading,
    error,
    setError,
    loadData,
  }
}
