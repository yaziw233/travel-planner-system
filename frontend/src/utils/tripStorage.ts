
export interface Trip {
  id: string
  name: string
  destination: string
  startDate: string
  endDate: string
  people: number
  description: string
  createdAt: string

  // 以下为扩展字段，兼容之前保存的旅行数据
  budget?: number
  coverImage?: string
  archived?: boolean
  role?: 'owner' | 'member'
}

const STORAGE_KEY = 'travel-planner-trips'

// 获取所有旅行
export function getTrips(): Trip[] {
  try {
    const data = localStorage.getItem(STORAGE_KEY)

    if (!data) return []

    const trips = JSON.parse(data)

    if (!Array.isArray(trips)) return []

    return trips.map((trip: Trip) => ({
      ...trip,
      archived: trip.archived ?? false
    }))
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
    createdAt: new Date().toISOString(),
    archived: false
  }

  trips.unshift(trip)
  saveTrips(trips)

  return trip
}

// 根据 ID 获取旅行
export function getTripById(id: string): Trip | undefined {
  return getTrips().find(trip => trip.id === id)
}

// 更新旅行

export function updateTrip(
  id: string,
  updates: Partial<Omit<Trip, 'id' | 'createdAt'>>
): Trip | undefined {
  const trips = getTrips()
  const index = trips.findIndex(trip => trip.id === id)

  if (index === -1) return undefined

  const currentTrip = trips[index]

  // 确保目标旅行项目确实存在
  if (!currentTrip) return undefined

  trips[index] = {
    ...currentTrip,
    ...updates
  }

  saveTrips(trips)

  return trips[index]
}


// 归档旅行
export function archiveTrip(id: string): void {
  updateTrip(id, { archived: true })
}

// 恢复已归档旅行
export function restoreTrip(id: string): void {
  updateTrip(id, { archived: false })
}

// 删除旅行（保留原有接口，兼容其他页面）
export function deleteTrip(id: string): void {
  const trips = getTrips().filter(trip => trip.id !== id)
  saveTrips(trips)
}
