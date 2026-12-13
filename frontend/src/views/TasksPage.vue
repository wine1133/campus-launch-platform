<template>
  <div class="tasks-page">
    <div class="page-toolbar">
      <div>
        <span>{{ auth.role === 'TEACHER' ? '任务管理' : '我的任务' }}</span>
        <h2>{{ auth.role === 'TEACHER' ? '把团队要完成的事说清楚。' : '下一步，先做哪一件？' }}</h2>
      </div>
      <el-button v-if="auth.role === 'TEACHER'" type="primary" size="large" @click="openCreate">发布任务</el-button>
    </div>

    <div v-if="auth.role === 'STUDENT'" class="student-task-layout">
      <div class="task-board">
        <div v-for="task in tasks" :key="task.id" class="student-task" :class="{ done: task.submissionStatus === 'APPROVED' }">
          <div class="task-side">
            <span class="due-day">{{ day(task.dueDate) }}</span><span class="due-month">{{ month(task.dueDate) }}</span>
          </div>
          <div class="task-content">
            <div class="task-top"><span>{{ task.projectTitle }}</span><el-tag :type="submissionType(task.submissionStatus)" size="small">{{ submissionLabel(task.submissionStatus) }}</el-tag></div>
            <h3>{{ task.title }}</h3>
            <p>{{ task.content }}</p>
            <div class="task-bottom">
              <span>截止 {{ formatDateTime(task.dueDate) }}</span>
              <el-button type="primary" text @click="openSubmit(task)">{{ task.submissionStatus ? '再次提交' : '提交成果' }} <el-icon><Right /></el-icon></el-button>
            </div>
          </div>
        </div>
        <div v-if="!tasks.length" class="empty-state">还没有任务。先去项目库申请加入一个团队。</div>
      </div>
      <aside class="task-aside">
        <div class="aside-note">
          <span>提交建议</span>
          <h3>成果摘要里，先写清楚你做了什么、得到什么结果、还需要什么帮助。</h3>
        </div>
        <div class="aside-list">
          <div><strong>{{ tasks.length }}</strong><span>全部任务</span></div>
          <div><strong>{{ tasks.filter(t => t.status === 'OPEN').length }}</strong><span>进行中</span></div>
          <div><strong>{{ tasks.filter(t => t.submissionStatus === 'APPROVED').length }}</strong><span>已通过</span></div>
        </div>
      </aside>
    </div>

    <div v-else class="teacher-task-layout">
      <div class="table-panel">
        <el-table :data="tasks" style="width:100%">
          <el-table-column label="任务" min-width="260">
            <template #default="{ row }"><div class="table-title"><strong>{{ row.title }}</strong><span>{{ row.projectTitle }}</span></div></template>
          </el-table-column>
          <el-table-column label="截止时间" width="160"><template #default="{ row }">{{ formatDateTime(row.dueDate) }}</template></el-table-column>
          <el-table-column label="提交" width="90"><template #default="{ row }">{{ row.submissionCount }}</template></el-table-column>
          <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag :type="row.status === 'OPEN' ? 'success' : 'info'">{{ row.status === 'OPEN' ? '进行中' : '已结束' }}</el-tag></template></el-table-column>
          <el-table-column label="操作" width="170" align="right">
            <template #default="{ row }"><el-button text @click="openEdit(row)">编辑</el-button><el-button text type="danger" @click="removeTask(row)">删除</el-button></template>
          </el-table-column>
        </el-table>
      </div>
      <div class="task-create-note">
        <span>任务设计提示</span>
        <p>把“完成市场调研”改成“访谈 5 位同学，记录他们最近一次遇到的同类问题”。可验证的任务更容易得到好成果。</p>
      </div>
    </div>

    <el-dialog v-model="dialog" :title="editing ? '编辑任务' : '发布任务'" width="min(600px, 94vw)">
      <el-form label-position="top">
        <el-form-item label="所属项目">
          <el-select v-model="form.projectId" placeholder="选择项目" style="width:100%" :disabled="editing">
            <el-option v-for="project in projects" :key="project.id" :label="project.title" :value="project.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="任务标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="任务说明"><el-input v-model="form.content" type="textarea" :rows="6" /></el-form-item>
        <div class="form-row">
          <el-form-item label="截止时间"><el-date-picker v-model="form.dueDate" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" /></el-form-item>
          <el-form-item label="状态"><el-select v-model="form.status" style="width:100%"><el-option label="进行中" value="OPEN" /><el-option label="已结束" value="CLOSED" /></el-select></el-form-item>
        </div>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button><el-button type="primary" @click="saveTask">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="submitDialog" title="提交任务成果" width="min(620px, 94vw)">
      <div v-if="currentTask" class="submit-project">{{ currentTask.projectTitle }} / {{ currentTask.title }}</div>
      <el-form label-position="top">
        <el-form-item label="成果标题"><el-input v-model="submitForm.title" /></el-form-item>
        <el-form-item label="成果摘要"><el-input v-model="submitForm.summary" type="textarea" :rows="5" placeholder="做了什么、结果如何、还有什么需要导师帮助。" /></el-form-item>
        <el-form-item label="成果文件（可选）">
          <el-upload drag :auto-upload="false" :limit="1" :on-change="onFileChange" :on-remove="() => uploadFile = null">
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">拖入文件，或点击选择</div>
            <template #tip><div class="el-upload__tip">支持 PDF、Word、PPT、ZIP、图片和文本，最大 20MB</div></template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer><el-button @click="submitDialog = false">取消</el-button><el-button type="primary" :loading="submitting" @click="submitWork">提交成果</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const tasks = ref([])
const projects = ref([])
const dialog = ref(false)
const submitDialog = ref(false)
const editing = ref(false)
const submitting = ref(false)
const currentTask = ref(null)
const uploadFile = ref(null)
const form = reactive({ id: null, projectId: null, title: '', content: '', dueDate: '', status: 'OPEN' })
const submitForm = reactive({ title: '', summary: '' })

const load = async () => {
  tasks.value = await http.get(auth.role === 'TEACHER' ? '/api/teacher/tasks' : '/api/student/tasks')
  if (auth.role === 'TEACHER') projects.value = await http.get('/api/teacher/projects')
}
const openCreate = () => { editing.value = false; Object.assign(form, { id: null, projectId: projects.value[0]?.id || null, title: '', content: '', dueDate: '', status: 'OPEN' }); dialog.value = true }
const openEdit = (row) => { editing.value = true; Object.assign(form, { id: row.id, projectId: row.projectId, title: row.title, content: row.content, dueDate: row.dueDate, status: row.status }); dialog.value = true }
const saveTask = async () => {
  if (!form.projectId || !form.title.trim()) return ElMessage.warning('请选择项目并填写任务标题')
  if (editing.value) await http.put(`/api/teacher/tasks/${form.id}`, form)
  else await http.post('/api/teacher/tasks', form)
  ElMessage.success(editing.value ? '任务已更新' : '任务已发布')
  dialog.value = false
  await load()
}
const removeTask = async (row) => {
  await ElMessageBox.confirm(`确定删除任务「${row.title}」吗？`, '删除任务', { type: 'warning' })
  await http.delete(`/api/teacher/tasks/${row.id}`)
  ElMessage.success('任务已删除')
  await load()
}
const openSubmit = (task) => { currentTask.value = task; submitForm.title = ''; submitForm.summary = ''; uploadFile.value = null; submitDialog.value = true }
const onFileChange = (file) => { uploadFile.value = file.raw }
const submitWork = async () => {
  if (!submitForm.title.trim()) return ElMessage.warning('请填写成果标题')
  submitting.value = true
  try {
    let fileUrl = null
    let fileName = null
    if (uploadFile.value) {
      const fd = new FormData()
      fd.append('file', uploadFile.value)
      const uploaded = await http.post('/api/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
      fileUrl = uploaded.url
      fileName = uploaded.fileName
    }
    await http.post(`/api/student/tasks/${currentTask.value.id}/submissions`, { ...submitForm, fileUrl, fileName })
    ElMessage.success('成果已提交，等待导师审核')
    submitDialog.value = false
    await load()
  } finally { submitting.value = false }
}
const formatDateTime = (value) => value ? String(value).slice(0, 16).replaceAll('-', '.') : '未设置'
const day = (value) => value ? String(value).slice(8, 10) : '--'
const month = (value) => value ? `${String(value).slice(5, 7)} 月` : ''
const submissionLabel = (status) => ({ SUBMITTED: '待审核', APPROVED: '已通过', REJECTED: '需修改' }[status] || '待提交')
const submissionType = (status) => ({ SUBMITTED: 'warning', APPROVED: 'success', REJECTED: 'danger' }[status] || 'info')
onMounted(load)
</script>

<style scoped>
.page-toolbar { display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 26px; }
.page-toolbar span { color: var(--blue); font-size: 10px; font-weight: 800; }
.page-toolbar h2 { margin: 7px 0 0; font-size: 30px; letter-spacing: -.04em; }
.student-task-layout { display: grid; grid-template-columns: minmax(0,1fr) 260px; gap: 22px; }
.task-board { border-top: 1px solid var(--ink); }
.student-task { display: grid; grid-template-columns: 78px 1fr; gap: 24px; padding: 24px 0; border-bottom: 1px solid var(--line); }
.student-task.done { opacity: .72; }
.task-side { border-right: 1px solid var(--line); display: flex; flex-direction: column; align-items: flex-start; }
.due-day { font-family: var(--font-display); font-size: 40px; line-height: 1; }
.due-month { margin-top: 5px; color: var(--muted); font-size: 9px; }
.task-content { padding-right: 8px; }
.task-top { display: flex; justify-content: space-between; align-items: center; color: var(--blue); font-size: 10px; font-weight: 700; }
.task-content h3 { margin: 12px 0 8px; font-size: 21px; }
.task-content p { margin: 0; color: var(--muted); font-size: 12px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.task-bottom { display: flex; justify-content: space-between; align-items: center; margin-top: 15px; color: var(--muted); font-size: 9px; }
.task-aside { display: flex; flex-direction: column; gap: 17px; }
.aside-note { padding: 24px; background: var(--yellow); }
.aside-note span { font-size: 9px; font-weight: 800; }
.aside-note h3 { margin: 13px 0 0; font-size: 18px; line-height: 1.65; }
.aside-list { background: var(--white); border: 1px solid var(--line); padding: 10px 22px; }
.aside-list div { display: flex; align-items: center; justify-content: space-between; padding: 16px 0; border-bottom: 1px solid var(--line); }
.aside-list div:last-child { border-bottom: 0; }
.aside-list strong { font-family: var(--font-display); font-size: 26px; }
.aside-list span { color: var(--muted); font-size: 10px; }
.teacher-task-layout { display: flex; flex-direction: column; gap: 18px; }
.table-panel { padding: 10px 18px; background: var(--white); border: 1px solid var(--line); }
.table-title { display: flex; flex-direction: column; }
.table-title strong { font-size: 12px; }
.table-title span { margin-top: 4px; color: var(--muted); font-size: 9px; }
.task-create-note { padding: 20px 24px; background: var(--blue-light); display: flex; gap: 22px; align-items: center; }
.task-create-note span { flex-shrink: 0; color: var(--blue); font-size: 10px; font-weight: 800; }
.task-create-note p { margin: 0; color: var(--ink-soft); font-size: 11px; line-height: 1.7; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.submit-project { margin-bottom: 18px; padding: 10px 13px; background: var(--blue-light); color: var(--blue); font-size: 11px; font-weight: 700; }
@media (max-width: 900px) {
  .student-task-layout { grid-template-columns: 1fr; }
  .task-aside { display: none; }
}
@media (max-width: 600px) {
  .page-toolbar { align-items: flex-start; flex-direction: column; gap: 14px; }
  .student-task { grid-template-columns: 50px 1fr; gap: 14px; }
  .due-day { font-size: 28px; }
  .form-row { grid-template-columns: 1fr; gap: 0; }
  .task-create-note { align-items: flex-start; flex-direction: column; gap: 8px; }
}
</style>
