
import { apiRequest } from '../lib/api'
import type { Category } from '../types/category'

export interface CreateCategoryRequest {
  name: string
  parentId: string | null
}

export const categoryService = {
  getAll(): Promise<Category[]> {
    return apiRequest<Category[]>('/categories')
  },

  create(data: CreateCategoryRequest): Promise<Category> {
    return apiRequest<Category>('/categories', {
      method: 'POST',
      body: JSON.stringify(data),
    })
  },

  assignAttribute(categoryId: string, attributeId: string): Promise<Category> {
    return apiRequest<Category>(`/categories/${categoryId}/attributes`, {
      method: 'POST',
      body: JSON.stringify({ attributeId }),
    })
  },

  rename(categoryId: string, name: string): Promise<Category> {
    return apiRequest<Category>(`/categories/${categoryId}/name`, {
      method: 'PATCH',
      body: JSON.stringify({ name }),
    })
  },
}
