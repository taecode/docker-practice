import axios from 'axios'
import { authState, clearAuth } from './auth.js'

const api = axios.create({
  baseURL: '/api'
})

// 요청 인터셉터 – 토큰 자동 주입
api.interceptors.request.use(config => {
  if (authState.token) {
    config.headers.Authorization = `Bearer ${authState.token}`
  }
  return config
})

// 응답 인터셉터 – 401 처리
api.interceptors.response.use(
  res => res,
  err => {
    if (err.response?.status === 401) {
      clearAuth()
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

export default {
  // ── Posts ──
  getPosts(page = 0, size = 10) {
    return api.get('/posts', { params: { page, size } })
  },
  getPost(id) {
    return api.get(`/posts/${id}`)
  },
  createPost(post) {
    return api.post('/posts', post)
  },
  updatePost(id, post) {
    return api.put(`/posts/${id}`, post)
  },
  deletePost(id) {
    return api.delete(`/posts/${id}`)
  },

  // ── Comments ──
  getComments(postId) {
    return api.get(`/posts/${postId}/comments`)
  },
  createComment(postId, comment) {
    return api.post(`/posts/${postId}/comments`, comment)
  },
  deleteComment(postId, commentId) {
    return api.delete(`/posts/${postId}/comments/${commentId}`)
  },

  // ── Auth ──
  register(data) {
    return api.post('/auth/register', data)
  },
  login(data) {
    return api.post('/auth/login', data)
  },
  me() {
    return api.get('/auth/me')
  },

  // ── Notifications ──
  getNotifications() {
    return api.get('/notifications')
  },
  getUnreadCount() {
    return api.get('/notifications/unread-count')
  },
  markRead(id) {
    return api.put(`/notifications/${id}/read`)
  },
  markAllRead() {
    return api.put('/notifications/read-all')
  },

  // ── Admin ──
  getUsers() {
    return api.get('/admin/users')
  },
  changeRole(id, role) {
    return api.put(`/admin/users/${id}/role`, { role })
  },
  lockUser(id, locked) {
    return api.put(`/admin/users/${id}/lock`, { locked })
  },
  deleteUser(id) {
    return api.delete(`/admin/users/${id}`)
  }
}
