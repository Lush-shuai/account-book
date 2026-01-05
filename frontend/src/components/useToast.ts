import { ref, watchEffect } from 'vue'

type ToastType = 'success' | 'error' | 'warning' | 'info'

interface ToastOptions {
  message: string
  type?: ToastType
  duration?: number
}

let showToastRef: ((options: ToastOptions) => void) | null = null

export function useToast() {
  const visible = ref(false)
  const message = ref('')
  const type = ref<ToastType>('success')

  const show = (options: ToastOptions) => {
    message.value = options.message
    type.value = options.type || 'success'
    visible.value = true

    const duration = options.duration || 2000
    setTimeout(() => {
      visible.value = false
    }, duration)
  }

  // 注册全局toast显示方法
  showToastRef = show

  return {
    visible,
    message,
    type
  }
}

export const toast = {
  success(message: string, duration?: number) {
    showToastRef?.({ message, type: 'success', duration })
  },
  error(message: string, duration?: number) {
    showToastRef?.({ message, type: 'error', duration })
  },
  warning(message: string, duration?: number) {
    showToastRef?.({ message, type: 'warning', duration })
  },
  info(message: string, duration?: number) {
    showToastRef?.({ message, type: 'info', duration })
  }
}
