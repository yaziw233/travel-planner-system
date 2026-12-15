
<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  Refresh,
  Plus,
  Wallet,
  PieChart,
  Calendar,
  UserFilled,
  Tickets,
  Edit,
  Delete
} from '@element-plus/icons-vue'

import { tripsApi, type Trip } from '../../api/trips'
import {
  expensesApi,
  expenseCategories,
  type Expense,
  type ExpenseRequest,
  type ExpenseCategory,
  type ExpenseStatistics
} from '../../api/expenses'
import { membersApi, type TripMember } from '../../api/members'

const route = useRoute()
const router = useRouter()

const tripId = computed(() => String(route.params.id || ''))

const trip = ref<Trip | null>(null)
const expenses = ref<Expense[]>([])
const members = ref<TripMember[]>([])
const statistics = ref<ExpenseStatistics | null>(null)

const loading = ref(false)
const saving = ref(false)
const deletingId = ref<number | null>(null)
const dialogVisible = ref(false)
const editingExpense = ref<Expense | null>(null)
const errorMessage = ref('')

const form = reactive({
  payerId: 0,
  amount: '',
  category: '餐饮' as ExpenseCategory,
  expenseDate: new Date().toLocaleDateString('en-CA'),
  notes: '',
  participantIds: [] as number[]
})

const totalAmount = computed(() =>
  Number(statistics.value?.totalAmount ?? 0)
)

const budget = computed(() =>
  Number(trip.value?.budget ?? 0)
)

const budgetRemaining = computed(() =>
  Math.max(0, budget.value - totalAmount.value)
)

const budgetRate = computed(() =>
  budget.value > 0
    ? Math.min(100, totalAmount.value / budget.value * 100)
    : 0
)
const budgetWarning = computed(() => {
  if (budget.value <= 0) return 'none'

  if (totalAmount.value >= budget.value) {
    return 'over'
  }

  if (totalAmount.value >= budget.value * 0.8) {
    return 'near'
  }

  return 'normal'
})
const categoryColors: Record<string, string> = {
  交通: '#438CF5',
  住宿: '#287966',
  餐饮: '#E9A34B',
  门票: '#9275D8',
  其他: '#91A2B9'
}

const categoryData = computed(() =>
  expenseCategories.map(category => ({
    name: category,
    amount: Number(statistics.value?.categoryTotals?.[category] ?? 0),
    color: categoryColors[category] || '#91A2B9'
  }))
)

const categoryGradient = computed(() => {
  const total = categoryData.value.reduce(
    (sum, item) => sum + item.amount, 0
  )

  if (total <= 0) {
    return '#E7EDF5 0% 100%'
  }

  let current = 0

  return categoryData.value.map(item => {
    const start = current
    current += item.amount / total * 100
    return `${item.color} ${start}% ${current}%`
  }).join(', ')
})

const dailyData = computed(() => {
  const grouped = new Map<string, number>()

  for (const item of expenses.value) {
    const date = item.expenseDate.slice(0, 10)
    grouped.set(date, (grouped.get(date) || 0) + Number(item.amount))
  }

  return [...grouped.entries()]
    .sort(([a], [b]) => a.localeCompare(b))
    .slice(-7)
    .map(([date, amount]) => ({
      date,
      label: date.slice(5),
      amount
    }))
})

const dailyMax = computed(() =>
  Math.max(1, ...dailyData.value.map(item => item.amount))
)

const memberBalances = computed(() =>
  members.value.map(member => {
    const paid = expenses.value
      .filter(item => item.payerId === member.userId)
      .reduce((sum, item) => sum + Number(item.amount), 0)

    const owed = expenses.value.reduce((sum, item) => {
      const share = item.shares.find(
        s => s.participantId === member.userId
      )
      return sum + Number(share?.shareAmount ?? 0)
    }, 0)

    return {
      ...member,
      paid,
      owed,
      net: paid - owed
    }
  })
)

/**
 * 自动结算建议
 *
 * net > 0：成员垫付超过自己应承担的金额，应收款
 * net < 0：成员实际付款不足，应付款
 *
 * 全部使用整数分计算，避免浮点误差。
 */
const settlementSuggestions = computed(() => {
  const creditors = memberBalances.value
    .filter(member => Math.round(member.net * 100) > 0)
    .map(member => ({
      userId: member.userId,
      name: memberName(member.userId),
      cents: Math.round(member.net * 100)
    }))
    .sort((a, b) => b.cents - a.cents)

  const debtors = memberBalances.value
    .filter(member => Math.round(member.net * 100) < 0)
    .map(member => ({
      userId: member.userId,
      name: memberName(member.userId),
      cents: Math.abs(Math.round(member.net * 100))
    }))
    .sort((a, b) => b.cents - a.cents)

  const suggestions: {
    fromId: number
    fromName: string
    toId: number
    toName: string
    amount: number
  }[] = []

  let creditorIndex = 0
  let debtorIndex = 0

  while (
    creditorIndex < creditors.length &&
    debtorIndex < debtors.length
  ) {
    const creditor = creditors[creditorIndex]!
    const debtor = debtors[debtorIndex]!

    const cents = Math.min(creditor.cents, debtor.cents)

    if (cents > 0) {
      suggestions.push({
        fromId: debtor.userId,
        fromName: debtor.name,
        toId: creditor.userId,
        toName: creditor.name,
        amount: cents / 100
      })
    }

    creditor.cents -= cents
    debtor.cents -= cents

    if (creditor.cents === 0) creditorIndex++
    if (debtor.cents === 0) debtorIndex++
  }

  return suggestions
})

/**
 * 结算状态
 */
const settlementTotal = computed(() =>
  settlementSuggestions.value.reduce(
    (sum, item) => sum + Math.round(item.amount * 100),
    0
  ) / 100
)

const expenseCount = computed(() => expenses.value.length)

const participantCount = computed(() =>
  statistics.value?.participantCount ?? 0
)

const averageAmount = computed(() =>
  statistics.value?.averageAmount == null
    ? null
    : Number(statistics.value.averageAmount)
)

const sortedExpenses = computed(() =>
  [...expenses.value].sort((a, b) => {
    const dateCompare = b.expenseDate.localeCompare(a.expenseDate)
    return dateCompare || b.expenseId - a.expenseId
  })
)

function money(value: number | string | null | undefined) {
  const amount = Number(value ?? 0)
  return `¥${amount.toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })}`
}

function memberName(userId: number) {
  const member = members.value.find(m => m.userId === userId)

  if (!member) return `成员 ${userId}`

  if (member.nickname?.trim()) {
    return member.nickname.trim()
  }

  if (member.username) {
    return `账号 ${member.username}`
  }

  return `成员 ${userId}`
}

function formatDate(value: string) {
  return value ? value.slice(0, 10) : '暂无日期'
}

function goBack() {
  router.push({
    name: 'trip-detail',
    params: { id: tripId.value }
  })
}

async function loadData() {
  if (!/^\d+$/.test(tripId.value)) {
    errorMessage.value = '旅行项目编号无效'
    return
  }

  loading.value = true
  errorMessage.value = ''

  try {
    const [tripData, expenseData, statsData, memberData] =
      await Promise.all([
        tripsApi.get(tripId.value),
        expensesApi.list(tripId.value),
        expensesApi.statistics(tripId.value),
        membersApi.list(tripId.value)
      ])

    trip.value = tripData
    expenses.value = expenseData
    statistics.value = statsData
    members.value = memberData
  } catch (error) {
    console.error('加载旅行费用失败：', error)
    errorMessage.value = '费用数据加载失败，请检查登录状态和项目权限。'
  } finally {
    loading.value = false
  }
}

function openCreate() {
  if (!members.value.length) {
    ElMessage.warning('当前旅行没有有效成员，无法添加费用')
    return
  }

  editingExpense.value = null

  Object.assign(form, {
    payerId: members.value[0]!.userId,
    amount: '',
    category: '餐饮',
    expenseDate: new Date().toLocaleDateString('en-CA'),
    notes: '',
    participantIds: members.value.map(m => m.userId)
  })

  dialogVisible.value = true
}

function openEdit(item: Expense) {
  editingExpense.value = item

  Object.assign(form, {
    payerId: item.payerId,
    amount: String(item.amount),
    category: item.category,
    expenseDate: item.expenseDate.slice(0, 10),
    notes: item.notes || '',
    participantIds: item.shares.map(s => s.participantId)
  })

  dialogVisible.value = true
}

async function saveExpense() {
  if (saving.value) return

  const amount = Number(form.amount)

  if (!Number.isFinite(amount) || amount <= 0) {
    ElMessage.warning('请输入正确的费用金额')
    return
  }

  if (!/^\d+(\.\d{1,2})?$/.test(form.amount.trim())) {
    ElMessage.warning('金额最多保留两位小数')
    return
  }

  if (!form.payerId) {
    ElMessage.warning('请选择实际付款人')
    return
  }

  if (!form.participantIds.length) {
    ElMessage.warning('至少选择一名分摊成员')
    return
  }

  if (!form.expenseDate) {
    ElMessage.warning('请选择费用日期')
    return
  }

  if (form.notes.length > 500) {
    ElMessage.warning('备注最多500个字符')
    return
  }

  const payload: ExpenseRequest = {
    payerId: form.payerId,
    amount,
    category: form.category,
    expenseDate: form.expenseDate,
    notes: form.notes.trim(),
    participantIds: [...form.participantIds]
  }

  saving.value = true

  try {
    if (editingExpense.value) {
      await expensesApi.update(
        tripId.value,
        editingExpense.value.expenseId,
        payload
      )
      ElMessage.success('费用修改成功')
    } else {
      await expensesApi.create(tripId.value, payload)
      ElMessage.success('费用添加成功')
    }

    dialogVisible.value = false
    await loadData()
  } catch (error) {
    console.error('保存费用失败：', error)
    ElMessage.error('保存失败，请检查成员权限和费用信息')
  } finally {
    saving.value = false
  }
}

async function deleteExpense(item: Expense) {
  try {
    await ElMessageBox.confirm(
      `确定删除这笔 ${money(item.amount)} 的费用记录吗？`,
      '删除费用',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch {
    return
  }

  deletingId.value = item.expenseId

  try {
    await expensesApi.delete(tripId.value, item.expenseId)
    ElMessage.success('费用记录已删除')
    await loadData()
  } catch (error) {
    console.error('删除费用失败：', error)
    ElMessage.error('删除失败，可能没有删除该费用的权限')
  } finally {
    deletingId.value = null
  }
}

watch(() => route.params.id, loadData)

onMounted(loadData)
</script>

<template>
  <div class="expense-page">
    <div class="page-heading">
      <div>
        <span class="section-en">TRAVEL FINANCE</span>
        <h1>费用管理</h1>
        <p>{{ trip?.name || '旅行项目' }} · {{ trip?.destination || '' }}</p>
      </div>

      <div class="heading-actions">
        <el-button @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回旅行
        </el-button>
        <el-button :icon="Refresh" circle @click="loadData" />
        <el-button type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>
          添加费用
        </el-button>
      </div>
    </div>

    <el-alert
      v-if="errorMessage"
      :title="errorMessage"
      type="error"
      show-icon
      :closable="false"
    >
      <el-button size="small" @click="loadData">重新加载</el-button>
    </el-alert>

    <div v-loading="loading" class="expense-content">
      <template v-if="trip && !errorMessage">

        <!-- 核心统计 -->
        <section class="summary-grid">
          <article class="summary-card blue">
            <div class="summary-icon"><el-icon><Wallet /></el-icon></div>
            <span>旅行总支出</span>
            <strong>{{ money(totalAmount) }}</strong>
            <small>所有有效费用记录</small>
          </article>

          <article class="summary-card green">
            <div class="summary-icon"><el-icon><UserFilled /></el-icon></div>
            <span>平均费用</span>
            <strong>{{ averageAmount === null ? '—' : money(averageAmount) }}</strong>
            <small>按统计接口参与人数计算</small>
          </article>

          <article class="summary-card orange">
            <div class="summary-icon"><el-icon><Tickets /></el-icon></div>
            <span>费用笔数</span>
            <strong>{{ expenseCount }}</strong>
            <small>当前有效记录</small>
          </article>

          <article class="summary-card purple">
            <div class="summary-icon"><el-icon><UserFilled /></el-icon></div>
            <span>分摊参与人数</span>
            <strong>{{ participantCount }}</strong>
            <small>统计接口中的去重人数</small>
          </article>
        </section>

        <!-- 预算 -->
        <section class="budget-panel">
          <div class="panel-heading">
            <div>
              <span class="section-en">BUDGET OVERVIEW</span>
              <h2>旅行预算</h2>
            </div>
            <strong>{{ budget > 0 ? money(budget) : '未设置预算' }}</strong>
          </div>

          <template v-if="budget > 0">
            <div class="budget-numbers">
              <span>已使用 {{ money(totalAmount) }}</span>
              <strong>{{ budgetRate.toFixed(1) }}%</strong>
            </div>

            <el-progress
              :percentage="budgetRate"
              :stroke-width="13"
              :color="budgetRate >= 100 ? '#E56B6B' : '#438CF5'"
              :show-text="false"
            />

           <el-alert
  v-if="budgetWarning === 'over'"
  title="旅行支出已经超过预算"
  :description="`目前超出预算 ${money(totalAmount - budget)}`"
  type="error"
  show-icon
  :closable="false"
/>

<el-alert
  v-else-if="budgetWarning === 'near'"
  title="注意：旅行预算即将用完"
  :description="`已经使用预算的 ${budgetRate.toFixed(1)}%，剩余 ${money(budgetRemaining)}`"
  type="warning"
  show-icon
  :closable="false"
/>

<p v-else-if="budgetWarning === 'normal'">
  剩余预算 {{ money(budgetRemaining) }}
</p>

<p v-else>
  尚未设置旅行预算
</p>
          </template>

          <el-empty
            v-else
            description="尚未设置旅行预算，可在旅行详情中修改预算"
            :image-size="55"
          />
        </section>

        <!-- 图表区域 -->
        <section class="chart-grid">

          <!-- 分类环形图 -->
          <article class="panel chart-panel">
            <div class="panel-heading">
              <div>
                <span class="section-en">EXPENSE CATEGORIES</span>
                <h2>费用类别分布</h2>
              </div>
              <el-icon class="panel-icon"><PieChart /></el-icon>
            </div>

            <div class="donut-layout">
              <div
                class="donut-chart"
                :style="{ background: `conic-gradient(${categoryGradient})` }"
              >
                <div class="donut-center">
                  <small>总支出</small>
                  <strong>{{ money(totalAmount) }}</strong>
                </div>
              </div>

              <div class="category-legend">
                <div
                  v-for="item in categoryData"
                  :key="item.name"
                  class="legend-row"
                >
                  <span
                    class="legend-dot"
                    :style="{ background: item.color }"
                  />
                  <span>{{ item.name }}</span>
                  <strong>{{ money(item.amount) }}</strong>
                </div>
              </div>
            </div>
          </article>

          <!-- 每日趋势 -->
          <article class="panel chart-panel">
            <div class="panel-heading">
              <div>
                <span class="section-en">DAILY EXPENSES</span>
                <h2>每日支出趋势</h2>
              </div>
              <el-icon class="panel-icon"><Calendar /></el-icon>
            </div>

            <div v-if="dailyData.length" class="daily-chart">
              <div
                v-for="item in dailyData"
                :key="item.date"
                class="daily-bar-item"
              >
                <strong>{{ money(item.amount) }}</strong>
                <div class="bar-track">
                  <div
                    class="bar-fill"
                    :style="{ height: `${item.amount / dailyMax * 100}%` }"
                  />
                </div>
                <small>{{ item.label }}</small>
              </div>
            </div>

            <el-empty
              v-else
              description="添加费用后显示每日趋势"
              :image-size="65"
            />
          </article>
        </section>

        <!-- 成员结算 -->
        <section class="panel settlement-panel">
          <div class="panel-heading">
            <div>
              <span class="section-en">MEMBER SETTLEMENT</span>
              <h2>成员付款与分摊</h2>
              <p>实际付款减去应承担金额，得到个人净垫付金额。</p>
            </div>
            <el-icon class="panel-icon"><UserFilled /></el-icon>
          </div>

          <div v-if="memberBalances.length" class="settlement-list">
            <article
              v-for="member in memberBalances"
              :key="member.userId"
              class="settlement-row"
            >
              <div class="member-avatar">
                {{ (member.nickname || member.username).slice(0, 1) }}
              </div>

              <div class="settlement-name">
                <strong>{{ memberName(member.userId) }}</strong>
                <small>{{ member.role === 'OWNER' ? '旅行创建者' : '普通成员' }}</small>
              </div>

              <div class="settlement-amount">
                <span>实际付款</span>
                <strong>{{ money(member.paid) }}</strong>
              </div>

              <div class="settlement-amount">
                <span>应承担</span>
                <strong>{{ money(member.owed) }}</strong>
              </div>

              <div class="settlement-net">
                <span>净垫付</span>
                <strong :class="member.net >= 0 ? 'positive' : 'negative'">
                  {{ member.net > 0 ? '+' : '' }}{{ money(member.net) }}
                </strong>
              </div>
            </article>
          </div>

          <el-empty
            v-else
            description="暂无成员数据"
            :image-size="65"
          />
        </section>

<!-- 自动结算建议 -->
<section class="panel settlement-suggestions-panel">
  <div class="panel-heading">
    <div>
      <span class="section-en">SETTLEMENT PLAN</span>
      <h2>自动结算建议</h2>
      <p>根据实际付款和成员应承担金额，计算最简结算方案。</p>
    </div>
    <el-icon class="panel-icon"><Wallet /></el-icon>
  </div>

  <template v-if="settlementSuggestions.length">
    <div class="settlement-summary">
      <span>建议结算总金额</span>
      <strong>{{ money(settlementTotal) }}</strong>
      <small>建议转账 {{ settlementSuggestions.length }} 笔</small>
    </div>

    <div class="suggestion-list">
      <article
        v-for="(item, index) in settlementSuggestions"
        :key="`${item.fromId}-${item.toId}`"
        class="suggestion-row"
      >
        <div class="suggestion-number">{{ index + 1 }}</div>

        <div class="suggestion-person">
          <strong>{{ item.fromName }}</strong>
          <small>付款方 · 应支付</small>
        </div>

        <div class="suggestion-arrow">
          <el-icon><ArrowLeft /></el-icon>
        </div>

        <div class="suggestion-person receiver">
          <strong>{{ item.toName }}</strong>
          <small>收款方 · 应收取</small>
        </div>

        <strong class="suggestion-amount">
          {{ money(item.amount) }}
        </strong>
      </article>
    </div>

    <el-alert
      title="以上为系统计算的结算建议，不代表已经完成实际付款。"
      type="info"
      :closable="false"
      show-icon
    />
  </template>

  <el-empty
    v-else
    description="目前没有待结算金额，所有成员费用已经平衡。"
    :image-size="65"
  />
</section>

        <!-- 费用列表 -->
        <section class="panel expense-list-panel">
          <div class="panel-heading">
            <div>
              <span class="section-en">TRANSACTION HISTORY</span>
              <h2>费用明细</h2>
              <p>查看、编辑和管理旅行中的每一笔支出。</p>
            </div>

            <el-button type="primary" @click="openCreate">
              <el-icon><Plus /></el-icon>
              新增记录
            </el-button>
          </div>

          <div v-if="sortedExpenses.length" class="expense-list">
            <article
              v-for="item in sortedExpenses"
              :key="item.expenseId"
              class="expense-row"
            >
              <div class="category-icon">
                {{ item.category === '交通' ? '✈'
                  : item.category === '住宿' ? '⌂'
                  : item.category === '餐饮' ? '♨'
                  : item.category === '门票' ? '♢' : '◇' }}
              </div>

              <div class="expense-description">
                <strong>{{ item.notes || item.category }}</strong>
                <span>{{ item.category }} · {{ formatDate(item.expenseDate) }}</span>
                <small>付款人：{{ memberName(item.payerId) }}</small>
              </div>

              <div class="expense-shares">
                <span>{{ item.shares.length }} 人参与分摊</span>
                <small>记录编号 #{{ item.expenseId }}</small>
              </div>

              <strong class="expense-amount">{{ money(item.amount) }}</strong>

              <div class="expense-actions">
                <el-button
                  circle
                  plain
                  size="small"
                  aria-label="编辑费用"
                  @click="openEdit(item)"
                >
                  <el-icon><Edit /></el-icon>
                </el-button>

                <el-button
                  circle
                  plain
                  type="danger"
                  size="small"
                  aria-label="删除费用"
                  :loading="deletingId === item.expenseId"
                  @click="deleteExpense(item)"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </article>
          </div>

          <el-empty
            v-else
            description="还没有费用记录，添加第一笔旅行开支吧"
          >
            <el-button type="primary" @click="openCreate">
              添加第一笔费用
            </el-button>
          </el-empty>
        </section>

      </template>
    </div>

    <!-- 添加和修改费用 -->
    <el-dialog
      v-model="dialogVisible"
      :title="editingExpense ? '修改费用记录' : '添加旅行费用'"
      width="600px"
      destroy-on-close
    >
      <el-form label-position="top" @submit.prevent="saveExpense">

        <el-form-item label="费用金额">
          <el-input
            v-model="form.amount"
            placeholder="请输入金额"
          >
            <template #prepend>¥</template>
          </el-input>
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="费用类别">
              <el-select v-model="form.category" style="width:100%">
                <el-option
                  v-for="category in expenseCategories"
                  :key="category"
                  :label="category"
                  :value="category"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="费用日期">
              <el-date-picker
                v-model="form.expenseDate"
                type="date"
                value-format="YYYY-MM-DD"
                style="width:100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="实际付款人">
          <el-select v-model="form.payerId" style="width:100%">
            <el-option
              v-for="member in members"
              :key="member.userId"
              :label="memberName(member.userId)"
              :value="member.userId"
            />
          </el-select>
        </el-form-item>

<el-form-item label="参与分摊的成员">
  <el-select
    v-model="form.participantIds"
    multiple
    style="width:100%"
    placeholder="请选择分摊成员"
  >
    <el-option
      v-for="member in members"
      :key="member.userId"
      :label="memberName(member.userId)"
      :value="member.userId"
    />
  </el-select>

  <div class="form-tip">
    当前后端采用平均分摊，金额精确到分。
  </div>
</el-form-item>


        <el-form-item label="费用备注">
          <el-input
            v-model="form.notes"
            type="textarea"
            maxlength="500"
            show-word-limit
            :rows="3"
            placeholder="例如：酒店两晚住宿费用"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="saving"
          @click="saveExpense"
        >
          {{ editingExpense ? '保存修改' : '确认添加' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.expense-page {
  max-width: 1200px;
  margin: 0 auto;
  padding-bottom: 40px;
  color: #293f5e;
}

.page-heading,
.panel-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 15px;
}

.page-heading {
  margin-bottom: 24px;
}

.section-en {
  color: #438cf5;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 1.6px;
}

.page-heading h1 {
  margin: 7px 0;
  font-size: 28px;
}

.page-heading p,
.panel-heading p {
  margin: 0;
  color: #8295af;
  font-size: 13px;
}

.heading-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 9px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 15px;
}

.summary-card {
  padding: 19px;
  display: flex;
  flex-direction: column;
  gap: 9px;
  background: white;
  border: 1px solid #e7edf5;
  border-radius: 15px;
}

.summary-icon {
  display: grid;
  width: 37px;
  height: 37px;
  place-items: center;
  border-radius: 10px;
  font-size: 19px;
}

.summary-card > span {
  color: #8295af;
  font-size: 12px;
}

.summary-card strong {
  font-size: 23px;
  font-variant-numeric: tabular-nums;
}

.summary-card small {
  color: #91a2b9;
  font-size: 10px;
}

.blue .summary-icon { color: #438cf5; background: #edf4ff; }
.green .summary-icon { color: #287966; background: #eaf4ef; }
.orange .summary-icon { color: #d18a35; background: #fff4e8; }
.purple .summary-icon { color: #9275d8; background: #f1edff; }

.blue strong { color: #2869bd; }
.green strong { color: #287966; }
.orange strong { color: #d18a35; }
.purple strong { color: #8064d8; }

.panel,
.budget-panel {
  margin-top: 19px;
  padding: 23px;
  background: white;
  border: 1px solid #e7edf5;
  border-radius: 16px;
  box-shadow: 0 5px 18px rgba(41,63,94,.035);
}

.panel-heading {
  margin-bottom: 20px;
}

.panel-heading h2 {
  margin: 7px 0;
  font-size: 19px;
}

.panel-icon {
  color: #438cf5;
  font-size: 23px;
}

.budget-panel > .panel-heading > strong {
  color: #2869bd;
  font-size: 21px;
}

.budget-numbers {
  display: flex;
  justify-content: space-between;
  margin: 20px 0 11px;
  color: #8295af;
  font-size: 12px;
}

.budget-numbers strong {
  color: #438cf5;
}

.budget-panel > p {
  margin: 10px 0 0;
  color: #8295af;
  font-size: 12px;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.chart-panel {
  min-width: 0;
}

.donut-layout {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 30px;
  min-height: 210px;
}

.donut-chart {
  display: grid;
  flex: 0 0 165px;
  width: 165px;
  height: 165px;
  place-items: center;
  border-radius: 50%;
}

.donut-center {
  display: flex;
  width: 112px;
  height: 112px;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 6px;
  background: white;
  border-radius: 50%;
}

.donut-center small {
  color: #8295af;
  font-size: 11px;
}

.donut-center strong {
  color: #293f5e;
  font-size: 15px;
}

.category-legend {
  flex: 1;
  min-width: 150px;
  display: flex;
  flex-direction: column;
  gap: 13px;
}

.legend-row {
  display: grid;
  grid-template-columns: 10px 1fr auto;
  align-items: center;
  gap: 8px;
  font-size: 12px;
}

.legend-dot {
  width: 9px;
  height: 9px;
  border-radius: 50%;
}

.legend-row span:nth-child(2) {
  color: #657d9a;
}

.legend-row strong {
  color: #293f5e;
  font-size: 11px;
}

.daily-chart {
  display: flex;
  height: 220px;
  align-items: flex-end;
  gap: 12px;
  padding: 20px 4px 0;
}

.daily-bar-item {
  display: flex;
  flex: 1;
  min-width: 0;
  height: 100%;
  align-items: center;
  justify-content: flex-end;
  flex-direction: column;
  gap: 7px;
}

.daily-bar-item > strong {
  color: #8295af;
  font-size: 10px;
  white-space: nowrap;
}

.bar-track {
  display: flex;
  width: min(100%, 35px);
  height: 130px;
  align-items: flex-end;
  overflow: hidden;
  background: #edf4ff;
  border-radius: 8px 8px 3px 3px;
}

.bar-fill {
  width: 100%;
  min-height: 3px;
  background: linear-gradient(180deg, #438cf5, #287966);
  border-radius: 7px 7px 2px 2px;
}

.daily-bar-item small {
  color: #8295af;
  font-size: 10px;
}

.settlement-row {
  display: grid;
  grid-template-columns: 42px minmax(100px, 1fr) repeat(3, minmax(90px, auto));
  align-items: center;
  gap: 15px;
  padding: 17px 0;
  border-bottom: 1px solid #edf1f6;
}

.settlement-row:last-child {
  border-bottom: 0;
}

.member-avatar {
  display: grid;
  width: 40px;
  height: 40px;
  place-items: center;
  color: white;
  background: #287966;
  border-radius: 50%;
  font-weight: 700;
}

.settlement-name,
.settlement-amount,
.settlement-net {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.settlement-name strong {
  color: #293f5e;
  font-size: 13px;
}

.settlement-name small,
.settlement-amount span,
.settlement-net span {
  color: #8295af;
  font-size: 11px;
}

.settlement-amount strong {
  color: #526984;
  font-size: 13px;
}

.settlement-net strong {
  font-size: 14px;
}

.positive { color: #287966; }
.negative { color: #d18a35; }

.expense-list {
  display: flex;
  flex-direction: column;
}

.expense-row {
  display: grid;
  grid-template-columns: 42px minmax(120px, 1fr) minmax(90px, auto) auto auto;
  align-items: center;
  gap: 15px;
  padding: 17px 0;
  border-bottom: 1px solid #edf1f6;
}

.expense-row:last-child {
  border-bottom: 0;
}

.category-icon {
  display: grid;
  width: 40px;
  height: 40px;
  place-items: center;
  color: #287966;
  background: #eaf4ef;
  border-radius: 12px;
  font-size: 19px;
}

.expense-description,
.expense-shares {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.expense-description strong {
  color: #293f5e;
  font-size: 13px;
}

.expense-description span,
.expense-description small,
.expense-shares span,
.expense-shares small {
  color: #8295af;
  font-size: 10px;
}

.expense-amount {
  color: #2869bd;
  font-size: 15px;
  white-space: nowrap;
}

.expense-actions {
  display: flex;
  gap: 4px;
}

.form-tip {
  margin-top: 7px;
  color: #8295af;
  font-size: 11px;
}

.settlement-suggestions-panel {
  border-top: 3px solid #287966;
}

.settlement-summary {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 20px;
  background: #eaf4ef;
  border-radius: 12px;
}

.settlement-summary span,
.settlement-summary small {
  color: #477969;
  font-size: 12px;
}

.settlement-summary strong {
  color: #287966;
  font-size: 28px;
  font-variant-numeric: tabular-nums;
}

.suggestion-list {
  margin: 12px 0 18px;
}

.suggestion-row {
  display: grid;
  grid-template-columns: 30px minmax(75px, 1fr) 25px minmax(75px, 1fr) auto;
  align-items: center;
  gap: 12px;
  padding: 17px 0;
  border-bottom: 1px solid #edf1f6;
}

.suggestion-number {
  display: grid;
  width: 27px;
  height: 27px;
  place-items: center;
  color: #287966;
  background: #eaf4ef;
  border-radius: 50%;
  font-size: 12px;
  font-weight: 700;
}

.suggestion-person {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 5px;
}

.suggestion-person strong {
  color: #293f5e;
  font-size: 13px;
  overflow-wrap: anywhere;
}

.suggestion-person small {
  color: #8295af;
  font-size: 10px;
}

.suggestion-arrow {
  color: #287966;
  font-size: 17px;
  transform: rotate(180deg);
}

.suggestion-amount {
  color: #287966;
  font-size: 16px;
  white-space: nowrap;
  font-variant-numeric: tabular-nums;
}

@media(max-width: 600px) {
  .suggestion-row {
    grid-template-columns: 26px 1fr 20px 1fr;
    gap: 7px;
  }

  .suggestion-amount {
    grid-column: 2 / -1;
    text-align: right;
  }
}

@media(max-width: 1000px) {
  .summary-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .chart-grid {
    grid-template-columns: 1fr;
  }
}

@media(max-width: 700px) {
  .page-heading {
    align-items: flex-start;
    flex-direction: column;
  }

  .heading-actions {
    width: 100%;
  }

  .settlement-row {
    grid-template-columns: 42px 1fr 1fr;
  }

  .settlement-net {
    grid-column: 2 / -1;
  }

  .expense-row {
    grid-template-columns: 40px minmax(0, 1fr) auto;
  }

  .expense-shares {
    display: none;
  }

  .expense-amount {
    grid-column: 2;
  }

  .expense-actions {
    grid-column: 3;
    grid-row: 1 / 3;
  }
}
</style>
