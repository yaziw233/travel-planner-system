<script setup lang="ts">
import { computed, onBeforeUnmount, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { isAxiosError } from 'axios'
import { ElMessage } from 'element-plus'
import { CollectionTag, Compass, Location, Timer } from '@element-plus/icons-vue'
import { pois, type Poi, type PoiFilters } from '../../api/pois'
import { useAccountStore } from '../../stores/account'
import './pois.css'
function getVisitAdvice(category?: string | null): string {
  const advice: Record<string, string> = {
    '历史文化': '建议提前了解历史背景，预留充足参观时间。',
    '公园': '建议穿着舒适的鞋子，安排散步和休息时间。',
    '自然风光': '建议结合天气情况，合理安排游览路线。',
    '城市地标': '建议结合周边景点，安排城市观光路线。',
    '博物馆': '建议提前了解开放时间及预约要求。',
    '海滨': '建议关注天气和海况，做好防晒准备。'
  }

  return advice[category || ''] || '建议提前规划路线，并根据实际情况安排游览时间。'
}
const route = useRoute()
const router = useRouter()
const account = useAccountStore()
const savedPage = computed(() => route.name === 'favorites')
const detailPage = computed(() => route.name === 'poi-detail')
const filters = reactive<PoiFilters>({ keyword: '', city: '', category: '' })
const categories = ref<string[]>(['历史文化', '公园', '休息点'])
const results = ref<Poi[]>([])
const saved = ref<Poi[]>([])
const detail = ref<Poi>()
const loading = ref(true)
const failure = ref('')
const pending = reactive(new Set<number>())
const savedIds = computed(() => new Set(saved.value.map(item => item.poiId)))
let generation = 0
onBeforeUnmount(() => { generation++ })

function queryText(key: string) {
  const value = route.query[key]
  return typeof value === 'string' ? value : ''
}
function filterQuery() {
  return Object.fromEntries(Object.entries(filters).map(([k, v]) => [k, v.trim()]).filter(([, v]) => v))
}
function search() {
  router.push({ name: 'pois', query: filterQuery() })
}
function reset() {
  Object.assign(filters, { keyword: '', city: '', category: '' })
  search()
}
function detailLink(item: Poi) {
  return { name: 'poi-detail', params: { poiId: item.poiId }, query: savedPage.value ? { from: 'favorites' } : filterQuery() }
}
const backLink = computed(() => ({
  name: route.query.from === 'favorites' ? 'favorites' : 'pois',
  query: route.query.from === 'favorites' ? {} : filterQuery(),
}))

function problem(error: unknown) {
  if (isAxiosError(error)) {
    if (error.response?.status === 401) {
      account.profile = null
      void router.replace({ name: 'login', query: { next: route.fullPath } })
      return '请登录后继续。'
    }
    if (error.response?.status === 403) return '当前账号没有访问权限。'
    if (error.response?.status === 404) return '这个景点已下架或不存在。'
    if (typeof error.response?.data?.message === 'string') return error.response.data.message
  }
  return '暂时无法连接景点服务，请稍后重试。'
}
async function load() {
  if (!['pois', 'favorites', 'poi-detail'].includes(String(route.name))) return
  const current = ++generation
  loading.value = true
  failure.value = ''
  detail.value = undefined
  Object.assign(filters, { keyword: queryText('keyword'), city: queryText('city'), category: queryText('category') })
  try {
    const [favorites, data] = await Promise.all([
      pois.favorites(),
      detailPage.value ? pois.detail(String(route.params.poiId)) : savedPage.value ? null : pois.search({ ...filters }),
    ])
    if (current !== generation) return
    saved.value = favorites
    if (Array.isArray(data)) {
      results.value = data
      categories.value = [...new Set([...categories.value, ...data.map(item => item.category).filter(Boolean)])]
    } else if (data) detail.value = data
  } catch (error) {
    if (current === generation) failure.value = problem(error)
  } finally {
    if (current === generation) loading.value = false
  }
}
watch(() => route.fullPath, load, { immediate: true })

async function toggle(item: Poi) {
  if (pending.has(item.poiId)) return
  const add = !savedIds.value.has(item.poiId)
  const current = generation
  pending.add(item.poiId)
  try {
    await pois.favorite(item.poiId, add)
    if (current !== generation) { await load(); return }
    saved.value = add ? [item, ...saved.value] : saved.value.filter(p => p.poiId !== item.poiId)
    ElMessage.success(add ? '已加入我的收藏' : '已取消收藏')
  } catch (error) {
    if (current === generation) ElMessage.error(problem(error))
  } finally {
    pending.delete(item.poiId)
  }
}
const cards = computed(() => savedPage.value ? saved.value : results.value)
</script>

<template>
  <div class="poi-page" :class="{ 'saved-album': savedPage }">
    <header class="poi-hero" :class="{ 'poi-hero-favorites': savedPage, 'poi-hero-discover': route.name === 'pois' }">
      <nav aria-label="景点导航">
        <RouterLink :to="{ name: 'pois' }">景点发现</RouterLink>
        <RouterLink :to="{ name: 'favorites' }">我的收藏</RouterLink>
      </nav>
      <h1>{{ detailPage ? detail?.name || '景点详情' : savedPage ? '我的收藏' : '探索景点' }}</h1>
      <p>{{ detailPage ? [detail?.city, detail?.category].filter(Boolean).join(' · ') : savedPage ? '把想去的地方留在这里。下次安排行程时，翻开收藏，看看哪一站值得多留半天。' : '按名称、城市或类别，寻找下一站。' }}</p>
    </header>
    <aside v-if="savedPage" class="album-note">
      <CollectionTag aria-hidden="true" /><div><h2>从收藏到出发</h2>
      <p>点开景点名称，比较地址和建议游览时长。确定出行日期后，可以在每日行程中添加活动并关联这个景点。</p>
      <RouterLink to="/app/itinerary">打开每日行程 →</RouterLink></div>
    </aside>
    <form v-if="!detailPage && !savedPage" class="poi-filters" @submit.prevent="search">
      <label>景点名称<input v-model="filters.keyword" type="search" maxlength="100" placeholder="输入景点名称" /></label>
      <label>城市<input v-model="filters.city" maxlength="100" placeholder="全部城市" /></label>
      <label>类别<input v-model="filters.category" list="poi-categories" maxlength="50" placeholder="选择或输入类别" /></label>
      <datalist id="poi-categories"><option v-for="c in categories" :key="c" :value="c" /></datalist>
      <button class="poi-primary">搜索</button><button type="button" @click="reset">重置</button>
    </form>
    <RouterLink v-if="detailPage" class="poi-back" :to="backLink">← 返回{{ backLink.name === 'favorites' ? '我的收藏' : '景点列表' }}</RouterLink>
    <div v-if="loading" class="poi-state" role="status">正在加载景点…</div>
    <div v-else-if="failure" class="poi-state" role="alert"><p>{{ failure }}</p><button @click="load">重新加载</button></div>
    <article v-else-if="detailPage && detail" class="poi-detail">
      <div class="poi-heading"><h2>游览信息</h2>
        <button :disabled="pending.has(detail.poiId)" :aria-pressed="savedIds.has(detail.poiId)" @click="toggle(detail)">{{ savedIds.has(detail.poiId) ? '取消收藏' : '加入收藏' }}</button>
      </div>
      <p class="poi-intro">{{ detail.intro || '暂无景点介绍' }}</p>
     <dl>
  <div>
    <dt>详细地址</dt>
    <dd>{{ detail.address || '暂无地址' }}</dd>
  </div>
  <div>
    <dt>建议游览时长</dt>
    <dd>
      {{ detail.suggestedDuration != null
        ? detail.suggestedDuration + ' 分钟'
        : '暂未提供' }}
    </dd>
  </div>
  <div>
    <dt>游览建议</dt>
    <dd>{{ getVisitAdvice(detail.category) }}</dd>
  </div>
</dl>
    </article>
    <template v-else>
      <div class="poi-heading"><h2>{{ savedPage ? '已收藏的地点' : '景点列表' }}</h2><span>{{ cards.length }} 个地点</span></div>
      <div v-if="!cards.length" class="poi-state"><Compass /><h3>{{ savedPage ? '还没有收藏的景点' : '没有找到符合条件的景点' }}</h3>
        <p v-if="savedPage">在「景点发现」点一下景点旁的书签，就能在这里找到它。</p>
        <RouterLink v-if="savedPage" :to="{ name: 'pois' }">去发现景点 →</RouterLink><button v-else @click="reset">清除筛选</button></div>
      <div v-else class="poi-grid">
        <article v-for="item in cards" :key="item.poiId" class="poi-card">
          <div class="poi-heading"><span class="poi-tag">{{ item.category || '景点' }}</span>
            <button class="poi-save" :aria-label="(savedIds.has(item.poiId) ? '取消收藏' : '收藏') + item.name" :aria-pressed="savedIds.has(item.poiId)" :disabled="pending.has(item.poiId)" @click="toggle(item)"><CollectionTag /></button></div>
          <h3><RouterLink :to="detailLink(item)">{{ item.name }}</RouterLink></h3>
          <p>{{ item.intro || item.address || '暂无景点介绍' }}</p>
          <footer><span><Location />{{ item.city || '城市待补充' }}</span><span v-if="item.suggestedDuration != null"><Timer />{{ item.suggestedDuration }} 分钟</span></footer>
        </article>
      </div>
    </template>
  </div>
</template>
