
<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getTripById } from '../utils/tripStorage'

const route = useRoute()
const router = useRouter()

const trip = computed(() =>
  getTripById(String(route.params.id))
)
</script>

<template>
  <div class="detail-page">

    <div class="page-heading">

      <div>
        <h1>{{ trip?.name || '旅行详情' }}</h1>
        <p>查看和管理当前旅行项目</p>
      </div>

      <el-button @click="router.push('/trips')">
        返回我的旅行
      </el-button>

    </div>

    <el-card v-if="trip" shadow="never">

      <div class="detail-header">
        <div>
          <el-tag type="success">旅行项目</el-tag>
          <h2>{{ trip.name }}</h2>
          <p>{{ trip.description || '暂无旅行说明' }}</p>
        </div>
      </div>

      <el-divider />

      <el-descriptions
        title="基本信息"
        :column="2"
        border
      >
        <el-descriptions-item label="目的地">
          {{ trip.destination }}
        </el-descriptions-item>

        <el-descriptions-item label="旅行人数">
          {{ trip.people }} 人
        </el-descriptions-item>

        <el-descriptions-item label="开始日期">
          {{ trip.startDate || '待确定' }}
        </el-descriptions-item>

        <el-descriptions-item label="结束日期">
          {{ trip.endDate || '待确定' }}
        </el-descriptions-item>

        <el-descriptions-item label="项目编号">
          {{ trip.id }}
        </el-descriptions-item>
      </el-descriptions>

      <el-divider />

      <h3>旅行功能</h3>

      <div class="function-grid">

        <el-card shadow="hover">
          <h3>每日行程</h3>
          <p>规划每天的旅行活动</p>
          <RouterLink :to="{ name: 'itinerary', params: { id: trip.id } }">查看每日行程 →</RouterLink>
        </el-card>

        <el-card shadow="hover">
          <h3>成员管理</h3>
          <p>邀请朋友一起旅行</p>
          <el-tag>后续开发</el-tag>
        </el-card>

        <el-card shadow="hover">
          <h3>费用管理</h3>
          <p>记录旅行费用和分摊</p>
          <el-tag>后续开发</el-tag>
        </el-card>

        <el-card shadow="hover">
          <h3>旅行分享</h3>
          <p>生成旅行分享内容</p>
          <el-tag>后续开发</el-tag>
        </el-card>

      </div>

    </el-card>

    <el-empty
      v-else
      description="没有找到这个旅行项目"
    />

  </div>
</template>

<style scoped>
.page-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.page-heading h1 {
  font-size: 24px;
  margin: 0 0 10px;
}

.page-heading p {
  color: #909399;
}

.detail-header h2 {
  font-size: 22px;
  margin: 18px 0 10px;
}

.detail-header p {
  color: #909399;
}

.function-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  margin-top: 20px;
}

.function-grid p {
  color: #909399;
  font-size: 13px;
}
</style>

