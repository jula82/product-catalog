
import { apiRequest } from '../lib/api'
import type { Product, ProductAttributeValue } from '../types/product'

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

export const productService = {
  getAll(): Promise<Product[]> {
    return apiRequest<Product[]>('/products')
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
}
