<template>
  <div class="auth-wrap">
    <div class="auth-card">
      <h2 class="auth-title">회원가입</h2>
      <form @submit.prevent="submit" class="auth-form">
        <div class="form-group">
          <label class="form-label">아이디</label>
          <input v-model="form.username" type="text" required placeholder="아이디 입력" class="form-input" />
        </div>
        <div class="form-group">
          <label class="form-label">이메일</label>
          <input v-model="form.email" type="email" required placeholder="이메일 입력" class="form-input" />
        </div>
        <div class="form-group">
          <label class="form-label">비밀번호</label>
          <input v-model="form.password" type="password" required placeholder="비밀번호 입력" class="form-input" />
        </div>
        <button type="submit" class="btn btn-primary btn-full">가입하기</button>
      </form>
      <p class="auth-footer">
        이미 계정이 있으신가요?
        <router-link to="/login" class="auth-link">로그인</router-link>
      </p>
    </div>
  </div>
</template>

<script>
import api from '../api'

export default {
  data() {
    return {
      form: { username: '', email: '', password: '' }
    }
  },
  methods: {
    async submit() {
      try {
        await api.register(this.form)
        this.$toast.success('회원가입 완료! 로그인해주세요.')
        this.$router.push('/login')
      } catch (e) {
        this.$toast.error(e.response?.data?.error || '회원가입에 실패했습니다.')
      }
    }
  }
}
</script>

<style scoped>
.auth-wrap {
  display: flex;
  justify-content: center;
  align-items: flex-start;
  padding-top: 60px;
}

.auth-card {
  background: var(--surface);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  padding: 40px 36px;
  width: 100%;
  max-width: 400px;
}

.auth-title {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 28px;
  text-align: center;
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--secondary);
}

.form-input {
  padding: 11px 14px;
  border: 1.5px solid var(--border);
  border-radius: 8px;
  font-size: 14px;
  font-family: inherit;
  transition: border-color 0.15s;
}

.form-input:focus {
  outline: none;
  border-color: var(--primary);
}

.btn-full {
  width: 100%;
  justify-content: center;
  margin-top: 4px;
}

.auth-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: var(--text-muted);
}

.auth-link {
  color: var(--primary);
  font-weight: 600;
  text-decoration: none;
}
.auth-link:hover { text-decoration: underline; }
</style>
