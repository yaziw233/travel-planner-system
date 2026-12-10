
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTrips, deleteTrip, type Trip } from '../utils/tripStorage'
import { Location } from '@element-plus/icons-vue'

const router = useRouter()

const trips = ref<Trip[]>([])

function loadTrips() {
  trips.value = getTrips()
}

function openTrip(id: string) {
  router.push(`/trips/${id}`)
}

async function handleDelete(id: string) {
  try {
    await ElMessageBox.confirm(
      '确定要删除这个旅行项目吗？',
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    deleteTrip(id)
    loadTrips()

    ElMessage.success('删除成功')
  } catch {
    // 用户取消删除
  }
}

function createNewTrip() {
  router.push('/trips/create')
}

onMounted(loadTrips)
</script>

<template>
  <div class="trips-page">

    <div class="page-heading">
      <div>
        <h1>我的旅行</h1>
        <p>管理你创建和参与的旅行项目</p>
      </div>

      <el-button type="primary" @click="createNewTrip">
        + 创建旅行
      </el-button>
    </div>

    <!-- 有旅行项目 -->
    <div v-if="trips.length > 0" class="trip-grid">

      <el-card
        v-for="trip in trips"
        :key="trip.id"
        shadow="hover"
        class="trip-card"
      >

        <div class="trip-top">
          <el-tag type="primary">旅行项目</el-tag>

          <el-dropdown trigger="click">
            <el-button text>
              更多
            </el-button>

            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item
                  @click="openTrip(trip.id)"
                >
                  查看详情
                </el-dropdown-item>

                <el-dropdown-item
                  divided
                  @click="handleDelete(trip.id)"
                >
                  删除旅行
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>

        <h2>{{ trip.name }}</h2>

        <p class="destination">
          <el-icon><Location /></el-icon>
          {{ trip.destination }}
        </p>

        <el-divider />

        <div class="trip-info">
          <div>
            <span>出行日期</span>
            <p>{{ trip.startDate || '待确定' }}</p>
          </div>

          <div>
            <span>旅行人数</span>
            <p>{{ trip.people }} 人</p>
          </div>
        </div>

        <el-button
          type="primary"
          plain
          class="detail-button"
          @click="openTrip(trip.id)"
        >
          查看旅行详情
        </el-button>

      </el-card>

    </div>

    <!-- 没有旅行项目 -->
    <el-card v-else shadow="never" class="empty-card">

      <el-empty description="暂时还没有旅行项目">

        <el-button
          type="primary"
          @click="createNewTrip"
        >
          创建第一场旅行
        </el-button>

      </el-empty>

    </el-card>

  </div>
</template>

<style scoped>
.page-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 25px;
}

.page-heading h1 {
  font-size: 24px;
  margin: 0 0 10px;
}

.page-heading p {
  color: #909399;
  font-size: 14px;
  margin: 0;
}

.trip-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px;
}

.trip-card {
  border-radius: 10px;
}

.trip-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.trip-card h2 {
  font-size: 20px;
  margin: 20px 0 12px;
}

.destination {
  color: #606266;
  display: flex;
  align-items: center;
  gap: 6px;
}

.trip-info {
  display: flex;
  gap: 60px;
}

.trip-info span {
  color: #909399;
  font-size: 12px;
}

.trip-info p {
  font-size: 14px;
  margin-top: 8px;
}

.detail-button {
  width: 100%;
  margin-top: 20px;
}

.empty-card {
  min-height: 350px;
}
</style>
