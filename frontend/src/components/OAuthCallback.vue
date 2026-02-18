<template>
  <div class="oauth-wrap">
    <p>소셜 로그인 처리 중...</p>
  </div>
</template>

<script>
import { setAuth } from '../auth.js'
import api from '../api.js'

export default {
  async mounted() {
    const token = new URLSearchParams(window.location.search).get('token')
    if (!token) {
      this.$toast.error('소셜 로그인에 실패했습니다.')
      this.$router.push('/login')
      return
    }
    try {
      // token을 임시 저장 후 /me로 사용자 정보 조회
      setAuth(null, token)
      const res = await api.me()
      setAuth(res.data, token)
      this.$toast.success('소셜 로그인되었습니다.')
      this.$router.push('/')
    } catch {
      this.$toast.error('로그인 처리 중 오류가 발생했습니다.')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.oauth-wrap {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 80px 0;
  font-size: 16px;
  color: var(--text-muted);
}
</style>
