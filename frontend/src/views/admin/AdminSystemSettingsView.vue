
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminSettingsApi } from '../../api/admin'

const loading = ref(false)
const saving = ref(false)

const enabled = ref(true)
const savedEnabled = ref(true)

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

// 查询当前权限
async function loadSettings() {
  loading.value = true

  try {
    const result =
      await adminSettingsApi.getTripCreationPermission()

    enabled.value = result.enabled
    savedEnabled.value = result.enabled
  } catch (error) {
    ElMessage.error(
      getErrorMessage(error, '读取系统设置失败')
    )
  } finally {
    loading.value = false
  }
}

// 保存权限
async function saveSettings() {
  if (enabled.value === savedEnabled.value) {
    return
  }

  if (!enabled.value) {
    try {
      await ElMessageBox.confirm(
        '关闭后，普通用户将无法创建新的旅行项目。已有旅行项目不会受到影响。确定关闭吗？',
        '关闭旅行创建权限',
        {
          confirmButtonText: '确定关闭',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )
    } catch {
      enabled.value = savedEnabled.value
      return
    }
  }

  saving.value = true

  try {
    const result =
      await adminSettingsApi.updateTripCreationPermission(
        enabled.value
      )

    enabled.value = result.enabled
    savedEnabled.value = result.enabled

    ElMessage.success('系统权限设置已保存')
  } catch (error) {
    enabled.value = savedEnabled.value

    ElMessage.error(
      getErrorMessage(error, '保存系统设置失败')
    )
  } finally {
    saving.value = false
  }
}

onMounted(loadSettings)
</script>

<template>
  <div class="settings-page">
    <div class="page-heading">
      <div>
        <h2>系统权限设置</h2>
        <p>管理普通用户可以使用的系统功能</p>
      </div>
    </div>

    <el-card shadow="never" class="settings-card">
      <template #header>
        <div class="card-heading">
          <span>旅行项目创建权限</span>
          <el-tag type="warning">全局设置</el-tag>
        </div>
      </template>

      <div v-loading="loading" class="setting-item">
        <div class="setting-info">
          <h3>允许普通用户创建旅行项目</h3>

          <p>
            开启后，普通用户可以正常创建新的旅行项目。
          </p>

          <p>
            关闭后，普通用户不能创建新的旅行项目，
            但已有旅行项目不会受到影响。
          </p>

          <p class="admin-note">
            管理员账号不受此项限制。
          </p>
        </div>

        <div class="setting-control">
          <el-switch
            v-model="enabled"
            :disabled="loading || saving"
            active-text="开启"
            inactive-text="关闭"
            inline-prompt
          />
        </div>
      </div>

      <el-alert
        v-if="!enabled"
        title="普通用户创建旅行项目的权限目前已关闭"
        type="warning"
        :closable="false"
        show-icon
        class="status-alert"
      />

      <el-alert
        v-else
        title="普通用户可以正常创建旅行项目"
        type="success"
        :closable="false"
        show-icon
        class="status-alert"
      />

      <div class="save-area">
        <el-button
          type="primary"
          :loading="saving"
          :disabled="loading || enabled === savedEnabled"
          @click="saveSettings"
        >
          保存设置
        </el-button>

        <el-button
          :disabled="loading || saving"
          @click="enabled = savedEnabled"
        >
          撤销修改
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.settings-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-heading h2 {
  margin: 0 0 8px;
  font-size: 24px;
  color: #303133;
}

.page-heading p {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

.settings-card {
  border-radius: 12px;
  max-width: 900px;
}

.card-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 24px;
  min-height: 140px;
  padding: 10px 4px;
}

.setting-info h3 {
  margin: 0 0 14px;
  font-size: 16px;
  color: #303133;
}

.setting-info p {
  margin: 8px 0;
  font-size: 14px;
  line-height: 1.7;
  color: #606266;
}

.setting-info .admin-note {
  color: #409eff;
}

.setting-control {
  padding: 0 20px;
}

.status-alert {
  margin-top: 16px;
}

.save-area {
  display: flex;
  gap: 10px;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

@media (max-width: 600px) {
  .setting-item {
    align-items: flex-start;
    flex-direction: column;
  }

  .setting-control {
    padding: 8px 0;
  }
}
</style>
