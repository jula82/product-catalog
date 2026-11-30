
import { apiRequest } from '../lib/api'
import type { Dictionary } from '../types/dictionary'

export interface CreateDictionaryRequest {
  code: string
  name: string
}

export const dictionaryService = {
  getAll(): Promise<Dictionary[]> {
    return apiRequest<Dictionary[]>('/dictionaries')
  },

  create(data: CreateDictionaryRequest): Promise<Dictionary> {
    return apiRequest<Dictionary>('/dictionaries', {
      method: 'POST',
      body: JSON.stringify(data),
    })
  },
}
