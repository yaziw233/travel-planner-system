<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { account, expired } from '../../api/account'
import { listScheduleTrips, type ScheduleTrip } from '../../api/itinerary'
import TripSharePanel from './TripSharePanel.vue'

const trips = ref<ScheduleTrip[]>([])
const userId = ref<number>()
const selected = ref<number>()
const trip = computed(() => trips.value.find(t => t.tripId === selected.value))
const busy = ref(true)
const error = ref('')
const needsLogin = ref(false)
async function load() {
  busy.value = true
  error.value = ''
  needsLogin.value = false
  try {
    const [user, list] = await Promise.all([account.current(), listScheduleTrips()])
    userId.value = user.userId
    trips.value = list.filter(t => t.creatorId === user.userId)
    selected.value = trips.value[0]?.tripId
  } catch (cause) {
    needsLogin.value = expired(cause)
    error.value = needsLogin.value ? '请登录后分享你的旅行。' : '旅行列表加载失败，请稍后重试。'
  } finally { busy.value = false }
}
onMounted(load)
</script>
<template>
  <p v-if="busy" role="status">正在读取可分享的旅行…</p>
  <div v-else-if="error" role="alert"><p>{{ error }}</p>
    <RouterLink v-if="needsLogin" to="/login">去登录</RouterLink><el-button v-else @click="load">重新加载</el-button>
  </div>
  <template v-else-if="trips.length">
    <label>我创建的旅行<select v-model="selected"><option v-for="t in trips" :key="t.tripId" :value="t.tripId">{{ t.name }} · {{ t.destination }}</option></select></label>
    <TripSharePanel v-if="trip && userId" :key="trip.tripId" :trip-id="String(trip.tripId)" :creator-id="userId" :verified-user-id="userId" />
  </template>
  <p v-else>当前账号没有可分享的旅行。只有已保存到账号、且由你创建的旅行可以生成分享链接。</p>
</template>
<style scoped>
label { display: grid; gap: 8px; color: #31584b; font-weight: 600; }
select { width: 100%; padding: 11px; border: 1px solid #b9cdc0; border-radius: 8px; background: white; color: #244538; font: inherit; }
</style>
