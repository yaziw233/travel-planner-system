<script setup lang="ts">
import { computed, defineAsyncComponent, onBeforeUnmount, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { isAxiosError } from 'axios'
import { Calendar, Clock, Location } from '@element-plus/icons-vue'
import { listScheduleTrips, loadScheduleTrip, loadScheduleDay, type ScheduleDay, type ScheduleTrip } from '../../api/itinerary'
import { useAccountStore } from '../../stores/account'
import ActivityEditor from './ActivityEditor.vue'
import MapGuide from './MapGuide.vue'
import TripSharePanel from '../sharing/TripSharePanel.vue'
import { removeActivity, type Activity } from '../../api/itinerary'
const DayMap = defineAsyncComponent(() => import('./DayMap.vue'))
const route = useRoute()
const router = useRouter()
const account = useAccountStore()
const id = computed(() => String(route.params.id || ''))
const trips = ref<ScheduleTrip[]>([])
const trip = ref<ScheduleTrip>()
const project = computed(() => trip.value)
const day = ref<ScheduleDay>()
const busy = ref(false)
const error = ref('')
const loginNeeded = ref(false)
const mapMode = computed(() => route.query.view === 'map')
const mapGuide = computed(() => mapMode.value && (!id.value || (!busy.value && !day.value)))
const editing = ref(false)
const editItem = ref<Activity>()
const confirming = ref<number>()
const deleting = ref(false)
const actionError = ref('')
const statusText = ref('')
const activities = computed(() => [...(day.value?.items || [])].sort((a, b) => a.startTime.localeCompare(b.startTime) || a.itemId - b.itemId))
let generation = 0
onBeforeUnmount(() => { generation++ })

function link(tripId: number | string, date?: string) {
  return { name: 'itinerary', params: { id: String(tripId) }, query: { date, view: mapMode.value ? 'map' : undefined } }
}
function edit(item?: Activity) {
  editItem.value = item
  confirming.value = undefined
  editing.value = true
  actionError.value = statusText.value = ''
}
function signIn() {
  account.profile = null
  router.push({ name: 'login', query: { next: route.fullPath } })
}
async function saved(date: string) {
  editing.value = false
  statusText.value = '活动已保存。'
  if (date !== day.value?.activityDate) selectDate(date)
  else await load()
}
async function confirmDelete(item: Activity) {
  if (deleting.value) return
  const current = generation
  deleting.value = true
  actionError.value = statusText.value = ''
  try {
    await removeActivity(id.value, item)
    if (current === generation) { statusText.value = '活动已删除。'; await load() }
    else if (route.name === 'itinerary') await load()
  } catch (cause) {
    if (current !== generation) return
    const response = isAxiosError(cause) ? cause.response : undefined
    if (response?.status === 401) signIn()
    else actionError.value = response?.data?.message || '删除失败，请刷新行程后重试。'
  } finally { deleting.value = false; confirming.value = undefined }
}
function selectDate(date: string) {
  if (date) router.push(link(id.value, date))
}
async function load() {
  if (route.name !== 'itinerary') return
  editing.value = false
  confirming.value = undefined
  actionError.value = ''
  const current = ++generation
  const key = id.value
  const date = typeof route.query.date === 'string' ? route.query.date : undefined
  error.value = ''
  loginNeeded.value = false
  busy.value = true
  if (String(trip.value?.tripId) !== key) trip.value = undefined
  if (String(day.value?.tripId) !== key) day.value = undefined
  try {
    if (!key) {
      trips.value = []
      const result = await listScheduleTrips()
      if (generation === current) trips.value = result
    } else if (/^\d+$/.test(key)) {
      const [info, result] = await Promise.all([
        trip.value || loadScheduleTrip(key),
        loadScheduleDay(key, date)
      ])

      if (generation === current) {
        trip.value = info
        day.value = result
      }
    } else {
      error.value = '旅行项目编号无效。'
    }
  } catch (cause) {
    if (current !== generation) return
    const status = isAxiosError(cause) ? cause.response?.status : undefined
    if (status === 401) {
      account.profile = null
      loginNeeded.value = true
      error.value = '登录后即可查看账号中的旅行行程。'
    } else if (status === 403) error.value = '你暂无权限查看此旅行的行程。'
    else if (status === 404) error.value = '旅行不存在或已被删除。'
    else if (status === 400) error.value = '日期无效，请返回旅行第一天。'
    else error.value = '行程服务暂时无法连接，请稍后重试。'
    day.value = undefined
  } finally {
    if (current === generation) busy.value = false
  }
}
watch(() => route.fullPath, () => { statusText.value = ''; load() }, { immediate: true })
</script>

<template>
  <div class="schedule" :class="{ 'map-layout': mapMode, 'map-directory': mapGuide }">
    <MapGuide v-if="mapGuide" />
    <header v-else class="schedule-cover">
      <RouterLink v-if="id" :to="{ name: 'itinerary', query: { view: mapMode ? 'map' : undefined } }">← 选择其他旅行</RouterLink>
      <h1>{{ project?.name || (mapMode ? '行程地图' : '每日行程') }}</h1>
      <p v-if="project">{{ project.destination }} · {{ project.startDate || '日期待定' }}<template v-if="project.endDate"> 至 {{ project.endDate }}</template></p>
      <p v-else>{{ mapMode ? '选择旅行，在地图上查看每天的停靠点。' : '选择旅行，按天查看活动安排。' }}</p>
      <div v-if="!id" class="journal-photo" aria-hidden="true"></div>
      <aside v-if="!mapMode && !id" class="planner-note"><h2>出发前的小安排</h2>
        <p>先定下每天最想去的一站，再安排用餐和休息。两个地点之间留出交通时间，旅途中也能走得从容一些。</p>
      </aside>
      <nav v-if="day?.dates.length" class="schedule-days" aria-label="选择行程日期">
        <button v-for="(date, i) in day.dates" :key="date" :aria-current="date === (route.query.date || day.activityDate) ? 'date' : undefined" @click="selectDate(date)">
          <small>第 {{ i + 1 }} 天</small><time :datetime="date">{{ date.slice(5) }}</time>
        </button>
      </nav>
    </header>
    <div class="journal-page">
    <RouterLink v-if="id && mapGuide" :to="{ name: 'itinerary', query: { view: 'map' } }">← 选择其他旅行</RouterLink>
    <template v-if="!id">
      <h2>{{ mapMode ? '选择要查看的旅行' : '账号中的旅行' }}</h2>
      <p v-if="mapMode" class="directory-caption">这里列出当前账号可访问的旅行。选择项目后，可按日期查看地点分布。</p>
      <p v-else class="directory-caption">选择一段旅行，翻到想安排的那一天。活动按开始时间排列，点开「地点地图」还能对照各站的位置。</p>
      <div v-if="trips.length" class="schedule-projects">
        <RouterLink v-for="t in trips" :key="t.tripId" :to="link(t.tripId)"><strong>{{ t.name }}</strong><span>{{ t.destination }} · {{ t.startDate }} 至 {{ t.endDate }}</span></RouterLink>
      </div>
      <p v-else-if="!busy && !error" class="schedule-box">当前账号还没有可查看的旅行。</p>
    </template>
    <p v-if="busy" class="schedule-box" role="status">正在读取{{ id ? '当日行程' : '旅行列表' }}…</p>
    <div v-else-if="error" class="schedule-box" role="alert">
      <p>{{ error }}</p>
      <RouterLink v-if="loginNeeded" :to="{ name: 'login', query: { next: route.fullPath } }">去登录</RouterLink>
      <button v-else @click="load">重新加载</button>
      <RouterLink v-if="id && route.query.date" :to="link(id)">查看第一天</RouterLink>
    </div>
    <section v-else-if="day" class="schedule-sheet">
      <TripSharePanel v-if="!mapMode && trip?.creatorId" :key="id" :trip-id="id" :creator-id="trip.creatorId" />
      <div class="view-tools">
        <RouterLink :to="{ query: { date: day.activityDate } }" :aria-current="!mapMode ? 'page' : undefined">时间轴</RouterLink>
        <RouterLink :to="{ query: { date: day.activityDate, view: 'map' } }" :aria-current="mapMode ? 'page' : undefined">地点地图</RouterLink>
        <button v-if="!mapMode && !editing" @click="edit()">＋ 添加活动</button>
      </div>
      <p v-if="statusText" role="status">{{ statusText }}</p>
      <p v-if="actionError" role="alert">{{ actionError }} <button @click="load">刷新行程</button></p>
      <DayMap v-if="mapMode" :activities="activities" :date="day.activityDate" />
      <ActivityEditor v-else-if="editing" :trip-id="id" :date="day.activityDate" :dates="day.dates" :item="editItem"
        @cancel="editing = false" @saved="saved" @reload="load" @unauthorized="signIn" />
      <template v-else>
      <div class="schedule-heading"><div><small>每日行程</small><h2>{{ day.activityDate }}</h2></div><span>{{ activities.length }} 项活动</span></div>
      <p v-if="activities.length" class="day-summary">当天从 <strong>{{ activities[0]?.startTime }}</strong> 开始，最后一项活动预计在 <strong>{{ activities[activities.length - 1]?.endTime }}</strong> 结束。</p>
      <ol v-if="activities.length" class="schedule-line">
        <li v-for="item in activities" :key="item.itemId">
          <div class="schedule-time"><Clock />{{ item.startTime }} – {{ item.endTime }}</div>
          <article><small v-if="item.activityType">{{ item.activityType }}</small><h3>{{ item.name }}</h3>
            <p v-if="item.locationName || item.locationAddress"><Location />{{ [item.locationName, item.locationAddress].filter(Boolean).join(' · ') }}</p>
            <p v-if="item.notes" class="schedule-notes">备注：{{ item.notes }}</p>
            <div v-if="confirming === item.itemId" class="activity-actions" role="group" aria-label="删除确认">
              <strong>删除「{{ item.name }}」？</strong>
              <button :disabled="deleting" @click="confirmDelete(item)">确认删除</button><button :disabled="deleting" @click="confirming = undefined">取消</button>
            </div>
            <div v-else class="activity-actions"><button :disabled="deleting" @click="edit(item)">编辑</button><button :disabled="deleting" @click="confirming = item.itemId">删除</button></div>
          </article>
        </li>
      </ol>
      <div v-else class="schedule-empty"><Calendar /><h3>当天暂无活动</h3><p>点击「添加活动」，为这一天定下第一站。也可以切换日期，看看前后两天的安排。</p></div>
      </template>
    </section>
    </div>
  </div>
</template>

<style scoped>
.schedule {
  --ink: #293f5e;
  --accent: #438cf5;
  --rule: #e7edf5;

  display: grid;
  grid-template-columns: minmax(210px, 30%) minmax(0, 1fr);
  align-items: stretch;
  max-width: 1200px;
  margin: 16px auto;
  overflow: hidden;
  overflow-wrap: anywhere;
  color: var(--ink);
  background: #fff;
  border: 1px solid #e7edf5;
  border-radius: 18px;
  box-shadow: 0 8px 28px rgba(41, 63, 94, .05);

  font-family: "Microsoft YaHei", "PingFang SC",
    "Noto Sans CJK SC", sans-serif;
}

.schedule-cover {
  min-width: 0;
  padding: clamp(22px, 3vw, 38px);
  background: #f0f5fc;
  border-right: 1px solid var(--rule);
}

.schedule-cover h1,
.schedule-heading h2 {
  font-family: "Microsoft YaHei", "PingFang SC",
    "Noto Sans CJK SC", sans-serif;
  font-weight: 700;
}

.schedule-cover h1 {
  margin: 16px 0;
  color: #293f5e;
  font-size: clamp(26px, 3vw, 38px);
  line-height: 1.4;
}

.schedule-cover p,
.schedule article p,
.schedule-box p {
  line-height: 1.8;
}

.schedule-cover a,
.schedule a {
  color: var(--accent);
  text-underline-offset: 4px;
}

.schedule a:focus-visible,
.schedule button:focus-visible {
  outline: 3px solid #9ac5ff;
  outline-offset: 3px;
}

.journal-photo {
  aspect-ratio: 4 / 5;
  margin: 30px 4px 12px;
  overflow: hidden;
  border: 5px solid white;
  border-radius: 13px;
  transform: none;
  background: url('../../assets/account/switzerland.jpg') center / cover;
  box-shadow: 0 5px 18px rgba(40, 70, 110, .1);
}

.planner-note {
  margin-top: 24px;
  padding: 17px;
  background: white;
  border: 1px solid var(--rule);
  border-radius: 12px;
}

.schedule .planner-note h2 {
  margin: 0 0 8px;
  color: #293f5e;
  font-size: 17px;
  font-weight: 700;
}

.planner-note p {
  color: #8798ae;
  font-size: 13px;
  line-height: 1.8;
}

.schedule-days {
  display: flex;
  flex-direction: column;
  gap: 7px;
  max-height: 55vh;
  overflow: auto;
  margin: 22px -4px 0;
  padding: 4px;
}

.schedule-days button {
  display: flex;
  flex: none;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 14px;
  color: #627893;
  background: white;
  border: 1px solid #e8eef6;
  border-radius: 9px;
  cursor: pointer;
  transition: all .2s;
}

.schedule-days button:hover {
  color: var(--accent);
  border-color: #b9d5fa;
}

.schedule-days button[aria-current=date] {
  color: white;
  background: var(--accent);
  border-color: var(--accent);
  box-shadow: 0 4px 12px rgba(67, 140, 245, .2);
}

.schedule-days time,
.schedule-time {
  font-variant-numeric: tabular-nums;
}

.journal-page {
  min-width: 0;
  padding: clamp(20px, 3vw, 40px);
  background: #fff;
}

.schedule h2 {
  margin: 24px 0 12px;
  font-size: 21px;
}

.journal-page > h2:first-child {
  margin-top: 0;
}

.schedule-projects {
  border-top: 1px solid var(--rule);
}

.schedule-projects a {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 7px;
  padding: 17px 12px;
  color: var(--ink);
  text-decoration: none;
  border-bottom: 1px solid var(--rule);
  border-radius: 8px;
}

.schedule-projects a::after {
  content: '→';
  grid-column: 2;
  grid-row: 1 / 3;
  align-self: center;
  color: var(--accent);
}

.schedule-projects a:hover {
  background: #f5f8fd;
}

.schedule-projects span,
.schedule-heading span,
.schedule article p {
  color: #8798ae;
  font-size: 13px;
}

.directory-caption {
  color: #8798ae;
  font-size: 14px;
  line-height: 1.8;
}

.schedule-box {
  margin: 18px 0;
  padding: 20px;
  color: #526984;
  background: #f5f8fd;
  border: 1px solid #e7edf5;
  border-radius: 12px;
  line-height: 1.8;
}

.schedule-box a {
  margin-right: 14px;
}

.schedule button {
  padding: 9px 15px;
  color: #438cf5;
  background: white;
  border: 1px solid #dce8f6;
  border-radius: 9px;
  cursor: pointer;
  transition: all .2s;
}

.schedule button:hover {
  background: #f0f6ff;
  border-color: #9ac5ff;
}

.view-tools,
.activity-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  margin: 12px 0;
}

.view-tools {
  padding-bottom: 12px;
  border-bottom: 1px solid var(--rule);
}

.view-tools a {
  padding: 9px 15px;
  color: #71849e;
  border-radius: 9px;
  text-decoration: none;
}

.view-tools a[aria-current=page] {
  color: white;
  background: var(--accent);
  font-weight: 600;
  border: 0;
}

.view-tools button {
  margin-left: auto;
  color: white;
  background: var(--accent);
  border-color: var(--accent);
}

.view-tools button:hover {
  background: #3278d5;
}

.schedule-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--rule);
}

.schedule-heading small {
  color: #8798ae;
  font-size: 13px;
}

.schedule-heading h2 {
  margin: 7px 0 0;
  color: #293f5e;
  font-size: clamp(25px, 3vw, 34px);
  font-weight: 700;
  letter-spacing: 0;
  line-height: 1.4;
  font-variant-numeric: tabular-nums;
}

.schedule-heading span {
  white-space: nowrap;
}

.day-summary {
  margin: 16px 0;
  padding: 13px 16px;
  color: #627893;
  background: #f2f7ff;
  border-left: 3px solid var(--accent);
  border-radius: 0 9px 9px 0;
  line-height: 1.8;
  font-size: 13px;
}

.day-summary strong {
  color: var(--accent);
  font-variant-numeric: tabular-nums;
}

.schedule-line {
  margin: 22px 0 0;
  padding: 0;
  list-style: none;
}

.schedule-line li {
  display: grid;
  grid-template-columns: 132px minmax(0, 1fr);
  gap: 12px;
}

.schedule article {
  position: relative;
  padding: 0 0 25px 20px;
  border-left: 2px solid #e4edf8;
}

.schedule article::before {
  position: absolute;
  top: 5px;
  left: -6px;
  width: 10px;
  height: 10px;
  content: '';
  background: var(--accent);
  border: 2px solid white;
  border-radius: 50%;
  box-shadow: 0 0 0 2px #d8e8fb;
}

.schedule-time {
  color: #526984;
  font-size: 14px;
  font-weight: 600;
}

.schedule svg {
  width: 16px;
  vertical-align: middle;
  margin-right: 5px;
}

.schedule article h3 {
  margin: 3px 0 8px;
  color: #293f5e;
  font-size: 16px;
}

.schedule article p {
  margin: 6px 0;
  line-height: 1.7;
}

.schedule-notes {
  white-space: pre-line;
}

.activity-actions {
  margin-top: 12px;
}

.activity-actions button {
  font-size: 12px;
}

.schedule-empty {
  padding: 45px 15px;
  color: #8798ae;
  text-align: center;
}

.schedule-empty h3 {
  color: #526984;
}

.schedule:not(.map-layout) .journal-page {
  background: #fff;
}

.schedule.map-layout {
  --ink: #293f5e;
  --accent: #438cf5;
  --rule: #e7edf5;

  display: block;
  background: #f4f7fb;
  border-color: #e7edf5;
  border-radius: 18px;
}

.schedule.map-layout.map-directory {
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(0, 1fr);
  background: #f4f7fb;
}

.map-directory .journal-page {
  align-self: start;
}

.map-layout .schedule-cover {
  position: relative;
  isolation: isolate;
  overflow: hidden;
  padding: clamp(22px, 4vw, 42px);
  color: white;
  background: #263f61;
  border: 0;
}

.map-layout .schedule-cover::before {
  position: absolute;
  z-index: -1;
  inset: 0;
  content: '';
  background:
    linear-gradient(100deg, #1d3659e8 10%, #254c75a8 65%, #254c7520),
    url('../../assets/account/guilin.jpg') center 48% / cover;
}

.map-layout .schedule-cover h1 {
  color: white;
  font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
  font-size: clamp(27px, 4vw, 38px);
}

.map-layout .schedule-cover a {
  color: white;
}

.map-layout .schedule-cover p {
  color: #edf4ff;
}

.map-layout .journal-photo {
  display: none;
}

.map-layout .schedule-days {
  flex-direction: row;
  gap: 8px;
  overflow-x: auto;
}

.map-layout .schedule-days button {
  min-width: 90px;
  flex-direction: column;
  align-items: flex-start;
  color: #526984;
  background: white;
  border: 1px solid #e7edf5;
  border-radius: 10px;
}

.map-layout .schedule-days button[aria-current=date] {
  color: white;
  background: var(--accent);
  border-color: var(--accent);
}

.map-layout .journal-page {
  padding: clamp(18px, 3vw, 32px);
}

.map-layout .schedule-box {
  background: white;
  border-color: #e7edf5;
}

.map-layout .view-tools {
  width: fit-content;
  gap: 4px;
  padding: 4px;
  background: #f0f4fa;
  border: 0;
  border-radius: 11px;
}

.map-layout .view-tools a {
  border: 0;
  border-radius: 8px;
  font-size: 13px;
}

.map-layout .view-tools a[aria-current=page] {
  background: var(--accent);
  color: white;
  box-shadow: none;
}

.map-layout .schedule-projects {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 240px), 1fr));
  gap: 12px;
  border: 0;
}

.map-layout .schedule-projects a {
  padding: 18px;
  background: white;
  border: 1px solid #e7edf5;
  border-radius: 12px;
}

@media (max-width: 850px) {
  .schedule,
  .schedule.map-layout.map-directory {
    grid-template-columns: 1fr;
  }

  .schedule-cover {
    border-right: 0;
    border-bottom: 1px solid var(--rule);
  }

  .journal-photo {
    display: none;
  }

  .schedule-days {
    flex-direction: row;
  }

  .schedule-days button {
    flex-direction: column;
    gap: 5px;
  }
}

@media (max-width: 600px) {
  .schedule-line li {
    grid-template-columns: 1fr;
    gap: 7px;
  }

  .schedule-heading {
    align-items: flex-start;
  }
}
</style>