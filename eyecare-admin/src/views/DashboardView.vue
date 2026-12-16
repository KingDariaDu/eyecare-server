<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1 class="page-title">数据概览</h1>
        <p class="page-sub">平台整体运营数据，实时来自 /api/v1/stats/overview</p>
      </div>
      <el-button :icon="Refresh" :loading="loading" @click="load">刷新</el-button>
    </div>

    <div class="stat-grid">
      <div v-for="c in cards" :key="c.label" class="stat">
        <span class="stat-dot" :style="{ background: c.color }" />
        <div class="stat-label">{{ c.label }}</div>
        <div class="stat-value">{{ c.value }}</div>
        <div class="stat-foot">{{ c.foot }}</div>
      </div>
    </div>

    <div class="grid-2">
      <div class="card">
        <div class="card-head">
          <span>预约状态分布</span>
          <el-tag size="small" effect="plain">共 {{ stats.appointmentCount || 0 }} 条</el-tag>
        </div>
        <div class="bars">
          <div v-for="s in statusBars" :key="s.label" class="bar-row">
            <span class="bar-label">{{ s.label }}</span>
            <div class="bar-track">
              <div class="bar-fill" :style="{ width: s.percent + '%', background: s.color }" />
            </div>
            <span class="bar-num">{{ s.value }}</span>
          </div>
        </div>
      </div>

      <div class="card">
        <div class="card-head">
          <span>待办提醒</span>
        </div>
        <div class="todo-list">
          <div class="todo" :class="{ warn: stats.pendingCount > 0 }">
            <el-icon><Calendar /></el-icon>
            <div class="todo-body">
              <div class="todo-title">待确认预约 {{ stats.pendingCount || 0 }} 条</div>
              <div class="todo-desc">用户已提交，等待管理员确认时间</div>
            </div>
            <el-button link type="primary" @click="$router.push('/appointments?status=0')">去处理</el-button>
          </div>
          <div class="todo" :class="{ warn: stats.unrepliedMessageCount > 0 }">
            <el-icon><ChatDotRound /></el-icon>
            <div class="todo-body">
              <div class="todo-title">未回复留言 {{ stats.unrepliedMessageCount || 0 }} 条</div>
              <div class="todo-desc">建议 24 小时内回复用户反馈</div>
            </div>
            <el-button link type="primary" @click="$router.push('/messages?status=0')">去回复</el-button>
          </div>
          <div class="todo">
            <el-icon><TrendCharts /></el-icon>
            <div class="todo-body">
              <div class="todo-title">检测记录 {{ stats.resultCount || 0 }} 条</div>
              <div class="todo-desc">涵盖 {{ stats.examCount || 10 }} 个检查项目</div>
            </div>
            <el-button link type="primary" @click="$router.push('/results')">查看</el-button>
          </div>
        </div>
      </div>
    </div>

    <div class="card recent">
      <div class="card-head">
        <span>最近预约</span>
        <el-button link type="primary" @click="$router.push('/appointments')">全部预约</el-button>
      </div>
      <el-table :data="recent" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="#" width="64" />
        <el-table-column prop="username" label="用户" min-width="110" />
        <el-table-column prop="examName" label="检查项目" min-width="150" />
        <el-table-column prop="appointmentTime" label="预约时间" min-width="120" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <span class="tag-status">
              <span class="dot" :style="{ background: statusColor(row.status) }" />
              {{ row.statusText }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" min-width="160" />
      </el-table>
      <div v-if="!loading && recent.length === 0" class="empty-hint">暂无预约数据</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { statsApi, appointmentApi } from '@/api'

const loading = ref(false)
const stats = ref({})
const recent = ref([])

const cards = computed(() => [
  { label: '注册用户', value: stats.value.userCount ?? 0, foot: '含管理员账号', color: '#1e90ff' },
  { label: '预约总量', value: stats.value.appointmentCount ?? 0, foot: '待确认 ' + (stats.value.pendingCount ?? 0) + ' 条', color: '#7c3aed' },
  { label: '检测记录', value: stats.value.resultCount ?? 0, foot: '已完成预约 ' + (stats.value.completedCount ?? 0) + ' 条', color: '#10b981' },
  { label: '问卷回收', value: stats.value.surveyCount ?? 0, foot: '留言 ' + (stats.value.messageCount ?? 0) + ' 条', color: '#f59e0b' }
])

const statusBars = computed(() => {
  const total = stats.value.appointmentCount || 0
  const pct = (v) => (total > 0 ? Math.round(((v || 0) / total) * 1000) / 10 : 0)
  return [
    { label: '待确认', value: stats.value.pendingCount || 0, percent: pct(stats.value.pendingCount), color: '#f59e0b' },
    { label: '已确认', value: stats.value.confirmedCount || 0, percent: pct(stats.value.confirmedCount), color: '#1e90ff' },
    { label: '已完成', value: stats.value.completedCount || 0, percent: pct(stats.value.completedCount), color: '#10b981' },
    { label: '已取消', value: stats.value.cancelledCount || 0, percent: pct(stats.value.cancelledCount), color: '#94a3b8' }
  ]
})

const COLORS = { 0: '#f59e0b', 1: '#1e90ff', 2: '#10b981', 3: '#94a3b8' }
function statusColor(status) {
  return COLORS[status] || '#94a3b8'
}

async function load() {
  loading.value = true
  try {
    const [overview, page] = await Promise.all([
      statsApi.overview(),
      appointmentApi.page({ pageNum: 1, pageSize: 6 })
    ])
    stats.value = overview || {}
    recent.value = page?.records || []
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.grid-2 { display: grid; grid-template-columns: 1.15fr 1fr; gap: 16px; margin-top: 16px; }
@media (max-width: 1100px) { .grid-2 { grid-template-columns: 1fr; } }

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 18px;
  font-size: 14px;
  font-weight: 600;
  border-bottom: 1px solid var(--line);
}

.bars { padding: 20px 18px 22px; }
.bar-row { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.bar-row:last-child { margin-bottom: 0; }
.bar-label { width: 56px; font-size: 13px; color: var(--ink-2); }
.bar-track { flex: 1; height: 10px; overflow: hidden; background: #eef1f6; border-radius: 999px; }
.bar-fill { height: 100%; border-radius: 999px; transition: width .4s ease; }
.bar-num { width: 44px; font-size: 13px; font-weight: 600; text-align: right; }

.todo-list { padding: 8px 18px 16px; }
.todo {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 14px 0;
  border-bottom: 1px dashed var(--line);
}
.todo:last-child { border-bottom: none; }
.todo .el-icon { font-size: 20px; color: #9aa7bd; }
.todo.warn .el-icon { color: #f59e0b; }
.todo-body { flex: 1; }
.todo-title { font-size: 14px; font-weight: 600; }
.todo-desc { margin-top: 3px; font-size: 12px; color: var(--muted); }

.recent { margin-top: 16px; }
</style>
