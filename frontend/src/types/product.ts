
export type ProductStatus = 'DRAFT' | 'ACTIVE'

export interface ProductAttributeValue {
  attributeId: string
  position: number
  textValue: string | null
  numberValue: number | null
  booleanValue: boolean | null
  dictionaryValueId: string | null
}

export interface Product {
  id: string
  ean: string
  name: string
  categoryId: string
  categoryPath: string
  status: ProductStatus
  completedRequiredAttributes: number
  totalRequiredAttributes: number
  attributeValues: ProductAttributeValue[]
  modifiedAt: string
}
