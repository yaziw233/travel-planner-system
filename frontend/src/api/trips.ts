
import request from '../utils/request'

export interface Trip {
  tripId: number | string
  creatorId: number | string
  name: string
  destination: string
  startDate: string
  endDate: string
  plannedPeople: number
  description: string | null
  coverImage: string | null
  budget: number | string | null
  status: 'ACTIVE' | 'ARCHIVED' | 'DELETED' | string
  createdAt: string
  updatedAt: string
}

export interface TripRequest {
  name: string
  destination: string
  startDate: string
  endDate: string
  plannedPeople: number
  description?: string
  coverImage?: string | null
  budget?: number | null
}

export interface TripCreationPermission {
  enabled: boolean
  admin: boolean
  allowed: boolean
}

interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export type TripStatus = 'ACTIVE' | 'ARCHIVED'

export const tripsApi = {

  async list(
    status: TripStatus = 'ACTIVE',
    keyword?: string
  ): Promise<Trip[]> {
    const response = await request.get<ApiResponse<Trip[]>>(
      '/trips',
      {
        params: {
          status,
          ...(keyword?.trim()
            ? { keyword: keyword.trim() }
            : {})
        }
      }
    )

    return response.data.data
  },

  async get(
    tripId: number | string
  ): Promise<Trip> {
    const response = await request.get<ApiResponse<Trip>>(
      `/trips/${tripId}`
    )

    return response.data.data
  },

  async getCreationPermission(): Promise<TripCreationPermission> {
    const response =
      await request.get<ApiResponse<TripCreationPermission>>(
        '/trips/creation-permission'
      )

    return response.data.data
  },

  async create(data: TripRequest): Promise<Trip> {
    const response = await request.post<ApiResponse<Trip>>(
      '/trips',
      data
    )

    return response.data.data
  },

  async update(
    tripId: number | string,
    data: TripRequest
  ): Promise<Trip> {
    const response = await request.put<ApiResponse<Trip>>(
      `/trips/${tripId}`,
      data
    )

    return response.data.data
  },

  async archive(
    tripId: number | string
  ): Promise<Trip> {
    const response = await request.patch<ApiResponse<Trip>>(
      `/trips/${tripId}/archive`
    )

    return response.data.data
  },

  async delete(
    tripId: number | string
  ): Promise<void> {
    await request.delete<ApiResponse<null>>(
      `/trips/${tripId}`
    )
  }
}
