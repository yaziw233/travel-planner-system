<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import sanya from '../../assets/account/sanya.jpg'
import guilin from '../../assets/account/guilin.jpg'
import tokyo from '../../assets/account/tokyo.jpg'
import switzerland from '../../assets/account/switzerland.jpg'

const slides = [
  { name: '三亚', region: '中国 · 海南', image: sanya },
  { name: '桂林', region: '中国 · 广西', image: guilin },
  { name: '东京', region: '日本 · 东京都', image: tokyo },
  { name: '瑞士', region: '欧洲 · 瑞士', image: switzerland },
]
const active = ref(0)
let timer: ReturnType<typeof setInterval> | undefined
function select(index: number) {
  active.value = index
  clearInterval(timer)
  if (!window.matchMedia?.('(prefers-reduced-motion: reduce)').matches) {
    timer = setInterval(() => { active.value = (active.value + 1) % slides.length }, 5000)
  }
}
onMounted(() => select(0))
onUnmounted(() => clearInterval(timer))
</script>

<template>
  <aside class="account-cover" aria-label="目的地轮播">
    <img v-for="(slide, i) in slides" :key="slide.name" :src="slide.image" alt=""
      class="cover-photo" :class="{ selected: i === active }" />
    <RouterLink class="account-brand" to="/">旅途同行</RouterLink>
    <div>
      <span>目的地手记</span>
      <template v-for="(slide, i) in slides" :key="slide.name">
        <template v-if="active === i"><h2>{{ slide.name }}</h2><p>{{ slide.region }}</p></template>
      </template>
      <div class="cover-controls">
        <button v-for="(slide, i) in slides" :key="slide.name" type="button"
          :aria-label="'展示' + slide.name" :aria-pressed="active === i" @click="select(i)" />
      </div>
    </div>
  </aside>
</template>
