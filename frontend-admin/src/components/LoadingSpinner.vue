<template>
  <div class="loading-spinner" :class="{ fullscreen }">
    <div class="spinner-wrapper">
      <div class="spinner">
        <div class="spinner-ring"></div>
        <div class="spinner-ring"></div>
        <div class="spinner-ring"></div>
      </div>
      <p v-if="text" class="spinner-text">{{ text }}</p>
    </div>
  </div>
</template>

<script setup>
defineProps({
  fullscreen: { type: Boolean, default: false },
  text: { type: String, default: '' }
})
</script>

<style lang="scss" scoped>
.loading-spinner {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  
  &.fullscreen {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(255, 255, 255, 0.9);
    backdrop-filter: blur(4px);
    z-index: 9999;
  }
}

.spinner-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.spinner {
  position: relative;
  width: 48px;
  height: 48px;
}

.spinner-ring {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 3px solid transparent;
  
  &:nth-child(1) {
    border-top-color: #6366f1;
    animation: spin 1s linear infinite;
  }
  
  &:nth-child(2) {
    border-right-color: #8b5cf6;
    animation: spin 1.5s linear infinite reverse;
  }
  
  &:nth-child(3) {
    border-bottom-color: #a78bfa;
    animation: spin 2s linear infinite;
  }
}

.spinner-text {
  color: #64748b;
  font-size: 14px;
  font-weight: 500;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
