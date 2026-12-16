<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1 class="page-title">问卷记录</h1>
        <p class="page-sub">视力健康调查问卷（用眼习惯）回收记录</p>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索用户 / 手机号" clearable style="width: 240px" @keyup.enter="reload" @clear="reload" />
        <el-button type="primary" :icon="Search" @click="reload">查询</el-button>
        <div class="spacer" />
        <span class="hint">共 {{ total }} 份问卷</span>
      </div>

      <div class="table-wrap">
        <el-table :data="rows" v-loading="loading" style="width: 100%">
          <el-table-column prop="id" label="#" width="70" />
          <el-table-column prop="username" label="用户" min-width="120" />
          <el-table-column prop="deviceHours" label="日均用眼时长" width="120">
            <template #default="{ row }">{{ row.deviceHours ?? '—' }} 小时</template>
          </el-table-column>
          <el-table-column label="是否戴镜" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.wearGlasses === 1 ? 'warning' : 'success'" effect="light" round>{{ row.wearGlasses === 1 ? '是' : '否' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="定期检查" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.regularCheck === 1 ? 'success' : 'warning'" effect="light" round>{{ row.regularCheck === 1 ? '是' : '否' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="熬夜用眼" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.lateNight === 1 ? 'danger' : 'success'" effect="light" round>{{ row.lateNight === 1 ? '是' : '否' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="补充说明" min-width="150" show-overflow-tooltip>
            <template #default="{ row }">{{ row.remark || '—' }}</template>
          </el-table-column>
          <el-table-column prop="createTime" label="提交时间" width="170" />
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
import { Search } from '@element-plus/icons-vue'
import { surveyApi } from '@/api'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '' })

async function load() {
  loading.value = true
  try {
    const params = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.keyword) params.keyword = query.keyword
    const data = await surveyApi.page(params)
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

onMounted(load)
</script>

<style scoped>
.hint { font-size: 13px; color: var(--muted); }
</style>
