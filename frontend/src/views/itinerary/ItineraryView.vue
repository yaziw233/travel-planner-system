<script setup lang="ts">
import { computed, defineAsyncComponent, onBeforeUnmount, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { isAxiosError } from 'axios'
import { Calendar, Clock, Location } from '@element-plus/icons-vue'
import { getTripById, getTrips } from '../../utils/tripStorage'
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
const localTrips = ref(getTrips())
const local = computed(() => id.value && !/^\d+$/.test(id.value) ? getTripById(id.value) : undefined)
const trip = ref<ScheduleTrip>()
const project = computed(() => local.value || trip.value)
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
      localTrips.value = getTrips()
      trips.value = []
      const result = await listScheduleTrips()
      if (generation === current) trips.value = result
    } else if (/^\d+$/.test(key)) {
      const [info, result] = await Promise.all([trip.value || loadScheduleTrip(key), loadScheduleDay(key, date)])
      if (generation === current) { trip.value = info; day.value = result }
    } else if (!local.value) error.value = '找不到这个旅行项目。'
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
    <div v-else-if="local" class="schedule-box"><Calendar /><h2>{{ local.name }} · 本地旅行尚未同步</h2><p>当前旅行保存在此浏览器中。请选择账号中的旅行，查看已保存的每日活动。</p><RouterLink :to="{ name: 'itinerary', query: { view: mapMode ? 'map' : undefined } }">选择旅行</RouterLink></div>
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
    <template v-if="!id && localTrips.length"><h2>此设备上的旅行</h2><div class="schedule-projects">
      <RouterLink v-for="t in localTrips" :key="t.id" :to="link(t.id)"><strong>{{ t.name }}</strong><span>{{ t.destination }} · 本地旅行</span></RouterLink>
    </div></template>
    </div>
  </div>
</template>

<style scoped>
.planner-note { margin-top: 24px; padding: 16px 0 0; border-top: 1px dashed #b7a890; }
.schedule .planner-note h2 { margin: 0; font: 700 19px/1.5 "Songti SC",SimSun,serif; color: #804530; }
.planner-note p { font-size: 14px; color: #5e5349; }
.day-summary { margin: 16px 0; padding: 12px 16px; background: #f5ecdb; border-radius: 0 8px 8px 0; border-left: 3px solid #b67e50; color: #655341; line-height: 1.7; }
.day-summary strong { color: #81442f; font-variant-numeric: tabular-nums; }
.schedule:not(.map-layout) .journal-page { background: repeating-linear-gradient(0deg,transparent 0 31px,#9372480a 31px 32px), #fffdf7; }
.schedule.map-layout.map-directory { display: grid; grid-template-columns: minmax(0, 1.05fr) minmax(0, 1fr); background: #fffdf6; }
.map-directory .journal-page { align-self: start; }
.directory-caption { font-size: 14px; line-height: 1.8; color: #53675e; }
@media(max-width: 850px) {
  .schedule.map-layout.map-directory { grid-template-columns: 1fr; }
  .map-directory .journal-page { grid-row: 1; }
}
.schedule.map-layout { --ink: #163f43; --accent: #17605b; --rule: #cedbd3; display: block; background: #f5f7f1; border-color: #c8d7d0; border-radius: 20px; }
.map-layout .schedule-cover {
  position: relative; isolation: isolate; overflow: hidden; color: #fff;
  padding: clamp(22px,4vw,46px); border: 0; background: #123e41;
}
.map-layout .schedule-cover::before { content: ''; position: absolute; inset: 0; z-index: -1;
  background: linear-gradient(96deg,#103a3de8 12%,#16494aca 47%,#153c3930),url('../../assets/account/guilin.jpg') center 48% / cover;
}
.map-layout .schedule-cover h1 { font: 700 clamp(30px,4vw,48px)/1.2 Georgia,"Songti SC",SimSun,serif; }
.map-layout .schedule-cover a { color: #fff; text-underline-offset: 4px; }
.map-layout .schedule-cover p { color: #edf5ed; }
.map-layout .journal-photo { display: none; }
.map-layout .schedule-days { flex-direction: row; gap: 8px; overflow-x: auto; }
.map-layout .schedule-days button { background: #173e40ea; color: white; border: 1px solid #ffffff5e; border-radius: 8px; }
.map-layout .schedule-days button[aria-current=date] { background: #ffdf9a; border-color: #ffdf9a; color: #343c31; }
.map-layout .journal-page { padding: clamp(14px,2.5vw,30px); }
.map-layout .schedule-box { background: #fff; border-color: #287b70; border-radius: 0 10px 10px 0; }
.map-layout .view-tools { width: fit-content; gap: 2px; padding: 4px; background: #e3ebe4; border-radius: 10px; }
.map-layout .view-tools a { border: 0; border-radius: 7px; font-size: 14px; }
.map-layout .view-tools a[aria-current=page] { border: 0; background: white; box-shadow: 0 1px 5px #183a3121; }
.map-layout .schedule-projects { display: grid; gap: 10px; grid-template-columns: repeat(auto-fit,minmax(min(100%,240px),1fr)); border: 0; }
.map-layout .schedule-projects a { padding: 18px; border: 1px solid #d1ddd3; border-radius: 12px; background: white; }
.view-tools,.activity-actions { display: flex; flex-wrap: wrap; align-items: center; gap: 9px; margin: 12px 0; }
.view-tools a { padding: 7px 10px; text-decoration: none; }
.view-tools a[aria-current=page] { border-bottom: 2px solid currentColor; font-weight: bold; }
.view-tools button { margin-left: auto; }
.schedule { --ink: #302f3b; --accent: #9b4937; --rule: #ded5c7; display: grid; grid-template-columns: minmax(210px, 30%) minmax(0, 1fr); align-items: stretch; max-width: 1120px; margin: 12px auto; color: var(--ink); border: 1px solid var(--rule); border-radius: 12px; overflow: hidden; background: #fffdf7; box-shadow: 0 10px 30px #40331e0c; overflow-wrap: anywhere; }
.schedule-cover { min-width: 0; padding: clamp(22px, 3vw, 40px); background: #eee7d9; border-right: 1px solid #d6cabb; }
.schedule-cover h1, .schedule-heading h2 { font-family: Georgia, "Songti SC", SimSun, serif; }
.schedule-cover h1 { margin: 16px 0; font-size: clamp(30px, 3vw, 46px); line-height: 1.18; }
.schedule-cover p, .schedule article p, .schedule-box p { line-height: 1.7; }
.journal-photo { aspect-ratio: 4 / 5; margin: 36px 4px 12px; border: 7px solid #fffdf7; border-bottom-width: 19px; transform: rotate(-3deg); background: url('../../assets/account/switzerland.jpg') center / cover; box-shadow: 0 5px 10px #463c2e23; }
.journal-page { min-width: 0; padding: clamp(20px, 4vw, 52px); }
.schedule a { color: var(--accent); text-underline-offset: 4px; }
.schedule a:focus-visible, .schedule button:focus-visible { outline: 3px solid #8a563d; outline-offset: 2px; }
.schedule h2 { font-size: 21px; margin: 24px 0 12px; }
.journal-page > h2:first-child { margin-top: 0; }
.schedule-projects { border-top: 1px solid var(--rule); }
.schedule-projects a { display: grid; grid-template-columns: 1fr auto; gap: 7px; padding: 17px 4px; border-bottom: 1px solid var(--rule); color: var(--ink); text-decoration: none; }
.schedule-projects a::after { content: '→'; grid-column: 2; grid-row: 1 / 3; align-self: center; color: var(--accent); }
.schedule-projects a:hover { background: #f4efe5; }
.schedule-projects span, .schedule-heading span, .schedule article p { color: #615b56; font-size: 14px; }
.schedule-box { margin: 18px 0; padding: 18px; background: #f8f2e8; border-left: 3px solid #b66d55; }
.schedule-box a { margin-right: 14px; }
.schedule button { cursor: pointer; border: 1px solid #cbbcaf; background: #fffaf2; color: #6f382d; border-radius: 5px; padding: 9px 14px; }
.schedule-days { display: flex; flex-direction: column; gap: 4px; margin: 22px -4px 0; padding: 4px; max-height: 55vh; overflow: auto; }
.schedule-days button { flex: none; display: flex; align-items: baseline; justify-content: space-between; gap: 10px; border: 0; color: var(--ink); background: transparent; padding: 12px; }
.schedule-days time, .schedule-time { font-variant-numeric: tabular-nums; }
.schedule-days button[aria-current=date] { background: #873f31; color: white; }
.schedule-heading { display: flex; align-items: end; justify-content: space-between; gap: 8px; border-bottom: 2px solid var(--ink); padding-bottom: 14px; }
.schedule-heading h2 { font-size: clamp(28px, 4vw, 44px); margin: 4px 0 0; }
.schedule-line { list-style: none; margin: 20px 0 0; padding: 0; }
.schedule-line li { display: grid; grid-template-columns: 132px minmax(0,1fr); gap: 12px; }
.schedule article { position: relative; padding: 0 0 24px 20px; border-left: 1px solid #cda48e; }
.schedule article::before { content: ''; position: absolute; top: 5px; left: -5px; width: 9px; height: 9px; background: var(--accent); border-radius: 50%; }
.schedule h3 { margin: 3px 0 8px; }
.schedule-time { color: #744036; font-size: 14px; font-weight: 600; }
.schedule svg { width: 16px; vertical-align: middle; margin-right: 4px; }
.schedule article p { margin: 5px 0; }
.schedule-notes { white-space: pre-line; }
.schedule-empty { padding: 36px 12px; text-align: center; color: #62594f; }
@media (max-width: 850px) {
  .schedule { grid-template-columns: 1fr; }
  .schedule-cover { border-right: 0; border-bottom: 1px solid var(--rule); }
  .journal-photo { display: none; }
  .schedule-days { flex-direction: row; }
  .schedule-days button { flex-direction: column; gap: 4px; }
}
@media (max-width: 600px) { .schedule-line li { grid-template-columns: 1fr; gap: 7px; } }
</style>
