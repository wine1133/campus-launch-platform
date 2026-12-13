<template>
  <article v-if="item" class="promotion-detail">
    <section class="promotion-head">
      <div class="container promotion-head-grid">
        <div>
          <router-link to="/promotions" class="back-link"><el-icon><Back /></el-icon> 返回创业故事</router-link>
          <div class="story-meta">{{ item.studentName }} · {{ item.projectName }}</div>
          <h1 class="display">{{ item.title }}</h1>
        </div>
        <p>{{ item.summary }}</p>
      </div>
    </section>
    <div class="container">
      <img :src="item.coverUrl" :alt="item.title" class="promotion-cover" />
      <div class="promotion-body">
        <aside><span>讲述者</span><strong>{{ item.studentName }}</strong><small>{{ item.projectName }}</small></aside>
        <div class="rich-content" v-html="item.content"></div>
      </div>
    </div>
  </article>
  <div v-else class="loading-wrap"><el-skeleton :rows="8" animated /></div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import http from '../api/http'
const route = useRoute()
const item = ref(null)
onMounted(async () => { item.value = await http.get(`/api/public/promotions/${route.params.id}`) })
</script>

<style scoped>
.promotion-head { padding: 58px 0 54px; background: var(--ink); color: var(--white); }
.promotion-head-grid { display: grid; grid-template-columns: 1.25fr .75fr; gap: 60px; align-items: end; }
.back-link { display: inline-flex; align-items: center; gap: 7px; color: rgba(255,255,255,.55); font-size: 11px; }
.story-meta { margin-top: 42px; color: var(--mint); font-size: 10px; font-weight: 700; }
.promotion-head h1 { margin: 18px 0 0; font-size: clamp(44px, 6vw, 76px); }
.promotion-head p { margin: 0 0 8px; color: rgba(255,255,255,.58); font-size: 14px; }
.promotion-cover { width: 100%; height: min(56vw, 590px); object-fit: cover; }
.promotion-body { display: grid; grid-template-columns: 170px minmax(0,700px); gap: 70px; justify-content: center; padding: 62px 0 90px; }
.promotion-body aside { align-self: start; padding-top: 10px; display: flex; flex-direction: column; }
.promotion-body aside span { color: var(--muted); font-size: 9px; }
.promotion-body aside strong { margin-top: 9px; font-size: 16px; }
.promotion-body aside small { margin-top: 4px; color: var(--muted); }
.rich-content { font-size: 16px; line-height: 2; }
.rich-content :deep(p:first-child)::first-letter { font-family: var(--font-display); float: left; font-size: 68px; line-height: .8; margin: 10px 10px 0 0; color: var(--blue); }
@media (max-width: 800px) {
  .promotion-head-grid { grid-template-columns: 1fr; gap: 24px; }
  .promotion-body { grid-template-columns: 1fr; gap: 30px; }
}
</style>
