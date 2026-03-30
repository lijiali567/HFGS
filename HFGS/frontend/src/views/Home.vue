<template>
  <div class="home">
    <!-- 第一屏：顶部欢迎区 + 热量环形进度图 -->
    <el-card shadow="hover" class="hero-card">
      <div class="hero-left">
        <p class="hero-hello">你好，{{ userInfo?.nickname || userInfo?.username || '健康伙伴' }}</p>
        <h2 class="hero-title">个人健康饮食仪表盘</h2>
        <p class="hero-subtitle">
          当前目标：
          <strong>{{ suggest?.planType || '未设置目标' }}</strong>
        </p>
        <div class="hero-metrics">
          <div class="metric-item">
            <span class="metric-label">今日已摄入</span>
            <span class="metric-value">{{ todayCalorieDisplay }} kcal</span>
          </div>
          <div class="metric-item">
            <span class="metric-label">目标热量</span>
            <span class="metric-value">{{ targetCalorieDisplay }} kcal</span>
          </div>
          <div class="metric-item">
            <span class="metric-label">还可摄入</span>
            <span class="metric-value">{{ remainCalorieDisplay }} kcal</span>
          </div>
          <div class="metric-item">
            <span class="metric-label">BMI</span>
            <span class="metric-value">
              {{ userInfo?.bmi ?? '-' }}
              <span v-if="userInfo?.bmi" class="metric-badge">
                <span v-if="userInfo.bmi < 18.5">偏瘦</span>
                <span v-else-if="userInfo.bmi <= 24">正常</span>
                <span v-else>偏胖</span>
              </span>
            </span>
          </div>
        </div>
        <div class="hero-actions">
          <el-button type="primary" size="small" @click="$router.push('/check-in')">今日饮食打卡</el-button>
          <el-button size="small" @click="$router.push('/diet-plan')">生成/查看饮食计划</el-button>
          <el-button text size="small" @click="$router.push('/profile')">完善健康档案</el-button>
        </div>
      </div>
      <div class="hero-right">
        <h4 class="chart-title">今日热量进度</h4>
        <div class="hero-chart">
          <v-chart v-if="donutOption" :option="donutOption" autoresize />
        </div>
        <p class="hero-tip" v-if="targetCalorie > 0">
          已完成 {{ caloriePercent }}% ，保持在目标区间有助于达成「{{ suggest?.planType || '当前' }}」目标
        </p>
        <p class="hero-tip" v-else>请先在「健康信息」中完善档案，系统才能给出更准确的热量建议</p>
      </div>
    </el-card>

    <el-card shadow="hover" class="section-card mood-card">
      <div class="mood-row">
        <span class="mood-label">今日心情</span>
        <el-select
          v-model="todayMood"
          placeholder="点击选择今天的心情"
          clearable
          style="width: 220px"
          @change="onMoodChange"
        >
          <el-option v-for="m in moodOptions" :key="m" :label="m" :value="m" />
        </el-select>
        <span class="mood-hint">记录每日状态，帮助回顾生活节奏</span>
      </div>
    </el-card>

    <!-- 第二屏：核心健康数据 4 张卡片 + 近7天趋势 -->
    <el-row :gutter="16" class="section-gap kpi-row">
      <el-col :span="6" class="kpi-col">
        <el-card shadow="hover" class="kpi-card kpi-calorie">
          <div class="kpi-header">
            <span class="kpi-icon">🔥</span>
            <span class="kpi-title">今日热量</span>
          </div>
          <div class="kpi-value">{{ todayCalorieDisplay }} kcal</div>
          <el-progress :percentage="Math.min(100, caloriePercent)" :stroke-width="10" />
          <div class="kpi-desc">目标 {{ targetCalorieDisplay }} kcal · {{ caloriePercent }}%</div>
        </el-card>
      </el-col>
      <el-col :span="6" class="kpi-col">
        <el-card shadow="hover" class="kpi-card kpi-protein">
          <div class="kpi-header">
            <span class="kpi-icon">🍗</span>
            <span class="kpi-title">蛋白质摄入</span>
          </div>
          <div class="kpi-value">{{ todayProteinDisplay }} g</div>
          <el-progress :percentage="proteinPercent" :stroke-width="10" />
          <div class="kpi-desc">参考目标 {{ targetProteinDisplay }} g</div>
        </el-card>
      </el-col>
      <el-col :span="6" class="kpi-col">
        <el-card shadow="hover" class="kpi-card kpi-fat">
          <div class="kpi-header">
            <span class="kpi-icon">🥑</span>
            <span class="kpi-title">脂肪摄入</span>
          </div>
          <div class="kpi-value">{{ todayFatDisplay }} g</div>
          <el-progress :percentage="fatPercent" :stroke-width="10" status="warning" />
          <div class="kpi-desc">参考目标 {{ targetFatDisplay }} g</div>
        </el-card>
      </el-col>
      <el-col :span="6" class="kpi-col">
        <el-card shadow="hover" class="kpi-card kpi-carb">
          <div class="kpi-header">
            <span class="kpi-icon">🍚</span>
            <span class="kpi-title">碳水摄入</span>
          </div>
          <div class="kpi-value">{{ todayCarbDisplay }} g</div>
          <el-progress :percentage="carbPercent" :stroke-width="10" />
          <div class="kpi-desc">参考目标 {{ targetCarbDisplay }} g</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 智能推荐 + 猜你喜欢 + 快捷入口（位于热量趋势之上） -->
    <el-row :gutter="16" class="section-gap plan-recipe-row">
      <el-col :span="12" class="plan-recipe-col">
        <el-card shadow="hover" class="section-card plan-recipe-card">
          <div class="section-header">
            <span class="section-title">今日智能饮食推荐</span>
            <span class="section-subtitle">基于个人档案与计划生成</span>
          </div>
          <div v-if="todayPlan" class="plan-suggestion">
            <div class="plan-row" v-for="meal in mealTypes" :key="meal">
              <div class="plan-label">{{ meal }}</div>
              <div class="plan-content">
                <span
                  v-for="item in (todayPlan.items || []).filter(i => i.mealType === meal)"
                  :key="item.id"
                  class="plan-tag"
                >
                  {{ item.food?.name || '未命名食物' }}
                </span>
                <span v-if="!(todayPlan.items || []).some(i => i.mealType === meal)" class="plan-empty">暂未设置</span>
              </div>
            </div>
            <div class="plan-actions">
              <el-button type="primary" size="small" @click="$router.push('/diet-plan')">查看完整计划</el-button>
              <el-button size="small" @click="regenerateToday">换一批推荐</el-button>
            </div>
          </div>
          <div v-else class="plan-empty-wrap">
            <p>当前还没有为你生成今日饮食计划。</p>
            <el-button type="primary" size="small" @click="generateToday">一键生成今日计划</el-button>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12" class="plan-recipe-col">
        <el-card shadow="hover" class="section-card plan-recipe-card">
          <div class="section-header">
            <span class="section-title">猜你喜欢的食谱</span>
            <span class="section-subtitle">从食谱库中为你挑选</span>
          </div>
          <div class="plan-recipe-content">
            <el-row :gutter="12">
              <el-col v-for="r in likedRecipes" :key="r.id" :span="12">
                <div class="recipe-like-card" @click="$router.push(`/recipe/${r.id}`)">
                  <div class="recipe-like-name">{{ r.name }}</div>
                  <div class="recipe-like-meta">
                    <span>{{ r.calorie || 0 }} kcal</span>
                    <span v-if="r.mealType">{{ r.mealType }}</span>
                    <span v-if="r.dietType">{{ r.dietType }}</span>
                  </div>
                </div>
              </el-col>
            </el-row>
            <el-empty v-if="!likedRecipes.length" description="暂无推荐食谱" />
          </div>
          <div class="plan-actions">
            <el-button size="small" @click="loadRecipes">换一批</el-button>
            <el-button text size="small" @click="$router.push('/recipe')">去食谱库查看更多</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第四屏：快捷操作宫格 -->
    <el-card shadow="hover" class="section-card quick-section">
      <div class="section-header">
        <span class="section-title">高频功能快捷入口</span>
        <span class="section-subtitle">减少跳转，快速完成日常记录</span>
      </div>
      <div class="quick-grid">
        <div class="quick-item" @click="$router.push('/check-in')">
          <div class="quick-icon">✅</div>
          <div class="quick-text">今日饮食打卡</div>
        </div>
        <div class="quick-item" @click="$router.push('/diet-plan')">
          <div class="quick-icon">📋</div>
          <div class="quick-text">查看饮食计划</div>
        </div>
        <div class="quick-item" @click="$router.push('/nutrition')">
          <div class="quick-icon">📊</div>
          <div class="quick-text">营养分析报告</div>
        </div>
        <div class="quick-item" @click="$router.push({ path: '/nutrition', query: { focus: 'weight' } })">
          <div class="quick-icon">⚖️</div>
          <div class="quick-text">记录体重</div>
        </div>
        <div class="quick-item" @click="openRecipeShop">
          <div class="quick-icon">🛒</div>
          <div class="quick-text">推荐食谱与购物清单</div>
        </div>
        <div class="quick-item" @click="openFavorites">
          <div class="quick-icon">⭐</div>
          <div class="quick-text">我的收藏</div>
        </div>
      </div>
    </el-card>

    <el-card shadow="hover" class="section-card">
      <div class="section-header">
        <span class="section-title">近 7 天热量趋势</span>
        <span class="section-subtitle">统计区间：<strong>7 天</strong> · 帮助你快速判断近期饮食是否稳定</span>
      </div>
      <div class="trend-chart">
        <v-chart v-if="trendOption" :option="trendOption" autoresize />
        <el-empty v-else description="暂无近 7 天数据" />
      </div>
    </el-card>

    <el-dialog
      v-model="recipeShopVisible"
      title="推荐食谱与购物清单"
      width="640px"
      destroy-on-close
      class="home-quick-dialog"
      @opened="onRecipeShopOpen"
    >
      <el-tabs v-model="shopActiveTab">
        <el-tab-pane label="推荐食谱" name="recipes">
          <p class="dialog-hint">根据你的「当前目标」从食谱库中推荐；可换一批查看更多。</p>
          <div class="shop-recipe-grid">
            <div
              v-for="r in shopRecipes"
              :key="r.id"
              class="shop-recipe-card"
              @click="goRecipe(r.id)"
            >
              <img
                class="shop-recipe-img"
                :src="r.imageUrl || recipeImgPlaceholder(r.name)"
                alt=""
              />
              <div class="shop-recipe-info">
                <div class="shop-recipe-name">{{ r.name }}</div>
                <div class="shop-recipe-meta">
                  <span>{{ r.calorie != null ? `${r.calorie} kcal` : '—' }}</span>
                  <span v-if="r.mealType">{{ r.mealType }}</span>
                </div>
              </div>
            </div>
          </div>
          <el-empty v-if="!shopRecipes.length" description="暂无食谱，可稍后再试或去食谱库浏览" />
          <div class="dialog-actions-inner">
            <el-button size="small" @click="refreshShopRecipes">换一批</el-button>
            <el-button text size="small" type="primary" @click="$router.push('/recipe')">去食谱库</el-button>
          </div>
        </el-tab-pane>
        <el-tab-pane label="购物清单" name="shopping">
          <p class="dialog-hint">由「今日饮食计划」中的食材自动汇总（同名食材克数已合并）。</p>
          <el-table v-if="shoppingListMerged.length" :data="shoppingListMerged" size="small" border>
            <el-table-column prop="name" label="食材" min-width="160" />
            <el-table-column prop="grams" label="计划用量" width="120">
              <template #default="{ row }">{{ row.grams }} g</template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="今日暂无饮食计划。请先在「饮食计划」或上方「一键生成今日计划」生成后再查看清单。" />
          <div v-if="shoppingListMerged.length" class="dialog-actions-inner">
            <el-button type="primary" size="small" @click="copyShoppingList">复制清单文本</el-button>
            <el-button size="small" @click="$router.push('/diet-plan')">编辑饮食计划</el-button>
          </div>
        </el-tab-pane>
      </el-tabs>
      <template #footer>
        <el-button @click="recipeShopVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="favoritesVisible" title="我的收藏" width="560px" destroy-on-close @opened="loadMyFavorites">
      <p class="dialog-hint">在食谱详情页可收藏/取消收藏；点击卡片查看做法。</p>
      <div v-if="myFavorites.length" class="fav-list">
        <div v-for="r in myFavorites" :key="r.id" class="fav-row" @click="goRecipe(r.id)">
          <img class="fav-img" :src="r.imageUrl || recipeImgPlaceholder(r.name)" alt="" />
          <div class="fav-info">
            <div class="fav-name">{{ r.name }}</div>
            <div class="fav-meta">
              <span>{{ r.calorie != null ? `${r.calorie} kcal` : '—' }}</span>
              <span v-if="r.mealType">{{ r.mealType }}</span>
              <span v-if="r.avgRating != null">★ {{ Number(r.avgRating).toFixed(1) }}</span>
            </div>
          </div>
          <el-icon class="fav-chevron"><ArrowRight /></el-icon>
        </div>
      </div>
      <el-empty v-else description="还没有收藏，去食谱库逛逛吧" />
      <template #footer>
        <el-button type="primary" @click="$router.push('/recipe')">去食谱库</el-button>
        <el-button @click="favoritesVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 第五屏：健康趋势分析（体重 + 营养比例） -->
    <el-row :gutter="16" class="section-gap">
      <el-col :span="12">
        <el-card shadow="hover" class="section-card">
          <div class="section-header">
            <span class="section-title">体重变化趋势</span>
            <span class="section-subtitle">最近 30 天体重记录</span>
          </div>
          <div class="trend-chart">
            <v-chart v-if="weightOption" :option="weightOption" autoresize />
            <el-empty v-else description="暂无体重记录，建议在营养分析页中开始记录" />
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="section-card">
          <div class="section-header">
            <span class="section-title">今日营养素比例</span>
            <span class="section-subtitle">蛋白质 / 脂肪 / 碳水占比</span>
          </div>
          <div class="trend-chart">
            <v-chart v-if="macroPieOption" :option="macroPieOption" autoresize />
            <el-empty v-else description="暂无今日营养摄入数据" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getSuggest, getPlanByDate, generatePlan } from '@/api/dietPlan'
import { getNutritionTrend, getNutritionByDate, type DailyIntake } from '@/api/nutrition'
import { getWeightTrend, type WeightRecord } from '@/api/weight'
import { searchRecipes, getMyFavoriteRecipes, type Recipe } from '@/api/recipe'
import { getDailyMood, saveDailyMood } from '@/api/dailyMood'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import { ArrowRight } from '@element-plus/icons-vue'
import type { UserInfo } from '@/api/user'
import type { DietPlan } from '@/api/dietPlan'
import { buildWeightChartYAxis } from '@/utils/weightChartAxis'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'

use([CanvasRenderer, PieChart, LineChart, GridComponent, TooltipComponent, LegendComponent])

const router = useRouter()
const store = useUserStore()
const userInfo = ref<UserInfo | null>(null)
const suggest = ref<{ planType: string; recommendedCalorie: number } | null>(null)
const todayPlan = ref<DietPlan | null>(null)
const todayIntake = ref<DailyIntake | null>(null)
const trendList = ref<DailyIntake[]>([])
const weightList = ref<WeightRecord[]>([])
const likedRecipes = ref<Recipe[]>([])
/** 「猜你喜欢」分页，换一批时递增并在总页数内循环 */
const likedRecipePage = ref(0)

const recipeShopVisible = ref(false)
const shopActiveTab = ref<'recipes' | 'shopping'>('recipes')
const shopRecipes = ref<Recipe[]>([])
const shopRecipePage = ref(0)

const favoritesVisible = ref(false)
const myFavorites = ref<Recipe[]>([])

const todayStr = dayjs().format('YYYY-MM-DD')
const mealTypes = ['早餐', '午餐', '晚餐', '加餐']

const moodOptions = ['开心', '难过', '平静', '疲惫', '焦虑'] as const
const todayMood = ref<string | undefined>(undefined)

const loadMood = async () => {
  try {
    const r = await getDailyMood(todayStr)
    const d = (r as { data: { mood: string } | null }).data
    todayMood.value = d?.mood
  } catch {
    todayMood.value = undefined
  }
}

const onMoodChange = async (v: string | null | undefined) => {
  if (v == null || v === '') return
  try {
    await saveDailyMood({ date: todayStr, mood: v })
    ElMessage.success('心情已记录')
  } catch (e: unknown) {
    ElMessage.error((e as Error).message)
  }
}

const shoppingListMerged = computed(() => {
  const items = todayPlan.value?.items || []
  const map = new Map<string, number>()
  for (const it of items) {
    const name = (it.food?.name || '').trim() || '未命名食材'
    const q = Number(it.quantity) || 0
    map.set(name, (map.get(name) || 0) + q)
  }
  return [...map.entries()].map(([name, grams]) => ({ name, grams })).sort((a, b) => a.name.localeCompare(b.name, 'zh-CN'))
})

function planTypeToRecipeKeyword(planType: string | undefined): string | undefined {
  if (!planType) return undefined
  const m: Record<string, string> = {
    减肥: '低脂',
    减脂: '低脂',
    增肌: '蛋白',
    维持: '蔬菜',
    控糖: '控糖'
  }
  return m[planType]
}

const recipeImgPlaceholder = (name?: string) => {
  const t = (name || '食谱').slice(0, 6)
  const hash = Array.from(t).reduce((acc, ch) => acc + ch.charCodeAt(0), 0)
  const hues = [140, 160, 190, 120, 60, 20]
  const hue = hues[hash % hues.length]
  const bg = `hsl(${hue}, 70%, 85%)`
  const fg = `hsl(${hue}, 55%, 30%)`
  const svg = `<svg xmlns='http://www.w3.org/2000/svg' width='240' height='180'><rect width='240' height='180' rx='14' fill='${bg}'/><text x='50%' y='52%' dominant-baseline='middle' text-anchor='middle' font-size='18' fill='${fg}' font-family='Arial, sans-serif'>${t}</text></svg>`
  return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svg)}`
}

const loadShopRecipes = async () => {
  const pt = suggest.value?.planType
  const keyword = planTypeToRecipeKeyword(pt)
  try {
    let r = await searchRecipes({ keyword, page: shopRecipePage.value, size: 8 })
    let d = (r as { data: { content: Recipe[] } }).data
    let list = d.content || []
    if (!list.length && keyword) {
      r = await searchRecipes({ page: shopRecipePage.value, size: 8 })
      d = (r as { data: { content: Recipe[] } }).data
      list = d.content || []
    }
    shopRecipes.value = list
  } catch {
    shopRecipes.value = []
  }
}

const onRecipeShopOpen = async () => {
  shopActiveTab.value = 'recipes'
  shopRecipePage.value = 0
  try {
    const p = await getPlanByDate(todayStr)
    todayPlan.value = (p as { data: DietPlan }).data
  } catch {
    /* 沿用首页已加载的计划 */
  }
  await loadShopRecipes()
}

const openRecipeShop = () => {
  recipeShopVisible.value = true
}

const refreshShopRecipes = async () => {
  shopRecipePage.value = (shopRecipePage.value + 1) % 10
  await loadShopRecipes()
}

const goRecipe = (id: number) => {
  recipeShopVisible.value = false
  favoritesVisible.value = false
  router.push(`/recipe/${id}`)
}

const copyShoppingList = async () => {
  const lines = shoppingListMerged.value.map(x => `${x.name}\t${x.grams}g`)
  const text = `购物清单 (${todayStr})\n` + lines.join('\n')
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('已复制到剪贴板')
  } catch {
    ElMessage.error('复制失败，请手动选择文本')
  }
}

const loadMyFavorites = async () => {
  try {
    const r = await getMyFavoriteRecipes()
    myFavorites.value = (r as { data: Recipe[] }).data || []
  } catch {
    myFavorites.value = []
  }
}

const openFavorites = () => {
  favoritesVisible.value = true
}

const targetCalorie = computed(() => {
  if (userInfo.value?.dailyCalorieNeed && userInfo.value.dailyCalorieNeed > 0) return userInfo.value.dailyCalorieNeed
  if (suggest.value?.recommendedCalorie && suggest.value.recommendedCalorie > 0) return suggest.value.recommendedCalorie
  return 0
})

const todayCalorie = computed(() => todayIntake.value?.totalCalorie ?? 0)
const caloriePercent = computed(() => {
  if (!targetCalorie.value || !todayCalorie.value) return 0
  return Math.min(200, Math.round((todayCalorie.value / targetCalorie.value) * 100))
})

const todayCalorieDisplay = computed(() => (todayCalorie.value > 0 ? todayCalorie.value.toFixed(0) : '-'))
const targetCalorieDisplay = computed(() => (targetCalorie.value > 0 ? targetCalorie.value.toFixed(0) : '-'))
const remainCalorieDisplay = computed(() => {
  if (!targetCalorie.value || !todayCalorie.value) return '-'
  const remain = Math.max(targetCalorie.value - todayCalorie.value, 0)
  return remain.toFixed(0)
})

const todayProtein = computed(() => todayIntake.value?.totalProtein ?? 0)
const todayFat = computed(() => todayIntake.value?.totalFat ?? 0)
const todayCarb = computed(() => todayIntake.value?.totalCarbohydrate ?? 0)

// 参考目标：蛋白 20%，脂肪 30%，碳水 50%
const targetProtein = computed(() =>
  targetCalorie.value > 0 ? Math.round(((targetCalorie.value * 0.2) / 4) * 10) / 10 : 0
)
const targetFat = computed(() =>
  targetCalorie.value > 0 ? Math.round(((targetCalorie.value * 0.3) / 9) * 10) / 10 : 0
)
const targetCarb = computed(() =>
  targetCalorie.value > 0 ? Math.round(((targetCalorie.value * 0.5) / 4) * 10) / 10 : 0
)

const percentHelper = (value: number, target: number) => {
  if (!value || !target) return 0
  return Math.min(200, Math.round((value / target) * 100))
}

const proteinPercent = computed(() => percentHelper(todayProtein.value, targetProtein.value))
const fatPercent = computed(() => percentHelper(todayFat.value, targetFat.value))
const carbPercent = computed(() => percentHelper(todayCarb.value, targetCarb.value))

const todayProteinDisplay = computed(() => (todayProtein.value > 0 ? todayProtein.value.toFixed(1) : '-'))
const todayFatDisplay = computed(() => (todayFat.value > 0 ? todayFat.value.toFixed(1) : '-'))
const todayCarbDisplay = computed(() => (todayCarb.value > 0 ? todayCarb.value.toFixed(1) : '-'))
const targetProteinDisplay = computed(() => (targetProtein.value > 0 ? targetProtein.value.toFixed(1) : '-'))
const targetFatDisplay = computed(() => (targetFat.value > 0 ? targetFat.value.toFixed(1) : '-'))
const targetCarbDisplay = computed(() => (targetCarb.value > 0 ? targetCarb.value.toFixed(1) : '-'))

const donutOption = computed(() => {
  if (!targetCalorie.value && !todayCalorie.value) return null
  const target = targetCalorie.value || (todayCalorie.value || 0) || 1
  const used = Math.min(todayCalorie.value || 0, target)
  const rest = Math.max(target - used, 0)
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} kcal ({d}%)' },
    legend: {
      orient: 'horizontal',
      left: 'center',
      bottom: 4,
      itemGap: 20,
      icon: 'roundRect',
      textStyle: { fontSize: 12 }
    },
    series: [
      {
        type: 'pie',
        center: ['50%', '44%'],
        radius: ['52%', '70%'],
        avoidLabelOverlap: false,
        label: { show: false },
        data: [
          { value: used.toFixed(0), name: '已摄入' },
          { value: rest.toFixed(0), name: '剩余可摄入' }
        ]
      }
    ]
  }
})

const trendOption = computed(() => {
  if (!trendList.value.length) return null
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 16, top: 24, bottom: 30 },
    xAxis: { type: 'category', data: trendList.value.map(x => x.date) },
    yAxis: { type: 'value', name: 'kcal' },
    series: [
      {
        type: 'line',
        name: '热量',
        smooth: true,
        areaStyle: {},
        data: trendList.value.map(x => x.totalCalorie)
      }
    ]
  }
})

const weightOption = computed(() => {
  if (!weightList.value.length) return null
  const sorted = [...weightList.value].sort((a, b) => a.date.localeCompare(b.date))
  const dates = sorted.map(x => x.date)
  const weights = sorted.map(x => x.weight)
  return {
    tooltip: {
      trigger: 'axis',
      formatter: (params: unknown) => {
        const items = params as { dataIndex: number; axisValueLabel?: string; axisValue?: string; seriesName: string; data?: number }[]
        const p = items[0]
        if (!p) return ''
        const idx = p.dataIndex
        const label = p.axisValueLabel ?? p.axisValue ?? dates[idx] ?? ''
        const val = typeof weights[idx] === 'number' ? weights[idx] : p.data
        let extra = ''
        if (idx > 0 && typeof weights[idx] === 'number' && typeof weights[idx - 1] === 'number') {
          const d = weights[idx]! - weights[idx - 1]!
          const sign = d > 0 ? '+' : ''
          extra = `<br/><span style="opacity:.85">较上点：${sign}${d.toFixed(1)} kg</span>`
        }
        return `${label}<br/>${p.seriesName}：${val} kg${extra}`
      }
    },
    grid: { left: 48, right: 16, top: 28, bottom: 30 },
    xAxis: { type: 'category', data: dates, boundaryGap: false },
    yAxis: buildWeightChartYAxis('kg', weights),
    series: [
      {
        type: 'line',
        name: '体重',
        smooth: true,
        data: weights,
        symbolSize: 9,
        lineStyle: { width: 2.5, color: '#1a5f4a' },
        itemStyle: { color: '#1a5f4a', borderWidth: 1, borderColor: '#fff' },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(26, 95, 74, 0.22)' },
              { offset: 1, color: 'rgba(26, 95, 74, 0.02)' }
            ]
          }
        }
      }
    ]
  }
})

const macroPieOption = computed(() => {
  if (!todayIntake.value) return null
  const p = todayIntake.value.totalProtein * 4
  const f = todayIntake.value.totalFat * 9
  const c = todayIntake.value.totalCarbohydrate * 4
  if (p + f + c <= 0) return null
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} kcal ({d}%)' },
    legend: { orient: 'vertical', right: 0, top: 'center' },
    series: [
      {
        type: 'pie',
        radius: '65%',
        data: [
          { value: Math.round(p), name: '蛋白质' },
          { value: Math.round(f), name: '脂肪' },
          { value: Math.round(c), name: '碳水' }
        ]
      }
    ]
  }
})

const loadRecipes = async () => {
  try {
    const r = await searchRecipes({ page: likedRecipePage.value, size: 4 })
    const d = (r as { data: { content: Recipe[]; totalElements: number } }).data
    const list = d.content || []
    const total = d.totalElements ?? 0
    const totalPages = Math.max(1, Math.ceil(total / 4))
    likedRecipes.value = list
    likedRecipePage.value = (likedRecipePage.value + 1) % totalPages
  } catch {
    likedRecipes.value = []
  }
}

const load = async () => {
  try {
    await store.fetchUserInfo()
    userInfo.value = store.userInfo ?? null
    if (userInfo.value?.height && userInfo.value?.weight) {
      const r = await getSuggest()
      suggest.value = (r as { data: { planType: string; recommendedCalorie: number } }).data
    }
  } catch {
    userInfo.value = null
  }

  try {
    const p = await getPlanByDate(todayStr)
    todayPlan.value = (p as { data: DietPlan }).data
  } catch {
    todayPlan.value = null
  }

  try {
    const n = await getNutritionByDate(todayStr)
    todayIntake.value = (n as { data: DailyIntake }).data
  } catch {
    todayIntake.value = null
  }

  try {
    const t = await getNutritionTrend(7)
    trendList.value = (t as { data: DailyIntake[] }).data || []
  } catch {
    trendList.value = []
  }

  try {
    const end = dayjs()
    const start = end.subtract(30, 'day')
    const w = await getWeightTrend(start.format('YYYY-MM-DD'), end.format('YYYY-MM-DD'))
    weightList.value = (w as { data: WeightRecord[] }).data || []
  } catch {
    weightList.value = []
  }

  loadRecipes()
  loadMood()
}

const generateToday = async () => {
  try {
    const r = await generatePlan(todayStr, suggest.value?.planType)
    todayPlan.value = (r as { data: DietPlan }).data
    ElMessage.success('已生成今日饮食计划')
  } catch (e: unknown) {
    ElMessage.error((e as Error).message)
  }
}

const regenerateToday = async () => {
  await generateToday()
}

onMounted(load)
</script>

<style scoped>
.home {
  max-width: 1200px;
  margin: 0 auto 32px;
}

.mood-card {
  margin-top: 24px;
}
.mood-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px 16px;
}
.mood-label {
  font-weight: 600;
  color: #1a5f4a;
}
.mood-hint {
  font-size: 12px;
  color: #909399;
}

.hero-card {
  display: flex;
  justify-content: space-between;
  align-items: stretch;
  padding: 20px 24px;
  margin-bottom: 24px;
}

.hero-left {
  flex: 1;
  padding-right: 24px;
  border-right: 1px dashed #ebeef5;
}

.hero-right {
  width: 320px;
  padding-left: 24px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.hero-hello {
  margin: 0 0 4px;
  color: #909399;
  font-size: 13px;
}

.hero-title {
  margin: 0 0 8px;
  font-size: 22px;
  color: #1a5f4a;
}

.hero-subtitle {
  margin: 0 0 16px;
  color: #606266;
  font-size: 13px;
}

.hero-metrics {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px 16px;
  margin-bottom: 16px;
}

.metric-item {
  display: flex;
  flex-direction: column;
}

.metric-label {
  font-size: 12px;
  color: #909399;
}

.metric-value {
  font-size: 16px;
  font-weight: 600;
  margin-top: 2px;
}

.metric-badge {
  display: inline-block;
  margin-left: 8px;
  padding: 1px 6px;
  border-radius: 10px;
  font-size: 11px;
  color: #1a5f4a;
  background: #e1f3d8;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.chart-title {
  margin: 0 0 8px;
  font-size: 14px;
  color: #303133;
}

.hero-chart {
  height: 200px;
}

.hero-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

.section-gap {
  margin-top: 24px;
}

.section-card {
  margin-top: 24px;
}

.plan-recipe-row :deep(.el-col.plan-recipe-col) {
  display: flex;
}

.plan-recipe-card {
  flex: 1;
  width: 100%;
  display: flex;
  flex-direction: column;
}

.plan-recipe-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.plan-recipe-card .plan-suggestion,
.plan-recipe-card .plan-empty-wrap,
.plan-recipe-card .plan-recipe-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.plan-recipe-card .plan-suggestion .plan-actions {
  margin-top: auto;
}
.plan-recipe-card .plan-actions {
  margin-top: auto;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 12px;
}

.section-title {
  font-weight: 600;
  font-size: 15px;
}

.section-subtitle {
  font-size: 12px;
  color: #909399;
}

.kpi-row :deep(.el-col.kpi-col) {
  display: flex;
}

.kpi-card {
  flex: 1;
  width: 100%;
  display: flex;
  flex-direction: column;
  border-radius: 10px;
  color: #fff;
}

.kpi-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.kpi-calorie {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecf6a 100%);
}

.kpi-protein {
  background: linear-gradient(135deg, #a1c4fd 0%, #c2e9fb 100%);
}

.kpi-fat {
  background: linear-gradient(135deg, #fdd6a7 0%, #fbb0a9 100%);
}

.kpi-carb {
  background: linear-gradient(135deg, #b8f2e6 0%, #bce29e 100%);
}

.kpi-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;
}

.kpi-icon {
  font-size: 18px;
}

.kpi-title {
  font-size: 13px;
}

.kpi-value {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 4px;
}

.kpi-card :deep(.el-progress) {
  margin-bottom: 6px;
}

.kpi-desc {
  font-size: 12px;
  margin-top: auto;
}

.kpi-card :deep(.el-progress__text) {
  color: #fff;
}

.trend-chart {
  height: 260px;
}

.plan-suggestion {
  margin-top: 8px;
}

.plan-row {
  display: flex;
  align-items: flex-start;
  margin-bottom: 8px;
}

.plan-label {
  width: 60px;
  font-size: 13px;
  color: #606266;
}

.plan-content {
  flex: 1;
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.plan-tag {
  padding: 2px 8px;
  border-radius: 10px;
  background: #ecf5ff;
  color: #409eff;
  font-size: 12px;
}

.plan-empty {
  font-size: 12px;
  color: #c0c4cc;
}

.plan-empty-wrap {
  margin-top: 8px;
  font-size: 13px;
  color: #606266;
}

.plan-actions {
  margin-top: 12px;
  display: flex;
  gap: 8px;
}

.recipe-like-card {
  border-radius: 8px;
  padding: 8px 10px;
  background: #f5f7fa;
  cursor: pointer;
  transition: background 0.15s ease, transform 0.15s ease;
  margin-bottom: 8px;
}

.recipe-like-card:hover {
  background: #e0f0ff;
  transform: translateY(-1px);
}

.recipe-like-name {
  font-size: 14px;
  font-weight: 600;
}

.recipe-like-meta {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
  display: flex;
  gap: 8px;
}

.quick-section {
  margin-top: 24px;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.quick-item {
  padding: 12px 10px;
  border-radius: 10px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: background 0.15s ease, transform 0.15s ease;
}

.quick-item:hover {
  background: #e0f0ff;
  transform: translateY(-1px);
}

.quick-icon {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.quick-text {
  font-size: 13px;
}

.dialog-hint {
  margin: 0 0 12px;
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
}

.shop-recipe-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 12px;
}

.shop-recipe-card {
  display: flex;
  gap: 10px;
  padding: 10px;
  border-radius: 10px;
  border: 1px solid var(--el-border-color-lighter);
  cursor: pointer;
  transition: background 0.15s;
}

.shop-recipe-card:hover {
  background: #f5faf7;
}

.shop-recipe-img {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.shop-recipe-info {
  flex: 1;
  min-width: 0;
}

.shop-recipe-name {
  font-weight: 600;
  font-size: 13px;
  margin-bottom: 4px;
}

.shop-recipe-meta {
  font-size: 12px;
  color: #909399;
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.dialog-actions-inner {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

.fav-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 420px;
  overflow-y: auto;
}

.fav-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px;
  border-radius: 10px;
  border: 1px solid var(--el-border-color-lighter);
  cursor: pointer;
  transition: background 0.15s;
}

.fav-row:hover {
  background: #f5faf7;
}

.fav-img {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.fav-info {
  flex: 1;
  min-width: 0;
}

.fav-name {
  font-weight: 600;
  font-size: 14px;
}

.fav-meta {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.fav-chevron {
  color: #c0c4cc;
  flex-shrink: 0;
}

@media (max-width: 960px) {
  .hero-card {
    flex-direction: column;
  }

  .hero-left {
    border-right: none;
    border-bottom: 1px dashed #ebeef5;
    padding-right: 0;
    padding-bottom: 16px;
    margin-bottom: 16px;
  }

  .hero-right {
    width: 100%;
    padding-left: 0;
  }

  .quick-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
