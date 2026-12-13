<template>
  <div v-if="project" class="detail-page">
    <section class="detail-hero">
      <div class="container detail-hero-inner">
        <div class="detail-breadcrumb"><router-link to="/projects">项目库</router-link><span>/</span><span>{{ project.categoryName }}</span></div>
        <div class="detail-title-row">
          <div>
            <span class="pill"><i class="status-dot"></i>{{ stageLabel(project.stage) }}</span>
            <h1 class="display">{{ project.title }}</h1>
            <p>{{ project.summary }}</p>
          </div>
          <div class="detail-actions">
            <el-button size="large" @click="toggleFavorite">
              <el-icon><StarFilled v-if="favorited" /><Star v-else /></el-icon>
              {{ favorited ? '已收藏' : '收藏项目' }}
            </el-button>
            <el-button type="primary" size="large" @click="openRegister">申请加入项目</el-button>
          </div>
        </div>
      </div>
    </section>

    <section class="container detail-cover-wrap">
      <img :src="project.coverUrl" :alt="project.title" class="detail-cover" />
      <div class="cover-stamp"><span>导师</span><strong>{{ project.teacherName }}</strong></div>
    </section>

    <section class="section detail-body-section">
      <div class="container detail-layout">
        <article class="detail-content">
          <div class="content-block">
            <span class="block-index">01</span>
            <div>
              <h2>项目在做什么</h2>
              <div class="rich-content project-description">{{ project.description }}</div>
            </div>
          </div>
          <div class="content-block">
            <span class="block-index">02</span>
            <div>
              <h2>为什么值得做</h2>
              <div class="innovation-quote">{{ project.innovation }}</div>
            </div>
          </div>
          <div class="content-block">
            <span class="block-index">03</span>
            <div>
              <h2>项目成员</h2>
              <div class="member-list">
                <div v-for="member in project.members || []" :key="member.id" class="member-item">
                  <img :src="member.avatar" alt="" />
                  <div><strong>{{ member.realName }}</strong><span>{{ member.roleInProject }} · {{ member.college }}</span></div>
                </div>
              </div>
            </div>
          </div>
        </article>

        <aside class="project-sidebar">
          <div class="side-panel">
            <span class="side-label">项目状态</span>
            <div class="side-value">{{ stageLabel(project.stage) }}</div>
            <div class="side-metrics">
              <div><strong>{{ project.memberCount }}</strong><span>当前成员</span></div>
              <div><strong>{{ project.teamSize }}</strong><span>计划规模</span></div>
              <div><strong>{{ project.favoriteCount }}</strong><span>收藏</span></div>
            </div>
          </div>
          <div class="side-panel">
            <span class="side-label">适合这样的你</span>
            <ul>
              <li>愿意先做用户访谈和真实验证</li>
              <li>能和不同专业伙伴持续协作</li>
              <li>对 {{ project.categoryName }} 方向有长期兴趣</li>
            </ul>
          </div>
          <div class="side-cta">
            <span>对这个项目有疑问？</span>
            <router-link to="/qa">去创业问答提问 <el-icon><Right /></el-icon></router-link>
          </div>
        </aside>
      </div>
    </section>

    <el-dialog v-model="dialogVisible" title="申请加入项目" width="min(520px, 92vw)">
      <el-form label-position="top">
        <el-form-item label="你想加入的原因">
          <el-input v-model="form.reason" type="textarea" :rows="4" placeholder="说说你的技能、经历，以及你能为项目带来的帮助。" />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="form.contact" placeholder="微信、手机号或其他常用联系方式" />
        </el-form-item>
        <el-form-item label="关联赛事（可选）">
          <el-select v-model="form.competitionId" clearable placeholder="选择要参加的赛事" style="width:100%">
            <el-option v-for="item in competitions" :key="item.id" :label="item.title" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitRegistration">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
  <div v-else class="loading-wrap"><el-skeleton :rows="8" animated /></div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const project = ref(null)
const favorited = ref(false)
const dialogVisible = ref(false)
const submitting = ref(false)
const competitions = ref([])
const form = reactive({ reason: '', contact: '', competitionId: null })
const stageLabel = (value) => ({ IDEA: '概念验证', PROTOTYPE: '原型阶段', GROWING: '成长阶段' }[value] || value)

const load = async () => {
  project.value = await http.get(`/api/public/projects/${route.params.id}`)
  competitions.value = await http.get('/api/public/competitions')
  if (auth.role === 'STUDENT') {
    const [favorites, registrations] = await Promise.all([
      http.get('/api/student/favorites'),
      http.get('/api/student/registrations')
    ])
    favorited.value = favorites.some(item => Number(item.id) === Number(project.value.id))
    if (registrations.some(item => Number(item.projectId) === Number(project.value.id) && item.status !== 'REJECTED')) {
      form.reason = '这个项目我已经申请加入，可以在原报名记录中查看进度。'
    }
  }
}
const toggleFavorite = async () => {
  if (!auth.isLoggedIn) return router.push({ name: 'login', query: { redirect: route.fullPath } })
  if (auth.role !== 'STUDENT') return ElMessage.info('收藏是学生账号的功能')
  const data = await http.post(`/api/student/favorites/${project.value.id}`)
  favorited.value = data.favorited
  ElMessage.success(data.favorited ? '已加入收藏' : '已取消收藏')
}
const openRegister = () => {
  if (!auth.isLoggedIn) return router.push({ name: 'login', query: { redirect: route.fullPath } })
  if (auth.role !== 'STUDENT') return ElMessage.info('只有学生账号可以申请加入项目')
  dialogVisible.value = true
}
const submitRegistration = async () => {
  if (!form.reason.trim()) return ElMessage.warning('请先填写申请原因')
  submitting.value = true
  try {
    await http.post('/api/student/registrations', { ...form, projectId: project.value.id })
    ElMessage.success('申请已提交，导师审核后会更新状态')
    dialogVisible.value = false
  } finally { submitting.value = false }
}
onMounted(load)
</script>

<style scoped>
.detail-page { padding-top: 1px; }
.detail-hero { padding: 48px 0 42px; background: var(--ink); color: var(--white); }
.detail-breadcrumb { display: flex; gap: 9px; color: rgba(255,255,255,.45); font-size: 11px; }
.detail-breadcrumb a { color: var(--mint); }
.detail-title-row { display: flex; justify-content: space-between; gap: 50px; align-items: flex-end; margin-top: 38px; }
.detail-title-row > div:first-child { max-width: 820px; }
.detail-title-row .pill { color: var(--ink); border-color: transparent; background: var(--mint); }
.detail-title-row h1 { margin: 20px 0 18px; font-size: clamp(54px, 7vw, 92px); }
.detail-title-row p { max-width: 700px; margin: 0; color: rgba(255,255,255,.6); font-size: 15px; }
.detail-actions { display: flex; gap: 10px; flex-shrink: 0; padding-bottom: 6px; }
.detail-actions :deep(.el-button:first-child) { background: transparent; border-color: rgba(255,255,255,.25); color: var(--white); }
.detail-cover-wrap { position: relative; margin-top: -1px; }
.detail-cover { width: 100%; height: min(58vw, 620px); object-fit: cover; }
.cover-stamp { position: absolute; right: 32px; bottom: 32px; display: flex; flex-direction: column; padding: 18px 24px; background: rgba(255,253,248,.92); backdrop-filter: blur(12px); color: var(--ink); }
.cover-stamp span { color: var(--muted); font-size: 9px; }
.cover-stamp strong { margin-top: 4px; font-size: 18px; }
.detail-body-section { padding-top: 76px; }
.detail-layout { display: grid; grid-template-columns: minmax(0,1fr) 300px; gap: 74px; }
.detail-content { display: flex; flex-direction: column; gap: 62px; }
.content-block { display: grid; grid-template-columns: 46px 1fr; gap: 24px; padding-top: 28px; border-top: 1px solid var(--line); }
.block-index { padding-top: 6px; color: var(--coral); font-size: 11px; font-weight: 800; }
.content-block h2 { margin: 0 0 23px; font-size: 32px; letter-spacing: -.04em; }
.project-description { white-space: pre-line; }
.innovation-quote { padding: 28px 30px; border-left: 4px solid var(--blue); background: var(--white); font-family: var(--font-display); font-size: 23px; line-height: 1.75; color: var(--ink); }
.member-list { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.member-item { display: flex; align-items: center; gap: 13px; padding: 15px; background: var(--white); border: 1px solid var(--line); }
.member-item img { width: 43px; height: 43px; border-radius: 50%; background: var(--blue-light); }
.member-item div { display: flex; flex-direction: column; }
.member-item strong { font-size: 13px; }
.member-item span { margin-top: 4px; color: var(--muted); font-size: 10px; }
.project-sidebar { position: sticky; top: 110px; align-self: start; display: flex; flex-direction: column; gap: 18px; }
.side-panel { padding: 24px; background: var(--white); border: 1px solid var(--line); }
.side-label { color: var(--muted); font-size: 10px; font-weight: 700; }
.side-value { margin-top: 8px; font-family: var(--font-display); font-size: 30px; font-weight: 900; }
.side-metrics { display: grid; grid-template-columns: repeat(3,1fr); gap: 8px; margin-top: 22px; padding-top: 18px; border-top: 1px solid var(--line); }
.side-metrics div { display: flex; flex-direction: column; }
.side-metrics strong { font-size: 19px; }
.side-metrics span { margin-top: 3px; color: var(--muted); font-size: 9px; }
.side-panel ul { margin: 16px 0 0; padding-left: 18px; color: var(--muted); font-size: 12px; line-height: 2; }
.side-cta { padding: 24px; background: var(--yellow); display: flex; flex-direction: column; gap: 12px; }
.side-cta span { font-size: 11px; }
.side-cta a { display: flex; align-items: center; justify-content: space-between; font-weight: 800; font-size: 14px; }
@media (max-width: 900px) {
  .detail-title-row { flex-direction: column; align-items: flex-start; }
  .detail-layout { grid-template-columns: 1fr; gap: 46px; }
  .project-sidebar { position: static; }
}
@media (max-width: 640px) {
  .detail-actions { flex-direction: column; width: 100%; }
  .detail-actions .el-button { width: 100%; margin: 0; }
  .detail-cover { height: 64vw; }
  .cover-stamp { right: 14px; bottom: 14px; padding: 12px 16px; }
  .content-block { grid-template-columns: 1fr; gap: 8px; }
  .member-list { grid-template-columns: 1fr; }
  .innovation-quote { font-size: 19px; }
}
</style>
