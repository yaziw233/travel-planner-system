
import request from '../utils/request'

/**
 * 旅行成员信息
 * 对应后端 TripMemberView
 */
export interface TripMember {
  memberId: number
  userId: number
  username: string
  nickname: string | null
  role: 'OWNER' | 'MEMBER'
  canEditItinerary: boolean
  joinedAt: string
}

/**
 * 创建邀请后的返回信息
 * 对应后端 InviteCreated
 */
export interface InviteCreated {
  inviteId: number
  tripId: number
  token: string
  invitePath: string
  expiresAt: string
}

/**
 * 邀请验证信息
 * 对应后端 InviteInfo
 */
export interface InviteInfo {
  tripId: number
  tripName: string | null
  destination: string | null
  expiresAt: string
  valid: boolean
  message: string
}

interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

/**
 * 旅行成员管理 API
 */
export const membersApi = {
  /**
   * 获取旅行成员列表
   */
  async list(tripId: number | string): Promise<TripMember[]> {
    const response = await request.get<ApiResponse<TripMember[]>>(
      `/trips/${tripId}/members`
    )

    return response.data.data
  },

  /**
   * 创建旅行邀请
   */
  async createInvite(
    tripId: number | string
  ): Promise<InviteCreated> {
    const response = await request.post<ApiResponse<InviteCreated>>(
      `/trips/${tripId}/invites`
    )

    return response.data.data
  },

  /**
   * 验证邀请链接
   */
  async verifyInvite(token: string): Promise<InviteInfo> {
    const response = await request.get<ApiResponse<InviteInfo>>(
      `/invites/${encodeURIComponent(token)}`
    )

    return response.data.data
  },

  /**
   * 接受旅行邀请
   */
  async joinInvite(token: string): Promise<TripMember> {
    const response = await request.post<ApiResponse<TripMember>>(
      `/invites/${encodeURIComponent(token)}/join`
    )

    return response.data.data
  },

  /**
   * 修改普通成员的行程编辑权限
   */
  async setItineraryPermission(
    tripId: number | string,
    userId: number | string,
    canEditItinerary: boolean
  ): Promise<TripMember> {
    const response = await request.patch<ApiResponse<TripMember>>(
      `/trips/${tripId}/members/${userId}/itinerary-permission`,
      { canEditItinerary }
    )

    return response.data.data
  },

  /**
   * 移除旅行成员
   */
  async remove(
    tripId: number | string,
    userId: number | string
  ): Promise<void> {
    await request.delete<ApiResponse<null>>(
      `/trips/${tripId}/members/${userId}`
    )
  }
}
