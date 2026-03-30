<template>
  <div class="nutrition">
    <el-card>
      <template #header><span>营养分析</span></template>
      <el-form inline>
        <el-form-item label="统计区间">
          <el-select v-model="days" @change="load">
            <el-option :value="7" label="7天" /><el-option :value="14" label="14天" /><el-option :value="30" label="30天" />
          </el-select>
          <span class="nutrition-days-hint">当前统计：<strong>近 {{ days }} 天</strong></span>
        </el-form-item>
      </el-form>
      <div v-if="targetCalorie > 0" class="progress-section">
        <h4>今日摄入进度</h4>
        <el-progress :percentage="Math.min(100, Math.round((todayCalorie / targetCalorie) * 100))" :stroke-width="20" />
        <p>{{ todayCalorie.toFixed(0) }} / {{ targetCalorie }} kcal</p>
      </div>
      <div ref="chartRef" style="height: 300px; margin-top: 16px; margin-bottom: 24px; min-width: 400px">
        <v-chart v-if="chartOption" :option="chartOption" autoresize />
      </div>
      <el-divider>营养素比例（最近一天）</el-divider>
      <div v-if="latest" class="nutrient-pie">
        <div ref="pieRef" style="height: 280px; min-width: 300px">
          <v-chart v-if="pieOption" :option="pieOption" autoresize />
        </div>
      </div>
      <el-empty v-else description="暂无摄入数据" />
    </el-card>
    <el-card style="margin-top:16px">
      <template #header>
        <div class="weight-header">
          <span>体重趋势</span>
          <div class="weight-actions">
            <el-date-picker v-model="weightDate" type="date" value-format="YYYY-MM-DD" size="small" style="width:140px" />
            <el-input-number v-model="weightInput" :min="30" :max="200" :step="0.1" placeholder="体重(kg)" size="small" style="width:120px" />
            <el-button type="primary" size="small" @click="addWeight">记录/修正</el-button>
          </div>
        </div>
      </template>
      <p class="weight-tip">同日期再次记录会自动覆盖，记录错误可重新输入后点击「记录/修正」或删除后重录</p>
      <el-table v-if="weightList.length > 0" :data="weightList" size="small" class="weight-table" max-height="180">
        <el-table-column prop="date" label="日期" width="120" />
        <el-table-column prop="weight" label="体重(kg)" width="100" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="editWeightRow(row)">修正</el-button>
            <el-button type="danger" size="small" link @click="delWeight(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="weightChartOption" style="height: 250px; margin-top: 16px">
        <v-chart :option="weightChartOption" autoresize />
      </div>
      <el-empty v-else description="暂无体重记录" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, PieChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import { getNutritionTrend } from '@/api/nutrition'
import { getWeightTrend, addWeight as apiAddWeight, deleteWeight } from '@/api/weight'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { DailyIntake } from '@/api/nutrition'
import type { WeightRecord } from '@/api/weight'
import { buildWeightChartYAxis } from '@/utils/weightChartAxis'

use([CanvasRenderer, LineChart, PieChart, GridComponent, TooltipComponent, LegendComponent])

const route = useRoute()
const days = ref(7)
const chartRef = ref<HTMLElement>()
const pieRef = ref<HTMLElement>()
const list = ref<DailyIntake[]>([])
const weightList = ref<WeightRecord[]>([])
const weightInput = ref<number | null>(null)
const weightDate = ref(dayjs().format('YYYY-MM-DD'))
const targetCalorie = ref(0)
const todayCalorie = ref(0)

const store = useUserStore()

const latest = computed(() => list.value[list.value.length - 1])

const chartOption = computed(() => {
  if (!list.value.length) return null
  const dates = list.value.map(x => x.date)
  const calories = list.value.map(x => x.totalCalorie)
  return {
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: dates },
    yAxis: { type: 'value', name: '热量(kcal)' },
    series: [{ name: '热量', type: 'line', data: calories, smooth: true, areaStyle: {} }]
  }
})

const pieOption = computed(() => {
  const l = latest.value
  if (!l) return null
  const pro = l.totalProtein * 4
  const fat = l.totalFat * 9
  const carb = l.totalCarbohydrate * 4
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} kcal ({d}%)' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: Math.round(pro), name: '蛋白质' },
        { value: Math.round(fat), name: '脂肪' },
        { value: Math.round(carb), name: '碳水' }
      ]
    }]
  }
})

const weightChartOption = computed(() => {
  if (!weightList.value.length) return null
  const dates = weightList.value.map(x => x.date).reverse()
  const weights = weightList.value.map(x => x.weight).reverse()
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
    grid: { left: 52, right: 16, top: 28, bottom: 28 },
    xAxis: { type: 'category', data: dates, boundaryGap: false },
    yAxis: buildWeightChartYAxis('体重(kg)', weights),
    series: [
      {
        name: '体重',
        type: 'line',
        data: weights,
        smooth: true,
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

const load = async () => {
  try {
    const r = await getNutritionTrend(days.value)
    list.value = (r as { data: DailyIntake[] }).data || []
    const today = list.value.find(x => x.date === dayjs().format('YYYY-MM-DD'))
    todayCalorie.value = today?.totalCalorie ?? 0
  } catch {
    list.value = []
    todayCalorie.value = 0
  }
}

const loadWeight = async () => {
  try {
    const end = dayjs()
    const start = end.subtract(Math.max(days.value, 30), 'day')
    const r = await getWeightTrend(start.format('YYYY-MM-DD'), end.format('YYYY-MM-DD'))
    weightList.value = ((r as { data: WeightRecord[] }).data || []).reverse()
  } catch {
    weightList.value = []
  }
}

const addWeight = async () => {
  if (weightInput.value == null) return
  try {
    await apiAddWeight(weightDate.value || dayjs().format('YYYY-MM-DD'), weightInput.value)
    ElMessage.success('已记录（同日期会覆盖）')
    loadWeight()
  } catch (e: unknown) {
    ElMessage.error((e as Error).message)
  }
}

const editWeightRow = (row: WeightRecord) => {
  weightDate.value = row.date
  weightInput.value = row.weight
}

const delWeight = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定删除该条体重记录？', '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteWeight(id)
    ElMessage.success('已删除')
    loadWeight()
  } catch (e: unknown) {
    ElMessage.error((e as Error).message)
  }
}

onMounted(async () => {
  await store.fetchUserInfo()
  targetCalorie.value = store.userInfo?.dailyCalorieNeed ?? 0
  load()
  loadWeight()
  await nextTick()
  if (route.query.focus === 'weight') {
    document.querySelector('.weight-header')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
})
</script>

<style scoped>
.nutrition {
  max-width: 1200px;
  margin: 0 auto;
}
.progress-section { margin: 16px 0; }
.progress-section h4 { margin-bottom: 8px; }
.header { display: flex; align-items: center; gap: 12px; }
.weight-header { display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; }
.weight-actions { display: flex; align-items: center; gap: 8px; }
.weight-tip { font-size: 12px; color: #909399; margin: 0 0 12px 0; }
.weight-table { margin-bottom: 8px; }
.nutrition-days-hint {
  margin-left: 14px;
  font-size: 13px;
  color: #606266;
}
</style>
