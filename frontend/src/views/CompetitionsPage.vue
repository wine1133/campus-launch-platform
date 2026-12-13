<template>
  <div>
    <PublicPageIntro eyebrow="大赛与活动日历" title="让项目，\n去更大的现场。" text="从校内选拔到省级挑战赛，找到适合当前阶段的比赛与工作坊。提前准备材料，比临门一脚更重要。" :meta="`${items.length} 场开放中的活动`" />
    <section class="section">
      <div class="container competition-grid">
        <article v-for="(item, index) in items" :key="item.id" class="competition-card">
          <div class="card-image" @click="open(item)">
            <img :src="item.coverUrl" :alt="item.title" />
            <span class="level">{{ item.level }}</span>
            <span class="card-no">{{ String(index + 1).padStart(2, '0') }}</span>
          </div>
          <div class="card-body">
            <div class="meta"><span>{{ item.organizer }}</span><span>{{ formatDate(item.startDate) }} — {{ formatDate(item.endDate) }}</span></div>
            <h2 @click="open(item)">{{ item.title }}</h2>
            <div class="deadline"><span>报名截止</span><strong>{{ formatDate(item.registrationDeadline) }}</strong></div>
            <el-button text @click="open(item)">查看活动说明 <el-icon><Right /></el-icon></el-button>
          </div>
        </article>
      </div>
    </section>
    <el-dialog v-model="dialog" :title="active?.title" width="min(760px, 94vw)">
      <div v-if="active" class="dialog-content">
        <div class="dialog-meta">
          <span>{{ active.organizer }}</span><span>{{ active.level }}</span><span>报名截止 {{ formatDate(active.registrationDeadline) }}</span>
        </div>
        <p class="dialog-summary">{{ active.content }}</p>
        <div class="dialog-action">
          <span>想带着项目参加？先去项目库找到团队，再提交报名。</span>
          <router-link to="/projects" class="text-link">浏览项目库 <el-icon><Right /></el-icon></router-link>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../api/http'
import PublicPageIntro from '../components/PublicPageIntro.vue'

const items = ref([])
const dialog = ref(false)
const active = ref(null)
const formatDate = (value) => value ? String(value).slice(0, 10).replaceAll('-', '.') : ''
const open = (item) => { active.value = item; dialog.value = true }
onMounted(async () => { items.value = await http.get('/api/public/competitions') })
</script>

<style scoped>
.competition-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 48px 28px; }
.competition-card { display: grid; grid-template-columns: .9fr 1.1fr; gap: 24px; }
.card-image { position: relative; min-height: 300px; overflow: hidden; cursor: pointer; }
.card-image img { width: 100%; height: 100%; object-fit: cover; transition: transform .5s ease; }
.competition-card:hover img { transform: scale(1.04); }
.level { position: absolute; left: 14px; top: 14px; padding: 6px 10px; background: var(--yellow); font-size: 10px; font-weight: 800; }
.card-no { position: absolute; right: 14px; bottom: 12px; color: var(--white); font-size: 11px; }
.card-body { padding: 6px 0; display: flex; flex-direction: column; }
.meta { display: flex; flex-direction: column; gap: 4px; color: var(--muted); font-size: 10px; }
.card-body h2 { margin: 20px 0; font-size: 29px; line-height: 1.35; letter-spacing: -.04em; cursor: pointer; }
.deadline { margin-top: auto; padding-top: 18px; border-top: 1px solid var(--line); display: flex; align-items: center; justify-content: space-between; }
.deadline span { color: var(--muted); font-size: 10px; }
.deadline strong { font-size: 15px; }
.card-body .el-button { align-self: flex-start; padding-left: 0; margin-top: 12px; }
.dialog-meta { display: flex; gap: 10px; flex-wrap: wrap; color: var(--muted); font-size: 11px; }
.dialog-summary { margin-top: 24px; white-space: pre-line; }
.dialog-action { margin-top: 35px; padding-top: 24px; border-top: 1px solid var(--line); display: flex; justify-content: space-between; align-items: center; gap: 20px; }
.dialog-action > span { color: var(--muted); font-size: 12px; }
@media (max-width: 900px) {
  .competition-grid { grid-template-columns: 1fr; }
}
@media (max-width: 600px) {
  .competition-card { grid-template-columns: 1fr; }
  .card-image { min-height: 240px; }
  .dialog-action { flex-direction: column; align-items: flex-start; }
}
</style>
