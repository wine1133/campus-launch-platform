<template>
  <div class="home">
    <section class="hero">
      <div class="container hero-grid">
        <div class="hero-copy">
          <div class="hero-kicker"><span class="pulse"></span> 校园里的下一次出发，正在发生</div>
          <h1 class="display">把想法，<br />发射到<br /><em>真实世界</em></h1>
          <p class="hero-lead">从项目库找到同行者，从导师陪跑里得到下一次行动。这里不收藏空想，只记录一个个被验证的校园项目。</p>
          <div class="hero-actions">
            <router-link to="/projects" class="primary-cta">发现校园项目 <el-icon><ArrowRight /></el-icon></router-link>
            <router-link to="/register" class="secondary-cta">带着想法加入</router-link>
          </div>
          <div class="hero-stats">
            <div><strong>{{ home.stats?.projects || 0 }}</strong><span>个公开项目</span></div>
            <div><strong>{{ home.stats?.competitions || 0 }}</strong><span>场校园赛事</span></div>
            <div><strong>{{ home.stats?.questions || 0 }}</strong><span>个真实问题</span></div>
          </div>
        </div>

        <div class="orbit-stage" aria-label="校园项目轨道图">
          <div class="orbit-grid"></div>
          <div class="orbit-ring ring-a"></div>
          <div class="orbit-ring ring-b"></div>
          <div class="orbit-ring ring-c"></div>
          <div class="orbit-core">
            <span>起点</span>
            <small>CAMPUS<br />LAUNCH</small>
          </div>
          <router-link v-for="(project, index) in home.featuredProjects?.slice(0, 3)" :key="project.id" :to="`/projects/${project.id}`" class="orbit-node" :class="`node-${index}`">
            <img :src="project.coverUrl" alt="" />
            <span>{{ project.title }}</span>
          </router-link>
          <div class="orbit-label label-a">想法</div>
          <div class="orbit-label label-b">同伴</div>
          <div class="orbit-label label-c">验证</div>
          <div class="orbit-signal"><i></i> LIVE PROJECTS</div>
        </div>
      </div>
    </section>

    <section class="category-strip">
      <div class="container category-grid">
        <router-link v-for="(category, index) in home.categories || []" :key="category.id" :to="{ path: '/projects', query: { category: category.id } }" class="category-item" :class="`tone-${index % 5}`">
          <span class="category-index">{{ String(index + 1).padStart(2, '0') }}</span>
          <strong>{{ category.name }}</strong>
          <span>{{ category.description }}</span>
          <el-icon><TopRight /></el-icon>
        </router-link>
      </div>
    </section>

    <section class="section projects-section">
      <div class="container">
        <div class="section-head">
          <div>
            <span class="eyebrow">正在生长的项目</span>
            <h2 class="display">不是 PPT，<br />是已经走出来的路。</h2>
          </div>
          <router-link to="/projects" class="text-link">浏览全部项目 <el-icon><ArrowRight /></el-icon></router-link>
        </div>
        <div class="project-editorial">
          <router-link v-for="(project, index) in home.featuredProjects?.slice(0, 4)" :key="project.id" :to="`/projects/${project.id}`" class="project-tile" :class="`tile-${index}`">
            <div class="tile-image">
              <img :src="project.coverUrl" :alt="project.title" />
              <span class="stage-tag">{{ stageLabel(project.stage) }}</span>
            </div>
            <div class="tile-body">
              <div class="tile-meta"><span>{{ project.categoryName }}</span><span>导师 {{ project.teacherName }}</span></div>
              <h3>{{ project.title }}</h3>
              <p>{{ project.summary }}</p>
              <div class="tile-foot"><span>{{ project.teamSize }} 人团队</span><el-icon><TopRight /></el-icon></div>
            </div>
          </router-link>
        </div>
      </div>
    </section>

    <section class="launch-path">
      <div class="container path-grid">
        <div class="path-copy">
          <span class="eyebrow">从灵感到第一次验证</span>
          <h2 class="display">一条能走通的<br />校园创业路径。</h2>
          <p>不必一开始就有完整商业计划。先把问题说清楚，找到愿意一起做的人，再用最小原型得到真实反馈。</p>
          <router-link to="/qa" class="path-link">先问一个好问题 <el-icon><ArrowRight /></el-icon></router-link>
        </div>
        <div class="path-steps">
          <div class="path-line"></div>
          <article v-for="(step, index) in steps" :key="step.title" class="path-step">
            <span class="step-number">{{ String(index + 1).padStart(2, '0') }}</span>
            <div>
              <h3>{{ step.title }}</h3>
              <p>{{ step.text }}</p>
            </div>
          </article>
        </div>
      </div>
    </section>

    <section class="section competitions-section">
      <div class="container">
        <div class="section-head">
          <div>
            <span class="eyebrow">把项目带到更大的现场</span>
            <h2 class="display">下一场比赛，<br />已经为你留好位置。</h2>
          </div>
          <router-link to="/competitions" class="text-link">查看大赛日历 <el-icon><ArrowRight /></el-icon></router-link>
        </div>
        <div class="competition-list">
          <router-link v-for="(item, index) in home.competitions || []" :key="item.id" to="/competitions" class="competition-row">
            <span class="competition-no">{{ String(index + 1).padStart(2, '0') }}</span>
            <div class="competition-main">
              <span class="competition-meta">{{ item.level }} · {{ item.organizer }}</span>
              <h3>{{ item.title }}</h3>
            </div>
            <div class="competition-date">
              <span>报名截止</span>
              <strong>{{ formatDate(item.registrationDeadline) }}</strong>
            </div>
            <el-icon class="row-arrow"><TopRight /></el-icon>
          </router-link>
        </div>
      </div>
    </section>

    <section class="stories-section section">
      <div class="container">
        <div class="section-head">
          <div>
            <span class="eyebrow">校园创业者在做什么</span>
            <h2 class="display">项目背后，<br />是具体的人。</h2>
          </div>
          <router-link to="/promotions" class="text-link">读更多故事 <el-icon><ArrowRight /></el-icon></router-link>
        </div>
        <div class="story-grid">
          <router-link v-for="(story, index) in home.promotions || []" :key="story.id" :to="`/promotions/${story.id}`" class="story-card" :class="{ featured: index === 0 }">
            <img :src="story.coverUrl" :alt="story.title" />
            <div class="story-overlay">
              <span>{{ story.studentName }} · {{ story.projectName }}</span>
              <h3>{{ story.title }}</h3>
              <p>{{ story.summary }}</p>
            </div>
          </router-link>
        </div>
      </div>
    </section>

    <section class="section-tight closing-section">
      <div class="container closing-grid">
        <div class="notice-board">
          <div class="mini-head"><span>通知公告</span><router-link to="/announcements">查看全部</router-link></div>
          <router-link v-for="notice in home.announcements?.slice(0, 3)" :key="notice.id" :to="`/announcements/${notice.id}`" class="notice-item">
            <span>{{ formatDate(notice.publishedAt || notice.createdAt) }}</span>
            <strong>{{ notice.title }}</strong>
            <el-icon><TopRight /></el-icon>
          </router-link>
        </div>
        <div class="question-callout">
          <span class="callout-mark">?</span>
          <h2 class="display">卡住了？<br />先把问题问出来。</h2>
          <p>用户访谈、材料成本、团队分工、比赛报名……在创业问答里，向导师和有经验的同学求助。</p>
          <router-link to="/qa" class="inverted-cta">进入创业问答 <el-icon><ArrowRight /></el-icon></router-link>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../api/http'

const home = ref({})
const steps = [
  { title: '发现真问题', text: '从校园日常里找到反复出现、值得被解决的痛点，而不是先想一个功能。' },
  { title: '找到同路人', text: '在项目中报名，和产品、设计、技术、运营伙伴组成能互补的小团队。' },
  { title: '做出小验证', text: '在导师陪跑下交付一个原型或一次真实服务，让用户反馈决定下一步。' }
]
const stageLabel = (stage) => ({ IDEA: '概念验证', PROTOTYPE: '原型阶段', GROWING: '成长阶段' }[stage] || stage)
const formatDate = (value) => value ? String(value).slice(0, 10).replaceAll('-', '.') : ''
onMounted(async () => {
  home.value = await http.get('/api/public/home')
})
</script>

<style scoped>
.hero { min-height: 760px; padding: 64px 0 54px; position: relative; overflow: hidden; }
.hero::before { content: ''; position: absolute; width: 52vw; height: 52vw; border-radius: 50%; right: -19vw; top: -18vw; background: var(--blue-light); opacity: .62; }
.hero-grid { display: grid; grid-template-columns: .92fr 1.08fr; align-items: center; gap: 50px; position: relative; }
.hero-copy { padding: 12px 0 22px; }
.hero-kicker { display: flex; align-items: center; gap: 10px; color: var(--ink-soft); font-size: 12px; font-weight: 700; }
.pulse { width: 8px; height: 8px; border-radius: 50%; background: var(--coral); box-shadow: 0 0 0 5px rgba(242,107,75,.13); }
.hero h1 { margin: 28px 0 25px; font-size: clamp(66px, 8.5vw, 118px); }
.hero h1 em { font-style: normal; color: var(--blue); position: relative; }
.hero h1 em::after { content: ''; position: absolute; height: 10px; left: 3px; right: 3px; bottom: 8px; background: var(--yellow); z-index: -1; transform: rotate(-1deg); }
.hero-lead { max-width: 510px; margin: 0 0 30px; color: var(--muted); font-size: 16px; line-height: 1.95; }
.hero-actions { display: flex; align-items: center; gap: 22px; }
.primary-cta { display: inline-flex; align-items: center; gap: 10px; padding: 15px 22px; border-radius: 999px; background: var(--ink); color: var(--white); font-size: 14px; font-weight: 800; transition: .2s ease; }
.primary-cta:hover { background: var(--blue); transform: translateY(-2px); }
.secondary-cta { font-size: 14px; font-weight: 700; border-bottom: 1px solid currentColor; padding-bottom: 4px; }
.hero-stats { display: flex; gap: 34px; margin-top: 54px; }
.hero-stats div { display: flex; flex-direction: column; }
.hero-stats strong { font-family: var(--font-display); font-size: 32px; letter-spacing: -.04em; }
.hero-stats span { margin-top: 6px; color: var(--muted); font-size: 11px; }
.orbit-stage { aspect-ratio: 1 / 1; max-height: 650px; position: relative; min-height: 520px; }
.orbit-grid { position: absolute; inset: 7%; border-radius: 50%; background-image: linear-gradient(rgba(13,35,66,.06) 1px, transparent 1px), linear-gradient(90deg, rgba(13,35,66,.06) 1px, transparent 1px); background-size: 32px 32px; mask-image: radial-gradient(circle, black 50%, transparent 72%); }
.orbit-ring { position: absolute; border: 1px solid rgba(13,35,66,.2); border-radius: 50%; left: 50%; top: 50%; transform: translate(-50%,-50%); }
.ring-a { width: 74%; height: 74%; }
.ring-b { width: 52%; height: 52%; border-style: dashed; animation: spin 36s linear infinite; }
.ring-c { width: 92%; height: 92%; border-color: rgba(39,87,215,.18); }
@keyframes spin { to { transform: translate(-50%,-50%) rotate(360deg); } }
.orbit-core { position: absolute; width: 168px; height: 168px; border-radius: 50%; left: 50%; top: 50%; transform: translate(-50%,-50%); background: var(--ink); color: var(--white); display: flex; flex-direction: column; align-items: center; justify-content: center; box-shadow: 0 25px 50px rgba(13,35,66,.22); z-index: 3; }
.orbit-core span { font-family: var(--font-display); font-size: 34px; font-weight: 900; letter-spacing: -.08em; }
.orbit-core small { margin-top: 7px; text-align: center; color: var(--mint); font-size: 8px; letter-spacing: .18em; line-height: 1.5; }
.orbit-node { position: absolute; display: flex; align-items: center; gap: 9px; padding: 7px 11px 7px 7px; background: var(--white); border: 1px solid var(--line); border-radius: 999px; box-shadow: 0 14px 30px rgba(13,35,66,.1); z-index: 4; font-size: 12px; font-weight: 800; transition: .2s ease; }
.orbit-node:hover { transform: translateY(-4px); border-color: var(--blue); }
.orbit-node img { width: 34px; height: 34px; border-radius: 50%; object-fit: cover; }
.node-0 { left: 2%; top: 22%; }
.node-1 { right: -1%; top: 38%; }
.node-2 { left: 8%; bottom: 15%; }
.orbit-label { position: absolute; padding: 6px 10px; border-radius: 999px; background: var(--paper); border: 1px solid var(--line); font-size: 10px; font-weight: 700; color: var(--ink-soft); }
.label-a { left: 25%; top: 12%; }
.label-b { right: 12%; bottom: 21%; }
.label-c { left: 12%; bottom: 34%; }
.orbit-signal { position: absolute; right: 8%; top: 13%; display: flex; align-items: center; gap: 7px; color: var(--blue); font-size: 9px; font-weight: 800; letter-spacing: .1em; }
.orbit-signal i { width: 6px; height: 6px; border-radius: 50%; background: var(--blue); }
.category-strip { border-top: 1px solid var(--line); border-bottom: 1px solid var(--line); }
.category-grid { display: grid; grid-template-columns: repeat(5, 1fr); }
.category-item { padding: 31px 22px 28px; min-height: 190px; border-right: 1px solid var(--line); display: flex; flex-direction: column; position: relative; transition: .2s ease; }
.category-item:first-child { border-left: 1px solid var(--line); }
.category-item:hover { transform: translateY(-5px); }
.tone-0 { background: #e5ecff; }.tone-1 { background: #dff1e9; }.tone-2 { background: #f6e7d5; }.tone-3 { background: #f7e0dc; }.tone-4 { background: #e7e2f3; }
.category-index { color: var(--muted); font-size: 10px; font-weight: 800; }
.category-item strong { margin-top: 28px; font-size: 19px; }
.category-item > span:nth-child(3) { margin-top: 9px; color: var(--ink-soft); font-size: 11px; line-height: 1.65; }
.category-item .el-icon { position: absolute; right: 20px; bottom: 22px; font-size: 18px; }
.project-editorial { display: grid; grid-template-columns: 1.2fr .8fr; grid-template-rows: repeat(2, auto); gap: 22px; }
.project-tile { border: 1px solid var(--line); background: var(--white); overflow: hidden; transition: .25s ease; }
.project-tile:hover { transform: translateY(-5px); box-shadow: var(--shadow); }
.tile-0 { grid-row: 1 / 3; }
.tile-0 .tile-image { aspect-ratio: 1.45 / 1; }
.tile-1, .tile-2, .tile-3 { display: grid; grid-template-columns: 42% 58%; }
.tile-1 { grid-column: 2; grid-row: 1; }.tile-2 { grid-column: 2; grid-row: 2; }.tile-3 { display: none; }
.tile-image { position: relative; overflow: hidden; min-height: 170px; }
.tile-image img { width: 100%; height: 100%; object-fit: cover; transition: transform .5s ease; }
.project-tile:hover img { transform: scale(1.035); }
.stage-tag { position: absolute; left: 15px; top: 15px; padding: 6px 10px; border-radius: 999px; background: rgba(255,253,248,.9); backdrop-filter: blur(8px); font-size: 10px; font-weight: 800; }
.tile-body { padding: 26px; display: flex; flex-direction: column; }
.tile-meta { display: flex; gap: 16px; color: var(--muted); font-size: 10px; }
.tile-body h3 { margin: 16px 0 10px; font-size: 26px; letter-spacing: -.04em; }
.tile-body p { margin: 0; color: var(--muted); font-size: 13px; }
.tile-foot { margin-top: auto; padding-top: 22px; display: flex; align-items: center; justify-content: space-between; font-size: 11px; font-weight: 700; }
.launch-path { padding: 100px 0; background: var(--ink); color: var(--white); }
.path-grid { display: grid; grid-template-columns: .8fr 1.2fr; gap: 90px; }
.path-copy p { color: rgba(255,255,255,.58); max-width: 430px; }
.path-copy .eyebrow { color: var(--mint); }
.path-copy h2 { margin: 16px 0 28px; font-size: clamp(44px, 5.3vw, 72px); }
.path-link { display: inline-flex; align-items: center; gap: 9px; margin-top: 26px; color: var(--yellow); font-size: 13px; font-weight: 800; border-bottom: 1px solid currentColor; padding-bottom: 5px; }
.path-steps { position: relative; display: flex; flex-direction: column; gap: 0; }
.path-line { position: absolute; left: 24px; top: 24px; bottom: 24px; width: 1px; background: rgba(184,232,215,.35); }
.path-step { position: relative; display: grid; grid-template-columns: 50px 1fr; gap: 24px; padding: 0 0 42px; }
.path-step:last-child { padding-bottom: 0; }
.step-number { width: 50px; height: 50px; border: 1px solid rgba(184,232,215,.5); background: var(--ink); border-radius: 50%; display: grid; place-items: center; color: var(--mint); font-size: 11px; font-weight: 800; z-index: 1; }
.path-step h3 { margin: 9px 0 10px; font-size: 23px; }
.path-step p { margin: 0; color: rgba(255,255,255,.55); font-size: 13px; max-width: 480px; }
.competition-list { border-top: 1px solid var(--line); }
.competition-row { display: grid; grid-template-columns: 70px 1fr 170px 30px; align-items: center; gap: 24px; padding: 26px 0; border-bottom: 1px solid var(--line); transition: .2s ease; }
.competition-row:hover { padding-left: 12px; color: var(--blue); }
.competition-no { color: var(--muted); font-size: 11px; font-weight: 800; }
.competition-meta { color: var(--muted); font-size: 10px; }
.competition-main h3 { margin: 7px 0 0; font-size: 23px; letter-spacing: -.03em; }
.competition-date { display: flex; flex-direction: column; }
.competition-date span { color: var(--muted); font-size: 9px; }
.competition-date strong { margin-top: 5px; font-size: 15px; }
.row-arrow { font-size: 20px; }
.stories-section { background: #ebe7dc; }
.story-grid { display: grid; grid-template-columns: 1.25fr .75fr; grid-template-rows: 1fr 1fr; gap: 18px; min-height: 570px; }
.story-card { position: relative; overflow: hidden; min-height: 270px; background: var(--ink); }
.story-card.featured { grid-row: 1 / 3; }
.story-card img { width: 100%; height: 100%; object-fit: cover; transition: transform .55s ease; }
.story-card:hover img { transform: scale(1.035); }
.story-overlay { position: absolute; inset: 0; display: flex; flex-direction: column; justify-content: flex-end; padding: 28px; background: linear-gradient(transparent 15%, rgba(7,22,41,.88)); color: var(--white); }
.story-overlay span { color: var(--mint); font-size: 10px; font-weight: 700; }
.story-overlay h3 { max-width: 500px; margin: 10px 0 0; font-family: var(--font-display); font-size: 30px; line-height: 1.3; letter-spacing: -.04em; }
.story-card:not(.featured) .story-overlay h3 { font-size: 19px; }
.story-overlay p { display: none; margin: 12px 0 0; color: rgba(255,255,255,.62); font-size: 12px; }
.story-card.featured .story-overlay p { display: block; max-width: 460px; }
.closing-section { padding-top: 80px; padding-bottom: 80px; }
.closing-grid { display: grid; grid-template-columns: 1.1fr .9fr; gap: 24px; align-items: stretch; }
.notice-board { padding: 26px; border: 1px solid var(--line); background: var(--white); }
.mini-head { display: flex; justify-content: space-between; padding-bottom: 18px; border-bottom: 1px solid var(--line); font-size: 12px; font-weight: 800; }
.mini-head a { color: var(--muted); font-weight: 500; }
.notice-item { display: grid; grid-template-columns: 85px 1fr 20px; gap: 16px; align-items: center; padding: 20px 0; border-bottom: 1px solid var(--line); }
.notice-item:last-child { border-bottom: 0; padding-bottom: 0; }
.notice-item span { color: var(--muted); font-size: 10px; }
.notice-item strong { font-size: 14px; }
.question-callout { background: var(--coral); padding: 44px; position: relative; overflow: hidden; }
.callout-mark { position: absolute; right: 24px; top: -30px; font-family: var(--font-display); font-size: 220px; color: rgba(255,255,255,.12); line-height: 1; }
.question-callout h2 { margin: 76px 0 20px; color: var(--ink); font-size: 48px; }
.question-callout p { max-width: 400px; color: rgba(13,35,66,.74); font-size: 13px; }
.inverted-cta { display: inline-flex; align-items: center; gap: 9px; margin-top: 20px; padding: 13px 18px; background: var(--ink); color: var(--white); border-radius: 999px; font-size: 12px; font-weight: 800; }
@media (max-width: 1050px) {
  .hero-grid { grid-template-columns: 1fr; }
  .hero-copy { max-width: 760px; }
  .orbit-stage { width: min(680px, 100%); margin: 0 auto; }
  .category-grid { grid-template-columns: repeat(3, 1fr); }
  .category-item:nth-child(4), .category-item:nth-child(5) { border-top: 1px solid var(--line); }
  .project-editorial { grid-template-columns: 1fr; }
  .tile-0 { grid-row: auto; }.tile-1,.tile-2 { grid-column: auto; grid-row: auto; }
  .path-grid { grid-template-columns: 1fr; gap: 60px; }
}
@media (max-width: 760px) {
  .hero { padding-top: 30px; min-height: auto; }
  .hero h1 { font-size: 64px; }
  .hero-stats { gap: 22px; }
  .orbit-stage { min-height: 430px; }
  .orbit-core { width: 130px; height: 130px; }
  .orbit-node { font-size: 10px; }
  .orbit-node img { width: 29px; height: 29px; }
  .category-grid { grid-template-columns: 1fr 1fr; }
  .category-item { min-height: 165px; }
  .category-item:nth-child(3) { border-top: 1px solid var(--line); }
  .project-tile, .tile-1, .tile-2 { display: block; }
  .tile-image { aspect-ratio: 1.5/1; }
  .competition-row { grid-template-columns: 34px 1fr 24px; gap: 14px; }
  .competition-date { display: none; }
  .story-grid { grid-template-columns: 1fr; grid-template-rows: auto; }
  .story-card.featured { grid-row: auto; min-height: 420px; }
  .closing-grid { grid-template-columns: 1fr; }
  .question-callout h2 { font-size: 38px; margin-top: 60px; }
  .notice-item { grid-template-columns: 70px 1fr; }
  .notice-item .el-icon { display: none; }
}
</style>
