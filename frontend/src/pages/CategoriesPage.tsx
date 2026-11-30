
import { useEffect, useState } from 'react'
import { attributeService } from '../services/attributeService'
import { categoryService } from '../services/categoryService'
import type { Attribute } from '../types/attribute'
import type { Category } from '../types/category'

function CategoriesPage() {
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

  async function loadData() {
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
  }

  useEffect(() => {
    void loadData()
  }, [])

  async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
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

  async function handleAssignAttribute(
    event: React.FormEvent<HTMLFormElement>,
  ) {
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

  async function handleRename(
    event: React.FormEvent<HTMLFormElement>,
  ) {
    event.preventDefault()

    if (!editingCategoryId || !editedName.trim()) return

    try {
      setRenaming(true)
      setError(null)

      await categoryService.rename(editingCategoryId, editedName.trim())

      setEditingCategoryId(null)
      setEditedName('')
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
        <div className="table-container">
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
                            onChange={(event) => setEditedName(event.target.value)}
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
                            onClick={() => setEditingCategoryId(null)}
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
