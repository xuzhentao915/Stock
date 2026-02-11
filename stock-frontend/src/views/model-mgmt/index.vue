<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { UploadInstance, UploadProps, UploadUserFile, FormInstance } from 'element-plus'
import { modelService } from '../../services/model'
import { ModelStatus } from '../../types/model'
import type { ModelInfo, ModelUploadForm } from '../../types/model'

// --- 状态管理 ---
const loading = ref(false)
const tableData = ref<ModelInfo[]>([])
const searchQuery = ref('')
const filterStatus = ref<number>(-1) // -1: All, 1: Deployed, 0: Undeployed, 2: Offline
const dialogVisible = ref(false)
const submitLoading = ref(false)

// 表单引用
const formRef = ref<FormInstance>()
const uploadRef = ref<UploadInstance>()

// 上传表单数据
const uploadForm = reactive<ModelUploadForm>({
  modelName: '',
  modelType: '',
  description: '',
  version: '',
  file: null
})

// 文件列表
const fileList = ref<UploadUserFile[]>([])

// 校验规则
const rules = {
  modelName: [{ required: true, message: '请输入模型名称', trigger: 'blur' }],
  modelType: [{ required: true, message: '请选择模型类型', trigger: 'change' }],
  version: [{ required: true, message: '请输入版本号', trigger: 'blur' }],
  file: [{ required: true, message: '请上传模型文件', trigger: 'change' }]
}

// --- 计算属性 ---
const filteredData = computed(() => {
  let data = tableData.value
  
  // 状态筛选
  if (filterStatus.value !== -1) {
    data = data.filter(m => m.status === filterStatus.value)
  }
  
  // 搜索筛选
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase()
    data = data.filter(m => 
      m.modelName.toLowerCase().includes(q) || 
      m.description.toLowerCase().includes(q)
    )
  }
  
  return data
})

const stats = computed(() => {
  const total = tableData.value.length
  const deployed = tableData.value.filter(m => m.status === ModelStatus.DEPLOYED).length
  const offline = tableData.value.filter(m => m.status === ModelStatus.OFFLINE).length
  const undeployed = tableData.value.filter(m => m.status === ModelStatus.UNDEPLOYED).length
  return { total, deployed, offline, undeployed }
})

const menuItems = computed(() => [
  { label: '所有模型', value: -1, icon: 'Files', count: stats.value.total },
  { label: '运行中', value: 1, icon: 'VideoPlay', count: stats.value.deployed, color: '#67C23A' },
  { label: '未部署', value: 0, icon: 'Box', count: stats.value.undeployed, color: '#909399' },
  { label: '已下架', value: 2, icon: 'VideoPause', count: stats.value.offline, color: '#E6A23C' }
])

// --- API 方法 ---
onMounted(() => {
  fetchData()
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await modelService.getModelList({
      status: undefined // 获取全部，前端过滤
    })
    tableData.value = res.data
  } catch (error) {
    ElMessage.error('获取模型列表失败')
  } finally {
    loading.value = false
  }
}

// --- 操作处理 ---
const openUploadDialog = () => {
  dialogVisible.value = true
  if (formRef.value) formRef.value.resetFields()
  fileList.value = []
  Object.assign(uploadForm, {
    modelName: '',
    modelType: '',
    description: '',
    version: '',
    file: null
  })
}

const handleFileChange: UploadProps['onChange'] = (file) => {
  fileList.value = [file]
  uploadForm.file = file.raw || null
  if (formRef.value) formRef.value.validateField('file')
}

const handleExceed: UploadProps['onExceed'] = (files) => {
  uploadRef.value!.clearFiles()
  const file = files[0] as UploadUserFile
  if (file.raw) uploadRef.value!.handleStart(file.raw)
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (!uploadForm.file) {
        ElMessage.warning('请选择文件')
        return
      }
      submitLoading.value = true
      try {
        await modelService.uploadModel(uploadForm)
        ElMessage.success('模型上传成功')
        dialogVisible.value = false
        fetchData()
      } catch (error) {
        ElMessage.error('上传失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDeploy = async (row: ModelInfo) => {
  try {
    await modelService.deployModel(row.id)
    ElMessage.success(`模型 ${row.modelName} 部署成功`)
    fetchData()
  } catch (error) {
    ElMessage.error('部署失败')
  }
}

const handleUndeploy = async (row: ModelInfo) => {
  try {
    await modelService.undeployModel(row.id)
    ElMessage.success(`模型 ${row.modelName} 已下架`)
    fetchData()
  } catch (error) {
    ElMessage.error('下架失败')
  }
}

const handleDelete = (row: ModelInfo) => {
  ElMessageBox.confirm(
    `确定要删除模型 "${row.modelName}" 吗？`,
    '警告',
    { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await modelService.deleteModel(row.id)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 辅助函数
const getStatusTag = (status: number) => {
  switch (status) {
    case ModelStatus.DEPLOYED: return 'success'
    case ModelStatus.UNDEPLOYED: return 'info'
    case ModelStatus.OFFLINE: return 'warning'
    default: return 'info'
  }
}

const getStatusLabel = (status: number) => {
  switch (status) {
    case ModelStatus.DEPLOYED: return '已部署'
    case ModelStatus.UNDEPLOYED: return '未部署'
    case ModelStatus.OFFLINE: return '已下架'
    default: return '未知'
  }
}
</script>

<template>
  <div class="model-workspace-container">
    <div class="workspace-card">
      
      <!-- 左侧边栏：过滤器与统计 -->
      <div class="workspace-sidebar">
        <div class="sidebar-header">
          <div class="sidebar-title">模型仓库</div>
          <el-button type="primary" class="add-btn" @click="openUploadDialog">
            <el-icon><Plus /></el-icon> 新建模型
          </el-button>
        </div>

        <div class="sidebar-menu">
          <div class="menu-group-label">视图过滤器</div>
          <div 
            v-for="item in menuItems" 
            :key="item.value"
            class="menu-item"
            :class="{ active: filterStatus === item.value }"
            @click="filterStatus = item.value"
          >
            <div class="menu-item-left">
              <el-icon class="menu-icon" :style="{ color: item.color || 'inherit' }"><component :is="item.icon" /></el-icon>
              <span>{{ item.label }}</span>
            </div>
            <div class="count-badge" :class="{ 'active-badge': filterStatus === item.value }">{{ item.count }}</div>
          </div>
        </div>

        <div class="sidebar-footer">
          <div class="storage-info">
            <div class="storage-label">存储空间 (Mock)</div>
            <el-progress :percentage="45" :stroke-width="6" :show-text="false" color="#409EFF" />
            <div class="storage-value">4.5 GB / 10 GB</div>
          </div>
        </div>
      </div>

      <!-- 右侧内容区 -->
      <div class="workspace-main">
        <div class="main-header">
          <div class="header-title">
            <h2>模型列表</h2>
            <span class="header-count">{{ filteredData.length }} 个项目</span>
          </div>
          <div class="header-actions">
            <el-input
              v-model="searchQuery"
              placeholder="搜索模型名称..."
              class="search-input"
              clearable
            >
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <el-button icon="Refresh" circle plain @click="fetchData" />
          </div>
        </div>

        <div class="table-container">
          <el-table
            v-loading="loading"
            :data="filteredData"
            style="width: 100%; height: 100%"
            :header-cell-style="{ background: 'var(--bg-card)', borderBottom: '1px solid var(--border-color)', color: 'var(--text-regular)', height: '56px' }"
            :row-style="{ height: '64px' }"
          >
            <el-table-column prop="modelName" label="模型信息" min-width="240">
              <template #default="{ row }">
                <div class="model-cell">
                  <div class="model-icon-box" :class="{ 'online': row.status === 1 }">
                    <el-icon><Cpu /></el-icon>
                  </div>
                  <div class="model-info">
                    <div class="name">{{ row.modelName }}</div>
                    <div class="desc">{{ row.description }}</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            
            <el-table-column prop="version" label="版本" width="100">
              <template #default="{ row }">
                <span class="version-text">v{{ row.version }}</span>
              </template>
            </el-table-column>
            
            <el-table-column prop="modelType" label="类型" width="140">
               <template #default="{ row }">
                 <el-tag effect="plain" type="info" size="small" round>{{ row.modelType }}</el-tag>
               </template>
            </el-table-column>
            
            <el-table-column prop="status" label="状态" width="120">
              <template #default="{ row }">
                <div class="status-badge" :class="`status-${getStatusTag(row.status)}`">
                  <span class="dot"></span>
                  {{ getStatusLabel(row.status) }}
                </div>
              </template>
            </el-table-column>
            
            <el-table-column prop="updateTime" label="更新时间" width="180">
              <template #default="{ row }">
                <span class="time-text">{{ row.updateTime }}</span>
              </template>
            </el-table-column>
            
            <el-table-column label="操作" width="180" fixed="right" align="right">
              <template #default="{ row }">
                <div class="ops-group">
                  <el-tooltip content="部署" v-if="row.status !== 1">
                    <el-button type="success" link @click="handleDeploy(row)">
                      <el-icon><VideoPlay /></el-icon>
                    </el-button>
                  </el-tooltip>
                  
                  <el-tooltip content="下架" v-if="row.status === 1">
                    <el-button type="warning" link @click="handleUndeploy(row)">
                      <el-icon><VideoPause /></el-icon>
                    </el-button>
                  </el-tooltip>
                  
                  <el-divider direction="vertical" />
                  
                  <el-tooltip content="删除">
                    <el-button type="danger" link @click="handleDelete(row)">
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </el-tooltip>
                </div>
              </template>
            </el-table-column>
            
            <template #empty>
              <el-empty description="没有找到匹配的模型" />
            </template>
          </el-table>
        </div>
      </div>
    </div>

    <!-- 上传弹窗 (保持原样优化样式) -->
    <el-dialog
      v-model="dialogVisible"
      title="上传新模型"
      width="520px"
      destroy-on-close
      align-center
      class="upload-dialog"
    >
      <el-form ref="formRef" :model="uploadForm" :rules="rules" label-position="top">
        <el-form-item label="模型名称" prop="modelName">
          <el-input v-model="uploadForm.modelName" placeholder="例如：LSTM-Prediction-V1" />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="模型类型" prop="modelType">
              <el-select v-model="uploadForm.modelType" placeholder="类型" style="width: 100%">
                <el-option label="Deep Learning" value="deep_learning" />
                <el-option label="Machine Learning" value="machine_learning" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="版本号" prop="version">
              <el-input v-model="uploadForm.version" placeholder="1.0.0" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="描述" prop="description">
          <el-input v-model="uploadForm.description" type="textarea" :rows="2" />
        </el-form-item>
        
        <el-form-item label="文件" prop="file">
          <el-upload
            ref="uploadRef"
            action="#"
            :auto-upload="false"
            :limit="1"
            :on-exceed="handleExceed"
            :on-change="handleFileChange"
            :file-list="fileList"
            drag
            class="w-100"
          >
            <el-icon class="el-icon--upload"><upload-filled /></el-icon>
            <div class="el-upload__text">拖拽或点击上传</div>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.model-workspace-container {
  width: 100%;
  height: calc(100vh - 160px);
  display: flex;
  align-items: flex-start;
}

.workspace-card {
  width: 100%;
  height: 100%;
  background: var(--bg-card);
  border-radius: 20px;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.04);
  display: flex;
  overflow: hidden;
  border: 1px solid var(--border-color);
}

/* Sidebar */
.workspace-sidebar {
  width: 260px;
  background: var(--bg-sidebar);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  padding: 24px 16px;
}

.sidebar-header {
  margin-bottom: 24px;
}

.sidebar-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 16px;
  padding-left: 8px;
}

.add-btn {
  width: 100%;
  border-radius: 10px;
  height: 40px;
  font-weight: 600;
}

.menu-group-label {
  font-size: 12px;
  color: var(--text-secondary);
  margin-bottom: 8px;
  padding-left: 8px;
  font-weight: 600;
  text-transform: uppercase;
}

.menu-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  margin-bottom: 4px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  color: var(--text-regular);
}

.menu-item:hover {
  background: var(--bg-hover);
  color: var(--text-primary);
}

.menu-item.active {
  background: var(--bg-card);
  color: var(--primary-color);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  font-weight: 500;
}

.menu-item-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.menu-icon {
  font-size: 16px;
}

.count-badge {
  font-size: 12px;
  background: var(--bg-input);
  color: var(--text-regular);
  padding: 2px 8px;
  border-radius: 10px;
  min-width: 24px;
  text-align: center;
}

.active-badge {
  background: var(--primary-light);
  color: var(--primary-color);
}

.sidebar-footer {
  margin-top: auto;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
}

.storage-info {
  font-size: 12px;
}

.storage-label {
  color: var(--text-secondary);
  margin-bottom: 6px;
}

.storage-value {
  margin-top: 4px;
  color: var(--text-regular);
  text-align: right;
}

/* Main Content */
.workspace-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: var(--bg-card);
}

.main-header {
  height: 64px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  border-bottom: 1px solid var(--border-color);
}

.header-title {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.header-title h2 {
  font-size: 18px;
  font-weight: 700;
  margin: 0;
  color: var(--text-primary);
}

.header-count {
  font-size: 13px;
  color: var(--text-secondary);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.search-input {
  width: 240px;
}

.table-container {
  flex: 1;
  padding: 0;
  overflow: hidden;
}

/* Table Custom Styles */
.model-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.model-icon-box {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background: var(--bg-input);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-secondary);
  font-size: 20px;
  flex-shrink: 0;
}

.model-icon-box.online {
  background: var(--primary-light);
  color: var(--primary-color);
}

.model-info .name {
  font-weight: 600;
  font-size: 14px;
  color: var(--text-primary);
  margin-bottom: 2px;
}

.model-info .desc {
  font-size: 12px;
  color: var(--text-secondary);
  max-width: 200px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.version-text {
  font-family: monospace;
  background: var(--bg-input);
  padding: 2px 6px;
  border-radius: 4px;
  color: var(--text-regular);
}

.status-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
}

.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.status-success .dot { background: var(--success-color); box-shadow: 0 0 0 2px rgba(103, 194, 58, 0.2); }
.status-info .dot { background: var(--text-secondary); }
.status-warning .dot { background: var(--warning-color); }

.ops-group .el-button {
  font-size: 16px;
  padding: 4px;
}

.w-100 { width: 100%; }

/* Responsive */
@media (max-width: 768px) {
  .model-workspace-container {
    height: auto;
    display: block;
  }
  
  .workspace-card {
    flex-direction: column;
    height: auto;
  }
  
  .workspace-sidebar {
    width: 100%;
    border-right: none;
    border-bottom: 1px solid var(--border-color);
  }
  
  .workspace-main {
    min-height: 500px;
  }
}
</style>