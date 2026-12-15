
<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import tokyoCover from '../assets/account/tokyo.jpg'
import BrandLogo from '../components/BrandLogo.vue'
const route = useRoute()
const router = useRouter()

interface Destination {
  name: string
  region: string
  image: string
  description: string
  season: string
  days: string
  spots: string[]
  tips: string
}

const destinationData: Record<string, Destination> = {
  guilin: {
    name: '桂林',
    region: '中国 · 广西壮族自治区',
    image: 'https://images.unsplash.com/photo-1759322451543-68c2217e9046?auto=format&fit=crop&w=1600&q=85',
    description: '桂林山水甲天下。这里有壮丽的喀斯特山峰、清澈的漓江和充满诗意的田园风光，是感受自然山水之美的理想目的地。',
    season: '4月—10月',
    days: '3—5天',
    spots: ['漓江', '阳朔西街', '象鼻山', '遇龙河'],
    tips: '建议安排一天乘船游览漓江，再前往阳朔体验当地风光。'
  },

  tokyo: {
    name: '东京',
    region: '日本 · 东京',
    image: tokyoCover,
    description: '东京是一座融合传统文化与现代都市魅力的国际大都市。从浅草寺的古老街巷到涩谷繁华的街头，从东京塔到现代化的城市天际线，每个角落都有值得探索的风景。',
    season: '3月—5月、9月—11月',
    days: '3—5天',
    spots: ['浅草寺', '东京塔', '涩谷十字路口', '新宿御苑'],
    tips: '建议提前规划地铁路线，热门景点可以提前预约。春季适合赏樱，秋季适合城市漫步。'
  },

  kyoto: {
    name: '京都',
    region: '日本 · 京都府',
    image: 'https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?w=1600&q=85',
    description: '京都是一座充满历史韵味的城市。古老街巷、传统建筑、寺庙和四季景色，共同构成了独特的日本文化体验。',
    season: '3月—5月、10月—11月',
    days: '3—4天',
    spots: ['清水寺', '伏见稻荷大社', '岚山', '祇园'],
    tips: '建议穿着舒适的鞋子，安排时间慢慢探索京都的传统街区。'
  },
  switzerland: {
    name: '瑞士',
    region: '欧洲 · 瑞士',
    image: 'https://images.unsplash.com/photo-1531366936337-7c912a4589a7?w=1600&q=85',
    description: '瑞士拥有壮观的阿尔卑斯山脉、清澈的湖泊和迷人的山间小镇，是欣赏自然风光和体验户外旅行的好地方。',
    season: '6月—9月、12月—2月',
    days: '5—8天',
    spots: ['少女峰', '因特拉肯', '卢塞恩', '马特洪峰'],
    tips: '建议提前规划火车交通和山区游览路线，并关注当地天气。'
  },
  sanya: {
    name: '三亚',
    region: '中国 · 海南省',
    image: 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=1600&q=85',
    description: '三亚拥有温暖的阳光、细腻的沙滩和清澈的海水，非常适合海滨度假、休闲放松和水上活动。',
    season: '11月—次年4月',
    days: '3—5天',
    spots: ['亚龙湾', '蜈支洲岛', '天涯海角', '南山文化旅游区'],
    tips: '注意做好防晒，出海活动提前了解天气和海况。'
  }
}

const destination = computed(() => {
  return destinationData[String(route.params.slug)] || null
})

function goHome() {
  router.push('/')
}

function createTrip() {
  if (!destination.value) return

  router.push({
    path: '/trips/create',
    query: {
      destination: destination.value.name
    }
  })
}
</script>

<template>
  <div class="destination-page">

    <header class="destination-header">
      <div class="header-brand" @click="goHome">
        <BrandLogo class="destination-brand-logo" />
        <strong>旅途同行</strong>
      </div>

      <nav>
        <a @click="goHome">首页</a>
        <a href="/#features">功能介绍</a>
        <a href="/#destinations">热门目的地</a>
      </nav>

      <el-button type="primary" @click="router.push('/login')">
        登录
      </el-button>
    </header>

    <template v-if="destination">

      <section
        class="destination-hero"
        :style="{ backgroundImage: `url(${destination.image})` }"
      >
        <div class="destination-overlay"></div>

        <div class="destination-hero-content">
          <span>{{ destination.region }}</span>
          <h1>{{ destination.name }}</h1>
          <p>{{ destination.description }}</p>

          <el-button
            type="primary"
            size="large"
            @click="createTrip"
          >
            规划一次{{ destination.name }}之旅 →
          </el-button>
        </div>
      </section>

      <main class="destination-content">

        <div class="section-title">
          <span>DESTINATION GUIDE</span>
          <h2>探索{{ destination.name }}</h2>
          <p>了解目的地，开启属于你的旅行。</p>
        </div>

        <div class="info-grid">

          <el-card shadow="never" class="info-card">
            <div class="info-icon">☀</div>
            <h3>最佳旅行季节</h3>
            <p>{{ destination.season }}</p>
          </el-card>

          <el-card shadow="never" class="info-card">
            <div class="info-icon">◷</div>
            <h3>推荐游玩时间</h3>
            <p>{{ destination.days }}</p>
          </el-card>

        </div>

        <section class="spots-section">
          <h2>值得探索的景点</h2>

          <div class="spots-grid">
            <div
              v-for="(spot, index) in destination.spots"
              :key="spot"
              class="spot-item"
            >
              <span>0{{ index + 1 }}</span>
              <strong>{{ spot }}</strong>
            </div>
          </div>
        </section>

        <section class="tips-section">
          <h2>旅行小贴士</h2>
          <p>{{ destination.tips }}</p>
        </section>

        <section class="bottom-cta">
          <h2>准备好出发了吗？</h2>
          <p>邀请伙伴，一起规划精彩的{{ destination.name }}之旅。</p>

          <el-button type="primary" size="large" @click="createTrip">
            创建旅行计划
          </el-button>
        </section>

      </main>

    </template>

    <div v-else class="not-found">
      <h2>暂时没有找到这个目的地</h2>
      <el-button type="primary" @click="goHome">
        返回首页
      </el-button>
    </div>

    <footer class="destination-footer">
      © 2026 旅途同行 · 旅行行程规划与协作管理系统
    </footer>

  </div>
</template>

<style scoped>
.destination-brand-logo {
  width: 40px;
  height: 40px;
  flex-shrink: 0;
}
.destination-page {
  min-height: 100vh;
  background: #F6F9FD;
  color: #26364B;
}

.destination-header {
  height: 76px;
  padding: 0 7%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: white;
  border-bottom: 1px solid #EDF0F5;
}

.header-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  font-size: 18px;
}

.brand-icon {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg,#379CF7,#8753E9);
  display: grid;
  place-items: center;
  color: white;
  font-weight: bold;
}

.destination-header nav {
  display: flex;
  gap: 30px;
}

.destination-header nav a {
  color: #526174;
  font-size: 14px;
  text-decoration: none;
  cursor: pointer;
}

.destination-hero {
  height: 470px;
  position: relative;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  padding: 0 10%;
}

.destination-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    90deg,
    rgba(15,35,53,.78),
    rgba(15,35,53,.18)
  );
}

.destination-hero-content {
  position: relative;
  z-index: 1;
  max-width: 650px;
  color: white;
}

.destination-hero-content > span {
  font-size: 14px;
  letter-spacing: 2px;
}

.destination-hero-content h1 {
  font-size: 54px;
  margin: 18px 0;
}

.destination-hero-content p {
  line-height: 2;
  font-size: 15px;
  margin-bottom: 28px;
}

.destination-content {
  max-width: 1150px;
  margin: auto;
  padding: 75px 25px;
}

.section-title {
  text-align: center;
  margin-bottom: 38px;
}

.section-title span {
  color: #438CF5;
  font-size: 11px;
  letter-spacing: 3px;
}

.section-title h2 {
  font-size: 29px;
  margin: 13px 0;
}

.section-title p {
  color: #8793A4;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2,1fr);
  gap: 20px;
}

.info-card {
  border-radius: 15px;
  padding: 12px;
}

.info-icon {
  color: #438CF5;
  font-size: 27px;
}

.info-card h3 {
  font-size: 16px;
}

.info-card p {
  color: #438CF5;
}

.spots-section,
.tips-section {
  margin-top: 55px;
}

.spots-section h2,
.tips-section h2 {
  font-size: 22px;
  margin-bottom: 23px;
}

.spots-grid {
  display: grid;
  grid-template-columns: repeat(4,1fr);
  gap: 15px;
}

.spot-item {
  padding: 22px;
  border-radius: 12px;
  background: white;
  border: 1px solid #EDF0F5;
  display: flex;
  flex-direction: column;
  gap: 13px;
}

.spot-item span {
  color: #438CF5;
  font-size: 12px;
}

.tips-section {
  background: #EAF3FF;
  border-radius: 15px;
  padding: 27px;
}

.tips-section p {
  color: #64748B;
  line-height: 1.9;
}

.bottom-cta {
  margin-top: 55px;
  text-align: center;
  background: white;
  padding: 45px 20px;
  border-radius: 18px;
}

.bottom-cta h2 {
  font-size: 25px;
}

.bottom-cta p {
  color: #8793A4;
  margin: 15px 0 25px;
}

.destination-footer {
  padding: 28px;
  text-align: center;
  color: #98A2B3;
  font-size: 12px;
  background: white;
}

.not-found {
  padding: 100px 20px;
  text-align: center;
}

@media(max-width:700px) {
  .destination-header {
    padding: 0 15px;
  }

  .destination-header nav {
    display: none;
  }

  .destination-hero {
    height: 430px;
    padding: 0 25px;
  }

  .destination-hero-content h1 {
    font-size: 40px;
  }

  .info-grid,
  .spots-grid {
    grid-template-columns: repeat(2,1fr);
  }
}
</style>
