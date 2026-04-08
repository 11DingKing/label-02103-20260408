<template>
  <div class="empty-state">
    <div class="empty-illustration">
      <svg viewBox="0 0 200 200" fill="none" xmlns="http://www.w3.org/2000/svg">
        <circle cx="100" cy="100" r="80" fill="#f1f5f9"/>
        <rect x="60" y="70" width="80" height="60" rx="8" fill="#e2e8f0"/>
        <rect x="70" y="80" width="60" height="8" rx="4" fill="#cbd5e1"/>
        <rect x="70" y="95" width="40" height="6" rx="3" fill="#cbd5e1"/>
        <rect x="70" y="108" width="50" height="6" rx="3" fill="#cbd5e1"/>
        <circle cx="140" cy="140" r="30" fill="#6366f1" opacity="0.2"/>
        <path d="M130 140L140 150L155 130" stroke="#6366f1" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/>
      </svg>
    </div>
    <h3 class="empty-title">{{ title }}</h3>
    <p class="empty-description">{{ description }}</p>
    <slot name="action">
      <a-button v-if="actionText" type="primary" @click="$emit('action')">
        <template #icon><PlusOutlined /></template>
        {{ actionText }}
      </a-button>
    </slot>
  </div>
</template>

<script setup>
import { PlusOutlined } from '@ant-design/icons-vue'

defineProps({
  title: { type: String, default: '暂无数据' },
  description: { type: String, default: '当前没有可显示的内容' },
  actionText: { type: String, default: '' }
})

defineEmits(['action'])
</script>

<style lang="scss" scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
}

.empty-illustration {
  width: 160px;
  height: 160px;
  margin-bottom: 24px;
  animation: float 3s ease-in-out infinite;
  
  svg {
    width: 100%;
    height: 100%;
  }
}

.empty-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 8px;
}

.empty-description {
  font-size: 14px;
  color: #64748b;
  margin: 0 0 24px;
  max-width: 300px;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}
</style>
