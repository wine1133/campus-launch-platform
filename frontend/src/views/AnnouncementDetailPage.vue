<template>
  <article v-if="item" class="notice-detail">
    <section class="notice-hero">
      <div class="container narrow">
        <router-link to="/announcements" class="back-link"><el-icon><Back /></el-icon> 返回通知公告</router-link>
        <div class="notice-meta">{{ formatDate(item.publishedAt || item.createdAt) }} · 平台公告</div>
        <h1 class="display">{{ item.title }}</h1>
        <p>{{ item.summary }}</p>
      </div>
    </section>
    <div class="container narrow">
      <img v-if="item.coverUrl" :src="item.coverUrl" alt="" class="hero-cover" />
      <div class="article-body rich-content" v-html="item.content"></div>
      <div class="article-end"><span>END</span><router-link to="/announcements" class="text-link">查看其他公告 <el-icon><Right /></el-icon></router-link></div>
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
const formatDate = (v) => v ? String(v).slice(0, 10).replaceAll('-', '.') : ''
onMounted(async () => { item.value = await http.get(`/api/public/announcements/${route.params.id}`) })
</script>

<style scoped>
.notice-hero { padding: 58px 0 54px; background: var(--ink); color: var(--white); }
.narrow { max-width: 860px; }
.back-link { display: inline-flex; align-items: center; gap: 7px; color: rgba(255,255,255,.55); font-size: 11px; }
.notice-meta { margin-top: 44px; color: var(--mint); font-size: 10px; font-weight: 700; }
.notice-hero h1 { margin: 18px 0 18px; font-size: clamp(42px, 6vw, 72px); }
.notice-hero p { max-width: 700px; margin: 0; color: rgba(255,255,255,.58); font-size: 14px; }
.hero-cover { width: 100%; max-height: 460px; object-fit: cover; margin-top: 42px; }
.article-body { padding: 48px 0; font-size: 16px; }
.article-body :deep(p) { margin: 1.3em 0; }
.article-end { display: flex; align-items: center; justify-content: space-between; padding: 28px 0 70px; border-top: 1px solid var(--line); }
.article-end > span { font-family: var(--font-display); color: var(--muted); font-size: 20px; letter-spacing: .1em; }
</style>
