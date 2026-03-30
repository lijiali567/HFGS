<template>
  <div class="login-page">
    <div class="login-card">
      <h1>个人健康饮食计划系统</h1>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" :rules="loginRules" @submit.prevent="onLogin">
            <el-form-item prop="username">
              <el-input v-model="loginForm.username" placeholder="用户名" size="large" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="loginForm.password" type="password" placeholder="密码" size="large" show-password @keyup.enter="onLogin" />
            </el-form-item>
            <el-form-item>
              <el-checkbox v-model="rememberPassword">记住密码</el-checkbox>
              <el-link type="primary" style="float:right" @click="showForgot=true">忘记密码</el-link>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" size="large" :loading="loading" style="width:100%" @click="onLogin">登录</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="注册" name="register">
          <el-form :model="regForm" :rules="regRules" @submit.prevent="onRegister">
            <el-form-item prop="username">
              <el-input v-model="regForm.username" placeholder="用户名（至少3位）" size="large" />
            </el-form-item>
            <el-form-item prop="email">
              <el-input v-model="regForm.email" placeholder="邮箱（可选）" size="large" />
            </el-form-item>
            <el-form-item prop="phone">
              <el-input v-model="regForm.phone" placeholder="手机号（可选）" size="large" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="regForm.password" type="password" placeholder="密码（至少6位）" size="large" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" size="large" :loading="loading" style="width:100%" @click="onRegister">注册</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
      <el-alert v-if="error" type="error" :title="error" show-icon closable @close="error=''" />

      <el-dialog v-model="showForgot" title="忘记密码" width="400px">
        <el-form :model="forgotForm" label-width="80px">
          <el-form-item label="邮箱/手机">
            <el-input v-model="forgotForm.account" placeholder="请输入注册的邮箱或手机号" />
          </el-form-item>
          <el-form-item label="验证码">
            <el-input v-model="forgotForm.verifyCode" placeholder="验证码（演示可填任意）" />
          </el-form-item>
          <el-form-item label="新密码">
            <el-input v-model="forgotForm.newPassword" type="password" placeholder="至少6位" show-password />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showForgot=false">取消</el-button>
          <el-button type="primary" @click="onForgot">重置</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { login as apiLogin, register as apiRegister, forgotPassword } from '@/api/auth'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

const afterAuthPath = () => {
  const r = route.query.redirect
  if (typeof r === 'string' && r.startsWith('/') && !r.startsWith('//')) return r
  return '/'
}
const activeTab = ref('login')
const loading = ref(false)
const error = ref('')
const rememberPassword = ref(false)
const showForgot = ref(false)

const loginForm = reactive({ username: '', password: '' })
const loginRules = {
  username: [{ required: true, message: '请输入用户名' }],
  password: [{ required: true, message: '请输入密码' }]
}

const regForm = reactive({ username: '', email: '', phone: '', password: '' })
const regRules = {
  username: [{ required: true, message: '请输入用户名' }, { min: 3, message: '至少3位' }],
  password: [{ required: true, message: '请输入密码' }, { min: 6, message: '至少6位' }]
}

const forgotForm = reactive({ account: '', verifyCode: '', newPassword: '' })

onMounted(() => {
  const saved = localStorage.getItem('rememberLogin')
  if (saved) {
    try {
      const { username, password } = JSON.parse(saved)
      loginForm.username = username || ''
      loginForm.password = password || ''
      rememberPassword.value = true
    } catch {}
  }
})

const onLogin = async () => {
  if (!loginForm.username || !loginForm.password) return
  loading.value = true
  error.value = ''
  try {
    await store.login(loginForm.username, loginForm.password)
    if (rememberPassword.value) {
      localStorage.setItem('rememberLogin', JSON.stringify({ username: loginForm.username, password: loginForm.password }))
    } else {
      localStorage.removeItem('rememberLogin')
    }
    ElMessage.success('登录成功')
    router.push(afterAuthPath())
  } catch (e: unknown) {
    error.value = (e as Error).message
  } finally {
    loading.value = false
  }
}

const onRegister = async () => {
  if (!regForm.username || !regForm.password) return
  loading.value = true
  error.value = ''
  try {
    await store.register(regForm.username, regForm.password, regForm.email || undefined, regForm.phone || undefined)
    ElMessage.success('注册成功')
    router.push(afterAuthPath())
  } catch (e: unknown) {
    error.value = (e as Error).message
  } finally {
    loading.value = false
  }
}

const onForgot = async () => {
  if (!forgotForm.account || !forgotForm.newPassword || forgotForm.newPassword.length < 6) {
    ElMessage.warning('请填写完整且密码至少6位')
    return
  }
  try {
    await forgotPassword({ ...forgotForm, verifyCode: forgotForm.verifyCode || 'demo' })
    ElMessage.success('密码已重置，请登录')
    showForgot.value = false
  } catch (e: unknown) {
    ElMessage.error((e as Error).message)
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0f3d32 0%, #1a5f4a 50%, #2d8f6f 100%);
}
.login-card {
  width: 400px;
  padding: 32px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.2);
}
.login-card h1 { font-size: 1.25rem; margin-bottom: 24px; text-align: center; color: #1a5f4a; }
.el-alert { margin-top: 16px; }
</style>
