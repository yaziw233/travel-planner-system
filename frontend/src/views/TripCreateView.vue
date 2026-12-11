


<script setup lang="ts">
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createTrip } from '../utils/tripStorage'

const router = useRouter()

const form = reactive({
  name: '',
  destination: '',
  startDate: '',
  endDate: '',
  people: 1,
  description: ''
})

function handleSubmit() {
  if (!form.name.trim()) {
    ElMessage.warning('请输入旅行名称')
    return
  }

  if (!form.destination.trim()) {
    ElMessage.warning('请输入旅行目的地')
    return
  }

  if (form.startDate && form.endDate &&
      form.startDate > form.endDate) {
    ElMessage.warning('结束日期不能早于开始日期')
    return
  }

  const trip = createTrip({
    ...form
  })

  ElMessage.success('旅行创建成功！')

  // 创建成功后进入旅行详情
  router.push(`/trips/${trip.id}`)
}
</script>

<template>
  <div class="create-page">

    <div class="page-heading">
      <div>
        <h1>创建旅行</h1>
        <p>填写旅行基本信息，开始规划你的旅程</p>
      </div>
    </div>

    <el-card shadow="never">

      <el-form :model="form" label-position="top">

        <el-form-item label="旅行名称" required>
          <el-input
            v-model="form.name"
            placeholder="例如：北京五日游"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="旅行目的地" required>
          <el-input
            v-model="form.destination"
            placeholder="例如：北京、上海、成都"
          />
        </el-form-item>

        <div class="date-row">

          <el-form-item label="开始日期">
            <el-date-picker
              v-model="form.startDate"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="选择开始日期"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="结束日期">
            <el-date-picker
              v-model="form.endDate"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="选择结束日期"
              style="width: 100%"
            />
          </el-form-item>

        </div>

        <el-form-item label="旅行人数">
          <el-input-number
            v-model="form.people"
            :min="1"
            :max="99"
          />
        </el-form-item>

        <el-form-item label="旅行说明">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            maxlength="300"
            show-word-limit
            placeholder="简单介绍一下这次旅行..."
          />
        </el-form-item>

        <div class="actions">

          <el-button @click="router.push('/trips')">
            取消
          </el-button>

          <el-button
            type="primary"
            @click="handleSubmit"
          >
            创建旅行
          </el-button>

        </div>

      </el-form>

    </el-card>

  </div>
</template>

<style scoped>
.page-heading {
  margin-bottom: 25px;
}

.page-heading h1 {
  font-size: 24px;
  margin: 0 0 10px;
}

.page-heading p {
  color: #909399;
  font-size: 14px;
}

.date-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 25px;
}
</style>
