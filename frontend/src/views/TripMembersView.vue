
<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  CopyDocument,
  Link,
  Refresh,
  User,
  UserFilled
} from '@element-plus/icons-vue'

import { membersApi, type TripMember, type InviteCreated } from '../api/members'
import { tripsApi, type Trip } from '../api/trips'
import { account } from '../api/account'

const route = useRoute()
const router = useRouter()

const trip = ref<Trip | null>(null)
const members = ref<TripMember[]>([])
const currentUserId = ref<number | null>(null)

const loading = ref(false)
const inviting = ref(false)
const invite = ref<InviteCreated | null>(null)
const permissionLoading = ref<number | null>(null)
const removingId = ref<number | null>(null)

const errorMessage = ref('')

const tripId = computed(() => String(route.params.id || ''))

const isOwner = computed(() =>
  members.value.some(
    member =>
      member.userId === currentUserId.value &&
      member.role === 'OWNER'
  )
)

const ownerCount = computed(() =>
  members.value.filter(member => member.role === 'OWNER').length
)

const ordinaryMemberCount = computed(() =>
  members.value.filter(member => member.role === 'MEMBER').length
)

const inviteUrl = computed(() => {
  if (!invite.value) return ''
  return new URL(invite.value.invitePath, window.location.origin).toString()
})

function memberName(member: TripMember) {
  return member.nickname?.trim() || member.username
}

function memberInitial(member: TripMember) {
  return memberName(member).slice(0, 1).toUpperCase()
}

function formatDate(value: string) {
  if (!value) return '暂无记录'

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

function roleText(role: string) {
  return role === 'OWNER' ? '创建者' : '普通成员'
}

async function loadData() {
  if (!/^\d+$/.test(tripId.value)) {
    errorMessage.value = '旅行项目编号无效'
    return
  }

  loading.value = true
  errorMessage.value = ''

  try {
    const [tripData, memberData, profile] = await Promise.all([
      tripsApi.get(tripId.value),
      membersApi.list(tripId.value),
      account.current()
    ])

    trip.value = tripData
    members.value = memberData
    currentUserId.value = profile.userId
  } catch (error) {
    console.error('加载旅行成员失败：', error)
    errorMessage.value = '无法加载成员信息，请检查登录状态和项目权限。'
  } finally {
    loading.value = false
  }
}

async function createInvite() {
  if (!isOwner.value || inviting.value) return

  inviting.value = true

  try {
    invite.value = await membersApi.createInvite(tripId.value)
    ElMessage.success('邀请链接生成成功')
  } catch (error) {
    console.error('创建邀请失败：', error)
    ElMessage.error('创建邀请失败，请检查项目权限')
  } finally {
    inviting.value = false
  }
}

async function copyInvite() {
  if (!inviteUrl.value) return

  try {
    await navigator.clipboard.writeText(inviteUrl.value)
    ElMessage.success('邀请链接已复制')
  } catch {
    ElMessage.error('复制失败，请手动复制邀请链接')
  }
}

async function changePermission(member: TripMember, value: string | number | boolean) {
  if (!isOwner.value || permissionLoading.value !== null) return

  const canEdit = Boolean(value)

  permissionLoading.value = member.userId

  try {
    const updated = await membersApi.setItineraryPermission(
      tripId.value,
      member.userId,
      canEdit
    )

    const index = members.value.findIndex(
      item => item.userId === member.userId
    )

    if (index !== -1) {
      members.value[index] = updated
    }

    ElMessage.success(
      canEdit ? '已允许该成员编辑行程' : '已关闭该成员的行程编辑权限'
    )
  } catch (error) {
    console.error('修改成员权限失败：', error)
    ElMessage.error('权限修改失败，请检查网络或项目权限')
    await loadData()
  } finally {
    permissionLoading.value = null
  }
}

async function removeMember(member: TripMember) {
  if (!isOwner.value || removingId.value !== null) return

  try {
    await ElMessageBox.confirm(
      `确定将「${memberName(member)}」移出这次旅行吗？移除后，对方将无法继续访问该旅行。`,
      '移除旅行成员',
      {
        confirmButtonText: '确认移除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )
  } catch {
    return
  }

  removingId.value = member.userId

  try {
    await membersApi.remove(tripId.value, member.userId)

    members.value = members.value.filter(
      item => item.userId !== member.userId
    )

    ElMessage.success('成员已移除')
  } catch (error) {
    console.error('移除成员失败：', error)
    ElMessage.error('移除成员失败，请检查项目权限')
  } finally {
    removingId.value = null
  }
}

function goBack() {
  router.push({
    name: 'trip-detail',
    params: { id: tripId.value }
  })
}

watch(() => route.params.id, loadData)

onMounted(loadData)
</script>

<template>
  <div class="members-page">
    <div class="page-heading">
      <div>
        <span class="section-en">TRIP COLLABORATION</span>
        <h1>旅行成员</h1>
        <p>邀请伙伴加入旅行，一起规划精彩旅程。</p>
      </div>

      <el-button @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        返回旅行详情
      </el-button>
    </div>

    <div v-if="loading" class="members-loading">
      <el-skeleton :rows="5" animated />
    </div>

    <el-alert
      v-else-if="errorMessage"
      :title="errorMessage"
      type="error"
      show-icon
      :closable="false"
    >
      <el-button size="small" @click="loadData">
        重新加载
      </el-button>
    </el-alert>

    <template v-else-if="trip">
      <!-- 旅行信息 -->
      <section class="trip-summary">
        <div class="summary-icon">
          <el-icon><UserFilled /></el-icon>
        </div>

        <div class="summary-info">
          <span>当前旅行项目</span>
          <h2>{{ trip.name }}</h2>
          <p>{{ trip.destination }}</p>
        </div>

        <el-tag type="success" effect="light">
          {{ isOwner ? '创建者管理模式' : '成员查看模式' }}
        </el-tag>
      </section>

      <!-- 成员统计 -->
      <section class="stats-grid">
        <div class="stat-card">
          <span>成员总数</span>
          <strong>{{ members.length }}</strong>
          <small>当前有效成员</small>
        </div>

        <div class="stat-card">
          <span>项目创建者</span>
          <strong>{{ ownerCount }}</strong>
          <small>旅行负责人</small>
        </div>

        <div class="stat-card">
          <span>普通成员</span>
          <strong>{{ ordinaryMemberCount }}</strong>
          <small>共同参与旅行</small>
        </div>
      </section>

      <!-- 邀请区域 -->
      <section class="invite-panel">
        <div class="invite-heading">
          <div>
            <span class="section-en">INVITE YOUR FRIENDS</span>
            <h2>邀请旅行伙伴</h2>
            <p>生成专属邀请链接，分享给想一起旅行的朋友。</p>
          </div>

          <div class="invite-icon">
            <el-icon><Link /></el-icon>
          </div>
        </div>

        <el-button
          v-if="isOwner"
          type="primary"
          :loading="inviting"
          @click="createInvite"
        >
          <el-icon><Link /></el-icon>
          生成邀请链接
        </el-button>

        <el-alert
          v-else
          title="只有旅行创建者可以生成邀请链接。"
          type="info"
          :closable="false"
          show-icon
        />

        <div v-if="invite" class="invite-result">
          <div class="invite-result-heading">
            <el-icon color="#287966"><Link /></el-icon>
            <strong>邀请链接已生成</strong>
          </div>

          <div class="invite-url">
            <span>{{ inviteUrl }}</span>
            <el-button type="primary" plain @click="copyInvite">
              <el-icon><CopyDocument /></el-icon>
              复制链接
            </el-button>
          </div>

          <p>
            有效期至：{{ formatDate(invite.expiresAt) }}
            （有效期 7 天）
          </p>
        </div>
      </section>

      <!-- 成员列表 -->
      <section class="member-panel">
        <div class="panel-heading">
          <div>
            <span class="section-en">TEAM MEMBERS</span>
            <h2>成员列表</h2>
            <p>查看参与者身份和行程编辑权限。</p>
          </div>

          <el-button
            circle
            plain
            aria-label="刷新成员列表"
            @click="loadData"
          >
            <el-icon><Refresh /></el-icon>
          </el-button>
        </div>

        <div v-if="!members.length" class="empty-members">
          <el-icon><User /></el-icon>
          <h3>还没有成员</h3>
          <p>生成邀请链接，邀请朋友加入这次旅行。</p>
        </div>

        <div v-else class="member-list">
          <article
            v-for="member in members"
            :key="member.memberId"
            class="member-row"
          >
            <div
              class="member-avatar"
              :class="member.role === 'OWNER' ? 'owner-avatar' : 'normal-avatar'"
            >
              {{ memberInitial(member) }}
            </div>

            <div class="member-info">
              <strong>{{ memberName(member) }}</strong>
              <span>账号：{{ member.username }}</span>
              <small>加入时间：{{ formatDate(member.joinedAt) }}</small>
            </div>

            <div class="member-role">
              <el-tag
                :type="member.role === 'OWNER' ? 'primary' : 'success'"
                effect="light"
              >
                {{ roleText(member.role) }}
              </el-tag>
            </div>

            <div
              v-if="member.role === 'MEMBER'"
              class="member-permission"
            >
              <span>允许编辑行程</span>

              <el-switch
                :model-value="member.canEditItinerary"
                :disabled="!isOwner || permissionLoading !== null"
                :loading="permissionLoading === member.userId"
                active-color="#287966"
                @change="changePermission(member, $event)"
              />
            </div>

            <div
              v-if="isOwner && member.role === 'MEMBER'"
              class="member-actions"
            >
              <el-button
                type="danger"
                plain
                size="small"
                :loading="removingId === member.userId"
                :disabled="removingId !== null"
                @click="removeMember(member)"
              >
                移除成员
              </el-button>
            </div>
          </article>
        </div>
      </section>

      <!-- 权限说明 -->
      <section class="permission-note">
        <strong>成员权限说明</strong>
        <p>创建者可以邀请和移除普通成员，并管理他们的行程编辑权限。</p>
        <p>普通成员是否能够编辑行程，以创建者设置和后端权限校验为准。</p>
      </section>
    </template>
  </div>
</template>

<style scoped>
.members-page {
  max-width: 1180px;
  margin: 0 auto;
  padding-bottom: 35px;
  color: #293f5e;
}

.page-heading,
.panel-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 22px;
}

.section-en {
  color: #438cf5;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 1.7px;
}

.page-heading h1 {
  margin: 8px 0;
  font-size: 27px;
}

.page-heading p,
.panel-heading p {
  margin: 0;
  color: #8295af;
  font-size: 13px;
}

.members-loading {
  padding: 25px;
  background: white;
  border-radius: 16px;
}

.trip-summary {
  display: flex;
  align-items: center;
  gap: 17px;
  padding: 22px;
  background: white;
  border: 1px solid #e7edf5;
  border-radius: 16px;
}

.summary-icon,
.invite-icon {
  display: grid;
  flex: 0 0 48px;
  width: 48px;
  height: 48px;
  place-items: center;
  color: #438cf5;
  background: #edf4ff;
  border-radius: 13px;
  font-size: 22px;
}

.summary-info {
  flex: 1;
  min-width: 0;
}

.summary-info span {
  color: #8295af;
  font-size: 11px;
}

.summary-info h2 {
  margin: 5px 0;
  font-size: 19px;
}

.summary-info p {
  margin: 0;
  color: #8295af;
  font-size: 12px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 15px;
  margin-top: 18px;
}

.stat-card {
  display: flex;
  flex-direction: column;
  gap: 7px;
  padding: 20px;
  background: white;
  border: 1px solid #e7edf5;
  border-radius: 14px;
}

.stat-card span {
  color: #8295af;
  font-size: 12px;
}

.stat-card strong {
  color: #438cf5;
  font-size: 28px;
  font-variant-numeric: tabular-nums;
}

.stat-card small {
  color: #9aa9ba;
  font-size: 11px;
}

.invite-panel,
.member-panel {
  margin-top: 20px;
  padding: 24px;
  background: white;
  border: 1px solid #e7edf5;
  border-radius: 16px;
  box-shadow: 0 5px 18px rgba(41, 63, 94, .035);
}

.invite-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.invite-heading h2,
.panel-heading h2 {
  margin: 7px 0;
  font-size: 20px;
}

.invite-heading p {
  margin: 0;
  color: #8295af;
  font-size: 13px;
}

.invite-icon {
  color: #287966;
  background: #eaf4ef;
}

.invite-result {
  margin-top: 18px;
  padding: 17px;
  background: #eaf4ef;
  border: 1px solid #d8e9df;
  border-radius: 12px;
}

.invite-result-heading {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #287966;
  font-size: 13px;
}

.invite-url {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 13px;
}

.invite-url span {
  flex: 1;
  min-width: 0;
  overflow-wrap: anywhere;
  color: #526984;
  font-size: 12px;
}

.invite-result p {
  margin: 12px 0 0;
  color: #657d75;
  font-size: 11px;
}

.panel-heading h2 {
  color: #293f5e;
}

.empty-members {
  padding: 45px 15px;
  color: #8295af;
  text-align: center;
}

.empty-members > .el-icon {
  font-size: 34px;
  color: #287966;
}

.empty-members h3 {
  color: #293f5e;
  font-size: 16px;
}

.empty-members p {
  font-size: 13px;
}

.member-list {
  display: flex;
  flex-direction: column;
}

.member-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 18px 5px;
  border-bottom: 1px solid #edf1f6;
}

.member-row:last-child {
  border-bottom: 0;
}

.member-avatar {
  display: grid;
  flex: 0 0 44px;
  width: 44px;
  height: 44px;
  place-items: center;
  border-radius: 50%;
  color: white;
  font-size: 18px;
  font-weight: 700;
}

.owner-avatar {
  background: #438cf5;
}

.normal-avatar {
  background: #287966;
}

.member-info {
  display: flex;
  flex: 1;
  min-width: 0;
  flex-direction: column;
  gap: 5px;
}

.member-info strong {
  color: #293f5e;
  font-size: 14px;
}

.member-info span,
.member-info small {
  overflow-wrap: anywhere;
  color: #8295af;
  font-size: 11px;
}

.member-permission {
  display: flex;
  align-items: center;
  gap: 9px;
  color: #657d9a;
  font-size: 12px;
}

.permission-note {
  margin-top: 18px;
  padding: 17px 20px;
  color: #657d75;
  background: #eaf4ef;
  border: 1px solid #d8e9df;
  border-radius: 12px;
}

.permission-note strong {
  color: #287966;
  font-size: 13px;
}

.permission-note p {
  margin: 8px 0 0;
  font-size: 12px;
  line-height: 1.8;
}

@media (max-width: 760px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }

  .member-row {
    flex-wrap: wrap;
  }

  .member-info {
    flex-basis: calc(100% - 65px);
  }

  .member-role,
  .member-permission,
  .member-actions {
    margin-left: 60px;
  }
}

@media (max-width: 500px) {
  .page-heading {
    align-items: flex-start;
    flex-direction: column;
  }

  .invite-url {
    align-items: stretch;
    flex-direction: column;
  }

  .invite-panel,
  .member-panel {
    padding: 17px;
  }
}
</style>
