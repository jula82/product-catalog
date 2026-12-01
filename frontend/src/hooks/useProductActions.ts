
import type { FormEvent } from 'react'
import { useState } from 'react'
import { productService } from '../services/productService'
import type { Attribute } from '../types/attribute'
import type { Product, ProductAttributeValue } from '../types/product'

type UseProductActionsParams = {
  attributes: Attribute[]
  loadData: () => Promise<void>
  setError: (error: string | null) => void
  removeFromSelection: (productId: string) => void
}

export function useProductActions({
  attributes,
  loadData,
  setError,
  removeFromSelection,
}: UseProductActionsParams) {
  const [saving, setSaving] = useState(false)
  const [activatingProductId, setActivatingProductId] = useState<string | null>(
    null,
  )
  const [deletingProductId, setDeletingProductId] = useState<string | null>(
    null,
  )

  const [editingProduct, setEditingProduct] = useState<Product | null>(null)
  const [attributeValues, setAttributeValues] = useState<
    ProductAttributeValue[]
  >([])

  const [renamingProduct, setRenamingProduct] = useState<Product | null>(null)
  const [newProductName, setNewProductName] = useState('')

  const [changingCategoryProduct, setChangingCategoryProduct] =
    useState<Product | null>(null)
  const [newCategoryId, setNewCategoryId] = useState('')

  function getValuesToSave(): ProductAttributeValue[] {
    return attributeValues.filter((value) => {
      const attribute = attributes.find(
        (item) => item.id === value.attributeId,
      )

      if (!attribute) return false

      switch (attribute.type) {
        case 'TEXT':
          return value.textValue !== null && value.textValue.trim() !== ''
        case 'NUMBER':
          return value.numberValue !== null
        case 'BOOLEAN':
          return value.booleanValue !== null
        case 'DICTIONARY':
          return value.dictionaryValueId !== null
      }
    })
  }

  function startEditing(product: Product) {
    setEditingProduct(product)
    setAttributeValues(product.attributeValues)
    setChangingCategoryProduct(null)
    setRenamingProduct(null)
    setError(null)
  }

  function cancelEditing() {
    setEditingProduct(null)
    setAttributeValues([])
  }

  async function handleAttributeSubmit(
    event: FormEvent<HTMLFormElement>,
  ) {
    event.preventDefault()
    if (!editingProduct) return

    try {
      setSaving(true)
      setError(null)

      await productService.updateAttributeValues(editingProduct.id, {
        attributeValues: getValuesToSave(),
      })

      cancelEditing()
      await loadData()
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Failed to update attributes.',
      )
    } finally {
      setSaving(false)
    }
  }

  function startRenaming(product: Product) {
    setRenamingProduct(product)
    setNewProductName(product.name)
    setEditingProduct(null)
    setChangingCategoryProduct(null)
    setError(null)
  }

  function cancelRenaming() {
    setRenamingProduct(null)
    setNewProductName('')
  }

  async function handleRename(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!renamingProduct) return

    try {
      setSaving(true)
      setError(null)

      await productService.rename(
        renamingProduct.id,
        newProductName.trim(),
      )

      cancelRenaming()
      await loadData()
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'Failed to rename product.',
      )
    } finally {
      setSaving(false)
    }
  }

  function startChangingCategory(product: Product) {
    setChangingCategoryProduct(product)
    setNewCategoryId('')
    setAttributeValues(product.attributeValues)
    setEditingProduct(null)
    setRenamingProduct(null)
    setError(null)
  }

  function cancelChangingCategory() {
    setChangingCategoryProduct(null)
    setNewCategoryId('')
    setAttributeValues([])
  }

  async function handleChangeCategory(
    event: FormEvent<HTMLFormElement>,
  ) {
    event.preventDefault()

    if (!changingCategoryProduct || !newCategoryId) return

    try {
      setSaving(true)
      setError(null)

      await productService.changeCategory(changingCategoryProduct.id, {
        categoryId: newCategoryId,
        attributeValues: getValuesToSave(),
      })

      cancelChangingCategory()
      await loadData()
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Failed to change product category.',
      )
    } finally {
      setSaving(false)
    }
  }

  async function handleActivate(product: Product) {
    try {
      setActivatingProductId(product.id)
      setError(null)

      await productService.activate(product.id)
      await loadData()
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Failed to activate product.',
      )
    } finally {
      setActivatingProductId(null)
    }
  }

  async function handleDelete(product: Product) {
    const confirmed = window.confirm(
      `Are you sure you want to delete "${product.name}"? This action cannot be undone.`,
    )

    if (!confirmed) return

    try {
      setDeletingProductId(product.id)
      setError(null)

      await productService.delete(product.id)
      removeFromSelection(product.id)

      await loadData()
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'Failed to delete product.',
      )
    } finally {
      setDeletingProductId(null)
    }
  }

  return {
    saving,
    setSaving,
    activatingProductId,
    deletingProductId,

    editingProduct,
    setEditingProduct,
    attributeValues,
    setAttributeValues,

    renamingProduct,
    newProductName,
    setNewProductName,

    changingCategoryProduct,
    newCategoryId,
    setNewCategoryId,

    startEditing,
    cancelEditing,
    handleAttributeSubmit,

    startRenaming,
    cancelRenaming,
    handleRename,

    startChangingCategory,
    cancelChangingCategory,
    handleChangeCategory,

    handleActivate,
    handleDelete,
  }
}
