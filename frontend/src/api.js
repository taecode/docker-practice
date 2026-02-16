import axios from 'axios'

const api = axios.create({
  baseURL: '/api'
})

export default {
  getPosts() {
    return api.get('/posts')
  },
  getPost(id) {
    return api.get(`/posts/${id}`)
  },
  createPost(post) {
    return api.post('/posts', post)
  },
  updatePost(id, post) {
    return api.put(`/posts/${id}`, post)
  },
  deletePost(id) {
    return api.delete(`/posts/${id}`)
  }
}
