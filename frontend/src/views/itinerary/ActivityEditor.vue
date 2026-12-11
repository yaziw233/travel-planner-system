<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { isAxiosError } from 'axios'
import { pois, type Poi } from '../../api/pois'
import { saveActivity, type Activity, type ActivityInput } from '../../api/itinerary'

const props = defineProps<{ tripId: string; date: string; dates: string[]; item?: Activity }>()
const emit = defineEmits<{ cancel: []; saved: [date: string]; reload: []; unauthorized: [] }>()
const item = props.item
const form = reactive<ActivityInput>({
  name: item?.name ?? '', activityDate: item?.activityDate ?? props.date,
  startTime: item?.startTime ?? '', endTime: item?.endTime ?? '',
  activityType: item?.activityType ?? '', poiId: item?.poiId ?? null,
  locationName: item?.locationName ?? '', locationAddress: item?.locationAddress ?? '', notes: item?.notes ?? '',
})
const options = ref<Poi[]>([])
const placeError = ref(false)
const busy = ref(false)
const error = ref('')
const stale = ref(false)
async function fetchPlaces() {
  placeError.value = false
  try { options.value = await pois.search({ keyword: '', category: '', city: '' }) }
  catch { placeError.value = true }
}
onMounted(fetchPlaces)
function usePlace() {
  const place = options.value.find(p => p.poiId === form.poiId)
  form.locationName = place?.name ?? ''
  form.locationAddress = place?.address ?? ''
}
async function submit() {
  if (busy.value || stale.value) return
  error.value = ''
  if (!form.name.trim()) { error.value = '请填写活动名称。'; return }
  if (form.endTime <= form.startTime) { error.value = '结束时间必须晚于开始时间。'; return }
  busy.value = true
  try {
    await saveActivity(props.tripId, { ...form, name: form.name.trim() }, item)
    emit('saved', form.activityDate)
  } catch (cause) {
    const response = isAxiosError(cause) ? cause.response : undefined
    if (response?.status === 401) emit('unauthorized')
    else {
      error.value = response?.data?.message || (response?.status === 403 ? '你没有编辑此行程的权限。' : '保存失败，请检查连接后重试。')
      stale.value = response?.status === 404 || (response?.status === 409 && error.value.includes('刷新'))
    }
  } finally { busy.value = false }
}
</script>

<template>
  <form class="activity-editor" @submit.prevent="submit">
    <h2>{{ item ? '编辑活动' : '添加活动' }}</h2>
    <fieldset :disabled="busy">
      <label class="wide">活动名称<input v-model="form.name" required maxlength="100" placeholder="例如：北海公园散步" /></label>
      <label>活动日期<select v-model="form.activityDate"><option v-for="d in dates" :key="d">{{ d }}</option></select></label>
      <label>活动类型<input v-model="form.activityType" maxlength="30" list="activity-types" placeholder="选择或输入" /></label>
      <datalist id="activity-types"><option v-for="t in ['游览','交通','用餐','住宿','休息']" :key="t">{{ t }}</option></datalist>
      <label>开始时间<input v-model="form.startTime" type="time" required /></label>
      <label>结束时间<input v-model="form.endTime" type="time" required /></label>
      <label class="wide">关联景点<select v-model="form.poiId" @change="usePlace"><option :value="null">不关联景点</option>
        <option v-if="item?.poiId && !options.some(p => p.poiId === item?.poiId)" :value="item.poiId">{{ item.locationName || '原关联景点' }}</option>
        <option v-for="p in options" :key="p.poiId" :value="p.poiId">{{ p.city }} · {{ p.name }}</option></select></label>
      <div v-if="placeError" class="wide" role="status">景点列表加载失败。<button type="button" @click="fetchPlaces">重试</button></div>
      <label>地点名称<input v-model="form.locationName" maxlength="150" /></label>
      <label>地址<input v-model="form.locationAddress" maxlength="255" /></label>
      <label class="wide">备注<textarea v-model="form.notes" maxlength="500" rows="3" /></label>
      <p v-if="error" class="wide issue" role="alert">{{ error }}</p>
      <div class="wide controls"><button type="button" @click="emit('cancel')">取消</button>
        <button v-if="stale" type="button" @click="emit('reload')">重新读取活动</button>
        <button v-else class="save">{{ busy ? '保存中…' : '保存活动' }}</button></div>
    </fieldset>
  </form>
</template>
<style scoped>
.activity-editor { padding: clamp(14px,3vw,26px); background: #f6f2ec; border-top: 4px solid #af623d; border-radius: 8px; margin-top: 18px; }
h2 { margin: 0 0 18px; font-size: 22px; }
fieldset { display: grid; grid-template-columns: repeat(2,minmax(0,1fr)); gap: 14px; border: 0; padding: 0; margin: 0; }
label { display: grid; gap: 6px; font-size: 14px; color: #52483f; }
input,select,textarea { width: 100%; padding: 10px; font: inherit; border: 1px solid #c7bdae; background: #fff; border-radius: 6px; }
.wide { grid-column: 1/-1; }
.controls { display: flex; gap: 10px; justify-content: end; }
button { padding: 9px 15px; border-radius: 6px; border: 1px solid #cbbeb0; cursor: pointer; background: white; }
.save { background: #823e2f; color: white; }
.issue { color: #922e21; }
@media(max-width: 620px) { fieldset { grid-template-columns: 1fr; } }
</style>
