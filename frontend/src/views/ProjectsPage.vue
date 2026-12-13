<template>
  <div class="projects-page">
    <section class="page-hero">
      <div class="container page-hero-grid">
        <div>
          <span class="eyebrow">校园项目库</span>
          <h1 class="display">找到一个<br />你愿意加入的<br />正在进行时。</h1>
        </div>
        <div class="hero-note">
          <p>这里的项目来自真实校园团队，覆盖数字科技、绿色生活、文化创意、社会创新和智能制造。</p>
          <div class="hero-note-meta"><span>{{ total }} 个公开项目</span><span>持续更新</span></div>
        </div>
      </div>
    </section>

    <section class="filter-section">
      <div class="container filter-bar">
        <div class="search-box">
          <el-icon><Search /></el-icon>
          <input v-model="keyword" placeholder="搜索项目名称、方向或关键词" @keyup.enter="applyFilter" />
        </div>
        <div class="filter-tabs">
          <button :class="{ active: !categoryId }" @click="selectCategory(null)">全部</button>
          <button v-for="category in categories" :key="category.id" :class="{ active: categoryId === category.id }" @click="selectCategory(category.id)">{{ category.name }}</button>
        </div>
        <el-select v-model="stage" placeholder="阶段" clearable @change="applyFilter" class="stage-select">
          <el-option label="概念验证" value="IDEA" />
          <el-option label="原型阶段" value="PROTOTYPE" />
          <el-option label="成长阶段" value="GROWING" />
        </el-select>
      </div>
    </section>

    <section class="section project-list-section">
      <div class="container">
        <div v-if="loading" class="loading-wrap"><el-skeleton :rows="6" animated /></div>
        <template v-else>
          <div v-if="projects.length" class="project-grid">
            <router-link v-for="project in projects" :key="project.id" :to="`/projects/${project.id}`" class="project-card">
              <div class="project-image">
                <img :src="project.coverUrl" :alt="project.title" />
                <span class="project-stage">{{ stageLabel(project.stage) }}</span>
                <span class="project-views"><el-icon><View /></el-icon>{{ project.viewCount }}</span>
              </div>
              <div class="project-info">
                <div class="project-topline"><span>{{ project.categoryName }}</span><span>导师 {{ project.teacherName }}</span></div>
                <h2>{{ project.title }}</h2>
                <p>{{ project.summary }}</p>
                <div class="project-foot">
                  <div><span>{{ project.memberCount || project.teamSize }} 人团队</span><span>{{ project.favoriteCount }} 人收藏</span></div>
                  <span class="go-icon"><el-icon><Right /></el-icon></span>
                </div>
              </div>
            </router-link>
          </div>
          <div v-else class="empty-state">
            <h3>没有找到匹配的项目</h3>
            <p>换一个关键词或分类试试。</p>
            <el-button @click="resetFilter">清除筛选</el-button>
          </div>
          <div class="pagination-wrap" v-if="total > size">
            <el-pagination v-model:current-page="page" :page-size="size" :total="total" layout="prev, pager, next" @current-change="loadProjects" />
          </div>
        </template>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import http from '../api/http'

const route = useRoute()
const categories = ref([])
const projects = ref([])
const keyword = ref('')
const categoryId = ref(null)
const stage = ref('')
const page = ref(1)
const size = 9
const total = ref(0)
const loading = ref(true)

const stageLabel = (value) => ({ IDEA: '概念验证', PROTOTYPE: '原型阶段', GROWING: '成长阶段' }[value] || value)
const loadProjects = async () => {
  loading.value = true
  try {
    const data = await http.get('/api/public/projects', {
      params: { categoryId: categoryId.value || undefined, keyword: keyword.value || undefined, stage: stage.value || undefined, page: page.value, size }
    })
    projects.value = data.items
    total.value = data.total
  } finally { loading.value = false }
}
const applyFilter = () => { page.value = 1; loadProjects() }
const selectCategory = (id) => { categoryId.value = id; applyFilter() }
const resetFilter = () => { keyword.value = ''; categoryId.value = null; stage.value = ''; page.value = 1; loadProjects() }
onMounted(async () => {
  categoryId.value = route.query.category ? Number(route.query.category) : null
  categories.value = await http.get('/api/public/categories')
  await loadProjects()
})
</script>

<style scoped>
.page-hero { padding: 88px 0 70px; background: var(--ink); color: var(--white); }
.page-hero-grid { display: grid; grid-template-columns: 1.2fr .8fr; gap: 80px; align-items: end; }
.page-hero .eyebrow { color: var(--mint); }
.page-hero h1 { margin: 20px 0 0; font-size: clamp(56px, 7vw, 94px); }
.hero-note { padding-bottom: 8px; }
.hero-note p { color: rgba(255,255,255,.58); font-size: 14px; }
.hero-note-meta { display: flex; gap: 20px; margin-top: 24px; color: var(--yellow); font-size: 11px; font-weight: 700; }
.filter-section { border-bottom: 1px solid var(--line); background: var(--paper); position: sticky; top: 82px; z-index: 20; }
.filter-bar { min-height: 82px; display: flex; align-items: center; gap: 26px; }
.search-box { width: 300px; display: flex; align-items: center; gap: 10px; border-bottom: 1px solid var(--ink); padding: 8px 0; }
.search-box input { width: 100%; border: 0; outline: 0; background: transparent; color: var(--ink); font-size: 13px; }
.search-box input::placeholder { color: var(--muted); }
.filter-tabs { display: flex; gap: 7px; flex: 1; overflow-x: auto; }
.filter-tabs button { white-space: nowrap; border: 1px solid transparent; border-radius: 999px; padding: 8px 12px; background: transparent; color: var(--muted); font-size: 12px; font-weight: 700; cursor: pointer; }
.filter-tabs button.active { background: var(--ink); color: var(--white); }
.stage-select { width: 110px; }
.project-list-section { padding-top: 54px; }
.project-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 28px 22px; }
.project-card { border-bottom: 1px solid var(--line); padding-bottom: 25px; transition: .22s ease; }
.project-card:hover { transform: translateY(-4px); }
.project-image { aspect-ratio: 1.32 / 1; position: relative; overflow: hidden; background: var(--paper-strong); }
.project-image img { width: 100%; height: 100%; object-fit: cover; transition: transform .5s ease; }
.project-card:hover img { transform: scale(1.04); }
.project-stage { position: absolute; left: 14px; top: 14px; padding: 6px 10px; border-radius: 999px; background: rgba(255,253,248,.9); backdrop-filter: blur(8px); font-size: 10px; font-weight: 800; }
.project-views { position: absolute; right: 14px; bottom: 14px; display: flex; align-items: center; gap: 5px; padding: 5px 9px; border-radius: 999px; background: rgba(13,35,66,.75); color: var(--white); font-size: 10px; }
.project-info { padding-top: 18px; }
.project-topline { display: flex; justify-content: space-between; color: var(--muted); font-size: 10px; }
.project-info h2 { margin: 12px 0 9px; font-size: 24px; letter-spacing: -.04em; }
.project-info p { min-height: 47px; margin: 0; color: var(--muted); font-size: 12px; line-height: 1.75; }
.project-foot { display: flex; align-items: center; justify-content: space-between; margin-top: 20px; font-size: 10px; }
.project-foot div { display: flex; gap: 15px; color: var(--muted); }
.go-icon { width: 34px; height: 34px; border: 1px solid var(--line); border-radius: 50%; display: grid; place-items: center; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 52px; }
@media (max-width: 900px) {
  .page-hero-grid { grid-template-columns: 1fr; gap: 30px; }
  .filter-bar { flex-wrap: wrap; padding: 18px 0; }
  .search-box { width: 100%; }
  .filter-tabs { width: 100%; }
  .project-grid { grid-template-columns: 1fr 1fr; }
}
@media (max-width: 640px) {
  .page-hero { padding: 60px 0 50px; }
  .project-grid { grid-template-columns: 1fr; }
  .filter-section { top: 70px; }
  .stage-select { width: 100%; }
}
</style>
