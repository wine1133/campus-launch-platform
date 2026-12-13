<template>
  <div>
    <div class="section-title"><span>我的问答</span><h2>问题被说清楚，答案才会变得具体。</h2></div>
    <div class="question-list">
      <router-link v-for="item in items" :key="item.id" :to="`/qa/${item.id}`" class="question-item">
        <div class="q-status" :class="item.status.toLowerCase()">{{ item.status === 'RESOLVED' ? '已解决' : '讨论中' }}</div>
        <div><h3>{{ item.title }}</h3><p>{{ item.content }}</p><span>{{ item.answerCount }} 个回答 · {{ formatDate(item.createdAt) }}</span></div>
        <el-icon><Right /></el-icon>
      </router-link>
      <div v-if="!items.length" class="empty-state"><h3>还没有发布过问题</h3><p>把正在卡住的事情写下来，导师和同学会给你建议。</p><router-link to="/qa"><el-button type="primary">去创业问答</el-button></router-link></div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../api/http'
const items = ref([])
const formatDate = (v) => v ? String(v).slice(0, 10) : ''
onMounted(async () => { items.value = await http.get('/api/student/questions') })
</script>

<style scoped>
.section-title span { color: var(--blue); font-size: 10px; font-weight: 800; }
.section-title h2 { margin: 8px 0 28px; font-size: 30px; letter-spacing: -.04em; }
.question-list { border-top: 1px solid var(--ink); }
.question-item { display: grid; grid-template-columns: 70px 1fr 22px; gap: 22px; align-items: center; padding: 23px 0; border-bottom: 1px solid var(--line); }
.q-status { padding: 6px 8px; border: 1px solid var(--line); border-radius: 999px; text-align: center; color: var(--muted); font-size: 9px; }
.q-status.resolved { color: var(--blue); border-color: rgba(39,87,215,.3); background: var(--blue-light); }
.question-item h3 { margin: 0 0 7px; font-size: 19px; }
.question-item p { margin: 0; color: var(--muted); font-size: 11px; display: -webkit-box; -webkit-line-clamp: 1; -webkit-box-orient: vertical; overflow: hidden; }
.question-item span { display: block; margin-top: 8px; color: var(--muted); font-size: 9px; }
@media (max-width: 600px) { .question-item { grid-template-columns: 58px 1fr; } .question-item > .el-icon { display: none; } }
</style>
