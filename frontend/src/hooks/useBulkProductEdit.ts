
import type { FormEvent } from 'react'
import { useState } from 'react'
import type {
    BulkUpdateProductsRequest,
    ProductSearchParams
} from '../services/productService'
import { productService } from '../services/productService'
import type { ProductAttributeValue } from '../types/product'
import type { useProductsPageData } from './useProductsPageData'

type PageData = ReturnType<typeof useProductsPageData>

type UseBulkProductEditParams = {
  attributes: PageData['attributes']
  selectedProductIds: Set<string>
  selectedAttributeId: string
  filters: ProductSearchParams
  clearSelection: () => void
  loadData: () => Promise<void>
  setError: (error: string | null) => void
}

export function useBulkProductEdit({
  attributes,
  selectedProductIds,
  selectedAttributeId,
  filters,
  clearSelection,
  loadData,
  setError,
}: UseBulkProductEditParams) {
  const [bulkEditMode, setBulkEditMode] = useState<
    'SELECTED' | 'FILTERED' | null
  >(null)
  const [bulkAttributeId, setBulkAttributeId] = useState('')
  const [availableAttributeIds, setAvailableAttributeIds] = useState<string[]>(
    [],
  )
  const [loadingAvailableAttributes, setLoadingAvailableAttributes] =
    useState(false)
  const [bulkTextValue, setBulkTextValue] = useState('')
  const [bulkNumberValue, setBulkNumberValue] = useState('')
  const [bulkBooleanValue, setBulkBooleanValue] = useState('')
  const [bulkDictionaryValueId, setBulkDictionaryValueId] = useState('')
  const [bulkSaving, setBulkSaving] = useState(false)
  const [bulkMessage, setBulkMessage] = useState<string | null>(null)

  function resetValueFields() {
    setBulkTextValue('')
    setBulkNumberValue('')
    setBulkBooleanValue('')
    setBulkDictionaryValueId('')
  }

  function getBulkAttributeValue(): ProductAttributeValue | null {
    const attribute = attributes.find(
      (item) => item.id === bulkAttributeId,
    )

    if (!attribute) return null

    const value: ProductAttributeValue = {
      attributeId: attribute.id,
      position: 0,
      textValue: null,
      numberValue: null,
      booleanValue: null,
      dictionaryValueId: null,
    }

    switch (attribute.type) {
      case 'TEXT':
        if (!bulkTextValue.trim()) return null
        value.textValue = bulkTextValue.trim()
        break

      case 'NUMBER':
        if (bulkNumberValue.trim() === '') return null

        if (!Number.isFinite(Number(bulkNumberValue))) {
          throw new Error('Enter a valid number.')
        }

        value.numberValue = Number(bulkNumberValue)
        break

      case 'BOOLEAN':
        if (bulkBooleanValue === '') return null
        value.booleanValue = bulkBooleanValue === 'true'
        break

      case 'DICTIONARY':
        if (!bulkDictionaryValueId) return null
        value.dictionaryValueId = bulkDictionaryValueId
        break
    }

    return value
  }

  async function openBulkEdit(mode: 'SELECTED' | 'FILTERED') {
    setBulkEditMode(mode)
    setBulkAttributeId('')
    resetValueFields()
    setBulkMessage(null)
    setAvailableAttributeIds([])
    setError(null)

    if (mode === 'SELECTED') {
      if (selectedProductIds.size === 0) {
        setError('Select at least one product.')
        return
      }

      try {
        setLoadingAvailableAttributes(true)

        const ids = await productService.getAvailableBulkAttributes(
          Array.from(selectedProductIds),
        )

        setAvailableAttributeIds(ids)
      } catch (err) {
        setBulkEditMode(null)
        setError(
          err instanceof Error
            ? err.message
            : 'Failed to load common product attributes.',
        )
      } finally {
        setLoadingAvailableAttributes(false)
      }
    } else {
      setAvailableAttributeIds(attributes.map((attribute) => attribute.id))
    }
  }

  function closeBulkEdit() {
    setBulkEditMode(null)
    setBulkAttributeId('')
    setAvailableAttributeIds([])
    resetValueFields()
  }

  async function handleBulkUpdate(
    event: FormEvent<HTMLFormElement>,
  ) {
    event.preventDefault()

    if (!bulkEditMode || !bulkAttributeId) {
      setError('Select an attribute.')
      return
    }

    if (!availableAttributeIds.includes(bulkAttributeId)) {
      setError('The selected attribute is not available for all products.')
      return
    }

    try {
      const value = getBulkAttributeValue()

      if (!value) {
        setError('Enter or select a value for the attribute.')
        return
      }

      if (
        bulkEditMode === 'SELECTED' &&
        selectedProductIds.size === 0
      ) {
        setError('Select at least one product.')
        return
      }

      if (
        bulkEditMode === 'FILTERED' &&
        selectedAttributeId === bulkAttributeId
      ) {
        setError(
          'You cannot filter by the same attribute that you are updating.',
        )
        return
      }

      const request: BulkUpdateProductsRequest = {
        selectionMode: bulkEditMode,
        attributeId: bulkAttributeId,
        values: [value],
        ...(bulkEditMode === 'SELECTED'
          ? { productIds: Array.from(selectedProductIds) }
          : { filters }),
      }

      setBulkSaving(true)
      setError(null)
      setBulkMessage(null)

      const result = await productService.bulkUpdate(request)

      clearSelection()
      closeBulkEdit()

      await loadData()

      setBulkMessage(
        `Bulk update completed. Updated products: ${result.updatedCount}.`,
      )
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Failed to update products.',
      )
    } finally {
      setBulkSaving(false)
    }
  }

  return {
    bulkEditMode,
    bulkAttributeId,
    setBulkAttributeId,
    bulkTextValue,
    setBulkTextValue,
    bulkNumberValue,
    setBulkNumberValue,
    bulkBooleanValue,
    setBulkBooleanValue,
    bulkDictionaryValueId,
    setBulkDictionaryValueId,
    bulkSaving,
    bulkMessage,
    availableAttributeIds,
    loadingAvailableAttributes,
    openBulkEdit,
    closeBulkEdit,
    handleBulkUpdate,
  }
}
