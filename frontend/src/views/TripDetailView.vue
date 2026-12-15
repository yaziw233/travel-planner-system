
<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  Calendar,
  Check,
  Edit,
  Location,
  User,
  Wallet
} from '@element-plus/icons-vue'

import { tripsApi, type Trip, type TripRequest } from '../api/trips'
import {
  destinationCovers,
  getDefaultDestinationCover
} from '../utils/destinationCovers'

const route = useRoute()
const router = useRouter()

const trip = ref<Trip | null>(null)
const loading = ref(false)
const saving = ref(false)
const errorMessage = ref('')
const editVisible = ref(false)

const editForm = reactive<TripRequest>({
  name: '',
  destination: '',
  startDate: '',
  endDate: '',
  plannedPeople: 1,
  description: '',
  coverImage: null,
  budget: null
})

const tripId = computed(() => String(route.params.id || ''))

const coverImage = computed(() =>
  trip.value?.coverImage || getDefaultDestinationCover()
)

const duration = computed(() => {
  if (!trip.value?.startDate || !trip.value?.endDate) return 0

  const start = new Date(`${trip.value.startDate}T00:00:00`)
  const end = new Date(`${trip.value.endDate}T00:00:00`)

  if (Number.isNaN(start.getTime()) || Number.isNaN(end.getTime()) || end < start) {
    return 0
  }

  return Math.floor((end.getTime() - start.getTime()) / 86400000) + 1
})

const statusText = computed(() =>
  trip.value?.status === 'ARCHIVED' ? '已归档' : '旅行计划'
)

function formatDate(value?: string | null) {
  if (!value) return '待确定'

  const date = new Date(`${value.slice(0, 10)}T00:00:00`)
  if (Number.isNaN(date.getTime())) return value

  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日`
}

function formatBudget(value: number | string | null) {
  if (value === null || value === undefined || value === '') {
    return '暂未设置'
  }

  const amount = Number(value)
  return Number.isFinite(amount)
    ? `¥${amount.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`
    : '暂未设置'
}

async function loadTrip() {
  if (!tripId.value || !/^\d+$/.test(tripId.value)) {
    errorMessage.value = '旅行项目编号无效'
    trip.value = null
    return
  }

  loading.value = true
  errorMessage.value = ''

  try {
    trip.value = await tripsApi.get(tripId.value)
  } catch (error) {
    console.error('获取旅行详情失败：', error)
    trip.value = null
    errorMessage.value = '无法加载旅行详情，请检查登录状态或项目权限。'
  } finally {
    loading.value = false
  }
}

function openEdit() {
  if (!trip.value) return

  Object.assign(editForm, {
    name: trip.value.name,
    destination: trip.value.destination,
    startDate: trip.value.startDate,
    endDate: trip.value.endDate,
    plannedPeople: trip.value.plannedPeople,
    description: trip.value.description || '',
    coverImage: trip.value.coverImage || getDefaultDestinationCover(),
    budget: trip.value.budget === null ? null : Number(trip.value.budget)
  })

  editVisible.value = true
}

async function saveEdit() {
  if (!trip.value || saving.value) return

  if (!editForm.name.trim() || !editForm.destination.trim()) {
    ElMessage.warning('请填写旅行名称和目的地')
    return
  }

  if (!editForm.startDate || !editForm.endDate) {
    ElMessage.warning('请选择完整的旅行日期')
    return
  }

  if (editForm.startDate > editForm.endDate) {
    ElMessage.warning('结束日期不能早于开始日期')
    return
  }

  const start = new Date(`${editForm.startDate}T00:00:00`)
  const end = new Date(`${editForm.endDate}T00:00:00`)
  const days = Math.floor((end.getTime() - start.getTime()) / 86400000) + 1

  if (days > 90) {
    ElMessage.warning('旅行项目最多支持90天')
    return
  }

  if (!Number.isInteger(editForm.plannedPeople) || editForm.plannedPeople < 1) {
    ElMessage.warning('旅行人数必须是正整数')
    return
  }

  if (
    editForm.budget !== null &&
    editForm.budget !== undefined &&
    (!Number.isFinite(editForm.budget) || editForm.budget < 0)
  ) {
    ElMessage.warning('预算不能小于零')
    return
  }

  saving.value = true

  try {
    const payload: TripRequest = {
      ...editForm,
      name: editForm.name.trim(),
      destination: editForm.destination.trim(),
      description: editForm.description?.trim() || '',
      budget: editForm.budget ?? null
    }

    trip.value = await tripsApi.update(trip.value.tripId, payload)

    editVisible.value = false
    ElMessage.success('旅行信息修改成功')
  } catch (error) {
    console.error('修改旅行失败：', error)
    ElMessage.error('修改失败，请检查项目权限和网络连接')
  } finally {
    saving.value = false
  }
}

function openItinerary() {
  if (!trip.value) return

  router.push({
    name: 'itinerary',
    params: { id: String(trip.value.tripId) }
  })
}

function goBack() {
  router.push('/trips')
}

function handleImageError(event: Event) {
  const image = event.target as HTMLImageElement
  if (image) image.src = getDefaultDestinationCover()
}

watch(() => route.params.id, loadTrip)

onMounted(loadTrip)
</script>

<template>
  <div class="detail-page">
    <div class="page-heading">
      <div>
        <span class="section-en">YOUR TRAVEL JOURNEY</span>
        <h1>旅行详情</h1>
        <p>查看和管理你的旅行项目</p>
      </div>

      <el-button @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        返回我的旅行
      </el-button>
    </div>

    <div v-if="loading" class="loading-card">
      <el-skeleton :rows="6" animated />
    </div>

    <el-alert
      v-else-if="errorMessage"
      :title="errorMessage"
      type="error"
      show-icon
      :closable="false"
    >
      <el-button size="small" @click="loadTrip">重新加载</el-button>
    </el-alert>

    <template v-else-if="trip">
      <!-- 旅行封面 -->
      <section class="trip-hero">
        <img
          :src="coverImage"
          :alt="trip.destination"
          @error="handleImageError"
        />

        <div class="hero-shade"></div>

        <div class="hero-content">
         <el-tag
             class="trip-status-tag"
             effect="dark"
             type="success"
          >
  {{ statusText }}
</el-tag>

          <h2>{{ trip.name }}</h2>
          <p>
            <el-icon><Location /></el-icon>
            {{ trip.destination }}
          </p>
          <span>{{ trip.description || '一段值得期待的旅程，正在等待你规划。' }}</span>
        </div>

        <el-button
          class="hero-edit"
          type="primary"
          @click="openEdit"
        >
          <el-icon><Edit /></el-icon>
          编辑旅行
        </el-button>
      </section>

      <!-- 旅行数据 -->
      <section class="info-grid">
        <div class="info-card">
          <div class="info-icon blue">
            <el-icon><Calendar /></el-icon>
          </div>
          <span>旅行日期</span>
          <strong>{{ formatDate(trip.startDate) }}</strong>
          <small>至 {{ formatDate(trip.endDate) }}</small>
        </div>

        <div class="info-card">
          <div class="info-icon green">
            <el-icon><User /></el-icon>
          </div>
          <span>计划人数</span>
          <strong>{{ trip.plannedPeople }} 人</strong>
          <small>旅行参与计划人数</small>
        </div>

        <div class="info-card">
          <div class="info-icon orange">
            <el-icon><Calendar /></el-icon>
          </div>
          <span>旅行天数</span>
          <strong>{{ duration }} 天</strong>
          <small>根据旅行日期计算</small>
        </div>

        <div class="info-card">
          <div class="info-icon purple">
            <el-icon><Wallet /></el-icon>
          </div>
          <span>计划预算</span>
          <strong>{{ formatBudget(trip.budget) }}</strong>
          <small>旅行计划总预算</small>
        </div>
      </section>

      <!-- 旅行功能入口 -->
      <section class="feature-section">
        <div class="section-heading">
          <div>
            <span class="section-en">TRAVEL MANAGEMENT</span>
            <h2>旅行功能</h2>
            <p>从行程规划到团队协作，管理这段旅行的每个细节。</p>
          </div>
        </div>


<div class="function-grid">

  <!-- 每日行程 -->
  <button
    type="button"
    class="function-card itinerary"
    @click="openItinerary"
  >
    <div class="function-icon">☀</div>
    <span>ITINERARY PLANNER</span>
    <h3>每日行程</h3>
    <p>安排每天的景点、活动和出行时间。</p>
    <b>规划每日行程 →</b>
  </button>

  <!-- 成员管理 -->
  <button
    type="button"
    class="function-card collaboration"
    @click="router.push({
      name: 'trip-members',
      params: { id: String(trip.tripId) }
    })"
  >
    <div class="function-icon">♧</div>
    <span>TEAM COLLABORATION</span>
    <h3>成员管理</h3>
    <p>邀请伙伴加入旅行，管理成员和权限。</p>
    <b>管理旅行成员 →</b>
  </button>

  <!-- 费用管理：暂时保留原有入口 -->
  <button
  type="button"
  class="function-card expense"
  @click="router.push({
    name: 'trip-expenses',
    params: { id: String(trip.tripId) }
  })"
>
  <div class="function-icon">¥</div>
  <span>TRAVEL EXPENSES</span>
  <h3>费用管理</h3>
  <p>记录旅行支出、费用分类和成员分摊。</p>
  <b>管理旅行费用 →</b>
</button>

  <!-- 旅行分享 -->
  <div class="function-card sharing">
    <div class="function-icon">↗</div>
    <span>TRIP SHARING</span>
    <h3>旅行分享</h3>
    <p>生成分享链接，让朋友查看旅行安排。</p>
    <b>使用已有分享功能</b>
  </div>

</div>

      </section>

      <section class="project-footer">
        <div>
          <span>旅行项目编号</span>
          <strong>#{{ trip.tripId }}</strong>
        </div>
        <div>
          <span>创建时间</span>
          <strong>{{ trip.createdAt ? formatDate(trip.createdAt.slice(0, 10)) : '暂无记录' }}</strong>
        </div>
        <el-button type="primary" plain @click="openEdit">
          <el-icon><Edit /></el-icon>
          修改项目信息
        </el-button>
      </section>
    </template>

    <el-empty
      v-else-if="!loading"
      description="没有找到这个旅行项目"
    />

    <!-- 编辑旅行弹窗 -->
    <el-dialog
      v-model="editVisible"
      title="编辑旅行项目"
      width="650px"
      destroy-on-close
    >
      <el-form :model="editForm" label-position="top">
        <el-form-item label="旅行名称" required>
          <el-input v-model="editForm.name" maxlength="100" />
        </el-form-item>

        <el-form-item label="旅行目的地" required>
          <el-input v-model="editForm.destination" maxlength="100" />
        </el-form-item>

        <div class="edit-date-row">
          <el-form-item label="开始日期" required>
            <el-date-picker
              v-model="editForm.startDate"
              type="date"
              value-format="YYYY-MM-DD"
              style="width:100%"
            />
          </el-form-item>

          <el-form-item label="结束日期" required>
            <el-date-picker
              v-model="editForm.endDate"
              type="date"
              value-format="YYYY-MM-DD"
              style="width:100%"
            />
          </el-form-item>
        </div>

        <el-form-item label="旅行人数">
          <el-input-number
            v-model="editForm.plannedPeople"
            :min="1"
            :max="99"
          />
        </el-form-item>

        <el-form-item label="旅行预算（元）">
          <el-input-number
            v-model="editForm.budget"
            :min="0"
            :precision="2"
            :step="100"
          />
        </el-form-item>

        <el-form-item label="旅行说明">
          <el-input
            v-model="editForm.description"
            type="textarea"
            :rows="3"
            maxlength="500"
          />
        </el-form-item>

        <el-form-item label="更换旅行封面">
          <div class="edit-cover-grid">
            <button
              v-for="cover in destinationCovers"
              :key="cover.id"
              type="button"
              class="edit-cover-option"
              :class="{ selected: editForm.coverImage === cover.image }"
              @click="editForm.coverImage = cover.image"
            >
              <img :src="cover.image" :alt="cover.name" />
              <span>{{ cover.name }}</span>
              <el-icon v-if="editForm.coverImage === cover.image">
                <Check />
              </el-icon>
            </button>
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="saving"
          @click="saveEdit"
        >
          保存修改
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.detail-page {
  width: 100%;
  padding-bottom: 30px;
  color: #293f5e;
}

.page-heading,
.section-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 22px;
}

.section-en {
  color: #438cf5;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 1.8px;
}

.page-heading h1 {
  margin: 8px 0;
  font-size: 27px;
}

.page-heading p,
.section-heading p {
  margin: 0;
  color: #91a2b9;
  font-size: 13px;
}

.loading-card {
  padding: 25px;
  background: white;
  border-radius: 16px;
}

.trip-hero {
  position: relative;
  height: 300px;
  overflow: hidden;
  border-radius: 20px;
  background: #dfe9f2;
  box-shadow: 0 12px 28px rgba(35, 60, 90, .09);
}

.trip-hero > img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-shade {
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, rgba(9, 28, 47, .78), rgba(9, 28, 47, .1));
}

.hero-content {
  position: absolute;
  bottom: 35px;
  left: 35px;
  max-width: 70%;
  color: white;
}
/* 旅行状态标签：提高图片上的文字对比度 */
.hero-content :deep(.trip-status-tag) {
  color: #ffffff !important;
  background: #176b55 !important;
  border: 1px solid rgba(255, 255, 255, .45) !important;
  border-radius: 7px;
  padding: 5px 12px;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: .3px;
  box-shadow: 0 3px 10px rgba(0, 0, 0, .2);
}
.hero-content h2 {
  margin: 14px 0 10px;
  font-size: 32px;
}

.hero-content p {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 0 0 10px;
  font-size: 14px;
}

.hero-content > span {
  color: rgba(255,255,255,.82);
  font-size: 13px;
}

.hero-edit {
  position: absolute;
  top: 20px;
  right: 20px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-top: 22px;
}

.info-card {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 7px;
  padding: 20px;
  border: 1px solid #e9eef5;
  border-radius: 15px;
  background: white;
}

.info-icon,
.function-icon {
  display: grid;
  width: 39px;
  height: 39px;
  place-items: center;
  border-radius: 12px;
  font-size: 19px;
}

.info-icon.blue { background: #edf4ff; color: #438cf5; }
.info-icon.green { background: #eaf8f2; color: #25b395; }
.info-icon.orange { background: #fff5e9; color: #e9a34b; }
.info-icon.purple { background: #f3efff; color: #9272e9; }

.info-card > span {
  margin-top: 5px;
  color: #8b9db3;
  font-size: 12px;
}

.info-card > strong {
  color: #293f5e;
  font-size: 21px;
}

.info-card > small {
  color: #a1afc0;
  font-size: 11px;
}

.feature-section {
  margin-top: 34px;
}

.section-heading h2 {
  margin: 7px 0;
  font-size: 21px;
}

.function-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.function-card {
  display: flex;
  min-width: 0;
  min-height: 190px;
  flex-direction: column;
  align-items: flex-start;
  padding: 21px;
  border: 1px solid #e9eef5;
  border-radius: 16px;
  background: white;
  text-align: left;
}

button.function-card {
  cursor: pointer;
  transition: transform .2s, box-shadow .2s;
}

button.function-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 25px rgba(40, 70, 110, .08);
}

.function-icon {
  margin-bottom: 12px;
  background: #edf4ff;
  color: #438cf5;
}

.function-card > span {
  color: #9aabc0;
  font-size: 9px;
  font-weight: 800;
  letter-spacing: 1.2px;
}

.function-card h3 {
  margin: 8px 0;
  color: #304866;
  font-size: 18px;
}

.function-card p {
  margin: 0 0 14px;
  color: #8798ae;
  font-size: 12px;
}

.function-card b {
  margin-top: auto;
  color: #438cf5;
  font-size: 12px;
}

.collaboration .function-icon { background: #f5f0ff; color: #9272e9; }
.expense .function-icon { background: #fff6e9; color: #e5a04b; }
.sharing .function-icon { background: #edf8f8; color: #319eaa; }

.project-footer {
  display: flex;
  align-items: center;
  gap: 30px;
  margin-top: 22px;
  padding: 18px 20px;
  border: 1px solid #e9eef5;
  border-radius: 13px;
  background: white;
}

.project-footer > div {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.project-footer span {
  color: #9aa9ba;
  font-size: 11px;
}

.project-footer strong {
  color: #526984;
  font-size: 12px;
}

.project-footer .el-button {
  margin-left: auto;
}

.edit-date-row {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 15px;
}

.edit-cover-grid {
  display: grid;
  width: 100%;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
}

.edit-cover-option {
  position: relative;
  min-width: 0;
  padding: 0;
  overflow: hidden;
  border: 2px solid transparent;
  border-radius: 9px;
  background: #f5f8fc;
  cursor: pointer;
}

.edit-cover-option.selected {
  border-color: #438cf5;
}

.edit-cover-option img {
  display: block;
  width: 100%;
  height: 65px;
  object-fit: cover;
}

.edit-cover-option span {
  display: block;
  overflow: hidden;
  padding: 6px 3px;
  color: #526984;
  font-size: 10px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.edit-cover-option .el-icon {
  position: absolute;
  top: 5px;
  right: 5px;
  display: grid;
  width: 21px;
  height: 21px;
  place-items: center;
  border-radius: 50%;
  background: #438cf5;
  color: white;
}

@media (max-width: 850px) {
  .info-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 600px) {
  .trip-hero { height: 260px; }
  .hero-content { right: 18px; bottom: 22px; left: 18px; max-width: none; }
  .hero-content h2 { font-size: 24px; }
  .function-grid { grid-template-columns: 1fr; }
  .project-footer { align-items: flex-start; flex-direction: column; gap: 15px; }
  .project-footer .el-button { margin-left: 0; }
  .edit-cover-grid { grid-template-columns: repeat(3, minmax(0, 1fr)); }
  .edit-date-row { grid-template-columns: 1fr; gap: 0; }
}
</style>
