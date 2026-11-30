
import { useEffect, useState } from 'react'
import { dictionaryService } from '../services/dictionaryService'
import { dictionaryValueService } from '../services/dictionaryValueService'
import type { Dictionary } from '../types/dictionary'
import type { DictionaryValue } from '../types/dictionaryValue'

function DictionariesPage() {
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

  async function loadDictionaries() {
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
  }

  useEffect(() => {
    void loadDictionaries()
  }, [])

  async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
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
        err instanceof Error ? err.message : 'Failed to load dictionary values.',
      )
    } finally {
      setValuesLoading(false)
    }
  }

  async function handleAddValue(event: React.FormEvent<HTMLFormElement>) {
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
        err instanceof Error ? err.message : 'Failed to create dictionary value.',
      )
    } finally {
      setSavingValue(false)
    }
  }

  return (
    <div>
      <div className="page-heading">
        <div>
          <h1>Dictionaries</h1>
          <p>Manage dictionaries and their values.</p>
        </div>

        <button
          type="button"
          className="button button--primary"
          onClick={() => setShowForm(!showForm)}
        >
          {showForm ? 'Cancel' : 'Add dictionary'}
        </button>
      </div>

      {error && <p className="error-message">{error}</p>}

      {showForm && (
        <form className="product-form" onSubmit={handleSubmit}>
          <h2>New dictionary</h2>

          <label>
            Dictionary name
            <input
              type="text"
              value={name}
              onChange={(event) => setName(event.target.value)}
              maxLength={150}
              required
              placeholder="e.g. Product colors"
            />
          </label>

          <label>
            Dictionary code
            <input
              type="text"
              value={code}
              onChange={(event) => setCode(event.target.value)}
              maxLength={100}
              required
              placeholder="e.g. PRODUCT_COLOR"
            />
          </label>

          <button
            type="submit"
            className="button button--primary"
            disabled={saving}
          >
            {saving ? 'Saving...' : 'Create dictionary'}
          </button>
        </form>
      )}

      {loading && <p>Loading dictionaries...</p>}

      {!loading && dictionaries.length === 0 && (
        <div className="empty-state">
          <h2>No dictionaries yet</h2>
          <p>There are no dictionaries in the catalog.</p>
        </div>
      )}

      {!loading && dictionaries.length > 0 && (
        <div className="table-container">
          <table className="products-table">
            <thead>
              <tr>
                <th>Dictionary name</th>
                <th>Code</th>
                <th>Actions</th>
              </tr>
            </thead>

            <tbody>
              {dictionaries.map((dictionary) => (
                <tr key={dictionary.id}>
                  <td className="product-name">{dictionary.name}</td>
                  <td>{dictionary.code}</td>
                  <td>
                    <button
                      type="button"
                      className="button"
                      onClick={() => void handleSelectDictionary(dictionary)}
                    >
                      {selectedDictionary?.id === dictionary.id
                        ? 'Hide values'
                        : 'Manage values'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {selectedDictionary && (
        <section className="product-form">
          <h2>{selectedDictionary.name} — Values</h2>

          {valuesLoading && <p>Loading values...</p>}

          {!valuesLoading && values.length === 0 && (
            <p>No values in this dictionary yet.</p>
          )}

          {!valuesLoading && values.length > 0 && (
            <ul>
              {values.map((item) => (
                <li key={item.id}>{item.value}</li>
              ))}
            </ul>
          )}

          <form onSubmit={handleAddValue}>
            <label>
              New value
              <input
                type="text"
                value={newValue}
                onChange={(event) => setNewValue(event.target.value)}
                maxLength={255}
                required
                placeholder="e.g. Red"
              />
            </label>

            <button
              type="submit"
              className="button button--primary"
              disabled={savingValue || valuesLoading}
            >
              {savingValue ? 'Saving...' : 'Add value'}
            </button>
          </form>
        </section>
      )}
    </div>
  )
}

export default DictionariesPage
