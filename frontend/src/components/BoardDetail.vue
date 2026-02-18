<template>
  <div v-if="post" class="board-detail">

    <!-- 게시글 본문 -->
    <div class="post-card">
      <div class="post-header">
        <h1 class="post-title">{{ post.title }}</h1>
        <div class="post-meta">
          <span class="avatar">{{ post.author.charAt(0).toUpperCase() }}</span>
          <span class="author">{{ post.author }}</span>
          <span class="sep">·</span>
          <span class="date">{{ formatDate(post.createdAt) }}</span>
        </div>
      </div>
      <div class="post-content">{{ post.content }}</div>
      <div class="post-actions">
        <template v-if="isPostOwner">
          <router-link :to="`/edit/${post.id}`" class="btn btn-ghost-dark">수정</router-link>
          <button class="btn btn-danger" @click="deletePost">삭제</button>
        </template>
        <router-link to="/" class="btn btn-secondary">← 목록</router-link>
      </div>
    </div>

    <!-- 댓글 섹션 -->
    <div class="comment-section">
      <h3 class="comment-heading">댓글 <span class="comment-count">{{ totalCommentCount }}</span></h3>

      <div v-if="topComments.length === 0 && !loading" class="no-comment">
        첫 번째 댓글을 남겨보세요.
      </div>

      <div v-for="comment in topComments" :key="comment.id" class="comment-thread">

        <!-- 댓글 -->
        <div class="comment-item">
          <div class="comment-avatar">{{ comment.author.charAt(0).toUpperCase() }}</div>
          <div class="comment-body">
            <div class="comment-top">
              <span class="comment-author">{{ comment.author }}</span>
              <span class="comment-date">{{ formatDate(comment.createdAt) }}</span>
            </div>
            <p class="comment-text">{{ comment.content }}</p>
            <div class="comment-footer">
              <button v-if="isLoggedIn" class="reply-toggle" @click="toggleReplyForm(comment.id)">
                {{ replyFormOpen === comment.id ? '취소' : '답글 달기' }}
              </button>
              <button v-if="isCommentOwner(comment)" class="btn-delete" @click="deleteComment(comment.id)">삭제</button>
            </div>

            <!-- 답글 작성 폼 -->
            <div v-if="replyFormOpen === comment.id" class="reply-form">
              <textarea v-model="replyDraft.content" placeholder="답글을 입력하세요." rows="2" class="form-textarea sm"></textarea>
              <button class="btn btn-primary btn-sm" @click="submitReply(comment.id)">등록</button>
            </div>
          </div>
        </div>

        <!-- 대댓글(replies) -->
        <div
          v-for="reply in repliesOf(comment.id)"
          :key="reply.id"
          class="comment-item reply-item"
        >
          <div class="comment-avatar reply-avatar">{{ reply.author.charAt(0).toUpperCase() }}</div>
          <div class="comment-body">
            <div class="comment-top">
              <span class="reply-badge">↳</span>
              <span class="comment-author">{{ reply.author }}</span>
              <span class="comment-date">{{ formatDate(reply.createdAt) }}</span>
            </div>
            <p class="comment-text">{{ reply.content }}</p>
            <div class="comment-footer">
              <button v-if="isCommentOwner(reply)" class="btn-delete" @click="deleteComment(reply.id)">삭제</button>
            </div>
          </div>
        </div>

      </div>

      <!-- 댓글 작성 폼 -->
      <div v-if="isLoggedIn" class="new-comment-form">
        <h4 class="form-title">댓글 작성</h4>
        <textarea v-model="newComment.content" placeholder="댓글 내용을 입력하세요." rows="3" class="form-textarea"></textarea>
        <div class="form-actions">
          <button class="btn btn-primary" @click="submitComment">등록</button>
        </div>
      </div>
      <div v-else class="login-prompt">
        <router-link to="/login">로그인</router-link> 후 댓글을 작성할 수 있습니다.
      </div>
    </div>

  </div>
  <div v-else class="loading-box">
    <div class="spinner"></div>
    <p>불러오는 중...</p>
  </div>
</template>

<script>
import api from '../api'
import { authState } from '../auth.js'

export default {
  data() {
    return {
      post: null,
      comments: [],
      loading: false,
      newComment: { content: '' },
      replyFormOpen: null,
      replyDraft: { content: '' },
      authState
    }
  },
  computed: {
    isLoggedIn() {
      return !!authState.user
    },
    isPostOwner() {
      return authState.user && this.post && this.post.userId === authState.user.id
    },
    topComments() {
      return this.comments.filter(c => !c.parentId)
    },
    totalCommentCount() {
      return this.comments.length
    }
  },
  async created() {
    try {
      const res = await api.getPost(this.$route.params.id)
      this.post = res.data
      await this.loadComments()
    } catch (e) {
      this.$toast.error('게시글을 불러오는데 실패했습니다.')
      this.$router.push('/')
    }
  },
  methods: {
    isCommentOwner(comment) {
      return authState.user && comment.userId === authState.user.id
    },
    repliesOf(parentId) {
      return this.comments.filter(c => c.parentId === parentId)
    },
    async loadComments() {
      const res = await api.getComments(this.post.id)
      this.comments = res.data
    },
    async submitComment() {
      if (!this.newComment.content.trim()) {
        this.$toast.error('내용을 입력해주세요.')
        return
      }
      try {
        await api.createComment(this.post.id, this.newComment)
        this.newComment = { content: '' }
        await this.loadComments()
        this.$toast.success('댓글이 등록되었습니다.')
      } catch (e) {
        this.$toast.error('댓글 등록에 실패했습니다.')
      }
    },
    toggleReplyForm(commentId) {
      if (this.replyFormOpen === commentId) {
        this.replyFormOpen = null
      } else {
        this.replyFormOpen = commentId
        this.replyDraft = { content: '' }
      }
    },
    async submitReply(parentId) {
      if (!this.replyDraft.content.trim()) {
        this.$toast.error('내용을 입력해주세요.')
        return
      }
      try {
        await api.createComment(this.post.id, {
          content: this.replyDraft.content,
          parentId
        })
        this.replyFormOpen = null
        this.replyDraft = { content: '' }
        await this.loadComments()
        this.$toast.success('답글이 등록되었습니다.')
      } catch (e) {
        this.$toast.error('답글 등록에 실패했습니다.')
      }
    },
    async deleteComment(commentId) {
      if (!confirm('댓글을 삭제하시겠습니까?')) return
      try {
        await api.deleteComment(this.post.id, commentId)
        await this.loadComments()
        this.$toast.success('댓글이 삭제되었습니다.')
      } catch (e) {
        this.$toast.error('댓글 삭제에 실패했습니다.')
      }
    },
    async deletePost() {
      if (!confirm('게시글을 삭제하시겠습니까?')) return
      try {
        await api.deletePost(this.post.id)
        this.$toast.success('게시글이 삭제되었습니다.')
        this.$router.push('/')
      } catch (e) {
        this.$toast.error('삭제에 실패했습니다.')
      }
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
/* ── 게시글 카드 ── */
.post-card {
  background: var(--surface);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  padding: 32px 36px;
  margin-bottom: 20px;
}

.post-header {
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border);
}

.post-title {
  font-size: 24px;
  font-weight: 700;
  line-height: 1.35;
  color: var(--text);
  margin-bottom: 14px;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-muted);
  font-size: 14px;
}

.avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
}

.author {
  font-weight: 600;
  color: var(--text);
}

.sep {
  color: var(--border);
}

.post-content {
  font-size: 16px;
  line-height: 1.85;
  white-space: pre-wrap;
  min-height: 120px;
  color: #374151;
  margin-bottom: 28px;
}

.post-actions {
  display: flex;
  gap: 8px;
  padding-top: 20px;
  border-top: 1px solid var(--border);
}

.btn-ghost-dark {
  display: inline-flex;
  align-items: center;
  padding: 9px 20px;
  border: 1.5px solid var(--primary);
  border-radius: 8px;
  background: transparent;
  color: var(--primary);
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
  cursor: pointer;
  transition: all 0.15s;
}
.btn-ghost-dark:hover {
  background: var(--primary);
  color: #fff;
}

/* ── 댓글 섹션 ── */
.comment-section {
  background: var(--surface);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  padding: 28px 36px;
}

.comment-heading {
  font-size: 17px;
  font-weight: 700;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.comment-count {
  background: var(--primary);
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: 20px;
}

.no-comment {
  text-align: center;
  color: var(--text-muted);
  padding: 32px 0;
  font-size: 14px;
}

.comment-thread {
  margin-bottom: 8px;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 14px 0;
  border-bottom: 1px solid var(--border);
}

.comment-thread:last-of-type .comment-item:last-child {
  border-bottom: none;
}

.comment-avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 700;
  flex-shrink: 0;
}

.reply-item {
  padding-left: 46px;
  background: #fafafc;
  border-radius: 8px;
  margin-left: 16px;
  border-bottom: none !important;
  margin-bottom: 4px;
}

.reply-avatar {
  width: 26px;
  height: 26px;
  font-size: 11px;
  background: linear-gradient(135deg, #10b981, #059669);
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-top {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 5px;
}

.reply-badge {
  color: var(--primary);
  font-weight: 700;
}

.comment-author {
  font-size: 14px;
  font-weight: 700;
  color: var(--text);
}

.comment-date {
  font-size: 12px;
  color: var(--text-muted);
}

.comment-text {
  font-size: 14px;
  line-height: 1.7;
  color: #374151;
  white-space: pre-wrap;
  margin-bottom: 8px;
}

.comment-footer {
  display: flex;
  gap: 10px;
}

.reply-toggle {
  background: none;
  border: none;
  font-size: 12px;
  font-weight: 600;
  color: var(--primary);
  cursor: pointer;
  padding: 0;
}
.reply-toggle:hover { text-decoration: underline; }

.btn-delete {
  background: none;
  border: none;
  font-size: 12px;
  color: var(--text-muted);
  cursor: pointer;
  padding: 0;
}
.btn-delete:hover { color: var(--danger); }

.reply-form {
  margin-top: 10px;
  background: #f8f7ff;
  border-radius: 8px;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  border: 1px solid #e0e0f5;
}

.new-comment-form {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 2px dashed var(--border);
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.login-prompt {
  margin-top: 24px;
  padding: 16px;
  text-align: center;
  color: var(--text-muted);
  font-size: 14px;
  border-top: 2px dashed var(--border);
}

.login-prompt a {
  color: var(--primary);
  font-weight: 600;
}

.form-title {
  font-size: 15px;
  font-weight: 700;
  color: var(--text);
}

.form-textarea {
  padding: 10px 14px;
  border: 1.5px solid var(--border);
  border-radius: 8px;
  font-size: 14px;
  font-family: inherit;
  resize: vertical;
  transition: border-color 0.15s;
}

.form-textarea.sm {
  padding: 7px 10px;
  font-size: 13px;
}

.form-textarea:focus {
  outline: none;
  border-color: var(--primary);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
}

.btn-sm {
  padding: 6px 16px;
  font-size: 13px;
}

.loading-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
  gap: 16px;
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
</style>
