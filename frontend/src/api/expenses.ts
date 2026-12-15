
import request from '../utils/request'

/**
 * 后端费用类别
 * 必须与 ExpenseRequest.java 保持一致
 */
export const expenseCategories = [
  '交通',
  '住宿',
  '餐饮',
  '门票',
  '其他'
] as const

export type ExpenseCategory = typeof expenseCategories[number]

/**
 * 单个成员的费用分摊
 * 对应 ExpenseShareView
 */
export interface ExpenseShare {
  participantId: number
  shareAmount: number | string
}

/**
 * 费用记录
 * 对应 ExpenseView
 */
export interface Expense {
  expenseId: number
  tripId: number
  recorderId: number
  payerId: number
  amount: number | string
  category: ExpenseCategory
  expenseDate: string
  notes: string | null
  shares: ExpenseShare[]
}

/**
 * 新增和修改费用的请求参数
 * 对应 ExpenseRequest
 */
export interface ExpenseRequest {
  payerId: number
  amount: number
  category: ExpenseCategory
  expenseDate: string
  notes?: string
  participantIds: number[]
}

/**
 * 费用统计
 * 对应 ExpenseStatistics
 */
export interface ExpenseStatistics {
  totalAmount: number | string
  averageAmount: number | string | null
  participantCount: number
  categoryTotals: Record<string, number | string>
}

interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

/**
 * 旅行费用 API
 */
export const expensesApi = {

  /**
   * 获取旅行全部费用
   */
  async list(tripId: number | string): Promise<Expense[]> {
    const response = await request.get<ApiResponse<Expense[]>>(
      `/trips/${tripId}/expenses`
    )

    return response.data.data
  },

  /**
   * 获取费用统计
   */
  async statistics(
    tripId: number | string
  ): Promise<ExpenseStatistics> {
    const response = await request.get<ApiResponse<ExpenseStatistics>>(
      `/trips/${tripId}/expenses/statistics`
    )

    return response.data.data
  },

  /**
   * 新增费用
   */
  async create(
    tripId: number | string,
    data: ExpenseRequest
  ): Promise<Expense> {
    const response = await request.post<ApiResponse<Expense>>(
      `/trips/${tripId}/expenses`,
      data
    )

    return response.data.data
  },

  /**
   * 修改费用
   */
  async update(
    tripId: number | string,
    expenseId: number,
    data: ExpenseRequest
  ): Promise<Expense> {
    const response = await request.put<ApiResponse<Expense>>(
      `/trips/${tripId}/expenses/${expenseId}`,
      data
    )

    return response.data.data
  },

  /**
   * 删除费用（后端软删除）
   */
  async delete(
    tripId: number | string,
    expenseId: number
  ): Promise<void> {
    await request.delete<ApiResponse<null>>(
      `/trips/${tripId}/expenses/${expenseId}`
    )
  }
}
