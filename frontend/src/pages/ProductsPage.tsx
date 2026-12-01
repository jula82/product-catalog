
import { useCallback, useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { attributeService } from '../services/attributeService'
import { categoryService } from '../services/categoryService'
import { dictionaryValueService } from '../services/dictionaryValueService'
import type {
  BulkUpdateProductsRequest,
  ProductPage,
  ProductSearchParams
} from '../services/productService'
import { productService } from '../services/productService'
import type { Attribute } from '../types/attribute'
import type { Category } from '../types/category'
import type { DictionaryValue } from '../types/dictionaryValue'
import type { Product, ProductAttributeValue } from '../types/product'

const PAGE_SIZE = 50

function ProductsPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const urlParams = searchParams.toString()

  const query = searchParams.get('query') ?? ''
  const selectedCategoryId = searchParams.get('categoryId') ?? ''
  const statusParam = searchParams.get('status') ?? ''
  const selectedStatus =
    statusParam === 'DRAFT' || statusParam === 'ACTIVE' ? statusParam : ''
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

  const [products, setProducts] = useState<Product[]>([])
  const [productPage, setProductPage] = useState<ProductPage | null>(null)

  const [categories, setCategories] = useState<Category[]>([])
  const [attributes, setAttributes] = useState<Attribute[]>([])
  const [dictionaryValues, setDictionaryValues] = useState<
    Record<string, DictionaryValue[]>
  >({})

  const [newDictionaryValues, setNewDictionaryValues] = useState<
    Record<string, string>
  >({})
  const [addingDictionaryId, setAddingDictionaryId] = useState<string | null>(
    null,
  )
  const [dictionaryValueErrors, setDictionaryValueErrors] = useState<
    Record<string, string>
  >({})

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [showForm, setShowForm] = useState(false)
  const [saving, setSaving] = useState(false)
  const [activatingProductId, setActivatingProductId] = useState<string | null>(null)
  const [deletingProductId, setDeletingProductId] = useState<string | null>(null)

  const [renamingProduct, setRenamingProduct] = useState<Product | null>(null)
  const [newProductName, setNewProductName] = useState('')

  const [changingCategoryProduct, setChangingCategoryProduct] =
    useState<Product | null>(null)
  const [newCategoryId, setNewCategoryId] = useState('')

  const [name, setName] = useState('')
  const [ean, setEan] = useState('')
  const [categoryId, setCategoryId] = useState('')

  const [editingProduct, setEditingProduct] = useState<Product | null>(null)
  const [attributeValues, setAttributeValues] = useState<ProductAttributeValue[]>([])

  // Bulk edit state
  const [selectedProductIds, setSelectedProductIds] = useState<Set<string>>(
    new Set(),
  )
  const [bulkEditMode, setBulkEditMode] = useState<
    'SELECTED' | 'FILTERED' | null
  >(null)
  const [bulkAttributeId, setBulkAttributeId] = useState('')
  const [bulkTextValue, setBulkTextValue] = useState('')
  const [bulkNumberValue, setBulkNumberValue] = useState('')
  const [bulkBooleanValue, setBulkBooleanValue] = useState('')
  const [bulkDictionaryValueId, setBulkDictionaryValueId] = useState('')
  const [bulkSaving, setBulkSaving] = useState(false)
  const [bulkMessage, setBulkMessage] = useState<string | null>(null)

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

  const loadData = useCallback(async () => {
    const params = new URLSearchParams(urlParams)
    const page = Math.max(
      0,
      Number.parseInt(params.get('page') ?? '0', 10) || 0,
    )

    const status = params.get('status')
    const sort = params.get('sortBy')
    const sortDirection = params.get('direction')

    try {
      setLoading(true)
      setError(null)

      const [productsData, categoriesData, attributesData] =
        await Promise.all([
          productService.getAll({
            query: params.get('query') || undefined,
            categoryId: params.get('categoryId') || undefined,
            status:
              status === 'DRAFT' || status === 'ACTIVE'
                ? status
                : undefined,
            attributeId: params.get('attributeId') || undefined,
            dictionaryValueId:
              params.get('dictionaryValueId') || undefined,
            page,
            size: PAGE_SIZE,
            sortBy: sort === 'name' ? 'name' : 'updatedAt',
            direction: sortDirection === 'ASC' ? 'ASC' : 'DESC',
          }),
          categoryService.getAll(),
          attributeService.getAll(),
        ])

      setProducts(productsData.content)
      setProductPage(productsData)
      setCategories(categoriesData)
      setAttributes(attributesData)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load data.')
    } finally {
      setLoading(false)
    }
  }, [urlParams])

  useEffect(() => {
    void loadData()
  }, [loadData])

  useEffect(() => {
    async function loadDictionaryValues() {
      const dictionaryIds = [
        ...new Set(
          attributes
            .filter(
              (attribute) =>
                attribute.type === 'DICTIONARY' && attribute.dictionaryId,
            )
            .map((attribute) => attribute.dictionaryId!),
        ),
      ]

      const entries = await Promise.all(
        dictionaryIds.map(async (dictionaryId) => {
          const response =
            await dictionaryValueService.getAll(dictionaryId)

          return [dictionaryId, response] as const
        }),
      )

      setDictionaryValues(Object.fromEntries(entries))
    }

    if (attributes.length > 0) {
      void loadDictionaryValues().catch(() => {
        setError('Failed to load dictionary values.')
      })
    }
  }, [attributes])

  function getCategoryName(id: string): string {
    return categories.find((category) => category.id === id)?.name
      ?? 'Unknown category'
  }

  function getEffectiveAttributeIds(selectedCategoryId: string): Set<string> {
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

  function getProductAttributes(selectedCategoryId: string): Attribute[] {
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

  function getAttributeValues(attributeId: string): ProductAttributeValue[] {
    const values = attributeValues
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
    setAttributeValues((current) => {
      const existing = current.find(
        (item) =>
          item.attributeId === attributeId &&
          item.position === position,
      )

      const base = existing ?? createEmptyAttributeValue(attributeId, position)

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
    setAttributeValues((current) => {
      const values = current.filter(
        (item) => item.attributeId === attributeId,
      )

      const nextPosition = values.length > 0
        ? Math.max(...values.map((item) => item.position)) + 1
        : 0

      return [
        ...current,
        createEmptyAttributeValue(attributeId, nextPosition),
      ]
    })
  }

  function removeAttributeValue(attributeId: string, position: number) {
    setAttributeValues((current) =>
      current.filter(
        (item) =>
          !(
            item.attributeId === attributeId &&
            item.position === position
          ),
      ),
    )
  }

  function startEditing(product: Product) {
    setEditingProduct(product)
    setAttributeValues(product.attributeValues)
    setChangingCategoryProduct(null)
    setRenamingProduct(null)
    setError(null)
  }

  function cancelEditing() {
    setEditingProduct(null)
    setAttributeValues([])
  }

  async function handleAttributeSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!editingProduct) return

    try {
      setSaving(true)
      setError(null)

      const valuesToSave = attributeValues.filter((value) => {
        const attribute = attributes.find(
          (item) => item.id === value.attributeId,
        )

        if (!attribute) return false

        switch (attribute.type) {
          case 'TEXT':
            return value.textValue !== null && value.textValue.trim() !== ''
          case 'NUMBER':
            return value.numberValue !== null
          case 'BOOLEAN':
            return value.booleanValue !== null
          case 'DICTIONARY':
            return value.dictionaryValueId !== null
        }
      })

      await productService.updateAttributeValues(editingProduct.id, {
        attributeValues: valuesToSave,
      })

      cancelEditing()
      await loadData()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to update attributes.')
    } finally {
      setSaving(false)
    }
  }

  function startRenaming(product: Product) {
    setRenamingProduct(product)
    setNewProductName(product.name)
    setEditingProduct(null)
    setChangingCategoryProduct(null)
    setError(null)
  }

  function cancelRenaming() {
    setRenamingProduct(null)
    setNewProductName('')
  }

  async function handleRename(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!renamingProduct) return

    try {
      setSaving(true)
      setError(null)

      await productService.rename(
        renamingProduct.id,
        newProductName.trim(),
      )

      cancelRenaming()
      await loadData()
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'Failed to rename product.',
      )
    } finally {
      setSaving(false)
    }
  }

  function startChangingCategory(product: Product) {
    setChangingCategoryProduct(product)
    setNewCategoryId('')
    setAttributeValues(product.attributeValues)
    setEditingProduct(null)
    setRenamingProduct(null)
    setError(null)
  }

  function cancelChangingCategory() {
    setChangingCategoryProduct(null)
    setNewCategoryId('')
    setAttributeValues([])
  }

  async function handleChangeCategory(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()

    if (!changingCategoryProduct || !newCategoryId) return

    try {
      setSaving(true)
      setError(null)

      const valuesToSave = attributeValues.filter((value) => {
        const attribute = attributes.find(
          (item) => item.id === value.attributeId,
        )

        if (!attribute) return false

        switch (attribute.type) {
          case 'TEXT':
            return value.textValue !== null && value.textValue.trim() !== ''
          case 'NUMBER':
            return value.numberValue !== null
          case 'BOOLEAN':
            return value.booleanValue !== null
          case 'DICTIONARY':
            return value.dictionaryValueId !== null
        }
      })

      await productService.changeCategory(changingCategoryProduct.id, {
        categoryId: newCategoryId,
        attributeValues: valuesToSave,
      })

      cancelChangingCategory()
      await loadData()
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'Failed to change product category.',
      )
    } finally {
      setSaving(false)
    }
  }

  async function handleActivate(product: Product) {
    try {
      setActivatingProductId(product.id)
      setError(null)

      await productService.activate(product.id)

      await loadData()
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Failed to activate product.',
      )
    } finally {
      setActivatingProductId(null)
    }
  }

  async function handleDelete(product: Product) {
    const confirmed = window.confirm(
      `Are you sure you want to delete "${product.name}"? This action cannot be undone.`,
    )

    if (!confirmed) return

    try {
      setDeletingProductId(product.id)
      setError(null)

      await productService.delete(product.id)

      setSelectedProductIds((current) => {
        const next = new Set(current)
        next.delete(product.id)
        return next
      })

      await loadData()
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'Failed to delete product.',
      )
    } finally {
      setDeletingProductId(null)
    }
  }

  async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()

    try {
      setSaving(true)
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
      setError(err instanceof Error ? err.message : 'Failed to create product.')
    } finally {
      setSaving(false)
    }
  }

  // Bulk edit

  function toggleProductSelection(productId: string) {
    setSelectedProductIds((current) => {
      const next = new Set(current)

      if (next.has(productId)) {
        next.delete(productId)
      } else {
        next.add(productId)
      }

      return next
    })
  }

  function toggleCurrentPageSelection(checked: boolean) {
    setSelectedProductIds((current) => {
      const next = new Set(current)

      products.forEach((product) => {
        if (checked) {
          next.add(product.id)
        } else {
          next.delete(product.id)
        }
      })

      return next
    })
  }

  function getCurrentBulkFilters(): ProductSearchParams {
    return {
      query: query || undefined,
      categoryId: selectedCategoryId || undefined,
      status: selectedStatus || undefined,
      attributeId: selectedAttributeId || undefined,
      dictionaryValueId: selectedDictionaryValueId || undefined,
    }
  }

  function getBulkAttributeValue(): ProductAttributeValue | null {
    const attribute = attributes.find(
      (item) => item.id === bulkAttributeId,
    )

    if (!attribute) return null

    const value: ProductAttributeValue = {
      attributeId: attribute.id,
      position: 0,
      textValue: null,
      numberValue: null,
      booleanValue: null,
      dictionaryValueId: null,
    }

    switch (attribute.type) {
      case 'TEXT':
        if (!bulkTextValue.trim()) return null
        value.textValue = bulkTextValue.trim()
        break

      case 'NUMBER':
        if (bulkNumberValue.trim() === '') return null

        if (!Number.isFinite(Number(bulkNumberValue))) {
          throw new Error('Enter a valid number.')
        }

        value.numberValue = Number(bulkNumberValue)
        break

      case 'BOOLEAN':
        if (bulkBooleanValue === '') return null
        value.booleanValue = bulkBooleanValue === 'true'
        break

      case 'DICTIONARY':
        if (!bulkDictionaryValueId) return null
        value.dictionaryValueId = bulkDictionaryValueId
        break
    }

    return value
  }

  function openBulkEdit(mode: 'SELECTED' | 'FILTERED') {
    setBulkEditMode(mode)
    setBulkAttributeId('')
    setBulkTextValue('')
    setBulkNumberValue('')
    setBulkBooleanValue('')
    setBulkDictionaryValueId('')
    setBulkMessage(null)
    setError(null)
  }

  function closeBulkEdit() {
    setBulkEditMode(null)
    setBulkAttributeId('')
    setBulkTextValue('')
    setBulkNumberValue('')
    setBulkBooleanValue('')
    setBulkDictionaryValueId('')
  }

  async function handleBulkUpdate(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()

    if (!bulkEditMode || !bulkAttributeId) {
      setError('Select an attribute.')
      return
    }

    try {
      const value = getBulkAttributeValue()

      if (!value) {
        setError('Enter or select a value for the attribute.')
        return
      }

      if (
        bulkEditMode === 'SELECTED' &&
        selectedProductIds.size === 0
      ) {
        setError('Select at least one product.')
        return
      }

      if (
        bulkEditMode === 'FILTERED' &&
        selectedAttributeId === bulkAttributeId
      ) {
        setError(
          'You cannot filter by the same attribute that you are updating.',
        )
        return
      }

      const request: BulkUpdateProductsRequest = {
        selectionMode: bulkEditMode,
        attributeId: bulkAttributeId,
        values: [value],
        ...(bulkEditMode === 'SELECTED'
          ? { productIds: Array.from(selectedProductIds) }
          : { filters: getCurrentBulkFilters() }),
      }

      setBulkSaving(true)
      setError(null)
      setBulkMessage(null)

      const result = await productService.bulkUpdate(request)

      setSelectedProductIds(new Set())
      closeBulkEdit()

      await loadData()

      setBulkMessage(
        `Bulk update completed. Updated products: ${result.updatedCount}.`,
      )
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Failed to update products.',
      )
    } finally {
      setBulkSaving(false)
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
      {bulkMessage && <p className="success-message">{bulkMessage}</p>}

      <section className="product-filters">
        <label>
          Search name or EAN
          <input
            type="search"
            value={query}
            onChange={(event) =>
              updateUrl({ query: event.target.value || null })
            }
            placeholder="Search products..."
          />
        </label>

        <label>
          Category
          <select
            value={selectedCategoryId}
            onChange={(event) => {
              const nextCategoryId = event.target.value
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
          >
            <option value="">All categories</option>
            {categories.map((category) => (
              <option key={category.id} value={category.id}>
                {category.name}
              </option>
            ))}
          </select>
        </label>

        <label>
          Status
          <select
            value={selectedStatus}
            onChange={(event) =>
              updateUrl({ status: event.target.value || null })
            }
          >
            <option value="">All statuses</option>
            <option value="DRAFT">Draft</option>
            <option value="ACTIVE">Active</option>
          </select>
        </label>

        <label>
          Dictionary attribute
          <select
            value={selectedAttributeId}
            onChange={(event) =>
              updateUrl({
                attributeId: event.target.value || null,
                dictionaryValueId: null,
              })
            }
          >
            <option value="">All attributes</option>
            {dictionaryFilterAttributes.map((attribute) => (
              <option key={attribute.id} value={attribute.id}>
                {attribute.name}
              </option>
            ))}
          </select>
        </label>

        <label>
          Attribute value
          <select
            value={selectedDictionaryValueId}
            onChange={(event) =>
              updateUrl({
                dictionaryValueId: event.target.value || null,
              })
            }
            disabled={!selectedAttributeId}
          >
            <option value="">All values</option>
            {availableDictionaryValues.map((value) => (
              <option key={value.id} value={value.id}>
                {value.value}
              </option>
            ))}
          </select>
        </label>

        <label>
          Sort by
          <select
            value={sortBy}
            onChange={(event) =>
              updateUrl({ sortBy: event.target.value })
            }
          >
            <option value="updatedAt">Last modified</option>
            <option value="name">Product name</option>
          </select>
        </label>

        <label>
          Direction
          <select
            value={direction}
            onChange={(event) =>
              updateUrl({ direction: event.target.value })
            }
          >
            <option value="DESC">Descending</option>
            <option value="ASC">Ascending</option>
          </select>
        </label>

        <button
          type="button"
          onClick={() => {
            setSearchParams(new URLSearchParams(), { replace: true })
            setSelectedProductIds(new Set())
          }}
        >
          Clear filters
        </button>
      </section>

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
            onClick={() => openBulkEdit('SELECTED')}
          >
            Edit selected
          </button>

          <button
            type="button"
            disabled={!productPage || productPage.totalElements === 0}
            onClick={() => openBulkEdit('FILTERED')}
          >
            Edit all filtered results ({productPage?.totalElements ?? 0})
          </button>
        </section>
      )}

      {bulkEditMode && (
        <form className="product-form" onSubmit={handleBulkUpdate}>
          <h2>
            {bulkEditMode === 'SELECTED'
              ? `Edit ${selectedProductIds.size} selected products`
              : `Edit all ${productPage?.totalElements ?? 0} filtered products`}
          </h2>

          <label>
            Attribute
            <select
              value={bulkAttributeId}
              onChange={(event) => {
                setBulkAttributeId(event.target.value)
                setBulkTextValue('')
                setBulkNumberValue('')
                setBulkBooleanValue('')
                setBulkDictionaryValueId('')
              }}
              required
            >
              <option value="">Select attribute</option>
              {attributes.map((attribute) => (
                <option key={attribute.id} value={attribute.id}>
                  {attribute.name} ({attribute.type})
                </option>
              ))}
            </select>
          </label>

          {(() => {
            const attribute = attributes.find(
              (item) => item.id === bulkAttributeId,
            )

            if (!attribute) return null

            if (attribute.type === 'TEXT') {
              return (
                <label>
                  New value
                  <input
                    type="text"
                    value={bulkTextValue}
                    onChange={(event) => setBulkTextValue(event.target.value)}
                    required
                  />
                </label>
              )
            }

            if (attribute.type === 'NUMBER') {
              return (
                <label>
                  New value
                  <input
                    type="number"
                    step="any"
                    value={bulkNumberValue}
                    onChange={(event) => setBulkNumberValue(event.target.value)}
                    required
                  />
                </label>
              )
            }

            if (attribute.type === 'BOOLEAN') {
              return (
                <label>
                  New value
                  <select
                    value={bulkBooleanValue}
                    onChange={(event) => setBulkBooleanValue(event.target.value)}
                    required
                  >
                    <option value="">Select value</option>
                    <option value="true">True</option>
                    <option value="false">False</option>
                  </select>
                </label>
              )
            }

            if (attribute.type === 'DICTIONARY') {
              return (
                <label>
                  New dictionary value
                  <select
                    value={bulkDictionaryValueId}
                    onChange={(event) =>
                      setBulkDictionaryValueId(event.target.value)
                    }
                    required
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
                </label>
              )
            }

            return null
          })()}

          {bulkEditMode === 'FILTERED' &&
            bulkAttributeId !== '' &&
            bulkAttributeId === selectedAttributeId && (
              <p className="error-message">
                You cannot filter by the same attribute that you are updating.
              </p>
            )}

          <button
            type="submit"
            className="button button--primary"
            disabled={
              bulkSaving ||
              !bulkAttributeId ||
              (bulkEditMode === 'SELECTED' && selectedProductIds.size === 0) ||
              (bulkEditMode === 'FILTERED' &&
                bulkAttributeId === selectedAttributeId)
            }
          >
            {bulkSaving ? 'Updating...' : 'Apply to products'}
          </button>

          <button
            type="button"
            onClick={closeBulkEdit}
            disabled={bulkSaving}
          >
            Cancel
          </button>
        </form>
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

          <button type="submit" className="button button--primary" disabled={saving}>
            {saving ? 'Saving...' : 'Create product'}
          </button>
        </form>
      )}

      {renamingProduct && (
        <form className="product-form" onSubmit={handleRename}>
          <h2>Rename product: {renamingProduct.name}</h2>

          <label>
            New product name
            <input
              type="text"
              value={newProductName}
              onChange={(event) => setNewProductName(event.target.value)}
              maxLength={255}
              required
            />
          </label>

          <button
            type="submit"
            className="button button--primary"
            disabled={saving || !newProductName.trim()}
          >
            {saving ? 'Saving...' : 'Save name'}
          </button>

          <button type="button" onClick={cancelRenaming}>
            Cancel
          </button>
        </form>
      )}

      {changingCategoryProduct && (
        <form className="product-form" onSubmit={handleChangeCategory}>
          <h2>Change category: {changingCategoryProduct.name}</h2>

          <label>
            New category
            <select
              value={newCategoryId}
              onChange={(event) => {
                const selectedId = event.target.value

                setNewCategoryId(selectedId)

                setAttributeValues((current) =>
                  selectedId
                    ? prepareAttributeValuesForCategory(selectedId, current)
                    : [],
                )
              }}
              required
            >
              <option value="">Select category</option>
              {categories
                .filter((category) => category.id !== changingCategoryProduct.categoryId)
                .map((category) => (
                  <option key={category.id} value={category.id}>
                    {category.name}
                  </option>
                ))}
            </select>
          </label>

          {newCategoryId && renderAttributeFields(newCategoryId)}

          <button
            type="submit"
            className="button button--primary"
            disabled={saving || !newCategoryId}
          >
            {saving ? 'Saving...' : 'Save category'}
          </button>

          <button type="button" onClick={cancelChangingCategory}>
            Cancel
          </button>
        </form>
      )}

      {editingProduct && (
        <form className="product-form" onSubmit={handleAttributeSubmit}>
          <h2>Edit attributes: {editingProduct.name}</h2>

          {renderAttributeFields(editingProduct.categoryId)}

          <button type="submit" className="button button--primary" disabled={saving}>
            {saving ? 'Saving...' : 'Save attributes'}
          </button>

          <button type="button" onClick={cancelEditing}>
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
          <div className="table-container">
            <table className="products-table">
              <thead>
                <tr>
                  <th>
                    <input
                      type="checkbox"
                      aria-label="Select all products on this page"
                      checked={
                        products.length > 0 &&
                        products.every((product) =>
                          selectedProductIds.has(product.id),
                        )
                      }
                      onChange={(event) =>
                        toggleCurrentPageSelection(event.target.checked)
                      }
                    />
                  </th>
                  <th>Product name</th>
                  <th>EAN</th>
                  <th>Category</th>
                  <th>Completeness</th>
                  <th>Status</th>
                  <th>Last modified</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>
                {products.map((product) => {
                  const isComplete =
                    product.completedRequiredAttributes === product.totalRequiredAttributes

                  return (
                    <tr key={product.id}>
                      <td>
                        <input
                          type="checkbox"
                          aria-label={`Select ${product.name}`}
                          checked={selectedProductIds.has(product.id)}
                          onChange={() => toggleProductSelection(product.id)}
                        />
                      </td>
                      <td className="product-name">{product.name}</td>
                      <td>{product.ean}</td>
                      <td>{product.categoryPath || getCategoryName(product.categoryId)}</td>
                      <td>
                        <span
                          className={
                            isComplete
                              ? 'completeness completeness--complete'
                              : 'completeness completeness--incomplete'
                          }
                        >
                          {product.completedRequiredAttributes}/{product.totalRequiredAttributes}
                        </span>
                      </td>
                      <td>
                        <span className={`status status--${product.status.toLowerCase()}`}>
                          {product.status}
                        </span>
                      </td>
                      <td>{new Date(product.modifiedAt).toLocaleString('pl-PL')}</td>
                      <td>
                        <button type="button" onClick={() => startEditing(product)}>
                          Edit attributes
                        </button>

                        <button type="button" onClick={() => startRenaming(product)}>
                          Rename
                        </button>

                        <button
                          type="button"
                          onClick={() => startChangingCategory(product)}
                        >
                          Change category
                        </button>

                        {product.status === 'DRAFT' && (
                          <button
                            type="button"
                            onClick={() => handleActivate(product)}
                            disabled={activatingProductId === product.id}
                          >
                            {activatingProductId === product.id
                              ? 'Activating...'
                              : 'Activate'}
                          </button>
                        )}

                        <button
                          type="button"
                          onClick={() => handleDelete(product)}
                          disabled={deletingProductId === product.id}
                        >
                          {deletingProductId === product.id ? 'Deleting...' : 'Delete'}
                        </button>
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>

          {productPage && productPage.totalPages > 0 && (
            <div className="pagination">
              <button
                type="button"
                onClick={() => {
                  const nextParams = new URLSearchParams(searchParams)
                  nextParams.set('page', String(Math.max(0, currentPage - 1)))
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
                    String(Math.min(productPage.totalPages - 1, currentPage + 1)),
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
