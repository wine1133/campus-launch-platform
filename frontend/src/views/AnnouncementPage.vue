<template>
  <div>
    <PublicPageIntro eyebrow="通知公告" title="重要的事，\n在这里说清楚。" text="平台更新、报名说明、审核规则和活动提醒。建议在参加项目或比赛前先看一眼最新公告。" :meta="`${items.length} 条公告`" />
    <section class="section">
      <div class="container notice-list">
        <router-link v-for="(item, index) in items" :key="item.id" :to="`/announcements/${item.id}`" class="notice-row">
          <div class="notice-date"><strong>{{ day(item.publishedAt || item.createdAt) }}</strong><span>{{ month(item.publishedAt || item.createdAt) }}</span></div>
          <div class="notice-main">
            <div class="notice-meta"><span v-if="item.pinned">置顶</span><span>{{ formatDate(item.publishedAt || item.createdAt) }}</span></div>
            <h2>{{ item.title }}</h2>
            <p>{{ item.summary }}</p>
          </div>
          <img :src="item.coverUrl" alt="" />
          <span class="notice-no">{{ String(index + 1).padStart(2, '0') }}</span>
        </router-link>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../api/http'
import PublicPageIntro from '../components/PublicPageIntro.vue'
const items = ref([])
const formatDate = (v) => v ? String(v).slice(0, 10).replaceAll('-', '.') : ''
const day = (v) => v ? String(v).slice(8, 10) : ''
const month = (v) => v ? `${String(v).slice(5, 7)} 月` : ''
onMounted(async () => { items.value = await http.get('/api/public/announcements') })
</script>

<style scoped>
.notice-list { border-top: 1px solid var(--ink); }
.notice-row { display: grid; grid-template-columns: 70px 1fr 190px 30px; gap: 28px; align-items: center; padding: 27px 0; border-bottom: 1px solid var(--line); }
.notice-date { display: flex; flex-direction: column; align-items: flex-start; }
.notice-date strong { font-family: var(--font-display); font-size: 34px; line-height: 1; }
.notice-date span { margin-top: 5px; color: var(--muted); font-size: 9px; }
.notice-meta { display: flex; gap: 10px; color: var(--muted); font-size: 9px; }
.notice-meta span:first-child { color: var(--coral); font-weight: 800; }
.notice-main h2 { margin: 8px 0 7px; font-size: 24px; letter-spacing: -.03em; }
.notice-main p { margin: 0; color: var(--muted); font-size: 12px; }
.notice-row img { width: 190px; height: 118px; object-fit: cover; }
.notice-no { color: var(--muted); font-size: 10px; align-self: start; }
.notice-row:hover h2 { color: var(--blue); }
@media (max-width: 760px) {
  .notice-row { grid-template-columns: 55px 1fr; gap: 14px; }
  .notice-row img, .notice-no { display: none; }
}
</style>
