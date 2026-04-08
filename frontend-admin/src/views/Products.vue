<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>商品管理</h2>
        <p class="page-subtitle">管理商品信息，包括添加、编辑、上下架操作</p>
      </div>
    </div>
    
    <div class="card">
      <div class="table-toolbar">
        <div class="search-area">
          <div class="search-box">
            <SearchOutlined class="search-icon" />
            <input
              v-model="searchKeyword"
              type="text"
              placeholder="搜索商品名称..."
              class="search-input"
              @keyup.enter="handleSearch"
            />
            <button v-if="searchKeyword" class="clear-btn" @click="searchKeyword = ''; handleSearch()">
              <CloseCircleFilled />
            </button>
          </div>
          <div class="filter-box">
            <TagOutlined class="filter-icon" />
            <select v-model="searchCategory" class="filter-select" @change="handleSearch">
              <option :value="undefined">全部分类</option>
              <option v-for="cat in categories" :key="cat" :value="cat">{{ cat }}</option>
            </select>
            <DownOutlined class="dropdown-icon" />
          </div>
          <button class="search-btn" @click="handleSearch">
            <SearchOutlined />
            搜索
          </button>
        </div>
        <a-button type="primary" size="large" @click="handleAdd" class="add-btn">
          <template #icon><PlusOutlined /></template>
          添加商品
        </a-button>
      </div>
      
      <a-table
        :columns="columns"
        :data-source="tableData"
        :loading="{ spinning: loading, tip: '加载中...' }"
        :pagination="pagination"
        @change="handleTableChange"
        row-key="id"
        class="custom-table"
      >
        <template #bodyCell="{ column, record, index }">
          <template v-if="column.key === 'index'">
            <span class="row-index">{{ (pagination.current - 1) * pagination.pageSize + index + 1 }}</span>
          </template>
          
          <template v-if="column.key === 'product'">
            <div class="product-cell">
              <div class="product-image" v-if="record.imageUrl">
                <img :src="getImageUrl(record.imageUrl)" :alt="record.name" />
              </div>
              <div class="product-placeholder" v-else>
                <PictureOutlined />
              </div>
              <div class="product-info">
                <span class="product-name">{{ record.name }}</span>
                <span class="product-desc">{{ record.description || '暂无描述' }}</span>
              </div>
            </div>
          </template>
          
          <template v-if="column.key === 'category'">
            <a-tag color="blue" class="category-tag" v-if="record.category">
              <TagOutlined /> {{ record.category }}
            </a-tag>
            <span v-else class="no-category">未分类</span>
          </template>
          
          <template v-if="column.key === 'price'">
            <span class="price-value">¥{{ record.price }}</span>
          </template>
          
          <template v-if="column.key === 'stock'">
            <div class="stock-badge" :class="getStockClass(record.stock)">
              <span class="stock-icon">📦</span>
              {{ record.stock }}
            </div>
          </template>
          
          <template v-if="column.key === 'status'">
            <div class="status-badge" :class="record.status === 'ON_SALE' ? 'active' : 'warning'">
              <span class="status-dot"></span>
              {{ record.status === 'ON_SALE' ? '在售' : '下架' }}
            </div>
          </template>
          
          <template v-if="column.key === 'action'">
            <div class="action-buttons">
              <a-tooltip title="编辑">
                <a-button type="text" class="action-btn edit" @click="handleEdit(record)">
                  <EditOutlined />
                </a-button>
              </a-tooltip>
              <a-tooltip title="删除">
                <a-popconfirm title="确定要删除该商品吗？" @confirm="handleDelete(record.id)" ok-text="确定" cancel-text="取消">
                  <a-button type="text" class="action-btn delete">
                    <DeleteOutlined />
                  </a-button>
                </a-popconfirm>
              </a-tooltip>
            </div>
          </template>
        </template>
      </a-table>
    </div>
    
    <a-modal
      v-model:open="modalVisible"
      :title="isEdit ? '编辑商品' : '添加商品'"
      @ok="handleSubmit"
      :confirm-loading="submitLoading"
      :width="640"
    >
      <a-form ref="formRef" :model="formState" :rules="formRules" layout="vertical" class="product-form">
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="商品名称" name="name">
              <a-input v-model:value="formState.name" placeholder="请输入商品名称" size="large" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="分类" name="category">
              <a-select v-model:value="formState.category" placeholder="请选择分类" allow-clear size="large" :not-found-content="categories.length === 0 ? '请先在分类管理中添加分类' : '暂无匹配'">
                <a-select-option v-for="cat in categories" :key="cat" :value="cat">{{ cat }}</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
        </a-row>
        
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="价格 (元)" name="price" required>
              <a-input-number v-model:value="formState.price" :min="0.01" :precision="2" style="width: 100%" placeholder="0.00" size="large">
                <template #prefix>¥</template>
              </a-input-number>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="库存" name="stock" required>
              <a-input-number v-model:value="formState.stock" :min="0" style="width: 100%" placeholder="0" size="large" />
            </a-form-item>
          </a-col>
        </a-row>
        
        <a-form-item label="商品描述" name="description">
          <a-textarea v-model:value="formState.description" placeholder="请输入商品描述..." :rows="3" show-count :maxlength="500" />
        </a-form-item>
        
        <a-form-item label="商品图片" name="imageUrl">
          <a-upload
            v-model:file-list="fileList"
            name="file"
            list-type="picture-card"
            class="image-uploader"
            :show-upload-list="false"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :before-upload="beforeUpload"
            @change="handleUploadChange"
          >
            <div v-if="formState.imageUrl" class="uploaded-image">
              <img :src="getImageUrl(formState.imageUrl)" alt="商品图片" />
              <div class="image-mask">
                <div class="image-mask-content">
                  <ReloadOutlined />
                  <span>更换</span>
                </div>
              </div>
            </div>
            <div v-else class="upload-placeholder">
              <PlusOutlined />
              <div class="upload-text">上传图片</div>
            </div>
          </a-upload>
          <div class="upload-tip">支持 JPG、PNG 格式，大小不超过 5MB</div>
        </a-form-item>
        
        <a-form-item label="状态" name="status">
          <a-radio-group v-model:value="formState.status" button-style="solid">
            <a-radio-button value="ON_SALE">
              <CheckCircleOutlined /> 在售
            </a-radio-button>
            <a-radio-button value="OFF_SALE">
              <PauseCircleOutlined /> 下架
            </a-radio-button>
          </a-radio-group>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { message } from 'ant-design-vue'
import { PlusOutlined, PictureOutlined, SearchOutlined, EditOutlined, DeleteOutlined, TagOutlined, CheckCircleOutlined, PauseCircleOutlined, ReloadOutlined, LoadingOutlined, CloseCircleFilled, DownOutlined } from '@ant-design/icons-vue'
import { productApi } from '@/api/product'
import { categoryApi } from '@/api/category'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()

const loading = ref(false)
const tableData = ref([])
const categories = ref([])
const searchKeyword = ref('')
const searchCategory = ref(undefined)

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条记录`
})

const columns = [
  { title: '#', key: 'index', width: 60 },
  { title: '商品信息', key: 'product', width: 300 },
  { title: '分类', key: 'category', width: 120 },
  { title: '价格', key: 'price', width: 100 },
  { title: '库存', key: 'stock', width: 100 },
  { title: '状态', key: 'status', width: 100 },
  { title: '操作', key: 'action', width: 120 }
]

const modalVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const editingId = ref('')

const formState = reactive({ name: '', description: '', price: null, stock: null, category: undefined, status: 'ON_SALE', imageUrl: '' })

// 价格验证：添加时必填，编辑时可选
const priceValidator = async (rule, value) => {
  if (!isEdit.value && (value === null || value === undefined)) {
    return Promise.reject('请输入价格')
  }
  return Promise.resolve()
}

// 库存验证：添加时必填，编辑时可选
const stockValidator = async (rule, value) => {
  if (!isEdit.value && (value === null || value === undefined)) {
    return Promise.reject('请输入库存')
  }
  return Promise.resolve()
}

const formRules = {
  name: [{ required: true, message: '请输入商品名称' }],
  price: [{ validator: priceValidator, trigger: 'blur' }],
  stock: [{ validator: stockValidator, trigger: 'blur' }]
}

// 图片上传相关
const fileList = ref([])
const uploadUrl = '/api/files/upload'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${authStore.token}`
}))

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  // 相对路径需要加上后端地址
  if (url.startsWith('/api/')) {
    return `http://localhost:8080${url}`
  }
  return url
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    message.error('只能上传图片文件!')
    return false
  }
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isLt5M) {
    message.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

const handleUploadChange = (info) => {
  if (info.file.status === 'uploading') {
    return
  }
  if (info.file.status === 'done') {
    const response = info.file.response
    if (response && response.code === 200) {
      formState.imageUrl = response.data
      message.success('图片上传成功')
    } else {
      message.error(response?.message || '上传失败')
    }
  } else if (info.file.status === 'error') {
    message.error('图片上传失败')
  }
}

const getStockClass = (stock) => stock > 50 ? 'high' : stock > 10 ? 'medium' : 'low'

const loadData = async () => {
  loading.value = true
  try {
    const res = await productApi.getList({ keyword: searchKeyword.value, category: searchCategory.value, page: pagination.current, pageSize: pagination.pageSize })
    tableData.value = res.data.list
    pagination.total = res.data.total
  } finally { loading.value = false }
}

const loadCategories = async () => {
  try { 
    const res = await categoryApi.getActiveList()
    categories.value = res.data.map(c => c.name)
  } catch (e) { console.error(e) }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleTableChange = (pag) => { pagination.current = pag.current; pagination.pageSize = pag.pageSize; loadData() }
const resetForm = () => { Object.assign(formState, { name: '', description: '', price: null, stock: null, category: undefined, status: 'ON_SALE', imageUrl: '' }); editingId.value = '' }
const handleAdd = () => { isEdit.value = false; resetForm(); modalVisible.value = true }
const handleEdit = (record) => { isEdit.value = true; editingId.value = record.id; Object.assign(formState, record); modalVisible.value = true }

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true
    if (isEdit.value) { await productApi.update(editingId.value, formState); message.success('商品更新成功') }
    else { await productApi.create(formState); message.success('商品创建成功') }
    modalVisible.value = false; loadData(); loadCategories()
  } catch (e) { if (!e.errorFields) console.error(e) }
  finally { submitLoading.value = false }
}

const handleDelete = async (id) => { await productApi.delete(id); message.success('商品已删除'); loadData(); loadCategories() }

onMounted(() => { loadData(); loadCategories() })
</script>

<style lang="scss" scoped>
.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  gap: 16px;
}

.search-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

.search-box {
  position: relative;
  display: flex;
  align-items: center;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  padding: 0 16px;
  height: 44px;
  width: 280px;
  transition: all 0.2s ease;
  
  &:focus-within {
    background: #fff;
    border-color: var(--primary-color);
    box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
  }
  
  .search-icon {
    color: #94a3b8;
    font-size: 16px;
    flex-shrink: 0;
  }
  
  .search-input {
    flex: 1;
    border: none;
    background: transparent;
    outline: none;
    font-size: 14px;
    color: var(--text-color);
    padding: 0 12px;
    height: 100%;
    
    &::placeholder {
      color: #94a3b8;
    }
  }
  
  .clear-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    background: none;
    border: none;
    color: #94a3b8;
    cursor: pointer;
    padding: 4px;
    border-radius: 50%;
    transition: all 0.2s;
    
    &:hover {
      color: #64748b;
      background: #e2e8f0;
    }
  }
}

.filter-box {
  position: relative;
  display: flex;
  align-items: center;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  padding: 0 16px;
  height: 44px;
  min-width: 160px;
  transition: all 0.2s ease;
  
  &:focus-within {
    background: #fff;
    border-color: var(--primary-color);
    box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
  }
  
  .filter-icon {
    color: #94a3b8;
    font-size: 14px;
    flex-shrink: 0;
  }
  
  .filter-select {
    flex: 1;
    border: none;
    background: transparent;
    outline: none;
    font-size: 14px;
    color: var(--text-color);
    padding: 0 24px 0 10px;
    height: 100%;
    cursor: pointer;
    appearance: none;
    
    option {
      padding: 8px;
    }
  }
  
  .dropdown-icon {
    position: absolute;
    right: 14px;
    color: #94a3b8;
    font-size: 12px;
    pointer-events: none;
  }
}

.search-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  height: 44px;
  padding: 0 20px;
  background: var(--primary-color);
  color: #fff;
  border: none;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  
  &:hover {
    background: var(--primary-hover);
    transform: translateY(-1px);
  }
  
  &:active {
    transform: translateY(0);
  }
}

.add-btn { height: 44px; padding: 0 24px; font-weight: 600; border-radius: 10px; }
.row-index { color: var(--text-muted); font-weight: 500; }

.product-cell {
  display: flex; align-items: center; gap: 12px;
  .product-image, .product-placeholder {
    width: 56px; height: 56px; border-radius: 10px; overflow: hidden; flex-shrink: 0;
    img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.3s; &:hover { transform: scale(1.1); } }
  }
  .product-placeholder { background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%); display: flex; align-items: center; justify-content: center; color: var(--text-muted); font-size: 20px; }
  .product-info { display: flex; flex-direction: column; min-width: 0;
    .product-name { font-weight: 600; color: var(--text-color); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
    .product-desc { font-size: 12px; color: var(--text-muted); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 180px; }
  }
}

.category-tag { border-radius: 6px; font-weight: 500; display: inline-flex; align-items: center; gap: 4px; }
.no-category { color: var(--text-muted); font-size: 13px; }
.price-value { font-weight: 700; color: #ef4444; font-size: 15px; }

.stock-badge {
  display: inline-flex; align-items: center; gap: 6px; padding: 4px 12px; border-radius: 8px; font-weight: 600; font-size: 13px;
  .stock-icon { font-size: 14px; }
  &.high { background: rgba(16, 185, 129, 0.1); color: #10b981; }
  &.medium { background: rgba(245, 158, 11, 0.1); color: #f59e0b; }
  &.low { background: rgba(239, 68, 68, 0.1); color: #ef4444; }
}

.status-badge {
  display: inline-flex; align-items: center; gap: 6px; font-size: 13px; font-weight: 500;
  .status-dot { width: 8px; height: 8px; border-radius: 50%; animation: pulse 2s ease-in-out infinite; }
  &.active { color: #10b981; .status-dot { background: #10b981; } }
  &.warning { color: #f59e0b; .status-dot { background: #f59e0b; } }
}

.action-buttons {
  display: flex; gap: 4px;
  .action-btn { width: 36px; height: 36px; display: flex; align-items: center; justify-content: center; border-radius: 8px; font-size: 16px;
    &.edit { color: var(--primary-color); &:hover { background: var(--primary-light); } }
    &.delete { color: var(--error-color); &:hover { background: var(--error-light); } }
  }
}

.image-preview {
  margin-top: 12px; padding: 12px; background: var(--bg-secondary); border-radius: 8px; text-align: center;
  img { max-width: 200px; max-height: 150px; border-radius: 8px; box-shadow: var(--shadow); }
}

.image-uploader {
  :deep(.ant-upload.ant-upload-select-picture-card) {
    width: 140px;
    height: 140px;
    margin: 0;
    border-radius: 8px;
    overflow: hidden;
    background: #fafafa;
  }
}

.uploaded-image {
  position: relative;
  width: 140px;
  height: 140px;
  
  img {
    width: 140px;
    height: 140px;
    object-fit: cover;
    display: block;
  }
  
  .image-mask {
    position: absolute;
    top: 0;
    left: 0;
    width: 140px;
    height: 140px;
    background: rgba(0, 0, 0, 0.5);
    opacity: 0;
    transition: opacity 0.3s;
    cursor: pointer;
  }
  
  .image-mask-content {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    text-align: center;
    color: #fff;
    
    .anticon {
      font-size: 24px;
      display: block;
      margin-bottom: 6px;
    }
    
    span {
      font-size: 14px;
    }
  }
  
  &:hover .image-mask {
    opacity: 1;
  }
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #999;
  
  .anticon {
    font-size: 24px;
    margin-bottom: 8px;
  }
  
  .upload-text {
    font-size: 12px;
  }
}

.upload-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #999;
}

.product-form { 
  padding-top: 8px; 
}

@keyframes pulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.5; } }
</style>
