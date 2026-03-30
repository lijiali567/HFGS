<template>
  <div class="recipe-page">
    <input
      ref="uploadInput"
      type="file"
      accept="image/*"
      class="hidden-file"
      @change="onPickRecipeImage"
    />
    <el-card>
      <template #header>
        <span>食谱库</span>
      </template>
      <el-form inline>
        <el-form-item>
          <el-input v-model="keyword" placeholder="搜索食谱/食材" style="width:200px" clearable @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="餐段">
          <el-select v-model="mealType" placeholder="全部" clearable style="width:100px">
            <el-option label="早餐" value="早餐" /><el-option label="午餐" value="午餐" />
            <el-option label="晚餐" value="晚餐" /><el-option label="加餐" value="加餐" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="dietType" placeholder="全部" clearable style="width:120px">
            <el-option label="低脂" value="低脂" /><el-option label="高蛋白" value="高蛋白" />
            <el-option label="素食" value="素食" /><el-option label="控糖" value="控糖" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" @click="search">搜索</el-button></el-form-item>
      </el-form>
      <el-row :gutter="16" style="margin-top:16px">
        <el-col v-for="r in recipes" :key="r.id" :span="6">
          <el-card shadow="hover" class="recipe-card" @click="$router.push(`/recipe/${r.id}`)">
            <div class="recipe-top">
              <img class="recipe-thumb" :src="normalizeImageUrl(r.imageUrl) || makeImagePlaceholder(r.name)" alt="" />
              <div v-if="isAdmin" class="admin-upload">
                <el-button type="primary" size="small" @click.stop="openUpload(r.id)">上传图片</el-button>
              </div>
            </div>
            <div class="recipe-name">{{ r.name }}</div>
            <div class="recipe-meta">
              <el-tag size="small">{{ r.mealType }}</el-tag>
              <span>{{ r.calorie }}kcal</span>
              <span>{{ r.cookTime }}分钟</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <el-pagination v-if="total > 0" layout="prev,pager,next" :total="total" :page-size="12" @current-change="onPageChange" style="margin-top:16px" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { searchRecipes } from '@/api/recipe'
import type { Recipe } from '@/api/recipe'
import { uploadRecipeImage } from '@/api/recipe'
import { useUserStore } from '@/stores/user'

const keyword = ref('')
const mealType = ref('')
const dietType = ref('')
const recipes = ref<Recipe[]>([])
const total = ref(0)
const page = ref(0)

const store = useUserStore()
const isAdmin = computed(() => store.isAdmin())

const uploadInput = ref<HTMLInputElement | null>(null)
const uploadTargetId = ref<number | null>(null)

// 兼容后端返回的图片路径格式：可能是 "/uploads/xxx" 或 "uploads/xxx"
const normalizeImageUrl = (url?: string) => {
  if (!url) return ''
  if (url.startsWith('http://') || url.startsWith('https://')) return url
  if (url.startsWith('/')) return url
  const cleaned = url.replace(/^uploads[\\/]+/i, 'uploads/')
  if (cleaned.startsWith('uploads/')) return '/' + cleaned
  return '/' + cleaned
}

const openUpload = (id: number) => {
  uploadTargetId.value = id
  uploadInput.value?.click()
}

const onPickRecipeImage = async (e: Event) => {
  const id = uploadTargetId.value
  if (id == null) return
  const input = e.target as HTMLInputElement | null
  const file = input?.files?.[0] ?? null
  if (!file) return
  const r = await uploadRecipeImage(id, file)
  const imageUrl = (r as { data: string }).data
  const idx = recipes.value.findIndex(x => x.id === id)
  if (idx >= 0) recipes.value[idx].imageUrl = imageUrl
  // 清空文件选择，便于重复上传同一文件
  if (input) input.value = ''
  uploadTargetId.value = null
}

const makeImagePlaceholder = (name?: string) => {
  const t = (name || '食谱').slice(0, 6)
  const hash = Array.from(t).reduce((acc, ch) => acc + ch.charCodeAt(0), 0)
  const hues = [140, 160, 190, 120, 60, 20]
  const hue = hues[hash % hues.length]
  const bg = `hsl(${hue}, 70%, 85%)`
  const fg = `hsl(${hue}, 55%, 30%)`
  const svg = `<svg xmlns='http://www.w3.org/2000/svg' width='320' height='200'><rect width='320' height='200' rx='16' fill='${bg}'/><text x='50%' y='52%' dominant-baseline='middle' text-anchor='middle' font-size='20' fill='${fg}' font-family='Arial, sans-serif'>${t}</text></svg>`
  return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svg)}`
}

const search = async () => {
  try {
    const r = await searchRecipes({ keyword: keyword.value || undefined, mealType: mealType.value || undefined, dietType: dietType.value || undefined, page: page.value, size: 12 })
    const data = (r as { data: { content: Recipe[]; totalElements: number } }).data
    recipes.value = data.content || []
    total.value = data.totalElements || 0
  } catch {
    recipes.value = []
    total.value = 0
  }
}

const onPageChange = (p: number) => {
  page.value = p - 1
  search()
}

onMounted(search)
</script>

<style scoped>
.recipe-page {
  max-width: 1200px;
  margin: 0 auto;
}
.recipe-card { cursor: pointer; margin-bottom: 16px; }
.recipe-top { display: flex; align-items: center; justify-content: space-between; gap: 8px; }
.recipe-thumb { width: 64px; height: 48px; border-radius: 10px; object-fit: cover; border: 1px solid rgba(0,0,0,0.06); }
.admin-upload { display: flex; align-items: center; }
.hidden-file { display: none; }
.recipe-name { font-weight: 600; margin-bottom: 8px; }
.recipe-meta { font-size: 12px; color: #666; }
.recipe-meta span { margin-right: 8px; }
</style>
