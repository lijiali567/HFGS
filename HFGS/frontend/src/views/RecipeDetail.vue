<template>
  <div class="recipe-detail" v-if="recipe">
    <el-card>
      <h2>{{ recipe.name }}</h2>
      <div class="recipe-img-wrap">
        <img class="recipe-img" :src="normalizeImageUrl(recipe.imageUrl) || makeImagePlaceholder(recipe.name)" alt="" />
      </div>
      <div class="meta">
        <el-tag>{{ recipe.mealType }}</el-tag>
        <el-tag type="success">{{ recipe.dietType }}</el-tag>
        <span>{{ recipe.calorie }}kcal | 蛋白{{ recipe.protein }}g | 脂肪{{ recipe.fat }}g | 碳水{{ recipe.carbohydrate }}g</span>
        <span>{{ recipe.cookTime }}分钟 | {{ recipe.difficulty }}</span>
      </div>
      <div class="actions">
        <el-button :type="favorited ? 'warning' : 'default'" @click="toggleFav">
          {{ favorited ? '已收藏' : '收藏' }} ({{ recipe.favoriteCount || 0 }})
        </el-button>
        <el-rate v-model="userRating" :max="5" @change="onRate" />
      </div>
      <el-divider>食材</el-divider>
      <div v-if="ingredientsParsed.type === 'list'" class="block-list">
        <ul>
          <li v-for="(it, i) in ingredientsParsed.items" :key="i">
            <strong>{{ it.name }}</strong>
            <span v-if="it.amount" class="amount"> — {{ it.amount }}</span>
          </li>
        </ul>
      </div>
      <div v-else class="plain-text">{{ ingredientsParsed.text }}</div>

      <el-divider>步骤</el-divider>
      <ol v-if="stepsParsed.type === 'list'" class="steps-list">
        <li v-for="(it, i) in stepsParsed.items" :key="i">
          <span class="step-num">{{ it.step }}.</span>
          <span class="step-desc">{{ it.desc }}</span>
        </li>
      </ol>
      <div v-else class="plain-text">{{ stepsParsed.text }}</div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { getRecipe, toggleFavorite, rateRecipe } from '@/api/recipe'
import { ElMessage } from 'element-plus'
import type { Recipe } from '@/api/recipe'

type IngredientItem = { name: string; amount?: string }
type StepItem = { step: number; desc: string }

function parseIngredients(raw: string | undefined): { type: 'list'; items: IngredientItem[] } | { type: 'text'; text: string } {
  if (!raw?.trim()) return { type: 'text', text: '暂无' }
  const s = raw.trim()
  if (s.startsWith('[')) {
    try {
      const arr = JSON.parse(s) as unknown[]
      if (Array.isArray(arr) && arr.length > 0 && typeof arr[0] === 'object' && arr[0] !== null) {
        const first = arr[0] as Record<string, unknown>
        if ('name' in first) {
          return {
            type: 'list',
            items: arr.map((x) => {
              const o = x as Record<string, unknown>
              return {
                name: String(o.name ?? ''),
                amount: o.amount != null ? String(o.amount) : undefined
              }
            })
          }
        }
      }
    } catch {
      /* 非 JSON 则按纯文本 */
    }
  }
  return { type: 'text', text: raw }
}

function parseSteps(raw: string | undefined): { type: 'list'; items: StepItem[] } | { type: 'text'; text: string } {
  if (!raw?.trim()) return { type: 'text', text: '暂无' }
  const s = raw.trim()
  if (s.startsWith('[')) {
    try {
      const arr = JSON.parse(s) as unknown[]
      if (Array.isArray(arr) && arr.length > 0 && typeof arr[0] === 'object' && arr[0] !== null) {
        const first = arr[0] as Record<string, unknown>
        if ('desc' in first || 'step' in first || 'content' in first) {
          return {
            type: 'list',
            items: arr.map((x, i) => {
              const o = x as Record<string, unknown>
              const desc = o.desc ?? o.content ?? o.text ?? ''
              const stepNum = typeof o.step === 'number' ? o.step : i + 1
              return { step: stepNum, desc: String(desc) }
            })
          }
        }
      }
    } catch {
      /* 非 JSON */
    }
  }
  return { type: 'text', text: raw }
}

const makeImagePlaceholder = (name?: string) => {
  const t = (name || '食谱').slice(0, 8)
  const hash = Array.from(t).reduce((acc, ch) => acc + ch.charCodeAt(0), 0)
  const hues = [140, 160, 190, 120, 60, 20]
  const hue = hues[hash % hues.length]
  const bg = `hsl(${hue}, 70%, 85%)`
  const fg = `hsl(${hue}, 55%, 30%)`
  const svg = `<svg xmlns='http://www.w3.org/2000/svg' width='520' height='260'><rect width='520' height='260' rx='18' fill='${bg}'/><text x='50%' y='52%' dominant-baseline='middle' text-anchor='middle' font-size='22' fill='${fg}' font-family='Arial, sans-serif'>${t}</text></svg>`
  return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svg)}`
}

const normalizeImageUrl = (url?: string) => {
  if (!url) return ''
  if (url.startsWith('http://') || url.startsWith('https://')) return url
  if (url.startsWith('/')) return url
  const cleaned = url.replace(/^uploads[\\/]+/i, 'uploads/')
  if (cleaned.startsWith('uploads/')) return '/' + cleaned
  return '/' + cleaned
}

const route = useRoute()
const recipe = ref<Recipe | null>(null)
const favorited = ref(false)
const userRating = ref(0)

const ingredientsParsed = computed(() => parseIngredients(recipe.value?.ingredients))
const stepsParsed = computed(() => parseSteps(recipe.value?.steps))

const onRate = async (v: number) => {
  if (!recipe.value) return
  try {
    await rateRecipe(recipe.value.id, v)
    ElMessage.success('评分成功')
  } catch (e: unknown) {
    ElMessage.error((e as Error).message)
  }
}

const toggleFav = async () => {
  if (!recipe.value) return
  try {
    const r = await toggleFavorite(recipe.value.id)
    favorited.value = (r as { data: boolean }).data
    recipe.value.favoriteCount = (recipe.value.favoriteCount || 0) + (favorited.value ? 1 : -1)
    ElMessage.success(favorited.value ? '已收藏' : '已取消收藏')
  } catch (e: unknown) {
    ElMessage.error((e as Error).message)
  }
}

onMounted(async () => {
  const id = Number(route.params.id)
  const r = await getRecipe(id)
  const d = (r as { data: { recipe: Recipe; favorited: boolean; userRating?: number } }).data
  recipe.value = d.recipe
  favorited.value = d.favorited
  userRating.value = d.userRating ?? 0
})
</script>

<style scoped>
.recipe-detail { max-width: 700px; }
.recipe-img-wrap { margin: 12px 0 6px; }
.recipe-img { width: 100%; max-height: 260px; object-fit: cover; border-radius: 12px; border: 1px solid rgba(0,0,0,0.06); background: rgba(255,255,255,0.5); }
.meta { margin: 12px 0; color: #666; }
.meta span { margin-right: 16px; }
.actions { margin: 16px 0; }
.block-list ul {
  margin: 0;
  padding-left: 20px;
  line-height: 1.8;
}
.block-list .amount { color: #606266; }
.steps-list {
  margin: 0;
  padding-left: 24px;
  line-height: 2;
}
.steps-list li { margin-bottom: 8px; }
.step-num { font-weight: 600; color: #1a5f4a; margin-right: 6px; }
.step-desc { color: #303133; }
.plain-text {
  white-space: pre-wrap;
  background: #f5f7fa;
  padding: 12px 16px;
  border-radius: 8px;
  line-height: 1.7;
  color: #303133;
}
</style>
