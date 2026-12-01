
import { useAttributesPage } from '../hooks/useAttributesPage'

function AttributesPage() {
  const {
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
  } = useAttributesPage()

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
          <h2>
            {editingAttribute
              ? `Edit attribute: ${editingAttribute.code}`
              : 'New attribute'}
          </h2>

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
                setType(event.target.value as typeof type)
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
            {saving
              ? 'Saving...'
              : editingAttribute
                ? 'Save changes'
                : 'Create attribute'}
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
        <div className="table-container management-table-container">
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
