<template>
  <div class="layout">
    <aside class="aside">
      <div class="brand">
        <div class="brand-logo">EY</div>
        <div class="brand-text">
          <div class="brand-title">视力健康管理平台</div>
          <div class="brand-sub">EyeCare Admin Console</div>
        </div>
      </div>

      <el-menu :default-active="active" router class="menu" background-color="transparent" text-color="#c7d0e0" active-text-color="#ffffff">
        <el-menu-item index="/dashboard"><el-icon><DataLine /></el-icon><span>数据概览</span></el-menu-item>
        <el-menu-item index="/appointments"><el-icon><Calendar /></el-icon><span>预约管理</span></el-menu-item>
        <el-menu-item index="/results"><el-icon><TrendCharts /></el-icon><span>检测结果</span></el-menu-item>
        <el-menu-item index="/users"><el-icon><User /></el-icon><span>用户管理</span></el-menu-item>
        <el-menu-item index="/messages"><el-icon><ChatDotRound /></el-icon><span>留言反馈</span></el-menu-item>
        <el-menu-item index="/surveys"><el-icon><Document /></el-icon><span>问卷记录</span></el-menu-item>
        <el-menu-item index="/exams"><el-icon><FirstAidKit /></el-icon><span>检查项目</span></el-menu-item>
      </el-menu>

      <div class="aside-foot">
        <div>Eyecare Server v2.0</div>
        <div>Spring Boot 3.4 · Vue 3</div>
      </div>
    </aside>

    <div class="main">
      <header class="header">
        <div class="crumb">
          <span class="crumb-root">管理中心</span>
          <el-icon class="sep"><ArrowRight /></el-icon>
          <span class="crumb-cur">{{ route.meta.title || '数据概览' }}</span>
        </div>
        <div class="header-right">
          <el-tag v-if="auth.user" type="success" effect="plain" round>管理员</el-tag>
          <el-dropdown trigger="click" @command="onCommand">
            <span class="user-chip">
              <span class="avatar">{{ (auth.user?.name || auth.user?.username || 'A').slice(0, 1) }}</span>
              <span class="uname">{{ auth.user?.name || auth.user?.username || '未登录' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="password"><el-icon><Lock /></el-icon>修改密码</el-dropdown-item>
                <el-dropdown-item command="logout" divided><el-icon><SwitchButton /></el-icon>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <section class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </section>
    </div>

    <el-dialog v-model="pwdVisible" title="修改密码" width="420px">
      <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="92px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="6-32 位" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirm">
          <el-input v-model="pwdForm.confirm" type="password" show-password placeholder="再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" :loading="pwdLoading" @click="submitPassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { auth, clearAuth } from '@/stores/auth'
import { authApi } from '@/api'

const route = useRoute()
const router = useRouter()
const active = computed(() => route.path)

const pwdVisible = ref(false)
const pwdLoading = ref(false)
const pwdFormRef = ref()
const pwdForm = ref({ oldPassword: '', newPassword: '', confirm: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '长度需为 6-32 位', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (_r, value, cb) => (value === pwdForm.value.newPassword ? cb() : cb(new Error('两次输入的密码不一致'))),
      trigger: 'blur'
    }
  ]
}

async function onCommand(cmd) {
  if (cmd === 'password') {
    pwdForm.value = { oldPassword: '', newPassword: '', confirm: '' }
    pwdVisible.value = true
    return
  }
  if (cmd === 'logout') {
    try {
      await ElMessageBox.confirm('确认退出登录？', '提示', { type: 'warning' })
    } catch (e) {
      return
    }
    try {
      await authApi.logout()
    } catch (e) {
      /* 忽略：本地登录态仍要清理 */
    }
    clearAuth()
    ElMessage.success('已退出登录')
    router.replace('/login')
  }
}

async function submitPassword() {
  await pwdFormRef.value.validate()
  pwdLoading.value = true
  try {
    await authApi.changePassword({ oldPassword: pwdForm.value.oldPassword, newPassword: pwdForm.value.newPassword })
    ElMessage.success('密码已更新，请重新登录')
    pwdVisible.value = false
    clearAuth()
    router.replace('/login')
  } finally {
    pwdLoading.value = false
  }
}
</script>

<style scoped>
.layout { display: flex; min-height: 100vh; }

.aside {
  position: sticky;
  top: 0;
  display: flex;
  flex-direction: column;
  width: 232px;
  height: 100vh;
  background: linear-gradient(180deg, #0f172a 0%, #111d33 60%, #0d1626 100%);
  color: #fff;
}

.brand { display: flex; gap: 12px; align-items: center; padding: 20px 18px 16px; }
.brand-logo {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  font-weight: 800;
  letter-spacing: .5px;
  color: #06224a;
  background: linear-gradient(135deg, #7ec4ff, #1e90ff);
  border-radius: 11px;
}
.brand-title { font-size: 14px; font-weight: 600; }
.brand-sub { margin-top: 3px; font-size: 10px; letter-spacing: .8px; color: #7d8ca6; text-transform: uppercase; }

.menu { flex: 1; padding: 6px 10px; border-right: none; }
.menu :deep(.el-menu-item) {
  height: 42px;
  margin-bottom: 4px;
  font-size: 14px;
  border-radius: 10px;
}
.menu :deep(.el-menu-item:hover) { background: rgba(255, 255, 255, .07) !important; }
.menu :deep(.el-menu-item.is-active) {
  font-weight: 600;
  background: linear-gradient(90deg, rgba(30, 144, 255, .95), rgba(30, 144, 255, .6)) !important;
  box-shadow: 0 8px 18px -10px rgba(30, 144, 255, .9);
}

.aside-foot { padding: 16px 18px 22px; font-size: 11px; line-height: 1.8; color: #64748b; }

.main { display: flex; flex: 1; flex-direction: column; min-width: 0; }

.header {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 62px;
  padding: 0 24px;
  background: rgba(255, 255, 255, .88);
  border-bottom: 1px solid var(--line);
  backdrop-filter: blur(10px);
}
.crumb { display: flex; align-items: center; gap: 8px; font-size: 13px; }
.crumb-root { color: var(--muted); }
.crumb-cur { font-weight: 600; }
.sep { color: #c0c6d4; }

.header-right { display: flex; align-items: center; gap: 14px; }
.user-chip { display: flex; align-items: center; gap: 8px; font-size: 13px; color: var(--ink-2); cursor: pointer; outline: none; }
.avatar {
  display: grid;
  place-items: center;
  width: 30px;
  height: 30px;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, #1e90ff, #4facfe);
  border-radius: 50%;
}
.uname { max-width: 120px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

.content { flex: 1; min-width: 0; }
.fade-enter-active, .fade-leave-active { transition: opacity .16s ease, transform .16s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; transform: translateY(6px); }
</style>
