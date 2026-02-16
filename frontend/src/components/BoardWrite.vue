<template>
  <div>
    <h2>{{ isEdit ? '게시글 수정' : '글쓰기' }}</h2>
    <form @submit.prevent="submitForm">
      <div class="form-group">
        <label for="title">제목</label>
        <input id="title" v-model="form.title" type="text" required placeholder="제목을 입력하세요" />
      </div>
      <div class="form-group">
        <label for="author">작성자</label>
        <input id="author" v-model="form.author" type="text" required placeholder="작성자를 입력하세요" />
      </div>
      <div class="form-group">
        <label for="content">내용</label>
        <textarea id="content" v-model="form.content" rows="10" required placeholder="내용을 입력하세요"></textarea>
      </div>
      <div class="actions">
        <button type="submit" class="btn btn-primary">{{ isEdit ? '수정' : '등록' }}</button>
        <router-link to="/" class="btn btn-secondary">취소</router-link>
      </div>
    </form>
  </div>
</template>

<script>
import api from '../api'

export default {
  data() {
    return {
      form: {
        title: '',
        content: '',
        author: ''
      }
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
        this.form.author = res.data.author
      } catch (e) {
        alert('게시글을 불러오는데 실패했습니다.')
        this.$router.push('/')
      }
    }
  },
  methods: {
    async submitForm() {
      try {
        if (this.isEdit) {
          await api.updatePost(this.$route.params.id, this.form)
          this.$router.push(`/post/${this.$route.params.id}`)
        } else {
          const res = await api.createPost(this.form)
          this.$router.push(`/post/${res.data.id}`)
        }
      } catch (e) {
        alert('저장에 실패했습니다.')
      }
    }
  }
}
</script>

<style scoped>
h2 {
  margin-bottom: 20px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  font-weight: 600;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  font-family: inherit;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #4a90d9;
}

.actions {
  display: flex;
  gap: 8px;
  margin-top: 20px;
}
</style>
