<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { expensesApi, type ExpenseStatistics } from '../api/expenses'
import { useRouter } from 'vue-router'
import { tripsApi } from '../api/trips'
import { destinationCovers } from '../utils/destinationCovers'
import DashboardShare from './sharing/DashboardShare.vue'
const shareOpen = ref(false)

type Destination = {
  name: string
  location: string
  image: string
  description: string
  highlights: string[]
}
type HeroPhoto = {
  src: string
  alt: string
  caption: string
  position: 'main' | 'beach' | 'city'
}
type Feature = {
  title: string
  english: string
  description: string
  icon: string
  tone: string
  status: string
  preview: 'itinerary' | 'collaboration' | 'map' | 'expense' | 'sharing'
  placement: string
  outputs: string[]
  detail: string
}

const router = useRouter()
interface DashboardTrip {
  coverImage: string | null
  id: string
  name: string
  destination: string
  startDate: string
  endDate: string
  people: number
  budget: number | string | null
  createdAt: string
}

const trips = ref<DashboardTrip[]>([])
// 工作台费用看板
const selectedExpenseTripId = ref('')
const expenseStats = ref<ExpenseStatistics | null>(null)
const expenseLoading = ref(false)
const expenseError = ref('')

const selectedExpenseTrip = computed(() =>
  trips.value.find(t => t.id === selectedExpenseTripId.value)
)

const expenseBudget = computed(() => {
  const value = Number(selectedExpenseTrip.value?.budget ?? 0)
  return Number.isFinite(value) && value > 0 ? value : 0
})

const expenseSpent = computed(() =>
  Number(expenseStats.value?.totalAmount ?? 0)
)

const expenseAverage = computed(() =>
  expenseStats.value?.averageAmount == null
    ? null
    : Number(expenseStats.value.averageAmount)
)

const expensePercent = computed(() => {
  if (!expenseBudget.value) return 0
  return Math.min(100, Math.max(
    0,
    expenseSpent.value / expenseBudget.value * 100
  ))
})

// 人均费用占预算比例，用于第三层黄色圆环。
const expenseAveragePercent = computed(() => {
  if (!expenseBudget.value || expenseAverage.value === null) return 0
  const value = expenseAverage.value / expenseBudget.value * 100
  return Number.isFinite(value) ? Math.min(100, Math.max(0, value)) : 0
})

function formatMoney(value: number | string | null | undefined) {
  const amount = Number(value ?? 0)
  return Number.isFinite(amount)
    ? `¥${amount.toLocaleString('zh-CN', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
      })}`
    : '—'
}

async function loadExpenseStats() {
  const tripId = selectedExpenseTripId.value

  expenseStats.value = null
  expenseError.value = ''

  if (!tripId) return

  expenseLoading.value = true

  try {
    expenseStats.value = await expensesApi.statistics(tripId)
  } catch (error) {
    console.error('工作台费用统计加载失败：', error)
    expenseError.value = '费用统计暂时无法加载，请进入费用管理查看。'
  } finally {
    expenseLoading.value = false
  }
}
const currentMonth = ref(new Date(new Date().getFullYear(), new Date().getMonth(), 1))
const destinationDialogVisible = ref(false)
const allDestinationsVisible = ref(false)
const selectedDestination = ref<Destination | null>(null)

// 欢迎区照片池：每次进入工作台随机挑选三张，避免每次看到相同拼贴。
const heroPhotoPool: Omit<HeroPhoto, 'position'>[] = [
  {
    src: 'https://images.unsplash.com/photo-1516483638261-f4dbaf036963?w=900&q=85',
    alt: '意大利海岸彩色村庄',
    caption: 'COASTAL TOWN · 01'
  },
  {
    src: 'https://images.unsplash.com/photo-1501785888041-af3ef285b470?w=900&q=85',
    alt: '阿尔卑斯山湖泊',
    caption: 'ALPINE LAKE · 02'
  },
  {
    src: 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=900&q=85',
    alt: '阳光下的热带海滩',
    caption: 'SEA & SUN · 03'
  },
  {
    src: 'https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?w=900&q=85',
    alt: '京都传统街巷',
    caption: 'OLD KYOTO · 04'
  },
  {
    src: 'https://images.unsplash.com/photo-1470770841072-f978cf4d019e?w=900&q=85',
    alt: '山间湖泊与木屋',
    caption: 'LAKE ESCAPE · 05'
  },
  {
    src: 'https://images.unsplash.com/photo-1519681393784-d120267933ba?w=900&q=85',
    alt: '星空下的雪山',
    caption: 'NIGHT SKY · 06'
  },
  {
    src: 'https://images.unsplash.com/photo-1518837695005-2083093ee35b?w=900&q=85',
    alt: '海浪与蓝色海面',
    caption: 'OCEAN BLUE · 07'
  },
  {
    src: 'https://images.unsplash.com/photo-1500534623283-312aade485b7?w=900&q=85',
    alt: '绿色山谷与自然风光',
    caption: 'GREEN VALLEY · 08'
  },
  {
    src: 'https://images.unsplash.com/photo-1533105079780-92b9be482077?w=900&q=85',
    alt: '希腊圣托里尼海岛',
    caption: 'ISLAND DAYS · 09'
  },
  {
    src: 'https://images.unsplash.com/photo-1523906834658-6e24ef2386f9?w=900&q=85',
    alt: '威尼斯水城街景',
    caption: 'CITY MOMENTS · 10'
  },
  {
    src: 'https://images.unsplash.com/photo-1530789253388-582c481c54b0?w=900&q=85',
    alt: '山野旅行风景',
    caption: 'WILD JOURNEY · 11'
  },
  {
    src: 'https://images.unsplash.com/photo-1526481280695-3c687fd5432c?w=900&q=85',
    alt: '日本旅行街景',
    caption: 'JAPAN NOTES · 12'
  }
]
const heroPhotos = ref<HeroPhoto[]>([])
let lastHeroPhotoSet = ''


function shuffleHeroPhotos() {
  const shuffled = [...heroPhotoPool]

  // 随机打乱图片顺序
  for (let i = shuffled.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1))

    const currentPhoto = shuffled[i]
    const targetPhoto = shuffled[j]

    if (currentPhoto && targetPhoto) {
      shuffled[i] = targetPhoto
      shuffled[j] = currentPhoto
    }
  }

  // 为三张图片分配展示位置
  const positions: HeroPhoto['position'][] = [
    'main',
    'beach',
    'city'
  ]

  const selected: HeroPhoto[] = shuffled.slice(0, 3).map((photo, index) => ({
    ...photo,
    position: positions[index]!
  }))

  // 用户点击“换一组”时，尽量避免刚好抽到上一组相同的三张。
  let setKey = selected.map(photo => photo.src).sort().join('|')

  if (setKey === lastHeroPhotoSet && shuffled[3]) {
    selected[2] = {
      ...shuffled[3],
      position: 'city'
    }

    setKey = selected.map(photo => photo.src).sort().join('|')
  }

  lastHeroPhotoSet = setKey
  heroPhotos.value = selected
}



function dateKey(date: Date): string {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

function parseDate(value: string): Date | null {
  if (!value) return null
  const [y, m, d] = value.slice(0, 10).split('-').map(Number)
  if (!y || !m || !d) return null
  const date = new Date(y, m - 1, d)
  return Number.isNaN(date.getTime()) ? null : date
}

const today = dateKey(new Date())
const todayText = computed(() => new Intl.DateTimeFormat('zh-CN', {
  year: 'numeric', month: 'long', day: 'numeric', weekday: 'long'
}).format(new Date()))

async function loadTrips() {
  try {
    const result = await tripsApi.list('ACTIVE')

  trips.value = result.map(item => ({
  coverImage: item.coverImage,
  id: String(item.tripId),
  name: item.name,
  destination: item.destination,
  startDate: item.startDate,
  endDate: item.endDate,
  people: Number(item.plannedPeople || 0),
  budget: item.budget,
  createdAt: item.createdAt
}))
if (
  !trips.value.some(t => t.id === selectedExpenseTripId.value)
) {
  selectedExpenseTripId.value = trips.value[0]?.id || ''
}

await loadExpenseStats()
  } catch (error) {
    console.error('工作台旅行数据加载失败：', error)
    trips.value = []
  }
}

onMounted(() => {
  void loadTrips()
  shuffleHeroPhotos()
})

function createNewTrip() {
  router.push('/trips/create')
}
function viewTrips() {
  router.push('/trips')
}

const totalTrips = computed(() => trips.value.length)
const totalMembers = computed(() =>
  trips.value.reduce((sum, trip) => sum + Number(trip.people || 0), 0)
)
const totalDays = computed(() => trips.value.reduce((sum, trip) => {
  const start = parseDate(trip.startDate)
  const end = parseDate(trip.endDate)
  if (!start || !end || end < start) return sum
  return sum + Math.floor((end.getTime() - start.getTime()) / 86400000) + 1
}, 0))
const upcomingTrips = computed(() => trips.value.filter(trip =>
  Boolean(trip.endDate) && trip.endDate.slice(0, 10) >= today
))
const upcomingCount = computed(() => upcomingTrips.value.length)
const nextTrip = computed(() => [...upcomingTrips.value]
  .filter(trip => trip.startDate)
  .sort((a, b) => a.startDate.localeCompare(b.startDate))[0])
const recentTrips = computed(() => [...trips.value]
  .sort((a, b) => new Date(b.createdAt || 0).getTime() - new Date(a.createdAt || 0).getTime())
  .slice(0, 3))

const defaultImage = destinationCovers[0]?.image || ''
function getTripImage(destination: string): string {
  const name = (destination || '').toLowerCase()
  const matched = destinationCovers.find(item =>
    name.includes(item.name.toLowerCase()) ||
    item.name.toLowerCase().includes(name) ||
    name.includes(item.location.toLowerCase())
  )
  return matched?.image || defaultImage
}
function handleImageError(event: Event) {
  const img = event.target as HTMLImageElement
  if (img && img.src !== defaultImage) img.src = defaultImage
}
function formatDate(value: string): string {
  const date = parseDate(value)
  return date ? `${date.getMonth() + 1}月${date.getDate()}日` : '日期待定'
}
function tripDuration(trip: DashboardTrip): number {
  const start = parseDate(trip.startDate)
  const end = parseDate(trip.endDate)
  if (!start || !end || end < start) return 0
  return Math.floor((end.getTime() - start.getTime()) / 86400000) + 1
}
function tripStatus(trip: DashboardTrip): string {
  if (!trip.startDate || !trip.endDate) return '日期待定'
  if (today < trip.startDate.slice(0, 10)) return '即将出发'
  if (today <= trip.endDate.slice(0, 10)) return '旅行进行中'
  return '已结束'
}
function statusClass(trip: DashboardTrip): string {
  if (!trip.startDate || !trip.endDate) return 'status-pending'
  if (today < trip.startDate.slice(0, 10)) return 'status-upcoming'
  if (today <= trip.endDate.slice(0, 10)) return 'status-active'
  return 'status-finished'
}

const destinationStats = computed(() => {
  const map = new Map<string, number>()
  trips.value.forEach(trip => {
    const name = trip.destination?.trim() || '未填写目的地'
    map.set(name, (map.get(name) || 0) + 1)
  })
  const list = [...map.entries()]
    .map(([name, count]) => ({ name, count }))
    .sort((a, b) => b.count - a.count)
    .slice(0, 5)
  const max = Math.max(1, ...list.map(item => item.count))
  return list.map(item => ({ ...item, percent: item.count / max * 100 }))
})

const monthlyStats = computed(() => {
  const result: { label: string; count: number }[] = []
  const now = new Date()
  for (let i = 5; i >= 0; i--) {
    const date = new Date(now.getFullYear(), now.getMonth() - i, 1)
    const count = trips.value.filter(trip => {
      if (!trip.createdAt) return false
      const created = new Date(trip.createdAt)
      return created.getFullYear() === date.getFullYear() && created.getMonth() === date.getMonth()
    }).length
    result.push({ label: `${date.getMonth() + 1}月`, count })
  }
  return result
})
const maxMonthlyCount = computed(() => Math.max(1, ...monthlyStats.value.map(item => item.count)))

const monthTitle = computed(() =>
  `${currentMonth.value.getFullYear()}年${currentMonth.value.getMonth() + 1}月`
)
interface CalendarCell {
  key: string
  day: number
  inCurrentMonth: boolean
  isToday: boolean
  trips: DashboardTrip[]
}
const calendarCells = computed<CalendarCell[]>(() => {
  const year = currentMonth.value.getFullYear()
  const month = currentMonth.value.getMonth()
  const firstDay = new Date(year, month, 1)
  const offset = (firstDay.getDay() + 6) % 7
  const startDate = new Date(year, month, 1 - offset)
  return Array.from({ length: 42 }, (_, index) => {
    const date = new Date(startDate)
    date.setDate(startDate.getDate() + index)
    const key = dateKey(date)
    const dayTrips = trips.value.filter(trip => {
      if (!trip.startDate || !trip.endDate) return false
      return key >= trip.startDate.slice(0, 10) && key <= trip.endDate.slice(0, 10)
    })
    return {
      key,
      day: date.getDate(),
      inCurrentMonth: date.getMonth() === month,
      isToday: key === today,
      trips: dayTrips
    }
  })
})
function changeMonth(offset: number) {
  currentMonth.value = new Date(currentMonth.value.getFullYear(), currentMonth.value.getMonth() + offset, 1)
}
function goToCurrentMonth() {
  const now = new Date()
  currentMonth.value = new Date(now.getFullYear(), now.getMonth(), 1)
}

const inspirations: Destination[] = destinationCovers.map(item => ({
  name: item.name,
  location: item.location,
  image: item.image,
  description: item.description,
  highlights: item.highlights
}))
function openDestination(destination: Destination) {
  selectedDestination.value = destination
  destinationDialogVisible.value = true
}
function openAllDestinations() {
  allDestinationsVisible.value = true
}

const features: Feature[] = [
  {
    title: '每日行程',
    english: 'ITINERARY PLANNER',
    description: '按天安排景点、交通、住宿与活动。',
    icon: '🗓️',
    tone: 'blue',
    status: '已接入',
    preview: 'itinerary',
    placement: '每日行程 · 时间轴与地点地图',
    outputs: ['每日时间轴', '活动新增、编辑与删除', '地点地图', '行程分享'],
    detail: '进入账号中的旅行，按日期查看和管理每天的活动安排。'
  },
  {
    title: '成员协作',
    english: 'TEAM COLLABORATION',
    description: '邀请伙伴加入旅行，管理成员和行程编辑权限。',
    icon: '👥',
    tone: 'purple',
    status: '已接入',
    preview: 'collaboration',
    placement: '旅行详情 · 成员管理',
    outputs: ['生成邀请链接', '成员列表', '成员身份', '行程编辑权限'],
    detail: '选择一段旅行后，可以查看成员、邀请伙伴并管理普通成员的行程编辑权限。'
  },
  {
    title: '景点发现',
    english: 'ATTRACTION DISCOVERY',
    description: '搜索景点、查看游览信息并收藏想去的地点。',
    icon: '🗺️',
    tone: 'green',
    status: '已接入',
    preview: 'map',
    placement: '景点发现 · 我的收藏 · 行程地图',
    outputs: ['景点搜索与筛选', '景点详情', '收藏管理', '地图位置参考'],
    detail: '浏览景点库，按名称、城市和类别筛选，查看景点详情并管理收藏。'
  },
  {
    title: '旅行分享',
    english: 'TRIP SHARING',
    description: '生成只读分享链接，让伙伴查看旅行安排。',
    icon: '🔗',
    tone: 'teal',
    status: '已接入',
    preview: 'sharing',
    placement: '旅行详情 · 分享与导出',
    outputs: ['生成并复制分享链接', '7 天有效期与撤销管理', '访客只读查看公开行程', '浏览器打印行程'],
    detail: '选择一段旅行后，创建者可以生成和撤销分享链接；访客无需登录即可只读查看公开行程信息。'
  }
]

const tripActionDialogVisible = ref(false)
const pendingTripAction = ref<'members' | 'expenses' | null>(null)

function openTripAction(action: 'members' | 'expenses') {
  if (!trips.value.length) {
    router.push({ name: 'trips' })
    return
  }
  pendingTripAction.value = action
  tripActionDialogVisible.value = true
}

function goToTripAction(tripId: string) {
  const action = pendingTripAction.value
  tripActionDialogVisible.value = false
  if (!action) return
  router.push({
    name: action === 'members' ? 'trip-members' : 'trip-expenses',
    params: { id: tripId }
  })
}

function openFeature(feature: Feature) {
  switch (feature.title) {
    case '每日行程':
      router.push({ name: 'itinerary' })
      break
    case '成员协作':
      openTripAction('members')
      break
    case '景点发现':
      router.push({ name: 'pois' })
      break
    case '费用管理':
      openTripAction('expenses')
      break
    case '旅行分享':
      shareOpen.value = true
      break
  }
}
</script>

<template>
  <div class="dashboard-page">
    <section class="welcome-banner">
      <div class="welcome-background" aria-hidden="true">
        <img
          src="https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?w=2200&q=90"
          alt=""
          @error="handleImageError"
        />
      </div>
      <div class="welcome-shade" aria-hidden="true"></div>

      <div class="welcome-content">
        <div class="welcome-topline">
          <span class="welcome-tag"><i></i> TRAVEL TOGETHER <b>·</b> 旅途同行</span>
          <span class="welcome-date">{{ todayText }}</span>
        </div>
        <h1>把想去的地方，<br /><span>变成即将发生的旅程。</span></h1>
        <p class="welcome-description">
          从目的地选择到每日行程安排，<br />
          和伙伴一起，把每一次出发都计划得刚刚好。
        </p>
        <div class="welcome-actions">
          <el-button type="primary" class="welcome-button" @click="createNewTrip">
            <span>＋</span> 创建新旅行 <span class="button-arrow">→</span>
          </el-button>
          <el-button class="welcome-secondary" @click="viewTrips">查看我的旅行</el-button>
        </div>
        <div v-if="nextTrip" class="next-trip-hint">
          <span class="hint-dot"></span>
          下一段旅程：{{ nextTrip.destination || nextTrip.name }}
          <span>·</span>{{ formatDate(nextTrip.startDate) }} 出发
        </div>
        <div v-else class="welcome-note">选一个目的地，开启下一段故事</div>
      </div>

      <div class="hero-photo-collage" aria-label="旅行风景照片">
        <div class="hero-photo-caption">
          <span>TRAVEL SNAPSHOTS</span>
          <small>把世界的不同模样，收进旅程里</small>
          <button type="button" class="hero-photo-refresh" @click="shuffleHeroPhotos">换一组 ↻</button>
        </div>
        <div
          v-for="photo in heroPhotos"
          :key="photo.src"
          class="hero-photo-card"
          :class="`hero-photo-${photo.position}`"
        >
          <img :src="photo.src" :alt="photo.alt" @error="handleImageError" />
          <span>{{ photo.caption }}</span>
        </div>
      </div>

      <div class="hero-bottom-note">
        <span class="hero-bottom-line"></span>
        <span>COLLECT MOMENTS, NOT JUST MILES</span>
      </div>
      <div class="image-floating-card">
        <span class="floating-icon">✈</span>
        <div><strong>{{ totalTrips }} 段旅程</strong><small>已经写进你的旅行清单</small></div>
      </div>
    </section>

    <section class="stats-section">
      <div class="section-heading">
        <div><span class="section-en">YOUR TRAVEL DATA</span><h2>旅行数据概览</h2><p>每一段旅程，都值得被认真记录</p></div>
        <span class="heading-side-note">实时读取本地旅行数据</span>
      </div>
      <div class="stats-grid">
        <div class="stat-card stat-blue"><div class="stat-card-top"><div class="stat-icon">✈</div><span class="stat-index">01</span></div><span class="stat-label">我的旅行</span><strong>{{ totalTrips }}</strong><small>已创建的旅行项目</small><div class="stat-decoration">TRIPS</div></div>
        <div class="stat-card stat-green"><div class="stat-card-top"><div class="stat-icon">♧</div><span class="stat-index">02</span></div><span class="stat-label">累计出行人次</span><strong>{{ totalMembers }}</strong><small>所有旅行参与人数之和</small><div class="stat-decoration">TRAVELERS</div></div>
        <div class="stat-card stat-orange"><div class="stat-card-top"><div class="stat-icon">◷</div><span class="stat-index">03</span></div><span class="stat-label">累计旅行天数</span><strong>{{ totalDays }}</strong><small>所有旅行天数之和</small><div class="stat-decoration">DAYS</div></div>
        <div class="stat-card stat-purple"><div class="stat-card-top"><div class="stat-icon">▣</div><span class="stat-index">04</span></div><span class="stat-label">待出发及进行中</span><strong>{{ upcomingCount }}</strong><small>尚未结束的旅行</small><div class="stat-decoration">UPCOMING</div></div>
      </div>
    </section>

    <section class="main-grid">
      <div class="content-panel trips-panel">
        <div class="panel-heading"><div><span class="section-en">MY JOURNEYS</span><h2>我的旅行</h2><p>最近创建的旅行计划</p></div><button class="text-link" @click="viewTrips">查看全部 <span>→</span></button></div>
        <div v-if="recentTrips.length" class="trip-list">
          <button
            v-for="(trip, index) in recentTrips"
            :key="trip.id"
            class="trip-card"
            @click="viewTrips"
          >
            <div class="trip-cover">
              <img
                :src="trip.coverImage || getTripImage(trip.destination)"
                :alt="trip.destination || trip.name"
                @error="handleImageError"
              />
              <div class="trip-cover-top">
                <span class="trip-status" :class="statusClass(trip)">{{ tripStatus(trip) }}</span>
                <span class="trip-card-index">0{{ index + 1 }}</span>
              </div>
              <div class="trip-cover-caption">
                <strong>{{ trip.destination || '未设置目的地' }}</strong>
                <span>{{ trip.name || '我的旅行计划' }}</span>
              </div>
            </div>
            <div class="trip-info">
              <div class="trip-info-date">
                <span>◷ {{ formatDate(trip.startDate) }} — {{ formatDate(trip.endDate) }}</span>
                <strong>{{ tripDuration(trip) }} 天</strong>
              </div>
              <div class="trip-info-footer">
                <span class="trip-meta-item">♧ {{ trip.people || 0 }} 位参与者</span>
                <span class="trip-meta-item">⌖ {{ trip.destination || '目的地待定' }}</span>
                <span class="trip-card-arrow">↗</span>
              </div>
            </div>
          </button>
        </div>

        <div v-else class="empty-trips">
          <div class="empty-trips-copy">
            <span class="empty-eyebrow">YOUR NEXT CHAPTER</span>
            <h3>下一段旅程，<br /><span>从这里开始。</span></h3>
            <p>挑一个一直想去的地方，把灵感变成计划。目的地、日期和伙伴，都可以慢慢安排。</p>
            <div class="empty-trips-actions">
              <el-button type="primary" class="empty-create-button" @click="createNewTrip">
                创建我的第一段旅行 <span>→</span>
              </el-button>
              <button class="empty-explore-button" @click="openAllDestinations">先看看目的地 ↗</button>
            </div>
            <div class="empty-trips-footnote"><i></i> 从一段简单的计划开始，后面再逐步完善。</div>
          </div>
          <div class="empty-trips-visual">
            <img
              class="empty-main-photo"
              src="https://images.unsplash.com/photo-1501785888041-af3ef285b470?w=1200&q=90"
              alt="山间湖泊与远方风景"
              @error="handleImageError"
            />
            <div class="empty-photo-stamp">
              <span>YOUR NEXT ESCAPE</span>
              <strong>去远方，<br />也去发现新的风景。</strong>
            </div>
            <div class="empty-photo-card">
              <img
                src="https://images.unsplash.com/photo-1516483638261-f4dbaf036963?w=500&q=85"
                alt="意大利海岸旅行风景"
                @error="handleImageError"
              />
              <span>FIND YOUR WAY</span>
            </div>
            <span class="empty-photo-index">01 / 10 DESTINATIONS</span>
          </div>
        </div>
      </div>

      <div class="content-panel calendar-panel">
        <div class="panel-heading"><div><span class="section-en">TRAVEL CALENDAR</span><h2>旅行日历</h2><p>一眼查看你的出行安排</p></div><div class="calendar-controls"><button aria-label="上个月" @click="changeMonth(-1)">‹</button><button class="today-button" @click="goToCurrentMonth">今天</button><button aria-label="下个月" @click="changeMonth(1)">›</button></div></div>
        <div class="calendar-month"><button aria-label="上个月" @click="changeMonth(-1)">‹</button><strong>{{ monthTitle }}</strong><button aria-label="下个月" @click="changeMonth(1)">›</button></div>
        <div class="calendar-grid">
          <div v-for="day in ['一', '二', '三', '四', '五', '六', '日']" :key="day" class="weekday">{{ day }}</div>
          <div v-for="cell in calendarCells" :key="cell.key" class="calendar-cell" :class="{ 'other-month': !cell.inCurrentMonth, 'today-cell': cell.isToday, 'has-trip': cell.trips.length > 0 }" :title="cell.trips.map(trip => trip.name).join('、')">
            <span class="calendar-day">{{ cell.day }}</span>
            <span v-for="trip in cell.trips.slice(0, 2)" :key="trip.id" class="calendar-trip">{{ trip.destination || trip.name }}</span>
            <span v-if="cell.trips.length > 2" class="more-trips">+{{ cell.trips.length - 2 }}</span>
          </div>
        </div>
        <div class="calendar-legend"><span class="legend-dot"></span><small>有旅行安排</small><span class="today-dot"></span><small>今天</small><span class="calendar-total">本月涉及 {{ calendarCells.filter(cell => cell.trips.length).length }} 个日期</span></div>
      </div>
    </section>

    <section class="feature-section">
     <h2>让每段旅程，都有条理</h2><p>行程规划、成员协作、景点发现与旅行分享，让旅程安排更加轻松。</p><span class="coming-soon-note">五大核心功能</span>
      <div class="feature-grid">
        <button
          v-for="feature in features"
          :key="feature.title"
          class="feature-card"
          :class="[`feature-${feature.tone}`, `feature-preview-${feature.preview}`]"
          @click="openFeature(feature)"
        >
          <div class="feature-card-top">
            <span class="feature-icon">{{ feature.icon }}</span>
            <span class="feature-status">{{ feature.status }}</span>
          </div>
          <span class="feature-english">{{ feature.english }}</span>
          <strong class="feature-title">{{ feature.title }}</strong>
          <p class="feature-description">{{ feature.description }}</p>
          <div class="feature-placement">
            <span>展示位置</span>
            <strong>{{ feature.placement }}</strong>
          </div>

          <div class="feature-preview" :class="`preview-${feature.preview}`">
            <span class="preview-label">界面示意</span>

            <template v-if="feature.preview === 'itinerary'">
              <div class="itinerary-preview">
                <div class="itinerary-day">
                  <span>DAY</span>
                  <strong>01</strong>
                  <small>今日安排</small>
                </div>
                <div class="itinerary-lines">
                  <div><i></i><span>景点与活动</span><small>时间 · 地点</small></div>
                  <div><i></i><span>交通与路线</span><small>出行方式</small></div>
                  <div><i></i><span>住宿信息</span><small>入住安排</small></div>
                </div>
              </div>
            </template>

            <template v-else-if="feature.preview === 'collaboration'">
              <div class="collaboration-preview">
                <div class="collaboration-preview-heading">
                  <strong>旅行成员</strong>
                  <span>成员与权限</span>
                </div>
                <div class="collaboration-people">
                  <span class="member-avatar member-avatar-one">A</span>
                  <span class="member-avatar member-avatar-two">B</span>
                  <span class="member-avatar member-avatar-three">C</span>
                  <span class="member-avatar member-avatar-add">＋</span>
                  <small>邀请伙伴加入</small>
                </div>
                <div class="collaboration-roles">
                  <span>创建者</span><span>编辑者</span><span>查看者</span>
                </div>
              </div>
            </template>

            <template v-else-if="feature.preview === 'map'">
              <div class="attraction-map-preview">
                <svg
                  class="attraction-map-art"
                  viewBox="0 0 320 120"
                  preserveAspectRatio="xMidYMid slice"
                  role="img"
                  aria-label="景点地图示意，包含道路、河流、景点标记和游览路线"
                >
                  <rect width="320" height="120" fill="#edf1e9" />
                  <path d="M0 0H91L76 27L36 42L0 35Z" fill="#dcebd8" />
                  <path d="M225 0H320V45L285 53L251 37Z" fill="#dcebd8" />
                  <path d="M0 88L52 73L82 91L73 120H0Z" fill="#dcebd8" />
                  <path d="M245 80L280 67L320 81V120H257Z" fill="#dcebd8" />
                  <path d="M-8 26C31 10 56 47 91 38S145 13 177 29S242 65 329 31" fill="none" stroke="#b9dce5" stroke-width="9" />
                  <path d="M-8 26C31 10 56 47 91 38S145 13 177 29S242 65 329 31" fill="none" stroke="#d7edf0" stroke-width="2" />
                  <g fill="none" stroke="#fff" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M-8 104L63 74L112 81L169 48L220 54L331 7" stroke-width="8" />
                    <path d="M17 -8L42 37L83 64L112 126" stroke-width="7" />
                    <path d="M104 -8L124 31L164 66L181 126" stroke-width="7" />
                    <path d="M207 -8L199 31L231 73L249 126" stroke-width="7" />
                    <path d="M280 -8L267 32L289 67L327 91" stroke-width="7" />
                    <path d="M-8 55L57 49L105 58L152 94L209 99L331 75" stroke-width="5" />
                  </g>
                  <g fill="none" stroke="#d4d8d0" stroke-width="1.1" stroke-linecap="round">
                    <path d="M-8 104L63 74L112 81L169 48L220 54L331 7" />
                    <path d="M17 -8L42 37L83 64L112 126" />
                    <path d="M104 -8L124 31L164 66L181 126" />
                    <path d="M207 -8L199 31L231 73L249 126" />
                    <path d="M280 -8L267 32L289 67L327 91" />
                    <path d="M-8 55L57 49L105 58L152 94L209 99L331 75" />
                  </g>
                  <g fill="#c5d8bd" opacity=".8">
                    <rect x="22" y="51" width="20" height="10" rx="3" transform="rotate(-18 22 51)" />
                    <rect x="142" y="8" width="28" height="12" rx="3" transform="rotate(18 142 8)" />
                    <rect x="261" y="93" width="26" height="11" rx="3" transform="rotate(-12 261 93)" />
                  </g>
                  <g fill="#84958a" font-size="7" font-family="Arial, sans-serif" opacity=".9">
                    <text x="18" y="17">RIVER</text>
                    <text x="218" y="17">PARK</text>
                    <text x="128" y="112">OLD TOWN</text>
                  </g>
                  <path d="M65 82L111 62L166 70L222 39L263 56" fill="none" stroke="#438cf5" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" stroke-dasharray="5 4" />
                  <g>
                    <circle cx="65" cy="82" r="7" fill="#fff" stroke="#438cf5" stroke-width="2.5" />
                    <circle cx="111" cy="62" r="7" fill="#fff" stroke="#438cf5" stroke-width="2.5" />
                    <circle cx="166" cy="70" r="7" fill="#fff" stroke="#438cf5" stroke-width="2.5" />
                    <circle cx="222" cy="39" r="7" fill="#fff" stroke="#438cf5" stroke-width="2.5" />
                    <circle cx="263" cy="56" r="7" fill="#fff" stroke="#438cf5" stroke-width="2.5" />
                    <g fill="#438cf5">
                      <circle cx="65" cy="82" r="2.5" />
                      <circle cx="111" cy="62" r="2.5" />
                      <circle cx="166" cy="70" r="2.5" />
                      <circle cx="222" cy="39" r="2.5" />
                      <circle cx="263" cy="56" r="2.5" />
                    </g>
                  </g>
                </svg>
                <div class="attraction-map-label">
                  <span class="map-label-dot"></span>
                  <strong>当前旅行 · 景点地图</strong>
                </div>
                <div class="attraction-map-count">地点标记 · 游览顺序</div>
              </div>
            </template>

            <template v-else-if="feature.preview === 'expense'">
              <div class="expense-feature-preview">
                <div class="expense-preview-total"><small>旅行支出概览</small><strong>¥ — —</strong></div>
                <div class="expense-preview-bars">
                  <i style="height: 42%"></i><i style="height: 76%"></i><i style="height: 55%"></i><i style="height: 88%"></i><i style="height: 34%"></i>
                </div>
                <div class="expense-preview-legend"><span>分类统计</span><span>成员分摊</span></div>
              </div>
            </template>

            <template v-else-if="feature.preview === 'sharing'">
              <div class="sharing-preview">
                <div class="sharing-preview-heading">
                  <span class="sharing-preview-icon">↗</span>
                  <div><strong>旅行分享链接</strong><small>生成后可复制给伙伴</small></div>
                  <span class="sharing-readonly-tag">只读</span>
                </div>
                <div class="sharing-link-placeholder">
                  <span>从我创建的旅行中选择</span>
                  <b>分享 →</b>
                </div>
                <div class="sharing-preview-foot">
                  <span>有效期 7 天</span>
                  <span>隐私信息默认隐藏</span>
                </div>
              </div>
            </template>

          </div>

          <div class="feature-card-bottom">
            <span class="feature-more">进入功能 <b>→</b></span>
          </div>
        </button>
      </div>
    </section>

<section class="expense-panel">
  <div class="expense-copy">
    <span class="section-en">TRAVEL EXPENSES</span>
    <h2>费用管理 · 旅行开支一目了然</h2>
    <p>从预算设置到共同分摊，让每一笔旅途开支都有记录。</p>

    <label class="expense-trip-select">
      <span>当前统计旅行</span>
      <select
        v-model="selectedExpenseTripId"
        :disabled="!trips.length || expenseLoading"
        @change="loadExpenseStats"
        @click.stop
      >
        <option value="" disabled>请选择旅行</option>
        <option
          v-for="trip in trips"
          :key="trip.id"
          :value="trip.id"
        >
          {{ trip.name }} · {{ trip.destination }}
        </option>
      </select>
    </label>

    <span v-if="expenseError" class="expense-hint" role="status">
      {{ expenseError }}
    </span>
    <span v-else-if="!trips.length" class="expense-hint">
      暂无旅行项目，请先创建一段旅行。
    </span>


    <button
      v-if="selectedExpenseTrip"
      type="button"
      class="expense-entry-button"
      @click="router.push({
        name: 'trip-expenses',
        params: { id: selectedExpenseTrip.id }
      })"
    >
      查看费用详情 →
    </button>
  </div>

  <div class="expense-preview">
    <div class="expense-ring" aria-label="预算、实际支出和人均费用比例">
      <div
        class="ring-layer ring-budget"
        :style="{ '--progress': expenseBudget > 0 ? '100%' : '0%' }"
      ></div>
      <div
        class="ring-layer ring-spent"
        :style="{ '--progress': `${expensePercent}%` }"
      ></div>
      <div
        class="ring-layer ring-average"
        :style="{ '--progress': `${expenseAveragePercent}%` }"
      ></div>
      <div class="expense-ring-inner">
        <span>预算使用</span>
        <strong>
          {{
            expenseLoading
              ? '读取中'
              : !selectedExpenseTrip
                ? '—'
                : expenseBudget > 0
                  ? `${expensePercent.toFixed(1)}%`
                  : '未设预算'
          }}
        </strong>
      </div>
    </div>

    <div class="expense-metrics">
      <div>
        <span class="metric-dot dot-blue"></span>
        <span>旅行预算</span>
        <strong>
          {{ expenseBudget > 0 ? formatMoney(expenseBudget) : '未设置' }}
        </strong>
      </div>
      <div>
        <span class="metric-dot dot-purple"></span>
        <span>实际支出</span>
        <strong>
          {{ expenseLoading ? '读取中' : expenseError ? '—' : formatMoney(expenseStats?.totalAmount) }}
        </strong>
      </div>
      <div>
        <span class="metric-dot dot-orange"></span>
        <span>人均费用</span>
        <strong>
          {{ expenseLoading ? '读取中' : expenseError || expenseAverage === null ? '—' : formatMoney(expenseAverage) }}
        </strong>
      </div>
    </div>
  </div>

  <div class="expense-decoration">￥</div>
</section>


    <section class="inspiration-section">
      <div class="inspiration-heading"><div><span class="section-en">TRAVEL INSPIRATION</span><h2>寻找下一站的美好</h2><p>从山川湖海到城市街巷，总有一个地方值得出发。</p></div><button class="text-link inspiration-all" @click="openAllDestinations">全部目的地 <span>→</span></button></div>
      <div class="inspiration-track">
        <button v-for="(item, index) in inspirations" :key="item.name" class="inspiration-card" @click="openDestination(item)">
          <img :src="item.image" :alt="item.name" @error="handleImageError" /><span class="inspiration-number">{{ String(index + 1).padStart(2, '0') }}</span>
          <div class="inspiration-overlay"><div><strong>{{ item.name }}</strong><span>{{ item.location }}</span></div><span class="inspiration-arrow">↗</span></div>
        </button>
        <button class="inspiration-card more-destination-card" @click="openAllDestinations"><span class="more-destination-orbit orbit-one"></span><span class="more-destination-orbit orbit-two"></span><span class="more-destination-plus">＋</span><strong>世界还有更多</strong><span>探索全部目的地</span><b>发现下一站 <i>→</i></b></button>
      </div>
      <div class="inspiration-scroll-hint"><span>←</span><span>左右滑动，发现更多目的地</span><span>→</span></div>
    </section>

    <footer class="dashboard-footer"><span>旅途同行</span><i>·</i>让每一次出发都值得期待</footer>

    <el-dialog v-model="destinationDialogVisible" :title="selectedDestination?.name || '目的地预览'" width="560px" class="travel-dialog" destroy-on-close>
      <div v-if="selectedDestination" class="destination-dialog-content">
        <img class="destination-dialog-image" :src="selectedDestination.image" :alt="selectedDestination.name" @error="handleImageError" />
        <span class="dialog-location">{{ selectedDestination.location }}</span><p>{{ selectedDestination.description }}</p>
        <div class="dialog-highlights"><span v-for="spot in selectedDestination.highlights" :key="spot">{{ spot }}</span></div>
        <div class="dialog-feature-hint">后续目的地详情页可在这里继续展示景点照片、详细介绍、地图和交通攻略。</div>
      </div>
      <template #footer><el-button @click="destinationDialogVisible = false">稍后再看</el-button><el-button type="primary" @click="createNewTrip">去创建旅行</el-button></template>
    </el-dialog>

    <el-dialog v-model="allDestinationsVisible" title="探索更多目的地" width="900px" top="5vh" class="travel-dialog all-destinations-dialog" destroy-on-close>
      <div class="all-destinations-grid"><button v-for="item in inspirations" :key="item.name" class="all-destination-item" @click="allDestinationsVisible = false; openDestination(item)"><img :src="item.image" :alt="item.name" @error="handleImageError" /><span><strong>{{ item.name }}</strong><small>{{ item.location }}</small></span></button></div>
    </el-dialog>

    <el-dialog v-model="shareOpen" title="旅行分享" width="min(480px, 92vw)" destroy-on-close>
      <DashboardShare />
    </el-dialog>
    <el-dialog v-model="tripActionDialogVisible" title="选择旅行项目" width="min(520px, 92vw)" destroy-on-close>
      <p class="trip-action-intro">请选择要管理的旅行项目。</p>
      <div class="trip-action-list">
        <button v-for="trip in trips" :key="trip.id" type="button" class="trip-action-item" @click="goToTripAction(trip.id)">
          <span><strong>{{ trip.name }}</strong><small>{{ trip.destination }} · {{ formatDate(trip.startDate) }}</small></span>
          <b>→</b>
        </button>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.dashboard-page {
  width: 100%;
  max-width: 1680px;
  margin: 0 auto;
  padding-bottom: 30px;
  color: #263b59;
  --blue: #438cf5;
}

/* 公共标题 */
.section-heading,
.panel-heading,
.inspiration-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
}
.section-heading { margin: 32px 0 18px; }
.section-en {
  display: block;
  margin-bottom: 8px;
  color: #438cf5;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 1.8px;
}
.section-heading h2,
.panel-heading h2,
.inspiration-heading h2 {
  margin: 0;
  color: #263b59;
  font-size: 20px;
  line-height: 1.35;
  font-weight: 750;
}
.section-heading p,
.panel-heading p,
.inspiration-heading p {
  margin: 6px 0 0;
  color: #91a0b5;
  font-size: 12px;
  line-height: 1.6;
}
.heading-side-note,
.coming-soon-note {
  padding: 7px 12px;
  border-radius: 20px;
  background: #edf4ff;
  color: #7f9bc0;
  font-size: 10px;
  white-space: nowrap;
}

/* 欢迎区域：加大图片占比与整体高度 */
.welcome-banner {
  position: relative;
  min-height: 430px;
  display: flex;
  align-items: center;
  padding: 48px 5.2%;
  overflow: hidden;
  isolation: isolate;
  border: 1px solid rgba(255, 255, 255, .28);
  border-radius: 24px;
  background: #182c3d;
  box-shadow: 0 18px 42px rgba(26, 48, 73, .13);
}
.welcome-background,
.welcome-background::after,
.welcome-shade {
  position: absolute;
  inset: 0;
}
.welcome-background {
  z-index: -3;
  overflow: hidden;
}
.welcome-background > img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center 53%;
  transform: scale(1.015);
}
.welcome-background::after {
  content: '';
  background: linear-gradient(90deg,
    rgba(8, 23, 37, .84) 0%,
    rgba(8, 23, 37, .76) 32%,
    rgba(8, 23, 37, .48) 58%,
    rgba(8, 23, 37, .12) 100%);
}
.welcome-shade {
  z-index: -2;
  background: linear-gradient(0deg, rgba(5, 17, 29, .45) 0%, transparent 42%);
}
.welcome-content {
  position: relative;
  z-index: 3;
  width: min(58%, 700px);
  min-width: 0;
}
.welcome-topline {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}
.welcome-tag {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: rgba(255, 255, 255, .94);
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 1.8px;
}
.welcome-tag i {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #a9d3ff;
  box-shadow: 0 0 0 4px rgba(169, 211, 255, .16);
}
.welcome-tag b {
  color: #b8d8f7;
  font-weight: 500;
}
.welcome-date {
  color: rgba(255, 255, 255, .68);
  font-size: 10px;
}
.welcome-content h1 {
  margin: 25px 0 14px;
  color: #fff;
  font-size: clamp(34px, 3.15vw, 50px);
  font-weight: 800;
  line-height: 1.3;
  letter-spacing: -1.3px;
  text-shadow: 0 3px 22px rgba(0, 0, 0, .2);
}
.welcome-content h1 span {
  color: #b9dcff;
}
.welcome-description {
  margin: 0;
  color: rgba(255, 255, 255, .82);
  font-size: 14px;
  line-height: 2;
  text-shadow: 0 2px 10px rgba(0, 0, 0, .18);
}
.welcome-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 11px;
  margin-top: 25px;
}
.welcome-button {
  height: 46px;
  padding: 0 22px;
  border: 1px solid rgba(255, 255, 255, .7);
  border-radius: 24px;
  background: #fff;
  color: #244e79;
  box-shadow: 0 8px 22px rgba(0, 0, 0, .16);
  font-size: 13px;
  font-weight: 750;
}
.welcome-button:hover {
  border-color: #eaf4ff;
  background: #eaf4ff;
  color: #1f5f9e;
  box-shadow: 0 10px 25px rgba(0, 0, 0, .2);
}
.welcome-button > span:first-child {
  margin-right: 5px;
  font-size: 16px;
}
.button-arrow {
  margin-left: 10px;
  font-size: 16px;
}
.welcome-secondary {
  height: 45px;
  padding: 0 20px;
  border: 1px solid rgba(255, 255, 255, .58);
  border-radius: 24px;
  background: rgba(255, 255, 255, .1);
  color: #fff;
  font-size: 12px;
  backdrop-filter: blur(8px);
}
.welcome-secondary:hover {
  border-color: #fff;
  background: rgba(255, 255, 255, .2);
  color: #fff;
}
.welcome-note,
.next-trip-hint {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 18px;
  color: rgba(255, 255, 255, .76);
  font-size: 11px;
}
.next-trip-hint {
  color: rgba(255, 255, 255, .9);
}
.hint-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #7fe0bf;
  box-shadow: 0 0 0 4px rgba(127, 224, 191, .15);
}

/* 右侧采用真实照片拼贴，像旅行手帐而不是悬浮 UI 卡片 */
.hero-photo-collage {
  position: absolute;
  z-index: 2;
  top: 50%;
  right: 4.5%;
  width: 39%;
  height: 285px;
  transform: translateY(-45%);
  pointer-events: none;
}
.hero-photo-caption {
  position: absolute;
  top: -29px;
  right: 2px;
  display: flex;
  align-items: center;
  gap: 11px;
  color: rgba(255, 255, 255, .86);
  font-size: 9px;
  font-weight: 800;
  letter-spacing: 1.8px;
}
.hero-photo-caption small {
  color: rgba(255, 255, 255, .64);
  font-size: 9px;
  font-weight: 400;
  letter-spacing: .3px;
}
.hero-photo-refresh {
  margin-left: 3px;
  padding: 4px 8px;
  border: 1px solid rgba(255, 255, 255, .38);
  border-radius: 14px;
  background: rgba(255, 255, 255, .12);
  color: rgba(255, 255, 255, .9);
  font-size: 9px;
  cursor: pointer;
  pointer-events: auto;
  transition: background .2s ease, border-color .2s ease;
}
.hero-photo-refresh:hover {
  border-color: rgba(255, 255, 255, .75);
  background: rgba(255, 255, 255, .24);
}
.hero-photo-card {
  animation: heroPhotoReveal .38s ease both;
  position: absolute;
  padding: 6px 6px 23px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, .85);
  border-radius: 4px;
  background: #f8f7f2;
  box-shadow: 0 15px 35px rgba(0, 0, 0, .25);
}
.hero-photo-card img {
  display: block;
  width: 100%;
  height: 100%;
  border-radius: 2px;
  object-fit: cover;
}
.hero-photo-card > span {
  position: absolute;
  right: 8px;
  bottom: 6px;
  left: 8px;
  overflow: hidden;
  color: #65717a;
  font-size: 8px;
  font-weight: 800;
  letter-spacing: 1.2px;
  text-align: center;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.hero-photo-main {
  top: 23px;
  left: 15%;
  width: 62%;
  height: 76%;
  transform: rotate(2.2deg);
}
.hero-photo-beach {
  top: 2px;
  right: 0;
  width: 39%;
  height: 48%;
  transform: rotate(5deg);
}
.hero-photo-city {
  bottom: 0;
  left: 0;
  width: 43%;
  height: 48%;
  transform: rotate(-5deg);
}
.hero-bottom-note {
  position: absolute;
  bottom: 22px;
  left: 5.2%;
  display: flex;
  align-items: center;
  gap: 10px;
  color: rgba(255, 255, 255, .62);
  font-size: 8px;
  font-weight: 700;
  letter-spacing: 1.8px;
}
.hero-bottom-line {
  width: 28px;
  height: 1px;
  background: rgba(255, 255, 255, .62);
}
.image-floating-card {
  position: absolute;
  z-index: 4;
  right: 25px;
  bottom: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 15px 10px 10px;
  border: 1px solid rgba(255, 255, 255, .82);
  border-radius: 12px;
  background: rgba(255, 255, 255, .94);
  box-shadow: 0 8px 22px rgba(0, 0, 0, .16);
}
.floating-icon {
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 10px;
  background: #edf4ff;
  color: #438cf5;
  font-size: 18px;
}
.image-floating-card div {
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.image-floating-card strong {
  color: #304866;
  font-size: 12px;
}
.image-floating-card small {
  color: #94a3b8;
  font-size: 9px;
}

/* 统计卡片 */
.stats-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 16px; }
.stat-card { position: relative; min-height: 160px; padding: 18px 20px; overflow: hidden; border: 1px solid transparent; border-radius: 17px; transition: transform .25s ease, box-shadow .25s ease; }
.stat-card:hover { transform: translateY(-4px); box-shadow: 0 12px 25px rgba(40, 70, 110, .08); }
.stat-blue { border-color: #e0ecff; background: linear-gradient(135deg, #f0f6ff, #eaf3ff); --accent: #438cf5; }
.stat-green { border-color: #dff1e9; background: linear-gradient(135deg, #eff9f5, #eaf8f3); --accent: #25b395; }
.stat-orange { border-color: #f7ead7; background: linear-gradient(135deg, #fff8ee, #fff4e5); --accent: #e9a34b; }
.stat-purple { border-color: #e9e2ff; background: linear-gradient(135deg, #f6f2ff, #f0ebff); --accent: #9272e9; }
.stat-card-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.stat-icon { display: grid; width: 36px; height: 36px; place-items: center; border-radius: 12px; background: rgba(255, 255, 255, .9); color: var(--accent); font-size: 20px; }
.stat-index { color: var(--accent); font-size: 10px; font-weight: 800; opacity: .48; }
.stat-label { display: block; color: #71839b; font-size: 12px; }
.stat-card > strong { display: block; margin: 3px 0 2px; color: #263b59; font-size: 30px; line-height: 1.25; font-weight: 800; }
.stat-card > small { color: #94a3b8; font-size: 10px; }
.stat-decoration { position: absolute; right: 14px; bottom: 10px; color: var(--accent); font-size: 17px; font-weight: 900; letter-spacing: 1px; opacity: .09; }

/* 旅行列表与日历 */
.main-grid { display: grid; grid-template-columns: minmax(0, 1.22fr) minmax(400px, .98fr); align-items: stretch; gap: 19px; margin-top: 22px; }
.content-panel { min-width: 0; padding: 23px; border: 1px solid #edf1f7; border-radius: 19px; background: #fff; box-shadow: 0 5px 20px rgba(40, 70, 110, .035); }
.trips-panel, .calendar-panel { min-height: 485px; }
.panel-heading { margin-bottom: 20px; }
.panel-heading h2 { font-size: 19px; }
.text-link { display: inline-flex; align-items: center; gap: 6px; padding: 6px 0; border: 0; background: transparent; color: #438cf5; cursor: pointer; font-size: 12px; white-space: nowrap; }
.text-link span { transition: transform .2s; }
.text-link:hover span { transform: translateX(4px); }
.trip-list { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); align-content: start; gap: 14px; }
.trip-card { display: block; min-width: 0; padding: 0; overflow: hidden; border: 1px solid #e9eef5; border-radius: 16px; background: #fff; text-align: left; cursor: pointer; transition: transform .25s ease, box-shadow .25s ease, border-color .25s ease; }
.trip-card:hover { transform: translateY(-4px); border-color: #d6e5fa; box-shadow: 0 14px 28px rgba(40, 70, 110, .11); }
.trip-cover { position: relative; height: 158px; overflow: hidden; background: #eaf0f7; }
.trip-cover::after { position: absolute; inset: 0; background: linear-gradient(180deg, rgba(8, 22, 38, .08), transparent 35%, rgba(8, 22, 38, .52)); content: ''; pointer-events: none; }
.trip-cover img { display: block; width: 100%; height: 100%; object-fit: cover; transition: transform .6s ease; }
.trip-card:hover .trip-cover img { transform: scale(1.07); }
.trip-cover-top { position: absolute; z-index: 1; top: 11px; right: 11px; left: 11px; display: flex; align-items: center; justify-content: space-between; }
.trip-status { padding: 5px 9px; border: 1px solid rgba(255, 255, 255, .65); border-radius: 20px; background: rgba(255, 255, 255, .93); font-size: 10px; backdrop-filter: blur(8px); }
.status-upcoming { color: #438cf5; }
.status-active { color: #159b78; }
.status-finished, .status-pending { color: #8794a6; }
.trip-card-index { color: rgba(255, 255, 255, .88); font-size: 10px; font-weight: 800; letter-spacing: 1.4px; text-shadow: 0 1px 5px rgba(0, 0, 0, .3); }
.trip-cover-caption { position: absolute; z-index: 1; right: 0; bottom: 0; left: 0; display: flex; flex-direction: column; gap: 4px; padding: 25px 15px 13px; color: white; }
.trip-cover-caption strong { font-size: 18px; font-weight: 750; text-shadow: 0 2px 10px rgba(0, 0, 0, .2); }
.trip-cover-caption span { overflow: hidden; color: rgba(255, 255, 255, .84); font-size: 11px; text-overflow: ellipsis; white-space: nowrap; }
.trip-info { padding: 12px 14px 13px; }
.trip-info-date { display: flex; align-items: center; justify-content: space-between; gap: 8px; color: #8292a7; font-size: 10px; }
.trip-info-date > span { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.trip-info-date strong { flex: 0 0 auto; color: #438cf5; font-size: 11px; font-weight: 700; }
.trip-info-footer { display: flex; align-items: center; gap: 9px; margin-top: 10px; padding-top: 9px; border-top: 1px solid #f0f3f7; }
.trip-meta-item { overflow: hidden; color: #8796a9; font-size: 10px; text-overflow: ellipsis; white-space: nowrap; }
.trip-meta-item:nth-child(2) { flex: 1; }
.trip-card-arrow { display: grid; width: 24px; height: 24px; flex: 0 0 24px; place-items: center; margin-left: auto; border-radius: 50%; background: #f1f6fd; color: #438cf5; font-size: 13px; transition: transform .2s, background .2s; }
.trip-card:hover .trip-card-arrow { transform: translate(2px, -2px); background: #e5f0ff; }

.empty-trips { display: grid; min-height: 365px; grid-template-columns: minmax(0, .95fr) minmax(0, 1.05fr); align-items: center; gap: 16px; padding: 22px 12px 22px 20px; overflow: hidden; border-radius: 16px; background: linear-gradient(115deg, #f5f8fc 0%, #f7f9fc 45%, #edf3f8 100%); }
.empty-trips-copy { position: relative; z-index: 2; min-width: 0; }
.empty-eyebrow { display: inline-block; color: #6f9edc; font-size: 9px; font-weight: 800; letter-spacing: 1.7px; }
.empty-trips h3 { margin: 13px 0 9px; color: #29415f; font-size: clamp(19px, 1.7vw, 25px); font-weight: 800; line-height: 1.42; letter-spacing: -.5px; }
.empty-trips h3 span { color: #438cf5; }
.empty-trips p { max-width: 330px; margin: 0 0 17px; color: #8191a5; font-size: 11px; line-height: 1.9; }
.empty-trips-actions { display: flex; align-items: center; flex-wrap: wrap; gap: 12px; }
.empty-create-button { height: 39px; padding: 0 16px; border-radius: 22px; font-size: 11px; box-shadow: 0 7px 16px rgba(67, 140, 245, .18); }
.empty-create-button span { margin-left: 8px; }
.empty-explore-button { padding: 7px 0; border: 0; background: transparent; color: #6d87a8; cursor: pointer; font-size: 10px; }
.empty-explore-button:hover { color: #438cf5; }
.empty-trips-footnote { display: flex; align-items: center; gap: 7px; margin-top: 17px; color: #9aa8b8; font-size: 9px; }
.empty-trips-footnote i { width: 6px; height: 6px; border-radius: 50%; background: #8ab8f5; box-shadow: 0 0 0 4px rgba(138, 184, 245, .13); }
.empty-trips-visual { position: relative; min-width: 0; height: 300px; }
.empty-main-photo { display: block; width: 100%; height: 100%; border-radius: 17px; object-fit: cover; box-shadow: 0 13px 28px rgba(34, 57, 82, .16); }
.empty-trips-visual::after { position: absolute; inset: 0; border-radius: 17px; background: linear-gradient(180deg, rgba(8, 24, 40, .04) 25%, rgba(8, 24, 40, .56)); content: ''; pointer-events: none; }
.empty-photo-stamp { position: absolute; z-index: 1; right: 15px; bottom: 17px; left: 17px; display: flex; flex-direction: column; gap: 7px; color: white; }
.empty-photo-stamp span { color: rgba(255, 255, 255, .8); font-size: 8px; font-weight: 800; letter-spacing: 1.5px; }
.empty-photo-stamp strong { font-size: 16px; line-height: 1.45; text-shadow: 0 2px 8px rgba(0, 0, 0, .2); }
.empty-photo-card { position: absolute; z-index: 2; top: 17px; left: -24px; width: 112px; padding: 5px 5px 8px; transform: rotate(-5deg); border: 1px solid rgba(255, 255, 255, .9); border-radius: 11px; background: white; box-shadow: 0 9px 20px rgba(30, 54, 80, .2); }
.empty-photo-card img { display: block; width: 100%; height: 66px; border-radius: 7px; object-fit: cover; }
.empty-photo-card span { display: block; padding-top: 5px; color: #72849a; font-size: 7px; font-weight: 800; letter-spacing: 1px; text-align: center; }
.empty-photo-index { position: absolute; z-index: 2; top: 14px; right: 14px; color: rgba(255, 255, 255, .86); font-size: 8px; font-weight: 800; letter-spacing: 1.1px; text-shadow: 0 1px 5px rgba(0, 0, 0, .3); }

.calendar-controls { display: flex; gap: 5px; }
.calendar-controls button, .calendar-month button { display: grid; min-width: 29px; height: 29px; place-items: center; padding: 0 8px; border: 0; border-radius: 8px; background: #f2f6fc; color: #54759f; cursor: pointer; font-size: 12px; }
.calendar-controls button:hover, .calendar-month button:hover { background: #e4eeff; color: #438cf5; }
.calendar-controls .today-button { min-width: 42px; }
.calendar-month { display: flex; align-items: center; justify-content: center; gap: 12px; margin: 7px 0 13px; color: #304866; font-size: 15px; }
.calendar-month button { width: 24px; min-width: 24px; height: 24px; padding: 0; background: transparent; color: #9aabc0; font-size: 18px; }
.calendar-grid { display: grid; grid-template-columns: repeat(7, minmax(0, 1fr)); gap: 5px; }
.weekday { padding-bottom: 7px; color: #a0acbc; font-size: 10px; text-align: center; }
.calendar-cell { min-width: 0; min-height: 48px; padding: 5px 3px; overflow: hidden; border: 1px solid transparent; border-radius: 8px; background: #fafbfd; }
.calendar-day { display: block; margin-bottom: 4px; color: #53657d; font-size: 10px; text-align: center; }
.other-month .calendar-day { color: #cbd3df; }
.today-cell { border-color: #d9e8ff; background: #edf4ff; }
.today-cell .calendar-day { display: grid; width: 20px; height: 20px; place-items: center; margin: -2px auto 4px; border-radius: 50%; background: #438cf5; color: white; }
.calendar-trip { display: block; margin-top: 2px; padding: 3px 2px; overflow: hidden; border-radius: 3px; background: #e5f0ff; color: #438cf5; font-size: 8px; text-overflow: ellipsis; white-space: nowrap; }
.more-trips { display: block; margin-top: 2px; color: #8b9bb0; font-size: 8px; text-align: center; }
.calendar-legend { display: flex; align-items: center; gap: 7px; margin-top: 13px; color: #91a0b5; }
.calendar-legend small { font-size: 10px; }
.legend-dot, .today-dot { width: 8px; height: 8px; border-radius: 50%; background: #438cf5; }
.today-dot { margin-left: 8px; background: #a58bef; }
.calendar-total { margin-left: auto; color: #a0acbc; font-size: 9px; }

/* 四个核心功能入口 */
.feature-section {
  margin-top: 30px;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.feature-card {
  grid-column: auto;
  min-width: 0;
}
.feature-card:nth-child(5) { grid-column: 4 / span 2; }
.feature-card { position: relative; display: flex; min-width: 0; min-height: 330px; flex-direction: column; align-items: flex-start; padding: 17px; overflow: hidden; border: 1px solid #e9eef5; border-radius: 18px; background: #fff; text-align: left; cursor: pointer; transition: transform .25s ease, box-shadow .25s ease, border-color .25s ease; }
.feature-card::after { position: absolute; right: -45px; bottom: -62px; width: 150px; height: 150px; border: 1px solid currentColor; border-radius: 50%; content: ''; opacity: .055; pointer-events: none; }
.feature-card:hover { transform: translateY(-4px); border-color: #d9e6f6; box-shadow: 0 14px 28px rgba(40, 70, 110, .09); }
.feature-blue { color: #438cf5; }
.feature-purple { color: #9272e9; }
.feature-orange { color: #e5a04b; }
.feature-green { color: #2eae8e; }
.feature-teal { color: #319eaa; }
.feature-card-top { display: flex; width: 100%; align-items: center; justify-content: space-between; margin-bottom: 12px; }
.feature-icon { display: grid; width: 38px; height: 38px; place-items: center; border: 1px solid rgba(67, 140, 245, .1); border-radius: 12px; background: #f4f8ff; font-size: 19px; }
.feature-purple .feature-icon { background: #f7f4ff; }
.feature-orange .feature-icon { background: #fff8ef; }
.feature-green .feature-icon { background: #f0faf5; }
.feature-teal .feature-icon { background: #eff9fa; border-color: rgba(49, 158, 170, .12); }
.feature-status { padding: 5px 8px; border-radius: 12px; background: #f4f6f9; color: #8a98aa; font-size: 9px; }
.feature-english { color: #91a0b2; font-size: 8px; font-weight: 800; letter-spacing: 1.25px; }
.feature-title { display: block; margin-top: 5px; color: #304866; font-size: 16px; font-weight: 750; }
.feature-description { min-height: 34px; margin: 6px 0 9px; color: #8392a5; font-size: 10px; line-height: 1.7; }
.feature-placement { display: flex; align-items: center; gap: 6px; margin-bottom: 11px; color: #8d9bad; font-size: 9px; }
.feature-placement span { flex: 0 0 auto; color: #a4afbd; }
.feature-placement strong { overflow: hidden; color: #60758f; font-size: 9px; font-weight: 650; text-overflow: ellipsis; white-space: nowrap; }
.feature-preview { position: relative; width: 100%; height: 112px; margin-top: auto; padding: 12px; overflow: hidden; border: 1px solid #edf1f6; border-radius: 13px; background: #f8fafd; }
.preview-label { position: absolute; z-index: 2; top: 7px; right: 8px; padding: 3px 6px; border-radius: 8px; background: rgba(255, 255, 255, .84); color: #9aa7b7; font-size: 7px; letter-spacing: .3px; }
.itinerary-preview { display: flex; height: 100%; align-items: center; gap: 12px; padding-top: 4px; }
.itinerary-day { display: flex; width: 48px; height: 69px; flex: 0 0 48px; flex-direction: column; align-items: center; justify-content: center; border-radius: 10px; background: #eaf2ff; color: #438cf5; }
.itinerary-day span { font-size: 7px; font-weight: 800; letter-spacing: 1px; }
.itinerary-day strong { font-size: 23px; line-height: 1.1; }
.itinerary-day small { margin-top: 3px; color: #7f9cc4; font-size: 7px; }
.itinerary-lines { display: flex; min-width: 0; flex: 1; flex-direction: column; gap: 8px; }
.itinerary-lines > div { display: grid; grid-template-columns: 7px minmax(0, 1fr) auto; align-items: center; gap: 6px; color: #61758f; font-size: 8px; }
.itinerary-lines i { width: 6px; height: 6px; border-radius: 50%; background: #80b3f8; }
.itinerary-lines > div:nth-child(2) i { background: #a997e9; }
.itinerary-lines > div:nth-child(3) i { background: #75c5aa; }
.itinerary-lines small { color: #a0adbc; font-size: 7px; }
.collaboration-preview { display: flex; height: 100%; flex-direction: column; justify-content: center; gap: 10px; padding-top: 5px; }
.collaboration-preview-heading { display: flex; align-items: center; justify-content: space-between; color: #586d87; }
.collaboration-preview-heading strong { font-size: 9px; }
.collaboration-preview-heading span { color: #a0aabc; font-size: 7px; }
.collaboration-people { display: flex; align-items: center; }
.member-avatar { display: grid; width: 25px; height: 25px; place-items: center; margin-right: -5px; border: 2px solid #fff; border-radius: 50%; color: #fff; font-size: 8px; font-weight: 800; }
.member-avatar-one { background: #7fa9dc; }
.member-avatar-two { background: #a998df; }
.member-avatar-three { background: #77bca6; }
.member-avatar-add { background: #fff; border: 1px dashed #b9c6d6; color: #8194ad; font-size: 13px; }
.collaboration-people small { margin-left: 12px; color: #8495a9; font-size: 8px; }
.collaboration-roles { display: flex; gap: 5px; }
.collaboration-roles span { padding: 4px 7px; border: 1px solid #eee9fb; border-radius: 8px; background: #fff; color: #8c7cc0; font-size: 7px; }
.feature-preview.preview-map { padding: 0; background: #edf1e9; }
.attraction-map-preview { position: absolute; inset: 0; overflow: hidden; border-radius: inherit; }
.attraction-map-art { display: block; width: 100%; height: 100%; }
.attraction-map-label { position: absolute; top: 8px; left: 9px; display: flex; align-items: center; gap: 6px; padding: 5px 8px; border: 1px solid rgba(255, 255, 255, .85); border-radius: 20px; background: rgba(255, 255, 255, .91); color: #536b83; box-shadow: 0 2px 8px rgba(49, 74, 95, .08); backdrop-filter: blur(6px); }
.attraction-map-label strong { font-size: 8px; font-weight: 700; }
.map-label-dot { width: 6px; height: 6px; border-radius: 50%; background: #438cf5; box-shadow: 0 0 0 3px rgba(67, 140, 245, .13); }
.attraction-map-count { position: absolute; right: 8px; bottom: 8px; padding: 5px 8px; border: 1px solid rgba(255, 255, 255, .8); border-radius: 9px; background: rgba(255, 255, 255, .91); color: #61758d; font-size: 8px; box-shadow: 0 2px 8px rgba(49, 74, 95, .08); backdrop-filter: blur(6px); }
.destination-module-preview { position: absolute; inset: 0; overflow: hidden; }
.destination-module-preview::after { position: absolute; inset: 0; background: linear-gradient(90deg, rgba(9, 28, 46, .58), rgba(9, 28, 46, .04) 100%); content: ''; }
.destination-module-preview img { display: block; width: 100%; height: 100%; object-fit: cover; transition: transform .5s ease; }
.feature-card:hover .destination-module-preview img { transform: scale(1.06); }
.destination-module-overlay { position: absolute; z-index: 1; right: 9px; bottom: 10px; left: 10px; display: flex; flex-direction: column; gap: 4px; color: white; }
.destination-module-overlay span { color: rgba(255, 255, 255, .8); font-size: 7px; font-weight: 800; letter-spacing: 1px; }
.destination-module-overlay strong { font-size: 11px; }
.destination-module-overlay small { color: rgba(255, 255, 255, .82); font-size: 7px; }
.sharing-preview { display: flex; height: 100%; flex-direction: column; justify-content: center; gap: 9px; padding: 2px 1px; }
.sharing-preview-heading { display: flex; align-items: center; gap: 8px; }
.sharing-preview-icon { display: grid; width: 28px; height: 28px; flex: 0 0 28px; place-items: center; border-radius: 9px; background: #eaf7f8; color: #319eaa; font-size: 17px; }
.sharing-preview-heading > div { display: flex; min-width: 0; flex: 1; flex-direction: column; gap: 3px; }
.sharing-preview-heading strong { color: #536d83; font-size: 9px; }
.sharing-preview-heading small { color: #9aaaba; font-size: 7px; }
.sharing-readonly-tag { padding: 4px 7px; border-radius: 8px; background: #eff8f8; color: #4c9da5; font-size: 7px; }
.sharing-link-placeholder { display: flex; min-width: 0; align-items: center; justify-content: space-between; gap: 7px; padding: 8px 9px; border: 1px dashed #cbdfe1; border-radius: 9px; background: #fbfefe; color: #9aaaba; font-size: 7px; }
.sharing-link-placeholder span { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.sharing-link-placeholder b { flex: 0 0 auto; padding: 4px 7px; border-radius: 6px; background: #eaf7f8; color: #438f98; font-size: 7px; font-weight: 650; }
.sharing-preview-foot { display: flex; align-items: center; justify-content: space-between; gap: 6px; color: #91a5b1; font-size: 7px; }
.feature-card-bottom { display: flex; width: 100%; align-items: center; justify-content: flex-end; margin-top: 10px; }
.feature-more { display: inline-flex; align-items: center; gap: 6px; color: inherit; font-size: 9px; font-weight: 750; }
.feature-more b { font-size: 14px; transition: transform .2s; }
.feature-card:hover .feature-more b { transform: translateX(4px); }

/* 图表 */
.analytics-grid { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); gap: 19px; margin-top: 22px; }
.chart-panel, .destination-panel { min-height: 300px; }
.chart-badge { padding: 6px 10px; border-radius: 15px; background: #f0f6ff; color: #438cf5; font-size: 10px; white-space: nowrap; }
.bar-chart { display: flex; height: 175px; align-items: flex-end; justify-content: space-around; gap: 15px; padding: 10px 8px 0; border-bottom: 1px solid #eaeff5; background: repeating-linear-gradient(to bottom, transparent 0, transparent 42px, #f1f4f8 43px); }
.bar-column { display: flex; height: 100%; flex: 1; flex-direction: column; align-items: center; justify-content: flex-end; }
.bar-column strong { margin-bottom: 6px; color: #758ba7; font-size: 10px; }
.bar-track { display: flex; width: 25px; height: 116px; align-items: flex-end; overflow: hidden; border-radius: 7px 7px 2px 2px; background: #f0f5fc; }
.bar-fill { width: 100%; min-height: 3px; border-radius: 7px 7px 2px 2px; background: linear-gradient(180deg, #83bdff, #438cf5); transition: height .3s; }
.bar-column small { margin-top: 8px; color: #91a0b5; font-size: 10px; }
.chart-description { display: flex; align-items: center; gap: 7px; margin-top: 14px; color: #a0acbc; font-size: 10px; }
.chart-description-dot { width: 6px; height: 6px; border-radius: 50%; background: #438cf5; }
.destination-list { display: flex; flex-direction: column; gap: 17px; padding-top: 4px; }
.destination-row { display: flex; flex-direction: column; gap: 8px; }
.destination-name { display: flex; align-items: center; gap: 9px; }
.destination-rank { color: #438cf5; font-size: 11px; font-weight: 800; }
.destination-name strong { flex: 1; color: #455b77; font-size: 12px; }
.destination-name small { color: #98a5b7; font-size: 10px; }
.destination-track { width: 100%; height: 7px; overflow: hidden; border-radius: 10px; background: #f0f3f8; }
.destination-fill { height: 100%; border-radius: 10px; background: linear-gradient(90deg, #8cc5ff, #438cf5); }
.chart-empty { display: flex; min-height: 190px; flex-direction: column; align-items: center; justify-content: center; text-align: center; }
.chart-empty-icon { color: #a8c9f7; font-size: 34px; }
.chart-empty strong { margin-top: 8px; color: #71839b; font-size: 12px; }
.chart-empty p { margin: 7px 0 5px; color: #a0acbc; font-size: 10px; }

/* 费用预览：不显示虚构金额 */
.expense-panel { position: relative; display: flex; align-items: center; justify-content: space-between; gap: 30px; margin-top: 22px; padding: 27px 34px; overflow: hidden; border: 1px solid #e8eaff; border-radius: 20px; background: radial-gradient(circle at 88% 15%, rgba(194, 205, 255, .3), transparent 25%), linear-gradient(110deg, #f0f6ff, #f4f1ff); }
.expense-copy {
  position: relative;
  z-index: 1;
  flex: 1;
  max-width: 560px;
}
.expense-copy h2 { margin: 0 0 9px; color: #263b59; font-size: 20px; }
.expense-copy p { margin: 0; color: #71839b; font-size: 12px; line-height: 1.7; }
.expense-hint { display: block; margin-top: 10px; color: #93a2b5; font-size: 10px; line-height: 1.8; }
.expense-status { display: inline-flex; align-items: center; gap: 7px; margin-top: 13px; padding: 6px 10px; border: 1px solid #e1e8fb; border-radius: 20px; background: rgba(255, 255, 255, .62); color: #8195b3; font-size: 10px; }
.expense-status i { width: 6px; height: 6px; border-radius: 50%; background: #e8ad59; }
/* 费用看板：放大整体视觉，三层圆环保持纤细 */
.expense-preview {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 30px;
  flex: 0 0 auto;
  padding: 8px 12px 8px 0;
}

.expense-ring {
  position: relative;
  width: 190px;
  height: 190px;
  flex: 0 0 190px;
}

.ring-layer {
  position: absolute;
  border-radius: 50%;
  transform: rotate(-90deg);
  background: conic-gradient(
    var(--ring-color) var(--progress),
    var(--ring-track) 0
  );
  -webkit-mask: radial-gradient(
    farthest-side,
    transparent calc(100% - 9px),
    #000 calc(100% - 8px)
  );
  mask: radial-gradient(
    farthest-side,
    transparent calc(100% - 9px),
    #000 calc(100% - 8px)
  );
}

.ring-budget {
  inset: 0;
  --ring-color: #438cf5;
  --ring-track: #dce8ff;
}

.ring-spent {
  inset: 15px;
  --ring-color: #a78bdf;
  --ring-track: #eee7fb;
}

.ring-average {
  inset: 30px;
  --ring-color: #edb45e;
  --ring-track: #fff0d9;
}

.expense-ring-inner {
  position: absolute;
  inset: 45px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(255, 255, 255, .96);
  color: #438cf5;
  text-align: center;
}

.expense-ring-inner span {
  color: #8295af;
  font-size: 12px;
  line-height: 1.5;
}

.expense-ring-inner strong {
  max-width: 100%;
  color: #344c70;
  font-size: 17px;
  font-weight: 750;
  line-height: 1.35;
  white-space: nowrap;
}

.expense-metrics {
  display: flex;
  min-width: 245px;
  flex-direction: column;
  gap: 20px;
}

.expense-metrics > div {
  display: grid;
  grid-template-columns: 10px 88px minmax(0, auto);
  align-items: center;
  gap: 10px;
  color: #71839b;
  font-size: 14px;
}

.metric-dot {
  width: 9px;
  height: 9px;
  border-radius: 50%;
}

.dot-blue { background: #438cf5; }
.dot-purple { background: #a78bdf; }
.dot-orange { background: #edb45e; }

.expense-metrics strong {
  color: #344c70;
  font-size: 15px;
  font-weight: 700;
  white-space: nowrap;
}

.expense-trip-select {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  margin-top: 18px;
  color: #647b9b;
  font-size: 13px;
}

.expense-trip-select select {
  max-width: 320px;
  min-width: 190px;
  padding: 9px 13px;
  border: 1px solid #dce5f5;
  border-radius: 9px;
  background: rgba(255,255,255,.88);
  color: #293f5e;
  font: inherit;
}

.expense-entry-button {
  margin-top: 17px;
  padding: 10px 17px;
  border: 1px solid #cbdcff;
  border-radius: 9px;
  background: white;
  color: #438cf5;
  cursor: pointer;
  font-size: 13px;
  font-weight: 650;
  transition: background .2s, transform .2s;
}

.expense-entry-button:hover {
  transform: translateY(-1px);
  background: #edf4ff;
}

.expense-decoration { position: absolute; right: 23%; bottom: -55px; color: rgba(128, 151, 218, .055); font-size: 180px; font-weight: 900; pointer-events: none; }

/* 十个目的地横向滑动 */
.inspiration-section { margin-top: 31px; }
.inspiration-heading { margin-bottom: 17px; }
.inspiration-track { display: flex; gap: 15px; overflow-x: auto; padding: 2px 2px 13px; scroll-behavior: smooth; scroll-snap-type: x mandatory; scrollbar-width: thin; scrollbar-color: #cbdcf3 #edf2f8; }
.inspiration-track::-webkit-scrollbar { height: 7px; }
.inspiration-track::-webkit-scrollbar-track { border-radius: 10px; background: #edf2f8; }
.inspiration-track::-webkit-scrollbar-thumb { border-radius: 10px; background: #cbdcf3; }
.inspiration-card { position: relative; display: block; width: 225px; height: 185px; flex: 0 0 225px; padding: 0; overflow: hidden; border: 0; border-radius: 15px; background: #eaf0f7; text-align: left; cursor: pointer; scroll-snap-align: start; transition: transform .25s ease, box-shadow .25s ease; }
.inspiration-card:hover { transform: translateY(-4px); box-shadow: 0 12px 24px rgba(35, 65, 100, .16); }
.inspiration-card > img { display: block; width: 100%; height: 100%; object-fit: cover; transition: transform .5s; }
.inspiration-card:hover > img { transform: scale(1.07); }
.inspiration-number { position: absolute; top: 12px; left: 13px; color: rgba(255, 255, 255, .9); font-size: 10px; font-weight: 800; letter-spacing: 1px; text-shadow: 0 1px 5px rgba(0, 0, 0, .25); }
.inspiration-overlay { position: absolute; inset: 0; display: flex; align-items: flex-end; justify-content: space-between; padding: 15px; color: white; background: linear-gradient(180deg, transparent 25%, rgba(12, 30, 49, .76) 100%); }
.inspiration-overlay div { display: flex; min-width: 0; flex-direction: column; gap: 5px; }
.inspiration-overlay strong { font-size: 16px; }
.inspiration-overlay div span { font-size: 10px; opacity: .9; }
.inspiration-arrow { display: grid; width: 29px; height: 29px; flex: 0 0 29px; place-items: center; border: 1px solid rgba(255, 255, 255, .72); border-radius: 50%; color: white; font-size: 15px; }
.more-destination-card { display: flex; flex-direction: column; align-items: center; justify-content: center; border: 1px solid #dce8fb; background: linear-gradient(145deg, #edf5ff, #e9edff 60%, #f3efff); color: #438cf5; text-align: center; }
.more-destination-card:hover { background: linear-gradient(145deg, #e4efff, #e4eaff 60%, #eee8ff); }
.more-destination-orbit { position: absolute; width: 150px; height: 150px; border: 1px solid rgba(91, 145, 226, .15); border-radius: 50%; }
.orbit-one { top: -70px; right: -45px; }
.orbit-two { bottom: -100px; left: -60px; width: 190px; height: 190px; }
.more-destination-plus { display: grid; width: 42px; height: 42px; place-items: center; margin-bottom: 10px; border-radius: 14px; background: white; box-shadow: 0 7px 18px rgba(67, 140, 245, .12); font-size: 25px; }
.more-destination-card > strong { color: #304866; font-size: 15px; }
.more-destination-card > span:not(.more-destination-orbit):not(.more-destination-plus) { margin-top: 5px; color: #8a9fbc; font-size: 10px; }
.more-destination-card > b { margin-top: 14px; color: #438cf5; font-size: 10px; }
.more-destination-card > b i { margin-left: 4px; font-size: 14px; font-style: normal; }
.inspiration-scroll-hint { display: flex; align-items: center; justify-content: center; gap: 9px; margin-top: 5px; color: #a2b0c1; font-size: 9px; }
.inspiration-scroll-hint span:first-child, .inspiration-scroll-hint span:last-child { color: #7da9e7; font-size: 13px; }

/* 页脚与弹窗 */
.dashboard-footer { display: flex; align-items: center; justify-content: center; gap: 7px; padding: 30px 0 8px; color: #a0acbc; font-size: 10px; }
.dashboard-footer span { color: #7f9bc0; font-weight: 700; }
.dashboard-footer i { color: #c2ccda; font-style: normal; }
.destination-dialog-content { color: #71839b; }
.destination-dialog-image { display: block; width: 100%; height: 220px; border-radius: 13px; object-fit: cover; }
.dialog-location { display: inline-block; margin-top: 14px; color: #438cf5; font-size: 11px; font-weight: 700; }
.destination-dialog-content > p { margin: 9px 0 13px; color: #667b96; font-size: 13px; line-height: 1.9; }
.dialog-highlights { display: flex; flex-wrap: wrap; gap: 8px; }
.dialog-highlights span { padding: 6px 10px; border-radius: 15px; background: #eff5ff; color: #6486b4; font-size: 10px; }
.dialog-feature-hint { margin-top: 15px; padding: 11px 13px; border-radius: 9px; background: #f5f8fc; color: #8b9bb0; font-size: 10px; line-height: 1.8; }
.all-destinations-grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 13px; max-height: 65vh; overflow-y: auto; padding: 2px 3px 5px; }
.all-destination-item { display: flex; min-width: 0; align-items: center; gap: 10px; padding: 8px; border: 1px solid #edf1f7; border-radius: 11px; background: white; text-align: left; cursor: pointer; transition: border-color .2s, background .2s; }
.all-destination-item:hover { border-color: #c9ddfb; background: #f8fbff; }
.all-destination-item img { width: 66px; height: 56px; flex: 0 0 66px; border-radius: 8px; object-fit: cover; }
.all-destination-item span { display: flex; min-width: 0; flex-direction: column; gap: 5px; }
.all-destination-item strong { overflow: hidden; color: #304866; font-size: 12px; text-overflow: ellipsis; white-space: nowrap; }
.all-destination-item small { color: #91a0b5; font-size: 10px; }
.feature-dialog-content { display: flex; flex-direction: column; align-items: flex-start; }
.feature-dialog-icon { display: grid; width: 55px; height: 55px; place-items: center; margin-bottom: 12px; border-radius: 16px; background: #eff5ff; font-size: 27px; }
.feature-dialog-content .feature-english { color: #438cf5; font-size: 9px; }
.feature-dialog-content > p { margin: 10px 0 0; color: #667b96; font-size: 13px; line-height: 1.9; }
.feature-dialog-placement { display: flex; flex-direction: column; gap: 5px; width: 100%; margin-top: 17px; padding: 12px 14px; border: 1px solid #e8eff8; border-radius: 12px; background: #f7faff; }
.feature-dialog-placement span { color: #9aa8b8; font-size: 10px; }
.feature-dialog-placement strong { color: #47617f; font-size: 12px; }
.feature-dialog-outputs { display: flex; flex-wrap: wrap; gap: 7px; margin-top: 12px; }
.feature-dialog-outputs span { padding: 6px 9px; border: 1px solid #e9eef5; border-radius: 9px; background: #fff; color: #71839a; font-size: 10px; }

.trip-action-intro { margin: 0 0 14px; color: #71839b; font-size: 13px; }
.trip-action-list { display: grid; gap: 9px; max-height: 55vh; overflow-y: auto; }
.trip-action-item { display: flex; width: 100%; align-items: center; justify-content: space-between; gap: 12px; padding: 13px 15px; border: 1px solid #e7edf5; border-radius: 11px; background: #fff; color: #304866; text-align: left; cursor: pointer; }
.trip-action-item:hover { border-color: #b9d5fa; background: #f7faff; }
.trip-action-item span { display: flex; min-width: 0; flex-direction: column; gap: 5px; }
.trip-action-item small { color: #8798ae; font-size: 11px; }
.trip-action-item b { color: #438cf5; font-size: 18px; }
.feature-preview.preview-expense { background: linear-gradient(135deg, #fff8ee, #f8f6ff); }
.expense-feature-preview { display: flex; height: 100%; flex-direction: column; justify-content: center; gap: 7px; padding: 2px 4px; }
.expense-preview-total { display: flex; align-items: center; justify-content: space-between; color: #8293aa; font-size: 8px; }
.expense-preview-total strong { color: #304866; font-size: 13px; }
.expense-preview-bars { display: flex; height: 42px; align-items: flex-end; gap: 8px; padding: 0 12px; border-bottom: 1px solid #e9edf3; }
.expense-preview-bars i { width: 13px; border-radius: 4px 4px 0 0; background: linear-gradient(180deg, #f3bd78, #e9a34b); }
.expense-preview-bars i:nth-child(even) { background: linear-gradient(180deg, #a9c8ff, #438cf5); }
.expense-preview-legend { display: flex; justify-content: space-between; color: #8798ae; font-size: 8px; }

/* 响应式 */
@keyframes heroPhotoReveal {
  from { opacity: .55; filter: saturate(.82); }
  to { opacity: 1; filter: saturate(1); }
}

@media (max-width: 1150px) {
  .welcome-banner { min-height: 405px; padding: 38px 4%; }
  .welcome-content { width: 60%; }
  .hero-photo-collage { right: 3%; width: 36%; transform: translateY(-42%) scale(.92); transform-origin: center right; }
  .image-floating-card { right: 18px; bottom: 16px; }
  .main-grid { grid-template-columns: minmax(0, 1fr); }
  .trips-panel, .calendar-panel { min-height: auto; }
  .calendar-cell { min-height: 58px; }
  .feature-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .feature-card, .feature-card:nth-child(4), .feature-card:nth-child(5) { grid-column: auto; }
  .feature-card { min-height: 320px; }
}
@media (max-width: 850px) {
  .stats-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .analytics-grid { grid-template-columns: minmax(0, 1fr); }
  .expense-panel { gap: 22px; padding: 26px 28px; }
  .expense-preview { gap: 22px; padding-right: 0; }
  .expense-ring { width: 176px; height: 176px; flex-basis: 176px; }
  .expense-ring-inner { inset: 42px; }
  .expense-metrics { min-width: 220px; gap: 17px; }
  .expense-metrics > div { grid-template-columns: 9px 78px minmax(0, auto); gap: 8px; font-size: 13px; }
  .expense-metrics strong { font-size: 14px; }
}
@media (max-width: 650px) {
  .welcome-banner { min-height: 610px; align-items: flex-start; padding: 28px 22px 205px; border-radius: 18px; }
  .welcome-background > img { object-position: 58% center; }
  .welcome-background::after { background: linear-gradient(90deg, rgba(8, 23, 37, .82), rgba(8, 23, 37, .5)), linear-gradient(0deg, rgba(5, 17, 29, .5), transparent 70%); }
  .welcome-content { width: 100%; }
  .welcome-content h1 { margin-top: 19px; font-size: clamp(29px, 7vw, 38px); }
  .welcome-description { font-size: 12px; }
  .hero-photo-collage { top: auto; right: 18px; bottom: 38px; left: 18px; width: auto; height: 145px; transform: none; }
  .hero-photo-caption { top: -22px; left: 2px; right: auto; }
  .hero-photo-caption small { display: none; }
  .hero-photo-refresh { margin-left: 8px; }
  .hero-photo-main { top: 8px; left: 31%; width: 38%; height: 90%; transform: rotate(1.5deg); }
  .hero-photo-beach { top: 0; right: 0; width: 29%; height: 73%; transform: rotate(3deg); }
  .hero-photo-city { bottom: 0; left: 0; width: 31%; height: 73%; transform: rotate(-3deg); }
  .hero-bottom-note { display: none; }
  .image-floating-card { right: 15px; bottom: 12px; padding: 7px 10px 7px 7px; }
  .floating-icon { width: 29px; height: 29px; }
  .section-heading { align-items: flex-start; }
  .heading-side-note, .coming-soon-note { display: none; }
  .stats-grid { gap: 10px; }
  .stat-card { min-height: 145px; padding: 13px; }
  .stat-card > strong { font-size: 26px; }
  .content-panel { padding: 16px; }
  .trip-list { grid-template-columns: minmax(0, 1fr); }
  .trip-cover { height: 175px; }
  .empty-trips { min-height: 0; grid-template-columns: minmax(0, 1fr); gap: 18px; padding: 22px; }
  .empty-trips-visual { height: 205px; margin: 0 0 0 12px; }
  .empty-photo-card { left: -12px; width: 96px; }
  .empty-photo-card img { height: 54px; }
  .calendar-controls { gap: 3px; }
  .calendar-cell { min-height: 48px; padding: 4px 2px; }
  .calendar-trip { font-size: 7px; }
  .calendar-total { display: none; }
  .feature-grid { grid-template-columns: minmax(0, 1fr); }
  .feature-card { min-height: 320px; }
  .feature-preview { height: 118px; }
  .expense-panel { flex-direction: column; align-items: stretch; gap: 22px; padding: 22px; }
  .expense-preview { width: 100%; justify-content: center; gap: 20px; }
  .expense-ring { width: 164px; height: 164px; flex-basis: 164px; }
  .expense-ring-inner { inset: 39px; }
  .expense-ring-inner strong { font-size: 14px; }
  .expense-metrics { min-width: 0; gap: 15px; }
  .expense-metrics > div { grid-template-columns: 8px auto; gap: 7px 9px; font-size: 12px; }
  .expense-metrics strong { grid-column: 2; font-size: 13px; }
  .inspiration-card { width: 205px; height: 165px; flex-basis: 205px; }
  .inspiration-all { display: none; }
  .all-destinations-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
}
@media (max-width: 390px) {
  .stats-grid { grid-template-columns: minmax(0, 1fr); }
  .welcome-actions { align-items: stretch; flex-direction: column; }
  .welcome-actions :deep(.el-button) { width: 100%; margin-left: 0; }
  .all-destinations-grid { grid-template-columns: minmax(0, 1fr); }
}
</style>
