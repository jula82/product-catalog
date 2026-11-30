
import { apiRequest } from '../lib/api'
import type { DictionaryValue } from '../types/dictionaryValue'

export const dictionaryValueService = {
  getAll(dictionaryId: string): Promise<DictionaryValue[]> {
    return apiRequest<DictionaryValue[]>(
      `/dictionaries/${dictionaryId}/values`,
    )
  },

  create(dictionaryId: string, value: string): Promise<DictionaryValue> {
    return apiRequest<DictionaryValue>(
      `/dictionaries/${dictionaryId}/values`,
      {
        method: 'POST',
        body: JSON.stringify({ value }),
      },
    )
  },
}
