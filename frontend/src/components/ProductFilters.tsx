
import type { useProductsPageData } from '../hooks/useProductsPageData'

type PageData = ReturnType<typeof useProductsPageData>
type FilterAttribute = PageData['attributes'][number]
type DictionaryValue = NonNullable<
  PageData['dictionaryValues'][string]
>[number]

type ProductFiltersProps = {
  query: string
  selectedCategoryId: string
  selectedStatus: string
  selectedAttributeId: string
  selectedDictionaryValueId: string
  sortBy: 'name' | 'updatedAt'
  direction: 'ASC' | 'DESC'
  categories: PageData['categories']
  dictionaryFilterAttributes: FilterAttribute[]
  availableDictionaryValues: DictionaryValue[]
  updateUrl: (updates: Record<string, string | null>) => void
  onCategoryChange: (categoryId: string) => void
  onClearFilters: () => void
}

function ProductFilters({
  query,
  selectedCategoryId,
  selectedStatus,
  selectedAttributeId,
  selectedDictionaryValueId,
  sortBy,
  direction,
  categories,
  dictionaryFilterAttributes,
  availableDictionaryValues,
  updateUrl,
  onCategoryChange,
  onClearFilters,
}: ProductFiltersProps) {
  return (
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
          onChange={(event) => onCategoryChange(event.target.value)}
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

      <button type="button" onClick={onClearFilters}>
        Clear filters
      </button>
    </section>
  )
}

export default ProductFilters
