
import type { FormEvent } from 'react'
import { useCallback, useEffect, useState } from 'react'
import { dictionaryService } from '../services/dictionaryService'
import { dictionaryValueService } from '../services/dictionaryValueService'
import type { Dictionary } from '../types/dictionary'
import type { DictionaryValue } from '../types/dictionaryValue'

export function useDictionariesPage() {
  const [dictionaries, setDictionaries] = useState<Dictionary[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const [showForm, setShowForm] = useState(false)
  const [saving, setSaving] = useState(false)
  const [code, setCode] = useState('')
  const [name, setName] = useState('')

  const [selectedDictionary, setSelectedDictionary] =
    useState<Dictionary | null>(null)
  const [values, setValues] = useState<DictionaryValue[]>([])
  const [valuesLoading, setValuesLoading] = useState(false)
  const [newValue, setNewValue] = useState('')
  const [savingValue, setSavingValue] = useState(false)

  const loadDictionaries = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)

      const data = await dictionaryService.getAll()
      setDictionaries(data)
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'Failed to load dictionaries.',
      )
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    const timeoutId = window.setTimeout(() => {
      void loadDictionaries()
    }, 0)

    return () => window.clearTimeout(timeoutId)
  }, [loadDictionaries])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    try {
      setSaving(true)
      setError(null)

      await dictionaryService.create({
        code: code.trim(),
        name: name.trim(),
      })

      setCode('')
      setName('')
      setShowForm(false)

      await loadDictionaries()
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'Failed to create dictionary.',
      )
    } finally {
      setSaving(false)
    }
  }

  async function handleSelectDictionary(dictionary: Dictionary) {
    if (selectedDictionary?.id === dictionary.id) {
      setSelectedDictionary(null)
      setValues([])
      return
    }

    setSelectedDictionary(dictionary)
    setValues([])
    setNewValue('')
    setValuesLoading(true)
    setError(null)

    try {
      const data = await dictionaryValueService.getAll(dictionary.id)
      setValues(data)
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Failed to load dictionary values.',
      )
    } finally {
      setValuesLoading(false)
    }
  }

  async function handleAddValue(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    if (!selectedDictionary) return

    try {
      setSavingValue(true)
      setError(null)

      const createdValue = await dictionaryValueService.create(
        selectedDictionary.id,
        newValue.trim(),
      )

      setValues((currentValues) => [...currentValues, createdValue])
      setNewValue('')
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Failed to create dictionary value.',
      )
    } finally {
      setSavingValue(false)
    }
  }

  return {
    dictionaries,
    loading,
    error,
    showForm,
    setShowForm,
    saving,
    code,
    setCode,
    name,
    setName,
    selectedDictionary,
    values,
    valuesLoading,
    newValue,
    setNewValue,
    savingValue,
    handleSubmit,
    handleSelectDictionary,
    handleAddValue,
  }
}
