
<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import request from '../../utils/request'
import {
  adminUsersApi,
  type AdminUser,
  type AdminUserStatus
} from '../../api/adminUsers'

interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

interface CurrentUser {
  userId: number
  username: string
  systemRole: string
}

const router = useRouter()

const records = ref<AdminUser[]>([])
const loading = ref(false)
const savingUserId = ref<number | null>(null)

const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const filters = reactive({
  keyword: '',
  status: '' as '' | AdminUserStatus
})

function errorMessage(error: unknown, fallback: string) {
  const e = error as {
    response?: {
      data?: {
        message?: string
      }
    }
  }

  return e.response?.data?.message || fallback
}

function errorStatus(error: unknown) {
  return (
    error as {
      response?: {
        status?: number
      }
    }
  ).response?.status
}

// 首先验证管理员身份
async function initialize() {
  try {
    const response = await request.get<ApiResponse<CurrentUser>>(
      '/auth/me'
    )

    if (response.data.data.systemRole !== 'ADMIN') {
      ElMessage.error('只有系统管理员可以访问用户管理')
      await router.replace('/app/dashboard')
      return
    }

    await loadUsers()
  } catch (error) {
    if (errorStatus(error) === 401) {
      await router.replace('/login')
      return
    }

    ElMessage.error(errorMessage(error, '身份验证失败'))
  }
}

// 获取用户列表
async function loadUsers() {
  loading.value = true

  try {
    const result = await adminUsersApi.list({
      page: page.value,
      pageSize: pageSize.value,
      keyword: filters.keyword.trim() || undefined,
      status: filters.status || undefined
    })

    records.value = result.records
    total.value = result.total
  } catch (error) {
    ElMessage.error(errorMessage(error, '获取用户列表失败'))
  } finally {
    loading.value = false
  }
}

// 搜索
function handleSearch() {
  page.value = 1
  loadUsers()
}

// 重置筛选
function resetFilters() {
  filters.keyword = ''
  filters.status = ''
  page.value = 1
  loadUsers()
}

// 页码改变
function handlePageChange(value: number) {
  page.value = value
  loadUsers()
}

// 每页数量改变
function handleSizeChange(value: number) {
  pageSize.value = value
  page.value = 1
  loadUsers()
}

// 禁用或恢复用户
async function changeStatus(row: AdminUser) {
  const nextStatus: AdminUserStatus =
    row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'

  const action = nextStatus === 'DISABLED' ? '禁用' : '恢复'

  try {
    await ElMessageBox.confirm(
      `确定要${action}用户「${row.username}」吗？`,
      `${action}用户`,
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch {
    return
  }

  savingUserId.value = row.userId

  try {
    await adminUsersApi.updateStatus(row.userId, nextStatus)

    ElMessage.success(`${action}用户成功`)

    await loadUsers()
  } catch (error) {
    ElMessage.error(errorMessage(error, `${action}用户失败`))
  } finally {
    savingUserId.value = null
  }
}

// 用户显示名称
function displayName(row: AdminUser) {
  return row.nickname || row.username
}

// 用户头像文字
function avatarText(row: AdminUser) {
  return displayName(row).slice(0, 1).toUpperCase()
}

// 角色文字
function roleText(role: string) {
  return role === 'ADMIN' ? '系统管理员' : '普通用户'
}

// 时间格式
function formatDate(value: string) {
  if (!value) return '-'

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) {
    return value
  }

  return date.toLocaleString('zh-CN')
}

onMounted(initialize)
</script>

<template>
  <div class="admin-users-page">

    <div class="page-header">
      <div>
        <h1>用户管理</h1>
        <p>管理系统用户、账号状态和用户信息</p>
      </div>

      <el-button
        :loading="loading"
        @click="loadUsers"
      >
        刷新列表
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">

      <div class="filter-toolbar">

        <el-input
          v-model="filters.keyword"
          placeholder="搜索用户名、昵称、邮箱、手机号或用户ID"
          clearable
          class="keyword-input"
          @keyup.enter="handleSearch"
        />

        <el-select
          v-model="filters.status"
          placeholder="全部状态"
          clearable
          class="status-select"
        >
          <el-option label="正常用户" value="ACTIVE" />
          <el-option label="已禁用" value="DISABLED" />
        </el-select>

        <el-button type="primary" @click="handleSearch">
          搜索
        </el-button>

        <el-button @click="resetFilters">
          重置
        </el-button>

      </div>

      <div class="table-info">
        共 {{ total }} 位用户
      </div>

      <el-table
        :data="records"
        v-loading="loading"
        row-key="userId"
        stripe
        empty-text="暂无用户数据"
        style="width: 100%"
      >

        <el-table-column
          prop="userId"
          label="用户ID"
          width="85"
        />

        <el-table-column label="用户信息" min-width="190">
          <template #default="{ row }">
            <div class="user-info">
              <div class="user-avatar">
                {{ avatarText(row) }}
              </div>

              <div>
                <div class="user-name">
                  {{ displayName(row) }}
                </div>
                <div class="user-account">
                  {{ row.username }}
                </div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="联系方式" min-width="210">
          <template #default="{ row }">
            <div>{{ row.email || '-' }}</div>
            <div class="secondary-text">
              {{ row.phone || '未填写手机号' }}
            </div>
          </template>
        </el-table-column>

        <el-table-column label="用户角色" width="125">
          <template #default="{ row }">
            <el-tag
              :type="row.systemRole === 'ADMIN' ? 'warning' : 'info'"
            >
              {{ roleText(row.systemRole) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="账号状态" width="110">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 'ACTIVE' ? 'success' : 'danger'"
            >
              {{ row.status === 'ACTIVE' ? '正常' : '已禁用' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="注册时间" min-width="175">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>

        <el-table-column
          label="操作"
          width="115"
          fixed="right"
        >
          <template #default="{ row }">

            <el-button
              v-if="row.status === 'ACTIVE'"
              type="danger"
              link
              :loading="savingUserId === row.userId"
              @click="changeStatus(row)"
            >
              禁用
            </el-button>

            <el-button
              v-else
              type="success"
              link
              :loading="savingUserId === row.userId"
              @click="changeStatus(row)"
            >
              恢复
            </el-button>

          </template>
        </el-table-column>

      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          :current-page="page"
          :page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>

    </el-card>
  </div>
</template>

<style scoped>
.admin-users-page {
  padding: 24px;
  min-height: 100%;
  background: #f6f8fc;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.page-header h1 {
  margin: 0;
  font-size: 25px;
  color: #253047;
}

.page-header p {
  margin: 9px 0 0;
  color: #8992a5;
  font-size: 14px;
}

.filter-card {
  border-radius: 12px;
  border: none;
}

.filter-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 22px;
}

.keyword-input {
  width: 340px;
}

.status-select {
  width: 150px;
}

.table-info {
  margin-bottom: 14px;
  font-size: 13px;
  color: #8992a5;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  width: 38px;
  height: 38px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: #e8edff;
  color: #5268d8;
  font-weight: 600;
}

.user-name {
  font-weight: 600;
  color: #303b50;
}

.user-account,
.secondary-text {
  margin-top: 4px;
  color: #9aa2b2;
  font-size: 12px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: 22px;
}

@media (max-width: 768px) {
  .admin-users-page {
    padding: 14px;
  }

  .filter-toolbar {
    align-items: stretch;
  }

  .keyword-input,
  .status-select {
    width: 100%;
  }

  .pagination-wrapper {
    overflow-x: auto;
  }
}
</style>
