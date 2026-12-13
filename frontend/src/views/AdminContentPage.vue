<template>
  <div class="admin-content">
    <div class="page-toolbar">
      <div><span>内容与业务管理</span><h2>{{ meta.title }}</h2><p>{{ meta.description }}</p></div>
      <el-button type="primary" size="large" @click="openCreate">新增{{ meta.itemName }}</el-button>
    </div>
    <div class="filter-row">
      <el-input v-model="keyword" :placeholder="meta.searchPlaceholder || '搜索关键词'" clearable style="max-width:320px" @keyup.enter="search" />
      <el-select v-if="meta.hasStatus" v-model="status" placeholder="全部状态" clearable style="width:130px" @change="search"><el-option v-for="opt in statusOptions" :key="opt.value" :label="opt.label" :value="opt.value" /></el-select>
      <el-button @click="search">筛选</el-button>
    </div>
    <div class="table-panel">
      <el-table :data="items" style="width:100%">
        <el-table-column v-for="col in meta.columns" :key="col.key" :label="col.label" :min-width="col.width || 120" show-overflow-tooltip>
          <template #default="{ row }">
            <el-tag v-if="col.type === 'status'" :type="statusType(row[col.key])">{{ statusText(row[col.key]) }}</el-tag>
            <el-switch v-else-if="col.type === 'switch'" :model-value="Number(row[col.key]) === 1" disabled size="small" />
            <span v-else-if="col.type === 'date'">{{ formatDate(row[col.key]) }}</span>
            <span v-else>{{ row[col.key] ?? '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="190" align="right" fixed="right">
          <template #default="{ row }">
            <el-button v-if="canReview(row)" text type="primary" @click="openReview(row)">审核</el-button>
            <el-button text @click="openEdit(row)">编辑</el-button>
            <el-button text type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination"><el-pagination v-model:current-page="page" :page-size="size" :total="total" layout="prev, pager, next" @current-change="load" /></div>
    </div>

    <el-dialog v-model="dialog" :title="editing ? `编辑${meta.itemName}` : `新增${meta.itemName}`" width="min(700px, 95vw)">
      <el-form label-position="top">
        <div class="form-grid">
          <el-form-item v-for="field in meta.fields" :key="field.key" :label="field.label" :class="{ wide: field.wide }">
            <el-input v-if="field.type === 'textarea'" v-model="form[field.key]" type="textarea" :rows="4" :placeholder="field.placeholder" />
            <el-input v-else-if="!field.type || field.type === 'text'" v-model="form[field.key]" :placeholder="field.placeholder" />
            <el-input-number v-else-if="field.type === 'number'" v-model="form[field.key]" :min="0" style="width:100%" />
            <el-switch v-else-if="field.type === 'switch'" v-model="form[field.key]" :active-value="1" :inactive-value="0" />
            <el-date-picker v-else-if="field.type === 'datetime'" v-model="form[field.key]" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" />
            <el-date-picker v-else-if="field.type === 'date'" v-model="form[field.key]" type="date" value-format="YYYY-MM-DD" style="width:100%" />
            <el-select v-else-if="field.type === 'select'" v-model="form[field.key]" clearable style="width:100%"><el-option v-for="opt in getOptions(field)" :key="opt.value" :label="opt.label" :value="opt.value" /></el-select>
          </el-form-item>
        </div>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="reviewDialog" title="审核记录" width="min(500px,94vw)">
      <el-form label-position="top">
        <el-form-item label="审核结果"><el-radio-group v-model="reviewForm.status"><el-radio-button value="APPROVED">通过</el-radio-button><el-radio-button value="REJECTED">不通过</el-radio-button></el-radio-group></el-form-item>
        <el-form-item label="反馈说明"><el-input v-model="reviewForm.reviewNote" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="reviewDialog = false">取消</el-button><el-button type="primary" @click="submitReview">提交</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api/http'

const route = useRoute()
const items = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const keyword = ref('')
const status = ref('')
const dialog = ref(false)
const editing = ref(false)
const reviewDialog = ref(false)
const reviewRow = ref(null)
const form = reactive({})
const reviewForm = reactive({ status: 'APPROVED', reviewNote: '' })
const statusOptions = [
  { label: '待审核', value: 'PENDING' }, { label: '已通过', value: 'APPROVED' }, { label: '未通过', value: 'REJECTED' },
  { label: '已发布', value: 'PUBLISHED' }, { label: '已隐藏', value: 'HIDDEN' }, { label: '进行中', value: 'OPEN' },
  { label: '已结束', value: 'CLOSED' }, { label: '待提交', value: 'SUBMITTED' }, { label: '开放', value: 'OPEN' }
]
const defaults = {
  categories: { title: '创业类别', itemName: '类别', description: '维护项目分类、图标和展示顺序。', hasStatus: true, searchPlaceholder: '搜索类别名称', columns: [{ key: 'name', label: '类别名称' }, { key: 'description', label: '说明', width: 220 }, { key: 'sortOrder', label: '排序', width: 80 }, { key: 'status', label: '状态', type: 'status', width: 90 }], fields: [{ key: 'name', label: '类别名称' }, { key: 'icon', label: '图标标识' }, { key: 'description', label: '说明', type: 'textarea', wide: true }, { key: 'sortOrder', label: '排序', type: 'number' }, { key: 'status', label: '状态', type: 'switch' }] },
  projects: { title: '创业项目', itemName: '项目', description: '审核与维护项目基础信息、分类、导师和公开展示状态。', hasStatus: true, searchPlaceholder: '搜索项目名称', columns: [{ key: 'title', label: '项目名称' }, { key: 'categoryId', label: '类别 ID', width: 90 }, { key: 'teacherId', label: '导师 ID', width: 90 }, { key: 'stage', label: '阶段', width: 100 }, { key: 'status', label: '审核状态', type: 'status', width: 100 }, { key: 'featured', label: '推荐', type: 'switch', width: 70 }], fields: [{ key: 'categoryId', label: '类别 ID', type: 'number' }, { key: 'teacherId', label: '导师 ID', type: 'number' }, { key: 'title', label: '项目名称' }, { key: 'summary', label: '一句话介绍', type: 'textarea', wide: true }, { key: 'coverUrl', label: '封面地址', wide: true }, { key: 'description', label: '项目详情', type: 'textarea', wide: true }, { key: 'innovation', label: '创新点', type: 'textarea', wide: true }, { key: 'stage', label: '阶段', type: 'select', options: [{ label: '概念验证', value: 'IDEA' }, { label: '原型阶段', value: 'PROTOTYPE' }, { label: '成长阶段', value: 'GROWING' }] }, { key: 'teamSize', label: '团队人数', type: 'number' }, { key: 'status', label: '审核状态', type: 'select', options: [{ label: '待审核', value: 'PENDING' }, { label: '已通过', value: 'APPROVED' }, { label: '未通过', value: 'REJECTED' }] }, { key: 'featured', label: '首页推荐', type: 'switch' }] },
  competitions: { title: '大赛动态', itemName: '赛事', description: '维护赛事时间、报名截止日期和活动说明。', hasStatus: true, columns: [{ key: 'title', label: '赛事名称' }, { key: 'organizer', label: '主办方' }, { key: 'level', label: '级别', width: 80 }, { key: 'registrationDeadline', label: '报名截止', type: 'date', width: 120 }, { key: 'status', label: '状态', type: 'status', width: 90 }], fields: [{ key: 'title', label: '赛事名称', wide: true }, { key: 'organizer', label: '主办方' }, { key: 'level', label: '级别' }, { key: 'startDate', label: '开始日期', type: 'date' }, { key: 'endDate', label: '结束日期', type: 'date' }, { key: 'registrationDeadline', label: '报名截止', type: 'date' }, { key: 'coverUrl', label: '封面地址', wide: true }, { key: 'content', label: '活动说明', type: 'textarea', wide: true }, { key: 'status', label: '状态', type: 'select', options: [{ label: '已发布', value: 'PUBLISHED' }, { label: '已隐藏', value: 'HIDDEN' }] }] },
  registrations: { title: '报名管理', itemName: '报名', description: '查看、审核和反馈项目报名记录。', hasStatus: true, columns: [{ key: 'projectId', label: '项目 ID' }, { key: 'userId', label: '学生 ID' }, { key: 'competitionId', label: '赛事 ID' }, { key: 'contact', label: '联系方式' }, { key: 'status', label: '状态', type: 'status', width: 90 }, { key: 'reviewNote', label: '反馈', width: 180 }], fields: [{ key: 'projectId', label: '项目 ID', type: 'number' }, { key: 'userId', label: '学生 ID', type: 'number' }, { key: 'competitionId', label: '赛事 ID', type: 'number' }, { key: 'reason', label: '申请理由', type: 'textarea', wide: true }, { key: 'contact', label: '联系方式' }, { key: 'status', label: '状态', type: 'select', options: [{ label: '待审核', value: 'PENDING' }, { label: '已通过', value: 'APPROVED' }, { label: '未通过', value: 'REJECTED' }] }, { key: 'reviewNote', label: '审核反馈', type: 'textarea', wide: true }] },
  favorites: { title: '收藏管理', itemName: '收藏', description: '查看学生收藏关系和项目热度。', hasStatus: false, columns: [{ key: 'userId', label: '学生 ID' }, { key: 'projectId', label: '项目 ID' }, { key: 'createdAt', label: '收藏时间', type: 'date' }], fields: [{ key: 'userId', label: '学生 ID', type: 'number' }, { key: 'projectId', label: '项目 ID', type: 'number' }] },
  tasks: { title: '任务信息', itemName: '任务', description: '管理导师面向项目成员发布的任务。', hasStatus: true, columns: [{ key: 'title', label: '任务标题' }, { key: 'projectId', label: '项目 ID', width: 90 }, { key: 'teacherId', label: '导师 ID', width: 90 }, { key: 'dueDate', label: '截止时间', type: 'date', width: 130 }, { key: 'status', label: '状态', type: 'status', width: 90 }], fields: [{ key: 'projectId', label: '项目 ID', type: 'number' }, { key: 'teacherId', label: '导师 ID', type: 'number' }, { key: 'title', label: '任务标题', wide: true }, { key: 'content', label: '任务说明', type: 'textarea', wide: true }, { key: 'dueDate', label: '截止时间', type: 'datetime' }, { key: 'status', label: '状态', type: 'select', options: [{ label: '进行中', value: 'OPEN' }, { label: '已结束', value: 'CLOSED' }] }] },
  submissions: { title: '提交任务', itemName: '成果', description: '查看和审核学生提交的任务成果与文件。', hasStatus: true, columns: [{ key: 'title', label: '成果标题' }, { key: 'taskId', label: '任务 ID', width: 90 }, { key: 'userId', label: '学生 ID', width: 90 }, { key: 'fileName', label: '附件' }, { key: 'status', label: '状态', type: 'status', width: 90 }, { key: 'submittedAt', label: '提交时间', type: 'date', width: 120 }], fields: [{ key: 'taskId', label: '任务 ID', type: 'number' }, { key: 'userId', label: '学生 ID', type: 'number' }, { key: 'title', label: '成果标题', wide: true }, { key: 'summary', label: '成果摘要', type: 'textarea', wide: true }, { key: 'fileUrl', label: '文件地址' }, { key: 'fileName', label: '文件名' }, { key: 'status', label: '状态', type: 'select', options: [{ label: '待审核', value: 'SUBMITTED' }, { label: '已通过', value: 'APPROVED' }, { label: '未通过', value: 'REJECTED' }] }, { key: 'reviewNote', label: '审核反馈', type: 'textarea', wide: true }] },
  questions: { title: '创业问答', itemName: '问题', description: '管理公开问题、分类和讨论状态。', hasStatus: true, columns: [{ key: 'title', label: '问题标题' }, { key: 'userId', label: '学生 ID', width: 90 }, { key: 'categoryId', label: '类别 ID', width: 90 }, { key: 'viewCount', label: '浏览', width: 70 }, { key: 'status', label: '状态', type: 'status', width: 90 }], fields: [{ key: 'userId', label: '学生 ID', type: 'number' }, { key: 'categoryId', label: '类别 ID', type: 'number' }, { key: 'title', label: '问题标题', wide: true }, { key: 'content', label: '问题内容', type: 'textarea', wide: true }, { key: 'viewCount', label: '浏览量', type: 'number' }, { key: 'status', label: '状态', type: 'select', options: [{ label: '讨论中', value: 'OPEN' }, { label: '已解决', value: 'RESOLVED' }] }] },
  answers: { title: '问答回复', itemName: '回复', description: '查看、维护问答回复和采纳状态。', hasStatus: false, columns: [{ key: 'questionId', label: '问题 ID' }, { key: 'userId', label: '回复人 ID' }, { key: 'content', label: '回复内容', width: 260 }, { key: 'isAccepted', label: '已采纳', type: 'switch', width: 80 }], fields: [{ key: 'questionId', label: '问题 ID', type: 'number' }, { key: 'userId', label: '回复人 ID', type: 'number' }, { key: 'content', label: '回复内容', type: 'textarea', wide: true }, { key: 'isAccepted', label: '已采纳', type: 'switch' }] },
  announcements: { title: '公告信息', itemName: '公告', description: '发布平台通知、审核说明和活动提醒。', hasStatus: true, columns: [{ key: 'title', label: '公告标题' }, { key: 'pinned', label: '置顶', type: 'switch', width: 70 }, { key: 'status', label: '状态', type: 'status', width: 90 }, { key: 'publishedAt', label: '发布时间', type: 'date', width: 120 }], fields: [{ key: 'title', label: '公告标题', wide: true }, { key: 'summary', label: '摘要', type: 'textarea', wide: true }, { key: 'content', label: '正文 HTML', type: 'textarea', wide: true }, { key: 'coverUrl', label: '封面地址', wide: true }, { key: 'pinned', label: '置顶', type: 'switch' }, { key: 'status', label: '状态', type: 'select', options: [{ label: '已发布', value: 'PUBLISHED' }, { label: '已隐藏', value: 'HIDDEN' }] }, { key: 'publishedAt', label: '发布时间', type: 'datetime' }] },
  promotions: { title: '创业宣传', itemName: '宣传内容', description: '维护校园创业故事、人物和项目宣传。', hasStatus: true, columns: [{ key: 'title', label: '标题' }, { key: 'studentName', label: '学生姓名' }, { key: 'projectName', label: '项目名称' }, { key: 'status', label: '状态', type: 'status', width: 90 }], fields: [{ key: 'title', label: '标题', wide: true }, { key: 'summary', label: '摘要', type: 'textarea', wide: true }, { key: 'content', label: '正文 HTML', type: 'textarea', wide: true }, { key: 'coverUrl', label: '封面地址', wide: true }, { key: 'studentName', label: '学生姓名' }, { key: 'projectName', label: '项目名称' }, { key: 'status', label: '状态', type: 'select', options: [{ label: '已发布', value: 'PUBLISHED' }, { label: '已隐藏', value: 'HIDDEN' }] }] },
  banners: { title: '轮播图管理', itemName: '轮播图', description: '管理首页轮播图的文案、图片和跳转链接。', hasStatus: true, columns: [{ key: 'title', label: '标题' }, { key: 'subtitle', label: '副标题', width: 200 }, { key: 'sortOrder', label: '排序', width: 80 }, { key: 'status', label: '状态', type: 'status', width: 90 }], fields: [{ key: 'title', label: '标题', wide: true }, { key: 'subtitle', label: '副标题', type: 'textarea', wide: true }, { key: 'imageUrl', label: '图片地址', wide: true }, { key: 'linkUrl', label: '跳转地址', wide: true }, { key: 'sortOrder', label: '排序', type: 'number' }, { key: 'status', label: '状态', type: 'switch' }] },
  certifications: { title: '认证信息', itemName: '认证', description: '审核导师身份和认证材料。', hasStatus: true, columns: [{ key: 'realName', label: '姓名' }, { key: 'type', label: '认证类型' }, { key: 'organization', label: '单位/学院' }, { key: 'status', label: '状态', type: 'status', width: 90 }, { key: 'reviewNote', label: '反馈', width: 180 }], fields: [{ key: 'userId', label: '用户 ID', type: 'number' }, { key: 'type', label: '认证类型' }, { key: 'realName', label: '真实姓名' }, { key: 'idCard', label: '证件号码' }, { key: 'organization', label: '单位/学院' }, { key: 'attachmentUrl', label: '附件地址', wide: true }, { key: 'status', label: '状态', type: 'select', options: [{ label: '待审核', value: 'PENDING' }, { label: '已通过', value: 'APPROVED' }, { label: '未通过', value: 'REJECTED' }] }, { key: 'reviewNote', label: '审核反馈', type: 'textarea', wide: true }] },
  members: { title: '项目成员', itemName: '成员', description: '查看和维护项目团队成员关系。', hasStatus: false, columns: [{ key: 'projectId', label: '项目 ID' }, { key: 'userId', label: '用户 ID' }, { key: 'roleInProject', label: '项目角色' }, { key: 'joinedAt', label: '加入时间', type: 'date' }], fields: [{ key: 'projectId', label: '项目 ID', type: 'number' }, { key: 'userId', label: '用户 ID', type: 'number' }, { key: 'roleInProject', label: '项目角色' }] }
}
const meta = computed(() => defaults[route.params.resource] || defaults.projects)
const getOptions = (field) => field.options || statusOptions
const statusText = (s) => ({ PENDING: '待审核', APPROVED: '已通过', REJECTED: '未通过', PUBLISHED: '已发布', HIDDEN: '已隐藏', OPEN: '进行中', CLOSED: '已结束', SUBMITTED: '待审核', RESOLVED: '已解决' }[s] || s)
const statusType = (s) => ({ PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger', PUBLISHED: 'success', HIDDEN: 'info', OPEN: 'success', CLOSED: 'info', SUBMITTED: 'warning', RESOLVED: 'success' }[s] || 'info')
const formatDate = (v) => v ? String(v).slice(0, 10) : '—'
const canReview = (row) => ['registrations', 'submissions', 'certifications'].includes(route.params.resource) && ['PENDING', 'SUBMITTED'].includes(row.status)

const load = async () => {
  const params = { keyword: keyword.value || undefined, status: status.value || undefined, page: page.value, size }
  const data = await http.get(`/api/admin/resources/${route.params.resource}`, { params })
  items.value = data.items
  total.value = data.total
}
const search = () => { page.value = 1; load() }
const openCreate = () => {
  editing.value = false
  Object.keys(form).forEach(k => delete form[k])
  meta.value.fields.forEach(f => form[f.key] = f.type === 'switch' ? 0 : f.type === 'number' ? 0 : '')
  if (route.params.resource === 'projects') { form.status = 'PENDING'; form.stage = 'IDEA'; form.teamSize = 3 }
  if (route.params.resource === 'announcements') form.status = 'PUBLISHED'
  if (route.params.resource === 'promotions') form.status = 'PUBLISHED'
  if (route.params.resource === 'banners') form.status = 1
  if (route.params.resource === 'categories') form.status = 1
  dialog.value = true
}
const openEdit = (row) => {
  editing.value = true
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, row)
  dialog.value = true
}
const save = async () => {
  const url = `/api/admin/resources/${route.params.resource}`
  if (editing.value) await http.put(`${url}/${form.id}`, form)
  else await http.post(url, form)
  ElMessage.success('内容已保存')
  dialog.value = false
  await load()
}
const remove = async (row) => {
  await ElMessageBox.confirm('确定删除这条记录吗？删除后可能无法恢复。', '删除确认', { type: 'warning' })
  await http.delete(`/api/admin/resources/${route.params.resource}/${row.id}`)
  ElMessage.success('记录已删除')
  await load()
}
const openReview = (row) => { reviewRow.value = row; reviewForm.status = 'APPROVED'; reviewForm.reviewNote = ''; reviewDialog.value = true }
const submitReview = async () => {
  const resource = route.params.resource
  await http.put(`/api/admin/${resource}/${reviewRow.value.id}/review`, reviewForm)
  ElMessage.success('审核完成')
  reviewDialog.value = false
  await load()
}
watch(() => route.params.resource, () => { keyword.value = ''; status.value = ''; page.value = 1; load() })
onMounted(load)
</script>

<style scoped>
.page-toolbar { display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 22px; }
.page-toolbar > div > span { color: var(--blue); font-size: 10px; font-weight: 800; }
.page-toolbar h2 { margin: 7px 0 5px; font-size: 30px; letter-spacing: -.04em; }
.page-toolbar p { margin: 0; color: var(--muted); font-size: 11px; }
.filter-row { display: flex; gap: 10px; margin-bottom: 16px; }
.table-panel { padding: 10px 18px 18px; background: var(--white); border: 1px solid var(--line); }
.pagination { display: flex; justify-content: center; padding-top: 20px; }
.form-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 0 16px; }
.form-grid .wide { grid-column: 1 / 3; }
@media (max-width: 700px) {
  .page-toolbar { align-items: flex-start; flex-direction: column; gap: 14px; }
  .filter-row { flex-wrap: wrap; }
  .form-grid { grid-template-columns: 1fr; }
  .form-grid .wide { grid-column: auto; }
}
</style>
