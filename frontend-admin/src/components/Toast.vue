<template>
  <Teleport to="body">
    <Transition name="toast">
      <div v-if="visible" class="toast-container" :class="type">
        <div class="toast-icon">
          <CheckCircleOutlined v-if="type === 'success'" />
          <CloseCircleOutlined v-else-if="type === 'error'" />
          <ExclamationCircleOutlined v-else-if="type === 'warning'" />
          <InfoCircleOutlined v-else />
        </div>
        <div class="toast-content">
          <div class="toast-title">{{ title }}</div>
          <div class="toast-message" v-if="message">{{ message }}</div>
        </div>
        <button class="toast-close" @click="close">
          <CloseOutlined />
        </button>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { ref, watch } from 'vue'
import { 
  CheckCircleOutlined, 
  CloseCircleOutlined, 
  ExclamationCircleOutlined, 
  InfoCircleOutlined,
  CloseOutlined 
} from '@ant-design/icons-vue'

const props = defineProps({
  modelValue: Boolean,
  type: { type: String, default: 'info' },
  title: { type: String, default: '' },
  message: { type: String, default: '' },
  duration: { type: Number, default: 3000 }
})

const emit = defineEmits(['update:modelValue'])

const visible = ref(props.modelValue)

watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val && props.duration > 0) {
    setTimeout(() => close(), props.duration)
  }
})

const close = () => {
  visible.value = false
  emit('update:modelValue', false)
}
</script>

<style lang="scss" scoped>
.toast-container {
  position: fixed;
  top: 24px;
  right: 24px;
  z-index: 9999;
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
  min-width: 320px;
  max-width: 420px;
  
  &.success {
    border-left: 4px solid #10b981;
    .toast-icon { color: #10b981; background: rgba(16, 185, 129, 0.1); }
  }
  
  &.error {
    border-left: 4px solid #ef4444;
    .toast-icon { color: #ef4444; background: rgba(239, 68, 68, 0.1); }
  }
  
  &.warning {
    border-left: 4px solid #f59e0b;
    .toast-icon { color: #f59e0b; background: rgba(245, 158, 11, 0.1); }
  }
  
  &.info {
    border-left: 4px solid #6366f1;
    .toast-icon { color: #6366f1; background: rgba(99, 102, 241, 0.1); }
  }
}

.toast-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.toast-content {
  flex: 1;
  
  .toast-title {
    font-weight: 600;
    color: #1e293b;
    font-size: 15px;
  }
  
  .toast-message {
    color: #64748b;
    font-size: 13px;
    margin-top: 4px;
  }
}

.toast-close {
  background: none;
  border: none;
  color: #94a3b8;
  cursor: pointer;
  padding: 4px;
  border-radius: 6px;
  transition: all 0.2s;
  
  &:hover {
    background: #f1f5f9;
    color: #64748b;
  }
}

.toast-enter-active,
.toast-leave-active {
  transition: all 0.3s ease;
}

.toast-enter-from {
  opacity: 0;
  transform: translateX(100px);
}

.toast-leave-to {
  opacity: 0;
  transform: translateX(100px);
}
</style>
