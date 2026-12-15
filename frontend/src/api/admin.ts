
import request from '../utils/request'

// ==================== 操作日志 ====================

export interface OperationLog {
  logId: number
  operatorId: number
  operatorUsername: string
  tripId: number | null
  actionType: string
  targetType: string
  targetId: number
  beforeData: string | null
  afterData: string | null
  createdAt: string
}

export interface OperationLogPage {
  records: OperationLog[]
  total: number
  page: number
  pageSize: number
}

export interface OperationLogQuery {
  page: number
  pageSize: number
  keyword?: string
  actionType?: string
  targetType?: string
  startTime?: string
  endTime?: string
}

// ==================== 景点管理 ====================

export interface AdminPoi {
  poiId: number
  name: string
  city: string
  category: string
  address: string | null
  latitude: number | null
  longitude: number | null
  intro: string | null
  suggestedDuration: number | null
  status: string
}

export interface AdminPoiPayload {
  name: string
  city: string
  category: string
  address: string | null
  latitude: number | null
  longitude: number | null
  intro: string | null
  suggestedDuration: number | null
}

export interface AdminPoiQuery {
  keyword?: string
  city?: string
  category?: string
  status?: string
}

// ==================== 系统权限 ====================

export interface TripCreationPermission {
  enabled: boolean
}

// ==================== 通用响应 ====================

interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

// ==================== 操作日志 API ====================

export const adminApi = {
  async getOperationLogs(
    params: OperationLogQuery
  ): Promise<OperationLogPage> {
    const response = await request.get<ApiResponse<OperationLogPage>>(
      '/admin/operation-logs',
      { params }
    )

    return response.data.data
  }
}

// ==================== 景点管理 API ====================

export const adminPoiApi = {
  async list(params: AdminPoiQuery = {}): Promise<AdminPoi[]> {
    const response = await request.get<ApiResponse<AdminPoi[]>>(
      '/admin/pois',
      { params }
    )

    return response.data.data
  },

  async create(data: AdminPoiPayload): Promise<AdminPoi> {
    const response = await request.post<ApiResponse<AdminPoi>>(
      '/admin/pois',
      data
    )

    return response.data.data
  },

  async update(
    poiId: number,
    data: AdminPoiPayload
  ): Promise<AdminPoi> {
    const response = await request.put<ApiResponse<AdminPoi>>(
      `/admin/pois/${poiId}`,
      data
    )

    return response.data.data
  },

  async changeStatus(
    poiId: number,
    status: 'ACTIVE' | 'INACTIVE'
  ): Promise<AdminPoi> {
    const response = await request.patch<ApiResponse<AdminPoi>>(
      `/admin/pois/${poiId}/status`,
      { status }
    )

    return response.data.data
  }
}

// ==================== 系统权限 API ====================

export const adminSettingsApi = {
  async getTripCreationPermission(): Promise<TripCreationPermission> {
    const response = await request.get<ApiResponse<TripCreationPermission>>(
      '/admin/system-settings/trip-creation'
    )

    return response.data.data
  },

  async updateTripCreationPermission(
    enabled: boolean
  ): Promise<TripCreationPermission> {
    const response = await request.patch<ApiResponse<TripCreationPermission>>(
      '/admin/system-settings/trip-creation',
      { enabled }
    )

    return response.data.data
  }
}
