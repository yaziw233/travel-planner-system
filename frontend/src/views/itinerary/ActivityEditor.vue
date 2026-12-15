
<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import { InfoFilled } from '@element-plus/icons-vue'
import { isAxiosError } from 'axios'

import request from '../../utils/request'
import { pois, type Poi } from '../../api/pois'
import type { Activity } from '../../api/itinerary'



interface ActivityPayload {
  activityDate: string
  startTime: string
  endTime: string
  name: string
  activityType: string | null
  poiId: number | null
  locationName: string | null
  locationAddress: string | null
  notes: string | null
  version?: number
}

interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

const props = defineProps<{
  tripId: string
  date: string
  dates: string[]
  item?: Activity
}>()

const emit = defineEmits<{
  (event: 'cancel'): void
  (event: 'saved', date: string): void
  (event: 'reload'): void
  (event: 'unauthorized'): void
}>()

const saving = ref(false)
const poiLoading = ref(false)
const poiOptions = ref<Poi[]>([])
const poiSearchError = ref('')

const submitError = ref('')
const submitErrorTitle = ref('')
const conflictDetected = ref(false)

const form = reactive({
  activityDate: '',
  startTime: '09:00',
  endTime: '10:00',
  name: '',
  activityType: '',
  poiId: null as number | null,
  locationName: '',
  locationAddress: '',
  notes: ''
})

function resetForm() {
  submitError.value = ''
  submitErrorTitle.value = ''
  conflictDetected.value = false
  poiSearchError.value = ''
  poiOptions.value = []

  const item = props.item

  Object.assign(form, {
    activityDate: item?.activityDate || props.date,
    startTime: item?.startTime || '09:00',
    endTime: item?.endTime || '10:00',
    name: item?.name || '',
    activityType: item?.activityType || '',
    poiId: item?.poiId ?? null,
    locationName: item?.locationName || '',
    locationAddress: item?.locationAddress || '',
    notes: item?.notes || ''
  })

  if (item?.poiId) {
  poiOptions.value = [{
    poiId: item.poiId,
    name: item.locationName || `已关联景点 #${item.poiId}`,
    city: '',
    category: '',
    address: item.locationAddress,
    latitude: null,
    longitude: null,
    intro: null,
    suggestedDuration: null,
    status: 'ACTIVE'
  }]
}
}

watch(
  [() => props.item, () => props.date],
  resetForm,
  { immediate: true }
)

function clearError() {
  submitError.value = ''
  submitErrorTitle.value = ''
  conflictDetected.value = false
}

async function searchPois(keyword: string) {
  const text = keyword.trim()

  if (!text) return

  poiLoading.value = true
  poiSearchError.value = ''

  try {
    const result = await pois.search({
      keyword: text,
      city: '',
      category: ''
    })

    const current = poiOptions.value.find(
      item => item.poiId === form.poiId
    )

    poiOptions.value = [
      ...(current ? [current] : []),
      ...result.filter(item => item.poiId !== current?.poiId)
    ]
  } catch {
    poiSearchError.value = '景点搜索失败，请稍后重试'
  } finally {
    poiLoading.value = false
  }
}

function handlePoiChange(value: number | null) {
  form.poiId = value ?? null

  if (value == null) return

  const selected = poiOptions.value.find(
    item => item.poiId === value
  )

  if (selected) {
    form.locationName = selected.name
    form.locationAddress = selected.address || ''
  }
}

function validateForm(): boolean {
  clearError()

  if (!form.name.trim()) {
    submitErrorTitle.value = '请填写活动名称'
    submitError.value = '活动名称不能为空。'
    return false
  }

  if (!form.activityDate || !props.dates.includes(form.activityDate)) {
    submitErrorTitle.value = '活动日期不正确'
    submitError.value = '请选择当前旅行项目日期范围内的日期。'
    return false
  }

  if (!form.startTime || !form.endTime) {
    submitErrorTitle.value = '请选择活动时间'
    submitError.value = '请填写完整的开始时间和结束时间。'
    return false
  }

  if (form.endTime <= form.startTime) {
    submitErrorTitle.value = '活动时间不正确'
    submitError.value = '结束时间必须晚于开始时间。'
    return false
  }

  return true
}

async function submit() {
  if (saving.value || !validateForm()) return

  saving.value = true

  try {
    const payload: ActivityPayload = {
      activityDate: form.activityDate,
      startTime: form.startTime,
      endTime: form.endTime,
      name: form.name.trim(),
      activityType: form.activityType.trim() || null,
      poiId: form.poiId,
      locationName: form.locationName.trim() || null,
      locationAddress: form.locationAddress.trim() || null,
      notes: form.notes.trim() || null
    }

    if (props.item) {
      payload.version = props.item.version

      const response = await request.put<ApiResponse<Activity>>(
        `/trips/${props.tripId}/items/${props.item.itemId}`,
        payload
      )

      emit('saved', response.data.data.activityDate)
    } else {
      const response = await request.post<ApiResponse<Activity>>(
        `/trips/${props.tripId}/items`,
        payload
      )

      emit('saved', response.data.data.activityDate)
    }

  } catch (error: unknown) {
    if (!isAxiosError(error)) {
      submitErrorTitle.value = '保存失败'
      submitError.value = '发生未知错误，请稍后重试。'
      return
    }

    const status = error.response?.status

    const data = error.response?.data as {
      message?: string
    } | undefined

    const message = data?.message || '请稍后重试。'

    if (status === 401) {
      emit('unauthorized')
      return
    }

    if (status === 409) {
      conflictDetected.value =
        message.includes('活动时间与以下安排冲突')

      if (conflictDetected.value) {
        submitErrorTitle.value = '检测到行程时间冲突，活动未保存'
        submitError.value =
          `${message}\n请调整活动日期或时间后重新提交。`
      } else {
        submitErrorTitle.value = '保存发生冲突'
        submitError.value = message
      }

      return
    }

    if (status === 400) {
      submitErrorTitle.value = '活动信息不符合要求'
      submitError.value = message
      return
    }

    if (status === 403) {
      submitErrorTitle.value = '没有编辑权限'
      submitError.value = message
      return
    }

    if (status === 404) {
      submitErrorTitle.value = '活动或旅行项目不存在'
      submitError.value = message
      return
    }

    submitErrorTitle.value = '保存失败'
    submitError.value = message
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <el-card shadow="never" class="activity-editor">

    <template #header>
      <div class="editor-heading">
        <div>
          <h3>{{ props.item ? '编辑活动' : '新增活动' }}</h3>
          <p>安排活动日期、游览时间和地点</p>
        </div>

        <el-tag type="info">
          {{ props.item ? '修改模式' : '新增模式' }}
        </el-tag>
      </div>
    </template>

    <el-alert
      v-if="submitError"
      :title="submitErrorTitle"
      :description="submitError"
      :type="conflictDetected ? 'error' : 'warning'"
      :closable="false"
      show-icon
      class="submit-alert"
    />

    <el-form :model="form" label-position="top">

      <el-form-item label="活动名称" required>
        <el-input
          v-model="form.name"
          maxlength="100"
          placeholder="例如：西湖游览"
          @input="clearError"
        />
      </el-form-item>

      <el-row :gutter="16">
        <el-col :xs="24" :sm="12">
          <el-form-item label="活动日期" required>
            <el-select
              v-model="form.activityDate"
              style="width: 100%"
              placeholder="选择活动日期"
              @change="clearError"
            >
              <el-option
                v-for="date in props.dates"
                :key="date"
                :label="date"
                :value="date"
              />
            </el-select>
          </el-form-item>
        </el-col>

        <el-col :xs="24" :sm="12">
          <el-form-item label="活动类型">
            <el-input
              v-model="form.activityType"
              maxlength="50"
              placeholder="例如：景点游览、用餐、休息"
            />
          </el-form-item>
        </el-col>

        <el-col :xs="24" :sm="12">
          <el-form-item label="开始时间" required>
            <el-time-picker
              v-model="form.startTime"
              format="HH:mm"
              value-format="HH:mm"
              placeholder="开始时间"
              style="width: 100%"
              @change="clearError"
            />
          </el-form-item>
        </el-col>

        <el-col :xs="24" :sm="12">
          <el-form-item label="结束时间" required>
            <el-time-picker
              v-model="form.endTime"
              format="HH:mm"
              value-format="HH:mm"
              placeholder="结束时间"
              style="width: 100%"
              @change="clearError"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-alert
        v-if="form.startTime && form.endTime && form.endTime <= form.startTime"
        title="结束时间必须晚于开始时间"
        type="error"
        :closable="false"
        show-icon
        class="time-hint"
      />

      <el-divider content-position="left">
        地点信息
      </el-divider>

      <el-form-item label="关联系统景点">
        <el-select
          v-model="form.poiId"
          filterable
          remote
          clearable
          reserve-keyword
          :remote-method="searchPois"
          :loading="poiLoading"
          placeholder="搜索并选择景点，也可以不选择"
          style="width: 100%"
          @change="handlePoiChange"
        >
          <el-option
            v-for="poi in poiOptions"
            :key="poi.poiId"
            :label="poi.city ? `${poi.name} · ${poi.city}` : poi.name"
            :value="poi.poiId"
          />
        </el-select>

        <p v-if="poiSearchError" class="field-error">
          {{ poiSearchError }}
        </p>
      </el-form-item>

      <el-form-item label="地点名称">
        <el-input
          v-model="form.locationName"
          maxlength="150"
          placeholder="例如：西湖风景区"
        />
      </el-form-item>

      <el-form-item label="详细地址">
        <el-input
          v-model="form.locationAddress"
          maxlength="255"
          placeholder="请输入详细地址，可选"
        />
      </el-form-item>

      <el-form-item label="活动备注">
        <el-input
          v-model="form.notes"
          type="textarea"
          :rows="3"
          maxlength="1000"
          show-word-limit
          placeholder="记录交通安排、注意事项等..."
        />
      </el-form-item>

    </el-form>

    <div class="editor-note">
      <el-icon><InfoFilled /></el-icon>
      同一旅行项目、同一天的活动不能存在时间重叠。
      系统会在保存时检查已有安排，修改活动时也会重新检查。
    </div>

    <div class="editor-actions">
      <el-button
        :disabled="saving"
        @click="emit('cancel')"
      >
        取消
      </el-button>

      <el-button
        type="primary"
        :loading="saving"
        @click="submit"
      >
        {{ saving ? '正在保存...' : '保存活动' }}
      </el-button>
    </div>

  </el-card>
</template>

<style scoped>
.activity-editor {
  margin-top: 18px;
  border-radius: 12px;
  border-color: #e7edf5;
}

.editor-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.editor-heading h3 {
  margin: 0 0 7px;
  font-size: 18px;
  color: #293f5e;
}

.editor-heading p {
  margin: 0;
  color: #91a2b9;
  font-size: 13px;
}

.submit-alert {
  margin-bottom: 20px;
}

.submit-alert :deep(.el-alert__description) {
  white-space: pre-line;
  line-height: 1.8;
}

.editor-form {
  padding-top: 6px;
}

.time-hint {
  margin: -8px 0 16px;
}

.field-error {
  margin: 5px 0 0;
  color: #f56c6c;
  font-size: 12px;
}

.editor-note {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-top: 8px;
  padding: 12px;
  color: #7388a3;
  background: #f5f8fc;
  border-radius: 8px;
  font-size: 13px;
  line-height: 1.7;
}

.editor-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 22px;
  padding-top: 18px;
  border-top: 1px solid #ebeef5;
}
</style>
