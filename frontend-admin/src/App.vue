<template>
  <a-config-provider :locale="zhCN" :theme="themeConfig">
    <router-view />
  </a-config-provider>
</template>

<script setup>
import zhCN from 'ant-design-vue/es/locale/zh_CN'

const themeConfig = {
  token: {
    colorPrimary: '#6366f1',
    colorSuccess: '#10b981',
    colorWarning: '#f59e0b',
    colorError: '#ef4444',
    colorInfo: '#6366f1',
    borderRadius: 8,
    fontFamily: "-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, 'PingFang SC', 'Microsoft YaHei', sans-serif"
  },
  components: {
    Button: {
      borderRadius: 8,
      controlHeight: 40
    },
    Input: {
      borderRadius: 8,
      controlHeight: 40
    },
    Select: {
      borderRadius: 8,
      controlHeight: 40
    },
    Table: {
      borderRadius: 12
    },
    Card: {
      borderRadius: 12
    },
    Modal: {
      borderRadius: 12
    }
  }
}
</script>
