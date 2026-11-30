
import { apiRequest } from '../lib/api'
import type { Attribute } from '../types/attribute'

export interface CreateAttributeRequest {
  code: string
  name: string
  type: Attribute['type']
  required: boolean
  multiValue: boolean
  dictionaryId: string | null
}

export interface UpdateAttributeRequest {
  name: string
  type: Attribute['type']
  required: boolean
  multiValue: boolean
  dictionaryId: string | null
}

export const attributeService = {
  getAll(): Promise<Attribute[]> {
    return apiRequest<Attribute[]>('/attributes')
  },

  create(data: CreateAttributeRequest): Promise<Attribute> {
    return apiRequest<Attribute>('/attributes', {
      method: 'POST',
      body: JSON.stringify(data),
    })
  },

  update(id: string, data: UpdateAttributeRequest): Promise<Attribute> {
    return apiRequest<Attribute>(`/attributes/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    })
  },
}
