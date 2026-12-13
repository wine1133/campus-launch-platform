<template>
  <div class="auth-page">
    <section class="auth-art">
      <router-link to="/" class="auth-brand"><span class="brand-orbit"><i></i><i></i><i></i></span>起点</router-link>
      <div class="art-copy">
        <span>从校园出发</span>
        <h1 class="display">让每一步<br />验证，<br />都有回应。</h1>
        <p>项目、导师、赛事、任务与真实反馈，都在同一个工作台里。</p>
      </div>
      <div class="art-orbit"><div class="ring r1"></div><div class="ring r2"></div><div class="dot d1"></div><div class="dot d2"></div><div class="dot d3"></div></div>
      <div class="auth-foot">CAMPUS LAUNCH · 2026</div>
    </section>
    <section class="auth-form-wrap">
      <div class="auth-form">
        <router-link to="/" class="mobile-back">← 返回首页</router-link>
        <span class="form-label">欢迎回来</span>
        <h2>登录你的工作台</h2>
        <p class="form-intro">学生、导师和管理员使用同一个入口。</p>
        <el-form label-position="top" @submit.prevent="submit">
          <el-form-item label="用户名">
            <el-input v-model="form.username" size="large" placeholder="请输入用户名" autocomplete="username" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="form.password" size="large" type="password" show-password placeholder="请输入密码" autocomplete="current-password" @keyup.enter="submit" />
          </el-form-item>
          <el-button type="primary" size="large" class="submit-button" :loading="loading" @click="submit">登录</el-button>
        </el-form>
        <div class="demo-box">
          <span>体验账号，一键填入</span>
          <div>
            <button @click="fill('student1')">学生</button>
            <button @click="fill('teacher1')">导师</button>
            <button @click="fill('admin')">管理员</button>
          </div>
          <small>统一密码：123456</small>
        </div>
        <div class="form-foot">还没有账号？<router-link to="/register">注册学生账号</router-link></div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const loading = ref(false)
const form = reactive({ username: 'student1', password: '123456' })
const fill = (username) => { form.username = username; form.password = '123456' }
const submit = async () => {
  if (!form.username || !form.password) return ElMessage.warning('请输入用户名和密码')
  loading.value = true
  try {
    await auth.login(form)
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/portal/dashboard')
  } finally { loading.value = false }
}
</script>

<style scoped>
.auth-page { min-height: 100vh; display: grid; grid-template-columns: 1.02fr .98fr; }
.auth-art { background: var(--ink); color: var(--white); padding: 42px 54px; position: relative; overflow: hidden; display: flex; flex-direction: column; }
.auth-brand { display: flex; align-items: center; gap: 10px; font-family: var(--font-display); font-size: 25px; font-weight: 900; z-index: 2; }
.brand-orbit { width: 32px; height: 32px; position: relative; display: inline-block; }
.brand-orbit i { position: absolute; border: 1.5px solid var(--mint); border-radius: 50%; }
.brand-orbit i:nth-child(1) { width: 32px; height: 13px; top: 9px; transform: rotate(-28deg); }
.brand-orbit i:nth-child(2) { width: 13px; height: 32px; left: 9px; transform: rotate(28deg); }
.brand-orbit i:nth-child(3) { width: 8px; height: 8px; border: 0; background: var(--coral); left: 21px; top: 2px; }
.art-copy { position: relative; z-index: 2; margin: auto 0; max-width: 560px; }
.art-copy > span { color: var(--mint); font-size: 11px; font-weight: 800; }
.art-copy h1 { margin: 22px 0 28px; font-size: clamp(68px, 8vw, 112px); }
.art-copy p { max-width: 400px; color: rgba(255,255,255,.55); font-size: 14px; }
.art-orbit { position: absolute; width: 560px; height: 560px; border-radius: 50%; right: -220px; bottom: -190px; }
.ring { position: absolute; border: 1px solid rgba(184,232,215,.22); border-radius: 50%; inset: 0; }
.ring.r2 { inset: 90px; border-style: dashed; }
.dot { position: absolute; width: 13px; height: 13px; border-radius: 50%; background: var(--coral); box-shadow: 0 0 30px rgba(242,107,75,.6); }
.d1 { left: 24px; top: 200px; }.d2 { right: 100px; top: 50px; background: var(--yellow); }.d3 { left: 180px; bottom: 60px; background: var(--mint); }
.auth-foot { position: relative; z-index: 2; color: rgba(255,255,255,.3); font-size: 9px; letter-spacing: .14em; }
.auth-form-wrap { display: grid; place-items: center; padding: 42px; background: var(--paper); }
.auth-form { width: min(420px, 100%); }
.mobile-back { display: none; color: var(--muted); font-size: 12px; margin-bottom: 32px; }
.form-label { color: var(--blue); font-size: 10px; font-weight: 800; }
.auth-form h2 { margin: 10px 0 10px; font-size: 38px; letter-spacing: -.05em; }
.form-intro { margin: 0 0 30px; color: var(--muted); font-size: 12px; }
.submit-button { width: 100%; margin-top: 8px; }
.demo-box { margin-top: 28px; padding: 18px; border: 1px solid var(--line); background: rgba(255,255,255,.55); }
.demo-box > span { color: var(--muted); font-size: 10px; font-weight: 700; }
.demo-box > div { display: flex; gap: 8px; margin: 12px 0 9px; }
.demo-box button { flex: 1; border: 1px solid var(--line); background: var(--white); padding: 8px; border-radius: 999px; cursor: pointer; font-size: 11px; font-weight: 700; }
.demo-box small { color: var(--muted); font-size: 9px; }
.form-foot { margin-top: 28px; font-size: 12px; color: var(--muted); text-align: center; }
.form-foot a { color: var(--ink); font-weight: 800; border-bottom: 1px solid currentColor; }
@media (max-width: 860px) {
  .auth-page { grid-template-columns: 1fr; }
  .auth-art { min-height: 240px; padding: 30px; }
  .art-copy { margin: 45px 0 20px; }
  .art-copy h1 { font-size: 54px; margin: 14px 0; }
  .art-copy p, .auth-foot { display: none; }
  .auth-form-wrap { padding: 36px 22px 60px; }
  .mobile-back { display: block; }
}
</style>
