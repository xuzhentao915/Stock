import type { ModelInfo, ModelListParams, ModelUploadForm } from '../types/model'

// 模拟数据（如果后端接口未通）
const MOCK_MODELS: ModelInfo[] = [
  {
    id: 1,
    modelName: 'DeepSeek-Stock-V1',
    modelType: 'deep_learning',
    description: '基于LSTM的股票价格预测模型',
    version: '1.0.0',
    status: 1,
    creator: 'Admin',
    createTime: '2026-01-20 10:00:00',
    updateTime: '2026-01-22 14:30:00'
  },
  {
    id: 2,
    modelName: 'XGBoost-Trend',
    modelType: 'machine_learning',
    description: '基于XGBoost的趋势分类模型',
    version: '2.1.0',
    status: 0,
    creator: 'DataScientist',
    createTime: '2026-01-23 09:15:00',
    updateTime: '2026-01-23 09:15:00'
  }
]

// 延迟函数模拟网络请求
const delay = (ms: number) => new Promise(resolve => setTimeout(resolve, ms))

export const modelService = {
  /**
   * 获取模型列表
   */
  async getModelList(params: ModelListParams): Promise<{ data: ModelInfo[], total: number }> {
    // 实际对接后端：
    // const res = await axios.get(`${BASE_URL}/list`, { params })
    // return res.data
    
    // Mock 实现
    await delay(500)
    let filtered = [...MOCK_MODELS]
    if (params.status !== undefined && params.status !== -1) {
      filtered = filtered.filter(m => m.status === params.status)
    }
    return { data: filtered, total: filtered.length }
  },

  /**
   * 上传模型
   */
  async uploadModel(form: ModelUploadForm): Promise<any> {
    // 实际对接后端：
    // const formData = new FormData()
    // formData.append('file', form.file!)
    // formData.append('modelName', form.modelName)
    // formData.append('modelType', form.modelType)
    // formData.append('description', form.description)
    // formData.append('version', form.version)
    // return axios.post(`${BASE_URL}/upload`, formData)

    // Mock 实现
    await delay(1000)
    const newModel: ModelInfo = {
      id: Date.now(),
      modelName: form.modelName,
      modelType: form.modelType,
      description: form.description,
      version: form.version,
      status: 0,
      creator: 'Admin',
      createTime: new Date().toLocaleString(),
      updateTime: new Date().toLocaleString()
    }
    MOCK_MODELS.unshift(newModel)
    return { code: 200, message: '上传成功' }
  },

  /**
   * 部署模型
   */
  async deployModel(id: number): Promise<any> {
    // return axios.post(`${BASE_URL}/deploy/${id}`)
    
    // Mock
    await delay(500)
    const model = MOCK_MODELS.find(m => m.id === id)
    if (model) model.status = 1
    return { code: 200, message: '部署成功' }
  },

  /**
   * 下架模型
   */
  async undeployModel(id: number): Promise<any> {
    // return axios.post(`${BASE_URL}/undeploy/${id}`)
    
    // Mock
    await delay(500)
    const model = MOCK_MODELS.find(m => m.id === id)
    if (model) model.status = 2
    return { code: 200, message: '下架成功' }
  },

  /**
   * 删除模型
   */
  async deleteModel(id: number): Promise<any> {
    // return axios.delete(`${BASE_URL}/${id}`)
    
    // Mock
    await delay(500)
    const index = MOCK_MODELS.findIndex(m => m.id === id)
    if (index !== -1) MOCK_MODELS.splice(index, 1)
    return { code: 200, message: '删除成功' }
  }
}
