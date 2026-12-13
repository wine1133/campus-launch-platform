<template>
  <div class="cert-page">
    <div class="cert-hero">
      <div>
        <span>导师认证</span>
        <h2 class="display">让你的经验，<br />成为项目的下一块路标。</h2>
        <p>完成认证后，你可以创建项目、发布任务、审核报名和学生成果。</p>
      </div>
      <div class="cert-status">
        <span>当前状态</span><strong>{{ cert?.status ? statusLabel(cert.status) : '未提交' }}</strong>
        <small v-if="cert?.reviewNote">{{ cert.reviewNote }}</small>
      </div>
    </div>
    <div class="cert-layout">
      <main class="cert-form-panel">
        <div class="panel-title"><span>认证信息</span><h3>{{ cert?.status === 'APPROVED' ? '认证已通过' : '填写并提交材料' }}</h3></div>
        <el-form label-position="top">
          <div class="form-row">
            <el-form-item label="认证类型"><el-select v-model="form.type" style="width:100%"><el-option label="创业导师" value="创业导师" /><el-option label="行业导师" value="行业导师" /><el-option label="校友导师" value="校友导师" /></el-select></el-form-item>
            <el-form-item label="真实姓名"><el-input v-model="form.realName" /></el-form-item>
          </div>
          <el-form-item label="所在单位 / 学院"><el-input v-model="form.organization" /></el-form-item>
          <el-form-item label="证件号码"><el-input v-model="form.idCard" placeholder="仅用于平台审核" /></el-form-item>
          <el-form-item label="认证附件">
            <el-upload drag :auto-upload="false" :limit="1" :on-change="onFileChange" :on-remove="() => uploadFile = null">
              <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
              <div class="el-upload__text">上传教师资格证、工作证明或其他材料</div>
            </el-upload>
          </el-form-item>
          <el-button type="primary" size="large" :loading="submitting" @click="submit">提交认证申请</el-button>
        </el-form>
      </main>
      <aside class="cert-info">
        <div><span>认证流程</span><h3>提交材料 → 平台审核 → 开通导师权限</h3></div>
        <div><span>审核时间</span><h3>通常 1-3 个工作日</h3></div>
        <div><span>材料说明</span><h3>证件信息只用于身份核验，不会公开展示。</h3></div>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api/http'

const cert = ref(null)
const uploadFile = ref(null)
const submitting = ref(false)
const form = reactive({ type: '创业导师', realName: '', organization: '', idCard: '', attachmentUrl: null })
const statusLabel = (s) => ({ APPROVED: '已认证', PENDING: '审核中', REJECTED: '未通过' }[s] || s)
const onFileChange = (file) => { uploadFile.value = file.raw }
const load = async () => {
  cert.value = await http.get('/api/teacher/certification')
  if (cert.value) Object.assign(form, { type: cert.value.type, realName: cert.value.real_name || cert.value.realName, organization: cert.value.organization, idCard: cert.value.id_card || cert.value.idCard, attachmentUrl: cert.value.attachment_url || cert.value.attachmentUrl })
}
const submit = async () => {
  if (!form.realName || !form.organization) return ElMessage.warning('请填写姓名和所在单位')
  submitting.value = true
  try {
    if (uploadFile.value) {
      const fd = new FormData(); fd.append('file', uploadFile.value)
      const uploaded = await http.post('/api/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
      form.attachmentUrl = uploaded.url
    }
    await http.post('/api/teacher/certification', form)
    ElMessage.success('认证申请已提交')
    await load()
  } finally { submitting.value = false }
}
onMounted(load)
</script>

<style scoped>
.cert-hero { padding: 32px; background: var(--yellow); display: flex; justify-content: space-between; align-items: flex-end; gap: 30px; }
.cert-hero > div:first-child > span { color: var(--blue); font-size: 10px; font-weight: 800; }
.cert-hero h2 { margin: 13px 0 15px; font-size: 42px; }
.cert-hero p { max-width: 540px; margin: 0; color: rgba(13,35,66,.68); font-size: 12px; }
.cert-status { min-width: 180px; padding: 20px; background: rgba(255,255,255,.55); display: flex; flex-direction: column; }
.cert-status span { color: var(--muted); font-size: 9px; }
.cert-status strong { margin-top: 7px; font-size: 20px; }
.cert-status small { margin-top: 8px; color: var(--muted); font-size: 9px; }
.cert-layout { display: grid; grid-template-columns: minmax(0,1fr) 280px; gap: 20px; margin-top: 20px; }
.cert-form-panel { padding: 28px; background: var(--white); border: 1px solid var(--line); }
.panel-title { padding-bottom: 18px; border-bottom: 1px solid var(--line); margin-bottom: 22px; }
.panel-title span { color: var(--muted); font-size: 9px; }
.panel-title h3 { margin: 5px 0 0; font-size: 20px; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.cert-info { display: flex; flex-direction: column; gap: 1px; background: var(--line); }
.cert-info > div { padding: 24px; background: var(--paper-strong); }
.cert-info span { color: var(--blue); font-size: 9px; font-weight: 800; }
.cert-info h3 { margin: 9px 0 0; font-size: 15px; line-height: 1.6; }
@media (max-width: 850px) { .cert-hero { flex-direction: column; align-items: flex-start; } .cert-hero h2 { font-size: 34px; } .cert-layout { grid-template-columns: 1fr; } }
@media (max-width: 600px) { .form-row { grid-template-columns: 1fr; gap: 0; } }
</style>
