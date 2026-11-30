
import { useEffect, useState } from 'react'
import { attributeService } from '../services/attributeService'
import { dictionaryService } from '../services/dictionaryService'
import type { Attribute, AttributeType } from '../types/attribute'
import type { Dictionary } from '../types/dictionary'

function AttributesPage() {
  const [attributes, setAttributes] = useState<Attribute[]>([])
  const [dictionaries, setDictionaries] = useState<Dictionary[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const [showCreateForm, setShowCreateForm] = useState(false)
  const [editingAttribute, setEditingAttribute] = useState<Attribute | null>(null)

  const [code, setCode] = useState('')
  const [name, setName] = useState('')
  const [type, setType] = useState<AttributeType>('TEXT')
  const [required, setRequired] = useState(false)
  const [multiValue, setMultiValue] = useState(false)
  const [dictionaryId, setDictionaryId] = useState('')
  const [saving, setSaving] = useState(false)

  async function loadData() {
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
  }

  useEffect(() => {
    void loadData()
  }, [])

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

  async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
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

  const formVisible = showCreateForm || editingAttribute !== null

  return (
    <div>
      <div className="page-heading">
        <div>
          <h1>Attributes</h1>
          <p>Manage product attribute definitions.</p>
        </div>

        <button
          type="button"
          className="button button--primary"
          onClick={formVisible ? resetForm : startCreating}
        >
          {formVisible ? 'Cancel' : 'Add attribute'}
        </button>
      </div>

      {error && <p className="error-message">{error}</p>}

      {formVisible && (
        <form className="product-form" onSubmit={handleSubmit}>
          <h2>{editingAttribute ? `Edit attribute: ${editingAttribute.code}` : 'New attribute'}</h2>

          {!editingAttribute && (
            <label>
              Attribute code
              <input
                type="text"
                value={code}
                onChange={(event) => setCode(event.target.value)}
                maxLength={100}
                required
                placeholder="e.g. BRAND"
              />
            </label>
          )}

          <label>
            Attribute name
            <input
              type="text"
              value={name}
              onChange={(event) => setName(event.target.value)}
              maxLength={150}
              required
              placeholder="e.g. Brand"
            />
          </label>

          <label>
            Attribute type
            <select
              value={type}
              onChange={(event) => {
                setType(event.target.value as AttributeType)
                setDictionaryId('')
              }}
            >
              <option value="TEXT">TEXT</option>
              <option value="NUMBER">NUMBER</option>
              <option value="BOOLEAN">BOOLEAN</option>
              <option value="DICTIONARY">DICTIONARY</option>
            </select>
          </label>

          {type === 'DICTIONARY' && (
            <label>
              Dictionary
              <select
                value={dictionaryId}
                onChange={(event) => setDictionaryId(event.target.value)}
                required
              >
                <option value="">Select dictionary</option>
                {dictionaries.map((dictionary) => (
                  <option key={dictionary.id} value={dictionary.id}>
                    {dictionary.name} ({dictionary.code})
                  </option>
                ))}
              </select>
            </label>
          )}

          <label>
            <input
              type="checkbox"
              checked={required}
              onChange={(event) => setRequired(event.target.checked)}
            />
            Required
          </label>

          <label>
            <input
              type="checkbox"
              checked={multiValue}
              onChange={(event) => setMultiValue(event.target.checked)}
            />
            Multi-value
          </label>

          <button
            type="submit"
            className="button button--primary"
            disabled={
              saving ||
              !name.trim() ||
              (!editingAttribute && !code.trim()) ||
              (type === 'DICTIONARY' && !dictionaryId)
            }
          >
            {saving ? 'Saving...' : editingAttribute ? 'Save changes' : 'Create attribute'}
          </button>

          <button
            type="button"
            className="button"
            onClick={resetForm}
            disabled={saving}
          >
            Cancel
          </button>
        </form>
      )}

      {loading && <p>Loading attributes...</p>}

      {!loading && attributes.length === 0 && (
        <div className="empty-state">
          <h2>No attributes yet</h2>
          <p>There are no attribute definitions in the catalog.</p>
        </div>
      )}

      {!loading && attributes.length > 0 && (
        <div className="table-container">
          <table className="products-table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Code</th>
                <th>Type</th>
                <th>Required</th>
                <th>Multi-value</th>
                <th>Dictionary ID</th>
                <th>Actions</th>
              </tr>
            </thead>

            <tbody>
              {attributes.map((attribute) => (
                <tr key={attribute.id}>
                  <td className="product-name">{attribute.name}</td>
                  <td>{attribute.code}</td>
                  <td>{attribute.type}</td>
                  <td>{attribute.required ? 'Yes' : 'No'}</td>
                  <td>{attribute.multiValue ? 'Yes' : 'No'}</td>
                  <td className="category-id">
                    {attribute.dictionaryId ?? '—'}
                  </td>
                  <td>
                    <button
                      type="button"
                      className="button"
                      onClick={() => startEditing(attribute)}
                    >
                      Edit
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}

export default AttributesPage
