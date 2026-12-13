<template>
  <div class="review-page">
    <div class="review-head">
      <div><span>审核中心</span><h2>每一条反馈，都在决定团队下一步。</h2></div>
      <el-select v-model="status" style="width:130px" @change="load">
        <el-option label="待审核" value="PENDING" /><el-option label="已通过" value="APPROVED" /><el-option label="未通过" value="REJECTED" /><el-option label="全部" value="" />
      </el-select>
    </div>
    <div class="review-tabs">
      <button :class="{ active: tab === 'registrations' }" @click="switchTab('registrations')">项目报名 <span>{{ registrations.length }}</span></button>
      <button :class="{ active: tab === 'submissions' }" @click="switchTab('submissions')">任务成果 <span>{{ submissions.length }}</span></button>
      <button v-if="auth.role === 'ADMIN'" :class="{ active: tab === 'certifications' }" @click="switchTab('certifications')">导师认证 <span>{{ certifications.length }}</span></button>
    </div>

    <div v-if="tab === 'registrations'" class="review-list">
      <article v-for="item in filteredRegistrations" :key="item.id" class="review-card">
        <img :src="item.coverUrl" alt="" />
        <div class="review-main">
          <div class="meta"><span>{{ item.competitionTitle || '项目常规招募' }}</span><span>{{ formatDate(item.createdAt) }}</span></div>
          <h3>{{ item.studentName }} 申请加入「{{ item.projectTitle }}」</h3>
          <p>{{ item.reason }}</p>
          <div class="contact">联系方式：{{ item.contact || '未填写' }} · {{ item.college }}</div>
        </div>
        <div class="review-side"><el-tag :type="tagType(item.status)">{{ statusLabel(item.status) }}</el-tag><el-button v-if="item.status === 'PENDING'" type="primary" @click="openReview('registration', item)">审核</el-button></div>
      </article>
      <div v-if="!filteredRegistrations.length" class="empty-state">当前筛选下没有报名记录。</div>
    </div>

    <div v-else-if="tab === 'submissions'" class="review-list">
      <article v-for="item in filteredSubmissions" :key="item.id" class="review-card">
        <div class="file-icon"><el-icon><Document /></el-icon></div>
        <div class="review-main">
          <div class="meta"><span>{{ item.projectTitle }}</span><span>{{ formatDate(item.submittedAt) }}</span></div>
          <h3>{{ item.studentName }} 提交「{{ item.title }}」</h3>
          <p>{{ item.summary }}</p>
          <div class="contact">任务：{{ item.taskTitle }} <a v-if="item.fileUrl" :href="assetUrl(item.fileUrl)" target="_blank">下载 {{ item.fileName }}</a></div>
        </div>
        <div class="review-side"><el-tag :type="tagType(item.status)">{{ submissionStatus(item.status) }}</el-tag><el-button v-if="item.status === 'SUBMITTED'" type="primary" @click="openReview('submission', item)">审核</el-button></div>
      </article>
      <div v-if="!filteredSubmissions.length" class="empty-state">当前筛选下没有成果提交。</div>
    </div>

    <div v-else class="review-list">
      <article v-for="item in filteredCertifications" :key="item.id" class="review-card">
        <div class="file-icon cert"><el-icon><Medal /></el-icon></div>
        <div class="review-main">
          <div class="meta"><span>{{ item.type }}</span><span>{{ formatDate(item.createdAt) }}</span></div>
          <h3>{{ item.realName }} · {{ item.organization }}</h3>
          <p>申请成为平台认证导师，参与项目辅导、任务发布和成果审核。</p>
          <div class="contact"><a v-if="item.attachmentUrl" :href="assetUrl(item.attachmentUrl)" target="_blank">查看认证附件</a></div>
        </div>
        <div class="review-side"><el-tag :type="tagType(item.status)">{{ statusLabel(item.status) }}</el-tag><el-button v-if="item.status === 'PENDING'" type="primary" @click="openReview('certification', item)">审核</el-button></div>
      </article>
      <div v-if="!filteredCertifications.length" class="empty-state">当前筛选下没有认证申请。</div>
    </div>

    <el-dialog v-model="dialog" title="审核反馈" width="min(520px, 94vw)">
      <el-form label-position="top">
        <el-form-item label="审核结果">
          <el-radio-group v-model="reviewForm.status"><el-radio-button value="APPROVED">通过</el-radio-button><el-radio-button value="REJECTED">不通过</el-radio-button></el-radio-group>
        </el-form-item>
        <el-form-item label="反馈说明"><el-input v-model="reviewForm.reviewNote" type="textarea" :rows="5" placeholder="请给出具体原因和下一步建议。" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button><el-button type="primary" @click="submitReview">提交审核</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http, { assetUrl } from '../api/http'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const tab = ref('registrations')
const status = ref('PENDING')
const registrations = ref([])
const submissions = ref([])
const certifications = ref([])
const dialog = ref(false)
const reviewTarget = ref(null)
const reviewType = ref('registration')
const reviewForm = reactive({ status: 'APPROVED', reviewNote: '' })

const filteredRegistrations = computed(() => registrations.value)
const filteredSubmissions = computed(() => submissions.value)
const filteredCertifications = computed(() => certifications.value)
const tagType = (s) => ({ APPROVED: 'success', PENDING: 'warning', REJECTED: 'danger' }[s] || 'info')
const statusLabel = (s) => ({ APPROVED: '已通过', PENDING: '待审核', REJECTED: '未通过' }[s] || s)
const submissionStatus = (s) => ({ SUBMITTED: '待审核', APPROVED: '已通过', REJECTED: '未通过' }[s] || s)
const formatDate = (v) => v ? String(v).slice(0, 10) : ''

const load = async () => {
  if (auth.role === 'TEACHER') {
    const params = status.value ? { status: status.value } : {}
    const [regs, subs] = await Promise.all([
      http.get('/api/teacher/registrations', { params }),
      http.get('/api/teacher/submissions', { params })
    ])
    registrations.value = regs
    submissions.value = subs
    certifications.value = []
  } else {
    const params = status.value ? { status: status.value } : {}
    const [regs, subs, certs] = await Promise.all([
      http.get('/api/admin/review/registrations', { params }),
      http.get('/api/admin/review/submissions', { params }),
      http.get('/api/admin/resources/certifications', { params: { ...params, size: 100 } })
    ])
    registrations.value = regs
    submissions.value = subs
    certifications.value = certs.items
  }
}
const switchTab = (value) => { tab.value = value }
const openReview = (type, item) => {
  reviewType.value = type
  reviewTarget.value = item
  reviewForm.status = 'APPROVED'
  reviewForm.reviewNote = ''
  dialog.value = true
}
const submitReview = async () => {
  const id = reviewTarget.value.id
  const base = auth.role === 'ADMIN' ? '/api/admin' : '/api/teacher'
  if (reviewType.value === 'registration') await http.put(`${base}/registrations/${id}/review`, reviewForm)
  if (reviewType.value === 'submission') await http.put(`${base}/submissions/${id}/review`, reviewForm)
  if (reviewType.value === 'certification') await http.put(`/api/admin/certifications/${id}/review`, reviewForm)
  ElMessage.success('审核结果已保存')
  dialog.value = false
  await load()
}
onMounted(load)
</script>

<style scoped>
.review-head { display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 24px; }
.review-head span { color: var(--blue); font-size: 10px; font-weight: 800; }
.review-head h2 { margin: 7px 0 0; font-size: 30px; letter-spacing: -.04em; }
.review-tabs { display: flex; gap: 7px; margin-bottom: 18px; border-bottom: 1px solid var(--line); }
.review-tabs button { padding: 12px 15px; border: 0; border-bottom: 2px solid transparent; background: transparent; color: var(--muted); cursor: pointer; font-size: 12px; font-weight: 700; }
.review-tabs button.active { color: var(--ink); border-color: var(--coral); }
.review-tabs span { margin-left: 5px; color: var(--blue); }
.review-list { display: flex; flex-direction: column; gap: 12px; }
.review-card { display: grid; grid-template-columns: 110px 1fr 110px; gap: 20px; align-items: center; padding: 18px; background: var(--white); border: 1px solid var(--line); }
.review-card > img { width: 110px; height: 92px; object-fit: cover; }
.file-icon { width: 74px; height: 74px; display: grid; place-items: center; background: var(--blue-light); color: var(--blue); font-size: 28px; }
.file-icon.cert { background: var(--yellow); color: var(--ink); }
.meta { display: flex; gap: 13px; color: var(--muted); font-size: 9px; }
.review-main h3 { margin: 8px 0; font-size: 17px; }
.review-main p { margin: 0; color: var(--muted); font-size: 11px; }
.contact { margin-top: 10px; color: var(--ink-soft); font-size: 9px; }
.contact a { color: var(--blue); font-weight: 700; text-decoration: underline; }
.review-side { display: flex; flex-direction: column; align-items: flex-end; gap: 12px; }
@media (max-width: 760px) {
  .review-head { align-items: flex-start; flex-direction: column; gap: 14px; }
  .review-card { grid-template-columns: 1fr; }
  .review-card > img, .file-icon { display: none; }
  .review-side { flex-direction: row; align-items: center; justify-content: space-between; }
}
</style>
