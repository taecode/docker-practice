import { reactive } from 'vue'

const stored = localStorage.getItem('auth')
const initial = stored ? JSON.parse(stored) : { user: null, token: null }

export const authState = reactive({
  user: initial.user,
  token: initial.token
})

export function setAuth(user, token) {
  authState.user = user
  authState.token = token
  localStorage.setItem('auth', JSON.stringify({ user, token }))
}

export function clearAuth() {
  authState.user = null
  authState.token = null
  localStorage.removeItem('auth')
}
