<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1 class="page-title">留言反馈</h1>
        <p class="page-sub">回复用户留言，回复后状态自动置为「已回复」</p>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-select v-model="query.status" placeholder="全部" clearable style="width: 140px" @change="reload">
          <el-option label="待回复" :value="0" />
          <el-option label="已回复" :value="1" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索留言内容" clearable style="width: 240px" @keyup.enter="reload" @clear="reload" />
        <el-button type="primary" :icon="Search" @click="reload">查询</el-button>
        <div class="spacer" />
        <span class="hint">共 {{ total }} 条</span>
      </div>

      <div class="table-wrap">
        <el-table :data="rows" v-loading="loading" style="width: 100%">
          <el-table-column prop="id" label="#" width="70" />
          <el-table-column prop="username" label="用户" width="110" />
          <el-table-column prop="content" label="留言内容" min-width="220" show-overflow-tooltip />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'warning'" effect="light" round>{{ row.statusText }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="reply" label="管理员回复" min-width="220" show-overflow-tooltip>
            <template #default="{ row }">{{ row.reply || '—' }}</template>
          </el-table-column>
          <el-table-column prop="createTime" label="留言时间" width="170" />
          <el-table-column label="操作" width="130" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openReply(row)">{{ row.status === 1 ? '修改回复' : '回复' }}</el-button>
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

    <el-dialog v-model="replyVisible" title="回复留言" width="520px">
      <div class="origin">
        <div class="origin-head">{{ current?.username }} · {{ current?.createTime }}</div>
        <div class="origin-body">{{ current?.content }}</div>
      </div>
      <el-input v-model="replyText" type="textarea" :rows="4" maxlength="500" show-word-limit placeholder="请输入回复内容" />
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="replyLoading" @click="submitReply">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { messageApi } from '@/api'

const route = useRoute()
const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, status: undefined, keyword: '' })

const replyVisible = ref(false)
const replyLoading = ref(false)
const replyText = ref('')
const current = ref(null)

async function load() {
  loading.value = true
  try {
    const params = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.status !== undefined && query.status !== null && query.status !== '') params.status = query.status
    if (query.keyword) params.keyword = query.keyword
    const data = await messageApi.page(params)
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

function openReply(row) {
  current.value = row
  replyText.value = row.reply || ''
  replyVisible.value = true
}

async function submitReply() {
  if (!replyText.value.trim()) {
    ElMessage.warning('回复内容不能为空')
    return
  }
  replyLoading.value = true
  try {
    await messageApi.reply(current.value.id, replyText.value.trim())
    ElMessage.success('回复成功')
    replyVisible.value = false
    await load()
  } finally {
    replyLoading.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm('删除这条留言？', '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  await messageApi.remove(row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(() => {
  if (route.query.status !== undefined) query.status = Number(route.query.status)
  load()
})
</script>

<style scoped>
.hint { font-size: 13px; color: var(--muted); }
.origin { margin-bottom: 14px; padding: 12px 14px; background: #f5f7fb; border-radius: 10px; }
.origin-head { margin-bottom: 6px; font-size: 12px; color: var(--muted); }
.origin-body { font-size: 14px; line-height: 1.7; }
</style>
