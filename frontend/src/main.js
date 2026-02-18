import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import BoardList from './components/BoardList.vue'
import BoardWrite from './components/BoardWrite.vue'
import BoardDetail from './components/BoardDetail.vue'
import LoginPage from './components/LoginPage.vue'
import RegisterPage from './components/RegisterPage.vue'
import OAuthCallback from './components/OAuthCallback.vue'
import AdminPage from './components/AdminPage.vue'
import { toastPlugin } from './toast.js'
import { authState } from './auth.js'

const routes = [
  { path: '/', component: BoardList },
  { path: '/write', component: BoardWrite, meta: { requiresAuth: true } },
  { path: '/edit/:id', component: BoardWrite, meta: { requiresAuth: true } },
  { path: '/post/:id', component: BoardDetail },
  { path: '/login', component: LoginPage },
  { path: '/register', component: RegisterPage },
  { path: '/oauth-callback', component: OAuthCallback },
  { path: '/admin', component: AdminPage, meta: { requiresAdmin: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  if (to.meta.requiresAdmin) {
    if (!authState.token || authState.user?.role !== 'ADMIN') {
      return next('/')
    }
  }
  if (to.meta.requiresAuth && !authState.token) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }
  next()
})

createApp(App)
  .use(router)
  .use(toastPlugin)
  .mount('#app')
