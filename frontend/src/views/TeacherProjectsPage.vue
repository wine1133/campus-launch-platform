<template>
  <div>
    <div class="page-toolbar">
      <div><span>项目管理</span><h2>把项目信息维护成团队真正能用的展示页。</h2></div>
      <el-button type="primary" size="large" @click="openCreate">创建项目</el-button>
    </div>
    <div class="project-table">
      <el-table :data="projects" style="width:100%">
        <el-table-column label="项目" min-width="280">
          <template #default="{ row }"><div class="project-cell"><img :src="row.cover_url || row.coverUrl" alt="" /><div><strong>{{ row.title }}</strong><span>{{ row.categoryName }} · {{ stageLabel(row.stage) }}</span></div></div></template>
        </el-table-column>
        <el-table-column label="成员" width="90"><template #default="{ row }">{{ row.memberCount }}</template></el-table-column>
        <el-table-column label="待审报名" width="100"><template #default="{ row }">{{ row.pendingRegistrations }}</template></el-table-column>
        <el-table-column label="状态" width="110"><template #default="{ row }"><el-tag :type="row.status === 'APPROVED' ? 'success' : row.status === 'REJECTED' ? 'danger' : 'warning'">{{ projectStatus(row.status) }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="180" align="right">
          <template #default="{ row }"><el-button text @click="openEdit(row)">编辑</el-button><el-button text @click="view(row)" :disabled="row.status !== 'APPROVED'">查看</el-button><el-button text type="danger" @click="remove(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
    </div>
    <div class="tip-band"><span>审核说明</span><p>新建或修改后的项目会进入平台审核。审核通过后才会出现在公开项目库。</p></div>

    <el-dialog v-model="dialog" :title="editing ? '编辑项目' : '创建项目'" width="min(760px, 95vw)">
      <el-form label-position="top">
        <div class="form-row">
          <el-form-item label="项目名称"><el-input v-model="form.title" /></el-form-item>
          <el-form-item label="项目类别"><el-select v-model="form.categoryId" style="width:100%"><el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" /></el-select></el-form-item>
        </div>
        <el-form-item label="一句话介绍"><el-input v-model="form.summary" maxlength="500" show-word-limit /></el-form-item>
        <div class="form-row">
          <el-form-item label="项目阶段"><el-select v-model="form.stage" style="width:100%"><el-option label="概念验证" value="IDEA" /><el-option label="原型阶段" value="PROTOTYPE" /><el-option label="成长阶段" value="GROWING" /></el-select></el-form-item>
          <el-form-item label="计划团队人数"><el-input-number v-model="form.teamSize" :min="1" :max="50" style="width:100%" /></el-form-item>
        </div>
        <el-form-item label="封面图片地址"><el-input v-model="form.coverUrl" placeholder="https://..." /></el-form-item>
        <el-form-item label="项目详情"><el-input v-model="form.description" type="textarea" :rows="6" /></el-form-item>
        <el-form-item label="创新点"><el-input v-model="form.innovation" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button><el-button type="primary" @click="save">提交审核</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import http from '../api/http'

const router = useRouter()
const projects = ref([])
const categories = ref([])
const dialog = ref(false)
const editing = ref(false)
const form = reactive({ id: null, title: '', categoryId: null, summary: '', stage: 'IDEA', teamSize: 3, coverUrl: '', description: '', innovation: '' })
const stageLabel = (v) => ({ IDEA: '概念验证', PROTOTYPE: '原型阶段', GROWING: '成长阶段' }[v] || v)
const projectStatus = (s) => ({ APPROVED: '已公开', PENDING: '待审核', REJECTED: '未通过' }[s] || s)
const load = async () => {
  projects.value = await http.get('/api/teacher/projects')
  categories.value = await http.get('/api/public/categories')
}
const openCreate = () => { editing.value = false; Object.assign(form, { id: null, title: '', categoryId: categories.value[0]?.id || null, summary: '', stage: 'IDEA', teamSize: 3, coverUrl: 'https://images.unsplash.com/photo-1521737604893-d14cc237f11d?auto=format&fit=crop&w=1200&q=85', description: '', innovation: '' }); dialog.value = true }
const openEdit = (row) => { editing.value = true; Object.assign(form, { id: row.id, title: row.title, categoryId: row.category_id || row.categoryId, summary: row.summary, stage: row.stage, teamSize: row.team_size || row.teamSize, coverUrl: row.cover_url || row.coverUrl, description: row.description, innovation: row.innovation, status: row.status, featured: row.featured }); dialog.value = true }
const save = async () => {
  if (!form.title.trim() || !form.summary.trim() || !form.categoryId) return ElMessage.warning('请填写项目名称、类别和介绍')
  if (editing.value) await http.put(`/api/teacher/projects/${form.id}`, form)
  else await http.post('/api/teacher/projects', form)
  ElMessage.success('项目已提交审核')
  dialog.value = false
  await load()
}
const view = (row) => router.push(`/projects/${row.id}`)
const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除项目「${row.title}」吗？`, '删除项目', { type: 'warning' })
  await http.delete(`/api/teacher/projects/${row.id}`)
  ElMessage.success('项目已删除')
  await load()
}
onMounted(load)
</script>

<style scoped>
.page-toolbar { display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 24px; }
.page-toolbar span { color: var(--blue); font-size: 10px; font-weight: 800; }
.page-toolbar h2 { margin: 7px 0 0; font-size: 30px; letter-spacing: -.04em; }
.project-table { padding: 10px 18px; background: var(--white); border: 1px solid var(--line); }
.project-cell { display: flex; align-items: center; gap: 12px; }
.project-cell img { width: 62px; height: 48px; object-fit: cover; }
.project-cell div { display: flex; flex-direction: column; }
.project-cell strong { font-size: 12px; }
.project-cell span { margin-top: 4px; color: var(--muted); font-size: 9px; }
.tip-band { margin-top: 18px; padding: 18px 22px; background: var(--blue-light); display: flex; gap: 20px; align-items: center; }
.tip-band span { flex-shrink: 0; color: var(--blue); font-size: 10px; font-weight: 800; }
.tip-band p { margin: 0; color: var(--ink-soft); font-size: 11px; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
@media (max-width: 700px) { .page-toolbar { align-items: flex-start; flex-direction: column; gap: 14px; } .form-row { grid-template-columns: 1fr; gap: 0; } .tip-band { align-items: flex-start; flex-direction: column; gap: 7px; } }
</style>
