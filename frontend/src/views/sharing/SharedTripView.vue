<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { isAxiosError } from 'axios'
import { sharing, type SharedTrip } from '../../api/sharing'

const route = useRoute()
const trip = ref<SharedTrip>()
const message = ref('')
const retry = ref(0)
const failed = ref(false)
watch([() => route.params.token, retry], async ([token], _, cleanup) => {
  let current = true
  cleanup(() => { current = false })
  trip.value = undefined
  failed.value = false
  message.value = '正在验证分享链接…'
  try {
    const valid = await sharing.validate(String(token))
    if (!current) return
    if (!valid.valid) { message.value = valid.message || '链接已失效，请联系分享者获取新链接。'; return }
    const data = await sharing.view(String(token))
    if (current) trip.value = data
  } catch (cause) {
    if (!current) return
    const status = isAxiosError(cause) ? cause.response?.status : undefined
    failed.value = ![403,404,410].includes(status ?? 0)
    message.value = failed.value ? '暂时无法读取分享行程。' : '链接不可用，请联系分享者获取新链接。'
  }
}, { immediate: true })
const days = computed(() => {
  const grouped = new Map<string, SharedTrip['itinerary']>()
  for (const item of [...(trip.value?.itinerary || [])].sort((a,b) =>
    a.activityDate.localeCompare(b.activityDate) || a.startTime.localeCompare(b.startTime))) {
    if (!grouped.has(item.activityDate)) grouped.set(item.activityDate, [])
    grouped.get(item.activityDate)!.push(item)
  }
  return [...grouped]
})
function printTrip() { window.print() }
</script>
<template>
  <main class="shared-page">
    <header><span>旅途同行 · 公开行程</span><h1>{{ trip?.tripName || '旅行分享' }}</h1>
      <p v-if="trip">{{ trip.startDate }} 至 {{ trip.endDate }} · 只读</p>
    </header>
    <section v-if="!trip" role="status"><p>{{ message }}</p><button v-if="failed" @click="retry++">重新加载</button></section>
    <template v-else>
      <button class="print" @click="printTrip">打印行程</button>
      <section v-for="[date, activities] in days" :key="date"><h2>{{ date }}</h2>
        <ol><li v-for="item in activities" :key="item.itemId">
          <time>{{ item.startTime }} – {{ item.endTime }}</time><div><strong>{{ item.name }}</strong>
          <p v-if="item.locationName || item.locationAddress">{{ [item.locationName,item.locationAddress].filter(Boolean).join(' · ') }}</p></div>
        </li></ol>
      </section>
      <section v-if="!days.length">本次旅行暂无公开活动。</section>
    </template>
  </main>
</template>
<style scoped>
.shared-page { max-width: 880px; margin: auto; padding: clamp(16px,4vw,44px); color: #253e38; overflow-wrap: anywhere; }
header { padding: clamp(24px,5vw,52px); color: white; border-radius: 16px; background: linear-gradient(100deg,#193e38ed,#254b4655),url('../../assets/favorites-lake.jpg') center/cover; }
h1 { margin: 18px 0 10px; font: bold clamp(30px,5vw,46px) Georgia,SimSun,serif; }
section { padding: 22px 0; border-bottom: 1px solid #cddbd2; }
h2 { margin: 0; font-size: 20px; }
ol { list-style: none; padding: 0; }
li { display: flex; gap: 18px; padding: 12px 0; align-items: baseline; }
time { flex-shrink: 0; color: #386a5d; font-variant-numeric: tabular-nums; }
li p { margin: 5px 0; }
button { padding: 8px 15px; background: white; color: #316452; border: 1px solid #a4bcae; border-radius: 6px; cursor: pointer; }
.print { margin-top: 16px; }
@media print { header { color: black; background: white; padding: 0; } button { display:none; } li { break-inside: avoid; } }
</style>
