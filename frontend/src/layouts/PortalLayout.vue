<template>
  <div class="portal-shell">
    <aside class="sidebar">
      <router-link to="/" class="portal-brand">
        <span class="brand-orbit"><i></i><i></i><i></i></span>
        <span><strong>起点</strong><small>创业者工作台</small></span>
      </router-link>

      <div class="role-card">
        <img :src="auth.user?.avatar" alt="" />
        <div>
          <strong>{{ auth.user?.realName }}</strong>
          <span>{{ roleLabel }}</span>
        </div>
      </div>

      <nav class="side-nav">
        <template v-for="group in navGroups" :key="group.label">
          <div class="nav-group-label">{{ group.label }}</div>
          <router-link v-for="item in group.items" :key="item.to" :to="item.to" :class="{ active: isActive(item) }">
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </router-link>
        </template>
      </nav>

      <div class="side-footer">
        <router-link to="/" class="back-link"><el-icon><Back /></el-icon> 返回公开站</router-link>
        <button @click="logout"><el-icon><SwitchButton /></el-icon> 退出登录</button>
      </div>
    </aside>

    <div class="portal-main">
      <header class="portal-header">
        <div class="header-left">
          <button class="mobile-menu" @click="drawer = true"><el-icon><Menu /></el-icon></button>
          <div>
            <span class="page-context">{{ roleLabel }}工作台</span>
            <h1>{{ currentTitle }}</h1>
          </div>
        </div>
        <div class="header-right">
          <a href="/#/projects" target="_blank" class="explore-link"><el-icon><Compass /></el-icon> 浏览项目</a>
          <el-dropdown trigger="click">
            <button class="user-chip">
              <img :src="auth.user?.avatar" alt="" />
              <span>{{ auth.user?.realName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/portal/profile')">个人资料</el-dropdown-item>
                <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="portal-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>

    <el-drawer v-model="drawer" direction="ltr" size="82%" :with-header="false">
      <div class="mobile-nav">
        <div class="mobile-nav-head">
          <div class="portal-brand"><span class="brand-orbit"><i></i><i></i><i></i></span><span><strong>起点</strong><small>创业者工作台</small></span></div>
          <button @click="drawer = false"><el-icon><Close /></el-icon></button>
        </div>
        <nav class="side-nav">
          <template v-for="group in navGroups" :key="group.label">
            <div class="nav-group-label">{{ group.label }}</div>
            <router-link v-for="item in group.items" :key="item.to" :to="item.to" :class="{ active: isActive(item) }" @click="drawer = false">
              <el-icon><component :is="item.icon" /></el-icon><span>{{ item.label }}</span>
            </router-link>
          </template>
        </nav>
        <div class="side-footer"><button @click="logout"><el-icon><SwitchButton /></el-icon> 退出登录</button></div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const drawer = ref(false)

const roleLabel = computed(() => ({ STUDENT: '学生', TEACHER: '导师', ADMIN: '管理员' }[auth.role] || '用户'))
const adminResources = [
  ['categories', '创业类别', 'Grid'], ['projects', '创业项目', 'Briefcase'], ['competitions', '大赛动态', 'Trophy'],
  ['registrations', '报名管理', 'DocumentChecked'], ['favorites', '收藏管理', 'Star'], ['tasks', '任务信息', 'List'],
  ['submissions', '提交任务', 'UploadFilled'], ['questions', '创业问答', 'ChatDotRound'], ['answers', '问答回复', 'ChatLineRound'],
  ['announcements', '公告信息', 'Bell'], ['promotions', '创业宣传', 'Promotion'], ['banners', '轮播图管理', 'Picture'],
  ['certifications', '认证信息', 'Medal'], ['members', '项目成员', 'UserFilled']
]
const navGroups = computed(() => {
  if (auth.role === 'STUDENT') return [
    { label: '我的空间', items: [
      { to: '/portal/dashboard', label: '工作台概览', icon: 'DataBoard' },
      { to: '/portal/tasks', label: '我的任务', icon: 'List' },
      { to: '/portal/registrations', label: '我的报名', icon: 'DocumentChecked' },
      { to: '/portal/favorites', label: '我的收藏', icon: 'Star' },
      { to: '/portal/questions', label: '我的问答', icon: 'ChatDotRound' }
    ]},
    { label: '账号', items: [{ to: '/portal/profile', label: '个人资料', icon: 'User' }] }
  ]
  if (auth.role === 'TEACHER') return [
    { label: '导师工作', items: [
      { to: '/portal/dashboard', label: '工作台概览', icon: 'DataBoard' },
      { to: '/portal/teacher-projects', label: '项目管理', icon: 'Briefcase' },
      { to: '/portal/reviews', label: '报名与成果审核', icon: 'DocumentChecked' },
      { to: '/portal/tasks', label: '任务管理', icon: 'List' },
      { to: '/portal/certification', label: '导师认证', icon: 'Medal' }
    ]},
    { label: '账号', items: [{ to: '/portal/profile', label: '个人资料', icon: 'User' }] }
  ]
  return [
    { label: '平台总览', items: [
      { to: '/portal/dashboard', label: '数据工作台', icon: 'DataAnalysis' },
      { to: '/portal/admin-users', label: '用户管理', icon: 'UserFilled' },
      { to: '/portal/reviews', label: '审核中心', icon: 'DocumentChecked' }
    ]},
    { label: '内容与业务', items: adminResources.map(([resource, label, icon]) => ({ to: `/portal/admin-content/${resource}`, label, icon })) },
    { label: '账号', items: [{ to: '/portal/profile', label: '个人资料', icon: 'User' }] }
  ]
})
const flatItems = computed(() => navGroups.value.flatMap(group => group.items))
const currentTitle = computed(() => flatItems.value.find(item => route.path === item.to)?.label || '工作台')
const isActive = (item) => route.path === item.to
const logout = () => { auth.logout(); router.push('/') }
</script>

<style scoped>
.portal-shell { display: grid; grid-template-columns: 272px minmax(0, 1fr); min-height: 100vh; background: #f7f5ef; }
.sidebar { position: sticky; top: 0; height: 100vh; display: flex; flex-direction: column; padding: 26px 18px; background: var(--ink); color: var(--white); overflow-y: auto; }
.portal-brand { display: flex; align-items: center; gap: 12px; padding: 0 8px; }
.portal-brand > span:last-child { display: flex; flex-direction: column; }
.portal-brand strong { font-family: var(--font-display); font-size: 25px; line-height: 1; }
.portal-brand small { margin-top: 5px; color: rgba(255,255,255,.5); font-size: 9px; letter-spacing: .12em; }
.brand-orbit { display: inline-block; width: 34px; height: 34px; position: relative; }
.brand-orbit i { position: absolute; border: 1.5px solid var(--mint); border-radius: 50%; }
.brand-orbit i:nth-child(1) { width: 34px; height: 14px; top: 10px; transform: rotate(-28deg); }
.brand-orbit i:nth-child(2) { width: 14px; height: 34px; left: 10px; transform: rotate(28deg); }
.brand-orbit i:nth-child(3) { width: 8px; height: 8px; border: 0; background: var(--coral); left: 22px; top: 2px; }
.role-card { display: flex; align-items: center; gap: 12px; margin: 30px 4px 22px; padding: 14px; background: rgba(255,255,255,.08); border-radius: 16px; }
.role-card img { width: 42px; height: 42px; border-radius: 50%; background: var(--blue-light); }
.role-card div { display: flex; flex-direction: column; }
.role-card strong { font-size: 14px; }
.role-card span { margin-top: 3px; color: rgba(255,255,255,.56); font-size: 11px; }
.side-nav { display: flex; flex-direction: column; gap: 3px; }
.nav-group-label { margin: 20px 12px 7px; color: rgba(255,255,255,.38); font-size: 10px; font-weight: 700; letter-spacing: .1em; }
.side-nav a { display: flex; align-items: center; gap: 10px; padding: 11px 12px; border-radius: 10px; color: rgba(255,255,255,.7); font-size: 13px; transition: .18s ease; }
.side-nav a:hover { color: var(--white); background: rgba(255,255,255,.07); }
.side-nav a.active { color: var(--ink); background: var(--mint); font-weight: 800; }
.side-nav a .el-icon { font-size: 17px; }
.side-footer { margin-top: auto; padding: 24px 8px 0; display: flex; flex-direction: column; gap: 14px; border-top: 1px solid rgba(255,255,255,.12); }
.side-footer a, .side-footer button { display: flex; align-items: center; gap: 8px; border: 0; background: transparent; color: rgba(255,255,255,.55); font-size: 12px; cursor: pointer; }
.side-footer a:hover, .side-footer button:hover { color: var(--white); }
.portal-main { min-width: 0; }
.portal-header { height: 92px; display: flex; align-items: center; justify-content: space-between; padding: 0 36px; border-bottom: 1px solid var(--line); background: rgba(247,245,239,.88); backdrop-filter: blur(16px); position: sticky; top: 0; z-index: 20; }
.header-left { display: flex; align-items: center; gap: 14px; }
.page-context { color: var(--muted); font-size: 11px; }
.portal-header h1 { margin: 4px 0 0; font-size: 23px; letter-spacing: -.03em; }
.header-right { display: flex; align-items: center; gap: 20px; }
.explore-link { display: flex; align-items: center; gap: 7px; font-size: 12px; font-weight: 700; }
.user-chip { display: flex; align-items: center; gap: 8px; border: 0; background: transparent; cursor: pointer; color: var(--ink); font-size: 12px; font-weight: 700; }
.user-chip img { width: 34px; height: 34px; border-radius: 50%; background: var(--blue-light); }
.mobile-menu { display: none; border: 0; background: transparent; font-size: 22px; }
.portal-content { padding: 32px 36px 64px; }
.mobile-nav { padding: 10px; min-height: 100%; display: flex; flex-direction: column; background: var(--ink); color: var(--white); margin: -20px; padding: 30px 20px; }
.mobile-nav-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; }
.mobile-nav-head button { border: 0; background: transparent; color: var(--white); font-size: 20px; }
.mobile-nav .side-footer { padding-bottom: 20px; }
@media (max-width: 1000px) {
  .portal-shell { grid-template-columns: 1fr; }
  .sidebar { display: none; }
  .mobile-menu { display: block; }
  .portal-header { padding: 0 20px; }
  .portal-content { padding: 24px 20px 50px; }
}
@media (max-width: 640px) {
  .portal-header { height: 78px; }
  .explore-link, .user-chip span, .user-chip .el-icon { display: none; }
  .portal-header h1 { font-size: 20px; }
}
</style>
