
import type { FormEvent } from 'react'
import type { useProductsPageData } from '../hooks/useProductsPageData'

type PageData = ReturnType<typeof useProductsPageData>
type Attribute = PageData['attributes'][number]

type BulkEditFormProps = {
  mode: 'SELECTED' | 'FILTERED'
  selectedProductCount: number
  filteredProductCount: number
  attributes: PageData['attributes']
  dictionaryValues: PageData['dictionaryValues']
  bulkAttributeId: string
  setBulkAttributeId: (value: string) => void
  bulkTextValue: string
  setBulkTextValue: (value: string) => void
  bulkNumberValue: string
  setBulkNumberValue: (value: string) => void
  bulkBooleanValue: string
  setBulkBooleanValue: (value: string) => void
  bulkDictionaryValueId: string
  setBulkDictionaryValueId: (value: string) => void
  bulkSaving: boolean
  loadingAvailableAttributes: boolean
  isInvalidFilteredAttribute: boolean
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
  onClose: () => void
}

function BulkEditForm({
  mode,
  selectedProductCount,
  filteredProductCount,
  attributes,
  dictionaryValues,
  bulkAttributeId,
  setBulkAttributeId,
  bulkTextValue,
  setBulkTextValue,
  bulkNumberValue,
  setBulkNumberValue,
  bulkBooleanValue,
  setBulkBooleanValue,
  bulkDictionaryValueId,
  setBulkDictionaryValueId,
  bulkSaving,
  loadingAvailableAttributes,
  isInvalidFilteredAttribute,
  onSubmit,
  onClose,
}: BulkEditFormProps) {
  const selectedAttribute: Attribute | undefined = attributes.find(
    (attribute) => attribute.id === bulkAttributeId,
  )

  function resetValueFields() {
    setBulkTextValue('')
    setBulkNumberValue('')
    setBulkBooleanValue('')
    setBulkDictionaryValueId('')
  }

  const noCommonAttributes =
    mode === 'SELECTED' &&
    !loadingAvailableAttributes &&
    attributes.length === 0

  return (
    <form className="product-form" onSubmit={onSubmit}>
      <h2>
        {mode === 'SELECTED'
          ? `Edit ${selectedProductCount} selected products`
          : `Edit all ${filteredProductCount} filtered products`}
      </h2>

      <label>
        Attribute
        <select
          value={bulkAttributeId}
          onChange={(event) => {
            setBulkAttributeId(event.target.value)
            resetValueFields()
          }}
          required
          disabled={loadingAvailableAttributes || noCommonAttributes}
        >
          <option value="">
            {loadingAvailableAttributes
              ? 'Loading available attributes...'
              : noCommonAttributes
                ? 'No common attributes available'
                : 'Select attribute'}
          </option>

          {attributes.map((attribute) => (
            <option key={attribute.id} value={attribute.id}>
              {attribute.name} ({attribute.type})
            </option>
          ))}
        </select>
      </label>

      {loadingAvailableAttributes && (
        <p>Loading attributes compatible with all selected products...</p>
      )}

      {noCommonAttributes && (
        <p>
          The selected products have no common attributes that can be edited
          together. Select products from compatible categories.
        </p>
      )}

      {selectedAttribute?.type === 'TEXT' && (
        <label>
          New value
          <input
            type="text"
            value={bulkTextValue}
            onChange={(event) => setBulkTextValue(event.target.value)}
            required
          />
        </label>
      )}

      {selectedAttribute?.type === 'NUMBER' && (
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
      )}

      {selectedAttribute?.type === 'BOOLEAN' && (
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
      )}

      {selectedAttribute?.type === 'DICTIONARY' && (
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
            {(dictionaryValues[selectedAttribute.dictionaryId ?? ''] ?? []).map(
              (dictionaryValue) => (
                <option key={dictionaryValue.id} value={dictionaryValue.id}>
                  {dictionaryValue.value}
                </option>
              ),
            )}
          </select>
        </label>
      )}

      {isInvalidFilteredAttribute && (
        <p className="error-message">
          You cannot filter by the same attribute that you are updating.
        </p>
      )}

      <button
        type="submit"
        className="button button--primary"
        disabled={
          bulkSaving ||
          loadingAvailableAttributes ||
          noCommonAttributes ||
          !bulkAttributeId ||
          (mode === 'SELECTED' && selectedProductCount === 0) ||
          isInvalidFilteredAttribute
        }
      >
        {bulkSaving ? 'Updating...' : 'Apply to products'}
      </button>

      <button type="button" onClick={onClose} disabled={bulkSaving}>
        Cancel
      </button>
    </form>
  )
}

export default BulkEditForm
