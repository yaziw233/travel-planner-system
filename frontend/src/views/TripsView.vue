
<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { tripsApi, type Trip, type TripStatus } from '../api/trips'

const router = useRouter()

const trips = ref<Trip[]>([])
const loading = ref(false)
const errorMessage = ref('')
const searchKeyword = ref('')
const activeFilter = ref<'active' | 'archived' | 'all'>('active')

const defaultCover = '/images/destinations/guilin-li-river.jpg'

const filteredTrips = computed(() => {
  if (activeFilter.value === 'all') {
    return trips.value
  }

  const expectedStatus =
    activeFilter.value === 'active' ? 'ACTIVE' : 'ARCHIVED'

  return trips.value.filter(trip => trip.status === expectedStatus)
})

const activeCount = computed(
  () => trips.value.filter(trip => trip.status === 'ACTIVE').length
)

const archivedCount = computed(
  () => trips.value.filter(trip => trip.status === 'ARCHIVED').length
)

function getTripId(trip: Trip): string {
  return String(trip.tripId)
}

function formatDate(value: string): string {
  if (!value) return '日期待定'

  const date = new Date(`${value.slice(0, 10)}T00:00:00`)

  if (Number.isNaN(date.getTime())) return value

  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日`
}

function getDuration(trip: Trip): number {
  const start = new Date(`${trip.startDate}T00:00:00`)
  const end = new Date(`${trip.endDate}T00:00:00`)

  if (
    Number.isNaN(start.getTime()) ||
    Number.isNaN(end.getTime()) ||
    end < start
  ) {
    return 0
  }

  return Math.floor(
    (end.getTime() - start.getTime()) / 86400000
  ) + 1
}

function getCover(trip: Trip): string {
  return trip.coverImage || defaultCover
}

function handleImageError(event: Event) {
  const image = event.target as HTMLImageElement

  if (image && !image.src.endsWith('/guilin-li-river.jpg')) {
    image.src = defaultCover
  }
}

function openTrip(trip: Trip) {
  router.push(`/trips/${getTripId(trip)}`)
}

function createNewTrip() {
  router.push('/trips/create')
}

async function loadTrips() {
  loading.value = true
  errorMessage.value = ''

  try {
    const keyword = searchKeyword.value.trim()

    let result: Trip[]

    if (activeFilter.value === 'all') {
      const [activeTrips, archivedTrips] = await Promise.all([
        tripsApi.list('ACTIVE', keyword),
        tripsApi.list('ARCHIVED', keyword)
      ])

      result = [...activeTrips, ...archivedTrips]
    } else {
      const status: TripStatus =
        activeFilter.value === 'active' ? 'ACTIVE' : 'ARCHIVED'

      result = await tripsApi.list(status, keyword)
    }

    trips.value = result.sort(
      (a, b) =>
        new Date(b.updatedAt).getTime() -
        new Date(a.updatedAt).getTime()
    )
  } catch (error) {
    console.error('加载旅行项目失败：', error)
    errorMessage.value = '旅行项目加载失败，请检查登录状态和网络连接。'
  } finally {
    loading.value = false
  }
}

async function changeFilter(
  filter: 'active' | 'archived' | 'all'
) {
  activeFilter.value = filter
  await loadTrips()
}

async function handleSearch() {
  await loadTrips()
}

async function handleArchive(trip: Trip) {
  try {
    await ElMessageBox.confirm(
      `确定要归档旅行「${trip.name}」吗？归档后可以在已归档列表查看。`,
      '归档确认',
      {
        confirmButtonText: '确认归档',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await tripsApi.archive(trip.tripId)

    ElMessage.success('旅行已归档')
    await loadTrips()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      console.error(error)
      ElMessage.error('归档失败，请稍后重试')
    }
  }
}

async function handleDelete(trip: Trip) {
  try {
    await ElMessageBox.confirm(
      `确定要删除旅行「${trip.name}」吗？`,
      '删除确认',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await tripsApi.delete(trip.tripId)

    ElMessage.success('旅行项目已删除')
    await loadTrips()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      console.error(error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }
}

onMounted(loadTrips)
</script>

<template>
  <div class="trips-page">
    <div class="page-heading">
      <div>
        <span class="section-en">YOUR TRAVEL COLLECTION</span>
        <h1>我的旅行</h1>
        <p>管理你创建和参与的所有旅行计划</p>
      </div>

      <el-button type="primary" size="large" @click="createNewTrip">
        + 创建旅行
      </el-button>
    </div>

    <div class="trip-statistics">
      <div class="stat-card">
        <span>进行中的旅行</span>
        <strong>{{ activeCount }}</strong>
      </div>

      <div class="stat-card">
        <span>已归档旅行</span>
        <strong>{{ archivedCount }}</strong>
      </div>

      <div class="stat-card">
        <span>全部旅行</span>
        <strong>{{ trips.length }}</strong>
      </div>
    </div>

    <div class="list-heading">
      <div>
        <h2>旅行项目</h2>
        <p>每一段旅程，都值得被认真记录</p>
      </div>

      <el-radio-group
        :model-value="activeFilter"
        @change="changeFilter"
      >
        <el-radio-button value="active">未归档</el-radio-button>
        <el-radio-button value="archived">已归档</el-radio-button>
        <el-radio-button value="all">全部</el-radio-button>
      </el-radio-group>
    </div>

    <div class="search-row">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索旅行名称或目的地..."
        clearable
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      />

      <el-button type="primary" plain @click="handleSearch">
        搜索
      </el-button>

      <span>共 {{ filteredTrips.length }} 个项目</span>
    </div>

    <div v-if="loading" class="state-card">
      <el-skeleton :rows="5" animated />
      <p>正在加载旅行项目...</p>
    </div>

    <el-alert
      v-else-if="errorMessage"
      :title="errorMessage"
      type="error"
      show-icon
      :closable="false"
    >
      <el-button size="small" @click="loadTrips">
        重新加载
      </el-button>
    </el-alert>

    <div v-else-if="filteredTrips.length" class="trip-grid">
      <el-card
        v-for="trip in filteredTrips"
        :key="getTripId(trip)"
        shadow="hover"
        class="trip-card"
        :body-style="{ padding: '0' }"
      >
        <div class="trip-cover" @click="openTrip(trip)">
          <img
            :src="getCover(trip)"
            :alt="trip.destination || trip.name"
            @error="handleImageError"
          />

          <span
            class="trip-status"
            :class="trip.status === 'ARCHIVED' ? 'archived' : 'active'"
          >
            {{ trip.status === 'ARCHIVED' ? '已归档' : '进行中' }}
          </span>

          <div class="cover-caption">
            <strong>{{ trip.destination }}</strong>
            <span>{{ trip.name }}</span>
          </div>
        </div>

        <div class="trip-content">
          <h3>{{ trip.name }}</h3>

          <div class="trip-info">
            <span>📅 {{ formatDate(trip.startDate) }} — {{ formatDate(trip.endDate) }}</span>
            <strong>{{ getDuration(trip) }} 天</strong>
          </div>

          <div class="trip-info">
            <span>👥 {{ trip.plannedPeople }} 人出行</span>
            <span v-if="trip.budget !== null">
              预算 ¥{{ trip.budget }}
            </span>
          </div>

          <p class="trip-description">
            {{ trip.description || '这段旅程还没有填写介绍。' }}
          </p>
        </div>

        <div class="trip-actions">
          <el-button
            text
            type="primary"
            @click="openTrip(trip)"
          >
            查看详情 →
          </el-button>

          <el-button
            v-if="trip.status === 'ACTIVE'"
            text
            @click="handleArchive(trip)"
          >
            归档
          </el-button>

          <el-button
            text
            type="danger"
            @click="handleDelete(trip)"
          >
            删除
          </el-button>
        </div>
      </el-card>
    </div>

    <el-empty
      v-else
      :description="
        searchKeyword
          ? '没有找到符合条件的旅行项目'
          : '暂时还没有旅行项目，开始创建你的第一段旅程吧'
      "
    >
      <el-button type="primary" @click="createNewTrip">
        创建旅行
      </el-button>
    </el-empty>
  </div>
</template>

<style scoped>
.trips-page {
  width: 100%;
}

.page-heading,
.list-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 25px;
}

.section-en {
  color: #409eff;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 2px;
}

.page-heading h1 {
  margin: 9px 0;
  font-size: 28px;
  color: #273e5e;
}

.page-heading p,
.list-heading p {
  margin: 0;
  color: #91a2b9;
}

.trip-statistics {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 36px;
}

.stat-card {
  padding: 20px 24px;
  background: white;
  border: 1px solid #e7edf5;
  border-radius: 14px;
  box-shadow: 0 5px 18px rgba(42, 70, 110, 0.04);
}

.stat-card span {
  display: block;
  color: #899bb2;
  font-size: 13px;
}

.stat-card strong {
  display: block;
  margin-top: 8px;
  color: #293f5e;
  font-size: 28px;
}

.list-heading {
  margin-bottom: 18px;
}

.list-heading h2 {
  margin: 0 0 8px;
  color: #293f5e;
  font-size: 22px;
}

.search-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
}

.search-row .el-input {
  max-width: 560px;
}

.search-row > span {
  color: #91a2b9;
  white-space: nowrap;
  font-size: 13px;
}

.trip-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 22px;
}

.trip-card {
  overflow: hidden;
  border-radius: 16px;
  border-color: #e6edf5;
}

.trip-cover {
  position: relative;
  height: 225px;
  overflow: hidden;
  cursor: pointer;
  background: #e8eff7;
}

.trip-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.35s ease;
}

.trip-cover:hover img {
  transform: scale(1.04);
}

.trip-status {
  position: absolute;
  top: 15px;
  left: 15px;
  padding: 7px 13px;
  border-radius: 20px;
  background: white;
  font-size: 12px;
}

.trip-status.active {
  color: #16a477;
}

.trip-status.archived {
  color: #909399;
}

.cover-caption {
  position: absolute;
  right: 0;
  bottom: 0;
  left: 0;
  display: flex;
  flex-direction: column;
  gap: 5px;
  padding: 35px 20px 18px;
  color: white;
  background: linear-gradient(transparent, rgba(10, 25, 42, 0.75));
}

.cover-caption strong {
  font-size: 22px;
}

.cover-caption span {
  font-size: 14px;
}

.trip-content {
  padding: 18px 20px 8px;
}

.trip-content h3 {
  margin: 0 0 18px;
  color: #293f5e;
  font-size: 19px;
}

.trip-info {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 13px;
  color: #8295af;
  font-size: 13px;
}

.trip-info strong {
  color: #3988e8;
}

.trip-description {
  overflow: hidden;
  color: #95a4b8;
  font-size: 13px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.trip-actions {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding: 10px 14px;
  border-top: 1px solid #edf1f6;
  background: #fbfcfe;
}

.state-card {
  padding: 30px;
  background: white;
  border-radius: 14px;
}

.state-card p {
  color: #91a2b9;
  text-align: center;
}

@media (max-width: 768px) {
  .trip-grid {
    grid-template-columns: 1fr;
  }

  .trip-statistics {
    grid-template-columns: 1fr;
  }

  .list-heading {
    align-items: flex-start;
    flex-direction: column;
  }

  .search-row {
    flex-wrap: wrap;
  }

  .search-row .el-input {
    max-width: none;
    width: 100%;
  }
}
</style>
