
import { useDictionariesPage } from '../hooks/useDictionariesPage'

function DictionariesPage() {
  const {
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
  } = useDictionariesPage()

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
        <div className="table-container management-table-container">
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
