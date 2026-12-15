
<script setup lang="ts">
import { Check, InfoFilled } from '@element-plus/icons-vue'
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { isAxiosError } from 'axios'

import {
  tripsApi,
  type Trip,
  type TripRequest,
  type TripCreationPermission
} from '../api/trips'

import {
  destinationCategories,
  destinationCovers,
  getDefaultDestinationCover,
  type DestinationCategory
} from '../utils/destinationCovers'

const router = useRouter()
const route = useRoute()

type CategoryFilter = DestinationCategory | 'all'

const loading = ref(false)
const selectedCategory = ref<CategoryFilter>('all')
const selectedCover = ref(getDefaultDestinationCover())

// 权限状态
const permission = ref<TripCreationPermission | null>(null)
const permissionLoading = ref(true)
const permissionError = ref('')

// 日期校验状态
const dateValidationAttempted = ref(false)

const form = reactive({
  name: '',
  destination: '',
  startDate: '',
  endDate: '',
  people: 1,
  budget: undefined as number | undefined,
  description: ''
})

const initialDestination = route.query.destination

if (typeof initialDestination === 'string') {
  form.destination = initialDestination
}

// 根据分类筛选封面
const filteredCovers = computed(() => {
  if (selectedCategory.value === 'all') {
    return destinationCovers
  }

  return destinationCovers.filter(
    item => item.category === selectedCategory.value
  )
})

// 当前选中的封面
const selectedCoverInfo = computed(() =>
  destinationCovers.find(
    item => item.image === selectedCover.value
  )
)

// 日期转 UTC 时间戳，避免夏令时影响天数计算

// 日期转 UTC 时间戳，避免夏令时影响天数计算
function dateTimestamp(value: string): number {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(value)) {
    return NaN
  }

  const parts = value.split('-')

  const year = Number(parts[0])
  const month = Number(parts[1])
  const day = Number(parts[2])

  if (
    !Number.isFinite(year) ||
    !Number.isFinite(month) ||
    !Number.isFinite(day)
  ) {
    return NaN
  }

  const timestamp = Date.UTC(year, month - 1, day)

  if (
    new Date(timestamp).toISOString().slice(0, 10) !== value
  ) {
    return NaN
  }

  return timestamp
}


// 计算旅行天数
function calculateDuration(): number {
  if (!form.startDate || !form.endDate) return 0

  const start = dateTimestamp(form.startDate)
  const end = dateTimestamp(form.endDate)

  if (!Number.isFinite(start) || !Number.isFinite(end)) {
    return 0
  }

  if (end < start) return 0

  return Math.floor((end - start) / 86400000) + 1
}

const startDateError = computed(() => {
  if (!form.startDate && dateValidationAttempted.value) {
    return '请选择旅行开始日期'
  }

  if (form.startDate && !Number.isFinite(dateTimestamp(form.startDate))) {
    return '开始日期格式不正确'
  }

  return ''
})

const endDateError = computed(() => {
  if (!form.endDate && dateValidationAttempted.value) {
    return '请选择旅行结束日期'
  }

  if (form.endDate && !Number.isFinite(dateTimestamp(form.endDate))) {
    return '结束日期格式不正确'
  }

  if (form.startDate && form.endDate && form.endDate < form.startDate) {
    return '结束日期不能早于开始日期'
  }

  const duration = calculateDuration()

  if (duration > 90) {
    return `当前旅行共 ${duration} 天，单个旅行项目最多 90 天`
  }

  return ''
})

const dateRangeValid = computed(() => {
  return Boolean(
    form.startDate &&
    form.endDate &&
    !startDateError.value &&
    !endDateError.value &&
    calculateDuration() >= 1 &&
    calculateDuration() <= 90
  )
})

// 禁止选择早于开始日期的结束日期
function disableEndDate(date: Date): boolean {
  if (!form.startDate) return false

  const start = dateTimestamp(form.startDate)
  const candidate = Date.UTC(
    date.getFullYear(),
    date.getMonth(),
    date.getDate()
  )

  return Number.isFinite(start) && candidate < start
}

// 加载创建权限
async function loadCreationPermission(): Promise<boolean> {
  permissionLoading.value = true
  permissionError.value = ''

  try {
    permission.value = await tripsApi.getCreationPermission()
    return true
  } catch (error: unknown) {
    permission.value = null
    permissionError.value = getErrorMessage(
      error,
      '暂时无法读取旅行创建权限，请刷新页面重试'
    )
    return false
  } finally {
    permissionLoading.value = false
  }
}

// 页面初始化查询权限
onMounted(() => {
  void loadCreationPermission()
})

// 选择封面
function selectCover(image: string) {
  selectedCover.value = image
}

// 切换分类
function changeCategory(category: CategoryFilter) {
  selectedCategory.value = category
}

// 恢复默认封面
function resetCover() {
  selectedCover.value = getDefaultDestinationCover()
}

// 根据目的地匹配封面
function matchDestinationCover(destination: string) {
  const keyword = destination.trim().toLowerCase()

  if (!keyword) return

  const matched = destinationCovers.find(item =>
    item.name.toLowerCase().includes(keyword) ||
    item.location.toLowerCase().includes(keyword) ||
    item.id.toLowerCase().includes(keyword)
  )

  if (matched) {
    selectedCover.value = matched.image
  }
}

// 获取后端错误
function getErrorMessage(
  error: unknown,
  fallback: string
): string {
  if (isAxiosError(error)) {
    const data = error.response?.data as {
      message?: string
    } | undefined

    return data?.message || fallback
  }

  return fallback
}

// 表单校验
function validateForm(): boolean {
  dateValidationAttempted.value = true

  if (!form.name.trim()) {
    ElMessage.warning('请输入旅行名称')
    return false
  }

  if (!form.destination.trim()) {
    ElMessage.warning('请输入旅行目的地')
    return false
  }

  if (!form.startDate) {
    ElMessage.warning('请选择旅行开始日期')
    return false
  }

  if (!form.endDate) {
    ElMessage.warning('请选择旅行结束日期')
    return false
  }

  if (!dateRangeValid.value) {
    ElMessage.warning(
      endDateError.value || startDateError.value || '旅行日期不正确'
    )
    return false
  }

  if (!Number.isInteger(form.people) || form.people < 1) {
    ElMessage.warning('旅行人数必须是正整数')
    return false
  }

  if (
    form.budget !== undefined &&
    (!Number.isFinite(form.budget) || form.budget < 0)
  ) {
    ElMessage.warning('旅行预算不能小于零')
    return false
  }

  return true
}

// 查询已有旅行项目中的日期重叠

async function findOverlappingTrips(): Promise<Trip[]> {
  const [activeTrips, archivedTrips] = await Promise.all([
    tripsApi.list('ACTIVE'),
    tripsApi.list('ARCHIVED')
  ])

  const existingTrips = [...activeTrips, ...archivedTrips]

  return existingTrips.filter(trip => {
    if (!trip.startDate || !trip.endDate) return false

    return (
      form.startDate <= trip.endDate &&
      form.endDate >= trip.startDate
    )
  })
}


// 提醒用户日期重叠，允许继续
async function confirmOverlappingTrips(
  conflicts: Trip[]
): Promise<boolean> {
  if (conflicts.length === 0) return true

  const details = conflicts.map((trip, index) => {
    return (
      `${index + 1}. ${trip.name}\n` +
      `   目的地：${trip.destination}\n` +
      `   日期：${trip.startDate} 至 ${trip.endDate}`
    )
  }).join('\n\n')

  try {
    await ElMessageBox.confirm(
      `你已有以下旅行项目与本次旅行日期重叠：\n\n` +
      `${details}\n\n` +
      `本次创建不会覆盖已有项目。确认仍然创建吗？`,
      '检测到旅行日期重叠',
      {
        confirmButtonText: '仍然创建',
        cancelButtonText: '返回修改',
        type: 'warning',
        distinguishCancelAndClose: true
      }
    )

    return true
  } catch {
    return false
  }
}

// 创建旅行
async function handleSubmit() {
  if (loading.value || !validateForm()) return

  loading.value = true

  try {
    // 每次提交前重新查询，防止管理员刚刚关闭权限
    const permissionLoaded = await loadCreationPermission()

    if (!permissionLoaded || !permission.value) {
      ElMessage.error(
        permissionError.value || '无法确认创建权限，请稍后重试'
      )
      return
    }

    if (!permission.value.allowed) {
      ElMessage.warning(
        '管理员已暂时关闭普通用户创建旅行项目的权限'
      )
      return
    }

    // 检查已有旅行项目是否存在日期重叠
    let conflicts: Trip[]

    try {
      conflicts = await findOverlappingTrips()
    } catch {
      // 无法检查时也明确告知用户，不静默跳过
      try {
        await ElMessageBox.confirm(
          '暂时无法读取已有旅行项目，因此无法检查日期是否重叠。仍然要继续创建吗？',
          '无法检查旅行日期',
          {
            confirmButtonText: '仍然创建',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
      } catch {
        return
      }

      conflicts = []
    }

    const confirmed = await confirmOverlappingTrips(conflicts)

    if (!confirmed) return

    const requestData: TripRequest = {
      name: form.name.trim(),
      destination: form.destination.trim(),
      startDate: form.startDate,
      endDate: form.endDate,
      plannedPeople: form.people,
      description: form.description.trim() || undefined,
      budget: form.budget ?? null,
      coverImage: selectedCover.value
    }

    // 后端仍然负责最终权限和日期校验
    const trip = await tripsApi.create(requestData)

    ElMessage.success('旅行创建成功！')

    await router.push(`/trips/${trip.tripId}`)
  } catch (error: unknown) {
    console.error('创建旅行失败：', error)

    const status = isAxiosError(error)
      ? error.response?.status
      : undefined

    const message = getErrorMessage(
      error,
      '创建失败，请检查登录状态和网络连接'
    )

    // 如果管理员刚好在提交期间关闭权限，立即刷新提示
    if (status === 403) {
      await loadCreationPermission()
    }

    ElMessage.error(message)
  } finally {
    loading.value = false
  }
}

function goBack() {
  router.push('/trips')
}
</script>

<template>
  <div class="create-page">

    <!-- 页面标题 -->
    <div class="page-heading">
      <div>
        <span class="section-en">CREATE YOUR JOURNEY</span>
        <h1>创建旅行</h1>
        <p>选择一个喜欢的目的地封面，开始规划你的下一段旅程。</p>
      </div>

      <el-button @click="goBack">
        返回我的旅行
      </el-button>
    </div>

    <!-- 创建权限提示 -->
    <el-alert
      v-if="permissionLoading"
      title="正在读取旅行创建权限..."
      type="info"
      :closable="false"
      show-icon
      class="permission-alert"
    />

    <el-alert
      v-else-if="permissionError"
      title="暂时无法确认创建权限"
      :description="permissionError"
      type="error"
      :closable="false"
      show-icon
      class="permission-alert"
    >
      <template #default>
        <el-button
          size="small"
          @click="loadCreationPermission"
        >
          重新检查
        </el-button>
      </template>
    </el-alert>

    <el-alert
      v-else-if="permission && !permission.allowed"
      title="暂时无法创建旅行项目"
      description="管理员已暂时关闭普通用户创建旅行项目的权限。你仍然可以查看已有旅行和使用其他功能，请等待管理员重新开放权限。"
      type="warning"
      :closable="false"
      show-icon
      class="permission-alert"
    />

    <el-alert
      v-else-if="permission?.admin && !permission.enabled"
      title="当前普通用户创建权限已关闭"
      description="你正在使用管理员账号，仍然可以正常创建旅行项目。"
      type="info"
      :closable="false"
      show-icon
      class="permission-alert"
    />

    <div class="create-layout">

      <!-- 左侧：旅行信息 -->
      <el-card shadow="never" class="form-card">
        <template #header>
          <div class="card-heading">
            <div>
              <h2>旅行基本信息</h2>
              <p>填写这次旅行的基本安排</p>
            </div>
            <span class="step-number">01 / 02</span>
          </div>
        </template>

        <el-form :model="form" label-position="top">

          <el-form-item label="旅行名称" required>
            <el-input
              v-model="form.name"
              placeholder="例如：杭州三日游"
              maxlength="100"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="旅行目的地" required>
            <el-input
              v-model="form.destination"
              placeholder="例如：杭州、北京、成都"
              maxlength="100"
              @change="matchDestinationCover"
            />
          </el-form-item>

          <!-- 日期选择 -->
          <div class="date-row">

            <el-form-item
              label="开始日期"
              required
              :error="startDateError"
            >
              <el-date-picker
                v-model="form.startDate"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="选择开始日期"
                :clearable="true"
                style="width: 100%"
              />
            </el-form-item>

            <el-form-item
              label="结束日期"
              required
              :error="endDateError"
            >
              <el-date-picker
                v-model="form.endDate"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="选择结束日期"
                :clearable="true"
                :disabled-date="disableEndDate"
                style="width: 100%"
              />
            </el-form-item>

          </div>

          <!-- 日期错误提醒 -->
          <el-alert
            v-if="endDateError"
            :title="endDateError"
            type="error"
            :closable="false"
            show-icon
            class="date-error"
          />

          <!-- 旅行天数 -->
          <div
            v-if="dateRangeValid"
            class="date-hint"
          >
            <span>本次旅行共</span>
            <strong>{{ calculateDuration() }} 天</strong>
          </div>

          <el-form-item label="旅行人数" required>
            <el-input-number
              v-model="form.people"
              :min="1"
              :max="99"
              controls-position="right"
            />
          </el-form-item>

          <el-form-item label="旅行预算（元）">
            <el-input-number
              v-model="form.budget"
              :min="0"
              :precision="2"
              :step="100"
              controls-position="right"
              placeholder="可暂不填写"
            />
          </el-form-item>

          <el-form-item label="旅行说明">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              maxlength="500"
              show-word-limit
              placeholder="介绍一下这次旅行的计划、期待或特别安排..."
            />
          </el-form-item>

        </el-form>
      </el-card>

      <!-- 右侧：封面选择 -->
      <el-card shadow="never" class="cover-card">
        <template #header>
          <div class="card-heading">
            <div>
              <h2>选择目的地封面</h2>
              <p>为你的旅行挑选一张喜欢的风景照片</p>
            </div>
            <span class="step-number">02 / 02</span>
          </div>
        </template>

        <!-- 当前封面预览 -->
        <div class="selected-preview">
          <img
            :src="selectedCover"
            :alt="selectedCoverInfo?.name || '旅行封面'"
          />

          <div class="preview-overlay">
            <span>当前选择</span>
            <h3>{{ selectedCoverInfo?.name || '旅行封面' }}</h3>
            <p>{{ selectedCoverInfo?.location || '精选旅行风景' }}</p>
          </div>

          <span class="selected-check">
            <el-icon><Check /></el-icon>
          </span>
        </div>

        <!-- 分类按钮 -->
        <div class="category-list">
          <button
            v-for="category in destinationCategories"
            :key="category.value"
            type="button"
            class="category-button"
            :class="{ active: selectedCategory === category.value }"
            @click="changeCategory(category.value)"
          >
            {{ category.label }}
          </button>
        </div>

        <!-- 封面图片列表 -->
        <div class="cover-grid">
          <button
            v-for="item in filteredCovers"
            :key="item.id"
            type="button"
            class="cover-option"
            :class="{ selected: selectedCover === item.image }"
            @click="selectCover(item.image)"
          >
            <div class="cover-image">
              <img :src="item.image" :alt="item.name" />

              <span
                v-if="selectedCover === item.image"
                class="cover-selected"
              >
                <el-icon><Check /></el-icon>
              </span>
            </div>

            <div class="cover-caption">
              <strong>{{ item.name }}</strong>
              <span>{{ item.location }}</span>
            </div>
          </button>
        </div>

        <div class="cover-footer">
          <span>共 {{ filteredCovers.length }} 张图片</span>
          <el-button text type="primary" @click="resetCover">
            恢复默认封面
          </el-button>
        </div>

        <div class="upload-note">
          <el-icon><InfoFilled /></el-icon>
          <span>
            当前支持系统图库封面。个人照片上传功能将在下一阶段接入后端文件存储。
          </span>
        </div>

      </el-card>
    </div>

    <!-- 底部操作 -->
    <div class="bottom-actions">
      <div class="bottom-tip">
        <span class="tip-dot"></span>

        <template v-if="permission && !permission.allowed">
          当前暂时不能创建旅行项目
        </template>

        <template v-else>
          旅行信息将保存到你的旅行项目中
        </template>
      </div>

      <div class="action-buttons">
        <el-button size="large" @click="goBack">
          取消
        </el-button>

        <el-button
          type="primary"
          size="large"
          :loading="loading"
          :disabled="
            permissionLoading ||
            !permission ||
            !permission.allowed ||
            !!permissionError
          "
          @click="handleSubmit"
        >
          {{ loading ? '正在创建...' : '创建我的旅行 →' }}
        </el-button>
      </div>
    </div>

  </div>
</template>

<style scoped>
.create-page {
  width: 100%;
  padding-bottom: 25px;
}

.permission-alert {
  margin-bottom: 20px;
  border-radius: 10px;
}

.page-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 26px;
}

.section-en {
  color: #409eff;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 2px;
}

.page-heading h1 {
  margin: 9px 0;
  color: #293f5e;
  font-size: 28px;
}

.page-heading p,
.card-heading p {
  margin: 0;
  color: #91a2b9;
  font-size: 14px;
}

.create-layout {
  display: grid;
  grid-template-columns: minmax(0, 0.9fr) minmax(0, 1.1fr);
  align-items: start;
  gap: 22px;
}

.form-card,
.cover-card {
  min-width: 0;
  border-radius: 16px;
  border-color: #e7edf5;
}

.card-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.card-heading h2 {
  margin: 0 0 7px;
  color: #293f5e;
  font-size: 19px;
}

.step-number {
  color: #a3b2c7;
  font-size: 12px;
  font-weight: 700;
  white-space: nowrap;
}

.date-row {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.date-row :deep(.el-form-item) {
  min-width: 0;
}

.date-error {
  margin: -8px 0 17px;
}

.date-hint {
  display: flex;
  gap: 5px;
  align-items: center;
  margin: -12px 0 17px;
  color: #91a2b9;
  font-size: 13px;
}

.date-hint strong {
  color: #409eff;
}

.selected-preview {
  position: relative;
  height: 190px;
  overflow: hidden;
  border-radius: 12px;
  background: #eaf1f8;
}

.selected-preview > img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  padding: 20px;
  color: white;
  background: linear-gradient(
    180deg,
    transparent 25%,
    rgba(12, 29, 47, 0.75)
  );
}

.preview-overlay span {
  font-size: 12px;
}

.preview-overlay h3 {
  margin: 7px 0;
  font-size: 23px;
}

.preview-overlay p {
  margin: 0;
  font-size: 13px;
}

.selected-check,
.cover-selected {
  position: absolute;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  background: #3988e8;
  border-radius: 50%;
}

.selected-check {
  top: 13px;
  right: 13px;
  width: 30px;
  height: 30px;
}

.category-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin: 20px 0;
}

.category-button {
  padding: 8px 13px;
  color: #72869f;
  background: #f5f8fc;
  border: 1px solid #e8eef5;
  border-radius: 20px;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.2s;
}

.category-button:hover {
  color: #3988e8;
  border-color: #b7d5fa;
}

.category-button.active {
  color: white;
  background: #3988e8;
  border-color: #3988e8;
  box-shadow: 0 3px 10px rgba(57, 136, 232, 0.2);
}

.cover-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.cover-option {
  min-width: 0;
  padding: 0;
  overflow: hidden;
  text-align: left;
  background: white;
  border: 2px solid transparent;
  border-radius: 11px;
  cursor: pointer;
  transition: all 0.2s;
}

.cover-option:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(40, 70, 110, 0.1);
}

.cover-option.selected {
  border-color: #3988e8;
  box-shadow: 0 0 0 2px rgba(57, 136, 232, 0.1);
}

.cover-image {
  position: relative;
  height: 105px;
  overflow: hidden;
  background: #edf2f8;
}

.cover-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-selected {
  top: 7px;
  right: 7px;
  width: 23px;
  height: 23px;
}

.cover-caption {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 9px;
}

.cover-caption strong {
  overflow: hidden;
  color: #405673;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cover-caption span {
  overflow: hidden;
  color: #9aabc0;
  font-size: 10px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cover-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 15px;
  color: #98a8bb;
  font-size: 12px;
}

.upload-note {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-top: 12px;
  padding: 12px;
  color: #8295af;
  background: #f5f8fc;
  border-radius: 8px;
  font-size: 12px;
  line-height: 1.7;
}

.bottom-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 15px;
  margin-top: 25px;
  padding: 18px 20px;
  background: white;
  border: 1px solid #e7edf5;
  border-radius: 13px;
}

.bottom-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #8b9db4;
  font-size: 13px;
}

.tip-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #31bd91;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

@media (max-width: 1000px) {
  .create-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .page-heading,
  .bottom-actions {
    align-items: flex-start;
    flex-direction: column;
  }

  .cover-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .date-row {
    grid-template-columns: 1fr;
    gap: 0;
  }

  .action-buttons {
    width: 100%;
  }

  .action-buttons .el-button {
    flex: 1;
  }
}
</style>
