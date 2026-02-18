<template>
  <div class="admin-wrap">
    <h2 class="admin-title">회원 관리</h2>

    <div v-if="loading" class="admin-loading">불러오는 중...</div>
    <div v-else-if="error" class="admin-error">{{ error }}</div>
    <div v-else>
      <table class="admin-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>아이디</th>
            <th>이메일</th>
            <th>가입방식</th>
            <th>역할</th>
            <th>상태</th>
            <th>가입일</th>
            <th>관리</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="u in users" :key="u.id">
            <td>{{ u.id }}</td>
            <td>{{ u.username }}</td>
            <td>{{ u.email || '-' }}</td>
            <td>
              <span :class="['badge-provider', 'provider-' + u.provider.toLowerCase()]">
                {{ u.provider }}
              </span>
            </td>
            <td>
              <span :class="['badge-role', u.role === 'ADMIN' ? 'role-admin' : 'role-user']">
                {{ u.role }}
              </span>
            </td>
            <td>
              <span :class="['badge-status', u.locked ? 'status-locked' : 'status-active']">
                {{ u.locked ? '잠김' : '활성' }}
              </span>
            </td>
            <td>{{ formatDate(u.createdAt) }}</td>
            <td class="action-cell">
              <button
                class="btn-action btn-role"
                @click="toggleRole(u)"
                :title="u.role === 'ADMIN' ? 'USER로 변경' : 'ADMIN으로 변경'"
              >{{ u.role === 'ADMIN' ? '↓USER' : '↑ADMIN' }}</button>
              <button
                class="btn-action btn-lock"
                @click="toggleLock(u)"
                :title="u.locked ? '잠금 해제' : '계정 잠금'"
              >{{ u.locked ? '해제' : '잠금' }}</button>
              <button
                class="btn-action btn-delete"
                @click="deleteUser(u)"
                title="삭제"
              >삭제</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script>
import api from '../api.js'

export default {
  data() {
    return {
      users: [],
      loading: true,
      error: null
    }
  },
  async mounted() {
    await this.loadUsers()
  },
  methods: {
    async loadUsers() {
      this.loading = true
      this.error = null
      try {
        const res = await api.getUsers()
        this.users = res.data
      } catch (e) {
        this.error = e.response?.data?.error || '회원 목록을 불러오지 못했습니다.'
      } finally {
        this.loading = false
      }
    },
    async toggleRole(u) {
      const newRole = u.role === 'ADMIN' ? 'USER' : 'ADMIN'
      try {
        const res = await api.changeRole(u.id, newRole)
        Object.assign(u, res.data)
        this.$toast.success(`${u.username}의 역할이 ${newRole}로 변경되었습니다.`)
      } catch (e) {
        this.$toast.error(e.response?.data?.error || '역할 변경에 실패했습니다.')
      }
    },
    async toggleLock(u) {
      const newLocked = !u.locked
      try {
        const res = await api.lockUser(u.id, newLocked)
        Object.assign(u, res.data)
        this.$toast.success(`${u.username} 계정이 ${newLocked ? '잠겼습니다' : '활성화되었습니다'}.`)
      } catch (e) {
        this.$toast.error(e.response?.data?.error || '잠금 변경에 실패했습니다.')
      }
    },
    async deleteUser(u) {
      if (!confirm(`'${u.username}' 계정을 정말 삭제하시겠습니까?`)) return
      try {
        await api.deleteUser(u.id)
        this.users = this.users.filter(x => x.id !== u.id)
        this.$toast.success(`${u.username} 계정이 삭제되었습니다.`)
      } catch (e) {
        this.$toast.error(e.response?.data?.error || '삭제에 실패했습니다.')
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return '-'
      return new Date(dateStr).toLocaleDateString('ko-KR')
    }
  }
}
</script>

<style scoped>
.admin-wrap {
  padding: 8px 0;
}

.admin-title {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 20px;
}

.admin-loading, .admin-error {
  text-align: center;
  padding: 40px;
  color: var(--text-muted);
}
.admin-error { color: var(--danger); }

.admin-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
  background: var(--surface);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  overflow: hidden;
}

.admin-table th {
  background: #f8fafc;
  color: var(--secondary);
  font-weight: 600;
  padding: 10px 12px;
  text-align: left;
  border-bottom: 1px solid var(--border);
  white-space: nowrap;
}

.admin-table td {
  padding: 10px 12px;
  border-bottom: 1px solid var(--border);
  vertical-align: middle;
}

.admin-table tr:last-child td { border-bottom: none; }

.badge-provider, .badge-role, .badge-status {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 600;
}

.provider-local { background: #e2e8f0; color: #475569; }
.provider-google { background: #fef3c7; color: #92400e; }
.provider-kakao { background: #fef9c3; color: #854d0e; }
.provider-naver { background: #dcfce7; color: #166534; }

.role-admin { background: #ede9fe; color: #6d28d9; }
.role-user { background: #e0f2fe; color: #0369a1; }

.status-active { background: #dcfce7; color: #166534; }
.status-locked { background: #fee2e2; color: #991b1b; }

.action-cell {
  display: flex;
  gap: 4px;
  flex-wrap: nowrap;
}

.btn-action {
  padding: 4px 8px;
  border: none;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
  white-space: nowrap;
  transition: opacity 0.15s;
}
.btn-action:hover { opacity: 0.8; }

.btn-role { background: #ede9fe; color: #6d28d9; }
.btn-lock { background: #fef3c7; color: #92400e; }
.btn-delete { background: #fee2e2; color: #991b1b; }
</style>
