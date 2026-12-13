<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getTrips, type Trip } from '../utils/tripStorage'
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
  preview: 'itinerary' | 'collaboration' | 'map' | 'destination' | 'sharing'
  placement: string
  outputs: string[]
  detail: string
}

const router = useRouter()
const trips = ref<Trip[]>([])
const currentMonth = ref(new Date(new Date().getFullYear(), new Date().getMonth(), 1))
const destinationDialogVisible = ref(false)
const allDestinationsVisible = ref(false)
const featureDialogVisible = ref(false)
const selectedDestination = ref<Destination | null>(null)
const selectedFeature = ref<Feature | null>(null)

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

function loadTrips() {
  trips.value = getTrips()
}
onMounted(() => {
  loadTrips()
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

const defaultImage = 'https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?w=1200&q=85'
function getTripImage(destination: string): string {
  const name = (destination || '').toLowerCase()
  if (name.includes('桂林') || name.includes('广西')) return 'https://images.unsplash.com/photo-1529921879218-f99546d6b7e1?w=900&q=85'
  if (name.includes('京都') || name.includes('日本')) return 'https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?w=900&q=85'
  if (name.includes('瑞士') || name.includes('欧洲')) return 'https://images.unsplash.com/photo-1531366936337-7c912a4589a7?w=900&q=85'
  if (name.includes('三亚') || name.includes('海南')) return 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=900&q=85'
  return defaultImage
}
function handleImageError(event: Event) {
  const img = event.target as HTMLImageElement
  if (img && img.src !== defaultImage) img.src = defaultImage
}
function formatDate(value: string): string {
  const date = parseDate(value)
  return date ? `${date.getMonth() + 1}月${date.getDate()}日` : '日期待定'
}
function tripDuration(trip: Trip): number {
  const start = parseDate(trip.startDate)
  const end = parseDate(trip.endDate)
  if (!start || !end || end < start) return 0
  return Math.floor((end.getTime() - start.getTime()) / 86400000) + 1
}
function tripStatus(trip: Trip): string {
  if (!trip.startDate || !trip.endDate) return '日期待定'
  if (today < trip.startDate.slice(0, 10)) return '即将出发'
  if (today <= trip.endDate.slice(0, 10)) return '旅行进行中'
  return '已结束'
}
function statusClass(trip: Trip): string {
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
  trips: Trip[]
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

const inspirations: Destination[] = [
  { name: '桂林山水', location: '中国 · 广西', image: 'https://images.unsplash.com/photo-1529921879218-f99546d6b7e1?w=900&q=85', description: '沿着漓江感受山水相依的诗意风景，在喀斯特峰林之间寻找慢下来的旅行节奏。', highlights: ['漓江竹筏', '阳朔西街', '象鼻山'] },
  { name: '京都古街', location: '日本 · 京都', image: 'https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?w=900&q=85', description: '穿行于古寺、町屋与石板路之间，感受京都四季变化和传统文化。', highlights: ['清水寺', '伏见稻荷大社', '祇园'] },
  { name: '瑞士雪山', location: '欧洲 · 瑞士', image: 'https://images.unsplash.com/photo-1531366936337-7c912a4589a7?w=900&q=85', description: '雪山、湖泊与草甸构成阿尔卑斯的经典风景，适合安排一场自然探索之旅。', highlights: ['少女峰', '因特拉肯', '卢塞恩湖'] },
  { name: '海岛假期', location: '中国 · 三亚', image: 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=900&q=85', description: '在海风、沙滩和阳光之间放松身心，享受轻松自在的海岛时光。', highlights: ['亚龙湾', '蜈支洲岛', '天涯海角'] },
  { name: '张家界奇峰', location: '中国 · 湖南', image: 'https://images.unsplash.com/photo-1511497584788-876760111969?w=900&q=85', description: '走进层叠山峦与云雾之间，体验壮阔的自然地貌和山间步道。', highlights: ['国家森林公园', '天门山', '金鞭溪'] },
  { name: '成都慢生活', location: '中国 · 四川', image: 'https://images.unsplash.com/photo-1518005020951-eccb494ad742?w=900&q=85', description: '从街巷茶馆到川味美食，在悠闲的城市节奏里发现生活的乐趣。', highlights: ['宽窄巷子', '大熊猫基地', '锦里'] },
  { name: '重庆山城', location: '中国 · 重庆', image: 'https://images.unsplash.com/photo-1547981609-4b6bfe67ca0b?w=900&q=85', description: '感受山城层叠的城市肌理、江岸夜景和热闹鲜活的街头烟火。', highlights: ['洪崖洞', '李子坝', '长江索道'] },
  { name: '厦门海岸', location: '中国 · 福建', image: 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?w=900&q=85', description: '沿着海岸散步，在文艺街区、海边日落和闽南风情中度过悠闲假期。', highlights: ['鼓浪屿', '环岛路', '沙坡尾'] },
  { name: '伊斯坦布尔', location: '土耳其 · 伊斯坦布尔', image: 'https://images.unsplash.com/photo-1524231757912-21f4fe3a7200?w=900&q=85', description: '在欧亚交汇之处探索古老建筑、集市文化与博斯普鲁斯海峡风光。', highlights: ['圣索菲亚大教堂', '蓝色清真寺', '大巴扎'] },
  { name: '巴厘岛度假', location: '印度尼西亚 · 巴厘岛', image: 'https://images.unsplash.com/photo-1537996194471-e657df975ab4?w=900&q=85', description: '热带雨林、海岸与特色寺庙交织，适合安排放松身心的度假行程。', highlights: ['乌布', '海神庙', '金巴兰海滩'] }
]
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
    status: '规划中',
    preview: 'itinerary',
    placement: '旅行详情页 · 每日行程',
    outputs: ['每日时间轴', '景点与活动', '交通和住宿安排', '行程调整记录'],
    detail: '对应旅行详情页中的每日行程区域。组员完成后，这里将承载按天组织的时间轴、景点顺序、交通方式、住宿信息和行程调整记录。'
  },
  {
    title: '多人协作',
    english: 'TEAM COLLABORATION',
    description: '邀请伙伴加入旅行，共同完善计划。',
    icon: '👥',
    tone: 'purple',
    status: '待接入',
    preview: 'collaboration',
    placement: '旅行详情页 · 成员与权限',
    outputs: ['邀请成员', '成员列表', '角色与权限', '共同编辑状态'],
    detail: '对应旅行详情页中的成员与协作区域。组员完成后，这里将展示邀请入口、成员列表、成员身份、权限管理和共同编辑状态。'
  },
  {
    title: '景点管理',
    english: 'ATTRACTION MANAGEMENT',
    description: '围绕当前旅行搜索、收藏景点，并将地点加入行程。',
    icon: '🗺️',
    tone: 'orange',
    status: '待接入',
    preview: 'map',
    placement: '旅行详情页 · 景点与地图',
    outputs: ['景点搜索与筛选', '景点详情与收藏', '加入每日行程', '地图标记与路线参考'],
    detail: '景点管理服务于用户已经创建的某一段旅行：用户可以搜索和筛选系统景点库中的地点，查看景点详情、收藏景点，并将地点加入当前旅行的每日行程；地图用于查看本次旅行涉及的地点分布和游览顺序。它不是面向所有游客的目的地介绍页面。'
  },
  {
    title: '目的地详情',
    english: 'DESTINATION GUIDE',
    description: '浏览目的地整体介绍、代表性风景与旅行攻略。',
    icon: '📍',
    tone: 'green',
    status: '待完善',
    preview: 'destination',
    placement: '目的地详情页 · 目的地介绍',
    outputs: ['目的地实景照片', '城市与地区介绍', '热门景点推荐', '交通与旅行攻略'],
    detail: '目的地详情面向所有正在了解旅行地点的用户，展示桂林、京都、瑞士、三亚等目的地的整体风貌、实景照片、热门景点、交通信息和旅行攻略。它是系统提供的目的地内容介绍，不负责编辑某一段旅行中的景点清单。'
  },
  {
    title: '旅行分享',
    english: 'TRIP SHARING',
    description: '生成只读分享链接，让伙伴查看旅行安排。',
    icon: '🔗',
    tone: 'teal',
    status: '选择旅行',
    preview: 'sharing',
    placement: '旅行详情页 · 分享与导出',
    outputs: ['生成并复制分享链接', '7 天有效期与撤销管理', '访客只读查看公开行程', '浏览器打印行程'],
    detail: '对应旅行详情页中的分享与导出区域。只有项目创建者可以生成和撤销分享链接；链接默认有效 7 天，访客无需登录即可只读查看项目名称、旅行日期、活动名称、活动时间和活动地点。费用、成员个人资料及活动备注不对外公开，并提供浏览器打印行程的入口。'
  }
]
function openFeature(feature: Feature) {
  if (feature.preview === 'sharing') {
    shareOpen.value = true
    return
  }
  if (feature.preview === 'itinerary' || feature.preview === 'map') {
    router.push({ name: 'itinerary', query: feature.preview === 'map' ? { view: 'map' } : {} })
    return
  }
  selectedFeature.value = feature
  featureDialogVisible.value = true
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
                :src="getTripImage(trip.destination)"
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
      <div class="section-heading"><div><span class="section-en">TRAVEL TOOLS</span><h2>让每段旅程，都有条理</h2><p>行程、协作、景点、目的地与分享，五大模块覆盖旅行规划流程</p></div><span class="coming-soon-note">五大功能模块</span></div>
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

            <template v-else>
              <div class="destination-module-preview">
                <img
                  src="https://images.unsplash.com/photo-1529921879218-f99546d6b7e1?w=700&q=85"
                  alt="桂林山水目的地预览"
                  @error="handleImageError"
                />
                <div class="destination-module-overlay">
                  <span>DESTINATION GUIDE</span>
                  <strong>目的地介绍与攻略</strong>
                  <small>风景 / 城市介绍 / 旅行信息</small>
                </div>
              </div>
            </template>
          </div>

          <div class="feature-card-bottom">
            <span class="feature-more">查看模块预览 <b>→</b></span>
          </div>
        </button>
      </div>
    </section>

    <section class="analytics-grid">
      <div class="content-panel chart-panel">
        <div class="panel-heading"><div><span class="section-en">TRAVEL ACTIVITY</span><h2>旅行创建趋势</h2><p>最近六个月创建的旅行项目</p></div><span class="chart-badge">近六个月</span></div>
        <div class="bar-chart"><div v-for="item in monthlyStats" :key="item.label" class="bar-column"><strong>{{ item.count }}</strong><div class="bar-track"><div class="bar-fill" :style="{ height: item.count ? `${Math.max(item.count / maxMonthlyCount * 100, 8)}%` : '3px' }"></div></div><small>{{ item.label }}</small></div></div>
        <div class="chart-description"><span class="chart-description-dot"></span>根据旅行实际创建时间统计，不使用模拟数据。</div>
      </div>
      <div class="content-panel destination-panel">
        <div class="panel-heading"><div><span class="section-en">DESTINATION INSIGHTS</span><h2>目的地分布</h2><p>你计划前往的旅行目的地</p></div><span class="chart-badge">TOP 5</span></div>
        <div v-if="destinationStats.length" class="destination-list">
          <div v-for="(item, index) in destinationStats" :key="item.name" class="destination-row"><div class="destination-name"><span class="destination-rank">{{ String(index + 1).padStart(2, '0') }}</span><strong>{{ item.name }}</strong><small>{{ item.count }} 次</small></div><div class="destination-track"><div class="destination-fill" :style="{ width: `${item.percent}%` }"></div></div></div>
        </div>
        <div v-else class="chart-empty"><div class="chart-empty-icon">◎</div><strong>目的地数据正在等待你的第一段旅程</strong><p>创建旅行后，这里会自动统计目的地分布。</p><button class="text-link" @click="createNewTrip">创建旅行 <span>→</span></button></div>
      </div>
    </section>

    <section class="expense-panel">
      <div class="expense-copy"><span class="section-en">TRAVEL EXPENSES</span><h2>费用管理 · 旅行开支一目了然</h2><p>从预算设置到共同分摊，让每一笔旅途开支都有记录。</p><span class="expense-hint">费用管理功能接入后，这里将展示真实预算、实际支出、分类统计和成员分摊情况。</span><span class="expense-status"><i></i> 费用管理模块 · 待接入</span></div>
      <div class="expense-preview"><div class="expense-ring"><div class="expense-ring-inner"><span>￥</span><strong>待接入</strong></div></div><div class="expense-metrics"><div><span class="metric-dot dot-blue"></span><span>旅行预算</span><strong>待记录</strong></div><div><span class="metric-dot dot-purple"></span><span>实际支出</span><strong>待记录</strong></div><div><span class="metric-dot dot-orange"></span><span>人均费用</span><strong>待记录</strong></div></div></div>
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
    <el-dialog v-model="featureDialogVisible" :title="selectedFeature?.title || '功能模块'" width="500px" class="travel-dialog" destroy-on-close>
      <div v-if="selectedFeature" class="feature-dialog-content">
        <span class="feature-dialog-icon">{{ selectedFeature.icon }}</span>
        <span class="feature-english">{{ selectedFeature.english }}</span>
        <p>{{ selectedFeature.detail }}</p>
        <div class="feature-dialog-placement">
          <span>计划展示位置</span>
          <strong>{{ selectedFeature.placement }}</strong>
        </div>
        <div class="feature-dialog-outputs">
          <span v-for="output in selectedFeature.outputs" :key="output">{{ output }}</span>
        </div>
        <div class="dialog-feature-hint">当前为前端展示预留区域，卡片中的内容是界面示意，不代表真实数据或已接入的分享服务。后续由对应小组接入真实接口、权限校验和交互功能。</div>
      </div>
      <template #footer><el-button type="primary" @click="featureDialogVisible = false">知道了</el-button></template>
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

/* 五个旅行功能入口：桌面端前三张一排，后两张居中 */
.feature-section { margin-top: 30px; }
.feature-grid { display: grid; grid-template-columns: repeat(6, minmax(0, 1fr)); gap: 15px; }
.feature-card { grid-column: span 2; }
.feature-card:nth-child(4) { grid-column: 2 / span 2; }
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
.expense-copy { position: relative; z-index: 1; max-width: 530px; }
.expense-copy h2 { margin: 0 0 9px; color: #263b59; font-size: 20px; }
.expense-copy p { margin: 0; color: #71839b; font-size: 12px; line-height: 1.7; }
.expense-hint { display: block; margin-top: 10px; color: #93a2b5; font-size: 10px; line-height: 1.8; }
.expense-status { display: inline-flex; align-items: center; gap: 7px; margin-top: 13px; padding: 6px 10px; border: 1px solid #e1e8fb; border-radius: 20px; background: rgba(255, 255, 255, .62); color: #8195b3; font-size: 10px; }
.expense-status i { width: 6px; height: 6px; border-radius: 50%; background: #e8ad59; }
.expense-preview { position: relative; z-index: 1; display: flex; align-items: center; gap: 25px; padding-right: 15px; }
.expense-ring { display: grid; width: 112px; height: 112px; flex: 0 0 112px; place-items: center; border: 9px solid #dbe8ff; border-right-color: #a9c8ff; border-radius: 50%; background: rgba(255, 255, 255, .5); }
.expense-ring-inner { display: flex; width: 84px; height: 84px; flex-direction: column; align-items: center; justify-content: center; border-radius: 50%; background: white; color: #438cf5; }
.expense-ring-inner span { font-size: 18px; }
.expense-ring-inner strong { font-size: 10px; }
.expense-metrics { display: flex; flex-direction: column; gap: 11px; }
.expense-metrics > div { display: grid; grid-template-columns: 8px auto auto; align-items: center; gap: 7px; color: #8293aa; font-size: 10px; }
.expense-metrics strong { margin-left: 7px; color: #9ba9ba; font-size: 10px; font-weight: 500; }
.metric-dot { width: 7px; height: 7px; border-radius: 50%; }
.dot-blue { background: #76aaf7; }
.dot-purple { background: #a58bef; }
.dot-orange { background: #e8b36b; }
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
  .expense-panel { align-items: flex-start; }
  .expense-preview { gap: 15px; padding-right: 0; }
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
  .expense-panel { flex-direction: column; padding: 22px; }
  .expense-preview { width: 100%; justify-content: flex-start; }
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
