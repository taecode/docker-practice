<template>
  <div class="board-list">
    <!-- 헤더 -->
    <div class="page-header">
      <div>
        <h2 class="page-title">게시글</h2>
        <p class="page-sub" v-if="!loading">총 {{ totalElements }}개</p>
      </div>
      <router-link to="/write" class="btn btn-primary">+ 글쓰기</router-link>
    </div>

    <!-- 로딩 -->
    <div v-if="loading" class="state-box">
      <div class="spinner"></div>
      <p>불러오는 중...</p>
    </div>

    <!-- 게시글 없음 -->
    <div v-else-if="posts.length === 0" class="state-box empty">
      <span class="empty-icon">📄</span>
      <p>아직 게시글이 없습니다.</p>
      <router-link to="/write" class="btn btn-ghost" style="margin-top:12px">첫 글 작성하기</router-link>
    </div>

    <!-- 게시글 목록 -->
    <div v-else>
      <ul class="post-list">
        <li
          v-for="post in posts"
          :key="post.id"
          class="post-item"
          @click="goToDetail(post.id)"
        >
          <div class="post-id">{{ (currentPage * pageSize) + posts.indexOf(post) + 1 }}</div>
          <div class="post-body">
            <span class="post-title">{{ post.title }}</span>
          </div>
          <div class="post-meta">
            <span class="post-author">{{ post.author }}</span>
            <span class="post-date">{{ formatDate(post.createdAt) }}</span>
          </div>
        </li>
      </ul>

      <!-- 페이징 -->
      <div class="pagination" v-if="totalPages > 1">
        <button
          class="page-btn"
          :disabled="currentPage === 0"
          @click="changePage(currentPage - 1)"
        >‹</button>

        <button
          v-for="p in pageNumbers"
          :key="p"
          class="page-btn"
          :class="{ active: p === currentPage }"
          @click="changePage(p)"
        >{{ p + 1 }}</button>

        <button
          class="page-btn"
          :disabled="currentPage === totalPages - 1"
          @click="changePage(currentPage + 1)"
        >›</button>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api'

export default {
  data() {
    return {
      posts: [],
      loading: true,
      currentPage: 0,
      pageSize: 10,
      totalPages: 0,
      totalElements: 0
    }
  },
  computed: {
    pageNumbers() {
      const range = []
      const start = Math.max(0, this.currentPage - 2)
      const end = Math.min(this.totalPages - 1, this.currentPage + 2)
      for (let i = start; i <= end; i++) range.push(i)
      return range
    }
  },
  async created() {
    await this.loadPosts()
  },
  methods: {
    async loadPosts() {
      this.loading = true
      try {
        const res = await api.getPosts(this.currentPage, this.pageSize)
        this.posts = res.data.content
        this.totalPages = res.data.totalPages
        this.totalElements = res.data.totalElements
      } catch (e) {
        alert('게시글을 불러오는데 실패했습니다.')
      } finally {
        this.loading = false
      }
    },
    async changePage(page) {
      this.currentPage = page
      await this.loadPosts()
      window.scrollTo({ top: 0, behavior: 'smooth' })
    },
    goToDetail(id) {
      this.$router.push(`/post/${id}`)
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

<style scoped>
.board-list {
  background: var(--surface);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  overflow: hidden;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 28px 20px;
  border-bottom: 1px solid var(--border);
}

.page-title {
  font-size: 20px;
  font-weight: 700;
  color: var(--text);
}

.page-sub {
  font-size: 13px;
  color: var(--text-muted);
  margin-top: 2px;
}

/* 상태 박스 */
.state-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 64px 24px;
  gap: 12px;
  color: var(--text-muted);
}

.spinner {
  width: 32px;
  height: 32px;
  border: 3px solid var(--border);
  border-top-color: var(--primary);
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-icon {
  font-size: 40px;
}

/* 게시글 목록 */
.post-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.post-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 28px;
  border-bottom: 1px solid var(--border);
  cursor: pointer;
  transition: background 0.12s ease;
}

.post-item:last-child {
  border-bottom: none;
}

.post-item:hover {
  background: #f8f7ff;
}

.post-id {
  flex-shrink: 0;
  width: 36px;
  text-align: center;
  font-size: 13px;
  color: var(--text-muted);
  font-weight: 500;
}

.post-body {
  flex: 1;
  min-width: 0;
}

.post-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  display: block;
}

.post-item:hover .post-title {
  color: var(--primary);
}

.post-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 2px;
  flex-shrink: 0;
}

.post-author {
  font-size: 13px;
  font-weight: 600;
  color: var(--text);
}

.post-date {
  font-size: 12px;
  color: var(--text-muted);
}

/* 페이징 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 6px;
  padding: 20px 28px;
  border-top: 1px solid var(--border);
}

.page-btn {
  min-width: 36px;
  height: 36px;
  padding: 0 10px;
  border: 1.5px solid var(--border);
  border-radius: 8px;
  background: var(--surface);
  color: var(--text);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.12s ease;
}

.page-btn:hover:not(:disabled) {
  border-color: var(--primary);
  color: var(--primary);
}

.page-btn.active {
  background: var(--primary);
  border-color: var(--primary);
  color: #fff;
}

.page-btn:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}
</style>
