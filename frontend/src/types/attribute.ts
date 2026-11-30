
export type AttributeType = 'TEXT' | 'NUMBER' | 'BOOLEAN' | 'DICTIONARY'

export interface Attribute {
  id: string
  code: string
  name: string
  type: AttributeType
  required: boolean
  multiValue: boolean
  dictionaryId: string | null
}
