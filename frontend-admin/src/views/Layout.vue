<template>
  <a-layout class="layout-container">
    <a-layout-sider
      v-model:collapsed="collapsed"
      :trigger="null"
      collapsible
      :width="220"
      :collapsed-width="64"
      class="sidebar"
    >
      <!-- Logo -->
      <div class="logo" @click="$router.push('/dashboard')">
        <div class="logo-icon">
          <ThunderboltOutlined />
        </div>
        <span v-show="!collapsed" class="logo-text">Admin Pro</span>
      </div>
      
      <!-- 菜单 -->
      <a-menu
        v-model:selectedKeys="selectedKeys"
        theme="dark"
        mode="inline"
        class="sidebar-menu"
      >
        <a-menu-item key="dashboard" @click="navigateTo('/dashboard')">
          <DashboardOutlined />
          <span>仪表盘</span>
        </a-menu-item>
        <a-menu-item key="users" @click="navigateTo('/users')">
          <TeamOutlined />
          <span>用户管理</span>
        </a-menu-item>
        <a-menu-item key="products" @click="navigateTo('/products')">
          <ShoppingOutlined />
          <span>商品管理</span>
        </a-menu-item>
        <a-menu-item key="categories" @click="navigateTo('/categories')">
          <TagsOutlined />
          <span>分类管理</span>
        </a-menu-item>
      </a-menu>
      
      <!-- 底部 -->
      <div class="sidebar-footer">
        <span v-show="!collapsed" class="version">v1.0.0</span>
      </div>
    </a-layout-sider>
    
    <a-layout class="main-layout" :style="{ marginLeft: collapsed ? '64px' : '220px' }">
      <a-layout-header class="header">
        <div class="header-left">
          <a-button type="text" class="trigger-btn" @click="collapsed = !collapsed">
            <MenuUnfoldOutlined v-if="collapsed" />
            <MenuFoldOutlined v-else />
          </a-button>
          <a-breadcrumb class="breadcrumb">
            <a-breadcrumb-item><HomeOutlined /></a-breadcrumb-item>
            <a-breadcrumb-item>{{ currentPageTitle }}</a-breadcrumb-item>
          </a-breadcrumb>
        </div>
        
        <div class="header-right">
          <a-dropdown placement="bottomRight">
            <div class="user-info">
              <a-avatar :size="32" class="user-avatar">
                {{ authStore.username.charAt(0).toUpperCase() }}
              </a-avatar>
              <span class="username">{{ authStore.username }}</span>
              <DownOutlined style="font-size: 10px;" />
            </div>
            <template #overlay>
              <a-menu>
                <a-menu-item key="logout" @click="handleLogout">
                  <LogoutOutlined />
                  <span>退出登录</span>
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
      </a-layout-header>
      
      <a-layout-content class="content">
        <router-view />
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  MenuFoldOutlined,
  MenuUnfoldOutlined,
  DashboardOutlined,
  TeamOutlined,
  ShoppingOutlined,
  TagsOutlined,
  LogoutOutlined,
  ThunderboltOutlined,
  HomeOutlined,
  DownOutlined
} from '@ant-design/icons-vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const collapsed = ref(false)
const selectedKeys = ref([route.name?.toLowerCase() || 'dashboard'])

const pageTitles = {
  dashboard: '仪表盘',
  users: '用户管理',
  products: '商品管理',
  categories: '分类管理'
}

const currentPageTitle = computed(() => pageTitles[route.name?.toLowerCase()] || '页面')

watch(() => route.name, (name) => {
  if (name) selectedKeys.value = [name.toLowerCase()]
})

const navigateTo = (path) => router.push(path)

const handleLogout = () => {
  authStore.logout()
  message.success('已退出登录')
  router.push('/login')
}
</script>

<style lang="scss" scoped>
.sidebar {
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
  background: #001529 !important;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  
  .logo-icon {
    width: 36px;
    height: 36px;
    background: linear-gradient(135deg, #6366f1, #8b5cf6);
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
    color: white;
  }
  
  .logo-text {
    color: #fff;
    font-size: 18px;
    font-weight: 600;
  }
}

.sidebar-menu {
  border: none !important;
  padding: 8px;
  
  :deep(.ant-menu-item) {
    margin: 4px 0;
    border-radius: 6px;
    
    &.ant-menu-item-selected {
      background: #6366f1 !important;
    }
  }
}

.sidebar-footer {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 16px;
  text-align: center;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  
  .version {
    color: rgba(255, 255, 255, 0.4);
    font-size: 12px;
  }
}

.main-layout {
  transition: margin-left 0.2s;
  min-height: 100vh;
}

.header {
  background: #fff;
  padding: 0 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 99;
  height: 64px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
  
  .trigger-btn {
    font-size: 18px;
  }
}

.header-right {
  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    padding: 4px 8px;
    border-radius: 6px;
    
    &:hover {
      background: #f5f5f5;
    }
    
    .user-avatar {
      background: linear-gradient(135deg, #6366f1, #8b5cf6);
    }
    
    .username {
      font-weight: 500;
    }
  }
}

.content {
  background: #f0f2f5;
  min-height: calc(100vh - 64px);
}
</style>
