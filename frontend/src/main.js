import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import BoardList from './components/BoardList.vue'
import BoardWrite from './components/BoardWrite.vue'
import BoardDetail from './components/BoardDetail.vue'

const routes = [
  { path: '/', component: BoardList },
  { path: '/write', component: BoardWrite },
  { path: '/edit/:id', component: BoardWrite },
  { path: '/post/:id', component: BoardDetail }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

createApp(App).use(router).mount('#app')
