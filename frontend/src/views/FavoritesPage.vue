<template>
  <div>
    <div class="section-title"><span>我的收藏</span><h2>先收好，再找时间认真看。</h2></div>
    <div v-if="items.length" class="favorite-grid">
      <article v-for="item in items" :key="item.id" class="favorite-item">
        <router-link :to="`/projects/${item.id}`"><img :src="item.coverUrl" alt="" /></router-link>
        <div class="favorite-body">
          <div class="meta">{{ item.categoryName }} · {{ stageLabel(item.stage) }}</div>
          <h3><router-link :to="`/projects/${item.id}`">{{ item.title }}</router-link></h3>
          <p>{{ item.summary }}</p>
          <div class="foot"><span>导师 {{ item.teacherName }}</span><el-button text type="danger" @click="remove(item)">取消收藏</el-button></div>
        </div>
      </article>
    </div>
    <div v-else class="empty-state"><h3>还没有收藏项目</h3><p>去项目库看看，遇到想继续了解的项目就收藏起来。</p><router-link to="/projects"><el-button type="primary">浏览项目库</el-button></router-link></div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api/http'
const items = ref([])
const stageLabel = (v) => ({ IDEA: '概念验证', PROTOTYPE: '原型阶段', GROWING: '成长阶段' }[v] || v)
const load = async () => { items.value = await http.get('/api/student/favorites') }
const remove = async (item) => {
  await http.post(`/api/student/favorites/${item.id}`)
  ElMessage.success('已取消收藏')
  await load()
}
onMounted(load)
</script>

<style scoped>
.section-title span { color: var(--blue); font-size: 10px; font-weight: 800; }
.section-title h2 { margin: 8px 0 28px; font-size: 30px; letter-spacing: -.04em; }
.favorite-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 24px; }
.favorite-item { display: grid; grid-template-columns: 180px 1fr; background: var(--white); border: 1px solid var(--line); }
.favorite-item > a img { width: 100%; height: 100%; object-fit: cover; }
.favorite-body { padding: 20px; display: flex; flex-direction: column; }
.meta { color: var(--muted); font-size: 9px; }
.favorite-body h3 { margin: 9px 0; font-size: 20px; }
.favorite-body p { margin: 0; color: var(--muted); font-size: 11px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.foot { margin-top: auto; padding-top: 16px; display: flex; align-items: center; justify-content: space-between; color: var(--muted); font-size: 9px; }
@media (max-width: 900px) { .favorite-grid { grid-template-columns: 1fr; } }
@media (max-width: 560px) { .favorite-item { grid-template-columns: 1fr; } .favorite-item > a img { height: 190px; } }
</style>
