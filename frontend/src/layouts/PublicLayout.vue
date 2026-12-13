<template>
  <div class="public-shell">
    <header class="site-header" :class="{ scrolled }">
      <div class="container header-inner">
        <router-link to="/" class="brand" aria-label="起点大学生创业平台首页">
          <span class="brand-mark"><i></i><i></i><i></i></span>
          <span class="brand-copy">
            <strong>起点</strong>
            <small>CAMPUS LAUNCH</small>
          </span>
        </router-link>

        <nav class="desktop-nav" aria-label="主导航">
          <router-link v-for="item in navItems" :key="item.to" :to="item.to">{{ item.label }}</router-link>
        </nav>

        <div class="header-actions">
          <template v-if="auth.isLoggedIn">
            <router-link to="/portal/dashboard" class="portal-link">进入工作台</router-link>
            <el-dropdown trigger="click">
              <button class="avatar-button">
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
          </template>
          <template v-else>
            <router-link to="/login" class="login-link">登录</router-link>
            <router-link to="/register" class="join-button">加入平台</router-link>
          </template>
          <button class="menu-button" aria-label="打开导航" @click="drawer = true">
            <el-icon><Menu /></el-icon>
          </button>
        </div>
      </div>
    </header>

    <main>
      <router-view />
    </main>

    <footer class="site-footer">
      <div class="container footer-grid">
        <div>
          <div class="footer-brand">起点<span>·</span>大学生创业平台</div>
          <p>让校园里的想法被看见、被验证，也被真实世界回应。</p>
        </div>
        <div class="footer-links">
          <router-link to="/projects">创业项目</router-link>
          <router-link to="/competitions">大赛动态</router-link>
          <router-link to="/qa">创业问答</router-link>
          <router-link to="/announcements">通知公告</router-link>
        </div>
        <div class="footer-meta">
          <span>Spring Boot 3 · MySQL · Vue 3</span>
          <span>© 2026 Campus Launch</span>
        </div>
      </div>
    </footer>

    <el-drawer v-model="drawer" direction="rtl" size="78%" :with-header="false">
      <div class="mobile-drawer">
        <button class="drawer-close" @click="drawer = false"><el-icon><Close /></el-icon></button>
        <div class="drawer-brand">起点<span>·</span>Campus Launch</div>
        <nav>
          <router-link v-for="item in navItems" :key="item.to" :to="item.to" @click="drawer = false">
            <span>{{ item.label }}</span><el-icon><ArrowRight /></el-icon>
          </router-link>
        </nav>
        <div class="drawer-actions">
          <template v-if="auth.isLoggedIn">
            <el-button type="primary" size="large" @click="$router.push('/portal/dashboard'); drawer = false">进入工作台</el-button>
            <el-button size="large" @click="logout">退出登录</el-button>
          </template>
          <template v-else>
            <el-button type="primary" size="large" @click="$router.push('/login'); drawer = false">登录</el-button>
            <el-button size="large" @click="$router.push('/register'); drawer = false">注册</el-button>
          </template>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const drawer = ref(false)
const scrolled = ref(false)
const navItems = [
  { to: '/projects', label: '项目库' },
  { to: '/competitions', label: '大赛动态' },
  { to: '/qa', label: '创业问答' },
  { to: '/promotions', label: '创业故事' },
  { to: '/announcements', label: '通知公告' }
]
const onScroll = () => { scrolled.value = window.scrollY > 18 }
onMounted(() => window.addEventListener('scroll', onScroll, { passive: true }))
onBeforeUnmount(() => window.removeEventListener('scroll', onScroll))
const logout = () => {
  auth.logout()
  drawer.value = false
  router.push('/')
}
</script>

<style scoped>
.site-header {
  position: sticky;
  top: 0;
  z-index: 50;
  border-bottom: 1px solid transparent;
  transition: background .25s ease, border-color .25s ease;
}
.site-header.scrolled {
  background: rgba(245,242,233,.92);
  backdrop-filter: blur(18px);
  border-color: var(--line);
}
.header-inner { height: 82px; display: flex; align-items: center; justify-content: space-between; gap: 30px; }
.brand { display: flex; align-items: center; gap: 12px; }
.brand-mark { width: 36px; height: 36px; position: relative; display: inline-block; }
.brand-mark i { position: absolute; display: block; border-radius: 50%; border: 2px solid var(--ink); }
.brand-mark i:nth-child(1) { width: 36px; height: 15px; left: 0; top: 10px; transform: rotate(-28deg); }
.brand-mark i:nth-child(2) { width: 15px; height: 36px; left: 10px; top: 0; transform: rotate(28deg); }
.brand-mark i:nth-child(3) { width: 9px; height: 9px; background: var(--coral); border: none; left: 22px; top: 2px; }
.brand-copy { display: flex; flex-direction: column; line-height: 1; }
.brand-copy strong { font-family: var(--font-display); font-size: 24px; letter-spacing: -.05em; }
.brand-copy small { margin-top: 5px; color: var(--muted); font-size: 8px; letter-spacing: .18em; }
.desktop-nav { display: flex; align-items: center; gap: 30px; font-size: 14px; font-weight: 600; }
.desktop-nav a { position: relative; padding: 10px 0; }
.desktop-nav a::after { content: ''; position: absolute; left: 0; right: 100%; bottom: 3px; height: 2px; background: var(--coral); transition: right .2s ease; }
.desktop-nav a:hover::after, .desktop-nav a.router-link-active::after { right: 0; }
.header-actions { display: flex; align-items: center; gap: 16px; }
.login-link { font-size: 14px; font-weight: 700; }
.join-button { padding: 11px 18px; border-radius: 999px; background: var(--ink); color: var(--white); font-size: 13px; font-weight: 700; }
.join-button:hover { background: var(--blue); }
.portal-link { font-size: 13px; font-weight: 700; border-bottom: 1px solid currentColor; }
.avatar-button { display: flex; align-items: center; gap: 8px; padding: 0; border: 0; background: transparent; color: var(--ink); cursor: pointer; }
.avatar-button img { width: 34px; height: 34px; border-radius: 50%; background: var(--blue-light); }
.avatar-button span { font-size: 13px; font-weight: 700; }
.menu-button { display: none; border: 0; background: transparent; color: var(--ink); font-size: 24px; cursor: pointer; }
.site-footer { padding: 68px 0 34px; background: var(--ink); color: var(--white); }
.footer-grid { display: grid; grid-template-columns: 1.4fr 1fr .8fr; gap: 60px; }
.footer-brand { font-family: var(--font-display); font-size: 30px; font-weight: 900; letter-spacing: -.05em; }
.footer-brand span { color: var(--coral); }
.site-footer p { max-width: 380px; color: rgba(255,253,248,.62); }
.footer-links { display: flex; flex-direction: column; gap: 13px; font-size: 14px; }
.footer-links a:hover { color: var(--yellow); }
.footer-meta { display: flex; flex-direction: column; gap: 12px; color: rgba(255,253,248,.5); font-size: 12px; text-align: right; }
.mobile-drawer { min-height: 100%; display: flex; flex-direction: column; padding: 10px; }
.drawer-close { align-self: flex-end; border: 1px solid var(--line); background: transparent; width: 42px; height: 42px; border-radius: 50%; font-size: 20px; }
.drawer-brand { font-family: var(--font-display); font-size: 26px; font-weight: 900; margin: 30px 0; }
.drawer-brand span { color: var(--coral); }
.mobile-drawer nav { display: flex; flex-direction: column; border-top: 1px solid var(--line); }
.mobile-drawer nav a { display: flex; align-items: center; justify-content: space-between; padding: 20px 0; border-bottom: 1px solid var(--line); font-size: 20px; font-weight: 700; }
.drawer-actions { margin-top: auto; display: grid; gap: 12px; padding-top: 40px; }
@media (max-width: 980px) {
  .desktop-nav { display: none; }
  .menu-button { display: block; }
}
@media (max-width: 640px) {
  .header-inner { height: 70px; }
  .login-link, .portal-link, .avatar-button span, .avatar-button .el-icon { display: none; }
  .join-button { display: none; }
  .footer-grid { grid-template-columns: 1fr; gap: 34px; }
  .footer-meta { text-align: left; }
}
</style>
