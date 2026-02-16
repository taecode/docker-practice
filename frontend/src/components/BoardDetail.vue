<template>
  <div v-if="post">
    <h2>{{ post.title }}</h2>
    <div class="meta">
      <span>작성자: {{ post.author }}</span>
      <span>작성일: {{ formatDate(post.createdAt) }}</span>
      <span v-if="post.updatedAt !== post.createdAt">수정일: {{ formatDate(post.updatedAt) }}</span>
    </div>
    <div class="content">{{ post.content }}</div>
    <div class="actions">
      <router-link :to="`/edit/${post.id}`" class="btn btn-primary">수정</router-link>
      <button class="btn btn-danger" @click="deletePost">삭제</button>
      <router-link to="/" class="btn btn-secondary">목록</router-link>
    </div>
  </div>
  <div v-else class="loading">로딩 중...</div>
</template>

<script>
import api from '../api'

export default {
  data() {
    return {
      post: null
    }
  },
  async created() {
    try {
      const res = await api.getPost(this.$route.params.id)
      this.post = res.data
    } catch (e) {
      alert('게시글을 불러오는데 실패했습니다.')
      this.$router.push('/')
    }
  },
  methods: {
    async deletePost() {
      if (!confirm('정말 삭제하시겠습니까?')) return
      try {
        await api.deletePost(this.post.id)
        this.$router.push('/')
      } catch (e) {
        alert('삭제에 실패했습니다.')
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const d = new Date(dateStr)
      return d.toLocaleDateString('ko-KR')
    }
  }
}
</script>

<style scoped>
h2 {
  margin-bottom: 12px;
}

.meta {
  color: #888;
  font-size: 14px;
  margin-bottom: 24px;
  padding-bottom: 12px;
  border-bottom: 1px solid #eee;
}

.meta span {
  margin-right: 16px;
}

.content {
  min-height: 200px;
  line-height: 1.8;
  white-space: pre-wrap;
  margin-bottom: 24px;
}

.actions {
  display: flex;
  gap: 8px;
  padding-top: 16px;
  border-top: 1px solid #eee;
}

.loading {
  text-align: center;
  color: #999;
  padding: 40px;
}
</style>
