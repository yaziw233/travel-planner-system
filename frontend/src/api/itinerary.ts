import request from '../utils/request'

export interface ScheduleTrip {
  creatorId?: number
  tripId: number
  name: string
  destination: string
  startDate: string
  endDate: string
}
export interface Activity {
  version: number
  activityDate: string
  poiId: number | null
  latitude: number | null
  longitude: number | null
  itemId: number
  name: string
  startTime: string
  endTime: string
  activityType: string | null
  locationName: string | null
  locationAddress: string | null
  notes: string | null
}
export type ActivityInput = Omit<Activity, 'itemId' | 'version' | 'latitude' | 'longitude'>

export async function saveActivity(tripId: string, input: ActivityInput, previous?: Activity) {
  const url = `/trips/${tripId}/items`
  if (previous) await request.put(`${url}/${previous.itemId}`, { ...input, version: previous.version })
  else await request.post(url, input)
}

export async function removeActivity(tripId: string, item: Activity) {
  await request.delete(`/trips/${tripId}/items/${item.itemId}`, { params: { version: item.version } })
}
export interface ScheduleDay {
  tripId: number
  activityDate: string
  dates: string[]
  items: Activity[]
}

export async function listScheduleTrips() {
  return (await request.get<{ data: ScheduleTrip[] }>('/trips')).data.data
}
export async function loadScheduleTrip(id: string) {
  return (await request.get<{ data: ScheduleTrip }>(`/trips/${id}`)).data.data
}
export async function loadScheduleDay(id: string, date?: string) {
  return (await request.get<{ data: ScheduleDay }>(`/trips/${id}/itinerary`, { params: { date } })).data.data
}
