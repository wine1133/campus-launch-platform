<template>
  <div v-if="question" class="qa-detail-page">
    <section class="question-head">
      <div class="container question-head-inner">
        <router-link to="/qa" class="back-link"><el-icon><Back /></el-icon> 返回问答</router-link>
        <div class="question-tags"><span>{{ question.categoryName || '创业通用' }}</span><span>{{ question.status === 'RESOLVED' ? '已有解决方案' : '讨论中' }}</span></div>
        <h1 class="display">{{ question.title }}</h1>
        <div class="question-meta">
          <img :src="question.avatar" alt="" />
          <span>{{ question.authorName }}</span>
          <span>{{ formatDate(question.createdAt) }}</span>
          <span><el-icon><View /></el-icon>{{ question.viewCount }}</span>
        </div>
      </div>
    </section>
    <section class="section answer-section">
      <div class="container answer-layout">
        <main>
          <article class="question-body">
            <span class="content-label">问题背景</span>
            <p>{{ question.content }}</p>
          </article>
          <div class="answer-heading">
            <h2>{{ question.answers?.length || 0 }} 个回答</h2>
            <span>从经验出发，给出具体建议</span>
          </div>
          <article v-for="answer in question.answers || []" :key="answer.id" class="answer-card" :class="{ accepted: answer.is_accepted }">
            <div class="answer-author">
              <img :src="answer.avatar" alt="" />
              <div><strong>{{ answer.authorName }}</strong><span>{{ answer.role === 'TEACHER' ? '认证导师' : answer.role === 'ADMIN' ? '平台管理员' : '学生' }} · {{ formatDate(answer.createdAt) }}</span></div>
              <span v-if="answer.is_accepted" class="accepted-tag"><el-icon><CircleCheckFilled /></el-icon> 已被采纳</span>
            </div>
            <p>{{ answer.content }}</p>
          </article>

          <div class="answer-editor">
            <div class="editor-head"><h3>补充一个回答</h3><span>少讲大道理，多给可执行的做法。</span></div>
            <el-input v-model="answerText" type="textarea" :rows="6" placeholder="你可以分享自己的经验、方法或踩过的坑。" :disabled="!canAnswer" />
            <div class="editor-foot">
              <span v-if="!canAnswer">{{ auth.isLoggedIn ? '当前账号没有回答权限' : '登录学生账号后可以回答' }}</span>
              <span v-else>回答发布后会立即公开</span>
              <el-button v-if="!auth.isLoggedIn" @click="$router.push({ name: 'login', query: { redirect: route.fullPath } })">去登录</el-button>
              <el-button v-else-if="canAnswer" type="primary" :loading="submitting" @click="submitAnswer">发布回答</el-button>
            </div>
          </div>
        </main>
        <aside class="answer-aside">
          <div class="aside-card">
            <span>问一个更好的问题</span>
            <h3>问题里最好包含：背景、已尝试的方法、具体卡点。</h3>
            <router-link to="/qa" class="text-link">回到问答列表 <el-icon><Right /></el-icon></router-link>
          </div>
        </aside>
      </div>
    </section>
  </div>
  <div v-else class="loading-wrap"><el-skeleton :rows="8" animated /></div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const auth = useAuthStore()
const question = ref(null)
const answerText = ref('')
const submitting = ref(false)
const canAnswer = computed(() => auth.role === 'STUDENT')
const formatDate = (value) => value ? String(value).slice(0, 10) : ''
const load = async () => { question.value = await http.get(`/api/public/questions/${route.params.id}`) }
const submitAnswer = async () => {
  if (!answerText.value.trim()) return ElMessage.warning('请先写回答内容')
  submitting.value = true
  try {
    await http.post(`/api/student/questions/${route.params.id}/answers`, { content: answerText.value })
    answerText.value = ''
    ElMessage.success('回答已发布')
    await load()
  } finally { submitting.value = false }
}
onMounted(load)
</script>

<style scoped>
.question-head { background: var(--ink); color: var(--white); padding: 54px 0 58px; }
.question-head-inner { max-width: 920px; }
.back-link { display: inline-flex; align-items: center; gap: 7px; color: rgba(255,255,255,.55); font-size: 11px; }
.question-tags { display: flex; gap: 9px; margin-top: 40px; }
.question-tags span { padding: 6px 10px; border: 1px solid rgba(255,255,255,.18); border-radius: 999px; color: var(--mint); font-size: 10px; }
.question-head h1 { margin: 22px 0 22px; font-size: clamp(42px, 6vw, 72px); }
.question-meta { display: flex; align-items: center; gap: 13px; color: rgba(255,255,255,.52); font-size: 11px; }
.question-meta img { width: 34px; height: 34px; border-radius: 50%; background: var(--blue-light); }
.question-meta span { display: flex; align-items: center; gap: 5px; }
.answer-layout { display: grid; grid-template-columns: minmax(0,1fr) 260px; gap: 60px; }
.question-body { padding: 30px; background: var(--white); border-left: 4px solid var(--yellow); }
.content-label { color: var(--muted); font-size: 10px; font-weight: 700; }
.question-body p { margin: 16px 0 0; white-space: pre-line; font-size: 15px; }
.answer-heading { display: flex; align-items: flex-end; justify-content: space-between; margin: 46px 0 16px; padding-bottom: 15px; border-bottom: 1px solid var(--ink); }
.answer-heading h2 { margin: 0; font-size: 20px; }
.answer-heading span { color: var(--muted); font-size: 10px; }
.answer-card { padding: 26px 0; border-bottom: 1px solid var(--line); }
.answer-card.accepted { background: linear-gradient(90deg, rgba(184,232,215,.3), transparent); padding-left: 18px; }
.answer-author { display: flex; align-items: center; gap: 11px; }
.answer-author img { width: 40px; height: 40px; border-radius: 50%; background: var(--blue-light); }
.answer-author div { display: flex; flex-direction: column; }
.answer-author strong { font-size: 13px; }
.answer-author span { margin-top: 3px; color: var(--muted); font-size: 10px; }
.accepted-tag { display: inline-flex; align-items: center; gap: 5px; margin-left: auto; color: var(--blue); font-size: 10px; font-weight: 800; }
.answer-card > p { margin: 18px 0 0 51px; white-space: pre-line; color: var(--ink-soft); font-size: 14px; }
.answer-editor { margin-top: 44px; padding: 28px; background: var(--white); border: 1px solid var(--line); }
.editor-head { display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 20px; }
.editor-head h3 { margin: 0; font-size: 20px; }
.editor-head span { color: var(--muted); font-size: 10px; }
.editor-foot { display: flex; justify-content: space-between; align-items: center; margin-top: 14px; color: var(--muted); font-size: 10px; }
.answer-aside { position: sticky; top: 110px; align-self: start; }
.aside-card { padding: 24px; background: var(--yellow); }
.aside-card > span { color: rgba(13,35,66,.55); font-size: 10px; font-weight: 700; }
.aside-card h3 { margin: 14px 0 24px; font-size: 18px; line-height: 1.6; }
@media (max-width: 850px) {
  .answer-layout { grid-template-columns: 1fr; }
  .answer-aside { display: none; }
}
@media (max-width: 600px) {
  .answer-heading { align-items: flex-start; flex-direction: column; gap: 6px; }
  .answer-card > p { margin-left: 0; }
  .editor-head, .editor-foot { align-items: flex-start; flex-direction: column; gap: 8px; }
}
</style>
