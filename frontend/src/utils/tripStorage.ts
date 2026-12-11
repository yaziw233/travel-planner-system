
export interface Trip {
  id: string
  name: string
  destination: string
  startDate: string
  endDate: string
  people: number
  description: string
  createdAt: string
}

const STORAGE_KEY = 'travel-planner-trips'

// 获取所有旅行
export function getTrips(): Trip[] {
  try {
    const data = localStorage.getItem(STORAGE_KEY)
    return data ? JSON.parse(data) as Trip[] : []
  } catch {
    return []
  }
}

// 保存所有旅行
export function saveTrips(trips: Trip[]): void {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(trips))
}

// 创建旅行
export function createTrip(
  data: Omit<Trip, 'id' | 'createdAt'>
): Trip {
  const trips = getTrips()

  const trip: Trip = {
    ...data,
    id: crypto.randomUUID(),
    createdAt: new Date().toISOString()
  }

  trips.unshift(trip)
  saveTrips(trips)

  return trip
}

// 根据 ID 获取旅行
export function getTripById(id: string): Trip | undefined {
  return getTrips().find(trip => trip.id === id)
}

// 删除旅行
export function deleteTrip(id: string): void {
  const trips = getTrips().filter(trip => trip.id !== id)
  saveTrips(trips)
}
