
import type { Product } from '../types/product'

type ProductsTableProps = {
  products: Product[]
  selectedProductIds: Set<string>
  toggleProductSelection: (productId: string) => void
  toggleCurrentPageSelection: (checked: boolean) => void
  getCategoryName: (categoryId: string) => string
  onEdit: (product: Product) => void
  onRename: (product: Product) => void
  onChangeCategory: (product: Product) => void
  onActivate: (product: Product) => void
  onDelete: (product: Product) => void
  activatingProductId: string | null
  deletingProductId: string | null
}

function ProductsTable({
  products,
  selectedProductIds,
  toggleProductSelection,
  toggleCurrentPageSelection,
  getCategoryName,
  onEdit,
  onRename,
  onChangeCategory,
  onActivate,
  onDelete,
  activatingProductId,
  deletingProductId,
}: ProductsTableProps) {
  return (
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
              product.completedRequiredAttributes ===
              product.totalRequiredAttributes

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
                <td>
                  {product.categoryPath ||
                    getCategoryName(product.categoryId)}
                </td>

                <td>
                  <span
                    className={
                      isComplete
                        ? 'completeness completeness--complete'
                        : 'completeness completeness--incomplete'
                    }
                  >
                    {product.completedRequiredAttributes}/
                    {product.totalRequiredAttributes}
                  </span>
                </td>

                <td>
                  <span
                    className={`status status--${product.status.toLowerCase()}`}
                  >
                    {product.status}
                  </span>
                </td>

                <td>
                  {new Date(product.modifiedAt).toLocaleString('pl-PL')}
                </td>

                <td>
                  <button type="button" onClick={() => onEdit(product)}>
                    Edit attributes
                  </button>

                  <button type="button" onClick={() => onRename(product)}>
                    Rename
                  </button>

                  <button
                    type="button"
                    onClick={() => onChangeCategory(product)}
                  >
                    Change category
                  </button>

                  {product.status === 'DRAFT' && (
                    <button
                      type="button"
                      onClick={() => onActivate(product)}
                      disabled={activatingProductId === product.id}
                    >
                      {activatingProductId === product.id
                        ? 'Activating...'
                        : 'Activate'}
                    </button>
                  )}

                  <button
                    type="button"
                    onClick={() => onDelete(product)}
                    disabled={deletingProductId === product.id}
                  >
                    {deletingProductId === product.id
                      ? 'Deleting...'
                      : 'Delete'}
                  </button>
                </td>
              </tr>
            )
          })}
        </tbody>
      </table>
    </div>
  )
}

export default ProductsTable
