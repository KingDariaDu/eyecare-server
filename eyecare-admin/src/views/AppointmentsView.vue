<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1 class="page-title">预约管理</h1>
        <p class="page-sub">确认、完成或取消用户预约；状态流转：待确认 → 已确认 → 已完成</p>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px" @change="reload">
          <el-option label="待确认" :value="0" />
          <el-option label="已确认" :value="1" />
          <el-option label="已完成" :value="2" />
          <el-option label="已取消" :value="3" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索用户 / 手机号" clearable style="width: 240px" @keyup.enter="reload" @clear="reload" />
        <el-button type="primary" :icon="Search" @click="reload">查询</el-button>
        <el-button :icon="Refresh" :loading="loading" @click="reload">刷新</el-button>
        <div class="spacer" />
        <span class="hint">共 {{ total }} 条</span>
      </div>

      <div class="table-wrap">
        <el-table :data="rows" v-loading="loading" style="width: 100%">
          <el-table-column prop="id" label="#" width="70" />
          <el-table-column prop="username" label="用户" min-width="110" />
          <el-table-column prop="examName" label="检查项目" min-width="150" />
          <el-table-column prop="appointmentTime" label="预约日期" width="120" />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <span class="tag-status">
                <span class="dot" :style="{ background: statusColor(row.status) }" />
                {{ row.statusText }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
          <el-table-column prop="createTime" label="提交时间" width="170" />
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.status === 0" link type="primary" @click="act(row, 'confirm', '确认该预约？')">确认</el-button>
              <el-button v-if="row.status === 1" link type="success" @click="act(row, 'complete', '标记该预约已完成？')">完成</el-button>
              <el-button v-if="row.status === 0 || row.status === 1" link type="danger" @click="act(row, 'cancel', '取消该预约？')">取消</el-button>
              <span v-if="row.status === 2" class="done-hint">已归档</span>
              <span v-if="row.status === 3" class="done-hint">已取消</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div class="pager">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="load"
          @size-change="reload"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { appointmentApi } from '@/api'

const route = useRoute()
const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, status: undefined, keyword: '' })

const COLORS = { 0: '#f59e0b', 1: '#1e90ff', 2: '#10b981', 3: '#94a3b8' }
const statusColor = (s) => COLORS[s] || '#94a3b8'

const ACTIONS = {
  confirm: { fn: appointmentApi.confirm, text: '已确认预约' },
  complete: { fn: appointmentApi.complete, text: '已标记完成' },
  cancel: { fn: appointmentApi.cancel, text: '已取消预约' }
}

async function act(row, type, message) {
  try {
    await ElMessageBox.confirm(message, '操作确认', { type: 'warning' })
  } catch (e) {
    return
  }
  await ACTIONS[type].fn(row.id)
  ElMessage.success(ACTIONS[type].text)
  await load()
}

async function load() {
  loading.value = true
  try {
    const params = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.status !== undefined && query.status !== null && query.status !== '') params.status = query.status
    if (query.keyword) params.keyword = query.keyword
    const data = await appointmentApi.page(params)
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function reload() {
  query.pageNum = 1
  load()
}

watch(() => route.query.status, (v) => {
  query.status = v === undefined ? undefined : Number(v)
  reload()
}, { immediate: true })

onMounted(() => {
  if (!route.query.status) load()
})
</script>

<style scoped>
.hint { font-size: 13px; color: var(--muted); }
.done-hint { font-size: 12px; color: var(--muted); }
</style>
