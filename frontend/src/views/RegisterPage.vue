<template>
  <div class="register-page">
    <div class="register-shell">
      <aside class="register-aside">
        <router-link to="/" class="back-home">← 返回首页</router-link>
        <div>
          <span class="aside-label">加入校园创业现场</span>
          <h1 class="display">先注册，<br />再把想法<br />往前推一步。</h1>
        </div>
        <div class="aside-steps">
          <span>01 发现项目</span><span>02 申请加入</span><span>03 完成任务</span><span>04 得到反馈</span>
        </div>
      </aside>
      <main class="register-main">
        <div class="register-form">
          <span class="form-label">学生账号注册</span>
          <h2>创建你的起点账号</h2>
          <p>导师与管理员账号由平台统一开通。</p>
          <el-form label-position="top">
            <div class="form-row">
              <el-form-item label="用户名"><el-input v-model="form.username" placeholder="3-30 位英文或数字" /></el-form-item>
              <el-form-item label="真实姓名"><el-input v-model="form.realName" placeholder="用于项目报名与协作" /></el-form-item>
            </div>
            <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password placeholder="至少 6 位" /></el-form-item>
            <div class="form-row">
              <el-form-item label="学院"><el-input v-model="form.college" placeholder="例如：计算机学院" /></el-form-item>
              <el-form-item label="专业"><el-input v-model="form.major" placeholder="例如：数字媒体技术" /></el-form-item>
            </div>
            <div class="form-row">
              <el-form-item label="学号（可选）"><el-input v-model="form.studentNo" /></el-form-item>
              <el-form-item label="手机号（可选）"><el-input v-model="form.phone" /></el-form-item>
            </div>
            <el-form-item label="邮箱（可选）"><el-input v-model="form.email" /></el-form-item>
            <el-button type="primary" size="large" class="submit-button" :loading="loading" @click="submit">创建账号</el-button>
          </el-form>
          <div class="login-link">已经有账号？<router-link to="/login">直接登录</router-link></div>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', password: '', realName: '', college: '', major: '', studentNo: '', phone: '', email: '' })
const submit = async () => {
  if (!form.username || !form.password || !form.realName) return ElMessage.warning('请填写用户名、密码和姓名')
  loading.value = true
  try {
    await auth.register(form)
    ElMessage.success('账号创建成功')
    router.push('/portal/dashboard')
  } finally { loading.value = false }
}
</script>

<style scoped>
.register-page { min-height: 100vh; padding: 26px; background: var(--ink); }
.register-shell { min-height: calc(100vh - 52px); max-width: 1260px; margin: 0 auto; display: grid; grid-template-columns: .82fr 1.18fr; background: var(--paper); }
.register-aside { padding: 46px; background: var(--blue); color: var(--white); display: flex; flex-direction: column; position: relative; overflow: hidden; }
.register-aside::after { content: ''; position: absolute; width: 430px; height: 430px; border: 1px solid rgba(255,255,255,.18); border-radius: 50%; right: -220px; bottom: -150px; box-shadow: 0 0 0 80px rgba(255,255,255,.03),0 0 0 160px rgba(255,255,255,.025); }
.back-home { color: rgba(255,255,255,.7); font-size: 11px; }
.register-aside > div:nth-child(2) { margin: auto 0; position: relative; z-index: 1; }
.aside-label { font-size: 10px; font-weight: 800; color: var(--mint); }
.register-aside h1 { margin: 18px 0 0; font-size: clamp(54px, 6vw, 80px); }
.aside-steps { display: flex; flex-direction: column; gap: 9px; color: rgba(255,255,255,.55); font-size: 10px; }
.register-main { display: grid; place-items: center; padding: 50px; }
.register-form { width: min(620px,100%); }
.form-label { color: var(--blue); font-size: 10px; font-weight: 800; }
.register-form h2 { margin: 10px 0; font-size: 38px; letter-spacing: -.05em; }
.register-form > p { margin: 0 0 26px; color: var(--muted); font-size: 12px; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.submit-button { width: 100%; margin-top: 6px; }
.login-link { margin-top: 24px; text-align: center; color: var(--muted); font-size: 12px; }
.login-link a { color: var(--ink); font-weight: 800; border-bottom: 1px solid currentColor; }
@media (max-width: 900px) {
  .register-page { padding: 0; }
  .register-shell { grid-template-columns: 1fr; min-height: 100vh; }
  .register-aside { min-height: 240px; padding: 30px; }
  .register-aside h1 { font-size: 48px; }
  .aside-steps { display: none; }
  .register-main { padding: 36px 22px 60px; }
}
@media (max-width: 560px) {
  .form-row { grid-template-columns: 1fr; gap: 0; }
}
</style>
