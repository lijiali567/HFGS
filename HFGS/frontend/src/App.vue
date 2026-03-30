<template>
  <router-view />
</template>

<script setup lang="ts">
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body {
  font-family: 'Segoe UI', 'Microsoft YaHei', sans-serif;
  /* “健康”主题：多层淡色窗体背景（非纯白） */
  background:
    radial-gradient(circle at 10% 10%, rgba(233, 255, 242, 0.95) 0%, rgba(233, 255, 242, 0) 42%),
    radial-gradient(circle at 85% 15%, rgba(239, 247, 255, 0.95) 0%, rgba(239, 247, 255, 0) 45%),
    radial-gradient(circle at 30% 90%, rgba(255, 242, 236, 0.92) 0%, rgba(255, 242, 236, 0) 50%),
    linear-gradient(135deg, #f3fff7 0%, #f7fbff 45%, #fff6f0 100%);
}
#app { min-height: 100vh; }

/* 统一面板淡色风格，避免各模块底部仍是纯白 */
#app .el-card {
  /* 不强制覆盖背景，避免破坏 Home 页的彩色 KPI 卡片 */
  border: 1px solid rgba(46, 125, 92, 0.10);
  backdrop-filter: blur(6px);
}
</style>
