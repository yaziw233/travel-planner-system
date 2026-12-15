
import request from '../utils/request'

export type AdminUserStatus = 'ACTIVE' | 'DISABLED'

export interface AdminUser {
  userId: number
  username: string
  nickname: string | null
  email: string | null
  phone: string | null
  status: AdminUserStatus
  systemRole: string
  createdAt: string
  updatedAt: string
}

export interface AdminUserPage {
  records: AdminUser[]
  total: number
  page: number
  pageSize: number
}

export interface AdminUserQuery {
  page: number
  pageSize: number
  keyword?: string
  status?: AdminUserStatus
}

interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export const adminUsersApi = {
  async list(params: AdminUserQuery): Promise<AdminUserPage> {
    const response = await request.get<ApiResponse<AdminUserPage>>(
      '/admin/users',
      { params }
    )
    return response.data.data
  },

  async updateStatus(
    userId: number,
    status: AdminUserStatus
  ): Promise<AdminUser> {
    const response = await request.patch<ApiResponse<AdminUser>>(
      `/admin/users/${userId}/status`,
      { status }
    )
    return response.data.data
  }
}
