<template>
  <el-container class="main-layout">
    <el-header class="header">
      <div class="logo">健康饮食计划</div>
      <el-menu mode="horizontal" :default-active="$route.path" router>
        <el-menu-item index="/">首页</el-menu-item>
        <el-menu-item index="/profile">健康信息</el-menu-item>
        <el-menu-item index="/recipe">食谱库</el-menu-item>
        <el-menu-item index="/diet-plan">饮食计划</el-menu-item>
        <el-menu-item index="/check-in">饮食打卡</el-menu-item>
        <el-menu-item index="/nutrition">营养分析</el-menu-item>
        <el-menu-item index="/forum">健康论坛</el-menu-item>
        <el-menu-item index="/health-records">健康记录</el-menu-item>
        <el-menu-item v-if="isAdmin" index="/admin">管理后台</el-menu-item>
      </el-menu>
      <el-dropdown class="user-area" trigger="click" @command="onUserCommand">
        <span class="user-trigger">
          <el-avatar :size="36" :src="avatarUrl" class="header-avatar">{{ avatarInitial }}</el-avatar>
          <span class="user-name">{{ displayName }}</span>
          <el-icon class="user-caret"><ArrowDown /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="account">个人中心</el-dropdown-item>
            <el-dropdown-item command="profile">健康信息</el-dropdown-item>
            <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </el-header>
    <el-main class="content">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'

const store = useUserStore()
const router = useRouter()
const user = computed(() => store.user)
const isAdmin = computed(() => store.isAdmin())

const avatarUrl = computed(() => {
  const a = store.userInfo?.avatar
  return a && a.length > 0 ? a : undefined
})

const displayName = computed(() => store.userInfo?.nickname || user.value?.username || '用户')

const avatarInitial = computed(() => {
  const n = displayName.value
  return n.charAt(0).toUpperCase()
})

onMounted(async () => {
  store.loadFromStorage()
  try {
    await store.fetchUserInfo()
  } catch {
    /* 未登录或 token 失效由路由处理 */
  }
})

const onUserCommand = (cmd: string) => {
  if (cmd === 'logout') {
    store.logout()
    router.push('/login')
    return
  }
  if (cmd === 'account') {
    router.push('/account')
    return
  }
  if (cmd === 'profile') {
    router.push('/profile')
  }
}
</script>

<style scoped>
.main-layout { min-height: 100vh; flex-direction: column; }
.header {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #1a5f4a 0%, #2d8f6f 100%);
  color: #fff;
  padding: 0 24px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
.logo { font-size: 1.25rem; font-weight: 700; margin-right: 32px; }
.el-menu { flex: 1; background: transparent; border: none; }
.el-menu-item { color: rgba(255,255,255,0.9) !important; }
.el-menu-item:hover, .el-menu-item.is-active { color: #fff !important; background: rgba(255,255,255,0.15) !important; }
.user-area { display: flex; align-items: center; }
.user-trigger {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  outline: none;
  color: #fff;
}
.user-name {
  font-size: 14px;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.header-avatar {
  flex-shrink: 0;
  border: 2px solid rgba(255, 255, 255, 0.35);
  font-size: 14px;
  font-weight: 600;
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
}
.user-caret {
  font-size: 12px;
  opacity: 0.85;
}
.content { padding: 24px; background: transparent; }
</style>
