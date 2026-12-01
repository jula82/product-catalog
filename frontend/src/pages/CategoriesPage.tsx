
import { useCategoriesPage } from '../hooks/useCategoriesPage'

function CategoriesPage() {
  const {
    categories,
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
  } = useCategoriesPage()

  return (
    <div>
      <div className="page-heading">
        <div>
          <h1>Categories</h1>
          <p>Manage product categories.</p>
        </div>

        <button
          type="button"
          className="button button--primary"
          onClick={() => setShowForm(!showForm)}
        >
          {showForm ? 'Cancel' : 'Add category'}
        </button>
      </div>

      {error && <p className="error-message">{error}</p>}

      {showForm && (
        <form className="product-form" onSubmit={handleSubmit}>
          <h2>New category</h2>

          <label>
            Category name
            <input
              type="text"
              value={name}
              onChange={(event) => setName(event.target.value)}
              maxLength={150}
              required
              placeholder="e.g. Electronics"
            />
          </label>

          <label>
            Parent category
            <select
              value={parentId}
              onChange={(event) => setParentId(event.target.value)}
            >
              <option value="">No parent category</option>
              {categories.map((category) => (
                <option key={category.id} value={category.id}>
                  {category.name}
                </option>
              ))}
            </select>
          </label>

          <button
            type="submit"
            className="button button--primary"
            disabled={saving}
          >
            {saving ? 'Saving...' : 'Create category'}
          </button>
        </form>
      )}

      <form className="product-form" onSubmit={handleAssignAttribute}>
        <h2>Assign attribute to category</h2>

        <label>
          Category
          <select
            value={selectedCategoryId}
            onChange={(event) => {
              setSelectedCategoryId(event.target.value)
              setSelectedAttributeId('')
            }}
            required
          >
            <option value="">Select category</option>
            {categories.map((category) => (
              <option key={category.id} value={category.id}>
                {category.name}
              </option>
            ))}
          </select>
        </label>

        <label>
          Attribute
          <select
            value={selectedAttributeId}
            onChange={(event) => setSelectedAttributeId(event.target.value)}
            disabled={!selectedCategoryId || availableAttributes.length === 0}
            required
          >
            <option value="">Select attribute</option>
            {availableAttributes.map((attribute) => (
              <option key={attribute.id} value={attribute.id}>
                {attribute.name} ({attribute.code})
              </option>
            ))}
          </select>
        </label>

        {selectedCategoryId && availableAttributes.length === 0 && (
          <p>All available attributes are already assigned to this category.</p>
        )}

        <button
          type="submit"
          className="button button--primary"
          disabled={assigning || !selectedCategoryId || !selectedAttributeId}
        >
          {assigning ? 'Assigning...' : 'Assign attribute'}
        </button>
      </form>

      {loading && <p>Loading categories...</p>}

      {!loading && categories.length === 0 && (
        <div className="empty-state">
          <h2>No categories yet</h2>
          <p>There are no categories in the catalog.</p>
        </div>
      )}

      {!loading && categories.length > 0 && (
        <div className="table-container management-table-container">
          <table className="products-table">
            <thead>
              <tr>
                <th>Category name</th>
                <th>Parent category</th>
                <th>Assigned attributes</th>
                <th>Actions</th>
              </tr>
            </thead>

            <tbody>
              {categories.map((category) => {
                const parentCategory = categories.find(
                  (item) => item.id === category.parentId,
                )

                return (
                  <tr key={category.id}>
                    <td>
                      {editingCategoryId === category.id ? (
                        <form onSubmit={handleRename}>
                          <input
                            type="text"
                            value={editedName}
                            onChange={(event) =>
                              setEditedName(event.target.value)
                            }
                            maxLength={150}
                            required
                            autoFocus
                          />
                          <button
                            type="submit"
                            className="button button--primary"
                            disabled={renaming || !editedName.trim()}
                          >
                            {renaming ? 'Saving...' : 'Save'}
                          </button>
                          <button
                            type="button"
                            className="button"
                            onClick={cancelEditing}
                            disabled={renaming}
                          >
                            Cancel
                          </button>
                        </form>
                      ) : (
                        <span className="product-name">{category.name}</span>
                      )}
                    </td>
                    <td>{parentCategory?.name ?? '—'}</td>
                    <td>{category.attributeIds.length}</td>
                    <td>
                      {editingCategoryId !== category.id && (
                        <button
                          type="button"
                          className="button"
                          onClick={() => startEditing(category)}
                        >
                          Edit name
                        </button>
                      )}
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}

export default CategoriesPage
