<template>
  <div>
    <div class="section-title"><span>我的报名</span><h2>每一次申请，都在练习把想法说清楚。</h2></div>
    <div class="registration-list">
      <article v-for="item in items" :key="item.id" class="registration-item">
        <img :src="item.coverUrl" alt="" />
        <div class="reg-main">
          <div class="reg-meta"><span>{{ item.competitionTitle || '项目常规招募' }}</span><span>{{ formatDate(item.createdAt) }}</span></div>
          <h3>{{ item.projectTitle }}</h3>
          <p>{{ item.reason }}</p>
          <div v-if="item.reviewNote" class="review-note">导师回复：{{ item.reviewNote }}</div>
        </div>
        <div class="reg-side">
          <el-tag :type="statusType(item.status)">{{ statusLabel(item.status) }}</el-tag>
          <span>导师 {{ item.teacherName }}</span>
          <el-button v-if="item.status === 'PENDING'" text type="danger" @click="cancel(item)">撤回申请</el-button>
        </div>
      </article>
      <div v-if="!items.length" class="empty-state"><h3>还没有报名记录</h3><p>去项目详情页申请加入一个正在进行的团队。</p><router-link to="/projects"><el-button type="primary">浏览项目</el-button></router-link></div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api/http'
const items = ref([])
const load = async () => { items.value = await http.get('/api/student/registrations') }
const statusType = (s) => ({ APPROVED: 'success', PENDING: 'warning', REJECTED: 'danger' }[s] || 'info')
const statusLabel = (s) => ({ APPROVED: '已通过', PENDING: '审核中', REJECTED: '未通过' }[s] || s)
const formatDate = (v) => v ? String(v).slice(0, 10) : ''
const cancel = async (item) => {
  await ElMessageBox.confirm(`确定撤回对「${item.projectTitle}」的申请吗？`, '撤回报名', { type: 'warning' })
  await http.delete(`/api/student/registrations/${item.id}`)
  ElMessage.success('申请已撤回')
  await load()
}
onMounted(load)
</script>

<style scoped>
.section-title span { color: var(--blue); font-size: 10px; font-weight: 800; }
.section-title h2 { margin: 8px 0 28px; font-size: 30px; letter-spacing: -.04em; }
.registration-list { border-top: 1px solid var(--ink); }
.registration-item { display: grid; grid-template-columns: 120px 1fr 150px; gap: 22px; padding: 22px 0; border-bottom: 1px solid var(--line); }
.registration-item > img { width: 120px; height: 120px; object-fit: cover; }
.reg-meta { display: flex; gap: 14px; color: var(--muted); font-size: 9px; }
.reg-main h3 { margin: 9px 0; font-size: 20px; }
.reg-main p { margin: 0; color: var(--muted); font-size: 11px; }
.review-note { margin-top: 12px; padding: 9px 12px; background: var(--blue-light); color: var(--ink-soft); font-size: 10px; }
.reg-side { display: flex; align-items: flex-end; flex-direction: column; gap: 10px; }
.reg-side > span { color: var(--muted); font-size: 9px; }
@media (max-width: 700px) {
  .registration-item { grid-template-columns: 84px 1fr; }
  .registration-item > img { width: 84px; height: 84px; }
  .reg-side { grid-column: 2; align-items: flex-start; flex-direction: row; flex-wrap: wrap; }
}
</style>
