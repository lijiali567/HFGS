<template>
  <div class="diet-plan">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>饮食计划</span>
          <div>
            <el-date-picker v-model="selectedDate" type="date" value-format="YYYY-MM-DD" @change="loadPlan" />
            <el-select v-model="planType" placeholder="方案类型" style="width:120px;margin-left:8px">
              <el-option label="减肥" value="减肥" />
              <el-option label="增肌" value="增肌" />
              <el-option label="维持" value="维持" />
              <el-option label="控糖" value="控糖" />
            </el-select>
            <el-button type="primary" style="margin-left:8px" @click="generate">生成计划</el-button>
          </div>
        </div>
      </template>
      <div v-if="plan" class="plan-content">
        <p>日期: {{ plan.date }} | 方案: {{ plan.planType }} | 总热量: {{ plan.totalCalorie?.toFixed(0) }} kcal</p>
        <p class="diversity-hint">
          早餐、午餐、晚餐建议每餐搭配多种不同食材（如主食、蔬菜、肉类、蛋奶等），营养更均衡。
        </p>

        <div class="meal-groups">
          <div v-for="mt in mealOrder" :key="mt" class="meal-section">
            <div class="meal-head">
              <span class="meal-title">{{ mt }}</span>
            </div>
            <div class="meal-chips">
              <template v-if="groupedTableData[mt].length">
                <div v-for="{ item, index } in groupedTableData[mt]" :key="`${mt}-${index}`" class="food-chip">
                  <img
                    class="chip-img"
                    :src="item.food?.imageUrl || makeImagePlaceholder(item.food?.name)"
                    alt=""
                  />
                  <div class="chip-main">
                    <span class="chip-name">{{ item.food?.name }}</span>
                    <span class="chip-meta">
                      {{ item.quantity }} g ·
                      {{ (((item.food?.calorie ?? 0) * (item.quantity ?? 0)) / 100).toFixed(0) }} kcal
                    </span>
                  </div>
                  <el-button type="danger" size="small" link @click="removeItem(index)">删除</el-button>
                </div>
              </template>
              <span v-else class="meal-empty">本餐暂无食物</span>
            </div>
          </div>
        </div>

        <div class="plan-footer-actions">
          <el-button type="primary" @click="showAdd">添加食物</el-button>
          <el-button type="success" @click="savePlan">保存</el-button>
          <el-button @click="totalMenuVisible = true">查看今日总菜单</el-button>
        </div>
      </div>
      <el-empty v-else description="暂无计划，请选择日期并生成" />
    </el-card>

    <el-dialog v-model="totalMenuVisible" title="今日总菜单" width="640px" class="total-menu-dialog">
      <p class="total-menu-tip">以下为当日全部食材汇总（紧凑展示，无配图），便于一眼查看采购与搭配。</p>
      <div class="total-menu-card">
        <div v-for="mt in mealOrder" :key="mt" class="total-block">
          <div class="total-block-title">{{ mt }}</div>
          <div class="total-block-items">
            <template v-if="itemsForMeal(mt).length">
              <span v-for="(line, i) in itemsForMeal(mt)" :key="i" class="total-pill">{{ line }}</span>
            </template>
            <span v-else class="meal-empty">—</span>
          </div>
        </div>
        <div v-if="plan" class="total-all-line">
          <strong>全天汇总：</strong>
          <span class="total-pill-wrap">
            <span v-for="(t, i) in allMealLines" :key="i" class="total-pill total-pill--plain">{{ t }}</span>
          </span>
        </div>
      </div>
      <template #footer>
        <el-button @click="totalMenuVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="addVisible" title="添加食物" width="500px">
      <el-select v-model="addForm.foodId" filterable placeholder="选择食物" style="width:100%" @focus="loadFoods">
        <el-option v-for="f in foods" :key="f.id" :label="`${f.name} (${f.calorie}kcal/100g)`" :value="f.id" />
      </el-select>
      <el-form-item label="克数" style="margin-top:16px">
        <el-input-number v-model="addForm.quantity" :min="10" :max="1000" />
      </el-form-item>
      <el-form-item label="餐次">
        <el-select v-model="addForm.mealType" placeholder="选择">
          <el-option label="早餐" value="早餐" />
          <el-option label="午餐" value="午餐" />
          <el-option label="晚餐" value="晚餐" />
          <el-option label="加餐" value="加餐" />
        </el-select>
      </el-form-item>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="addItem">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import dayjs from 'dayjs'
import { getPlanByDate, generatePlan, updatePlan } from '@/api/dietPlan'
import { getFoodList } from '@/api/food'
import { ElMessage } from 'element-plus'
import type { DietPlan, DietPlanItem } from '@/api/dietPlan'
import type { Food } from '@/api/food'

const selectedDate = ref(dayjs().format('YYYY-MM-DD'))
const planType = ref('减肥')
const plan = ref<DietPlan | null>(null)
const addVisible = ref(false)
const totalMenuVisible = ref(false)
const foods = ref<Food[]>([])
const addForm = reactive({ foodId: 0, quantity: 100, mealType: '早餐' })

const mealOrder = ['早餐', '午餐', '晚餐', '加餐'] as const

const groupedTableData = computed(() => {
  const items = plan.value?.items || []
  const map: Record<(typeof mealOrder)[number], Array<{ item: DietPlanItem; index: number }>> = {} as any
  mealOrder.forEach(mt => {
    map[mt] = []
  })
  items.forEach((it, idx) => {
    const mt = (it.mealType || '早餐') as (typeof mealOrder)[number]
    if (map[mt]) map[mt].push({ item: it, index: idx })
  })
  return map
})

function itemsForMeal(mt: string): string[] {
  const rows = groupedTableData.value[mt as (typeof mealOrder)[number]] || []
  return rows.map(({ item }) => {
    const n = item.food?.name || '食材'
    const q = item.quantity ?? 0
    return `${n} ${q}g`
  })
}

const allMealLines = computed(() => {
  const out: string[] = []
  mealOrder.forEach(mt => {
    out.push(...itemsForMeal(mt))
  })
  return out
})

const makeImagePlaceholder = (name?: string) => {
  const t = (name || '食物').slice(0, 6)
  const hash = Array.from(t).reduce((acc, ch) => acc + ch.charCodeAt(0), 0)
  const hues = [140, 160, 190, 120, 60, 20]
  const hue = hues[hash % hues.length]
  const bg = `hsl(${hue}, 70%, 85%)`
  const fg = `hsl(${hue}, 55%, 30%)`
  const svg = `<svg xmlns='http://www.w3.org/2000/svg' width='240' height='180'><rect width='240' height='180' rx='14' fill='${bg}'/><text x='50%' y='52%' dominant-baseline='middle' text-anchor='middle' font-size='18' fill='${fg}' font-family='Arial, sans-serif'>${t}</text></svg>`
  return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svg)}`
}

const loadPlan = async () => {
  try {
    const r = await getPlanByDate(selectedDate.value)
    plan.value = (r as { data: DietPlan }).data
  } catch {
    plan.value = null
  }
}

const generate = async () => {
  try {
    const r = await generatePlan(selectedDate.value, planType.value)
    plan.value = (r as { data: DietPlan }).data
    ElMessage.success('生成成功')
  } catch (e: unknown) {
    ElMessage.error((e as Error).message)
  }
}

const loadFoods = async () => {
  const r = await getFoodList()
  foods.value = (r as { data: Food[] }).data
}

const showAdd = () => {
  addForm.foodId = 0
  addForm.quantity = 100
  addForm.mealType = '早餐'
  addVisible.value = true
}

const distinctFoodCountInMeal = (mealType: string) => {
  const items = plan.value?.items || []
  const ids = new Set(
    items
      .filter(i => (i.mealType || '早餐') === mealType)
      .map(i => i.food?.id ?? i.foodId)
      .filter((id): id is number => id != null)
  )
  return ids.size
}

const validateMealDiversity = (): boolean => {
  if (!plan.value) return false
  if (foods.value.length < 2) return true
  const mains = ['早餐', '午餐', '晚餐'] as const
  for (const mt of mains) {
    const mealItems = plan.value.items.filter(i => (i.mealType || '早餐') === mt)
    if (mealItems.length === 0) continue
    if (distinctFoodCountInMeal(mt) < 2) {
      ElMessage.warning(`${mt} 请至少搭配 2 种不同食材，以保证食物多样化。`)
      return false
    }
  }
  return true
}

const addItem = () => {
  if (!addForm.foodId || !plan.value) return
  const f = foods.value.find(x => x.id === addForm.foodId)
  if (!f) return
  const mealItems = plan.value.items.filter(i => (i.mealType || '早餐') === addForm.mealType)
  const already = mealItems.some(i => (i.food?.id ?? i.foodId) === f.id)
  if (already) {
    ElMessage.warning('该餐已包含此食材，请调整克数或选择其他食材以保持多样化。')
    return
  }
  const item: DietPlanItem = {
    food: f,
    foodId: f.id,
    quantity: addForm.quantity,
    mealType: addForm.mealType
  }
  plan.value.items = plan.value.items || []
  plan.value.items.push(item)
  addVisible.value = false
  ElMessage.success('已添加')
}

const removeItem = (index: number) => {
  if (plan.value?.items) plan.value.items.splice(index, 1)
}

const savePlan = async () => {
  if (!plan.value) return
  if (!validateMealDiversity()) return
  try {
    const r = await updatePlan(plan.value.id, {
      items: (plan.value.items || []).map(it => ({
        foodId: it.food?.id ?? it.foodId!,
        quantity: it.quantity,
        mealType: it.mealType
      }))
    })
    plan.value = (r as { data: DietPlan }).data
    ElMessage.success('保存成功')
  } catch (e: unknown) {
    ElMessage.error((e as Error).message)
  }
}

onMounted(async () => {
  await loadFoods()
  await loadPlan()
})
</script>

<style scoped>
.diet-plan {
  max-width: 1200px;
  margin: 0 auto;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}
.plan-content p {
  margin: 0;
  color: #666;
}
.diversity-hint {
  margin-top: 10px !important;
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}
.meal-groups {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.meal-section {
  background: rgba(255, 255, 255, 0.65);
  border: 1px solid rgba(46, 125, 92, 0.1);
  border-radius: 12px;
  padding: 12px 14px;
}
.meal-head {
  margin-bottom: 10px;
}
.meal-title {
  font-weight: 700;
  color: #1a5f4a;
  font-size: 15px;
}
.meal-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: stretch;
}
.food-chip {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  border-radius: 10px;
  background: #f6faf8;
  border: 1px solid rgba(26, 95, 74, 0.12);
  max-width: 100%;
}
.chip-img {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}
.chip-main {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}
.chip-name {
  font-weight: 600;
  font-size: 14px;
  color: #303133;
}
.chip-meta {
  font-size: 12px;
  color: #909399;
}
.meal-empty {
  font-size: 13px;
  color: #c0c4cc;
}
.plan-footer-actions {
  margin-top: 18px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}
.total-menu-tip {
  margin: 0 0 12px;
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}
.total-menu-card {
  padding: 16px;
  border-radius: 12px;
  background: linear-gradient(135deg, #f7fffb 0%, #eef8f4 100%);
  border: 1px solid rgba(26, 95, 74, 0.12);
}
.total-block {
  margin-bottom: 14px;
}
.total-block:last-of-type {
  margin-bottom: 0;
}
.total-block-title {
  font-weight: 700;
  color: #1a5f4a;
  margin-bottom: 8px;
  font-size: 14px;
}
.total-block-items {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.total-pill {
  display: inline-block;
  padding: 6px 12px;
  border-radius: 8px;
  background: #fff;
  border: 1px solid var(--el-border-color-lighter);
  font-size: 13px;
  color: #303133;
}
.total-pill--plain {
  background: rgba(255, 255, 255, 0.9);
}
.total-all-line {
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px dashed rgba(26, 95, 74, 0.2);
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}
.total-pill-wrap {
  display: inline;
}
</style>
