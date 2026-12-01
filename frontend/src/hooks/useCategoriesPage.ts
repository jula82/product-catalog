
import type { FormEvent } from 'react'
import { useCallback, useEffect, useState } from 'react'
import { attributeService } from '../services/attributeService'
import { categoryService } from '../services/categoryService'
import type { Attribute } from '../types/attribute'
import type { Category } from '../types/category'

export function useCategoriesPage() {
  const [categories, setCategories] = useState<Category[]>([])
  const [attributes, setAttributes] = useState<Attribute[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const [showForm, setShowForm] = useState(false)
  const [saving, setSaving] = useState(false)

  const [name, setName] = useState('')
  const [parentId, setParentId] = useState('')

  const [selectedCategoryId, setSelectedCategoryId] = useState('')
  const [selectedAttributeId, setSelectedAttributeId] = useState('')
  const [assigning, setAssigning] = useState(false)

  const [editingCategoryId, setEditingCategoryId] = useState<string | null>(null)
  const [editedName, setEditedName] = useState('')
  const [renaming, setRenaming] = useState(false)

  const loadData = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)

      const [categoryData, attributeData] = await Promise.all([
        categoryService.getAll(),
        attributeService.getAll(),
      ])

      setCategories(categoryData)
      setAttributes(attributeData)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load data.')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    const timeoutId = window.setTimeout(() => {
      void loadData()
    }, 0)

    return () => window.clearTimeout(timeoutId)
  }, [loadData])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    try {
      setSaving(true)
      setError(null)

      await categoryService.create({
        name: name.trim(),
        parentId: parentId || null,
      })

      setName('')
      setParentId('')
      setShowForm(false)

      await loadData()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to create category.')
    } finally {
      setSaving(false)
    }
  }

  async function handleAssignAttribute(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    if (!selectedCategoryId || !selectedAttributeId) return

    try {
      setAssigning(true)
      setError(null)

      await categoryService.assignAttribute(
        selectedCategoryId,
        selectedAttributeId,
      )

      setSelectedAttributeId('')
      await loadData()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to assign attribute.')
    } finally {
      setAssigning(false)
    }
  }

  function startEditing(category: Category) {
    setEditingCategoryId(category.id)
    setEditedName(category.name)
  }

  function cancelEditing() {
    setEditingCategoryId(null)
    setEditedName('')
  }

  async function handleRename(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    if (!editingCategoryId || !editedName.trim()) return

    try {
      setRenaming(true)
      setError(null)

      await categoryService.rename(editingCategoryId, editedName.trim())

      cancelEditing()
      await loadData()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to rename category.')
    } finally {
      setRenaming(false)
    }
  }

  const selectedCategory = categories.find(
    (category) => category.id === selectedCategoryId,
  )

  const availableAttributes = attributes.filter(
    (attribute) => !selectedCategory?.attributeIds.includes(attribute.id),
  )

  return {
    categories,
    attributes,
    loading,
    error,
    showForm,
    setShowForm,
    saving,
    name,
    setName,
    parentId,
    setParentId,
    selectedCategoryId,
    setSelectedCategoryId,
    selectedAttributeId,
    setSelectedAttributeId,
    assigning,
    editingCategoryId,
    editedName,
    setEditedName,
    renaming,
    availableAttributes,
    handleSubmit,
    handleAssignAttribute,
    startEditing,
    cancelEditing,
    handleRename,
  }
}
