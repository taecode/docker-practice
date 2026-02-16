<template>
  <div>
    <div class="list-header">
      <h2>게시글 목록</h2>
      <router-link to="/write" class="btn btn-primary">글쓰기</router-link>
    </div>

    <div v-if="loading" class="loading">로딩 중...</div>

    <table v-else-if="posts.length > 0" class="post-table">
      <thead>
        <tr>
          <th class="col-id">번호</th>
          <th class="col-title">제목</th>
          <th class="col-author">작성자</th>
          <th class="col-date">작성일</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="post in posts" :key="post.id" @click="goToDetail(post.id)">
          <td>{{ post.id }}</td>
          <td>{{ post.title }}</td>
          <td>{{ post.author }}</td>
          <td>{{ formatDate(post.createdAt) }}</td>
        </tr>
      </tbody>
    </table>

    <p v-else class="empty">게시글이 없습니다.</p>
  </div>
</template>

<script>
import api from '../api'

export default {
  data() {
    return {
      posts: [],
      loading: true
    }
  },
  async created() {
    try {
      const res = await api.getPosts()
      this.posts = res.data
    } catch (e) {
      alert('게시글을 불러오는데 실패했습니다.')
    } finally {
      this.loading = false
    }
  },
  methods: {
    goToDetail(id) {
      this.$router.push(`/post/${id}`)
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
.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.post-table {
  width: 100%;
  border-collapse: collapse;
}

.post-table th,
.post-table td {
  padding: 12px 8px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.post-table th {
  background: #f8f9fa;
  font-weight: 600;
}

.post-table tbody tr {
  cursor: pointer;
}

.post-table tbody tr:hover {
  background: #f0f4ff;
}

.col-id { width: 60px; }
.col-author { width: 100px; }
.col-date { width: 100px; }

.empty {
  text-align: center;
  color: #999;
  padding: 40px;
}

.loading {
  text-align: center;
  color: #999;
  padding: 40px;
}
</style>
