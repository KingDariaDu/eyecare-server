<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1 class="page-title">检测结果</h1>
        <p class="page-sub">结构化视力指标（5 分制），录入后对应预约自动置为已完成</p>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-select v-model="query.examId" placeholder="全部项目" clearable style="width: 200px" @change="load">
          <el-option v-for="e in exams" :key="e.id" :label="e.name" :value="e.id" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索用户 / 手机号" clearable style="width: 240px" @keyup.enter="reload" @clear="reload" />
        <el-button type="primary" :icon="Search" @click="reload">查询</el-button>
        <div class="spacer" />
        <span class="hint">共 {{ total }} 条</span>
      </div>

      <div class="table-wrap">
        <el-table :data="rows" v-loading="loading" style="width: 100%">
          <el-table-column prop="id" label="#" width="70" />
          <el-table-column prop="username" label="用户" min-width="110" />
          <el-table-column prop="examName" label="检查项目" min-width="150" />
          <el-table-column label="左眼" width="100" align="center">
            <template #default="{ row }">
              <span class="eye">{{ row.leftEye ?? '—' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="右眼" width="100" align="center">
            <template #default="{ row }">
              <span class="eye">{{ row.rightEye ?? '—' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="视力等级" width="130" align="center">
            <template #default="{ row }">
              <el-tag :type="levelType(row)" effect="light" round>{{ levelText(row) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
          <el-table-column prop="examTime" label="检查时间" width="170" />
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button link type="danger" @click="remove(row)">删除</el-button>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { resultApi, examApi } from '@/api'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const exams = ref([])
const query = reactive({ pageNum: 1, pageSize: 10, examId: undefined, keyword: '' })

// 5 分制参考：5.0 正常，4.8-4.9 边缘，<4.8 需复查
function levelText(row) {
  const values = [Number(row.leftEye), Number(row.rightEye)].filter((v) => Number.isFinite(v))
  if (values.length === 0) return '未记录'
  const min = Math.min(...values)
  if (min >= 5.0) return '正常'
  if (min >= 4.8) return '临界'
  return '需复查'
}

function levelType(row) {
  const t = levelText(row)
  if (t === '正常') return 'success'
  if (t === '临界') return 'warning'
  if (t === '需复查') return 'danger'
  return 'info'
}

async function load() {
  loading.value = true
  try {
    const params = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.examId) params.examId = query.examId
    if (query.keyword) params.keyword = query.keyword
    const data = await resultApi.page(params)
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

async function remove(row) {
  try {
    await ElMessageBox.confirm('删除该条检测记录？删除后不可恢复。', '危险操作', { type: 'warning' })
  } catch (e) {
    return
  }
  await resultApi.remove(row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(async () => {
  try {
    exams.value = await examApi.all()
  } catch (e) {
    exams.value = []
  }
  await load()
})
</script>

<style scoped>
.hint { font-size: 13px; color: var(--muted); }
.eye { font-size: 17px; font-weight: 650; letter-spacing: .5px; }
</style>
