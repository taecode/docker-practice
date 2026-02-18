import { reactive } from 'vue'

const toasts = reactive([])
let nextId = 0

function addToast(type, message, duration = 3000) {
  const id = nextId++
  toasts.push({ id, type, message })
  setTimeout(() => {
    const idx = toasts.findIndex(t => t.id === id)
    if (idx !== -1) toasts.splice(idx, 1)
  }, duration)
}

const toast = {
  success(msg, duration) { addToast('success', msg, duration) },
  error(msg, duration)   { addToast('error',   msg, duration) },
  info(msg, duration)    { addToast('info',    msg, duration) }
}

export const toastPlugin = {
  install(app) {
    app.config.globalProperties.$toast = toast
    app.provide('toast', toast)
  }
}

export { toasts, toast }
