
import { apiRequest } from '../lib/api'
import type { Product, ProductAttributeValue } from '../types/product'

export interface ProductPage {
  content: Product[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface ProductSearchParams {
  query?: string
  categoryId?: string
  status?: 'DRAFT' | 'ACTIVE'
  attributeId?: string
  dictionaryValueId?: string
  page?: number
  size?: number
  sortBy?: 'name' | 'updatedAt'
  direction?: 'ASC' | 'DESC'
}

export interface CreateProductRequest {
  ean: string
  name: string
  categoryId: string
  attributeValues: ProductAttributeValue[]
}

export interface UpdateProductAttributeValuesRequest {
  attributeValues: ProductAttributeValue[]
}

export interface ChangeProductCategoryRequest {
  categoryId: string
  attributeValues: ProductAttributeValue[]
}

export interface BulkProductFilter {
  query?: string
  categoryId?: string
  status?: 'DRAFT' | 'ACTIVE'
  attributeId?: string
  dictionaryValueId?: string
}

export interface BulkUpdateProductsRequest {
  selectionMode: 'SELECTED' | 'FILTERED'
  productIds?: string[]
  filters?: BulkProductFilter
  attributeId: string
  values: ProductAttributeValue[]
}

export interface BulkUpdateProductsResponse {
  updatedCount: number
}

export const productService = {
  getAll(params: ProductSearchParams = {}): Promise<ProductPage> {
    const searchParams = new URLSearchParams()

    if (params.query) searchParams.set('query', params.query)
    if (params.categoryId) searchParams.set('categoryId', params.categoryId)
    if (params.status) searchParams.set('status', params.status)
    if (params.attributeId) searchParams.set('attributeId', params.attributeId)

    if (params.dictionaryValueId) {
      searchParams.set('dictionaryValueId', params.dictionaryValueId)
    }

    if (params.page !== undefined) {
      searchParams.set('page', String(params.page))
    }

    if (params.size !== undefined) {
      searchParams.set('size', String(params.size))
    }

    if (params.sortBy) searchParams.set('sortBy', params.sortBy)
    if (params.direction) searchParams.set('direction', params.direction)

    const queryString = searchParams.toString()

    return apiRequest<ProductPage>(
      `/products${queryString ? `?${queryString}` : ''}`,
    )
  },

  getById(id: string): Promise<Product> {
    return apiRequest<Product>(`/products/${id}`)
  },

  create(data: CreateProductRequest): Promise<Product> {
    return apiRequest<Product>('/products', {
      method: 'POST',
      body: JSON.stringify(data),
    })
  },

  updateAttributeValues(
    id: string,
    data: UpdateProductAttributeValuesRequest,
  ): Promise<Product> {
    return apiRequest<Product>(`/products/${id}/attributes`, {
      method: 'PUT',
      body: JSON.stringify(data),
    })
  },

  changeCategory(
    id: string,
    data: ChangeProductCategoryRequest,
  ): Promise<Product> {
    return apiRequest<Product>(`/products/${id}/category`, {
      method: 'PATCH',
      body: JSON.stringify(data),
    })
  },

  rename(id: string, name: string): Promise<Product> {
    return apiRequest<Product>(`/products/${id}/name`, {
      method: 'PATCH',
      body: JSON.stringify({ name }),
    })
  },

  activate(id: string): Promise<Product> {
    return apiRequest<Product>(`/products/${id}/activate`, {
      method: 'POST',
    })
  },

  delete(id: string): Promise<void> {
    return apiRequest<void>(`/products/${id}`, {
      method: 'DELETE',
    })
  },

  getAvailableBulkAttributes(productIds: string[]): Promise<string[]> {
    return apiRequest<string[]>('/products/bulk-update/available-attributes', {
      method: 'POST',
      body: JSON.stringify(productIds),
    })
  },

  bulkUpdate(
    data: BulkUpdateProductsRequest,
  ): Promise<BulkUpdateProductsResponse> {
    return apiRequest<BulkUpdateProductsResponse>('/products/bulk-update', {
      method: 'POST',
      body: JSON.stringify(data),
    })
  },
}
