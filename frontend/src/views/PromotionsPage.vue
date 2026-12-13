<template>
  <div>
    <PublicPageIntro eyebrow="创业宣传" title="项目背后，\n是具体的人。" text="记录校园创业者正在做的尝试：他们看见了什么问题，为什么决定出发，又在如何验证下一步。" :meta="`${items.length} 个校园故事`" />
    <section class="section">
      <div class="container story-layout">
        <router-link v-for="(item, index) in items" :key="item.id" :to="`/promotions/${item.id}`" class="story-item" :class="{ lead: index === 0 }">
          <div class="story-image"><img :src="item.coverUrl" :alt="item.title" /><span>{{ String(index + 1).padStart(2, '0') }}</span></div>
          <div class="story-text">
            <div class="story-meta">{{ item.studentName }} · {{ item.projectName }}</div>
            <h2>{{ item.title }}</h2>
            <p>{{ item.summary }}</p>
            <span class="read-more">读这个故事 <el-icon><Right /></el-icon></span>
          </div>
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
onMounted(async () => { items.value = await http.get('/api/public/promotions') })
</script>

<style scoped>
.story-layout { display: grid; grid-template-columns: 1fr 1fr; gap: 54px 28px; }
.story-item { display: flex; flex-direction: column; gap: 22px; }
.story-item.lead { grid-column: 1 / 3; display: grid; grid-template-columns: 1.15fr .85fr; gap: 40px; align-items: center; }
.story-image { position: relative; aspect-ratio: 1.35/1; overflow: hidden; }
.story-item.lead .story-image { aspect-ratio: 1.5/1; }
.story-image img { width: 100%; height: 100%; object-fit: cover; transition: transform .5s ease; }
.story-item:hover img { transform: scale(1.035); }
.story-image span { position: absolute; right: 13px; bottom: 12px; color: var(--white); font-size: 10px; }
.story-meta { color: var(--blue); font-size: 10px; font-weight: 700; }
.story-text h2 { margin: 12px 0; font-family: var(--font-display); font-size: 30px; line-height: 1.4; letter-spacing: -.04em; }
.story-item.lead .story-text h2 { font-size: 43px; }
.story-text p { margin: 0; color: var(--muted); font-size: 12px; }
.read-more { display: inline-flex; align-items: center; gap: 7px; margin-top: 20px; font-size: 11px; font-weight: 800; border-bottom: 1px solid currentColor; padding-bottom: 4px; }
@media (max-width: 800px) {
  .story-layout { grid-template-columns: 1fr; }
  .story-item.lead { grid-column: auto; display: flex; }
  .story-item.lead .story-text h2 { font-size: 30px; }
}
</style>
