<template>
  <div class="profile">
    <el-row :gutter="20" class="profile-row">
      <el-col :xs="24" :md="8" class="profile-col">
        <el-card class="profile-panel" shadow="hover">
          <template #header>
            <span class="panel-title">基础信息</span>
          </template>
          <el-form class="profile-form" :model="form" label-width="100px" label-position="right">
            <el-form-item label="昵称"><el-input v-model="form.nickname" placeholder="昵称" clearable /></el-form-item>
            <el-form-item label="邮箱"><el-input v-model="form.email" placeholder="邮箱" clearable /></el-form-item>
            <el-form-item label="手机"><el-input v-model="form.phone" placeholder="手机号" clearable /></el-form-item>
            <el-form-item label="身高(cm)"><el-input-number v-model="form.height" :min="100" :max="250" controls-position="right" /></el-form-item>
            <el-form-item label="体重(kg)"><el-input-number v-model="form.weight" :min="30" :max="200" :step="0.1" controls-position="right" /></el-form-item>
            <el-form-item label="年龄"><el-input-number v-model="form.age" :min="10" :max="120" controls-position="right" /></el-form-item>
            <el-form-item label="性别">
              <el-select v-model="form.gender" placeholder="请选择" clearable>
                <el-option label="男" value="男" /><el-option label="女" value="女" />
              </el-select>
            </el-form-item>
            <el-form-item label="活动水平">
              <el-select v-model="form.activityLevel" placeholder="请选择" clearable>
                <el-option label="久坐" value="久坐" /><el-option label="轻度" value="轻度" />
                <el-option label="中度" value="中度" /><el-option label="高度" value="高度" /><el-option label="极高" value="极高" />
              </el-select>
            </el-form-item>
            <el-form-item class="form-actions"><el-button type="primary" @click="save">保存</el-button></el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8" class="profile-col">
        <el-card class="profile-panel" shadow="hover">
          <template #header>
            <span class="panel-title">健康档案</span>
          </template>
          <el-form class="profile-form" :model="healthForm" label-width="100px" label-position="right">
            <el-form-item label="健康目标">
              <el-select v-model="healthForm.healthGoal" placeholder="请选择" clearable>
                <el-option label="减肥" value="减肥" /><el-option label="增肌" value="增肌" />
                <el-option label="维持" value="维持" /><el-option label="控糖" value="控糖" />
              </el-select>
            </el-form-item>
            <el-form-item label="过敏食材"><el-input v-model="healthForm.allergyIngredients" placeholder="逗号分隔" clearable /></el-form-item>
            <el-form-item label="慢性疾病"><el-input v-model="healthForm.chronicDiseases" placeholder="如糖尿病、高血压，逗号分隔" clearable /></el-form-item>
            <el-form-item label="口味偏好">
              <el-select v-model="healthForm.tastePreference" placeholder="请选择" clearable>
                <el-option label="清淡" value="清淡" /><el-option label="微辣" value="微辣" /><el-option label="重辣" value="重辣" />
              </el-select>
            </el-form-item>
            <el-form-item label="食材偏好"><el-input v-model="healthForm.ingredientPreference" placeholder="逗号分隔" clearable /></el-form-item>
            <el-form-item class="form-actions"><el-button type="primary" @click="saveHealth">保存</el-button></el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8" class="profile-col">
        <el-card class="profile-panel profile-panel--metrics" shadow="hover">
          <template #header>
            <span class="panel-title">健康数据</span>
          </template>
          <div v-if="bmi > 0" class="metrics">
            <div class="metric-row">
              <span class="metric-label">BMI</span>
              <div class="metric-value-wrap">
                <strong class="metric-num">{{ bmi }}</strong>
                <span v-if="bmi < 18.5" class="metric-badge">偏瘦</span>
                <span v-else-if="bmi <= 24" class="metric-badge">正常</span>
                <span v-else class="metric-badge">偏胖</span>
              </div>
            </div>
            <div class="metric-row">
              <span class="metric-label">基础代谢 (BMR)</span>
              <div class="metric-value-wrap"><strong class="metric-num">{{ bmr }}</strong><span class="metric-unit">kcal/日</span></div>
            </div>
            <div class="metric-row">
              <span class="metric-label">每日热量需求</span>
              <div class="metric-value-wrap"><strong class="metric-num">{{ dailyCalorie }}</strong><span class="metric-unit">kcal</span></div>
            </div>
          </div>
          <el-empty v-else class="metrics-empty" description="请先在「基础信息」中填写身高、体重等，系统将自动计算各项健康指标" :image-size="72" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { updateUserInfo } from '@/api/user'
import { getHealthProfile, saveHealthProfile } from '@/api/healthProfile'
import { ElMessage } from 'element-plus'

const store = useUserStore()
const form = reactive({
  height: undefined as number | undefined,
  weight: undefined as number | undefined,
  age: undefined as number | undefined,
  gender: '' as string,
  activityLevel: '' as string,
  nickname: '' as string,
  email: '' as string,
  phone: '' as string
})
const healthForm = reactive({
  healthGoal: '' as string,
  allergyIngredients: '' as string,
  chronicDiseases: '' as string,
  tastePreference: '' as string,
  ingredientPreference: '' as string
})
const bmi = ref(0)
const bmr = ref(0)
const dailyCalorie = ref(0)

const load = async () => {
  await store.fetchUserInfo()
  const u = store.userInfo
  if (u) {
    form.height = u.height
    form.weight = u.weight
    form.age = u.age
    form.gender = u.gender ?? ''
    form.activityLevel = u.activityLevel ?? ''
    form.nickname = u.nickname ?? ''
    form.email = u.email ?? ''
    form.phone = u.phone ?? ''
    bmi.value = u.bmi ?? 0
    bmr.value = u.bmr ?? 0
    dailyCalorie.value = u.dailyCalorieNeed ?? 0
  }
  try {
    const hp = await getHealthProfile()
    const h = (hp as { data: typeof healthForm }).data
    if (h) {
      healthForm.healthGoal = h.healthGoal ?? ''
      healthForm.allergyIngredients = h.allergyIngredients ?? ''
      healthForm.chronicDiseases = h.chronicDiseases ?? ''
      healthForm.tastePreference = h.tastePreference ?? ''
      healthForm.ingredientPreference = h.ingredientPreference ?? ''
    }
  } catch {}
}

const save = async () => {
  try {
    const r = await updateUserInfo(form)
    const d = (r as { data: { bmi: number; bmr: number; dailyCalorieNeed: number } }).data
    bmi.value = d.bmi ?? 0
    bmr.value = d.bmr ?? 0
    dailyCalorie.value = d.dailyCalorieNeed ?? 0
    ElMessage.success('保存成功')
  } catch (e: unknown) {
    ElMessage.error((e as Error).message)
  }
}

const saveHealth = async () => {
  try {
    await saveHealthProfile(healthForm)
    ElMessage.success('保存成功')
  } catch (e: unknown) {
    ElMessage.error((e as Error).message)
  }
}

onMounted(load)
</script>

<style scoped>
.profile {
  max-width: 1200px;
  margin: 0 auto;
  padding-bottom: 24px;
}

.profile-row :deep(.el-col.profile-col) {
  display: flex;
  margin-bottom: 20px;
}

@media (min-width: 992px) {
  .profile-row :deep(.el-col.profile-col) {
    margin-bottom: 0;
  }
}

.profile-panel {
  flex: 1;
  width: 100%;
  display: flex;
  flex-direction: column;
  border-radius: 10px;
}

.profile-panel :deep(.el-card__header) {
  padding: 14px 20px;
  border-bottom: 1px solid var(--el-border-color-lighter);
  background: linear-gradient(135deg, #f7fffb 0%, #eef8f4 100%);
}

.profile-panel :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 20px;
}

.panel-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a5f4a;
}

.profile-form {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.profile-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.profile-form :deep(.el-input),
.profile-form :deep(.el-select),
.profile-form :deep(.el-input-number) {
  width: 100%;
}

.profile-form :deep(.el-input-number .el-input__wrapper) {
  width: 100%;
}

.profile-form .form-actions {
  margin-top: auto;
  margin-bottom: 0;
  padding-top: 8px;
}

.metrics {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 0;
}

.metric-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.metric-row:last-of-type {
  border-bottom: none;
}

.metric-label {
  flex: 0 0 110px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.metric-value-wrap {
  flex: 1;
  text-align: right;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 6px;
}

.metric-num {
  font-size: 18px;
  font-variant-numeric: tabular-nums;
  color: var(--el-text-color-primary);
}

.metric-unit {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.metric-badge {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 500;
  color: #1a5f4a;
  background: #e1f3d8;
}

.metrics-empty {
  flex: 1;
  margin: 8px 0;
  padding: 12px 0;
}

.metrics-empty :deep(.el-empty__description) {
  max-width: 260px;
  margin: 0 auto;
  line-height: 1.5;
  font-size: 13px;
}
</style>
