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
    L.polyline(points, { color: '#438cf5',weight: 3,dashArray: '7 7'}).addTo(overlay)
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
.atlas {
  color: #293f5e;
  background: #f4f7fb;
  border: 1px solid #e7edf5;
  border-radius: 16px;
  overflow: hidden;
  margin-top: 18px;
  box-shadow: 0 5px 18px rgba(41, 63, 94, .04);
}

.atlas header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 20px 24px;
  color: #293f5e;
  background: #fff;
  border-bottom: 1px solid #e7edf5;
}

.atlas header small,
.atlas-list time {
  color: #8295af;
  font-size: 12px;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}

.atlas header h2 {
  margin: 6px 0 0;
  color: #293f5e;
  font-size: 21px;
  font-weight: 700;
}

.atlas header span {
  padding: 7px 12px;
  color: #438cf5;
  background: #edf4ff;
  border-radius: 20px;
  font-size: 12px;
  white-space: nowrap;
}

.atlas-body {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(190px, 29%);
}

.atlas-stage {
  position: relative;
  min-width: 0;
}

.atlas-map {
  height: clamp(320px, 52vh, 560px);
  z-index: 0;
  background: #eaf1f8;
}

.atlas-note {
  position: absolute;
  top: 45%;
  left: 50%;
  transform: translate(-50%, -50%);
  padding: 13px 18px;
  color: #71849e;
  background: white;
  border: 1px solid #e7edf5;
  border-radius: 10px;
  text-align: center;
  pointer-events: none;
}

.atlas-list {
  max-height: 52vh;
  overflow: auto;
  padding: 20px;
  background: white;
  border-left: 1px solid #e7edf5;
}

.atlas-list h3 {
  margin: 3px 0 14px;
  color: #293f5e;
  font-size: 16px;
  font-weight: 700;
}

.atlas-list button {
  display: flex;
  align-items: flex-start;
  gap: 11px;
  width: 100%;
  margin-bottom: 9px;
  padding: 13px 10px;
  color: #526984;
  background: white;
  border: 1px solid #e7edf5;
  border-radius: 11px;
  text-align: left;
  cursor: pointer;
  transition: all .2s;
}

.atlas-list button:hover:not(:disabled) {
  background: #f5f8fd;
  border-color: #b8d5fa;
}

.atlas-list button[aria-pressed=true] {
  background: #edf4ff;
  border-color: #438cf5;
  color: #2869bd;
}

.atlas-list button:disabled {
  color: #9aa9ba;
  cursor: default;
}

/* 普通停靠点：保留自然探索绿 */
.atlas-list b,
:deep(.day-map-pin) {
  color: white;
  background: #287966;
  border-radius: 50%;
  text-align: center;
}

/* 当前选中地点：品牌深蓝 */
.atlas-list button[aria-pressed="true"] b {
  background: #2869bd;
}

:deep(.day-map-pin.focused-pin) {
  background: #2869bd;
  box-shadow: 0 0 0 5px rgba(67, 140, 245, .25);
}

.atlas-list b {
  min-width: 24px;
  line-height: 24px;
}

.atlas-list time {
  display: block;
  margin-bottom: 4px;
}

.atlas-list strong {
  display: block;
  color: #293f5e;
  font-size: 14px;
}

.atlas-list small {
  display: block;
  margin-top: 5px;
  color: #91a2b9;
  font-size: 11px;
}

:deep(.day-map-pin) {
  border: 2px solid white;
  font: bold 14px/26px Arial, sans-serif;
  box-shadow: 0 2px 8px rgba(41, 63, 94, .25);
}

:deep(.day-map-pin.focused-pin) {
  background: #2869bd;
  box-shadow: 0 0 0 5px rgba(67, 140, 245, .25);
}

.fit-day {
  position: absolute;
  bottom: 25px;
  left: 15px;
  z-index: 500;
  padding: 10px 16px;
  color: white;
  background: #438cf5;
  border: 0;
  border-radius: 9px;
  cursor: pointer;
  box-shadow: 0 3px 10px rgba(41, 63, 94, .15);
}

.fit-day:hover {
  background: #3278d5;
}

.atlas button:focus-visible {
  outline: 3px solid #9ac5ff;
  outline-offset: 3px;
}

.atlas footer {
  padding: 11px 17px;
  color: #8295af;
  background: white;
  border-top: 1px solid #e7edf5;
  font-size: 12px;
}

@media(max-width: 850px) {
  .atlas-body {
    grid-template-columns: 1fr;
  }

  .atlas-list {
    max-height: none;
    border-left: 0;
    border-top: 1px solid #e7edf5;
  }
}
</style>