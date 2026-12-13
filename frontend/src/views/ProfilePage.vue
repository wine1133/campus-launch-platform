<template>
  <div class="profile-page">
    <div class="profile-head">
      <img :src="profile.avatar" alt="" />
      <div><span>{{ roleLabel }}</span><h2>{{ profile.realName }}</h2><p>{{ profile.bio }}</p></div>
      <el-tag type="success" effect="plain">账号正常</el-tag>
    </div>
    <div class="profile-grid">
      <section class="form-panel">
        <div class="panel-title"><span>个人资料</span><h3>让团队更容易了解你</h3></div>
        <el-form label-position="top">
          <div class="form-row">
            <el-form-item label="真实姓名"><el-input v-model="profile.realName" /></el-form-item>
            <el-form-item label="头像地址"><el-input v-model="profile.avatar" /></el-form-item>
          </div>
          <div class="form-row">
            <el-form-item label="手机号"><el-input v-model="profile.phone" /></el-form-item>
            <el-form-item label="邮箱"><el-input v-model="profile.email" /></el-form-item>
          </div>
          <div class="form-row">
            <el-form-item label="学号"><el-input v-model="profile.studentNo" /></el-form-item>
            <el-form-item label="学院 / 单位"><el-input v-model="profile.college" /></el-form-item>
          </div>
          <el-form-item label="专业 / 方向"><el-input v-model="profile.major" /></el-form-item>
          <el-form-item label="个人简介"><el-input v-model="profile.bio" type="textarea" :rows="4" maxlength="500" show-word-limit /></el-form-item>
          <el-button type="primary" size="large" :loading="saving" @click="saveProfile">保存资料</el-button>
        </el-form>
      </section>
      <aside class="password-panel">
        <div class="panel-title"><span>账号安全</span><h3>修改密码</h3></div>
        <el-form label-position="top">
          <el-form-item label="当前密码"><el-input v-model="passwordForm.oldPassword" type="password" show-password /></el-form-item>
          <el-form-item label="新密码"><el-input v-model="passwordForm.newPassword" type="password" show-password /></el-form-item>
          <el-form-item label="确认新密码"><el-input v-model="passwordForm.confirmPassword" type="password" show-password /></el-form-item>
          <el-button :loading="changing" @click="changePassword">更新密码</el-button>
        </el-form>
        <div class="security-note"><el-icon><Lock /></el-icon><span>建议使用至少 8 位、包含字母和数字的密码。</span></div>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'
const auth = useAuthStore()
const saving = ref(false)
const changing = ref(false)
const profile = reactive({ realName: '', avatar: '', phone: '', email: '', studentNo: '', college: '', major: '', bio: '' })
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const roleLabel = computed(() => ({ STUDENT: '学生账号', TEACHER: '导师账号', ADMIN: '管理员账号' }[auth.role] || '用户账号'))
onMounted(() => Object.assign(profile, auth.user || {}))
const saveProfile = async () => {
  saving.value = true
  try {
    await auth.updateProfile(profile)
    ElMessage.success('个人资料已保存')
  } finally { saving.value = false }
}
const changePassword = async () => {
  if (!passwordForm.oldPassword || !passwordForm.newPassword) return ElMessage.warning('请填写当前密码和新密码')
  if (passwordForm.newPassword !== passwordForm.confirmPassword) return ElMessage.warning('两次输入的新密码不一致')
  changing.value = true
  try {
    await http.put('/api/auth/password', passwordForm)
    ElMessage.success('密码已更新，请在下次登录时使用新密码')
    Object.assign(passwordForm, { oldPassword: '', newPassword: '', confirmPassword: '' })
  } finally { changing.value = false }
}
</script>

<style scoped>
.profile-head { padding: 28px; background: var(--ink); color: var(--white); display: flex; align-items: center; gap: 20px; }
.profile-head img { width: 82px; height: 82px; border-radius: 50%; background: var(--blue-light); }
.profile-head > div { flex: 1; }
.profile-head span { color: var(--mint); font-size: 9px; font-weight: 700; }
.profile-head h2 { margin: 7px 0; font-size: 30px; }
.profile-head p { margin: 0; max-width: 600px; color: rgba(255,255,255,.55); font-size: 11px; }
.profile-grid { display: grid; grid-template-columns: minmax(0,1.25fr) minmax(280px,.75fr); gap: 20px; margin-top: 20px; }
.form-panel, .password-panel { padding: 26px; background: var(--white); border: 1px solid var(--line); }
.panel-title { margin-bottom: 22px; padding-bottom: 17px; border-bottom: 1px solid var(--line); }
.panel-title span { color: var(--blue); font-size: 9px; font-weight: 800; }
.panel-title h3 { margin: 5px 0 0; font-size: 20px; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.security-note { margin-top: 24px; padding: 15px; background: var(--blue-light); color: var(--ink-soft); display: flex; gap: 10px; align-items: flex-start; font-size: 10px; line-height: 1.6; }
@media (max-width: 900px) { .profile-grid { grid-template-columns: 1fr; } }
@media (max-width: 600px) { .profile-head { align-items: flex-start; flex-wrap: wrap; } .form-row { grid-template-columns: 1fr; gap: 0; } }
</style>
