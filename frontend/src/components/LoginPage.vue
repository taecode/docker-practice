<template>
  <div class="auth-wrap">
    <div class="auth-card">
      <h2 class="auth-title">로그인</h2>
      <form @submit.prevent="submit" class="auth-form">
        <div class="form-group">
          <label class="form-label">아이디</label>
          <input v-model="form.username" type="text" required placeholder="아이디 입력" class="form-input" />
        </div>
        <div class="form-group">
          <label class="form-label">비밀번호</label>
          <input v-model="form.password" type="password" required placeholder="비밀번호 입력" class="form-input" />
        </div>
        <button type="submit" class="btn btn-primary btn-full">로그인</button>
      </form>
      <div class="social-divider">
        <span>또는 소셜 로그인</span>
      </div>
      <div class="social-buttons">
        <a href="/api/oauth2/authorization/google" class="btn-social btn-google">
          구글로 로그인
        </a>
        <a href="/api/oauth2/authorization/kakao" class="btn-social btn-kakao">
          카카오로 로그인
        </a>
        <a href="/api/oauth2/authorization/naver" class="btn-social btn-naver">
          네이버로 로그인
        </a>
      </div>
      <p class="auth-footer">
        계정이 없으신가요?
        <router-link to="/register" class="auth-link">회원가입</router-link>
      </p>
    </div>
  </div>
</template>

<script>
import api from '../api'
import { setAuth } from '../auth.js'

export default {
  data() {
    return {
      form: { username: '', password: '' }
    }
  },
  methods: {
    async submit() {
      try {
        const res = await api.login(this.form)
        setAuth(res.data.user, res.data.token)
        this.$toast.success('로그인되었습니다.')
        this.$router.push(this.$route.query.redirect || '/')
      } catch (e) {
        this.$toast.error(e.response?.data?.error || '로그인에 실패했습니다.')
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

.social-divider {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 20px 0 16px;
  color: var(--text-muted);
  font-size: 13px;
}
.social-divider::before,
.social-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--border);
}

.social-buttons {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.btn-social {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 11px 14px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
  transition: opacity 0.15s;
}
.btn-social:hover { opacity: 0.85; }

.btn-google {
  background: #fff;
  color: #3c4043;
  border: 1.5px solid var(--border);
}

.btn-kakao {
  background: #fee500;
  color: #191919;
}

.btn-naver {
  background: #03c75a;
  color: #fff;
}
</style>
