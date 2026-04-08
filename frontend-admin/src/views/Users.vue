<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>用户管理</h2>
        <p class="page-subtitle">管理系统用户，包括添加、编辑和删除操作</p>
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
              placeholder="搜索用户名、邮箱或手机号..."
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
          添加用户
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
          
          <template v-if="column.key === 'user'">
            <div class="user-cell">
              <a-avatar :size="40" class="user-avatar">
                {{ record.username.charAt(0).toUpperCase() }}
              </a-avatar>
              <div class="user-info">
                <span class="user-name">{{ record.username }}</span>
                <span class="user-email">{{ record.email || '未设置邮箱' }}</span>
              </div>
            </div>
          </template>
          
          <template v-if="column.key === 'phone'">
            <span class="phone-text">{{ record.phone || '-' }}</span>
          </template>
          
          <template v-if="column.key === 'role'">
            <a-tag :color="record.role === 'ADMIN' ? 'purple' : 'blue'" class="role-tag">
              <CrownOutlined v-if="record.role === 'ADMIN'" />
              <UserOutlined v-else />
              {{ record.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </a-tag>
          </template>
          
          <template v-if="column.key === 'status'">
            <div class="status-badge" :class="record.status === 'ACTIVE' ? 'active' : 'inactive'">
              <span class="status-dot"></span>
              {{ record.status === 'ACTIVE' ? '正常' : '禁用' }}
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
              <a-tooltip :title="record.username === 'admin' ? '管理员不可删除' : '删除'">
                <a-popconfirm
                  title="确定要删除该用户吗？"
                  @confirm="handleDelete(record.id)"
                  :disabled="record.username === 'admin'"
                  ok-text="确定"
                  cancel-text="取消"
                >
                  <a-button type="text" class="action-btn delete" :disabled="record.username === 'admin'">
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
      :title="isEdit ? '编辑用户' : '添加用户'"
      @ok="handleSubmit"
      :confirm-loading="submitLoading"
      :width="520"
    >
      <a-form ref="formRef" :model="formState" :rules="formRules" layout="vertical" class="user-form">
        <a-form-item label="用户名" name="username">
          <a-input v-model:value="formState.username" placeholder="请输入用户名" size="large">
            <template #prefix><UserOutlined /></template>
          </a-input>
        </a-form-item>
        
        <a-form-item label="密码" name="password" required>
          <a-input-password v-model:value="formState.password" :placeholder="isEdit ? '不修改请留空' : '请输入密码'" size="large">
            <template #prefix><LockOutlined /></template>
          </a-input-password>
        </a-form-item>
        
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="邮箱" name="email" required>
              <a-input v-model:value="formState.email" placeholder="请输入邮箱" size="large">
                <template #prefix><MailOutlined /></template>
              </a-input>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="手机号" name="phone" required>
              <a-input v-model:value="formState.phone" placeholder="请输入手机号" size="large">
                <template #prefix><PhoneOutlined /></template>
              </a-input>
            </a-form-item>
          </a-col>
        </a-row>
        
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="角色" name="role">
              <a-select v-model:value="formState.role" placeholder="请选择角色" size="large">
                <a-select-option value="USER"><UserOutlined /> 普通用户</a-select-option>
                <a-select-option value="ADMIN"><CrownOutlined /> 管理员</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="状态" name="status">
              <a-select v-model:value="formState.status" placeholder="请选择状态" size="large">
                <a-select-option value="ACTIVE">正常</a-select-option>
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
import { PlusOutlined, SearchOutlined, EditOutlined, DeleteOutlined, UserOutlined, LockOutlined, MailOutlined, PhoneOutlined, CrownOutlined, CloseCircleFilled } from '@ant-design/icons-vue'
import { userApi } from '@/api/user'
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
  { title: '用户信息', key: 'user', width: 240 },
  { title: '手机号', key: 'phone', width: 140 },
  { title: '角色', key: 'role', width: 120 },
  { title: '状态', key: 'status', width: 100 },
  { title: '创建时间', key: 'createdAt', width: 160 },
  { title: '操作', key: 'action', width: 120 }
]

const modalVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const editingId = ref('')

const formState = reactive({ username: '', password: '', email: '', phone: '', role: 'USER', status: 'ACTIVE' })

// 密码验证：添加时必填，编辑时可选
const passwordValidator = async (rule, value) => {
  if (!isEdit.value && !value) {
    return Promise.reject('请输入密码')
  }
  if (value && value.length < 6) {
    return Promise.reject('密码长度至少6位')
  }
  return Promise.resolve()
}

const formRules = {
  username: [{ required: true, message: '请输入用户名' }],
  password: [{ validator: passwordValidator, trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur', validator: (rule, value) => !value || /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value) ? Promise.resolve() : Promise.reject('请输入正确的邮箱格式') }],
  phone: [{ trigger: 'blur', validator: (rule, value) => !value || /^1[3-9]\d{9}$/.test(value) ? Promise.resolve() : Promise.reject('请输入正确的手机号格式') }]
}

const formatDate = (date) => date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'

const loadData = async () => {
  loading.value = true
  try {
    const res = await userApi.getList({ keyword: searchKeyword.value, page: pagination.current, pageSize: pagination.pageSize })
    tableData.value = res.data.list
    pagination.total = res.data.total
  } finally { loading.value = false }
}

const handleSearch = () => { pagination.current = 1; loadData() }
const handleTableChange = (pag) => { pagination.current = pag.current; pagination.pageSize = pag.pageSize; loadData() }
const resetForm = () => { Object.assign(formState, { username: '', password: '', email: '', phone: '', role: 'USER', status: 'ACTIVE' }); editingId.value = '' }
const handleAdd = () => { isEdit.value = false; resetForm(); modalVisible.value = true }
const handleEdit = (record) => { isEdit.value = true; editingId.value = record.id; Object.assign(formState, { ...record, password: '' }); modalVisible.value = true }

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true
    const data = { ...formState }
    if (isEdit.value && !data.password) delete data.password
    if (isEdit.value) { await userApi.update(editingId.value, data); message.success('更新成功') }
    else { await userApi.create(data); message.success('创建成功') }
    modalVisible.value = false; loadData()
  } catch (e) { if (!e.errorFields) console.error(e) }
  finally { submitLoading.value = false }
}

const handleDelete = async (id) => { await userApi.delete(id); message.success('删除成功'); loadData() }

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
  width: 320px;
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

.add-btn {
  height: 44px;
  padding: 0 20px;
  font-weight: 500;
  border-radius: 10px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.row-index { color: var(--text-muted); font-weight: 500; }

.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .user-avatar {
    background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
    font-weight: 600;
  }
  
  .user-info {
    display: flex;
    flex-direction: column;
    
    .user-name { font-weight: 600; color: var(--text-color); }
    .user-email { font-size: 12px; color: var(--text-muted); }
  }
}

.phone-text { color: var(--text-secondary); font-family: monospace; }

.role-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  border-radius: 6px;
  font-weight: 500;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 500;
  
  .status-dot { width: 8px; height: 8px; border-radius: 50%; }
  &.active { color: #10b981; .status-dot { background: #10b981; } }
  &.inactive { color: #ef4444; .status-dot { background: #ef4444; } }
}

.date-text { color: var(--text-secondary); font-size: 13px; }

.action-buttons {
  display: flex;
  gap: 4px;
  
  .action-btn {
    width: 36px;
    height: 36px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 8px;
    font-size: 16px;
    
    &.edit { color: var(--primary-color); &:hover { background: var(--primary-light); } }
    &.delete { color: var(--error-color); &:hover:not(:disabled) { background: var(--error-light); } &:disabled { color: var(--text-muted); } }
  }
}

.user-form { 
  padding-top: 8px; 
}
</style>
