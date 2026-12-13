
<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Calendar,
  User,
  Location,
  Search,
  Plus,
  Edit,
  FolderChecked,
  RefreshLeft,
  Suitcase,
  ArrowRight,
  Picture
} from '@element-plus/icons-vue'

import {
  getTrips,
  archiveTrip,
  restoreTrip,
  type Trip
} from '../utils/tripStorage'

const router = useRouter()

const trips = ref<Trip[]>([])
const searchKeyword = ref('')
const activeFilter = ref<'active' | 'archived' | 'all'>('active')
const failedCoverIds = ref<string[]>([])

// 默认旅行封面：根据旅行项目稳定分配
const defaultCovers = [
  'https://images.unsplash.com/photo-1501785888041-af3ef285b470?w=900&q=85',
  'https://images.unsplash.com/photo-1516483638261-f4dbaf036963?w=900&q=85',
  'https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=900&q=85',
  'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?w=900&q=85',
  'https://images.unsplash.com/photo-1470770841072-f978cf4d019e?w=900&q=85',
  'https://images.unsplash.com/photo-1518837695005-2083093ee35b?w=900&q=85'
]

// 加载旅行数据
function loadTrips() {
  trips.value = getTrips()
}

// 获取本地日期，避免 UTC 时区造成日期偏差
function getLocalDateKey(date = new Date()) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')

  return `${year}-${month}-${day}`
}

// 获取默认封面

function getDefaultCover(trip: Trip) {
  // 根据旅行项目在原始列表中的位置分配图片
  const index = trips.value.findIndex(item => item.id === trip.id)

  const safeIndex = index >= 0 ? index : 0

  return defaultCovers[safeIndex % defaultCovers.length]!
}


// 判断封面是否加载失败
function hasCoverFailed(id: string) {
  return failedCoverIds.value.includes(id)
}

function handleCoverError(id: string) {
  if (!hasCoverFailed(id)) {
    failedCoverIds.value = [...failedCoverIds.value, id]
  }
}

// 判断旅行状态
function getTripStatus(trip: Trip) {
  const today = getLocalDateKey()

  if (!trip.startDate || !trip.endDate) {
    return {
      label: '日期待定',
      type: 'info' as const
    }
  }

  if (trip.endDate < today) {
    return {
      label: '已结束',
      type: 'info' as const
    }
  }

  if (trip.startDate > today) {
    return {
      label: '待出行',
      type: 'warning' as const
    }
  }

  return {
    label: '进行中',
    type: 'success' as const
  }
}

// 统计数据
const activeTripsCount = computed(() =>
  trips.value.filter(trip => !trip.archived).length
)

const upcomingTripsCount = computed(() => {
  const today = getLocalDateKey()

  return trips.value.filter(
    trip =>
      !trip.archived &&
      !!trip.startDate &&
      trip.startDate > today
  ).length
})

const totalTravelers = computed(() =>
  trips.value
    .filter(trip => !trip.archived)
    .reduce(
      (total, trip) => total + (Number(trip.people) || 0),
      0
    )
)

// 搜索与筛选
const filteredTrips = computed(() => {
  const keyword = searchKeyword.value.trim().toLowerCase()

  return trips.value
    .filter(trip => {
      const matchesFilter =
        activeFilter.value === 'all' ||
        (activeFilter.value === 'archived'
          ? !!trip.archived
          : !trip.archived)

      const matchesSearch =
        !keyword ||
        String(trip.name || '').toLowerCase().includes(keyword) ||
        String(trip.destination || '').toLowerCase().includes(keyword)

      return matchesFilter && matchesSearch
    })
    .sort((a, b) => b.createdAt.localeCompare(a.createdAt))
})

// 日期格式化
function formatDate(date: string) {
  if (!date) return '日期待定'

  const parts = date.split('-')

  if (parts.length !== 3) return date

  return `${parts[0]}年${Number(parts[1])}月${Number(parts[2])}日`
}

// 查看详情
function openTrip(id: string) {
  router.push(`/trips/${id}`)
}

// 创建旅行
function createNewTrip() {
  router.push('/trips/create')
}

// 编辑旅行
function editTrip(id: string) {
  // 后续在项目详情页中完善编辑表单
  router.push(`/trips/${id}`)
}

// 归档旅行
async function handleArchive(trip: Trip) {
  try {
    await ElMessageBox.confirm(
      `确定要归档「${trip.name}」吗？归档后仍然可以恢复。`,
      '归档确认',
      {
        confirmButtonText: '确认归档',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    archiveTrip(trip.id)
    loadTrips()
    ElMessage.success('旅行项目已归档')
  } catch {
    // 用户取消操作
  }
}

// 恢复旅行
function handleRestore(id: string) {
  restoreTrip(id)
  loadTrips()
  ElMessage.success('旅行项目已恢复')
}

onMounted(loadTrips)
</script>

<template>
  <div class="trips-page">
    <!-- 页面标题 -->
    <header class="page-heading">
      <div>
        <div class="eyebrow">MY JOURNEYS</div>
        <h1>我的旅行</h1>
        <p>每一段旅程，都值得被认真记录</p>
      </div>

      <el-button
        type="primary"
        size="large"
        class="create-button"
        @click="createNewTrip"
      >
        <el-icon><Plus /></el-icon>
        创建旅行
      </el-button>
    </header>

    <!-- 数据统计 -->
    <section class="statistics">
      <div class="stat-card stat-blue">
        <div class="stat-icon">
          <el-icon><Suitcase /></el-icon>
        </div>
        <div class="stat-label">旅行项目总数</div>
        <strong>{{ activeTripsCount }}</strong>
        <span class="stat-description">当前未归档的旅行</span>
        <span class="stat-decoration">TRIPS</span>
      </div>

      <div class="stat-card stat-green">
        <div class="stat-icon">
          <el-icon><Calendar /></el-icon>
        </div>
        <div class="stat-label">即将出行</div>
        <strong>{{ upcomingTripsCount }}</strong>
        <span class="stat-description">正在期待的下一段旅程</span>
        <span class="stat-decoration">UPCOMING</span>
      </div>

      <div class="stat-card stat-orange">
        <div class="stat-icon">
          <el-icon><User /></el-icon>
        </div>
        <div class="stat-label">累计出行人数</div>
        <strong>{{ totalTravelers }}</strong>
        <span class="stat-description">各项目计划人数之和</span>
        <span class="stat-decoration">TRAVELERS</span>
      </div>
    </section>

    <!-- 项目列表 -->
    <section class="list-section">
      <div class="list-heading">
        <div>
          <div class="eyebrow">YOUR TRAVEL COLLECTION</div>
          <h2>旅行项目</h2>
          <p>管理你创建和参与的所有旅行计划</p>
        </div>

        <el-radio-group v-model="activeFilter" class="filter-group">
          <el-radio-button value="active">未归档</el-radio-button>
          <el-radio-button value="archived">已归档</el-radio-button>
          <el-radio-button value="all">全部</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 搜索 -->
      <div class="search-row">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索旅行名称或目的地..."
          clearable
          class="search-input"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <span class="result-count">
          共 {{ filteredTrips.length }} 个项目
        </span>
      </div>

      <!-- 旅行卡片 -->
      <div v-if="filteredTrips.length" class="trip-grid">
        <el-card
          v-for="trip in filteredTrips"
          :key="trip.id"
          shadow="hover"
          class="trip-card"
          :body-style="{ padding: '0' }"
        >
          <!-- 旅行封面 -->
          <div
            class="trip-cover"
            @click="openTrip(trip.id)"
          >
            <img
              v-if="!hasCoverFailed(trip.id)"
              :src="trip.coverImage || getDefaultCover(trip)"
              :alt="trip.name"
              @error="handleCoverError(trip.id)"
            />

            <div v-else class="cover-fallback">
              <el-icon :size="38"><Picture /></el-icon>
              <span>{{ trip.destination || '旅行目的地' }}</span>
            </div>

            <div class="cover-overlay"></div>

            <el-tag
              class="status-tag"
              :type="trip.archived ? 'info' : getTripStatus(trip).type"
              effect="light"
            >
              {{ trip.archived ? '已归档' : getTripStatus(trip).label }}
            </el-tag>

            <span class="cover-number">
              {{ String(filteredTrips.indexOf(trip) + 1).padStart(2, '0') }}
            </span>

            <div class="cover-title">
              {{ trip.destination || '探索未知的旅程' }}
            </div>
          </div>

          <!-- 项目信息 -->
          <div class="trip-content">
            <h3 @click="openTrip(trip.id)">
              {{ trip.name || '未命名旅行' }}
            </h3>

            <p class="destination">
              <el-icon><Location /></el-icon>
              {{ trip.destination || '目的地待定' }}
            </p>

            <div class="trip-meta">
              <div>
                <el-icon><Calendar /></el-icon>
                <span>
                  {{ formatDate(trip.startDate) }}
                  — {{ formatDate(trip.endDate) }}
                </span>
              </div>

              <div>
                <el-icon><User /></el-icon>
                <span>{{ trip.people || 0 }} 人出行</span>
              </div>
            </div>

            <div v-if="trip.budget" class="budget-info">
              旅行预算：¥{{ Number(trip.budget).toLocaleString('zh-CN') }}
            </div>
          </div>

          <!-- 卡片底部 -->
          <div class="trip-footer">
            <span class="trip-role">
              {{ trip.role === 'member' ? '项目成员' : '项目创建者' }}
            </span>

            <div class="card-actions">
              <el-button
                v-if="trip.archived"
                text
                type="success"
                title="恢复旅行"
                @click="handleRestore(trip.id)"
              >
                <el-icon><RefreshLeft /></el-icon>
                恢复
              </el-button>

              <template v-else>
                <el-button
                  text
                  title="归档旅行"
                  @click="handleArchive(trip)"
                >
                  <el-icon><FolderChecked /></el-icon>
                  归档
                </el-button>

                <el-button
                  text
                  type="primary"
                  title="编辑旅行"
                  @click="editTrip(trip.id)"
                >
                  <el-icon><Edit /></el-icon>
                  编辑
                </el-button>
              </template>

              <el-button
                text
                type="primary"
                @click="openTrip(trip.id)"
              >
                详情
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 空数据 -->
      <el-card v-else class="empty-card" shadow="never">
        <el-empty
          :description="
            searchKeyword
              ? '没有找到符合条件的旅行项目'
              : activeFilter === 'archived'
                ? '暂时没有已归档的旅行'
                : activeFilter === 'active'
                  ? '还没有创建旅行项目，开启你的第一段旅程吧！'
                  : '目前没有旅行项目'
          "
        >
          <el-button
            v-if="activeFilter !== 'archived' && !searchKeyword"
            type="primary"
            @click="createNewTrip"
          >
            <el-icon><Plus /></el-icon>
            创建第一场旅行
          </el-button>
        </el-empty>
      </el-card>
    </section>
  </div>
</template>

<style scoped>
.trips-page {
  width: 100%;
  max-width: 1500px;
  margin: 0 auto;
  padding: 30px 28px 42px;
  color: #263b59;
}

.page-heading,
.list-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
}

.page-heading {
  margin-bottom: 25px;
}

.eyebrow {
  margin-bottom: 7px;
  color: #438df5;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 2px;
}

.page-heading h1 {
  margin: 0 0 8px;
  font-size: 27px;
  font-weight: 750;
}

.page-heading p,
.list-heading p {
  margin: 0;
  color: #91a0b5;
  font-size: 13px;
}

.create-button {
  border-radius: 9px;
  padding: 0 20px;
  box-shadow: 0 4px 12px rgb(64 158 255 / 20%);
}

.statistics {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 17px;
  margin-bottom: 38px;
}

.stat-card {
  position: relative;
  min-height: 145px;
  padding: 20px;
  overflow: hidden;
  border: 1px solid transparent;
  border-radius: 16px;
}

.stat-blue {
  background: linear-gradient(135deg, #edf5ff, #e7f0ff);
  border-color: #e0edff;
}

.stat-green {
  background: linear-gradient(135deg, #effaf5, #e7f7f1);
  border-color: #ddf2e8;
}

.stat-orange {
  background: linear-gradient(135deg, #fff8ed, #fff0df);
  border-color: #f9ead8;
}

.stat-icon {
  display: flex;
  width: 36px;
  height: 36px;
  justify-content: center;
  align-items: center;
  margin-bottom: 12px;
  border-radius: 11px;
  background: rgb(255 255 255 / 85%);
  font-size: 18px;
  color: #438df5;
}

.stat-green .stat-icon {
  color: #36b78d;
}

.stat-orange .stat-icon {
  color: #f1a34d;
}

.stat-label {
  margin-bottom: 4px;
  color: #71839c;
  font-size: 12px;
}

.stat-card strong {
  display: block;
  position: relative;
  z-index: 1;
  font-size: 28px;
  color: #263b59;
}

.stat-description {
  display: block;
  margin-top: 5px;
  color: #9aa9bb;
  font-size: 11px;
}

.stat-decoration {
  position: absolute;
  right: 15px;
  bottom: 8px;
  color: rgb(64 139 245 / 9%);
  font-size: 21px;
  font-weight: 900;
  letter-spacing: 1px;
}

.stat-green .stat-decoration {
  color: rgb(54 183 141 / 10%);
}

.stat-orange .stat-decoration {
  color: rgb(241 163 77 / 11%);
}

.list-heading {
  margin-bottom: 20px;
}

.list-heading h2 {
  margin: 0 0 7px;
  font-size: 21px;
  font-weight: 750;
}

.filter-group {
  flex-shrink: 0;
}

.search-row {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 22px;
}

.search-input {
  max-width: 420px;
}

.search-input :deep(.el-input__wrapper) {
  min-height: 40px;
  border-radius: 10px;
  box-shadow: 0 0 0 1px #e6ebf2 inset;
}

.result-count {
  flex-shrink: 0;
  color: #95a3b5;
  font-size: 12px;
}

.trip-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 20px;
}

.trip-card {
  min-width: 0;
  overflow: hidden;
  border-color: #e9eef5;
  border-radius: 14px;
  transition: transform 0.25s, box-shadow 0.25s;
}

.trip-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 25px rgb(35 55 80 / 9%);
}

.trip-cover {
  position: relative;
  height: 175px;
  overflow: hidden;
  cursor: pointer;
  background: #e7f0ff;
}

.trip-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s;
}

.trip-card:hover .trip-cover img {
  transform: scale(1.055);
}

.cover-overlay {
  position: absolute;
  inset: 40% 0 0;
  background: linear-gradient(transparent, rgb(12 28 48 / 42%));
  pointer-events: none;
}

.cover-fallback {
  display: flex;
  width: 100%;
  height: 100%;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #438df5;
  background: linear-gradient(135deg, #dceaff, #edf5ff);
}

.status-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  z-index: 2;
  border-radius: 7px;
}

.cover-number {
  position: absolute;
  top: 14px;
  right: 14px;
  color: #fff;
  font-size: 12px;
  font-weight: 800;
  text-shadow: 0 1px 5px rgb(0 0 0 / 40%);
}

.cover-title {
  position: absolute;
  right: 16px;
  bottom: 14px;
  left: 16px;
  z-index: 2;
  overflow: hidden;
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
  text-shadow: 0 1px 5px rgb(0 0 0 / 40%);
}

.trip-content {
  padding: 17px 17px 15px;
}

.trip-content h3 {
  margin: 0 0 8px;
  overflow: hidden;
  color: #293e5c;
  font-size: 17px;
  font-weight: 700;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
}

.trip-content h3:hover {
  color: #409eff;
}

.destination {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 0 0 16px;
  color: #8998ac;
  font-size: 12px;
}

.trip-meta {
  display: flex;
  flex-direction: column;
  gap: 11px;
  color: #71839b;
  font-size: 12px;
}

.trip-meta div {
  display: flex;
  align-items: center;
  gap: 8px;
}

.budget-info {
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid #f0f2f6;
  color: #438df5;
  font-size: 12px;
}

.trip-footer {
  min-height: 49px;
  padding: 6px 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 5px;
  border-top: 1px solid #edf0f5;
  background: #fbfcfe;
}

.trip-role {
  flex-shrink: 0;
  color: #8b98aa;
  font-size: 11px;
}

.card-actions {
  display: flex;
  align-items: center;
  gap: 0;
}

.card-actions :deep(.el-button) {
  padding: 6px;
  font-size: 12px;
}

.empty-card {
  min-height: 320px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
}

@media (max-width: 1100px) {
  .trip-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 650px) {
  .trips-page {
    padding: 20px 14px 32px;
  }

  .page-heading,
  .list-heading {
    align-items: flex-start;
    flex-direction: column;
  }

  .statistics {
    grid-template-columns: 1fr;
  }

  .trip-grid {
    grid-template-columns: 1fr;
  }

  .search-row {
    flex-wrap: wrap;
  }

  .search-input {
    max-width: none;
  }
}
</style>
