<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>分类管理</h2>
        <p class="page-subtitle">管理商品分类，包括添加、编辑和删除操作</p>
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
              placeholder="搜索分类名称..."
              class="search-input"
              @keyup.enter="handleSearch"
            />
            <button v-if="searchKeyword" class="clear-btn" @click="searchKeyword = ''; handleSearch()">
              <CloseCircleFilled />
            </button>
          </div>
          <button class="search-btn" @click="handleSearch">
            <SearchOutlined />
            搜索
          </button>
        </div>
        <a-button type="primary" @click="handleAdd" class="add-btn">
          <PlusOutlined />
          添加分类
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
          
          <template v-if="column.key === 'name'">
            <div class="category-name">
              <TagOutlined class="category-icon" />
              {{ record.name }}
            </div>
          </template>
          
          <template v-if="column.key === 'description'">
            <span class="desc-text">{{ record.description || '-' }}</span>
          </template>
          
          <template v-if="column.key === 'sort'">
            <span class="sort-value">{{ record.sort }}</span>
          </template>
          
          <template v-if="column.key === 'status'">
            <div class="status-badge" :class="record.status === 'ACTIVE' ? 'active' : 'inactive'">
              <span class="status-dot"></span>
              {{ record.status === 'ACTIVE' ? '启用' : '禁用' }}
            </div>
          </template>
          
          <template v-if="column.key === 'createdAt'">
            <span class="date-text">{{ formatDate(record.createdAt) }}</span>
          </template>
          
          <template v-if="column.key === 'action'">
            <div class="action-buttons">
              <a-tooltip title="编辑">
                <a-button type="text" class="action-btn edit" @click="handleEdit(record)">
                  <EditOutlined />
                </a-button>
              </a-tooltip>
              <a-tooltip title="删除">
                <a-popconfirm
                  title="确定要删除该分类吗？"
                  @confirm="handleDelete(record.id)"
                  ok-text="确定"
                  cancel-text="取消"
                >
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
      :title="isEdit ? '编辑分类' : '添加分类'"
      @ok="handleSubmit"
      :confirm-loading="submitLoading"
      :width="480"
    >
      <a-form ref="formRef" :model="formState" :rules="formRules" layout="vertical" class="category-form">
        <a-form-item label="分类名称" name="name">
          <a-input v-model:value="formState.name" placeholder="请输入分类名称" size="large">
            <template #prefix><TagOutlined /></template>
          </a-input>
        </a-form-item>
        
        <a-form-item label="描述" name="description">
          <a-textarea v-model:value="formState.description" placeholder="请输入分类描述（选填）" :rows="3" />
        </a-form-item>
        
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="排序" name="sort">
              <a-input-number v-model:value="formState.sort" :min="0" style="width: 100%" placeholder="0" size="large" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="状态" name="status">
              <a-select v-model:value="formState.status" placeholder="请选择状态" size="large">
                <a-select-option value="ACTIVE">启用</a-select-option>
                <a-select-option value="INACTIVE">禁用</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { PlusOutlined, SearchOutlined, EditOutlined, DeleteOutlined, TagOutlined, CloseCircleFilled } from '@ant-design/icons-vue'
import { categoryApi } from '@/api/category'
import dayjs from 'dayjs'

const loading = ref(false)
const tableData = ref([])
const searchKeyword = ref('')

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
  { title: '分类名称', key: 'name', width: 180 },
  { title: '描述', key: 'description' },
  { title: '排序', key: 'sort', width: 80 },
  { title: '状态', key: 'status', width: 100 },
  { title: '创建时间', key: 'createdAt', width: 160 },
  { title: '操作', key: 'action', width: 120 }
]

const modalVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const editingId = ref('')

const formState = reactive({ name: '', description: '', sort: 0, status: 'ACTIVE' })
const formRules = {
  name: [{ required: true, message: '请输入分类名称' }]
}

const formatDate = (date) => date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'

const loadData = async () => {
  loading.value = true
  try {
    const res = await categoryApi.getList({ keyword: searchKeyword.value, page: pagination.current, pageSize: pagination.pageSize })
    tableData.value = res.data.list
    pagination.total = res.data.total
  } finally { loading.value = false }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleTableChange = (pag) => { pagination.current = pag.current; pagination.pageSize = pag.pageSize; loadData() }
const resetForm = () => { Object.assign(formState, { name: '', description: '', sort: 0, status: 'ACTIVE' }); editingId.value = '' }
const handleAdd = () => { isEdit.value = false; resetForm(); modalVisible.value = true }
const handleEdit = (record) => { isEdit.value = true; editingId.value = record.id; Object.assign(formState, record); modalVisible.value = true }

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true
    if (isEdit.value) { await categoryApi.update(editingId.value, formState); message.success('更新成功') }
    else { await categoryApi.create(formState); message.success('创建成功') }
    modalVisible.value = false; loadData()
  } catch (e) { if (!e.errorFields) message.error(e.response?.data?.message || '操作失败') }
  finally { submitLoading.value = false }
}

const handleDelete = async (id) => {
  try {
    await categoryApi.delete(id)
    message.success('删除成功')
    loadData()
  } catch (e) {
    message.error(e.response?.data?.message || '删除失败')
  }
}

onMounted(() => loadData())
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
  
  .search-icon { color: #94a3b8; font-size: 16px; flex-shrink: 0; }
  
  .search-input {
    flex: 1; border: none; background: transparent; outline: none;
    font-size: 14px; color: var(--text-color); padding: 0 12px; height: 100%;
    &::placeholder { color: #94a3b8; }
  }
  
  .clear-btn {
    display: flex; align-items: center; justify-content: center;
    background: none; border: none; color: #94a3b8; cursor: pointer;
    padding: 4px; border-radius: 50%; transition: all 0.2s;
    &:hover { color: #64748b; background: #e2e8f0; }
  }
}

.search-btn {
  display: flex; align-items: center; gap: 6px; height: 44px; padding: 0 20px;
  background: var(--primary-color); color: #fff; border: none; border-radius: 10px;
  font-size: 14px; font-weight: 500; cursor: pointer; transition: all 0.2s ease;
  &:hover { background: var(--primary-hover); transform: translateY(-1px); }
}

.add-btn {
  height: 44px; padding: 0 20px; font-weight: 500; border-radius: 10px;
  display: flex; align-items: center; gap: 6px;
}

.row-index { color: var(--text-muted); font-weight: 500; }

.category-name {
  display: flex; align-items: center; gap: 8px; font-weight: 600; color: var(--text-color);
  .category-icon { color: var(--primary-color); }
}

.desc-text { color: var(--text-secondary); font-size: 13px; }
.sort-value { font-weight: 600; color: var(--text-color); }
.date-text { color: var(--text-secondary); font-size: 13px; }

.status-badge {
  display: inline-flex; align-items: center; gap: 6px; font-size: 13px; font-weight: 500;
  .status-dot { width: 8px; height: 8px; border-radius: 50%; }
  &.active { color: #10b981; .status-dot { background: #10b981; } }
  &.inactive { color: #ef4444; .status-dot { background: #ef4444; } }
}

.action-buttons {
  display: flex; gap: 4px;
  .action-btn {
    width: 36px; height: 36px; display: flex; align-items: center;
    justify-content: center; border-radius: 8px; font-size: 16px;
    &.edit { color: var(--primary-color); &:hover { background: var(--primary-light); } }
    &.delete { color: var(--error-color); &:hover { background: var(--error-light); } }
  }
}

.category-form { padding-top: 8px; }
</style>
