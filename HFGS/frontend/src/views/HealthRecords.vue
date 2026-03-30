<template>
  <div class="health-page">
    <section class="hr-hero">
      <div class="hr-hero__glow" aria-hidden="true" />
      <div class="hr-hero__inner">
        <div class="hr-hero__badge">Wellness · 数据中心</div>
        <h1 class="hr-hero__title">健康记录</h1>
        <p class="hr-hero__sub">追踪身体指标、运动与睡眠，让每一份数据都成为更好的自己。</p>
      </div>
    </section>

    <section class="hr-stats" aria-label="数据概览">
      <div class="hr-stat hr-stat--body">
        <div class="hr-stat__icon-wrap">
          <el-icon class="hr-stat__icon"><TrendCharts /></el-icon>
        </div>
        <div class="hr-stat__text">
          <span class="hr-stat__label">最近体重</span>
          <span class="hr-stat__value">{{ latestWeight != null ? `${latestWeight} kg` : '—' }}</span>
          <span class="hr-stat__hint">{{ latestBodyDate || '暂无身体指标' }}</span>
        </div>
      </div>
      <div class="hr-stat hr-stat--ex">
        <div class="hr-stat__icon-wrap">
          <el-icon class="hr-stat__icon"><Bicycle /></el-icon>
        </div>
        <div class="hr-stat__text">
          <span class="hr-stat__label">近7日运动</span>
          <span class="hr-stat__value">{{ exLast7Min }} 分钟</span>
          <span class="hr-stat__hint">累计运动时长</span>
        </div>
      </div>
      <div class="hr-stat hr-stat--sleep">
        <div class="hr-stat__icon-wrap">
          <el-icon class="hr-stat__icon"><Moon /></el-icon>
        </div>
        <div class="hr-stat__text">
          <span class="hr-stat__label">睡眠均值</span>
          <span class="hr-stat__value">{{ sleepRecentAvg != null ? `${sleepRecentAvg} h` : '—' }}</span>
          <span class="hr-stat__hint">近7条记录平均</span>
        </div>
      </div>
    </section>

    <section class="hr-panel">
      <div class="hr-seg" role="tablist">
        <button
          type="button"
          role="tab"
          :aria-selected="tab === 'body'"
          class="hr-seg__btn"
          :class="{ 'is-active': tab === 'body' }"
          @click="tab = 'body'"
        >
          <el-icon><TrendCharts /></el-icon>
          身体指标
        </button>
        <button
          type="button"
          role="tab"
          :aria-selected="tab === 'exercise'"
          class="hr-seg__btn"
          :class="{ 'is-active': tab === 'exercise' }"
          @click="tab = 'exercise'"
        >
          <el-icon><Bicycle /></el-icon>
          运动
        </button>
        <button
          type="button"
          role="tab"
          :aria-selected="tab === 'sleep'"
          class="hr-seg__btn"
          :class="{ 'is-active': tab === 'sleep' }"
          @click="tab = 'sleep'"
        >
          <el-icon><Moon /></el-icon>
          睡眠
        </button>
      </div>

      <div v-show="tab === 'body'" class="hr-tab-pane">
        <div class="hr-toolbar">
          <span class="hr-toolbar__title">身体指标明细</span>
          <el-button type="primary" class="hr-btn-glow hr-btn-glow--emerald" @click="openBody()">
            <el-icon class="mr-4"><Plus /></el-icon>
            新增记录
          </el-button>
        </div>
        <div class="hr-table-wrap">
          <el-table :data="bodyList" class="hr-table" size="small" stripe empty-text="暂无数据，点击上方新增">
            <el-table-column prop="recordDate" label="日期" width="118" />
            <el-table-column label="血压" width="120">
              <template #default="{ row }">{{ row.systolic ?? '—' }}/{{ row.diastolic ?? '—' }}</template>
            </el-table-column>
            <el-table-column prop="bloodSugar" label="血糖" width="80" />
            <el-table-column prop="heartRate" label="心率" width="80" />
            <el-table-column prop="weight" label="体重" width="80" />
            <el-table-column prop="note" label="备注" min-width="120" show-overflow-tooltip />
            <el-table-column label="操作" width="140" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="openBody(row)">编辑</el-button>
                <el-button link type="danger" size="small" @click="delBody(row.id!)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>

      <div v-show="tab === 'exercise'" class="hr-tab-pane">
        <div class="hr-toolbar">
          <span class="hr-toolbar__title">运动记录</span>
          <el-button type="primary" class="hr-btn-glow hr-btn-glow--amber" @click="openEx()">
            <el-icon class="mr-4"><Plus /></el-icon>
            新增记录
          </el-button>
        </div>
        <div class="hr-table-wrap">
          <el-table :data="exList" class="hr-table" size="small" stripe empty-text="暂无数据">
            <el-table-column prop="recordDate" label="日期" width="118" />
            <el-table-column prop="activityName" label="运动" />
            <el-table-column prop="durationMinutes" label="时长(分)" width="100" />
            <el-table-column prop="calories" label="消耗(kcal)" width="100" />
            <el-table-column prop="note" label="备注" min-width="100" show-overflow-tooltip />
            <el-table-column label="操作" width="140" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="openEx(row)">编辑</el-button>
                <el-button link type="danger" size="small" @click="delEx(row.id!)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>

      <div v-show="tab === 'sleep'" class="hr-tab-pane">
        <div class="hr-toolbar">
          <span class="hr-toolbar__title">睡眠记录</span>
          <el-button type="primary" class="hr-btn-glow hr-btn-glow--violet" @click="openSleep()">
            <el-icon class="mr-4"><Plus /></el-icon>
            新增记录
          </el-button>
        </div>
        <div class="hr-table-wrap">
          <el-table :data="sleepList" class="hr-table" size="small" stripe empty-text="暂无数据">
            <el-table-column prop="recordDate" label="日期" width="118" />
            <el-table-column prop="sleepHours" label="睡眠(小时)" width="110" />
            <el-table-column label="质量" width="120">
              <template #default="{ row }">
                <span class="hr-stars" :title="String(row.quality ?? '')">
                  <span v-for="n in 5" :key="n" class="hr-star" :class="{ 'is-on': n <= (row.quality ?? 0) }">★</span>
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="note" label="备注" min-width="120" show-overflow-tooltip />
            <el-table-column label="操作" width="140" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="openSleep(row)">编辑</el-button>
                <el-button link type="danger" size="small" @click="delSleep(row.id!)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </section>

    <el-dialog v-model="bodyDlg" title="身体指标" width="480px" class="hr-dialog" align-center destroy-on-close>
      <el-form label-width="100px">
        <el-form-item label="日期"><el-date-picker v-model="bodyForm.recordDate" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
        <el-form-item label="收缩压"><el-input-number v-model="bodyForm.systolic" :min="0" /></el-form-item>
        <el-form-item label="舒张压"><el-input-number v-model="bodyForm.diastolic" :min="0" /></el-form-item>
        <el-form-item label="血糖"><el-input-number v-model="bodyForm.bloodSugar" :min="0" :step="0.1" /></el-form-item>
        <el-form-item label="心率"><el-input-number v-model="bodyForm.heartRate" :min="0" /></el-form-item>
        <el-form-item label="体重"><el-input-number v-model="bodyForm.weight" :min="0" :step="0.1" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="bodyForm.note" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bodyDlg = false">取消</el-button>
        <el-button type="primary" @click="saveBody">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="exDlg" title="运动记录" width="480px" class="hr-dialog" align-center destroy-on-close>
      <el-form label-width="100px">
        <el-form-item label="日期"><el-date-picker v-model="exForm.recordDate" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
        <el-form-item label="运动项目"><el-input v-model="exForm.activityName" /></el-form-item>
        <el-form-item label="时长(分)"><el-input-number v-model="exForm.durationMinutes" :min="0" /></el-form-item>
        <el-form-item label="消耗热量"><el-input-number v-model="exForm.calories" :min="0" :step="0.1" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="exForm.note" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="exDlg = false">取消</el-button>
        <el-button type="primary" @click="saveEx">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="sleepDlg" title="睡眠记录" width="480px" class="hr-dialog" align-center destroy-on-close>
      <el-form label-width="100px">
        <el-form-item label="日期"><el-date-picker v-model="sleepForm.recordDate" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
        <el-form-item label="睡眠时长"><el-input-number v-model="sleepForm.sleepHours" :min="0" :max="24" :step="0.5" /></el-form-item>
        <el-form-item label="质量(1-5)"><el-input-number v-model="sleepForm.quality" :min="1" :max="5" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="sleepForm.note" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sleepDlg = false">取消</el-button>
        <el-button type="primary" @click="saveSleep">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import dayjs from 'dayjs'
import { TrendCharts, Bicycle, Moon, Plus } from '@element-plus/icons-vue'
import {
  getBodyMetrics,
  saveBodyMetric,
  deleteBodyMetric,
  getExerciseRecords,
  saveExerciseRecord,
  deleteExerciseRecord,
  getSleepRecords,
  saveSleepRecord,
  deleteSleepRecord,
  type BodyMetricRecord,
  type ExerciseRecord,
  type SleepRecord
} from '@/api/healthRecords'
import { ElMessage, ElMessageBox } from 'element-plus'

const tab = ref<'body' | 'exercise' | 'sleep'>('body')
const bodyList = ref<BodyMetricRecord[]>([])
const exList = ref<ExerciseRecord[]>([])
const sleepList = ref<SleepRecord[]>([])

const sortedBody = computed(() =>
  [...bodyList.value].sort((a, b) => dayjs(b.recordDate).valueOf() - dayjs(a.recordDate).valueOf())
)
const latestWeight = computed(() => sortedBody.value[0]?.weight)
const latestBodyDate = computed(() => {
  const d = sortedBody.value[0]?.recordDate
  return d ? dayjs(d).format('YYYY-MM-DD') : ''
})

const exLast7Min = computed(() => {
  const cutoff = dayjs().subtract(7, 'day').startOf('day')
  return exList.value
    .filter(e => dayjs(e.recordDate).isAfter(cutoff) || dayjs(e.recordDate).isSame(cutoff, 'day'))
    .reduce((s, e) => s + (e.durationMinutes ?? 0), 0)
})

const sleepRecentAvg = computed(() => {
  const sorted = [...sleepList.value].sort((a, b) => dayjs(b.recordDate).valueOf() - dayjs(a.recordDate).valueOf())
  const slice = sorted.slice(0, 7)
  if (!slice.length) return null
  const sum = slice.reduce((s, r) => s + (r.sleepHours ?? 0), 0)
  return (sum / slice.length).toFixed(1)
})

const bodyDlg = ref(false)
const bodyForm = reactive<BodyMetricRecord>({
  id: undefined,
  recordDate: dayjs().format('YYYY-MM-DD'),
  systolic: undefined,
  diastolic: undefined,
  bloodSugar: undefined,
  heartRate: undefined,
  weight: undefined,
  note: ''
})

const exDlg = ref(false)
const exForm = reactive<ExerciseRecord>({
  id: undefined,
  recordDate: dayjs().format('YYYY-MM-DD'),
  activityName: '',
  durationMinutes: 30,
  calories: undefined,
  note: ''
})

const sleepDlg = ref(false)
const sleepForm = reactive<SleepRecord>({
  id: undefined,
  recordDate: dayjs().format('YYYY-MM-DD'),
  sleepHours: 7,
  quality: 3,
  note: ''
})

const loadAll = async () => {
  const [b, e, s] = await Promise.all([getBodyMetrics(), getExerciseRecords(), getSleepRecords()])
  bodyList.value = (b as { data: BodyMetricRecord[] }).data || []
  exList.value = (e as { data: ExerciseRecord[] }).data || []
  sleepList.value = (s as { data: SleepRecord[] }).data || []
}

const openBody = (row?: BodyMetricRecord) => {
  if (row) {
    Object.assign(bodyForm, row)
  } else {
    bodyForm.id = undefined
    bodyForm.recordDate = dayjs().format('YYYY-MM-DD')
    bodyForm.systolic = undefined
    bodyForm.diastolic = undefined
    bodyForm.bloodSugar = undefined
    bodyForm.heartRate = undefined
    bodyForm.weight = undefined
    bodyForm.note = ''
  }
  bodyDlg.value = true
}

const saveBody = async () => {
  await saveBodyMetric({ ...bodyForm })
  ElMessage.success('已保存')
  bodyDlg.value = false
  loadAll()
}

const delBody = async (id: number) => {
  await ElMessageBox.confirm('确定删除？')
  await deleteBodyMetric(id)
  ElMessage.success('已删除')
  loadAll()
}

const openEx = (row?: ExerciseRecord) => {
  if (row) Object.assign(exForm, row)
  else {
    exForm.id = undefined
    exForm.recordDate = dayjs().format('YYYY-MM-DD')
    exForm.activityName = ''
    exForm.durationMinutes = 30
    exForm.calories = undefined
    exForm.note = ''
  }
  exDlg.value = true
}

const saveEx = async () => {
  await saveExerciseRecord({ ...exForm })
  ElMessage.success('已保存')
  exDlg.value = false
  loadAll()
}

const delEx = async (id: number) => {
  await ElMessageBox.confirm('确定删除？')
  await deleteExerciseRecord(id)
  ElMessage.success('已删除')
  loadAll()
}

const openSleep = (row?: SleepRecord) => {
  if (row) Object.assign(sleepForm, row)
  else {
    sleepForm.id = undefined
    sleepForm.recordDate = dayjs().format('YYYY-MM-DD')
    sleepForm.sleepHours = 7
    sleepForm.quality = 3
    sleepForm.note = ''
  }
  sleepDlg.value = true
}

const saveSleep = async () => {
  await saveSleepRecord({ ...sleepForm })
  ElMessage.success('已保存')
  sleepDlg.value = false
  loadAll()
}

const delSleep = async (id: number) => {
  await ElMessageBox.confirm('确定删除？')
  await deleteSleepRecord(id)
  ElMessage.success('已删除')
  loadAll()
}

onMounted(loadAll)
</script>

<style scoped>
.mr-4 {
  margin-right: 4px;
  vertical-align: middle;
}

.health-page {
  max-width: 1100px;
  margin: 0 auto;
  padding-bottom: 32px;
}

/* Hero */
.hr-hero {
  position: relative;
  border-radius: 20px;
  padding: 36px 40px 40px;
  margin-bottom: 24px;
  overflow: hidden;
  background: linear-gradient(135deg, #0d4a3c 0%, #1a6b52 35%, #2d8a6e 70%, #3daf8a 100%);
  box-shadow:
    0 4px 24px rgba(13, 74, 60, 0.35),
    0 0 0 1px rgba(255, 255, 255, 0.08) inset;
}
.hr-hero__glow {
  position: absolute;
  inset: -40% -20% auto auto;
  width: 70%;
  height: 120%;
  background: radial-gradient(ellipse at center, rgba(255, 255, 255, 0.22) 0%, transparent 65%);
  pointer-events: none;
}
.hr-hero__inner {
  position: relative;
  z-index: 1;
}
.hr-hero__badge {
  display: inline-block;
  font-size: 12px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: rgba(255, 255, 255, 0.75);
  margin-bottom: 10px;
  padding: 4px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.2);
}
.hr-hero__title {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 0.04em;
  text-shadow: 0 2px 16px rgba(0, 0, 0, 0.15);
}
.hr-hero__sub {
  margin: 12px 0 0;
  max-width: 520px;
  font-size: 14px;
  line-height: 1.65;
  color: rgba(255, 255, 255, 0.88);
}

/* Stats */
.hr-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}
@media (max-width: 900px) {
  .hr-stats {
    grid-template-columns: 1fr;
  }
}
.hr-stat {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 22px;
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.65);
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.95) 0%, rgba(248, 252, 250, 0.98) 100%);
  box-shadow:
    0 8px 28px rgba(26, 95, 74, 0.1),
    0 1px 0 rgba(255, 255, 255, 0.8) inset;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.hr-stat:hover {
  transform: translateY(-2px);
  box-shadow:
    0 12px 36px rgba(26, 95, 74, 0.14),
    0 1px 0 rgba(255, 255, 255, 0.9) inset;
}
.hr-stat__icon-wrap {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.hr-stat--body .hr-stat__icon-wrap {
  background: linear-gradient(145deg, #e8f5f0, #c5eadc);
  color: #1a5f4a;
}
.hr-stat--ex .hr-stat__icon-wrap {
  background: linear-gradient(145deg, #fff4e6, #ffe0b8);
  color: #c45c00;
}
.hr-stat--sleep .hr-stat__icon-wrap {
  background: linear-gradient(145deg, #ede7ff, #d4c4ff);
  color: #5c4d9d;
}
.hr-stat__icon {
  font-size: 26px;
}
.hr-stat__text {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}
.hr-stat__label {
  font-size: 12px;
  color: #909399;
  letter-spacing: 0.02em;
}
.hr-stat__value {
  font-size: 22px;
  font-weight: 700;
  color: #303133;
  letter-spacing: 0.02em;
}
.hr-stat__hint {
  font-size: 12px;
  color: #c0c4cc;
}

/* Panel + segmented control */
.hr-panel {
  background: linear-gradient(180deg, #ffffff 0%, #f9fcfa 100%);
  border-radius: 20px;
  border: 1px solid rgba(26, 95, 74, 0.1);
  box-shadow: 0 4px 32px rgba(26, 95, 74, 0.08);
  padding: 8px 8px 20px;
}
.hr-seg {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  padding: 12px 12px 8px;
}
.hr-seg__btn {
  flex: 1;
  min-width: 140px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 14px 18px;
  font-size: 15px;
  font-weight: 600;
  color: #606266;
  border: none;
  border-radius: 12px;
  cursor: pointer;
  background: rgba(246, 250, 248, 0.9);
  border: 1px solid rgba(26, 95, 74, 0.08);
  transition:
    background 0.2s,
    color 0.2s,
    box-shadow 0.2s,
    transform 0.15s;
}
.hr-seg__btn:hover {
  background: #eef6f2;
  color: #1a5f4a;
}
.hr-seg__btn.is-active {
  color: #fff;
  background: linear-gradient(135deg, #1a6b52 0%, #2a9575 100%);
  border-color: transparent;
  box-shadow: 0 6px 20px rgba(26, 107, 82, 0.35);
}
.hr-seg__btn.is-active .el-icon {
  color: inherit;
}

.hr-tab-pane {
  padding: 8px 16px 0;
  animation: hr-fade 0.25s ease;
}
@keyframes hr-fade {
  from {
    opacity: 0;
    transform: translateY(4px);
  }
  to {
    opacity: 1;
    transform: none;
  }
}

.hr-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 14px;
  padding: 4px 0;
}
.hr-toolbar__title {
  font-size: 16px;
  font-weight: 700;
  color: #1a5f4a;
  letter-spacing: 0.03em;
}

.hr-btn-glow {
  border: none;
}
.hr-btn-glow--emerald {
  background: linear-gradient(135deg, #1a6b52 0%, #2a9575 100%) !important;
  border-color: transparent !important;
  box-shadow: 0 4px 14px rgba(26, 107, 82, 0.35);
}
.hr-btn-glow--emerald:hover {
  filter: brightness(1.06);
}
.hr-btn-glow--amber {
  background: linear-gradient(135deg, #e6a23c 0%, #f0b85c 100%);
  box-shadow: 0 4px 14px rgba(230, 162, 60, 0.4);
}
.hr-btn-glow--amber:hover {
  filter: brightness(1.05);
}
.hr-btn-glow--violet {
  background: linear-gradient(135deg, #7c6cf0 0%, #9b8af5 100%);
  box-shadow: 0 4px 14px rgba(124, 108, 240, 0.4);
}
.hr-btn-glow--violet:hover {
  filter: brightness(1.05);
}

.hr-table-wrap {
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid rgba(26, 95, 74, 0.08);
  background: #fff;
}

.hr-stars {
  letter-spacing: 2px;
  font-size: 14px;
}
.hr-star {
  color: #e4e7ed;
}
.hr-star.is-on {
  color: #f7ba2a;
  text-shadow: 0 0 8px rgba(247, 186, 42, 0.45);
}
</style>

<style scoped>
/* Table header polish (Element Plus) */
:deep(.hr-table .el-table__header-wrapper th) {
  background: linear-gradient(180deg, #f2faf7 0%, #e5f4ed 100%) !important;
  color: #1a5f4a;
  font-weight: 600;
  font-size: 13px;
}
:deep(.hr-table .el-table__row:hover > td) {
  background-color: rgba(232, 245, 239, 0.55) !important;
}
</style>

<style>
/* Dialog: teleported to body, unscoped */
.hr-dialog.el-dialog {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 24px 48px rgba(26, 95, 74, 0.18);
}
.hr-dialog .el-dialog__header {
  padding: 18px 20px 12px;
  margin: 0;
  background: linear-gradient(180deg, #f6fbf9 0%, #fff 100%);
  border-bottom: 1px solid rgba(26, 95, 74, 0.08);
}
.hr-dialog .el-dialog__title {
  font-weight: 700;
  font-size: 17px;
  color: #1a5f4a;
}
</style>
