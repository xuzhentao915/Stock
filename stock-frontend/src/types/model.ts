export interface ModelInfo {
  id: number
  modelName: string
  modelType: string
  description: string
  filePath?: string
  version: string
  status: ModelStatusType
  creator: string
  createTime: string
  updateTime: string
}

export const ModelStatus = {
  UNDEPLOYED: 0,
  DEPLOYED: 1,
  OFFLINE: 2
} as const

export type ModelStatusType = typeof ModelStatus[keyof typeof ModelStatus]

export interface ModelUploadForm {
  modelName: string
  modelType: string
  description: string
  version: string
  file: File | null
}

export interface ModelListParams {
  modelType?: string
  status?: number
  page?: number
  pageSize?: number
}