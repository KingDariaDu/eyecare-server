<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1 class="page-title">用户管理</h1>
        <p class="page-sub">管理员账号不可删除；删除普通用户会级联清理其预约、结果、留言与问卷</p>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索用户名 / 姓名 / 手机号" clearable style="width: 260px" @keyup.enter="reload" @clear="reload" />
        <el-button type="primary" :icon="Search" @click="reload">查询</el-button>
        <div class="spacer" />
        <span class="hint">共 {{ total }} 名用户</span>
      </div>

      <div class="table-wrap">
        <el-table :data="rows" v-loading="loading" style="width: 100%">
          <el-table-column prop="id" label="#" width="70" />
          <el-table-column label="用户" min-width="160">
            <template #default="{ row }">
              <div class="user-cell">
                <span class="avatar">{{ (row.name || row.username || 'U').slice(0, 1) }}</span>
                <div>
                  <div class="uname">{{ row.name || '未填写姓名' }}</div>
                  <div class="account">@{{ row.username }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="gender" label="性别" width="80" align="center" />
          <el-table-column prop="age" label="年龄" width="80" align="center" />
          <el-table-column prop="phone" label="手机号" width="140" />
          <el-table-column prop="email" label="邮箱" min-width="170" show-overflow-tooltip />
          <el-table-column label="角色" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" effect="plain" round>{{ row.roleText || row.role }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="registerTime" label="注册时间" width="170" />
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.role !== 'ADMIN'" link type="danger" @click="remove(row)">删除</el-button>
              <span v-else class="hint">—</span>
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
import { userApi } from '@/api'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '' })

async function load() {
  loading.value = true
  try {
    const params = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.keyword) params.keyword = query.keyword
    const data = await userApi.page(params)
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
    await ElMessageBox.confirm('确认删除用户「' + (row.name || row.username) + '」？其预约、检测结果、留言与问卷将一并删除。', '危险操作', { type: 'warning' })
  } catch (e) {
    return
  }
  await userApi.remove(row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>

<style scoped>
.hint { font-size: 13px; color: var(--muted); }
.user-cell { display: flex; gap: 10px; align-items: center; }
.avatar {
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, #1e90ff, #67c5ff);
  border-radius: 50%;
}
.uname { font-size: 14px; font-weight: 600; }
.account { margin-top: 2px; font-size: 12px; color: var(--muted); }
</style>
