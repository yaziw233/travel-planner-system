import request from '../utils/request'

interface PublicActivity {
  itemId: number
  activityDate: string
  startTime: string
  endTime: string
  name: string
  locationName: string | null
  locationAddress: string | null
}
export interface SharedTrip {
  tripName: string
  startDate: string
  endDate: string
  itinerary: PublicActivity[]
}
export interface ShareLink { linkId: number; token: string; expiresAt: string; sharePath: string }
interface ResponseBody<T> { code: number; data: T; message: string }
export const sharing = {
  async validate(token: string) {
    return (await request.get<ResponseBody<{ valid: boolean; message: string }>>(
      `/shares/${encodeURIComponent(token)}/validate`)).data.data
  },
  async view(token: string) {
    return (await request.get<ResponseBody<SharedTrip>>(`/shares/${encodeURIComponent(token)}`)).data.data
  },
  async create(tripId: string) {
    return (await request.post<ResponseBody<ShareLink>>(`/trips/${tripId}/shares`)).data.data
  },
  async revoke(tripId: string, linkId: number) {
    await request.delete(`/trips/${tripId}/shares/${linkId}`)
  },
}
