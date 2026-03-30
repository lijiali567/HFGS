<template>
  <div class="admin">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="用户管理" name="users">
        <div style="margin-bottom:16px">
          <el-button type="primary" @click="showAddUser">添加用户</el-button>
        </div>
        <el-table :data="users" style="width:100%">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column label="头像" width="72" align="center">
            <template #default="{ row }">
              <el-avatar :size="36" :src="row.avatar || undefined">{{ row.username?.charAt(0)?.toUpperCase() }}</el-avatar>
            </template>
          </el-table-column>
          <el-table-column prop="username" label="用户名" />
          <el-table-column prop="phone" label="手机号" width="120" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'">{{ row.status === 'ACTIVE' ? '启用' : '禁用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="role" label="角色" width="80" />
          <el-table-column label="操作" width="260">
            <template #default="{ row }">
              <el-button size="small" @click="editUser(row)">编辑</el-button>
              <el-button size="small" :type="row.status === 'ACTIVE' ? 'warning' : 'success'" @click="toggleStatus(row)">
                {{ row.status === 'ACTIVE' ? '禁用' : '启用' }}
              </el-button>
              <el-button v-if="row.role !== 'ADMIN'" type="danger" size="small" @click="delUser(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-dialog v-model="userDialogVisible" :title="editingUser ? '编辑用户' : '添加用户'" width="480px">
          <el-form :model="userForm" label-width="90px">
            <el-form-item label="用户名" required>
              <el-input v-model="userForm.username" :disabled="!!editingUser" />
            </el-form-item>
            <el-form-item v-if="!editingUser" label="密码" required>
              <el-input v-model="userForm.password" type="password" show-password />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="userForm.email" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="userForm.phone" />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="userForm.status">
                <el-option label="启用" value="ACTIVE" />
                <el-option label="禁用" value="DISABLED" />
              </el-select>
            </el-form-item>
            <el-form-item label="角色">
              <el-select v-model="userForm.role">
                <el-option label="普通用户" value="USER" />
                <el-option label="管理员" value="ADMIN" />
              </el-select>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="userDialogVisible=false">取消</el-button>
            <el-button type="primary" @click="saveUser">保存</el-button>
          </template>
        </el-dialog>
      </el-tab-pane>
      <el-tab-pane label="食物管理" name="foods">
        <div style="margin-bottom:16px">
          <el-input v-model="foodSearch" placeholder="搜索食物" style="width:200px" @keyup.enter="loadFoods" />
          <el-button type="primary" style="margin-left:8px" @click="loadFoods">搜索</el-button>
          <el-button @click="showAddFood">添加食物</el-button>
        </div>
        <el-table :data="adminFoods" style="width:100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="calorie" label="热量" width="100" />
          <el-table-column prop="protein" label="蛋白质" width="100" />
          <el-table-column prop="fat" label="脂肪" width="100" />
          <el-table-column prop="carbohydrate" label="碳水" width="100" />
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button size="small" @click="editFood(row)">编辑</el-button>
              <el-button type="danger" size="small" @click="delFood(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-dialog v-model="foodDialogVisible" :title="editingFood ? '编辑食物' : '添加食物'" width="500px">
          <el-form :model="foodForm" label-width="100px">
            <el-form-item label="名称">
              <el-input v-model="foodForm.name" />
            </el-form-item>
            <el-form-item label="热量(100g)">
              <el-input-number v-model="foodForm.calorie" :min="0" />
            </el-form-item>
            <el-form-item label="蛋白质(100g)">
              <el-input-number v-model="foodForm.protein" :min="0" />
            </el-form-item>
            <el-form-item label="脂肪(100g)">
              <el-input-number v-model="foodForm.fat" :min="0" />
            </el-form-item>
            <el-form-item label="碳水(100g)">
              <el-input-number v-model="foodForm.carbohydrate" :min="0" />
            </el-form-item>
            <el-form-item label="分类">
              <el-select v-model="foodForm.category" placeholder="选择分类" style="width:100%" clearable>
                <el-option v-for="c in foodCategoryOptions" :key="c" :label="c" :value="c" />
              </el-select>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="foodDialogVisible=false">取消</el-button>
            <el-button type="primary" @click="saveFood">保存</el-button>
          </template>
        </el-dialog>
      </el-tab-pane>
      <el-tab-pane label="食谱管理" name="recipes">
        <div class="recipe-toolbar">
          <el-button type="primary" @click="showAddRecipe">添加食谱</el-button>
        </div>
        <el-table :data="recipes" style="width:100%" stripe>
          <el-table-column prop="id" label="ID" width="60" align="center" />
          <el-table-column prop="name" label="名称" min-width="140" />
          <el-table-column prop="mealType" label="餐段" width="80" align="center" />
          <el-table-column prop="dietType" label="类型" width="100" align="center" />
          <el-table-column prop="calorie" label="热量" width="70" align="center">
            <template #default="{ row }">{{ row.calorie ?? 0 }} kcal</template>
          </el-table-column>
          <el-table-column prop="protein" label="蛋白" width="70" align="center" />
          <el-table-column prop="fat" label="脂肪" width="70" align="center" />
          <el-table-column prop="carbohydrate" label="碳水" width="70" align="center" />
          <el-table-column label="操作" width="140" align="center" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="primary" link @click="editRecipe(row)">编辑</el-button>
              <el-button size="small" type="danger" link @click="delRecipe(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-dialog v-model="recipeDialogVisible" :title="editingRecipe ? '编辑食谱' : '添加食谱'" width="920px" class="recipe-dialog">
          <el-form :model="recipeForm" label-width="88px" class="recipe-form">
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="食谱名称" required>
                  <el-input v-model="recipeForm.name" placeholder="请输入食谱名称" clearable />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="餐段">
                  <el-select v-model="recipeForm.mealType" placeholder="请选择" style="width:100%">
                    <el-option label="早餐" value="早餐" />
                    <el-option label="午餐" value="午餐" />
                    <el-option label="晚餐" value="晚餐" />
                    <el-option label="加餐" value="加餐" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="10">
                <el-form-item label="饮食类型">
                  <el-select v-model="recipeForm.dietType" placeholder="选择饮食类型" style="width:100%" clearable filterable allow-create default-first-option>
                    <el-option v-for="d in dietTypeOptions" :key="d" :label="d" :value="d" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="7">
                <el-form-item label="烹饪时间">
                  <el-input-number v-model="recipeForm.cookTime" :min="0" :max="300" controls-position="right" class="cook-time-input" />
                </el-form-item>
              </el-col>
              <el-col :span="7">
                <el-form-item label="难度">
                  <el-select v-model="recipeForm.difficulty" placeholder="选择" style="width:100%">
                    <el-option label="简单" value="简单" />
                    <el-option label="中等" value="中等" />
                    <el-option label="困难" value="困难" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>

            <el-divider content-position="left">食谱图片</el-divider>
            <div v-if="isAdmin" class="recipe-image-uploader">
              <div class="recipe-image-preview">
                <el-image
                  style="width:160px;height:120px;"
                  :src="recipeImagePreviewUrl || normalizeImageUrl(recipeForm.imageUrl) || makeImagePlaceholder(recipeForm.name)"
                  fit="cover"
                />
              </div>
              <div class="recipe-image-actions">
                <input ref="recipeFileInput" type="file" accept="image/*" class="hidden-file" @change="onPickRecipeImage" />
                <el-button type="primary" @click="pickRecipeImage">上传图片</el-button>
                <div class="recipe-image-hint" v-if="selectedRecipeImageFile">已选择：{{ selectedRecipeImageFile.name }}</div>
                <div class="recipe-image-hint" v-else>支持 JPG/PNG/GIF 等图片</div>
              </div>
            </div>

            <el-divider content-position="left">食材与营养（从食材库选择自动计算）</el-divider>
            <div class="ingredient-add">
              <el-select v-model="ingredientAdd.foodId" filterable placeholder="选择食材" style="width:200px" @focus="ensureFoodsLoaded">
                <el-option v-for="f in allFoods" :key="f.id" :label="`${f.name} (${f.calorie}kcal/100g)`" :value="f.id" />
              </el-select>
              <el-input-number v-model="ingredientAdd.quantity" :min="1" :max="5000" placeholder="克数" style="width:120px" />
              <el-button type="primary" @click="addIngredient">添加</el-button>
            </div>
            <el-table :data="ingredientList" size="small" class="ingredient-table" max-height="160">
              <el-table-column prop="foodName" label="食材" min-width="120" />
              <el-table-column prop="quantity" label="克数" width="80" align="center" />
              <el-table-column prop="calorie" label="热量" width="75" align="center">
                <template #default="{ row }">{{ row.calorie.toFixed(0) }}</template>
              </el-table-column>
              <el-table-column prop="protein" label="蛋白" width="65" align="center">
                <template #default="{ row }">{{ row.protein.toFixed(1) }}</template>
              </el-table-column>
              <el-table-column prop="fat" label="脂肪" width="65" align="center">
                <template #default="{ row }">{{ row.fat.toFixed(1) }}</template>
              </el-table-column>
              <el-table-column prop="carbohydrate" label="碳水" width="65" align="center">
                <template #default="{ row }">{{ row.carbohydrate.toFixed(1) }}</template>
              </el-table-column>
              <el-table-column label="" width="50" align="center">
                <template #default="{ $index }">
                  <el-button type="danger" size="small" link @click="removeIngredient($index)">删</el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="nutrition-summary">
              <span>合计：</span>
              <el-tag>热量 {{ recipeForm.calorie.toFixed(0) }} kcal</el-tag>
              <el-tag type="success">蛋白 {{ recipeForm.protein.toFixed(1) }}g</el-tag>
              <el-tag type="warning">脂肪 {{ recipeForm.fat.toFixed(1) }}g</el-tag>
              <el-tag type="info">碳水 {{ recipeForm.carbohydrate.toFixed(1) }}g</el-tag>
            </div>

            <el-divider content-position="left">烹饪步骤</el-divider>
            <el-form-item label="步骤说明">
              <el-input v-model="recipeForm.steps" type="textarea" :rows="4" placeholder="请输入烹饪步骤，如：1. 将鸡蛋打散..." />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="recipeDialogVisible=false">取消</el-button>
            <el-button type="primary" @click="saveRecipe">保存</el-button>
          </template>
        </el-dialog>
      </el-tab-pane>
      <el-tab-pane label="论坛管理" name="forum">
        <el-button type="primary" @click="loadForumPosts">刷新列表</el-button>
        <el-table :data="forumPosts" style="margin-top:12px" size="small">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
          <el-table-column prop="postType" label="类型" width="90" />
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button type="danger" size="small" link @click="delForumPost(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="健康记录(全站)" name="healthAll">
        <el-button type="primary" @click="loadHealthAll">刷新</el-button>
        <h4 class="admin-subh">身体指标</h4>
        <el-table :data="bodyAll" size="small" style="margin-bottom:16px">
          <el-table-column prop="userId" label="用户ID" width="80" />
          <el-table-column prop="recordDate" label="日期" width="120" />
          <el-table-column prop="note" label="备注" show-overflow-tooltip />
        </el-table>
        <h4 class="admin-subh">运动</h4>
        <el-table :data="exerciseAll" size="small" style="margin-bottom:16px">
          <el-table-column prop="userId" label="用户ID" width="80" />
          <el-table-column prop="recordDate" label="日期" width="120" />
          <el-table-column prop="activityName" label="运动" />
        </el-table>
        <h4 class="admin-subh">睡眠</h4>
        <el-table :data="sleepAll" size="small">
          <el-table-column prop="userId" label="用户ID" width="80" />
          <el-table-column prop="recordDate" label="日期" width="120" />
          <el-table-column prop="sleepHours" label="时长(小时)" width="110" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { computed } from 'vue'
import { getUsers, deleteUser, setUserStatus, updateUserBasic, addUser, getFoods, addFood, updateFood, deleteFood, getRecipes, addRecipe, updateRecipe, deleteRecipe } from '@/api/admin'
import { getForumPosts, deleteForumPost, type ForumPost } from '@/api/forum'
import { getBodyMetricsAll, getExerciseRecordsAll, getSleepRecordsAll, type BodyMetricRecord, type ExerciseRecord, type SleepRecord } from '@/api/healthRecords'
import { ElMessage, ElMessageBox } from 'element-plus'
import { uploadRecipeImage } from '@/api/recipe'
import type { AdminUser } from '@/api/admin'
import type { Food } from '@/api/food'
import type { Recipe } from '@/api/recipe'
import { useUserStore } from '@/stores/user'

const store = useUserStore()
const isAdmin = computed(() => store.isAdmin())

const foodCategoryOptions = ['蔬菜', '肉类', '主食', '蛋奶', '水果', '坚果', '豆制品', '调味品', '其他']
const dietTypeOptions = ['低脂', '高蛋白', '素食', '控糖', '均衡', '增肌', '减脂']

const activeTab = ref('users')
const recipes = ref<Recipe[]>([])
const recipeDialogVisible = ref(false)
const editingRecipe = ref<Recipe | null>(null)
const allFoods = ref<Food[]>([])
const ingredientList = ref<Array<{ foodId: number; foodName: string; quantity: number; calorie: number; protein: number; fat: number; carbohydrate: number }>>([])
const ingredientAdd = reactive<{ foodId: number | null; quantity: number }>({ foodId: null, quantity: 100 })
const recipeForm = reactive({
  name: '',
  mealType: '',
  dietType: '',
  cookTime: 0,
  difficulty: '',
  ingredients: '',
  steps: '',
  imageUrl: '',
  calorie: 0,
  protein: 0,
  fat: 0,
  carbohydrate: 0
})

const recipeFileInput = ref<HTMLInputElement | null>(null)
const selectedRecipeImageFile = ref<File | null>(null)
const recipeImagePreviewUrl = ref('')
const users = ref<AdminUser[]>([])
const userDialogVisible = ref(false)
const editingUser = ref<AdminUser | null>(null)
const userForm = reactive<{ id?: number; username: string; password: string; email?: string; phone?: string; status: string; role: string }>({
  id: undefined,
  username: '',
  password: '',
  email: '',
  phone: '',
  status: 'ACTIVE',
  role: 'USER'
})
const adminFoods = ref<Food[]>([])
const foodSearch = ref('')
const foodDialogVisible = ref(false)
const editingFood = ref<Food | null>(null)
const foodForm = reactive({
  name: '',
  calorie: 0,
  protein: 0,
  fat: 0,
  carbohydrate: 0,
  category: ''
})

const forumPosts = ref<ForumPost[]>([])
const bodyAll = ref<BodyMetricRecord[]>([])
const exerciseAll = ref<ExerciseRecord[]>([])
const sleepAll = ref<SleepRecord[]>([])

const loadHealthAll = async () => {
  try {
    const [b, e, s] = await Promise.all([getBodyMetricsAll(), getExerciseRecordsAll(), getSleepRecordsAll()])
    bodyAll.value = (b as { data: BodyMetricRecord[] }).data || []
    exerciseAll.value = (e as { data: ExerciseRecord[] }).data || []
    sleepAll.value = (s as { data: SleepRecord[] }).data || []
  } catch {
    bodyAll.value = []
    exerciseAll.value = []
    sleepAll.value = []
  }
}

const loadForumPosts = async () => {
  try {
    const r = await getForumPosts(0, 500)
    const d = (r as { data: { content: ForumPost[] } }).data
    forumPosts.value = d.content || []
  } catch {
    forumPosts.value = []
  }
}

const delForumPost = async (id: number) => {
  await ElMessageBox.confirm('确定删除该帖及全部评论？')
  await deleteForumPost(id)
  ElMessage.success('已删除')
  loadForumPosts()
}

const loadUsers = async () => {
  const r = await getUsers()
  users.value = (r as { data: AdminUser[] }).data
}

const showAddUser = () => {
  editingUser.value = null
  userForm.id = undefined
  userForm.username = ''
  userForm.password = ''
  userForm.email = ''
  userForm.phone = ''
  userForm.status = 'ACTIVE'
  userForm.role = 'USER'
  userDialogVisible.value = true
}

const editUser = (row: AdminUser) => {
  editingUser.value = row
  userForm.id = row.id
  userForm.username = row.username
  userForm.password = ''
  userForm.email = row.email ?? ''
  userForm.phone = row.phone ?? ''
  userForm.status = row.status ?? 'ACTIVE'
  userForm.role = row.role
  userDialogVisible.value = true
}

const loadFoods = async () => {
  const r = await getFoods(foodSearch.value || undefined)
  adminFoods.value = (r as { data: Food[] }).data
}

const toggleStatus = async (row: AdminUser) => {
  const newStatus = row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  await setUserStatus(row.id, newStatus)
  ElMessage.success(newStatus === 'ACTIVE' ? '已启用' : '已禁用')
  loadUsers()
}

const saveUser = async () => {
  if (!userForm.username) {
    ElMessage.warning('请输入用户名')
    return
  }
  if (!editingUser.value && !userForm.password) {
    ElMessage.warning('请输入密码')
    return
  }
  try {
    if (editingUser.value && userForm.id != null) {
      await updateUserBasic(userForm.id, {
        username: userForm.username,
        email: userForm.email,
        phone: userForm.phone,
        status: userForm.status,
        role: userForm.role
      })
      ElMessage.success('用户已更新')
    } else {
      await addUser({
        username: userForm.username,
        password: userForm.password,
        email: userForm.email || undefined,
        phone: userForm.phone || undefined,
        role: userForm.role,
        status: userForm.status
      })
      ElMessage.success('用户已创建')
    }
    userDialogVisible.value = false
    loadUsers()
  } catch (e: unknown) {
    ElMessage.error((e as Error).message)
  }
}

const delUser = async (id: number) => {
  await ElMessageBox.confirm('确定删除该用户？')
  await deleteUser(id)
  ElMessage.success('已删除')
  loadUsers()
}

const loadRecipes = async () => {
  const r = await getRecipes(0, 100)
  const d = (r as { data: { content: Recipe[] } }).data
  recipes.value = d.content || []
}

const delRecipe = async (id: number) => {
  await ElMessageBox.confirm('确定删除该食谱？')
  await deleteRecipe(id)
  ElMessage.success('已删除')
  loadRecipes()
}

const ensureFoodsLoaded = async () => {
  const r = await getFoods()
  allFoods.value = (r as { data: Food[] }).data
}

const recalcNutrition = () => {
  let cal = 0, pro = 0, fat = 0, carb = 0
  ingredientList.value.forEach(item => {
    cal += item.calorie
    pro += item.protein
    fat += item.fat
    carb += item.carbohydrate
  })
  recipeForm.calorie = Math.round(cal * 10) / 10
  recipeForm.protein = Math.round(pro * 10) / 10
  recipeForm.fat = Math.round(fat * 10) / 10
  recipeForm.carbohydrate = Math.round(carb * 10) / 10
}

const addIngredient = () => {
  if (ingredientAdd.foodId == null) {
    ElMessage.warning('请选择食材')
    return
  }
  const food = allFoods.value.find(f => f.id === ingredientAdd.foodId)
  if (!food) return
  const qty = ingredientAdd.quantity || 100
  const ratio = qty / 100
  ingredientList.value.push({
    foodId: food.id,
    foodName: food.name,
    quantity: qty,
    calorie: food.calorie * ratio,
    protein: food.protein * ratio,
    fat: food.fat * ratio,
    carbohydrate: food.carbohydrate * ratio
  })
  recalcNutrition()
  recipeForm.ingredients = ingredientList.value.map(i => `${i.foodName} ${i.quantity}g`).join('、')
  ingredientAdd.foodId = null
  ingredientAdd.quantity = 100
}

const removeIngredient = (index: number) => {
  ingredientList.value.splice(index, 1)
  recalcNutrition()
  recipeForm.ingredients = ingredientList.value.length > 0 ? ingredientList.value.map(i => `${i.foodName} ${i.quantity}g`).join('、') : ''
}

const showAddRecipe = () => {
  editingRecipe.value = null
  recipeForm.name = ''
  recipeForm.mealType = ''
  recipeForm.dietType = ''
  recipeForm.cookTime = 0
  recipeForm.difficulty = ''
  recipeForm.ingredients = ''
  recipeForm.steps = ''
  recipeForm.imageUrl = ''
  recipeForm.calorie = 0
  recipeForm.protein = 0
  recipeForm.fat = 0
  recipeForm.carbohydrate = 0
  ingredientList.value = []
  ingredientAdd.foodId = null
  ingredientAdd.quantity = 100
  recipeDialogVisible.value = true
}

const editRecipe = (row: Recipe) => {
  editingRecipe.value = row
  recipeForm.name = row.name
  recipeForm.mealType = row.mealType ?? ''
  recipeForm.dietType = row.dietType ?? ''
  recipeForm.cookTime = row.cookTime ?? 0
  recipeForm.difficulty = row.difficulty ?? ''
  recipeForm.ingredients = row.ingredients ?? ''
  recipeForm.steps = row.steps ?? ''
  recipeForm.imageUrl = row.imageUrl ?? ''
  recipeForm.calorie = row.calorie ?? 0
  recipeForm.protein = row.protein ?? 0
  recipeForm.fat = row.fat ?? 0
  recipeForm.carbohydrate = row.carbohydrate ?? 0
  ingredientList.value = []
  ingredientAdd.foodId = null
  ingredientAdd.quantity = 100
  recipeDialogVisible.value = true
}

const makeImagePlaceholder = (name: string) => {
  const t = (name || '食谱').slice(0, 6)
  const hash = Array.from(t).reduce((acc, ch) => acc + ch.charCodeAt(0), 0)
  const hues = [140, 160, 190, 120, 60, 20]
  const hue = hues[hash % hues.length]
  const bg = `hsl(${hue}, 70%, 85%)`
  const fg = `hsl(${hue}, 55%, 30%)`
  const svg = `<svg xmlns='http://www.w3.org/2000/svg' width='320' height='240'><rect width='320' height='240' rx='16' fill='${bg}'/><text x='50%' y='52%' dominant-baseline='middle' text-anchor='middle' font-size='20' fill='${fg}' font-family='Arial, sans-serif'>${t}</text></svg>`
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

const pickRecipeImage = () => {
  if (!isAdmin.value) return
  recipeFileInput.value?.click()
}

const onPickRecipeImage = (e: Event) => {
  const input = e.target as HTMLInputElement | null
  const file = input?.files?.[0] ?? null
  selectedRecipeImageFile.value = file
  if (file) {
    recipeImagePreviewUrl.value = URL.createObjectURL(file)
  } else {
    recipeImagePreviewUrl.value = ''
  }
}

const saveRecipe = async () => {
  if (!recipeForm.name) {
    ElMessage.warning('请输入食谱名称')
    return
  }
  try {
    const payload = { ...recipeForm }
    if (ingredientList.value.length > 0) {
      payload.ingredients = ingredientList.value.map(i => `${i.foodName} ${i.quantity}g`).join('、')
    }
    if (editingRecipe.value) {
      await updateRecipe(editingRecipe.value.id, payload)
      if (selectedRecipeImageFile.value) {
        const r = (await uploadRecipeImage(editingRecipe.value.id, selectedRecipeImageFile.value)) as { data: string }
        recipeForm.imageUrl = (r as any).data || recipeForm.imageUrl
      }
      ElMessage.success('更新成功')
    } else {
      const created = (await addRecipe(payload)) as { data: Recipe }
      if (selectedRecipeImageFile.value && created.data?.id != null) {
        const r = (await uploadRecipeImage(created.data.id, selectedRecipeImageFile.value)) as { data: string }
        recipeForm.imageUrl = (r as any).data || recipeForm.imageUrl
      }
      ElMessage.success('添加成功')
    }
    selectedRecipeImageFile.value = null
    recipeImagePreviewUrl.value = ''
    recipeDialogVisible.value = false
    loadRecipes()
  } catch (e: unknown) {
    ElMessage.error((e as Error).message)
  }
}

const showAddFood = () => {
  editingFood.value = null
  foodForm.name = ''
  foodForm.calorie = 0
  foodForm.protein = 0
  foodForm.fat = 0
  foodForm.carbohydrate = 0
  foodForm.category = ''
  foodDialogVisible.value = true
}

const editFood = (row: Food) => {
  editingFood.value = row
  foodForm.name = row.name
  foodForm.calorie = row.calorie
  foodForm.protein = row.protein
  foodForm.fat = row.fat
  foodForm.carbohydrate = row.carbohydrate
  foodForm.category = (row as { category?: string }).category ?? ''
  foodDialogVisible.value = true
}

const saveFood = async () => {
  if (!foodForm.name) {
    ElMessage.warning('请输入食物名称')
    return
  }
  if (editingFood.value) {
    await updateFood(editingFood.value.id, foodForm)
    ElMessage.success('更新成功')
  } else {
    await addFood(foodForm)
    ElMessage.success('添加成功')
  }
  foodDialogVisible.value = false
  loadFoods()
}

const delFood = async (id: number) => {
  await ElMessageBox.confirm('确定删除该食物？')
  await deleteFood(id)
  ElMessage.success('已删除')
  loadFoods()
}

onMounted(() => {
  loadUsers()
  loadFoods()
  loadRecipes()
  loadForumPosts()
  loadHealthAll()
  getFoods().then(r => { allFoods.value = (r as { data: Food[] }).data })
})
</script>

<style scoped>
.admin { max-width: 1200px; }
.admin-subh { margin: 12px 0 8px; font-size: 14px; color: #1a5f4a; }
.recipe-toolbar { margin-bottom: 16px; }
.recipe-form :deep(.el-form-item) { margin-bottom: 16px; }
.cook-time-input { width: 100%; min-width: 160px; }
.cook-time-input :deep(.el-input__inner) { text-align: left; }
.ingredient-add { display: flex; gap: 12px; align-items: center; margin-bottom: 12px; }
.ingredient-table { margin-bottom: 12px; }
.nutrition-summary { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.nutrition-summary span { font-weight: 500; }
.recipe-image-uploader { display: flex; gap: 16px; align-items: center; margin-bottom: 8px; }
.recipe-image-preview { display: flex; align-items: center; }
.recipe-image-actions { display: flex; flex-direction: column; gap: 8px; }
.recipe-image-hint { font-size: 12px; color: #666; }
.hidden-file { display: none; }
</style>
