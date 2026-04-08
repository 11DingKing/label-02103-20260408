<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>仪表盘</h2>
        <p class="page-subtitle">欢迎回来，{{ authStore.username }}！这是您的数据概览。</p>
      </div>
      <div class="header-actions">
        <a-button @click="loadData" :loading="loading">
          <template #icon><ReloadOutlined /></template>
          刷新数据
        </a-button>
      </div>
    </div>
    
    <!-- 统计卡片 -->
    <a-row :gutter="[20, 20]">
      <a-col :xs="24" :sm="12" :lg="6" v-for="(stat, index) in statCards" :key="stat.key">
        <div 
          class="stat-card" 
          :style="{ 
            '--accent-color': stat.color,
            '--accent-light': stat.lightColor,
            animationDelay: `${index * 0.1}s`
          }"
        >
          <div class="stat-header">
            <div class="stat-icon">
              <component :is="stat.icon" />
            </div>
            <div class="stat-trend" :class="stat.trend > 0 ? 'up' : 'down'" v-if="stat.trend">
              <ArrowUpOutlined v-if="stat.trend > 0" />
              <ArrowDownOutlined v-else />
              {{ Math.abs(stat.trend) }}%
            </div>
          </div>
          <div class="stat-content">
            <div class="stat-value">
              <span class="value-prefix" v-if="stat.prefix">{{ stat.prefix }}</span>
              <span class="value-number" ref="counterRefs">
                {{ stat.animated ? animatedValues[stat.key] : stat.value }}
              </span>
              <span class="value-suffix" v-if="stat.suffix">{{ stat.suffix }}</span>
            </div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
          <div class="stat-footer">
            <span>较上周</span>
          </div>
        </div>
      </a-col>
    </a-row>
    
    <!-- 数据表格 -->
    <a-row :gutter="[20, 20]" style="margin-top: 24px">
      <a-col :xs="24" :lg="12">
        <div class="card data-card">
          <div class="card-header">
            <h3>
              <TeamOutlined class="card-icon" />
              最近用户
            </h3>
            <a-button type="link" @click="$router.push('/users')">
              查看全部 <RightOutlined />
            </a-button>
          </div>
          <div class="card-body">
            <a-table
              v-if="recentUsers.length > 0"
              :columns="userColumns"
              :data-source="recentUsers"
              :pagination="false"
              :loading="loading"
              size="middle"
              class="custom-table"
            >
              <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'user'">
                  <div class="user-cell">
                    <a-avatar :size="36" class="user-avatar">
                      {{ record.username.charAt(0).toUpperCase() }}
                    </a-avatar>
                    <div class="user-info">
                      <span class="user-name">{{ record.username }}</span>
                      <span class="user-email">{{ record.email || '-' }}</span>
                    </div>
                  </div>
                </template>
                <template v-if="column.key === 'role'">
                  <a-tag :color="record.role === 'ADMIN' ? 'purple' : 'blue'" class="role-tag">
                    {{ record.role === 'ADMIN' ? '管理员' : '用户' }}
                  </a-tag>
                </template>
                <template v-if="column.key === 'status'">
                  <div class="status-badge" :class="record.status === 'ACTIVE' ? 'active' : 'inactive'">
                    <span class="status-dot"></span>
                    {{ record.status === 'ACTIVE' ? '正常' : '禁用' }}
                  </div>
                </template>
              </template>
            </a-table>
            <a-empty v-else-if="!loading" description="暂无用户数据">
              <template #image>
                <TeamOutlined class="empty-icon" />
              </template>
            </a-empty>
            <div v-else class="loading-placeholder">
              <a-spin />
            </div>
          </div>
        </div>
      </a-col>
      
      <a-col :xs="24" :lg="12">
        <div class="card data-card">
          <div class="card-header">
            <h3>
              <ShoppingOutlined class="card-icon" />
              热门商品
            </h3>
            <a-button type="link" @click="$router.push('/products')">
              查看全部 <RightOutlined />
            </a-button>
          </div>
          <div class="card-body">
            <a-table
              v-if="recentProducts.length > 0"
              :columns="productColumns"
              :data-source="recentProducts"
              :pagination="false"
              :loading="loading"
              size="middle"
              class="custom-table"
            >
              <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'product'">
                  <div class="product-cell">
                    <div class="product-image" v-if="record.imageUrl">
                      <img :src="record.imageUrl" :alt="record.name" />
                    </div>
                    <div class="product-placeholder" v-else>
                      <PictureOutlined />
                    </div>
                    <div class="product-info">
                      <span class="product-name">{{ record.name }}</span>
                      <span class="product-category">{{ record.category || '未分类' }}</span>
                    </div>
                  </div>
                </template>
                <template v-if="column.key === 'price'">
                  <span class="price-value">¥{{ record.price }}</span>
                </template>
                <template v-if="column.key === 'stock'">
                  <div class="stock-badge" :class="getStockClass(record.stock)">
                    {{ record.stock }}
                  </div>
                </template>
                <template v-if="column.key === 'status'">
                  <div class="status-badge" :class="record.status === 'ON_SALE' ? 'active' : 'warning'">
                    <span class="status-dot"></span>
                    {{ record.status === 'ON_SALE' ? '在售' : '下架' }}
                  </div>
                </template>
              </template>
            </a-table>
            <a-empty v-else-if="!loading" description="暂无商品数据">
              <template #image>
                <ShoppingOutlined class="empty-icon" />
              </template>
            </a-empty>
            <div v-else class="loading-placeholder">
              <a-spin />
            </div>
          </div>
        </div>
      </a-col>
    </a-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { 
  UserOutlined, 
  ShoppingOutlined, 
  TagOutlined, 
  DollarOutlined,
  TeamOutlined,
  RightOutlined,
  ReloadOutlined,
  ArrowUpOutlined,
  ArrowDownOutlined,
  PictureOutlined
} from '@ant-design/icons-vue'
import { userApi } from '@/api/user'
import { productApi } from '@/api/product'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const loading = ref(false)

const stats = ref({
  userCount: 0,
  productCount: 0,
  categoryCount: 0,
  totalValue: 0
})

const animatedValues = reactive({
  userCount: 0,
  productCount: 0,
  categoryCount: 0,
  totalValue: 0
})

const recentUsers = ref([])
const recentProducts = ref([])

const statCards = computed(() => [
  {
    key: 'userCount',
    label: '用户总数',
    value: stats.value.userCount,
    icon: TeamOutlined,
    color: '#6366f1',
    lightColor: 'rgba(99, 102, 241, 0.1)',
    trend: 12,
    animated: true
  },
  {
    key: 'productCount',
    label: '商品总数',
    value: stats.value.productCount,
    icon: ShoppingOutlined,
    color: '#10b981',
    lightColor: 'rgba(16, 185, 129, 0.1)',
    trend: 8,
    animated: true
  },
  {
    key: 'categoryCount',
    label: '商品分类',
    value: stats.value.categoryCount,
    icon: TagOutlined,
    color: '#f59e0b',
    lightColor: 'rgba(245, 158, 11, 0.1)',
    trend: 5,
    animated: true
  },
  {
    key: 'totalValue',
    label: '库存总值',
    value: stats.value.totalValue,
    icon: DollarOutlined,
    color: '#8b5cf6',
    lightColor: 'rgba(139, 92, 246, 0.1)',
    prefix: '¥',
    trend: 15,
    animated: true
  }
])

const userColumns = [
  { title: '用户', key: 'user' },
  { title: '角色', key: 'role', width: 100 },
  { title: '状态', key: 'status', width: 100 }
]

const productColumns = [
  { title: '商品', key: 'product' },
  { title: '价格', key: 'price', width: 100 },
  { title: '库存', key: 'stock', width: 80 },
  { title: '状态', key: 'status', width: 80 }
]

const getStockClass = (stock) => {
  if (stock > 50) return 'high'
  if (stock > 10) return 'medium'
  return 'low'
}

const animateValue = (key, endValue, duration = 1000) => {
  const startValue = 0
  const startTime = performance.now()
  
  const animate = (currentTime) => {
    const elapsed = currentTime - startTime
    const progress = Math.min(elapsed / duration, 1)
    
    // 使用 easeOutQuart 缓动函数
    const easeProgress = 1 - Math.pow(1 - progress, 4)
    animatedValues[key] = Math.round(startValue + (endValue - startValue) * easeProgress)
    
    if (progress < 1) {
      requestAnimationFrame(animate)
    }
  }
  
  requestAnimationFrame(animate)
}

const loadData = async () => {
  loading.value = true
  try {
    const [usersRes, productsRes, categoriesRes] = await Promise.all([
      userApi.getList({ page: 1, pageSize: 5 }),
      productApi.getList({ page: 1, pageSize: 5 }),
      productApi.getCategories()
    ])
    
    recentUsers.value = usersRes.data.list
    recentProducts.value = productsRes.data.list
    
    stats.value.userCount = usersRes.data.total
    stats.value.productCount = productsRes.data.total
    stats.value.categoryCount = categoriesRes.data.length
    
    // 计算库存总值
    const allProducts = await productApi.getList({ page: 1, pageSize: 1000 })
    stats.value.totalValue = Math.round(allProducts.data.list.reduce((sum, p) => {
      return sum + (p.price * p.stock)
    }, 0))
    
    // 触发数字动画
    setTimeout(() => {
      animateValue('userCount', stats.value.userCount)
      animateValue('productCount', stats.value.productCount)
      animateValue('categoryCount', stats.value.categoryCount)
      animateValue('totalValue', stats.value.totalValue, 1500)
    }, 300)
    
  } catch (error) {
    console.error('加载数据失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 16px;
  
  .header-actions {
    display: flex;
    gap: 12px;
  }
}

.stat-card {
  background: var(--card-bg);
  border-radius: var(--border-radius);
  padding: 24px;
  box-shadow: var(--shadow);
  border: 1px solid var(--border-color);
  position: relative;
  overflow: hidden;
  animation: fadeInUp 0.5s ease-out backwards;
  transition: all 0.3s ease;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 4px;
    height: 100%;
    background: var(--accent-color);
  }
  
  &::after {
    content: '';
    position: absolute;
    top: -50%;
    right: -50%;
    width: 100%;
    height: 100%;
    background: var(--accent-light);
    border-radius: 50%;
    opacity: 0.5;
    transition: transform 0.5s ease;
  }
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: var(--shadow-lg);
    
    &::after {
      transform: scale(1.5);
    }
    
    .stat-icon {
      transform: scale(1.1) rotate(5deg);
    }
  }
  
  .stat-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 16px;
    position: relative;
    z-index: 1;
  }
  
  .stat-icon {
    width: 48px;
    height: 48px;
    background: var(--accent-light);
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 22px;
    color: var(--accent-color);
    transition: transform 0.3s ease;
  }
  
  .stat-trend {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    font-weight: 600;
    padding: 4px 8px;
    border-radius: 6px;
    
    &.up {
      color: #10b981;
      background: rgba(16, 185, 129, 0.1);
    }
    
    &.down {
      color: #ef4444;
      background: rgba(239, 68, 68, 0.1);
    }
  }
  
  .stat-content {
    position: relative;
    z-index: 1;
    
    .stat-value {
      font-size: 32px;
      font-weight: 700;
      color: var(--text-color);
      line-height: 1.2;
      display: flex;
      align-items: baseline;
      gap: 2px;
      
      .value-prefix {
        font-size: 20px;
        color: var(--text-secondary);
      }
      
      .value-number {
        font-variant-numeric: tabular-nums;
      }
    }
    
    .stat-label {
      font-size: 14px;
      color: var(--text-secondary);
      margin-top: 4px;
    }
  }
  
  .stat-footer {
    margin-top: 16px;
    padding-top: 12px;
    border-top: 1px dashed var(--border-color);
    font-size: 12px;
    color: var(--text-muted);
    position: relative;
    z-index: 1;
  }
}

.data-card {
  height: 420px;
  display: flex;
  flex-direction: column;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    padding-bottom: 12px;
    border-bottom: 1px solid var(--border-color);
    flex-shrink: 0;
    
    h3 {
      font-size: 16px;
      font-weight: 600;
      color: var(--text-color);
      margin: 0;
      display: flex;
      align-items: center;
      gap: 8px;
      
      .card-icon {
        color: var(--primary-color);
      }
    }
  }
  
  .card-body {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-height: 0;
    overflow: hidden;
    
    .custom-table {
      flex: 1;
      
      :deep(.ant-table-tbody > tr > td) {
        padding: 12px 8px;
        height: 64px;
      }
    }
    
    :deep(.ant-empty) {
      flex: 1;
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      margin: 0;
      
      .empty-icon {
        font-size: 48px;
        color: var(--text-muted);
        opacity: 0.5;
      }
      
      .ant-empty-description {
        color: var(--text-muted);
        margin-top: 12px;
      }
    }
    
    .loading-placeholder {
      flex: 1;
      display: flex;
      justify-content: center;
      align-items: center;
    }
  }
}

.custom-table {
  :deep(.ant-table-thead > tr > th) {
    background: transparent !important;
    border-bottom: 1px solid var(--border-color);
    font-weight: 600;
    font-size: 13px;
    color: var(--text-secondary);
    text-transform: uppercase;
    letter-spacing: 0.05em;
  }
  
  :deep(.ant-table-tbody > tr > td) {
    padding: 16px 12px;
  }
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  
  .user-avatar {
    background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
    font-weight: 600;
    width: 36px;
    height: 36px;
    flex-shrink: 0;
  }
  
  .user-info {
    display: flex;
    flex-direction: column;
    line-height: 1.3;
    
    .user-name {
      font-weight: 600;
      color: var(--text-color);
      font-size: 13px;
    }
    
    .user-email {
      font-size: 11px;
      color: var(--text-muted);
    }
  }
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  
  .product-image,
  .product-placeholder {
    width: 36px;
    height: 36px;
    border-radius: 6px;
    overflow: hidden;
    flex-shrink: 0;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }
  
  .product-placeholder {
    background: var(--bg-secondary);
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--text-muted);
    font-size: 14px;
  }
  
  .product-info {
    display: flex;
    flex-direction: column;
    line-height: 1.3;
    
    .product-name {
      font-weight: 600;
      color: var(--text-color);
      font-size: 13px;
    }
    
    .product-category {
      font-size: 11px;
      color: var(--text-muted);
    }
  }
}

.role-tag {
  border-radius: 6px;
  font-weight: 500;
}

.price-value {
  font-weight: 600;
  color: #ef4444;
}

.stock-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 36px;
  padding: 4px 10px;
  border-radius: 6px;
  font-weight: 600;
  font-size: 13px;
  
  &.high {
    background: rgba(16, 185, 129, 0.1);
    color: #10b981;
  }
  
  &.medium {
    background: rgba(245, 158, 11, 0.1);
    color: #f59e0b;
  }
  
  &.low {
    background: rgba(239, 68, 68, 0.1);
    color: #ef4444;
  }
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 500;
  
  .status-dot {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    animation: pulse 2s ease-in-out infinite;
  }
  
  &.active {
    color: #10b981;
    
    .status-dot {
      background: #10b981;
    }
  }
  
  &.inactive {
    color: #ef4444;
    
    .status-dot {
      background: #ef4444;
    }
  }
  
  &.warning {
    color: #f59e0b;
    
    .status-dot {
      background: #f59e0b;
    }
  }
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.5;
    transform: scale(0.8);
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
