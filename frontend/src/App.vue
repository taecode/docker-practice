<template>
  <div id="app">
    <header class="site-header">
      <div class="header-inner">
        <router-link to="/" class="logo">
          <span class="logo-icon">✦</span>
          Board
        </router-link>

        <div class="header-right">
          <!-- 로그인 상태 -->
          <template v-if="authState.user">
            <span class="username">{{ authState.user.username }}</span>
            <router-link
              v-if="authState.user.role === 'ADMIN'"
              to="/admin"
              class="btn btn-ghost btn-sm-h"
            >관리자</router-link>

            <!-- 알림 벨 -->
            <div class="bell-wrap" ref="bellWrap">
              <button class="bell-btn" @click="toggleNotif">
                🔔
                <span v-if="unreadCount > 0" class="badge">{{ unreadCount }}</span>
              </button>

              <!-- 드롭다운 -->
              <div v-if="showNotif" class="notif-dropdown">
                <div class="notif-header">
                  <span>알림</span>
                  <button class="notif-read-all" @click="markAllRead">전체 읽음</button>
                </div>
                <div v-if="notifications.length === 0" class="notif-empty">알림이 없습니다.</div>
                <div
                  v-for="n in notifications"
                  :key="n.id"
                  :class="['notif-item', { unread: !n.read }]"
                  @click="goToPost(n)"
                >
                  <p class="notif-msg">{{ n.message }}</p>
                  <span class="notif-date">{{ formatDate(n.createdAt) }}</span>
                </div>
              </div>
            </div>

            <button class="btn btn-ghost btn-sm-h" @click="logout">로그아웃</button>
          </template>

          <!-- 비로그인 상태 -->
          <template v-else>
            <router-link to="/login" class="btn btn-ghost btn-sm-h">로그인</router-link>
          </template>
        </div>
      </div>
    </header>

    <main class="site-main">
      <router-view />
    </main>

    <ToastContainer />
  </div>
</template>

<script>
import { authState, clearAuth } from './auth.js'
import api from './api.js'
import ToastContainer from './components/ToastContainer.vue'

export default {
  components: { ToastContainer },
  data() {
    return {
      authState,
      showNotif: false,
      notifications: [],
      unreadCount: 0,
      eventSource: null
    }
  },
  mounted() {
    if (authState.token) {
      this.connectSse()
      this.loadUnreadCount()
    }
    document.addEventListener('click', this.handleOutsideClick)
  },
  beforeUnmount() {
    this.disconnectSse()
    document.removeEventListener('click', this.handleOutsideClick)
  },
  watch: {
    'authState.token'(newVal) {
      if (newVal) {
        this.connectSse()
        this.loadUnreadCount()
      } else {
        this.disconnectSse()
        this.unreadCount = 0
        this.notifications = []
      }
    }
  },
  methods: {
    connectSse() {
      this.disconnectSse()
      this.eventSource = new EventSource(`/api/sse/subscribe?token=${authState.token}`)
      this.eventSource.addEventListener('notification', (e) => {
        const data = JSON.parse(e.data)
        this.unreadCount++
        this.$toast.info(data.message)
      })
      this.eventSource.onerror = () => {
        // EventSource auto-reconnects; nothing to do
      }
    },
    disconnectSse() {
      if (this.eventSource) {
        this.eventSource.close()
        this.eventSource = null
      }
    },
    async loadUnreadCount() {
      try {
        const res = await api.getUnreadCount()
        this.unreadCount = res.data.count
      } catch {}
    },
    async toggleNotif() {
      this.showNotif = !this.showNotif
      if (this.showNotif) {
        try {
          const res = await api.getNotifications()
          this.notifications = res.data
          this.unreadCount = this.notifications.filter(n => !n.read).length
        } catch {}
      }
    },
    async goToPost(n) {
      if (!n.read) {
        await api.markRead(n.id).catch(() => {})
        n.read = true
        this.unreadCount = Math.max(0, this.unreadCount - 1)
      }
      this.showNotif = false
      this.$router.push(`/post/${n.postId}`)
    },
    async markAllRead() {
      await api.markAllRead().catch(() => {})
      this.notifications.forEach(n => (n.read = true))
      this.unreadCount = 0
    },
    handleOutsideClick(e) {
      if (this.$refs.bellWrap && !this.$refs.bellWrap.contains(e.target)) {
        this.showNotif = false
      }
    },
    logout() {
      this.disconnectSse()
      clearAuth()
      this.$toast.success('로그아웃되었습니다.')
      this.$router.push('/login')
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const d = new Date(dateStr)
      const now = new Date()
      const diff = now - d
      if (diff < 60000) return '방금 전'
      if (diff < 3600000) return `${Math.floor(diff / 60000)}분 전`
      if (diff < 86400000) return `${Math.floor(diff / 3600000)}시간 전`
      return d.toLocaleDateString('ko-KR')
    }
  }
}
</script>

<style>
:root {
  --primary: #6366f1;
  --primary-hover: #4f46e5;
  --danger: #ef4444;
  --danger-hover: #dc2626;
  --secondary: #64748b;
  --secondary-hover: #475569;
  --bg: #f1f5f9;
  --surface: #ffffff;
  --border: #e2e8f0;
  --text: #1e293b;
  --text-muted: #94a3b8;
  --radius: 12px;
  --shadow: 0 4px 24px rgba(0, 0, 0, 0.07);
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Segoe UI', system-ui, -apple-system, sans-serif;
  background: var(--bg);
  color: var(--text);
  min-height: 100vh;
}

#app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* ── Header ── */
.site-header {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  box-shadow: 0 2px 12px rgba(99, 102, 241, 0.3);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 24px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fff;
  text-decoration: none;
  font-size: 20px;
  font-weight: 700;
  letter-spacing: -0.5px;
}

.logo-icon {
  font-size: 18px;
  opacity: 0.9;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.username {
  color: rgba(255,255,255,0.9);
  font-size: 14px;
  font-weight: 600;
}

/* ── 알림 벨 ── */
.bell-wrap {
  position: relative;
}

.bell-btn {
  background: rgba(255,255,255,0.15);
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 18px;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  position: relative;
  transition: background 0.15s;
}
.bell-btn:hover { background: rgba(255,255,255,0.25); }

.badge {
  position: absolute;
  top: -4px;
  right: -4px;
  background: #ef4444;
  color: #fff;
  font-size: 10px;
  font-weight: 700;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.notif-dropdown {
  position: absolute;
  top: calc(100% + 8px);
  right: 0;
  width: 320px;
  background: var(--surface);
  border-radius: var(--radius);
  box-shadow: 0 8px 32px rgba(0,0,0,0.15);
  overflow: hidden;
  z-index: 200;
}

.notif-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid var(--border);
  font-weight: 700;
  font-size: 14px;
  color: var(--text);
}

.notif-read-all {
  background: none;
  border: none;
  font-size: 12px;
  color: var(--primary);
  cursor: pointer;
  font-weight: 600;
}
.notif-read-all:hover { text-decoration: underline; }

.notif-empty {
  padding: 24px;
  text-align: center;
  color: var(--text-muted);
  font-size: 14px;
}

.notif-item {
  padding: 12px 16px;
  cursor: pointer;
  border-bottom: 1px solid var(--border);
  transition: background 0.1s;
}
.notif-item:last-child { border-bottom: none; }
.notif-item:hover { background: #f8f7ff; }
.notif-item.unread { background: #f0f0ff; }

.notif-msg {
  font-size: 13px;
  color: var(--text);
  line-height: 1.5;
  margin-bottom: 4px;
}

.notif-date {
  font-size: 11px;
  color: var(--text-muted);
}

/* ── Main ── */
.site-main {
  flex: 1;
  max-width: 900px;
  width: 100%;
  margin: 32px auto;
  padding: 0 24px 40px;
}

/* ── Global Buttons ── */
.btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 9px 20px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
  transition: all 0.15s ease;
  line-height: 1;
}

.btn-sm-h {
  padding: 7px 14px;
  font-size: 13px;
}

.btn-primary {
  background: var(--primary);
  color: #fff;
}
.btn-primary:hover {
  background: var(--primary-hover);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.35);
}

.btn-danger {
  background: var(--danger);
  color: #fff;
}
.btn-danger:hover {
  background: var(--danger-hover);
  transform: translateY(-1px);
}

.btn-secondary {
  background: var(--secondary);
  color: #fff;
}
.btn-secondary:hover {
  background: var(--secondary-hover);
  transform: translateY(-1px);
}

.btn-ghost {
  background: rgba(255,255,255,0.15);
  color: #fff;
  border: 1.5px solid rgba(255,255,255,0.4);
}
.btn-ghost:hover {
  background: rgba(255,255,255,0.25);
}
</style>
