<template>
  <div class="login">
    <div class="login-side">
      <div class="side-inner">
        <div class="mark">EY</div>
        <h1>青少年视力健康<br />管理平台</h1>
        <p class="side-desc">预约、检测、档案、问卷与反馈，一套后台全流程管理。</p>
        <ul class="side-list">
          <li><el-icon><CircleCheck /></el-icon>10 项专业检查项目数字化记录</li>
          <li><el-icon><CircleCheck /></el-icon>预约状态机 + 检测结果自动归档</li>
          <li><el-icon><CircleCheck /></el-icon>RBAC 权限、JWT 鉴权与操作日志</li>
        </ul>
      </div>
      <div class="side-glow" />
    </div>

    <div class="login-main">
      <div class="form-card card">
        <h2>管理员登录</h2>
        <p class="tip">请使用管理员账号登录后台</p>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" @keyup.enter="submit">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-button class="submit" type="primary" :loading="loading" @click="submit">登 录</el-button>
        </el-form>
        <div class="foot">默认管理员：admin / 123456（首次登录后请修改）</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { authApi } from '@/api'
import { setAuth } from '@/stores/auth'

const router = useRouter()
const route = useRoute()

const formRef = ref()
const loading = ref(false)
const form = ref({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = await authApi.login({ username: form.value.username.trim(), password: form.value.password })
    if (data.user.role !== 'ADMIN') {
      ElMessage.warning('该账号不是管理员，无法进入后台')
      return
    }
    setAuth(data.token, data.user)
    ElMessage.success('欢迎回来，' + (data.user.name || data.user.username))
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/dashboard'
    router.replace(redirect)
  } catch (e) {
    // 错误信息已由请求层统一提示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login { display: flex; min-height: 100vh; }

.login-side {
  position: relative;
  display: flex;
  align-items: center;
  width: 46%;
  min-width: 420px;
  padding: 64px;
  overflow: hidden;
  color: #fff;
  background: linear-gradient(150deg, #0b2545 0%, #103b6e 45%, #1e90ff 130%);
}
.side-inner { position: relative; z-index: 2; }
.mark {
  display: grid;
  place-items: center;
  width: 46px;
  height: 46px;
  margin-bottom: 28px;
  font-weight: 800;
  color: #06224a;
  background: linear-gradient(135deg, #9ed2ff, #1e90ff);
  border-radius: 13px;
}
.login-side h1 { margin: 0; font-size: 34px; line-height: 1.35; letter-spacing: .5px; }
.side-desc { margin: 18px 0 32px; max-width: 380px; font-size: 14px; line-height: 1.8; color: #bcd6f5; }
.side-list { padding: 0; margin: 0; list-style: none; }
.side-list li { display: flex; align-items: center; gap: 10px; margin-bottom: 14px; font-size: 14px; color: #d9e8fb; }
.side-list .el-icon { color: #64b5ff; }
.side-glow {
  position: absolute;
  right: -140px;
  bottom: -160px;
  width: 460px;
  height: 460px;
  background: radial-gradient(circle, rgba(120, 200, 255, .45), transparent 62%);
}

.login-main { display: grid; flex: 1; place-items: center; padding: 40px; background: var(--bg); }
.form-card { width: 100%; max-width: 400px; padding: 36px 34px 28px; }
.form-card h2 { margin: 0; font-size: 24px; }
.tip { margin: 8px 0 26px; font-size: 13px; color: var(--muted); }
.submit { width: 100%; height: 44px; margin-top: 6px; font-size: 15px; letter-spacing: 4px; }
.foot { margin-top: 22px; font-size: 12px; color: var(--muted); text-align: center; }
</style>
