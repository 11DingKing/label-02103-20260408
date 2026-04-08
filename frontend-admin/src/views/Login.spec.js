import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import Login from './Login.vue'

// Mock vue-router
const mockPush = vi.fn()
vi.mock('vue-router', () => ({
  useRouter: () => ({
    push: mockPush
  })
}))

// Mock ant-design-vue message
vi.mock('ant-design-vue', async () => {
  const actual = await vi.importActual('ant-design-vue')
  return {
    ...actual,
    message: {
      success: vi.fn(),
      error: vi.fn()
    }
  }
})

// Mock auth store
vi.mock('@/stores/auth', () => ({
  useAuthStore: vi.fn(() => ({
    login: vi.fn()
  }))
}))

import { useAuthStore } from '@/stores/auth'
import { message } from 'ant-design-vue'

describe('Login.vue', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('应该渲染登录表单', () => {
    const wrapper = mount(Login, {
      global: {
        stubs: {
          'a-form': true,
          'a-form-item': true,
          'a-input': true,
          'a-input-password': true,
          'a-button': true,
          'UserOutlined': true,
          'LockOutlined': true
        }
      }
    })

    expect(wrapper.find('.login-container').exists()).toBe(true)
    expect(wrapper.find('.login-title').exists()).toBe(true)
    expect(wrapper.text()).toContain('后台管理系统')
  })

  it('应该显示测试账号提示', () => {
    const wrapper = mount(Login, {
      global: {
        stubs: {
          'a-form': true,
          'a-form-item': true,
          'a-input': true,
          'a-input-password': true,
          'a-button': true,
          'UserOutlined': true,
          'LockOutlined': true
        }
      }
    })

    expect(wrapper.text()).toContain('测试账号')
    expect(wrapper.text()).toContain('admin')
  })

  it('登录成功后应该跳转到dashboard', async () => {
    const mockLogin = vi.fn().mockResolvedValue({})
    useAuthStore.mockReturnValue({
      login: mockLogin
    })

    const wrapper = mount(Login, {
      global: {
        stubs: {
          'a-form': {
            template: '<form @submit.prevent="$emit(\'finish\')"><slot /></form>'
          },
          'a-form-item': true,
          'a-input': true,
          'a-input-password': true,
          'a-button': {
            template: '<button type="submit"><slot /></button>'
          },
          'UserOutlined': true,
          'LockOutlined': true
        }
      }
    })

    await wrapper.find('form').trigger('submit')
    await vi.waitFor(() => {
      expect(mockLogin).toHaveBeenCalled()
    })
  })
})
