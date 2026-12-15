
<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  adminApi,
  type OperationLog,
  type OperationLogQuery
} from '../../api/admin'

const loading = ref(false)
const records = ref<OperationLog[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const filters = reactive({
  keyword: '',
  actionType: '',
  targetType: ''
})

const timeRange = ref<string[]>([])

const detailVisible = ref(false)
const detailLog = ref<OperationLog | null>(null)

async function loadLogs() {
  loading.value = true

  try {
    const params: OperationLogQuery = {
      page: page.value,
      pageSize: pageSize.value,
      keyword: filters.keyword.trim() || undefined,
      actionType: filters.actionType.trim() || undefined,
      targetType: filters.targetType.trim() || undefined,
      startTime: timeRange.value[0] || undefined,
      endTime: timeRange.value[1] || undefined
    }

    const result = await adminApi.getOperationLogs(params)

    records.value = result.records ?? []
    total.value = result.total ?? 0
  } catch (error: unknown) {
    const response = (
      error as {
        response?: {
          data?: { message?: string }
        }
      }
    ).response

    ElMessage.error(
      response?.data?.message || '操作日志加载失败'
    )
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  loadLogs()
}

function resetFilters() {
  filters.keyword = ''
  filters.actionType = ''
  filters.targetType = ''
  timeRange.value = []
  page.value = 1
  loadLogs()
}

function changePageSize() {
  page.value = 1
  loadLogs()
}

function openDetail(row: OperationLog) {
  detailLog.value = row
  detailVisible.value = true
}

function prettyJson(value: string | null) {
  if (!value) return '暂无数据'

  try {
    return JSON.stringify(JSON.parse(value), null, 2)
  } catch {
    return value
  }
}

function formatDate(value: string) {
  return value ? value.replace('T', ' ') : '-'
}

onMounted(() => {
  loadLogs()
})
</script>

<template>
  <div class="admin-logs-page">

    <header class="page-header">
      <div>
        <div class="eyebrow">SYSTEM ADMINISTRATION</div>
        <h1>操作日志</h1>
        <p>查看系统操作记录，追踪操作人和数据变更。</p>
      </div>

      <el-button :loading="loading" @click="loadLogs">
        刷新
      </el-button>
    </header>

    <!-- 搜索筛选 -->
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="filters">

        <el-form-item label="关键词">
          <el-input
            v-model="filters.keyword"
            placeholder="操作人或目标编号"
            clearable
            @keyup.enter="search"
          />
        </el-form-item>

        <el-form-item label="操作类型">
          <el-input
            v-model="filters.actionType"
            placeholder="操作类型"
            clearable
          />
        </el-form-item>

        <el-form-item label="对象类型">
          <el-input
            v-model="filters.targetType"
            placeholder="对象类型"
            clearable
          />
        </el-form-item>

        <el-form-item label="时间范围">
          <el-date-picker
            v-model="timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss"
            clearable
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="search">
            查询
          </el-button>

          <el-button @click="resetFilters">
            重置
          </el-button>
        </el-form-item>

      </el-form>
    </el-card>

    <!-- 日志列表 -->
    <el-card shadow="never" class="table-card">

      <div class="table-heading">
        <div>
          <strong>日志记录</strong>
          <span>按照发生时间倒序排列</span>
        </div>

        <el-tag type="info">共 {{ total }} 条</el-tag>
      </div>

      <el-table
        :data="records"
        v-loading="loading"
        stripe
        row-key="logId"
        empty-text="暂无操作日志"
      >
        <el-table-column
          prop="logId"
          label="日志编号"
          width="100"
        />

        <el-table-column
          prop="operatorUsername"
          label="操作人"
          min-width="120"
        />

        <el-table-column
          prop="actionType"
          label="操作类型"
          min-width="120"
        />

        <el-table-column
          prop="targetType"
          label="对象类型"
          min-width="120"
        />

        <el-table-column
          prop="targetId"
          label="对象编号"
          width="110"
        />

        <el-table-column
          prop="tripId"
          label="旅行编号"
          width="110"
        />

        <el-table-column
          label="操作时间"
          min-width="180"
        >
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>

        <el-table-column
          label="详情"
          width="100"
          fixed="right"
        >
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              @click="openDetail(row)"
            >
              查看详情
            </el-button>
          </template>
        </el-table-column>

      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="loadLogs"
          @size-change="changePageSize"
        />
      </div>

    </el-card>

    <!-- 日志详情 -->
    <el-dialog
      v-model="detailVisible"
      title="操作日志详情"
      width="860px"
      destroy-on-close
    >
      <template v-if="detailLog">

        <el-descriptions :column="2" border>
          <el-descriptions-item label="日志编号">
            {{ detailLog.logId }}
          </el-descriptions-item>

          <el-descriptions-item label="操作人">
            {{ detailLog.operatorUsername }}
          </el-descriptions-item>

          <el-descriptions-item label="操作类型">
            {{ detailLog.actionType }}
          </el-descriptions-item>

          <el-descriptions-item label="对象类型">
            {{ detailLog.targetType }}
          </el-descriptions-item>

          <el-descriptions-item label="对象编号">
            {{ detailLog.targetId }}
          </el-descriptions-item>

          <el-descriptions-item label="旅行编号">
            {{ detailLog.tripId ?? '-' }}
          </el-descriptions-item>

          <el-descriptions-item label="操作时间" :span="2">
            {{ formatDate(detailLog.createdAt) }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="json-grid">

          <section class="json-panel">
            <h3>操作前数据</h3>
            <pre>{{ prettyJson(detailLog.beforeData) }}</pre>
          </section>

          <section class="json-panel">
            <h3>操作后数据</h3>
            <pre>{{ prettyJson(detailLog.afterData) }}</pre>
          </section>

        </div>

      </template>
    </el-dialog>

  </div>
</template>

<style scoped>
.admin-logs-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
  color: #243247;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
}

.eyebrow {
  color: #7185a5;
  font-size: 12px;
  letter-spacing: 2px;
  margin-bottom: 9px;
}

.page-header h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
}

.page-header p {
  color: #8794a8;
  margin: 9px 0 0;
  font-size: 14px;
}

.filter-card,
.table-card {
  border-radius: 12px;
  border: 1px solid #e9edf4;
}

.filter-card :deep(.el-form-item) {
  margin-bottom: 8px;
}

.table-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.table-heading strong {
  font-size: 16px;
}

.table-heading span {
  color: #94a0b2;
  font-size: 13px;
  margin-left: 12px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  padding-top: 22px;
}

.json-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-top: 22px;
}

.json-panel {
  min-width: 0;
}

.json-panel h3 {
  font-size: 14px;
  margin-bottom: 10px;
}

.json-panel pre {
  background: #f5f7fb;
  border: 1px solid #e9edf4;
  border-radius: 8px;
  padding: 14px;
  min-height: 140px;
  max-height: 340px;
  overflow: auto;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  font-size: 12px;
  line-height: 1.7;
  color: #40516a;
}

@media (max-width: 768px) {
  .page-header {
    align-items: flex-start;
  }

  .json-grid {
    grid-template-columns: 1fr;
  }

  .pagination {
    justify-content: flex-start;
    overflow-x: auto;
  }
}
</style>
