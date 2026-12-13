<template>
  <div>
    <PublicPageIntro eyebrow="创业问答" title="一个好问题，\n比漂亮答案更稀缺。" text="把正在卡住的地方说清楚。导师、创业者和其他同学会从不同角度给出可以马上行动的建议。" :meta="`${total} 个真实问题`" />
    <section class="section">
      <div class="container qa-layout">
        <main class="qa-list">
          <div class="qa-toolbar">
            <div>
              <strong>最新讨论</strong>
              <span>按发布时间排序</span>
            </div>
            <el-button type="primary" @click="askQuestion">提出我的问题</el-button>
          </div>
          <router-link v-for="(item, index) in questions" :key="item.id" :to="`/qa/${item.id}`" class="qa-item">
            <span class="qa-index">{{ String(index + 1).padStart(2, '0') }}</span>
            <div class="qa-main">
              <div class="qa-meta"><span>{{ item.categoryName || '创业通用' }}</span><span>{{ item.authorName }}</span><span>{{ formatDate(item.createdAt) }}</span></div>
              <h2>{{ item.title }}</h2>
              <p>{{ item.content }}</p>
              <div class="qa-footer"><span><el-icon><View /></el-icon>{{ item.viewCount }}</span><span><el-icon><ChatLineRound /></el-icon>{{ item.answerCount }} 个回答</span><span :class="item.status === 'RESOLVED' ? 'resolved' : ''">{{ item.status === 'RESOLVED' ? '已有解决方案' : '等待更多回答' }}</span></div>
            </div>
            <el-icon class="qa-arrow"><Right /></el-icon>
          </router-link>
          <div class="pagination-wrap" v-if="total > size">
            <el-pagination v-model:current-page="page" :page-size="size" :total="total" layout="prev, pager, next" @current-change="load" />
          </div>
        </main>
        <aside class="qa-aside">
          <div class="aside-panel ask-panel">
            <span class="aside-label">问得越具体，回答越有用</span>
            <h3>带上背景、尝试和卡点，再按下发布。</h3>
            <el-button type="primary" @click="askQuestion">写一个问题</el-button>
          </div>
          <div class="aside-panel">
            <span class="aside-label">常见主题</span>
            <button v-for="category in categories" :key="category.id" @click="askCategoryId = category.id; askQuestion()">{{ category.name }}<el-icon><Right /></el-icon></button>
          </div>
        </aside>
      </div>
    </section>

    <el-dialog v-model="dialog" title="提出创业问题" width="min(620px, 94vw)">
      <el-form label-position="top">
        <el-form-item label="问题主题">
          <el-select v-model="askForm.categoryId" clearable placeholder="选择一个方向" style="width:100%">
            <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="问题标题">
          <el-input v-model="askForm.title" maxlength="200" show-word-limit placeholder="例如：第一次做用户访谈，应该问多少人才够？" />
        </el-form-item>
        <el-form-item label="补充背景">
          <el-input v-model="askForm.content" type="textarea" :rows="6" placeholder="说明你已经知道什么、尝试过什么、现在具体卡在哪里。" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitQuestion">发布问题</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'
import PublicPageIntro from '../components/PublicPageIntro.vue'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const questions = ref([])
const categories = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const dialog = ref(false)
const submitting = ref(false)
const askCategoryId = ref(null)
const askForm = reactive({ title: '', content: '', categoryId: null })
const formatDate = (value) => value ? String(value).slice(0, 10) : ''
const load = async () => {
  const data = await http.get('/api/public/questions', { params: { page: page.value, size } })
  questions.value = data.items
  total.value = data.total
}
const askQuestion = () => {
  if (!auth.isLoggedIn) return router.push({ name: 'login', query: { redirect: route.fullPath } })
  if (auth.role !== 'STUDENT') return ElMessage.info('提问功能面向学生账号')
  askForm.categoryId = askCategoryId.value
  dialog.value = true
}
const submitQuestion = async () => {
  if (!askForm.title.trim() || !askForm.content.trim()) return ElMessage.warning('请填写问题标题和背景')
  submitting.value = true
  try {
    await http.post('/api/student/questions', askForm)
    ElMessage.success('问题已发布')
    dialog.value = false
    askForm.title = ''
    askForm.content = ''
    await load()
  } finally { submitting.value = false }
}
onMounted(async () => {
  categories.value = await http.get('/api/public/categories')
  await load()
})
</script>

<style scoped>
.qa-layout { display: grid; grid-template-columns: minmax(0,1fr) 280px; gap: 60px; }
.qa-toolbar { display: flex; align-items: center; justify-content: space-between; padding-bottom: 18px; border-bottom: 1px solid var(--ink); }
.qa-toolbar > div { display: flex; flex-direction: column; }
.qa-toolbar strong { font-size: 15px; }
.qa-toolbar span { margin-top: 4px; color: var(--muted); font-size: 10px; }
.qa-item { display: grid; grid-template-columns: 42px 1fr 24px; gap: 18px; padding: 28px 0; border-bottom: 1px solid var(--line); }
.qa-index { color: var(--coral); font-size: 11px; font-weight: 800; padding-top: 4px; }
.qa-meta { display: flex; gap: 14px; color: var(--muted); font-size: 10px; }
.qa-main h2 { margin: 10px 0 10px; font-size: 23px; letter-spacing: -.03em; }
.qa-main p { margin: 0; color: var(--muted); font-size: 12px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.qa-footer { display: flex; gap: 17px; margin-top: 16px; color: var(--muted); font-size: 10px; }
.qa-footer span { display: flex; align-items: center; gap: 5px; }
.qa-footer .resolved { color: var(--blue); font-weight: 700; }
.qa-arrow { align-self: center; }
.qa-aside { display: flex; flex-direction: column; gap: 18px; }
.aside-panel { padding: 24px; background: var(--white); border: 1px solid var(--line); }
.ask-panel { background: var(--yellow); }
.aside-label { color: var(--muted); font-size: 10px; font-weight: 700; }
.aside-panel h3 { margin: 14px 0 22px; font-size: 21px; line-height: 1.5; }
.aside-panel button { width: 100%; display: flex; align-items: center; justify-content: space-between; padding: 13px 0; border: 0; border-bottom: 1px solid var(--line); background: transparent; color: var(--ink); font-size: 12px; font-weight: 700; cursor: pointer; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 40px; }
@media (max-width: 850px) {
  .qa-layout { grid-template-columns: 1fr; }
  .qa-aside { display: none; }
}
@media (max-width: 600px) {
  .qa-item { grid-template-columns: 28px 1fr; gap: 12px; }
  .qa-arrow { display: none; }
}
</style>
