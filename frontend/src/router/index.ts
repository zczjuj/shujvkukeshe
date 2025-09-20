import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import ListPage from '../views/ListPage.vue'
import PublishPage from '../views/PublishPage.vue'
import ClaimsPage from '../views/ClaimsPage.vue'
import RankPage from '../views/RankPage.vue'
import LoginPage from '../views/LoginPage.vue'
import RegisterPage from '../views/RegisterPage.vue'
import AdminClaimsPage from '../views/AdminClaimsPage.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: ListPage },
    { path: '/login', component: LoginPage },
    { path: '/register', component: RegisterPage },
    { path: '/publish', component: PublishPage, meta: { auth: true } },
    { path: '/claims', component: ClaimsPage, meta: { auth: true } },
    { path: '/rank', component: RankPage }
    ,{ path: '/admin/claims', component: AdminClaimsPage, meta: { auth: true } }
  ]
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta?.auth && !auth.isAuthed) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
})

export default router


