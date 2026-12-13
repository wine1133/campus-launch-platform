import { createRouter, createWebHashHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  {
    path: '/',
    component: () => import('../layouts/PublicLayout.vue'),
    children: [
      { path: '', name: 'home', component: () => import('../views/HomePage.vue') },
      { path: 'projects', name: 'projects', component: () => import('../views/ProjectsPage.vue') },
      { path: 'projects/:id', name: 'project-detail', component: () => import('../views/ProjectDetailPage.vue') },
      { path: 'competitions', name: 'competitions', component: () => import('../views/CompetitionsPage.vue') },
      { path: 'qa', name: 'qa', component: () => import('../views/QaPage.vue') },
      { path: 'qa/:id', name: 'qa-detail', component: () => import('../views/QaDetailPage.vue') },
      { path: 'announcements', name: 'announcements', component: () => import('../views/AnnouncementPage.vue') },
      { path: 'announcements/:id', name: 'announcement-detail', component: () => import('../views/AnnouncementDetailPage.vue') },
      { path: 'promotions', name: 'promotions', component: () => import('../views/PromotionsPage.vue') },
      { path: 'promotions/:id', name: 'promotion-detail', component: () => import('../views/PromotionDetailPage.vue') }
    ]
  },
  { path: '/login', name: 'login', component: () => import('../views/LoginPage.vue') },
  { path: '/register', name: 'register', component: () => import('../views/RegisterPage.vue') },
  {
    path: '/portal',
    component: () => import('../layouts/PortalLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: 'dashboard', name: 'portal-dashboard', component: () => import('../views/PortalDashboard.vue') },
      { path: 'tasks', name: 'portal-tasks', component: () => import('../views/TasksPage.vue') },
      { path: 'favorites', name: 'portal-favorites', component: () => import('../views/FavoritesPage.vue'), meta: { roles: ['STUDENT'] } },
      { path: 'registrations', name: 'portal-registrations', component: () => import('../views/MyRegistrationsPage.vue'), meta: { roles: ['STUDENT'] } },
      { path: 'questions', name: 'portal-questions', component: () => import('../views/MyQuestionsPage.vue'), meta: { roles: ['STUDENT'] } },
      { path: 'teacher-projects', name: 'teacher-projects', component: () => import('../views/TeacherProjectsPage.vue'), meta: { roles: ['TEACHER'] } },
      { path: 'reviews', name: 'portal-reviews', component: () => import('../views/ReviewsPage.vue'), meta: { roles: ['TEACHER', 'ADMIN'] } },
      { path: 'certification', name: 'portal-certification', component: () => import('../views/CertificationPage.vue'), meta: { roles: ['TEACHER'] } },
      { path: 'admin-users', name: 'admin-users', component: () => import('../views/AdminUsersPage.vue'), meta: { roles: ['ADMIN'] } },
      { path: 'admin-content/:resource', name: 'admin-content', component: () => import('../views/AdminContentPage.vue'), meta: { roles: ['ADMIN'] } },
      { path: 'profile', name: 'portal-profile', component: () => import('../views/ProfilePage.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior() { return { top: 0 } }
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (auth.token && !auth.user) {
    try { await auth.fetchMe() } catch { auth.logout() }
  }
  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if ((to.name === 'login' || to.name === 'register') && auth.isLoggedIn) {
    return auth.homePath
  }
  const roles = to.meta.roles
  if (roles && !roles.includes(auth.role)) {
    return '/portal/dashboard'
  }
  return true
})

export default router
