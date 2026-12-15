

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import BrandLogo from '../components/BrandLogo.vue'
import tokyoCover from '../assets/account/tokyo.jpg'

const router = useRouter()

// ================================
// 一、目的地数据
// ================================

interface Destination {
  name: string
  slug: string
  country: string
  description: string
  image: string
}

const destinations: Destination[] = [
  {
    name: '桂林',
    slug: 'guilin',
    country: '中国 · 广西',
    description: '舟行碧波上，人在画中游',
    image: 'https://images.unsplash.com/photo-1759322451543-68c2217e9046?auto=format&fit=crop&w=900&q=85'
  },
  {
  name: '东京',
  slug: 'tokyo',
  country: '日本 · 东京',
  description: '感受东京传统文化与现代都市的魅力',
  image: tokyoCover
  },
  {
    name: '瑞士',
    slug: 'switzerland',
    country: '欧洲 · 瑞士',
    description: '邂逅雪山与湖泊',
    image: 'https://images.unsplash.com/photo-1531366936337-7c912a4589a7?w=900&q=85'
  },
  {
    name: '三亚',
    slug: 'sanya',
    country: '中国 · 海南',
    description: '享受阳光与蔚蓝海岸',
    image: 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=900&q=85'
  }
]

// ================================
// 二、首页背景轮播
// ================================

const heroSlides = destinations.map(item => ({
  name: item.name,
  region: item.country,
  image: item.image
}))

const currentSlide = ref(0)

let carouselTimer: ReturnType<typeof setInterval> | undefined

// 下一张
function nextSlide() {
  currentSlide.value =
    (currentSlide.value + 1) % heroSlides.length
}

// 上一张
function prevSlide() {
  currentSlide.value =
    (currentSlide.value - 1 + heroSlides.length) %
    heroSlides.length
}

// 切换到指定图片
function selectSlide(index: number) {
  currentSlide.value = index
  startCarousel()
}

// 开始自动轮播
function startCarousel() {
  stopCarousel()

  carouselTimer = setInterval(() => {
    nextSlide()
  }, 5000)
}

// 停止自动轮播
function stopCarousel() {
  if (carouselTimer) {
    clearInterval(carouselTimer)
    carouselTimer = undefined
  }
}

// 页面加载启动轮播
onMounted(() => {
  startCarousel()
})

// 离开页面清理定时器
onUnmounted(() => {
  stopCarousel()
})

// ================================
// 三、页面跳转
// ================================

// 创建旅行
function startPlanning() {
  router.push('/trips/create')
}

// 进入工作台
function enterDashboard() {
  router.push('/dashboard')
}

function goToLogin() {
  router.push('/login')
}

// 打开目的地详情
function openDestination(item: Destination) {
  router.push(`/destinations/${item.slug}`)
}

// 页面滚动
function scrollToSection(id: string) {
  document.getElementById(id)?.scrollIntoView({
    behavior: 'smooth'
  })
}

// 功能介绍数据
const features = [
  {
    icon: 'calendar',
    title: '行程规划',
    description: '安排每日行程，记录旅行中的每一个精彩瞬间。',
    color: 'blue'
  },
  {
    icon: 'users',
    title: '成员协作',
    description: '邀请朋友加入旅行，一起讨论和完善旅行计划。',
    color: 'green'
  },
  {
    icon: 'wallet',
    title: '费用管理',
    description: '记录旅行开支，轻松管理预算与费用分摊。',
    color: 'orange'
  },
  {
    icon: 'share',
    title: '旅行分享',
    description: '保存旅行回忆，与朋友分享精彩的旅行经历。',
    color: 'purple'
  }
]
</script>

<template>
  <div class="home-page">

    <!-- ============================= -->
    <!-- 第一部分：首页主视觉 -->
    <!-- ============================= -->

    <section
      id="home"
      class="hero"
      @mouseenter="stopCarousel"
      @mouseleave="startCarousel"
    >

      <!-- 背景轮播 -->
      <div class="hero-background">

        <div
          v-for="(slide, index) in heroSlides"
          :key="slide.name"
          class="hero-slide"
          :class="{ active: currentSlide === index }"
          :style="{
            backgroundImage: `url(${slide.image})`
          }"
        ></div>

      </div>

      <!-- 背景遮罩 -->
      <div class="hero-overlay"></div>

      <!-- 顶部导航 -->
      <header class="hero-header">

        <div
          class="brand"
          @click="scrollToSection('home')"
        >

          <BrandLogo class="home-brand-logo" />

          <div class="brand-text">
            <strong>旅途同行</strong>
            <small>让每一段旅程更加精彩</small>
          </div>

        </div>

        <nav class="main-nav">

          <a @click="scrollToSection('home')">
            首页
          </a>

          <a @click="scrollToSection('features')">
            功能介绍
          </a>

          <a @click="scrollToSection('destinations')">
            热门目的地
          </a>

        </nav>

        <div class="header-actions">

          <button
            class="login-button"
            @click="goToLogin"
          >
            登录
          </button>

          <button
            class="header-primary-button"
            @click="startPlanning"
          >
            立即体验
          </button>

        </div>

      </header>

      <!-- 首页标题 -->
      <div class="hero-content">

        <div class="hero-tag">
          <span>✧</span>
          探索世界，发现更多精彩
        </div>

        <h1>
          与伙伴一起，
          <br />
          规划精彩的每一段
          <span>旅程</span>
        </h1>

        <p class="hero-description">
          从目的地选择到每日行程安排，
          <br />
          从费用管理到多人协作，让旅行规划变得简单又有趣。
        </p>

        <!-- 主按钮 -->
        <div class="hero-actions">

          <button
            class="start-btn"
            @click="startPlanning"
          >
            开始规划旅行
            <span>›</span>
          </button>

          <button
            class="explore-btn"
            @click="enterDashboard"
          >
            进入工作台
          </button>

        </div>


      </div>

      <!-- 首页目的地卡片 -->
      <div class="destination-showcase">

        <div
          v-for="(item, index) in destinations"
          :key="item.slug"
          class="hero-destination-card"
          :class="`card-position-${index + 1}`"
          :style="{
            backgroundImage: `url(${item.image})`
          }"
          @click="openDestination(item)"
        >

          <div class="destination-card-overlay"></div>

          <div class="hero-card-info">
            <strong>{{ item.name }}</strong>
            <span>{{ item.country }}</span>
          </div>

          <button
            class="destination-arrow"
            aria-label="查看目的地"
            @click.stop="openDestination(item)"
          >
            ›
          </button>

        </div>

      </div>

      <div class="hero-bottom-text">
        发现目的地 · 规划旅程 · 分享美好
      </div>

    </section>

    <!-- ============================= -->
    <!-- 第二部分：功能介绍 -->
    <!-- ============================= -->

    <section
      id="features"
      class="features-section"
    >

      <div class="section-heading">

        <span class="section-eyebrow">
          OUR FEATURES
        </span>

        <h2>让旅行规划变得简单</h2>

        <p>
          一站式旅行管理工具，让每一次出发都更加轻松。
        </p>

      </div>

      <div class="features-grid">

        <div
          v-for="feature in features"
          :key="feature.title"
          class="feature-card"
        >

          <div
            class="feature-icon"
            :class="feature.color"
          >

            <svg
              v-if="feature.icon === 'calendar'"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="1.8"
            >
              <rect x="3" y="5" width="18" height="16" rx="2"/>
              <path d="M7 3v4M17 3v4M3 10h18M7 14h2M12 14h2M7 17h2"/>
            </svg>

            <svg
              v-else-if="feature.icon === 'users'"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="1.8"
            >
              <circle cx="9" cy="8" r="4"/>
              <path d="M2 21v-2a7 7 0 0 1 14 0v2M16 4a4 4 0 0 1 0 8M18 14a5 5 0 0 1 4 5v2"/>
            </svg>

            <svg
              v-else-if="feature.icon === 'wallet'"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="1.8"
            >
              <rect x="3" y="5" width="18" height="16" rx="2"/>
              <path d="M3 9h18M16 15h2M7 5V3h11"/>
            </svg>

            <svg
              v-else
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="1.8"
            >
              <circle cx="18" cy="5" r="3"/>
              <circle cx="6" cy="12" r="3"/>
              <circle cx="18" cy="19" r="3"/>
              <path d="m8.7 10.7 6.6-4.4M8.7 13.3l6.6 4.4"/>
            </svg>

          </div>

          <h3>{{ feature.title }}</h3>

          <p>{{ feature.description }}</p>

        </div>

      </div>

    </section>

    <!-- ============================= -->
    <!-- 第三部分：热门目的地 -->
    <!-- ============================= -->

    <section
      id="destinations"
      class="destinations-section"
    >

      <div class="section-heading">

        <span class="section-eyebrow">
          EXPLORE THE WORLD
        </span>

        <h2>下一站，去哪里？</h2>

        <p>
          精选值得探索的旅行目的地，寻找属于你的风景。
        </p>

      </div>

      <div class="popular-grid">

        <article
          v-for="item in destinations"
          :key="item.slug"
          class="popular-card"
          @click="openDestination(item)"
        >

          <div class="popular-image">

            <img
              :src="item.image"
              :alt="item.name"
              loading="lazy"
            />

            <div class="popular-image-overlay"></div>

            <div class="popular-info">

              <span>{{ item.country }}</span>

              <h3>{{ item.name }}</h3>

              <p>{{ item.description }}</p>

            </div>

            <button
              class="popular-arrow"
              aria-label="查看详情"
              @click.stop="openDestination(item)"
            >
              →
            </button>

          </div>

          <div class="popular-card-bottom">

            <span>探索目的地</span>

            <span>了解更多 →</span>

          </div>

        </article>

      </div>

    </section>

    <!-- ============================= -->
    <!-- 第四部分：底部行动区域 -->
    <!-- ============================= -->

    <section class="bottom-cta">

      <div class="cta-content">

        <span>YOUR NEXT JOURNEY STARTS HERE</span>

        <h2>
          美好的旅行，
          <br />
          从一次计划开始。
        </h2>

        <p>
          邀请伙伴，一起发现世界的美好。
        </p>

        <button
          class="cta-button"
          @click="startPlanning"
        >
          开始我的旅行
          <span>→</span>
        </button>

      </div>

    </section>

    <!-- ============================= -->
    <!-- 第五部分：页脚 -->
    <!-- ============================= -->

    <footer class="home-footer">

      <div class="footer-brand">

        <BrandLogo class="footer-brand-logo" />

        <div>
          <strong>旅途同行</strong>
          <small>让每一段旅程更加精彩</small>
        </div>

      </div>

      <div class="footer-description">
        旅行行程规划与协作管理系统
      </div>

      <div class="footer-copy">
        © 2026 旅途同行 · 版权所有
      </div>

    </footer>

  </div>
</template>

<style scoped>
.home-brand-logo {
  width: 52px;
  height: 52px;
  flex-shrink: 0;
}
.footer-brand-logo {
  width: 52px;
  height: 52px;
  flex-shrink: 0;
  display: block;
}
/* ================================ */
/* 全局基础 */
/* ================================ */

.home-page {
  width: 100%;
  min-height: 100vh;
  color: #26364B;
  background: #FFFFFF;
  overflow-x: hidden;
}

button {
  font-family: inherit;
}

button,
a,
.hero-destination-card,
.popular-card {
  -webkit-tap-highlight-color: transparent;
}

/* ================================ */
/* 首页主视觉 */
/* ================================ */


.hero {
  position: relative;
  isolation: isolate;
  width: 100%;
  min-height: max(900px, 100vh);
  height: auto;
  max-height: none;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
}


/* 背景图片 */

.hero-background {
  position: absolute;
  inset: 0;
  z-index: 0;
}

.hero-slide {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  opacity: 0;
  transform: scale(1.04);
  transition: opacity 1.2s ease-in-out;
}

.hero-slide.active {
  opacity: 1;
}

/* 背景遮罩 */

.hero-overlay {
  position: absolute;
  inset: 0;
  z-index: 1;
  background: linear-gradient(
    180deg,
    rgba(15,35,50,.42) 0%,
    rgba(15,35,50,.48) 50%,
    rgba(15,35,50,.65) 100%
  );
  pointer-events: none;
}

/* ================================ */
/* 顶部导航 */
/* ================================ */

.hero-header {
  position: relative;
  z-index: 5;
  width: calc(100% - 12%);
  max-width: 1400px;
  height: 76px;
  margin-top: 36px;
  padding: 0 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border: 1px solid rgba(255,255,255,.45);
  border-radius: 45px;
  background: rgba(255,255,255,.17);
  backdrop-filter: blur(15px);
  -webkit-backdrop-filter: blur(15px);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
}

.brand-logo {
  width: 46px;
  height: 46px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  color: white;
  font-size: 23px;
  font-weight: 700;
  background: linear-gradient(135deg,#399DF8,#8954ED);
  box-shadow: 0 5px 15px rgba(64,118,242,.25);
}

.brand-text {
  display: flex;
  flex-direction: column;
  gap: 3px;
  color: white;
}

.brand-text strong {
  font-size: 17px;
}

.brand-text small {
  font-size: 10px;
  color: rgba(255,255,255,.85);
}

.main-nav {
  display: flex;
  align-items: center;
  gap: 42px;
}

.main-nav a {
  color: white;
  font-size: 14px;
  cursor: pointer;
  transition: opacity .2s;
}

.main-nav a:hover {
  opacity: .7;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 14px;
}

.login-button,
.header-primary-button {
  height: 40px;
  padding: 0 21px;
  border-radius: 24px;
  font-size: 14px;
  cursor: pointer;
  transition: all .25s;
}

.login-button {
  color: #45566C;
  background: white;
  border: none;
}

.header-primary-button {
  color: white;
  background: #347FF0;
  border: 1px solid #347FF0;
}

.header-primary-button:hover {
  background: #226BDB;
}

/* ================================ */
/* 首页标题内容 */
/* ================================ */

.hero-content {
  translate: 0 -36px;
  position: relative;
  z-index: 3;
  width: 100%;
  max-width: 1000px;
  padding: 78px 20px 0;
  text-align: center;
  color: white;
}

.hero-tag {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  padding: 10px 20px;
  border-radius: 30px;
  border: 1px solid rgba(255,255,255,.55);
  background: rgba(255,255,255,.13);
  backdrop-filter: blur(8px);
  font-size: 14px;
}

.hero-tag span {
  font-size: 19px;
}

.hero-content h1 {
  margin: 22px 0 18px;
  font-size: clamp(38px,4.2vw,64px);
  line-height: 1.35;
  font-weight: 750;
  letter-spacing: 1px;
  text-shadow: 0 3px 15px rgba(0,0,0,.12);
}

.hero-content h1 span {
  color: #9DD3FF;
}

.hero-description {
  margin: 0;
  font-size: 16px;
  line-height: 1.7;
  color: rgba(255,255,255,.95);
}

/* ================================ */
/* 首页主按钮 */
/* ================================ */

.hero-actions {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 24px;
  margin-top: 20px;
}

.hero-actions button {
  height: 54px;
  min-height: 54px;
  padding: 0 32px;
  border-radius: 30px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 9px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all .25s;
}

.start-btn {
  color: white;
  background: #347FF0;
  border: 1px solid #347FF0;
  box-shadow: 0 6px 18px rgba(52,127,240,.25);
}

.start-btn:hover {
  background: #226BDB;
  transform: translateY(-2px);
}

.start-btn span {
  font-size: 23px;
}

.explore-btn {
  color: white;
  background: rgba(255,255,255,.12);
  border: 1px solid rgba(255,255,255,.8);
}

.explore-btn:hover {
  background: rgba(255,255,255,.25);
  transform: translateY(-2px);
}

/* ================================ */
/* 轮播控制 */
/* ================================ */



.carousel-arrow:hover {
  background: rgba(255,255,255,.3);
}




/* ================================ */
/* 主视觉目的地卡片 */
/* ================================ */

.destination-showcase {
  position: relative;
  z-index: 3;
  width: 100%;
  max-width: 1200px;
  margin-top: auto;
  padding: 0 20px 40px;
  display: grid;
  grid-template-columns: repeat(4,minmax(0,1fr));
  align-items: end;
  gap: 18px;
}

.hero-destination-card {
  height: 285px;
  position: relative;
  overflow: hidden;
  border-radius: 20px;
  background-size: cover;
  background-position: center;
  cursor: pointer;
  transition: transform .3s, box-shadow .3s;
  box-shadow: 0 8px 25px rgba(0,0,0,.12);
}

.hero-destination-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 15px 35px rgba(0,0,0,.22);
}

.card-position-1 {
  height: 265px;
}

.card-position-2 {
  height: 300px;
}

.card-position-3 {
  height: 265px;
}

.card-position-4 {
  height: 285px;
}

.destination-card-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    180deg,
    rgba(0,0,0,.25),
    transparent 40%,
    rgba(0,0,0,.55)
  );
}

.hero-card-info {
  position: absolute;
  top: 20px;
  left: 19px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  color: white;
}

.hero-card-info strong {
  font-size: 18px;
}

.hero-card-info span {
  font-size: 12px;
}

.destination-arrow {
  position: absolute;
  top: 19px;
  right: 18px;
  width: 38px;
  height: 38px;
  border-radius: 50%;
  border: 1px solid rgba(255,255,255,.8);
  background: rgba(255,255,255,.12);
  color: white;
  font-size: 25px;
  display: grid;
  place-items: center;
  cursor: pointer;
}

.hero-bottom-text {
  position: relative;
  z-index: 3;
  margin-top: -34px;
  padding-bottom: 15px;
  color: rgba(255,255,255,.85);
  font-size: 12px;
}

/* ================================ */
/* 功能介绍区域 */
/* ================================ */

.features-section {
  padding: 85px 7% 100px;
  background: white;
}

.section-heading {
  text-align: center;
  margin-bottom: 42px;
}

.section-eyebrow {
  color: #438CF5;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 3px;
}

.section-heading h2 {
  margin: 15px 0;
  font-size: 30px;
  color: #263B59;
}

.section-heading p {
  color: #91A0B4;
  font-size: 14px;
}

.features-grid {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(4,minmax(0,1fr));
  gap: 22px;
}

.feature-card {
  min-height: 245px;
  padding: 30px 25px;
  border-radius: 17px;
  background: white;
  border: 1px solid #EDF1F7;
  transition: transform .3s, box-shadow .3s;
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 30px rgba(40,70,110,.07);
}

.feature-icon {
  width: 58px;
  height: 58px;
  border-radius: 17px;
  display: grid;
  place-items: center;
}

.feature-icon svg {
  width: 28px;
  height: 28px;
}

.feature-icon.blue {
  color: #438CF5;
  background: #EAF3FF;
}

.feature-icon.green {
  color: #20B394;
  background: #E8F8F3;
}

.feature-icon.orange {
  color: #F0A13E;
  background: #FFF4E7;
}

.feature-icon.purple {
  color: #9270E9;
  background: #F2EDFF;
}

.feature-card h3 {
  margin: 23px 0 12px;
  font-size: 18px;
  color: #2B3D54;
}

.feature-card p {
  margin: 0;
  color: #94A1B2;
  font-size: 13px;
  line-height: 1.9;
}

/* ================================ */
/* 热门目的地 */
/* ================================ */

.destinations-section {
  padding: 90px 7% 105px;
  background: #F4F8FD;
}

.destinations-section .section-heading {
  margin-bottom: 45px;
}

.popular-grid {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(4,minmax(0,1fr));
  gap: 22px;
}

.popular-card {
  overflow: hidden;
  background: white;
  border-radius: 18px;
  cursor: pointer;
  border: 1px solid #EDF0F5;
  transition: transform .3s, box-shadow .3s;
}

.popular-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 15px 35px rgba(40,70,110,.1);
}

.popular-image {
  position: relative;
  height: 260px;
  overflow: hidden;
}

.popular-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform .5s;
}

.popular-card:hover .popular-image img {
  transform: scale(1.07);
}

.popular-image-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    180deg,
    transparent 35%,
    rgba(12,30,45,.7)
  );
}

.popular-info {
  position: absolute;
  left: 20px;
  right: 15px;
  bottom: 19px;
  color: white;
}

.popular-info > span {
  font-size: 11px;
  opacity: .9;
}

.popular-info h3 {
  font-size: 22px;
  margin: 7px 0;
}

.popular-info p {
  font-size: 12px;
  margin: 0;
  opacity: .9;
}

.popular-arrow {
  position: absolute;
  top: 17px;
  right: 17px;
  width: 37px;
  height: 37px;
  border-radius: 50%;
  border: 1px solid white;
  color: white;
  background: rgba(255,255,255,.13);
  font-size: 18px;
  cursor: pointer;
}

.popular-card-bottom {
  padding: 16px 18px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #8391A5;
}

.popular-card-bottom span:last-child {
  color: #438CF5;
}

/* ================================ */
/* 底部行动区域 */
/* ================================ */

.bottom-cta {
  padding: 85px 20px;
  text-align: center;
  background: linear-gradient(135deg,#EAF3FF,#F3F1FF);
}

.cta-content > span {
  color: #438CF5;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 3px;
}

.cta-content h2 {
  margin: 20px 0;
  color: #263B59;
  font-size: 34px;
  line-height: 1.5;
}

.cta-content p {
  margin-bottom: 27px;
  color: #8493A8;
  font-size: 14px;
}

.cta-button {
  height: 52px;
  padding: 0 30px;
  border: none;
  border-radius: 28px;
  background: #347FF0;
  color: white;
  font-size: 14px;
  cursor: pointer;
  box-shadow: 0 6px 18px rgba(52,127,240,.2);
  transition: transform .2s;
}

.cta-button:hover {
  transform: translateY(-3px);
}

.cta-button span {
  margin-left: 8px;
  font-size: 18px;
}

/* ================================ */
/* 页脚 */
/* ================================ */

.home-footer {
  min-height: 120px;
  padding: 30px 7%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  background: white;
  border-top: 1px solid #EDF0F5;
}

.footer-brand {
  display: flex;
  align-items: center;
  gap: 11px;
}

.footer-logo {
  width: 39px;
  height: 39px;
  display: grid;
  place-items: center;
  color: white;
  font-size: 19px;
  font-weight: bold;
  border-radius: 12px;
  background: linear-gradient(135deg,#399DF8,#8954ED);
}

.footer-brand > div:last-child {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.footer-brand strong {
  color: #26364B;
  font-size: 15px;
}

.footer-brand small {
  color: #9AA5B5;
  font-size: 10px;
}

.footer-description,
.footer-copy {
  color: #9AA5B5;
  font-size: 12px;
}

/* ================================ */
/* 平板适配 */
/* ================================ */

@media(max-width:1000px) {

  .hero-header {
    width: 94%;
    padding: 0 18px;
  }

  .main-nav {
    gap: 20px;
  }

  .destination-showcase {
    gap: 12px;
  }

  .hero-destination-card {
    height: 205px;
  }

  .card-position-2 {
    height: 235px;
  }

  .card-position-4 {
    height: 220px;
  }

  .features-grid,
  .popular-grid {
    grid-template-columns: repeat(2,minmax(0,1fr));
  }

}

/* ================================ */
/* 手机适配 */
/* ================================ */

@media(max-width:650px) {

  .hero {
    min-height: 1050px;
    height: auto;
    max-height: none;
  }

  .hero-header {
    height: 65px;
    margin-top: 15px;
    width: calc(100% - 24px);
    padding: 0 13px;
  }

  .brand-logo {
    width: 37px;
    height: 37px;
    font-size: 19px;
  }

  .brand-text strong {
    font-size: 14px;
  }

  .brand-text small {
    font-size: 9px;
  }

  .main-nav {
    display: none;
  }

  .header-actions {
    gap: 7px;
  }

  .login-button,
  .header-primary-button {
    height: 34px;
    padding: 0 12px;
    font-size: 12px;
  }

  .hero-content {
    translate: 0 -12px;
    padding: 82px 16px 0;
  }


  .hero-tag {
    font-size: 12px;
  }

  .hero-content h1 {
  font-size: 36px;
  margin: 20px 0;
  line-height: 1.35;
}

  .hero-description {
  font-size: 13px;
  line-height: 1.7;
}

  .hero-actions {
  gap: 10px;
  margin-top: 20px;
}

  .hero-actions button {
  height: 50px;
  min-height: 50px;
  padding: 0 27px;
  border-radius: 26px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 9px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all .25s;
}

  .destination-showcase {
    margin-top: 65px;
    padding: 0 20px 40px;
    grid-template-columns: repeat(2,minmax(0,1fr));
    gap: 12px;
  }

  .hero-destination-card,
  .card-position-1,
  .card-position-2,
  .card-position-3,
  .card-position-4 {
    height: 170px;
  }

  .hero-card-info {
    top: 13px;
    left: 13px;
  }

  .hero-card-info strong {
    font-size: 15px;
  }

  .hero-card-info span {
    font-size: 10px;
  }

  .destination-arrow {
    top: 12px;
    right: 12px;
    width: 30px;
    height: 30px;
  }

  .hero-bottom-text {
    margin-top: -20px;
    padding-bottom: 20px;
    font-size: 11px;
  }

  .features-section,
  .destinations-section {
    padding: 65px 18px;
  }

  .section-heading h2 {
    font-size: 25px;
  }

  .section-heading p {
    font-size: 12px;
    line-height: 1.8;
  }

  .features-grid,
  .popular-grid {
    grid-template-columns: 1fr;
    gap: 15px;
  }

  .feature-card {
    min-height: 190px;
  }

  .popular-image {
    height: 230px;
  }

  .cta-content h2 {
    font-size: 27px;
  }

  .home-footer {
    flex-direction: column;
    align-items: flex-start;
    padding: 25px;
  }

}

</style>
