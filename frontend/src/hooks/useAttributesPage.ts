
import type { FormEvent } from 'react'
import { useCallback, useEffect, useState } from 'react'
import { attributeService } from '../services/attributeService'
import { dictionaryService } from '../services/dictionaryService'
import type { Attribute, AttributeType } from '../types/attribute'
import type { Dictionary } from '../types/dictionary'

export function useAttributesPage() {
  const [attributes, setAttributes] = useState<Attribute[]>([])
  const [dictionaries, setDictionaries] = useState<Dictionary[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const [showCreateForm, setShowCreateForm] = useState(false)
  const [editingAttribute, setEditingAttribute] =
    useState<Attribute | null>(null)

  const [code, setCode] = useState('')
  const [name, setName] = useState('')
  const [type, setType] = useState<AttributeType>('TEXT')
  const [required, setRequired] = useState(false)
  const [multiValue, setMultiValue] = useState(false)
  const [dictionaryId, setDictionaryId] = useState('')
  const [saving, setSaving] = useState(false)

  const loadData = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)

      const [attributeData, dictionaryData] = await Promise.all([
        attributeService.getAll(),
        dictionaryService.getAll(),
      ])

      setAttributes(attributeData)
      setDictionaries(dictionaryData)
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

  function resetForm() {
    setShowCreateForm(false)
    setEditingAttribute(null)
    setCode('')
    setName('')
    setType('TEXT')
    setRequired(false)
    setMultiValue(false)
    setDictionaryId('')
    setError(null)
  }

  function startCreating() {
    resetForm()
    setShowCreateForm(true)
  }

  function startEditing(attribute: Attribute) {
    resetForm()
    setEditingAttribute(attribute)
    setCode(attribute.code)
    setName(attribute.name)
    setType(attribute.type)
    setRequired(attribute.required)
    setMultiValue(attribute.multiValue)
    setDictionaryId(attribute.dictionaryId ?? '')
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    if (type === 'DICTIONARY' && !dictionaryId) {
      setError('Select a dictionary for this attribute.')
      return
    }

    try {
      setSaving(true)
      setError(null)

      const data = {
        name: name.trim(),
        type,
        required,
        multiValue,
        dictionaryId: type === 'DICTIONARY' ? dictionaryId : null,
      }

      if (editingAttribute) {
        await attributeService.update(editingAttribute.id, data)
      } else {
        await attributeService.create({
          ...data,
          code: code.trim().toUpperCase(),
        })
      }

      resetForm()
      await loadData()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to save attribute.')
    } finally {
      setSaving(false)
    }
  }

  return {
    attributes,
    dictionaries,
    loading,
    error,
    showCreateForm,
    editingAttribute,
    code,
    setCode,
    name,
    setName,
    type,
    setType,
    required,
    setRequired,
    multiValue,
    setMultiValue,
    dictionaryId,
    setDictionaryId,
    saving,
    resetForm,
    startCreating,
    startEditing,
    handleSubmit,
  }
}
