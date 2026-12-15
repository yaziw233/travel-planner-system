
<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  adminPoiApi,
  type AdminPoi,
  type AdminPoiPayload
} from '../../api/admin'

const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)

const poiList = ref<AdminPoi[]>([])

const filters = reactive({
  keyword: '',
  city: '',
  category: '',
  status: ''
})

function emptyForm(): AdminPoiPayload {
  return {
    name: '',
    city: '',
    category: '',
    address: '',
    latitude: null,
    longitude: null,
    intro: '',
    suggestedDuration: 120
  }
}

const form = reactive<AdminPoiPayload>(emptyForm())

function getErrorMessage(error: unknown, fallback: string) {
  const response = error as {
    response?: {
      data?: {
        message?: string
      }
    }
  }

  return response.response?.data?.message || fallback
}

// 加载景点
async function loadPois() {
  loading.value = true

  try {
    poiList.value = await adminPoiApi.list({
      keyword: filters.keyword.trim(),
      city: filters.city.trim(),
      category: filters.category.trim(),
      status: filters.status
    })
  } catch (error) {
    ElMessage.error(getErrorMessage(error, '获取景点列表失败'))
  } finally {
    loading.value = false
  }
}

// 重置筛选
function resetFilters() {
  filters.keyword = ''
  filters.city = ''
  filters.category = ''
  filters.status = ''
  loadPois()
}

// 打开新增窗口
function openCreate() {
  editingId.value = null
  Object.assign(form, emptyForm())
  dialogVisible.value = true
}

// 打开编辑窗口
function openEdit(row: AdminPoi) {
  editingId.value = row.poiId

  Object.assign(form, {
    name: row.name,
    city: row.city,
    category: row.category,
    address: row.address || '',
    latitude: row.latitude,
    longitude: row.longitude,
    intro: row.intro || '',
    suggestedDuration: row.suggestedDuration
  })

  dialogVisible.value = true
}

// 保存景点
async function submitForm() {
  if (!form.name.trim()) {
    ElMessage.warning('请输入景点名称')
    return
  }

  if (!form.city.trim()) {
    ElMessage.warning('请输入所在城市')
    return
  }

  if (!form.category.trim()) {
    ElMessage.warning('请输入景点分类')
    return
  }

  if ((form.latitude === null) !== (form.longitude === null)) {
    ElMessage.warning('经纬度必须同时填写或同时留空')
    return
  }

  const payload: AdminPoiPayload = {
    name: form.name.trim(),
    city: form.city.trim(),
    category: form.category.trim(),
    address: form.address?.trim() || null,
    latitude: form.latitude,
    longitude: form.longitude,
    intro: form.intro?.trim() || null,
    suggestedDuration: form.suggestedDuration
  }

  saving.value = true

  try {
    if (editingId.value === null) {
      await adminPoiApi.create(payload)
      ElMessage.success('景点新增成功')
    } else {
      await adminPoiApi.update(editingId.value, payload)
      ElMessage.success('景点修改成功')
    }

    dialogVisible.value = false
    await loadPois()
  } catch (error) {
    ElMessage.error(getErrorMessage(error, '保存失败'))
  } finally {
    saving.value = false
  }
}

// 停用或恢复景点
async function toggleStatus(row: AdminPoi) {
  const nextStatus = row.status === 'ACTIVE'
    ? 'INACTIVE'
    : 'ACTIVE'

  const action = nextStatus === 'ACTIVE' ? '恢复' : '停用'

  try {
    await ElMessageBox.confirm(
      `确定要${action}景点「${row.name}」吗？`,
      '操作确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch {
    return
  }

  try {
    await adminPoiApi.changeStatus(row.poiId, nextStatus)
    ElMessage.success(`${action}成功`)
    await loadPois()
  } catch (error) {
    ElMessage.error(getErrorMessage(error, `${action}失败`))
  }
}

onMounted(loadPois)
</script>

<template>
  <div class="admin-page">
    <div class="page-heading">
      <div>
        <h2>景点管理</h2>
        <p>管理系统中的旅游景点资料和开放状态</p>
      </div>

      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon>
        新增景点
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="filters">
        <el-form-item label="景点名称">
          <el-input
            v-model="filters.keyword"
            placeholder="输入景点名称"
            clearable
            @keyup.enter="loadPois"
          />
        </el-form-item>

        <el-form-item label="城市">
          <el-input
            v-model="filters.city"
            placeholder="输入城市"
            clearable
            @keyup.enter="loadPois"
          />
        </el-form-item>

        <el-form-item label="分类">
          <el-input
            v-model="filters.category"
            placeholder="输入分类"
            clearable
            @keyup.enter="loadPois"
          />
        </el-form-item>

        <el-form-item label="状态">
          <el-select v-model="filters.status" placeholder="全部状态" clearable>
            <el-option label="全部" value="" />
            <el-option label="正常" value="ACTIVE" />
            <el-option label="已停用" value="INACTIVE" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="loadPois">
            查询
          </el-button>
          <el-button @click="resetFilters">
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="table-heading">
          <span>景点列表</span>
          <el-tag type="info">{{ poiList.length }} 条记录</el-tag>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="poiList"
        row-key="poiId"
        stripe
        style="width: 100%"
        empty-text="暂无景点数据"
      >
        <el-table-column prop="poiId" label="ID" width="75" />

        <el-table-column
          prop="name"
          label="景点名称"
          min-width="150"
          show-overflow-tooltip
        />

        <el-table-column
          prop="city"
          label="城市"
          min-width="100"
        />

        <el-table-column
          prop="category"
          label="分类"
          min-width="100"
        />

        <el-table-column
          prop="address"
          label="地址"
          min-width="160"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            {{ row.address || '—' }}
          </template>
        </el-table-column>

        <el-table-column
          prop="suggestedDuration"
          label="建议游玩"
          width="110"
        >
          <template #default="{ row }">
            {{ row.suggestedDuration
              ? `${row.suggestedDuration} 分钟`
              : '—' }}
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'">
              {{ row.status === 'ACTIVE' ? '正常' : '已停用' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>

            <el-button
              link
              :type="row.status === 'ACTIVE' ? 'danger' : 'success'"
              @click="toggleStatus(row)"
            >
              {{ row.status === 'ACTIVE' ? '停用' : '恢复' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId === null ? '新增景点' : '编辑景点'"
      width="680px"
      destroy-on-close
    >
      <el-form :model="form" label-position="top">
        <el-row :gutter="18">
          <el-col :span="12">
            <el-form-item label="景点名称" required>
              <el-input
                v-model="form.name"
                maxlength="150"
                show-word-limit
                placeholder="请输入景点名称"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="所在城市" required>
              <el-input
                v-model="form.city"
                maxlength="100"
                placeholder="请输入城市"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="景点分类" required>
              <el-input
                v-model="form.category"
                maxlength="50"
                placeholder="例如：自然风光、历史文化"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="建议游玩时长（分钟）">
              <el-input-number
                v-model="form.suggestedDuration"
                :min="1"
                :max="1440"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="详细地址">
              <el-input
                v-model="form.address"
                maxlength="255"
                placeholder="请输入景点地址"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="纬度">
              <el-input-number
                v-model="form.latitude"
                :min="-90"
                :max="90"
                :precision="6"
                :step="0.000001"
                style="width: 100%"
                placeholder="纬度"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="经度">
              <el-input-number
                v-model="form.longitude"
                :min="-180"
                :max="180"
                :precision="6"
                :step="0.000001"
                style="width: 100%"
                placeholder="经度"
              />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="景点介绍">
              <el-input
                v-model="form.intro"
                type="textarea"
                :rows="4"
                maxlength="5000"
                show-word-limit
                placeholder="请输入景点介绍"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="saving"
          @click="submitForm"
        >
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.admin-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.page-heading h2 {
  margin: 0 0 8px;
  font-size: 24px;
  color: #303133;
}

.page-heading p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.filter-card,
.table-card {
  border-radius: 12px;
}

.filter-card :deep(.el-form-item) {
  margin-bottom: 10px;
}

.table-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

@media (max-width: 768px) {
  .page-heading {
    align-items: flex-start;
  }

  .page-heading h2 {
    font-size: 20px;
  }

  .filter-card :deep(.el-form--inline .el-form-item) {
    display: flex;
    margin-right: 0;
  }
}
</style>
