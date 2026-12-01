
import { useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import BulkEditForm from '../components/BulkEditForm'
import ProductFilters from '../components/ProductFilters'
import ProductsTable from '../components/ProductsTable'
import { useBulkProductEdit } from '../hooks/useBulkProductEdit'
import { useProductActions } from '../hooks/useProductActions'
import { useProductSelection } from '../hooks/useProductSelection'
import { useProductsPageData } from '../hooks/useProductsPageData'
import { dictionaryValueService } from '../services/dictionaryValueService'
import { productService } from '../services/productService'
import type { Attribute } from '../types/attribute'
import type { ProductAttributeValue } from '../types/product'

function ProductsPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const urlParams = searchParams.toString()

  const query = searchParams.get('query') ?? ''
  const selectedCategoryId = searchParams.get('categoryId') ?? ''
  const statusParam = searchParams.get('status') ?? ''
  const selectedStatus: 'DRAFT' | 'ACTIVE' | '' =
    statusParam === 'DRAFT' || statusParam === 'ACTIVE'
      ? statusParam
      : ''
  const selectedAttributeId = searchParams.get('attributeId') ?? ''
  const selectedDictionaryValueId =
    searchParams.get('dictionaryValueId') ?? ''
  const sortByParam = searchParams.get('sortBy')
  const sortBy = sortByParam === 'name' ? 'name' : 'updatedAt'
  const directionParam = searchParams.get('direction')
  const direction = directionParam === 'ASC' ? 'ASC' : 'DESC'
  const currentPage = Math.max(
    0,
    Number.parseInt(searchParams.get('page') ?? '0', 10) || 0,
  )

  const {
    products,
    productPage,
    categories,
    attributes,
    dictionaryValues,
    setDictionaryValues,
    loading,
    error,
    setError,
    loadData,
  } = useProductsPageData(urlParams)

  const {
    selectedProductIds,
    toggleProductSelection,
    toggleCurrentPageSelection,
    clearSelection,
    removeFromSelection,
  } = useProductSelection(products)

  const actions = useProductActions({
    attributes,
    loadData,
    setError,
    removeFromSelection,
  })

  const [newDictionaryValues, setNewDictionaryValues] = useState<
    Record<string, string>
  >({})
  const [addingDictionaryId, setAddingDictionaryId] = useState<string | null>(
    null,
  )
  const [dictionaryValueErrors, setDictionaryValueErrors] = useState<
    Record<string, string>
  >({})

  const [showForm, setShowForm] = useState(false)
  const [name, setName] = useState('')
  const [ean, setEan] = useState('')
  const [categoryId, setCategoryId] = useState('')

  function getCurrentBulkFilters() {
    return {
      query: query || undefined,
      categoryId: selectedCategoryId || undefined,
      status: selectedStatus || undefined,
      attributeId: selectedAttributeId || undefined,
      dictionaryValueId: selectedDictionaryValueId || undefined,
    }
  }

  const bulkEdit = useBulkProductEdit({
    attributes,
    selectedProductIds,
    selectedAttributeId,
    filters: getCurrentBulkFilters(),
    clearSelection,
    loadData,
    setError,
  })

  const bulkEditAttributes =
    bulkEdit.bulkEditMode === 'SELECTED'
      ? attributes.filter((attribute) =>
          bulkEdit.availableAttributeIds.includes(attribute.id),
        )
      : attributes

  function updateUrl(
    updates: Record<string, string | null>,
    resetPage = true,
  ) {
    const nextParams = new URLSearchParams(searchParams)

    Object.entries(updates).forEach(([key, value]) => {
      if (value === null || value === '') {
        nextParams.delete(key)
      } else {
        nextParams.set(key, value)
      }
    })

    if (resetPage) {
      nextParams.delete('page')
    }

    setSearchParams(nextParams, { replace: true })
  }

  function getCategoryName(id: string): string {
    return (
      categories.find((category) => category.id === id)?.name ??
      'Unknown category'
    )
  }

  function getEffectiveAttributeIds(
    selectedCategoryId: string,
  ): Set<string> {
    const effectiveAttributeIds = new Set<string>()
    const visitedCategoryIds = new Set<string>()

    let currentCategory = categories.find(
      (category) => category.id === selectedCategoryId,
    )

    while (currentCategory) {
      if (visitedCategoryIds.has(currentCategory.id)) {
        throw new Error('Cycle detected in category hierarchy.')
      }

      visitedCategoryIds.add(currentCategory.id)

      currentCategory.attributeIds.forEach((attributeId) => {
        effectiveAttributeIds.add(attributeId)
      })

      currentCategory = currentCategory.parentId
        ? categories.find(
            (category) => category.id === currentCategory!.parentId,
          )
        : undefined
    }

    return effectiveAttributeIds
  }

  function getProductAttributes(
    selectedCategoryId: string,
  ): Attribute[] {
    const effectiveAttributeIds =
      getEffectiveAttributeIds(selectedCategoryId)

    return attributes.filter((attribute) =>
      effectiveAttributeIds.has(attribute.id),
    )
  }

  const dictionaryFilterAttributes = (
    selectedCategoryId
      ? getProductAttributes(selectedCategoryId)
      : attributes
  ).filter((attribute) => attribute.type === 'DICTIONARY')

  const selectedFilterAttribute = dictionaryFilterAttributes.find(
    (attribute) => attribute.id === selectedAttributeId,
  )

  const availableDictionaryValues = selectedFilterAttribute?.dictionaryId
    ? dictionaryValues[selectedFilterAttribute.dictionaryId] ?? []
    : []

  function prepareAttributeValuesForCategory(
    selectedCategoryId: string,
    currentValues: ProductAttributeValue[],
  ): ProductAttributeValue[] {
    const allowedAttributeIds =
      getEffectiveAttributeIds(selectedCategoryId)

    return currentValues.filter((value) =>
      allowedAttributeIds.has(value.attributeId),
    )
  }

  function createEmptyAttributeValue(
    attributeId: string,
    position = 0,
  ): ProductAttributeValue {
    return {
      attributeId,
      position,
      textValue: null,
      numberValue: null,
      booleanValue: null,
      dictionaryValueId: null,
    }
  }

  function getAttributeValues(
    attributeId: string,
  ): ProductAttributeValue[] {
    const values = actions.attributeValues
      .filter((value) => value.attributeId === attributeId)
      .sort((a, b) => a.position - b.position)

    return values.length > 0
      ? values
      : [createEmptyAttributeValue(attributeId)]
  }

  function updateAttributeValue(
    attributeId: string,
    position: number,
    field: keyof ProductAttributeValue,
    value: string | number | boolean | null,
  ) {
    actions.setAttributeValues((current) => {
      const existing = current.find(
        (item) =>
          item.attributeId === attributeId &&
          item.position === position,
      )

      const base =
        existing ?? createEmptyAttributeValue(attributeId, position)

      const updated: ProductAttributeValue = {
        ...base,
        textValue: null,
        numberValue: null,
        booleanValue: null,
        dictionaryValueId: null,
        [field]: value,
      }

      return [
        ...current.filter(
          (item) =>
            !(
              item.attributeId === attributeId &&
              item.position === position
            ),
        ),
        updated,
      ]
    })
  }

  async function addDictionaryValue(
    attributeId: string,
    dictionaryId: string,
    position: number,
  ) {
    const rawValue = newDictionaryValues[dictionaryId] ?? ''
    const value = rawValue.trim()

    if (!value) {
      setDictionaryValueErrors((current) => ({
        ...current,
        [dictionaryId]: 'Enter a value.',
      }))
      return
    }

    const normalizedValue = value.normalize('NFKC').toLowerCase()

    const alreadyExists = (dictionaryValues[dictionaryId] ?? []).some(
      (item) =>
        item.value.trim().normalize('NFKC').toLowerCase() ===
        normalizedValue,
    )

    if (alreadyExists) {
      setDictionaryValueErrors((current) => ({
        ...current,
        [dictionaryId]: 'This value already exists in the dictionary.',
      }))
      return
    }

    try {
      setAddingDictionaryId(dictionaryId)

      setDictionaryValueErrors((current) => ({
        ...current,
        [dictionaryId]: '',
      }))

      const createdValue = await dictionaryValueService.create(
        dictionaryId,
        value,
      )

      setDictionaryValues((current) => ({
        ...current,
        [dictionaryId]: [
          ...(current[dictionaryId] ?? []),
          createdValue,
        ],
      }))

      updateAttributeValue(
        attributeId,
        position,
        'dictionaryValueId',
        createdValue.id,
      )

      setNewDictionaryValues((current) => ({
        ...current,
        [dictionaryId]: '',
      }))
    } catch (err) {
      setDictionaryValueErrors((current) => ({
        ...current,
        [dictionaryId]:
          err instanceof Error
            ? err.message
            : 'Failed to add dictionary value.',
      }))
    } finally {
      setAddingDictionaryId(null)
    }
  }

  function addAttributeValue(attributeId: string) {
    actions.setAttributeValues((current) => {
      const values = current.filter(
        (item) => item.attributeId === attributeId,
      )

      const nextPosition =
        values.length > 0
          ? Math.max(...values.map((item) => item.position)) + 1
          : 0

      return [
        ...current,
        createEmptyAttributeValue(attributeId, nextPosition),
      ]
    })
  }

  function removeAttributeValue(
    attributeId: string,
    position: number,
  ) {
    actions.setAttributeValues((current) =>
      current.filter(
        (item) =>
          !(
            item.attributeId === attributeId &&
            item.position === position
          ),
      ),
    )
  }

  async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()

    try {
      actions.setSaving(true)
      setError(null)

      await productService.create({
        name: name.trim(),
        ean: ean.trim(),
        categoryId,
        attributeValues: [],
      })

      setName('')
      setEan('')
      setCategoryId('')
      setShowForm(false)

      updateUrl({ page: null })
      if (currentPage === 0) {
        await loadData()
      }
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'Failed to create product.',
      )
    } finally {
      actions.setSaving(false)
    }
  }

  function renderAttributeFields(selectedCategoryId: string) {
    const selectedAttributes = getProductAttributes(selectedCategoryId)

    if (selectedAttributes.length === 0) {
      return <p>This category has no assigned attributes.</p>
    }

    return selectedAttributes.map((attribute) => {
      const values = getAttributeValues(attribute.id)

      return (
        <fieldset key={attribute.id} className="attribute-fieldset">
          <legend>
            {attribute.name}
            {attribute.required && ' *'}
            {attribute.multiValue && ' (multiple values)'}
          </legend>

          {values.map((value) => (
            <div
              key={`${attribute.id}-${value.position}`}
              className="attribute-value-row"
            >
              {attribute.type === 'TEXT' && (
                <input
                  type="text"
                  value={value.textValue ?? ''}
                  onChange={(event) =>
                    updateAttributeValue(
                      attribute.id,
                      value.position,
                      'textValue',
                      event.target.value || null,
                    )
                  }
                />
              )}

              {attribute.type === 'NUMBER' && (
                <input
                  type="number"
                  value={value.numberValue ?? ''}
                  onChange={(event) =>
                    updateAttributeValue(
                      attribute.id,
                      value.position,
                      'numberValue',
                      event.target.value === ''
                        ? null
                        : Number(event.target.value),
                    )
                  }
                />
              )}

              {attribute.type === 'BOOLEAN' && (
                <input
                  type="checkbox"
                  checked={value.booleanValue ?? false}
                  onChange={(event) =>
                    updateAttributeValue(
                      attribute.id,
                      value.position,
                      'booleanValue',
                      event.target.checked,
                    )
                  }
                />
              )}

              {attribute.type === 'DICTIONARY' && (
                <select
                  value={value.dictionaryValueId ?? ''}
                  onChange={(event) =>
                    updateAttributeValue(
                      attribute.id,
                      value.position,
                      'dictionaryValueId',
                      event.target.value || null,
                    )
                  }
                >
                  <option value="">Select value</option>

                  {(dictionaryValues[attribute.dictionaryId ?? ''] ?? []).map(
                    (dictionaryValue) => (
                      <option
                        key={dictionaryValue.id}
                        value={dictionaryValue.id}
                      >
                        {dictionaryValue.value}
                      </option>
                    ),
                  )}
                </select>
              )}

              {attribute.multiValue && (
                <button
                  type="button"
                  onClick={() =>
                    removeAttributeValue(attribute.id, value.position)
                  }
                >
                  Remove
                </button>
              )}
            </div>
          ))}

          {attribute.type === 'DICTIONARY' && attribute.dictionaryId && (
            <div className="dictionary-value-creator">
              <input
                type="text"
                value={newDictionaryValues[attribute.dictionaryId] ?? ''}
                onChange={(event) => {
                  const dictionaryId = attribute.dictionaryId!

                  setNewDictionaryValues((current) => ({
                    ...current,
                    [dictionaryId]: event.target.value,
                  }))

                  setDictionaryValueErrors((current) => ({
                    ...current,
                    [dictionaryId]: '',
                  }))
                }}
                placeholder="Add a new dictionary value"
              />

              <button
                type="button"
                disabled={
                  addingDictionaryId === attribute.dictionaryId ||
                  !(newDictionaryValues[attribute.dictionaryId] ?? '').trim()
                }
                onClick={() =>
                  void addDictionaryValue(
                    attribute.id,
                    attribute.dictionaryId!,
                    values[0]?.position ?? 0,
                  )
                }
              >
                {addingDictionaryId === attribute.dictionaryId
                  ? 'Adding...'
                  : 'Add'}
              </button>

              {dictionaryValueErrors[attribute.dictionaryId] && (
                <p className="error-message">
                  {dictionaryValueErrors[attribute.dictionaryId]}
                </p>
              )}
            </div>
          )}

          {attribute.multiValue && (
            <button
              type="button"
              onClick={() => addAttributeValue(attribute.id)}
            >
              Add value
            </button>
          )}
        </fieldset>
      )
    })
  }

  return (
    <div>
      <div className="page-heading">
        <div>
          <h1>Products</h1>
          <p>Manage your product catalog in one place.</p>
        </div>

        <button
          type="button"
          className="button button--primary"
          onClick={() => setShowForm(!showForm)}
        >
          {showForm ? 'Cancel' : 'Add product'}
        </button>
      </div>

      {error && <p className="error-message">{error}</p>}
      {bulkEdit.bulkMessage && (
        <p className="success-message">{bulkEdit.bulkMessage}</p>
      )}

      <ProductFilters
        query={query}
        selectedCategoryId={selectedCategoryId}
        selectedStatus={selectedStatus}
        selectedAttributeId={selectedAttributeId}
        selectedDictionaryValueId={selectedDictionaryValueId}
        sortBy={sortBy}
        direction={direction}
        categories={categories}
        dictionaryFilterAttributes={dictionaryFilterAttributes}
        availableDictionaryValues={availableDictionaryValues}
        updateUrl={updateUrl}
        onCategoryChange={(nextCategoryId) => {
          const allowedIds = nextCategoryId
            ? getEffectiveAttributeIds(nextCategoryId)
            : null

          const currentAttributeIsAllowed =
            !selectedAttributeId ||
            !allowedIds ||
            allowedIds.has(selectedAttributeId)

          updateUrl({
            categoryId: nextCategoryId || null,
            attributeId: currentAttributeIsAllowed
              ? selectedAttributeId || null
              : null,
            dictionaryValueId: currentAttributeIsAllowed
              ? selectedDictionaryValueId || null
              : null,
          })
        }}
        onClearFilters={() => {
          setSearchParams(new URLSearchParams(), { replace: true })
          clearSelection()
        }}
      />

      {(selectedProductIds.size > 0 ||
        (productPage !== null && productPage.totalElements > 0)) && (
        <section className="bulk-edit-toolbar">
          <div>
            <strong>Bulk edit</strong>
            <p>Selected products: {selectedProductIds.size}</p>
          </div>

          <button
            type="button"
            disabled={selectedProductIds.size === 0}
            onClick={() => void bulkEdit.openBulkEdit('SELECTED')}
          >
            Edit selected
          </button>

          <button
            type="button"
            disabled={!productPage || productPage.totalElements === 0}
            onClick={() => void bulkEdit.openBulkEdit('FILTERED')}
          >
            Edit all filtered results ({productPage?.totalElements ?? 0})
          </button>
        </section>
      )}

      {bulkEdit.bulkEditMode && (
        <BulkEditForm
          mode={bulkEdit.bulkEditMode}
          selectedProductCount={selectedProductIds.size}
          filteredProductCount={productPage?.totalElements ?? 0}
          attributes={bulkEditAttributes}
          dictionaryValues={dictionaryValues}
          bulkAttributeId={bulkEdit.bulkAttributeId}
          setBulkAttributeId={bulkEdit.setBulkAttributeId}
          bulkTextValue={bulkEdit.bulkTextValue}
          setBulkTextValue={bulkEdit.setBulkTextValue}
          bulkNumberValue={bulkEdit.bulkNumberValue}
          setBulkNumberValue={bulkEdit.setBulkNumberValue}
          bulkBooleanValue={bulkEdit.bulkBooleanValue}
          setBulkBooleanValue={bulkEdit.setBulkBooleanValue}
          bulkDictionaryValueId={bulkEdit.bulkDictionaryValueId}
          setBulkDictionaryValueId={bulkEdit.setBulkDictionaryValueId}
          bulkSaving={bulkEdit.bulkSaving}
          loadingAvailableAttributes={bulkEdit.loadingAvailableAttributes}
          isInvalidFilteredAttribute={
            bulkEdit.bulkEditMode === 'FILTERED' &&
            bulkEdit.bulkAttributeId !== '' &&
            bulkEdit.bulkAttributeId === selectedAttributeId
          }
          onSubmit={bulkEdit.handleBulkUpdate}
          onClose={bulkEdit.closeBulkEdit}
        />
      )}

      {showForm && (
        <form className="product-form" onSubmit={handleSubmit}>
          <h2>New product</h2>

          <label>
            Product name
            <input
              type="text"
              value={name}
              onChange={(event) => setName(event.target.value)}
              maxLength={255}
              required
              placeholder="Enter product name"
            />
          </label>

          <label>
            EAN
            <input
              type="text"
              value={ean}
              onChange={(event) => setEan(event.target.value)}
              minLength={8}
              maxLength={13}
              required
              placeholder="Enter EAN-8 or EAN-13"
            />
          </label>

          <label>
            Category
            <select
              value={categoryId}
              onChange={(event) => setCategoryId(event.target.value)}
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

          <button
            type="submit"
            className="button button--primary"
            disabled={actions.saving}
          >
            {actions.saving ? 'Saving...' : 'Create product'}
          </button>
        </form>
      )}

      {actions.renamingProduct && (
        <form className="product-form" onSubmit={actions.handleRename}>
          <h2>Rename product: {actions.renamingProduct.name}</h2>

          <label>
            New product name
            <input
              type="text"
              value={actions.newProductName}
              onChange={(event) =>
                actions.setNewProductName(event.target.value)
              }
              maxLength={255}
              required
            />
          </label>

          <button
            type="submit"
            className="button button--primary"
            disabled={actions.saving || !actions.newProductName.trim()}
          >
            {actions.saving ? 'Saving...' : 'Save name'}
          </button>

          <button type="button" onClick={actions.cancelRenaming}>
            Cancel
          </button>
        </form>
      )}

      {actions.changingCategoryProduct && (
        <form
          className="product-form"
          onSubmit={actions.handleChangeCategory}
        >
          <h2>
            Change category: {actions.changingCategoryProduct.name}
          </h2>

          <label>
            New category
            <select
              value={actions.newCategoryId}
              onChange={(event) => {
                const selectedId = event.target.value

                actions.setNewCategoryId(selectedId)

                actions.setAttributeValues((current) =>
                  selectedId
                    ? prepareAttributeValuesForCategory(selectedId, current)
                    : [],
                )
              }}
              required
            >
              <option value="">Select category</option>
              {categories
                .filter(
                  (category) =>
                    category.id !==
                    actions.changingCategoryProduct?.categoryId,
                )
                .map((category) => (
                  <option key={category.id} value={category.id}>
                    {category.name}
                  </option>
                ))}
            </select>
          </label>

          {actions.newCategoryId &&
            renderAttributeFields(actions.newCategoryId)}

          <button
            type="submit"
            className="button button--primary"
            disabled={actions.saving || !actions.newCategoryId}
          >
            {actions.saving ? 'Saving...' : 'Save category'}
          </button>

          <button
            type="button"
            onClick={actions.cancelChangingCategory}
          >
            Cancel
          </button>
        </form>
      )}

      {actions.editingProduct && (
        <form
          className="product-form"
          onSubmit={actions.handleAttributeSubmit}
        >
          <h2>Edit attributes: {actions.editingProduct.name}</h2>

          {renderAttributeFields(actions.editingProduct.categoryId)}

          <button
            type="submit"
            className="button button--primary"
            disabled={actions.saving}
          >
            {actions.saving ? 'Saving...' : 'Save attributes'}
          </button>

          <button type="button" onClick={actions.cancelEditing}>
            Cancel
          </button>
        </form>
      )}

      {loading && <p>Loading products...</p>}

      {!loading && products.length === 0 && (
        <div className="empty-state">
          <h2>No products found</h2>
          <p>Try changing or clearing the filters.</p>
        </div>
      )}

      {!loading && products.length > 0 && (
        <>
          <ProductsTable
            products={products}
            selectedProductIds={selectedProductIds}
            toggleProductSelection={toggleProductSelection}
            toggleCurrentPageSelection={toggleCurrentPageSelection}
            getCategoryName={getCategoryName}
            onEdit={actions.startEditing}
            onRename={actions.startRenaming}
            onChangeCategory={actions.startChangingCategory}
            onActivate={actions.handleActivate}
            onDelete={actions.handleDelete}
            activatingProductId={actions.activatingProductId}
            deletingProductId={actions.deletingProductId}
          />

          {productPage && productPage.totalPages > 0 && (
            <div className="pagination">
              <button
                type="button"
                onClick={() => {
                  const nextParams = new URLSearchParams(searchParams)
                  nextParams.set(
                    'page',
                    String(Math.max(0, currentPage - 1)),
                  )
                  setSearchParams(nextParams)
                }}
                disabled={currentPage === 0}
              >
                Previous
              </button>

              <span>
                Page {productPage.page + 1} of {productPage.totalPages}
                {' · '}
                {productPage.totalElements} products
              </span>

              <button
                type="button"
                onClick={() => {
                  const nextParams = new URLSearchParams(searchParams)
                  nextParams.set(
                    'page',
                    String(
                      Math.min(
                        productPage.totalPages - 1,
                        currentPage + 1,
                      ),
                    ),
                  )
                  setSearchParams(nextParams)
                }}
                disabled={currentPage >= productPage.totalPages - 1}
              >
                Next
              </button>
            </div>
          )}
        </>
      )}
    </div>
  )
}

export default ProductsPage
