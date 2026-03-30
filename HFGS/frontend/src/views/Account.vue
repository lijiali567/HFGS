<template>
  <div class="account">
    <el-card class="account-card" shadow="hover">
      <template #header>
        <span class="panel-title">个人中心</span>
      </template>
      <div class="account-body">
        <div class="avatar-block">
          <el-avatar :size="100" :src="avatarSrc" class="main-avatar">
            {{ displayInitial }}
          </el-avatar>
          <el-upload
            class="avatar-uploader"
            :show-file-list="false"
            accept="image/jpeg,image/png,image/gif,image/webp"
            :http-request="handleUpload"
            :before-upload="beforeUpload"
          >
            <el-button type="primary" plain>上传头像</el-button>
          </el-upload>
          <p class="hint">支持 JPG、PNG、GIF、WebP，不超过 2MB</p>
        </div>
        <el-descriptions :column="1" border class="descriptions">
          <el-descriptions-item label="用户名">{{ userInfo?.username ?? '—' }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ userInfo?.nickname || '—' }}</el-descriptions-item>
          <el-descriptions-item label="角色">{{ roleLabel }}</el-descriptions-item>
        </el-descriptions>
        <div class="actions">
          <el-button type="primary" @click="$router.push('/profile')">编辑健康信息与档案</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { uploadAvatar } from '@/api/user'
import { ElMessage } from 'element-plus'
import type { UploadRequestOptions } from 'element-plus'

const store = useUserStore()

const userInfo = computed(() => store.userInfo)
const avatarSrc = computed(() => {
  const a = userInfo.value?.avatar
  return a && a.length > 0 ? a : undefined
})
const displayInitial = computed(() => {
  const n = userInfo.value?.nickname || userInfo.value?.username || '?'
  return n.charAt(0).toUpperCase()
})
const roleLabel = computed(() => (userInfo.value?.role === 'ADMIN' ? '管理员' : '用户'))

const beforeUpload = (rawFile: File) => {
  const okType = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'].includes(rawFile.type)
  if (!okType) {
    ElMessage.error('请选择 JPG、PNG、GIF 或 WebP 图片')
    return false
  }
  const max = 2 * 1024 * 1024
  if (rawFile.size > max) {
    ElMessage.error('图片需小于 2MB')
    return false
  }
  return true
}

const handleUpload = async (options: UploadRequestOptions) => {
  try {
    await uploadAvatar(options.file as File)
    await store.fetchUserInfo()
    ElMessage.success('头像已更新')
  } catch (e: unknown) {
    ElMessage.error((e as Error).message || '上传失败')
  }
}

onMounted(async () => {
  try {
    await store.fetchUserInfo()
  } catch {
    /* 路由守卫已保证登录态 */
  }
})
</script>

<style scoped>
.account {
  max-width: 560px;
  margin: 0 auto;
  padding-bottom: 24px;
}

.account-card {
  border-radius: 10px;
}

.account-card :deep(.el-card__header) {
  padding: 14px 20px;
  border-bottom: 1px solid var(--el-border-color-lighter);
  background: linear-gradient(135deg, #f7fffb 0%, #eef8f4 100%);
}

.panel-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a5f4a;
}

.account-body {
  padding: 8px 4px 4px;
}

.avatar-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
  margin-bottom: 28px;
}

.main-avatar {
  border: 3px solid rgba(26, 95, 74, 0.2);
  font-size: 36px;
  font-weight: 600;
  background: linear-gradient(145deg, #2d8f6f 0%, #1a5f4a 100%);
  color: #fff;
}

.hint {
  margin: 0;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.descriptions {
  margin-bottom: 20px;
}

.actions {
  display: flex;
  justify-content: center;
}
</style>
