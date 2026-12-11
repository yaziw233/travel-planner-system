<script setup lang="ts">
import { computed, onMounted, onBeforeUnmount, ref, watch } from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import type { Activity } from '../../api/itinerary'

const props = defineProps<{ activities: Activity[]; date: string }>()
const canvas = ref<HTMLElement>()
const selected = ref<number>()
const tileError = ref(false)
let map: L.Map | undefined
let overlay: L.LayerGroup | undefined
let tiles: L.TileLayer | undefined
let observer: ResizeObserver | undefined
const markers = new Map<number, L.Marker>()
const stops = computed(() => props.activities.map((item, index) => {
  const { latitude, longitude } = item
  const point: L.LatLngTuple | null = latitude != null && longitude != null &&
    Number.isFinite(latitude) && Number.isFinite(longitude) && Math.abs(latitude) <= 90 && Math.abs(longitude) <= 180
    ? [latitude, longitude] : null
  return { item, number: index + 1, point }
}))
const count = computed(() => stops.value.filter(stop => stop.point).length)
function fitDay() {
  const points = [...markers.values()].map(marker => marker.getLatLng())
  if (points.length) map?.fitBounds(L.latLngBounds(points), { padding: [36, 36], maxZoom: 15 })
}
watch(selected, (id, previous) => {
  if (previous != null) markers.get(previous)?.getElement()?.classList.remove('focused-pin')
  if (id != null) markers.get(id)?.getElement()?.classList.add('focused-pin')
})
function draw() {
  if (!map || !overlay) return
  overlay.clearLayers()
  markers.clear()
  selected.value = undefined
  const points: L.LatLngTuple[] = []
  for (const { item, number, point } of stops.value) {
    if (!point) continue
    points.push(point)
    const icon = L.divIcon({ className: 'day-map-pin', html: String(number), iconSize: [30, 30], iconAnchor: [15, 15] })
    const label = document.createElement('span')
    label.textContent = item.name
    const marker = L.marker(point, { icon, title: item.name, alt: item.name }).addTo(overlay).bindPopup(label)
    marker.on('click', () => { selected.value = item.itemId })
    markers.set(item.itemId, marker)
  }
  if (points.length > 1) {
    L.polyline(points, { color: '#fff', weight: 6, opacity: .85 }).addTo(overlay)
    L.polyline(points, { color: '#17675e', weight: 3, dashArray: '7 7' }).addTo(overlay)
  }
  fitDay()
}
function focusStop(id: number) {
  const marker = markers.get(id)
  if (map && marker) {
    selected.value = id
    map.panTo(marker.getLatLng())
    marker.openPopup()
  }
}
onMounted(() => {
  if (!canvas.value) return
  map = L.map(canvas.value, { scrollWheelZoom: false }).setView([35, 105], 4)
  tiles = L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 19, attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>',
  }).addTo(map)
  tiles.on('tileerror', () => { tileError.value = true })
  overlay = L.layerGroup().addTo(map)
  observer = new ResizeObserver(() => map?.invalidateSize())
  observer.observe(canvas.value)
  draw()
})
watch(stops, draw)
onBeforeUnmount(() => { observer?.disconnect(); map?.remove() })
</script>
<template>
  <section class="atlas">
    <header><div><small>{{ date }}</small><h2>每日地点分布</h2></div><span>已定位 {{ count }} / {{ stops.length }}</span></header>
    <div class="atlas-body">
      <div class="atlas-stage">
        <div ref="canvas" class="atlas-map" aria-label="当日活动地点地图"></div>
        <button v-if="count" class="fit-day" @click="fitDay">查看全程</button>
        <p v-if="!count" class="atlas-note">当天暂无可定位的活动</p>
      </div>
      <div class="atlas-list"><h3>当日停靠点</h3>
        <p v-if="!stops.length">当天还没有活动。</p>
        <button v-for="stop in stops" :key="stop.item.itemId" :disabled="!stop.point" :aria-pressed="selected === stop.item.itemId" @click="focusStop(stop.item.itemId)">
          <b>{{ stop.number }}</b><span><time>{{ stop.item.startTime }} – {{ stop.item.endTime }}</time><strong>{{ stop.item.name }}</strong><small>{{ stop.item.locationName || '地点待定' }}</small>
          <small v-if="!stop.point">暂无坐标</small></span>
        </button>
      </div>
    </div>
    <footer v-if="tileError" role="status">部分底图加载失败。<button @click="tileError = false; tiles?.redraw()">重试底图</button></footer>
    <footer v-if="count > 1">虚线按活动时间连接已定位地点，仅表示游览顺序。</footer>
  </section>
</template>
<style scoped>
.atlas { color: #193e52; background: #f4f8fb; border: 1px solid #b9cfd7; border-radius: 14px; overflow: hidden; margin-top: 16px; }
header { background: #fffef9; color: #173f40; display: flex; align-items: center; justify-content: space-between; gap: 12px; padding: 18px 22px; border-bottom: 1px solid #d5dfd7; }
header small,.atlas-list time { font: 600 12px/1.5 Consolas,monospace; letter-spacing: .035em; color: #456c66; }
header span { border-radius: 20px; padding: 6px 11px; background: #e7f1e9; white-space: nowrap; color: #225e51; }
header h2 { margin: 5px 0 0; font-size: 23px; }
header span,footer { font-size: 13px; }
.atlas-body { display: grid; grid-template-columns: minmax(0, 1fr) minmax(175px, 29%); }
.atlas-stage { position: relative; min-width: 0; }
.atlas-map { height: clamp(320px, 52vh, 560px); z-index: 0; background: #dae7ec; }
.atlas-note { position: absolute; top: 45%; left: 50%; transform: translate(-50%,-50%); background: #fff; border-radius: 6px; padding: 12px; text-align: center; pointer-events: none; }
.atlas-list { padding: 18px; max-height: 52vh; overflow: auto; background: #fffef9; }
.atlas-list h3 { margin: 3px 0 12px; font-size: 16px; }
.atlas-list button { display: flex; text-align: left; align-items: start; gap: 10px; width: 100%; padding: 12px 9px; margin-bottom: 7px; background: white; border: 1px solid #d8e2da; border-radius: 10px; cursor: pointer; color: inherit; }
.atlas-list button:hover:not(:disabled) { border-color: #64968a; }
.atlas-list button[aria-pressed=true] { background: #e4f2ea; border-color: #298171; }
.atlas-list time { display: block; margin-bottom: 3px; }
.fit-day { position: absolute; bottom: 27px; left: 12px; border: 1px solid #bfd2c8; background: #fffefa; color: #174f45; padding: 9px 14px; border-radius: 20px; cursor: pointer; box-shadow: 0 3px 9px #203d311f; }
.atlas button:focus-visible { outline: 3px solid #b76321; outline-offset: 2px; }
.atlas-list button:disabled { color: #59676f; cursor: default; }
.atlas-list small { display: block; margin-top: 4px; }
.atlas-list b,:deep(.day-map-pin) { background: #0a6579; color: #fff; border-radius: 50%; text-align: center; }
.atlas-list b { min-width: 23px; line-height: 23px; }
:deep(.day-map-pin) { border: 2px solid white; font: bold 14px/26px Arial; box-shadow: 0 2px 6px #2346; }
:deep(.day-map-pin.focused-pin) { background: #a44b26; box-shadow: 0 0 0 5px #efbb7aa6; }
footer { padding: 10px 16px; }
@media(max-width: 850px) { .atlas-body { grid-template-columns: 1fr; } }
</style>
