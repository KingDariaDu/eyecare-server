<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1 class="page-title">检查项目</h1>
        <p class="page-sub">共 {{ rows.length }} 个检查项目，供预约与检测结果录入选择</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增项目</el-button>
    </div>

    <div class="exam-grid" v-loading="loading">
      <div v-for="e in rows" :key="e.id" class="exam-card card">
        <div class="exam-top">
          <span class="exam-id">#{{ e.id }}</span>
          <div class="exam-actions">
            <el-button link type="primary" @click="openEdit(e)">编辑</el-button>
            <el-button link type="danger" @click="remove(e)">删除</el-button>
          </div>
        </div>
        <h3 class="exam-name">{{ e.name }}</h3>
        <p class="exam-desc">{{ e.description || '暂无描述' }}</p>
      </div>
      <el-empty v-if="!loading && rows.length === 0" description="暂无检查项目" />
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑检查项目' : '新增检查项目'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" maxlength="50" show-word-limit placeholder="如：裸眼视力检查" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" maxlength="500" show-word-limit placeholder="检查目的与流程说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { examApi } from '@/api'

const loading = ref(false)
const saving = ref(false)
const rows = ref([])
const dialogVisible = ref(false)
const editing = ref(false)
const formRef = ref()
const form = ref({ id: null, name: '', description: '' })
const rules = {
  name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    rows.value = (await examApi.all()) || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editing.value = false
  form.value = { id: null, name: '', description: '' }
  dialogVisible.value = true
}

function openEdit(e) {
  editing.value = true
  form.value = { id: e.id, name: e.name, description: e.description }
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (editing.value) {
      await examApi.update(form.value.id, { name: form.value.name, description: form.value.description })
      ElMessage.success('已更新')
    } else {
      await examApi.create({ name: form.value.name, description: form.value.description })
      ElMessage.success('已新增')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function remove(e) {
  try {
    await ElMessageBox.confirm('删除检查项目「' + e.name + '」？若已存在关联预约将无法删除。', '危险操作', { type: 'warning' })
  } catch (err) {
    return
  }
  await examApi.remove(e.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>

<style scoped>
.exam-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 16px; }
.exam-card { padding: 16px 18px 18px; }
.exam-top { display: flex; align-items: center; justify-content: space-between; }
.exam-id { font-size: 12px; font-weight: 600; color: var(--brand); letter-spacing: .5px; }
.exam-actions { display: flex; gap: 2px; }
.exam-name { margin: 8px 0 0; font-size: 16px; font-weight: 650; }
.exam-desc { margin: 8px 0 0; font-size: 13px; line-height: 1.7; color: var(--muted); display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden; }
</style>
