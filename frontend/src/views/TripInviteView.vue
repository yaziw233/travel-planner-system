
<script setup lang="ts">
import BrandLogo from '../components/BrandLogo.vue'
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { isAxiosError } from 'axios'
import {
  ArrowLeft,
  Calendar,
  Check,
  Link,
  Location,
  UserFilled
} from '@element-plus/icons-vue'

import { membersApi, type InviteInfo } from '../api/members'
import { account, expired } from '../api/account'

const route = useRoute()
const router = useRouter()

const invite = ref<InviteInfo | null>(null)
const loading = ref(true)
const joining = ref(false)
const loggedIn = ref(false)
const errorMessage = ref('')
const loginCheckFailed = ref(false)
const joined = ref(false)

const token = computed(() => {
  const value = route.query.token
  return typeof value === 'string' ? value : ''
})

const invitationValid = computed(() =>
  invite.value?.valid === true
)

function formatDate(value?: string | null) {
  if (!value) return '暂无'

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) return value

  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

async function loadInvite() {
  loading.value = true
  errorMessage.value = ''
  invite.value = null
  loginCheckFailed.value = false

  if (!token.value) {
    errorMessage.value = '邀请链接缺少有效令牌。'
    loading.value = false
    return
  }

  try {
    invite.value = await membersApi.verifyInvite(token.value)

    if (!invite.value.valid) {
      errorMessage.value = invite.value.message || '该邀请已经失效。'
    }
  } catch (error) {
    console.error('验证旅行邀请失败：', error)

    if (isAxiosError(error) && error.response?.status === 404) {
      errorMessage.value = '邀请不存在或已经失效。'
    } else {
      errorMessage.value = '暂时无法验证邀请，请检查网络后重试。'
    }

    loading.value = false
    return
  }

  try {
    await account.current()
    loggedIn.value = true
  } catch (error) {
    if (expired(error)) {
      loggedIn.value = false
    } else {
      loginCheckFailed.value = true
    }
  } finally {
    loading.value = false
  }
}

function goLogin() {
  router.push({
    name: 'login',
    query: {
      next: route.fullPath
    }
  })
}

function goRegister() {
  router.push({
    name: 'register',
    query: {
      next: route.fullPath
    }
  })
}

async function joinTrip() {
  if (!invitationValid.value || joining.value || joined.value) return

  if (!loggedIn.value) {
    goLogin()
    return
  }

  joining.value = true

  try {
    await membersApi.joinInvite(token.value)

    joined.value = true

    ElMessage.success('成功加入旅行！')

    await router.replace({
      name: 'trip-detail',
      params: {
        id: String(invite.value!.tripId)
      }
    })
  } catch (error) {
    console.error('加入旅行失败：', error)

    if (isAxiosError(error)) {
      if (error.response?.status === 401) {
        loggedIn.value = false
        ElMessage.warning('登录状态已失效，请重新登录。')
        goLogin()
        return
      }

      const message = error.response?.data?.message

      ElMessage.error(
        typeof message === 'string'
          ? message
          : '加入旅行失败，请稍后重试。'
      )
    } else {
      ElMessage.error('加入旅行失败，请稍后重试。')
    }
  } finally {
    joining.value = false
  }
}

function goHome() {
  router.push('/')
}

onMounted(loadInvite)
</script>

<template>
  <main class="invite-page">
    <header class="invite-header">
      <button class="back-button" @click="goHome">
        <el-icon><ArrowLeft /></el-icon>
        返回首页
      </button>

      <div class="invite-brand">
  <BrandLogo />
  <div class="brand-info">
    <strong>旅途同行</strong>
    <span>TRAVEL PLANNER</span>
  </div>
</div>
    </header>

    <section class="invite-content">
      <div class="invite-banner">
        <span>TRAVEL TOGETHER</span>
        <h1>一段精彩旅程，<br />期待你的加入。</h1>
        <p>和伙伴一起规划旅行，分享每一个精彩瞬间。</p>
      </div>

      <div class="invite-card">
        <div v-if="loading" class="invite-state">
          <el-icon class="loading-icon"><Link /></el-icon>
          <h2>正在验证邀请</h2>
          <p>请稍候，正在获取旅行信息。</p>
        </div>

        <div v-else-if="errorMessage" class="invite-state">
          <el-icon class="error-icon"><Link /></el-icon>
          <h2>暂时无法加入</h2>
          <p>{{ errorMessage }}</p>
          <el-button @click="loadInvite">重新验证</el-button>
        </div>

        <template v-else-if="invite">
          <div class="invite-card-heading">
            <el-tag type="success" effect="light">
              <el-icon><Check /></el-icon>
              邀请有效
            </el-tag>

            <span>专属旅行邀请</span>
          </div>

          <h2>{{ invite.tripName || '邀请你加入一段旅行' }}</h2>

          <div class="invite-details">
            <div>
              <el-icon><Location /></el-icon>
              <span>{{ invite.destination || '目的地待确定' }}</span>
            </div>

            <div>
              <el-icon><Calendar /></el-icon>
              <span>邀请有效期至：{{ formatDate(invite.expiresAt) }}</span>
            </div>

            <div>
              <el-icon><UserFilled /></el-icon>
              <span>加入后即可成为该旅行的普通成员</span>
            </div>
          </div>

          <el-alert
            v-if="loginCheckFailed"
            title="暂时无法确认登录状态，请刷新页面重试。"
            type="warning"
            :closable="false"
            show-icon
          />

          <div class="invite-actions">
            <el-button
              v-if="loginCheckFailed"
              type="primary"
              size="large"
              @click="loadInvite"
            >
              重新检查
            </el-button>

            <template v-else-if="!loggedIn">
              <el-button
                type="primary"
                size="large"
                @click="goLogin"
              >
                登录并加入旅行
              </el-button>

              <el-button
                size="large"
                @click="goRegister"
              >
                注册新账号
              </el-button>
            </template>

            <el-button
              v-else
              type="primary"
              size="large"
              :loading="joining"
              :disabled="joined"
              @click="joinTrip"
            >
              {{ joined ? '正在进入旅行…' : '接受邀请，加入旅行' }}
            </el-button>
          </div>

          <p class="invite-footnote">
            接受邀请后，你将加入该旅行项目。
          </p>
        </template>
      </div>
    </section>

    <footer class="invite-footer">
      © 2026 旅途同行 · 旅行行程规划与协作管理系统
    </footer>
  </main>
</template>

<style scoped>
.invite-page {
  min-height: 100vh;
  padding: 25px clamp(18px, 5vw, 70px);
  color: #293f5e;
  background: #f4f7fb;
  font-family: var(--font-main, "Microsoft YaHei", sans-serif);
}

.invite-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  max-width: 1120px;
  margin: 0 auto;
}

.back-button {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 9px 13px;
  color: #657d9a;
  background: white;
  border: 1px solid #e7edf5;
  border-radius: 9px;
  cursor: pointer;
}

.invite-brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.invite-brand .brand-info {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.invite-brand strong {
  color: #293f5e;
  font-size: 17px;
  font-weight: 700;
}

.invite-brand .brand-info span {
  color: #8295af;
  font-size: 10px;
  letter-spacing: 1.2px;
}



.invite-content {
  width: 100%;
  max-width: 680px;
  margin: 65px auto;
}

.invite-banner {
  margin-bottom: 25px;
  text-align: center;
}

.invite-banner > span {
  color: #438cf5;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 2px;
}

.invite-banner h1 {
  margin: 15px 0;
  color: #293f5e;
  font-size: clamp(28px, 5vw, 39px);
  line-height: 1.5;
}

.invite-banner p {
  color: #8295af;
  font-size: 14px;
}

.invite-card {
  padding: clamp(22px, 5vw, 38px);
  background: white;
  border: 1px solid #e7edf5;
  border-radius: 20px;
  box-shadow: 0 12px 35px rgba(41, 63, 94, .06);
}

.invite-card-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  color: #8295af;
  font-size: 12px;
}

.invite-card h2 {
  margin: 25px 0;
  color: #293f5e;
  font-size: 25px;
}

.invite-details {
  display: flex;
  flex-direction: column;
  gap: 17px;
  padding: 20px;
  background: #f4f7fb;
  border-radius: 12px;
}

.invite-details > div {
  display: flex;
  align-items: center;
  gap: 11px;
  color: #526984;
  font-size: 13px;
}

.invite-details .el-icon {
  color: #287966;
  font-size: 18px;
}

.invite-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 25px;
}

.invite-actions .el-button {
  min-height: 43px;
  margin: 0;
}

.invite-footnote {
  margin: 18px 0 0;
  color: #91a2b9;
  font-size: 12px;
  line-height: 1.8;
}

.invite-state {
  padding: 30px 10px;
  text-align: center;
}

.invite-state .el-icon {
  font-size: 35px;
}

.invite-state h2 {
  margin: 15px 0 10px;
}

.invite-state p {
  margin-bottom: 20px;
  color: #8295af;
  line-height: 1.8;
}

.loading-icon {
  color: #438cf5;
}

.error-icon {
  color: #e56b6b;
}

.invite-footer {
  margin: 60px auto 10px;
  color: #91a2b9;
  font-size: 12px;
  text-align: center;
}

@media (max-width: 520px) {
  .invite-content {
    margin: 40px auto;
  }

  .invite-actions {
    flex-direction: column;
  }

  .invite-actions .el-button {
    width: 100%;
  }
}
</style>
