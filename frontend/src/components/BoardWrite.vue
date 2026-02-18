<template>
  <div class="write-card">
    <div class="write-header">
      <h2 class="write-title">{{ isEdit ? '게시글 수정' : '새 게시글' }}</h2>
    </div>

    <form @submit.prevent="submitForm" class="write-form">
      <div class="form-group">
        <label class="form-label" for="title">제목</label>
        <input
          id="title"
          v-model="form.title"
          type="text"
          required
          placeholder="제목을 입력하세요"
          class="form-input"
        />
      </div>

      <div class="form-group">
        <label class="form-label" for="content">내용</label>
        <textarea
          id="content"
          v-model="form.content"
          rows="14"
          required
          placeholder="내용을 입력하세요"
          class="form-textarea"
        ></textarea>
      </div>

      <div class="form-actions">
        <router-link to="/" class="btn btn-secondary">취소</router-link>
        <button type="submit" class="btn btn-primary">{{ isEdit ? '수정 완료' : '등록' }}</button>
      </div>
    </form>
  </div>
</template>

<script>
import api from '../api'

export default {
  data() {
    return {
      form: { title: '', content: '' }
    }
  },
  computed: {
    isEdit() {
      return !!this.$route.params.id
    }
  },
  async created() {
    if (this.isEdit) {
      try {
        const res = await api.getPost(this.$route.params.id)
        this.form.title = res.data.title
        this.form.content = res.data.content
      } catch (e) {
        this.$toast.error('게시글을 불러오는데 실패했습니다.')
        this.$router.push('/')
      }
    }
  },
  methods: {
    async submitForm() {
      try {
        if (this.isEdit) {
          await api.updatePost(this.$route.params.id, this.form)
          this.$toast.success('게시글이 수정되었습니다.')
          this.$router.push(`/post/${this.$route.params.id}`)
        } else {
          const res = await api.createPost(this.form)
          this.$toast.success('게시글이 등록되었습니다.')
          this.$router.push(`/post/${res.data.id}`)
        }
      } catch (e) {
        this.$toast.error(e.response?.data?.message || '저장에 실패했습니다.')
      }
    }
  }
}
</script>

<style scoped>
.write-card {
  background: var(--surface);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  overflow: hidden;
}

.write-header {
  padding: 24px 32px 20px;
  border-bottom: 1px solid var(--border);
}

.write-title {
  font-size: 20px;
  font-weight: 700;
}

.write-form {
  padding: 28px 32px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-label {
  font-size: 13px;
  font-weight: 700;
  color: var(--secondary);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.form-input,
.form-textarea {
  padding: 12px 16px;
  border: 1.5px solid var(--border);
  border-radius: 8px;
  font-size: 15px;
  font-family: inherit;
  color: var(--text);
  transition: border-color 0.15s, box-shadow 0.15s;
  background: #fafafa;
}

.form-input:focus,
.form-textarea:focus {
  outline: none;
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.12);
  background: #fff;
}

.form-textarea {
  resize: vertical;
  line-height: 1.7;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 4px;
}
</style>
