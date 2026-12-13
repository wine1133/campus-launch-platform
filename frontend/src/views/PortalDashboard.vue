<template>
  <div v-if="data" class="dashboard-page">
    <section class="welcome-band" :class="`role-${auth.role.toLowerCase()}`">
      <div>
        <span class="welcome-label">{{ greeting }}，{{ auth.user?.realName }}</span>
        <h2 class="display">{{ welcomeTitle }}</h2>
        <p>{{ welcomeText }}</p>
      </div>
      <router-link :to="primaryAction.to" class="welcome-action">{{ primaryAction.label }} <el-icon><Right /></el-icon></router-link>
    </section>

    <template v-if="auth.role === 'STUDENT'">
      <section class="metric-grid">
        <div v-for="metric in studentMetrics" :key="metric.label" class="metric-card">
          <span>{{ metric.label }}</span><strong>{{ metric.value }}</strong><small>{{ metric.note }}</small>
        </div>
      </section>
      <section class="dashboard-grid student-grid">
        <div class="work-panel">
          <div class="panel-head"><div><span>接下来要做</span><h3>我的任务</h3></div><router-link to="/portal/tasks">全部任务</router-link></div>
          <div v-if="data.tasks?.length" class="task-list">
            <router-link v-for="task in data.tasks.slice(0,4)" :key="task.id" to="/portal/tasks" class="task-row">
              <span class="task-state" :class="task.status.toLowerCase()"></span>
              <div><strong>{{ task.title }}</strong><span>{{ task.projectTitle }} · 截止 {{ formatDate(task.dueDate) }}</span></div>
              <el-tag size="small" effect="plain">{{ task.submissionStatus ? submissionLabel(task.submissionStatus) : '待提交' }}</el-tag>
            </router-link>
          </div>
          <div v-else class="empty-mini">暂时没有任务。先去项目库申请加入一个团队。</div>
        </div>
        <div class="side-stack">
          <div class="work-panel">
            <div class="panel-head"><div><span>报名进度</span><h3>最近报名</h3></div><router-link to="/portal/registrations">查看</router-link></div>
            <router-link v-for="item in data.registrations?.slice(0,3)" :key="item.id" to="/portal/registrations" class="mini-row">
              <div><strong>{{ item.projectTitle }}</strong><span>{{ item.competitionTitle || '项目常规招募' }}</span></div>
              <el-tag size="small" :type="statusType(item.status)">{{ statusLabel(item.status) }}</el-tag>
            </router-link>
            <div v-if="!data.registrations?.length" class="empty-mini">还没有报名记录。</div>
          </div>
          <div class="quote-card">
            <span>今天的行动提示</span>
            <p>先去问一个真实用户“上次遇到这个问题是什么时候”，再决定要不要加功能。</p>
          </div>
        </div>
      </section>
      <section class="dashboard-grid lower-grid">
        <div class="work-panel">
          <div class="panel-head"><div><span>收藏的项目</span><h3>再回来看一眼</h3></div><router-link to="/portal/favorites">全部收藏</router-link></div>
          <div class="favorite-strip">
            <router-link v-for="item in data.favorites?.slice(0,3)" :key="item.id" :to="`/projects/${item.id}`" class="favorite-card">
              <img :src="item.coverUrl" alt="" /><strong>{{ item.title }}</strong><span>{{ item.categoryName }}</span>
            </router-link>
            <div v-if="!data.favorites?.length" class="empty-mini">还没有收藏项目。</div>
          </div>
        </div>
        <div class="work-panel">
          <div class="panel-head"><div><span>我的提问</span><h3>正在讨论的问题</h3></div><router-link to="/portal/questions">全部问题</router-link></div>
          <router-link v-for="item in data.myQuestions?.slice(0,3)" :key="item.id" :to="`/qa/${item.id}`" class="question-mini">
            <strong>{{ item.title }}</strong><span>{{ item.answerCount }} 个回答 · {{ item.status === 'RESOLVED' ? '已有方案' : '讨论中' }}</span>
          </router-link>
          <div v-if="!data.myQuestions?.length" class="empty-mini">还没有发布过问题。</div>
        </div>
      </section>
    </template>

    <template v-else-if="auth.role === 'TEACHER'">
      <section class="metric-grid">
        <div v-for="metric in teacherMetrics" :key="metric.label" class="metric-card">
          <span>{{ metric.label }}</span><strong>{{ metric.value }}</strong><small>{{ metric.note }}</small>
        </div>
      </section>
      <section class="dashboard-grid teacher-grid">
        <div class="work-panel">
          <div class="panel-head"><div><span>项目进展</span><h3>我辅导的项目</h3></div><router-link to="/portal/teacher-projects">管理项目</router-link></div>
          <div v-for="project in data.projects?.slice(0,4)" :key="project.id" class="project-manage-row">
            <img :src="project.cover_url || project.coverUrl" alt="" />
            <div><strong>{{ project.title }}</strong><span>{{ project.categoryName }} · {{ project.memberCount }} 位成员</span></div>
            <el-tag size="small" :type="project.status === 'APPROVED' ? 'success' : 'warning'">{{ project.status === 'APPROVED' ? '已公开' : '待审核' }}</el-tag>
          </div>
        </div>
        <div class="side-stack">
          <div class="work-panel">
            <div class="panel-head"><div><span>需要处理</span><h3>待审核报名</h3></div><router-link to="/portal/reviews">去审核</router-link></div>
            <div v-for="item in data.registrations?.slice(0,3)" :key="item.id" class="mini-row">
              <div><strong>{{ item.studentName }}</strong><span>{{ item.projectTitle }}</span></div>
              <span class="date-text">{{ formatDate(item.createdAt) }}</span>
            </div>
            <div v-if="!data.registrations?.length" class="empty-mini">没有待审核报名。</div>
          </div>
          <div class="cert-mini">
            <div><span>导师认证</span><strong>{{ certLabel(data.certification?.status) }}</strong></div>
            <router-link to="/portal/certification">查看认证 <el-icon><Right /></el-icon></router-link>
          </div>
        </div>
      </section>
      <section class="dashboard-grid lower-grid">
        <div class="work-panel">
          <div class="panel-head"><div><span>任务管理</span><h3>最近发布的任务</h3></div><router-link to="/portal/tasks">管理任务</router-link></div>
          <div v-for="task in data.tasks?.slice(0,4)" :key="task.id" class="task-row">
            <span class="task-state" :class="task.status.toLowerCase()"></span>
            <div><strong>{{ task.title }}</strong><span>{{ task.projectTitle }} · {{ task.submissionCount }} 份提交</span></div>
            <el-tag size="small" effect="plain">{{ task.status === 'OPEN' ? '进行中' : '已结束' }}</el-tag>
          </div>
        </div>
        <div class="work-panel">
          <div class="panel-head"><div><span>成果审核</span><h3>待处理提交</h3></div><router-link to="/portal/reviews">查看全部</router-link></div>
          <div v-for="item in data.submissions?.slice(0,3)" :key="item.id" class="mini-row">
            <div><strong>{{ item.studentName }} · {{ item.title }}</strong><span>{{ item.projectTitle }}</span></div>
            <span class="date-text">{{ formatDate(item.submittedAt) }}</span>
          </div>
          <div v-if="!data.submissions?.length" class="empty-mini">没有待审核成果。</div>
        </div>
      </section>
    </template>

    <template v-else>
      <section class="metric-grid admin-metrics">
        <div v-for="metric in adminMetrics" :key="metric.label" class="metric-card">
          <span>{{ metric.label }}</span><strong>{{ metric.value }}</strong><small>{{ metric.note }}</small>
        </div>
      </section>
      <section class="chart-grid">
        <div class="chart-panel">
          <div class="panel-head"><div><span>项目分布</span><h3>各创业类别项目数</h3></div></div>
          <div ref="categoryChart" class="chart-box"></div>
        </div>
        <div class="chart-panel">
          <div class="panel-head"><div><span>审核效率</span><h3>报名审核状态</h3></div></div>
          <div ref="registrationChart" class="chart-box"></div>
        </div>
      </section>
      <section class="dashboard-grid admin-lower">
        <div class="work-panel">
          <div class="panel-head"><div><span>趋势</span><h3>项目新增趋势</h3></div></div>
          <div ref="trendChart" class="line-chart"></div>
        </div>
        <div class="side-stack">
          <div class="quick-actions">
            <span>快速管理</span>
            <router-link to="/portal/admin-users">用户与账号 <el-icon><Right /></el-icon></router-link>
            <router-link to="/portal/admin-content/projects">审核创业项目 <el-icon><Right /></el-icon></router-link>
            <router-link to="/portal/admin-content/announcements">发布公告 <el-icon><Right /></el-icon></router-link>
          </div>
          <div class="work-panel">
            <div class="panel-head"><div><span>最新项目</span><h3>等待关注</h3></div></div>
            <div v-for="project in data.recentProjects?.slice(0,3)" :key="project.id" class="mini-row">
              <div><strong>{{ project.title }}</strong><span>{{ project.categoryName }}</span></div>
              <span class="date-text">{{ formatDate(project.createdAt) }}</span>
            </div>
          </div>
        </div>
      </section>
    </template>
  </div>
  <div v-else class="loading-wrap"><el-skeleton :rows="8" animated /></div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const data = ref(null)
const categoryChart = ref(null)
const registrationChart = ref(null)
const trendChart = ref(null)
let charts = []

const greeting = computed(() => {
  const hour = new Date().getHours()
  return hour < 11 ? '早上好' : hour < 14 ? '中午好' : hour < 18 ? '下午好' : '晚上好'
})
const welcomeTitle = computed(() => ({ STUDENT: '今天也把想法\n往前推一点。', TEACHER: '让好项目\n得到更好的陪跑。', ADMIN: '让平台运转得像\n一条清晰的路径。' }[auth.role]))
const welcomeText = computed(() => ({
  STUDENT: '看一看任务、报名和收藏，决定今天最小但最重要的一步。',
  TEACHER: '审核报名、发布任务、回应成果，让团队知道下一步往哪里走。',
  ADMIN: '查看关键数据、处理审核、维护内容，保持平台信息真实可用。'
}[auth.role]))
const primaryAction = computed(() => ({
  STUDENT: { label: '查看我的任务', to: '/portal/tasks' },
  TEACHER: { label: '进入审核中心', to: '/portal/reviews' },
  ADMIN: { label: '管理平台内容', to: '/portal/admin-content/projects' }
}[auth.role]))
const studentMetrics = computed(() => [
  { label: '收藏项目', value: data.value.stats?.favorites || 0, note: '想继续了解的项目' },
  { label: '报名记录', value: data.value.stats?.registrations || 0, note: '包含所有审核状态' },
  { label: '进行中任务', value: data.value.stats?.openTasks || 0, note: '来自已加入项目' },
  { label: '我的提问', value: data.value.stats?.questions || 0, note: '公开讨论中的问题' }
])
const teacherMetrics = computed(() => [
  { label: '辅导项目', value: data.value.stats?.projectCount || 0, note: '我创建与负责的项目' },
  { label: '待审核报名', value: data.value.stats?.pendingRegistrations || 0, note: '需要给出明确反馈' },
  { label: '进行中任务', value: data.value.stats?.openTasks || 0, note: '学生正在执行' },
  { label: '任务总数', value: data.value.stats?.taskCount || 0, note: '历史任务累计' }
])
const adminMetrics = computed(() => [
  { label: '公开项目', value: data.value.stats?.approvedProjects || 0, note: `${data.value.stats?.students || 0} 位活跃学生` },
  { label: '待审核报名', value: data.value.stats?.pendingRegistrations || 0, note: '来自各项目团队' },
  { label: '待审成果', value: data.value.stats?.pendingSubmissions || 0, note: '导师和学生都在等待' },
  { label: '平台问题', value: data.value.stats?.questions || 0, note: `${data.value.stats?.competitions || 0} 场开放赛事` }
])
const statusType = (status) => ({ APPROVED: 'success', PENDING: 'warning', REJECTED: 'danger' }[status] || 'info')
const statusLabel = (status) => ({ APPROVED: '已通过', PENDING: '审核中', REJECTED: '未通过' }[status] || status)
const submissionLabel = (status) => ({ SUBMITTED: '待审核', APPROVED: '已通过', REJECTED: '需修改' }[status] || status)
const certLabel = (status) => ({ APPROVED: '已认证', PENDING: '审核中', REJECTED: '未通过' }[status] || '未提交')
const formatDate = (value) => value ? String(value).slice(0, 10) : ''

const renderCharts = () => {
  charts.forEach(chart => chart.dispose())
  charts = []
  const commonText = { color: '#6e7783', fontFamily: 'Noto Sans SC' }
  if (categoryChart.value) {
    const chart = echarts.init(categoryChart.value)
    chart.setOption({
      tooltip: { trigger: 'axis' }, grid: { left: 16, right: 16, top: 24, bottom: 8, containLabel: true },
      xAxis: { type: 'category', data: data.value.projectCategories.map(i => i.name), axisLine: { show: false }, axisTick: { show: false }, axisLabel: commonText },
      yAxis: { type: 'value', splitLine: { lineStyle: { color: 'rgba(13,35,66,.08)' } }, axisLabel: commonText },
      series: [{ type: 'bar', data: data.value.projectCategories.map(i => i.value), barWidth: 24, itemStyle: { color: '#2757d7', borderRadius: [8,8,0,0] } }]
    })
    charts.push(chart)
  }
  if (registrationChart.value) {
    const chart = echarts.init(registrationChart.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      color: ['#f4c95d', '#2757d7', '#f26b4b'],
      series: [{ type: 'pie', radius: ['48%', '72%'], center: ['50%','54%'], label: { color: '#0d2342', formatter: '{b}\n{c}' }, data: data.value.registrationStatuses }]
    })
    charts.push(chart)
  }
  if (trendChart.value) {
    const chart = echarts.init(trendChart.value)
    chart.setOption({
      tooltip: { trigger: 'axis' }, grid: { left: 8, right: 14, top: 20, bottom: 8, containLabel: true },
      xAxis: { type: 'category', boundaryGap: false, data: data.value.projectMonthly.map(i => i.name), axisLine: { show: false }, axisTick: { show: false }, axisLabel: commonText },
      yAxis: { type: 'value', splitLine: { lineStyle: { color: 'rgba(13,35,66,.08)' } }, axisLabel: commonText },
      series: [{ type: 'line', data: data.value.projectMonthly.map(i => i.value), smooth: true, symbolSize: 7, lineStyle: { width: 3, color: '#f26b4b' }, itemStyle: { color: '#f26b4b' }, areaStyle: { color: 'rgba(242,107,75,.1)' } }]
    })
    charts.push(chart)
  }
}
const onResize = () => charts.forEach(chart => chart.resize())
onMounted(async () => {
  const endpoint = auth.role === 'STUDENT' ? '/api/student/dashboard' : auth.role === 'TEACHER' ? '/api/teacher/dashboard' : '/api/admin/dashboard'
  data.value = await http.get(endpoint)
  if (auth.role === 'ADMIN') { await nextTick(); renderCharts(); window.addEventListener('resize', onResize) }
})
onBeforeUnmount(() => {
  charts.forEach(chart => chart.dispose())
  window.removeEventListener('resize', onResize)
})
</script>

<style scoped>
.dashboard-page { display: flex; flex-direction: column; gap: 24px; }
.welcome-band { min-height: 230px; padding: 34px 38px; display: flex; align-items: flex-end; justify-content: space-between; gap: 35px; background: var(--paper-strong); position: relative; overflow: hidden; }
.welcome-band::after { content: ''; position: absolute; width: 320px; height: 320px; border-radius: 50%; border: 1px solid rgba(13,35,66,.12); right: -120px; top: -170px; box-shadow: 0 0 0 55px rgba(13,35,66,.022),0 0 0 110px rgba(13,35,66,.018); }
.welcome-band.role-teacher { background: #dce8ff; }.welcome-band.role-admin { background: var(--ink); color: var(--white); }
.welcome-band > div { position: relative; z-index: 1; }
.welcome-label { font-size: 10px; font-weight: 800; color: var(--blue); }
.role-admin .welcome-label { color: var(--mint); }
.welcome-band h2 { margin: 12px 0 14px; font-size: 42px; white-space: pre-line; }
.welcome-band p { max-width: 540px; margin: 0; color: var(--muted); font-size: 12px; }
.role-admin p { color: rgba(255,255,255,.55); }
.welcome-action { position: relative; z-index: 1; display: flex; align-items: center; gap: 9px; padding: 13px 18px; border-radius: 999px; background: var(--ink); color: var(--white); font-size: 11px; font-weight: 800; white-space: nowrap; }
.role-admin .welcome-action { background: var(--mint); color: var(--ink); }
.metric-grid { display: grid; grid-template-columns: repeat(4,1fr); gap: 14px; }
.metric-card { padding: 21px 22px; background: var(--white); border: 1px solid var(--line); display: flex; flex-direction: column; }
.metric-card > span { color: var(--muted); font-size: 10px; font-weight: 700; }
.metric-card strong { margin-top: 8px; font-family: var(--font-display); font-size: 38px; line-height: 1; }
.metric-card small { margin-top: 10px; color: var(--muted); font-size: 9px; }
.dashboard-grid { display: grid; grid-template-columns: minmax(0,1.45fr) minmax(280px,.75fr); gap: 18px; }
.lower-grid { grid-template-columns: 1fr 1fr; }
.work-panel, .chart-panel { padding: 24px; background: var(--white); border: 1px solid var(--line); }
.panel-head { display: flex; justify-content: space-between; align-items: flex-end; padding-bottom: 17px; border-bottom: 1px solid var(--line); }
.panel-head > div { display: flex; flex-direction: column; }
.panel-head span { color: var(--muted); font-size: 9px; }
.panel-head h3 { margin: 5px 0 0; font-size: 18px; letter-spacing: -.03em; }
.panel-head a { color: var(--blue); font-size: 10px; font-weight: 700; }
.task-list { display: flex; flex-direction: column; }
.task-row { display: flex; align-items: center; gap: 12px; padding: 17px 0; border-bottom: 1px solid var(--line); }
.task-row:last-child { border-bottom: 0; }
.task-state { width: 8px; height: 8px; border-radius: 50%; background: var(--coral); flex-shrink: 0; }
.task-state.closed { background: var(--muted); }
.task-row > div { flex: 1; display: flex; flex-direction: column; min-width: 0; }
.task-row strong { font-size: 12px; }
.task-row span { margin-top: 4px; color: var(--muted); font-size: 9px; }
.side-stack { display: flex; flex-direction: column; gap: 18px; }
.mini-row { display: flex; align-items: center; justify-content: space-between; gap: 14px; padding: 15px 0; border-bottom: 1px solid var(--line); }
.mini-row:last-child { border-bottom: 0; }
.mini-row > div { display: flex; flex-direction: column; min-width: 0; }
.mini-row strong { font-size: 11px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.mini-row span { margin-top: 4px; color: var(--muted); font-size: 9px; }
.date-text { flex-shrink: 0; color: var(--muted); font-size: 9px; }
.quote-card { padding: 23px; background: var(--yellow); }
.quote-card span { font-size: 9px; font-weight: 800; }
.quote-card p { margin: 12px 0 0; font-family: var(--font-display); font-size: 19px; line-height: 1.6; }
.empty-mini { padding: 30px 0 12px; color: var(--muted); font-size: 11px; text-align: center; }
.favorite-strip { display: grid; grid-template-columns: repeat(3,1fr); gap: 12px; padding-top: 18px; }
.favorite-card { display: flex; flex-direction: column; }
.favorite-card img { width: 100%; aspect-ratio: 1.35/1; object-fit: cover; }
.favorite-card strong { margin-top: 10px; font-size: 12px; }
.favorite-card span { margin-top: 4px; color: var(--muted); font-size: 9px; }
.question-mini { display: flex; flex-direction: column; padding: 15px 0; border-bottom: 1px solid var(--line); }
.question-mini strong { font-size: 12px; }
.question-mini span { margin-top: 5px; color: var(--muted); font-size: 9px; }
.project-manage-row { display: flex; align-items: center; gap: 12px; padding: 14px 0; border-bottom: 1px solid var(--line); }
.project-manage-row img { width: 50px; height: 50px; object-fit: cover; }
.project-manage-row div { flex: 1; display: flex; flex-direction: column; }
.project-manage-row strong { font-size: 12px; }
.project-manage-row span { margin-top: 4px; color: var(--muted); font-size: 9px; }
.cert-mini { padding: 22px; background: var(--mint); display: flex; flex-direction: column; gap: 18px; }
.cert-mini > div { display: flex; justify-content: space-between; align-items: center; }
.cert-mini span { font-size: 9px; }
.cert-mini strong { font-size: 15px; }
.cert-mini a { display: flex; justify-content: space-between; font-size: 11px; font-weight: 800; }
.chart-grid { display: grid; grid-template-columns: 1.2fr .8fr; gap: 18px; }
.chart-box { height: 290px; padding-top: 10px; }
.line-chart { height: 260px; padding-top: 10px; }
.quick-actions { padding: 22px; background: var(--blue); color: var(--white); display: flex; flex-direction: column; gap: 12px; }
.quick-actions > span { color: rgba(255,255,255,.58); font-size: 9px; font-weight: 700; }
.quick-actions a { display: flex; justify-content: space-between; padding: 11px 0; border-bottom: 1px solid rgba(255,255,255,.18); font-size: 12px; font-weight: 700; }
@media (max-width: 1100px) {
  .metric-grid { grid-template-columns: 1fr 1fr; }
  .dashboard-grid, .chart-grid { grid-template-columns: 1fr; }
}
@media (max-width: 700px) {
  .welcome-band { padding: 26px; align-items: flex-start; flex-direction: column; }
  .welcome-band h2 { font-size: 34px; }
  .metric-grid { grid-template-columns: 1fr 1fr; }
  .lower-grid { grid-template-columns: 1fr; }
  .favorite-strip { grid-template-columns: 1fr 1fr; }
  .chart-box { height: 240px; }
}
</style>
