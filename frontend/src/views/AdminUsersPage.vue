<template>
  <div>
    <div class="page-toolbar">
      <div><span>用户管理</span><h2>让每个账号都有清晰的角色和权限。</h2></div>
      <el-button type="primary" size="large" @click="openCreate">新增用户</el-button>
    </div>
    <div class="filter-row">
      <el-input v-model="keyword" placeholder="搜索姓名、用户名或学院" clearable style="max-width:330px" @keyup.enter="search" />
      <el-select v-model="role" placeholder="全部角色" clearable style="width:140px" @change="search"><el-option label="学生" value="STUDENT" /><el-option label="导师" value="TEACHER" /><el-option label="管理员" value="ADMIN" /></el-select>
      <el-button @click="search">筛选</el-button>
    </div>
    <div class="table-panel">
      <el-table :data="items" style="width:100%">
        <el-table-column label="用户" min-width="220"><template #default="{ row }"><div class="user-cell"><img :src="row.avatar" alt="" /><div><strong>{{ row.realName }}</strong><span>@{{ row.username }}</span></div></div></template></el-table-column>
        <el-table-column prop="college" label="学院/单位" min-width="150" />
        <el-table-column label="角色" width="100"><template #default="{ row }"><el-tag :type="roleType(row.role)" effect="plain">{{ roleLabel(row.role) }}</el-tag></template></el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="190" />
        <el-table-column label="状态" width="90"><template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '正常' : '停用' }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="180" align="right"><template #default="{ row }"><el-button text @click="openEdit(row)">编辑</el-button><el-button v-if="row.id !== auth.user?.id" text type="danger" @click="remove(row)">删除</el-button></template></el-table-column>
      </el-table>
      <div class="pagination"><el-pagination v-model:current-page="page" :page-size="size" :total="total" layout="prev, pager, next" @current-change="load" /></div>
    </div>
    <el-dialog v-model="dialog" :title="editing ? '编辑用户' : '新增用户'" width="min(620px, 94vw)">
      <el-form label-position="top">
        <div class="form-row">
          <el-form-item label="用户名"><el-input v-model="form.username" :disabled="editing" /></el-form-item>
          <el-form-item label="真实姓名"><el-input v-model="form.realName" /></el-form-item>
        </div>
        <div class="form-row">
          <el-form-item label="角色"><el-select v-model="form.role" style="width:100%"><el-option label="学生" value="STUDENT" /><el-option label="导师" value="TEACHER" /><el-option label="管理员" value="ADMIN" /></el-select></el-form-item>
          <el-form-item label="账号状态"><el-select v-model="form.status" style="width:100%"><el-option label="正常" :value="1" /><el-option label="停用" :value="0" /></el-select></el-form-item>
        </div>
        <el-form-item :label="editing ? '重置密码（留空不修改）' : '初始密码'"><el-input v-model="form.password" type="password" show-password /></el-form-item>
        <div class="form-row">
          <el-form-item label="学院 / 单位"><el-input v-model="form.college" /></el-form-item>
          <el-form-item label="专业 / 方向"><el-input v-model="form.major" /></el-form-item>
        </div>
        <div class="form-row">
          <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
          <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        </div>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'
const auth = useAuthStore()
const items = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const keyword = ref('')
const role = ref('')
const dialog = ref(false)
const editing = ref(false)
const form = reactive({ id: null, username: '', password: '', realName: '', role: 'STUDENT', status: 1, college: '', major: '', phone: '', email: '' })
const roleLabel = (r) => ({ STUDENT: '学生', TEACHER: '导师', ADMIN: '管理员' }[r] || r)
const roleType = (r) => ({ STUDENT: 'info', TEACHER: 'success', ADMIN: 'warning' }[r] || 'info')
const load = async () => {
  const data = await http.get('/api/admin/users', { params: { role: role.value || undefined, keyword: keyword.value || undefined, page: page.value, size } })
  items.value = data.items; total.value = data.total
}
const search = () => { page.value = 1; load() }
const openCreate = () => { editing.value = false; Object.assign(form, { id: null, username: '', password: '', realName: '', role: 'STUDENT', status: 1, college: '', major: '', phone: '', email: '' }); dialog.value = true }
const openEdit = (row) => { editing.value = true; Object.assign(form, { id: row.id, username: row.username, password: '', realName: row.realName, role: row.role, status: row.status, college: row.college, major: row.major, phone: row.phone, email: row.email }); dialog.value = true }
const save = async () => {
  if (!form.username || !form.realName || (!editing.value && !form.password)) return ElMessage.warning('请填写用户名、姓名和密码')
  if (editing.value) await http.put(`/api/admin/users/${form.id}`, form)
  else await http.post('/api/admin/users', form)
  ElMessage.success(editing.value ? '用户已更新' : '用户已创建')
  dialog.value = false
  await load()
}
const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除用户「${row.realName}」吗？`, '删除用户', { type: 'warning' })
  await http.delete(`/api/admin/users/${row.id}`)
  ElMessage.success('用户已删除')
  await load()
}
onMounted(load)
</script>

<style scoped>
.page-toolbar { display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 22px; }
.page-toolbar span { color: var(--blue); font-size: 10px; font-weight: 800; }
.page-toolbar h2 { margin: 7px 0 0; font-size: 30px; letter-spacing: -.04em; }
.filter-row { display: flex; gap: 10px; margin-bottom: 16px; }
.table-panel { padding: 10px 18px 18px; background: var(--white); border: 1px solid var(--line); }
.user-cell { display: flex; align-items: center; gap: 11px; }
.user-cell img { width: 38px; height: 38px; border-radius: 50%; background: var(--blue-light); }
.user-cell div { display: flex; flex-direction: column; }
.user-cell strong { font-size: 12px; }
.user-cell span { margin-top: 3px; color: var(--muted); font-size: 9px; }
.pagination { display: flex; justify-content: center; padding-top: 20px; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
@media (max-width: 700px) { .page-toolbar { align-items: flex-start; flex-direction: column; gap: 14px; } .form-row { grid-template-columns: 1fr; gap: 0; } .filter-row { flex-wrap: wrap; } }
</style>
