import request from '../utils/request'

export interface Poi {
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

export interface PoiFilters { keyword: string; city: string; category: string }
const favorites = '/users/me/favorites'

export const pois = {
  async search(params: PoiFilters) {
    return (await request.get<{ data: Poi[] }>('/pois', { params })).data.data
  },
  async detail(id: string) {
    return (await request.get<{ data: Poi }>(`/pois/${id}`)).data.data
  },
  async favorites() {
    return (await request.get<{ data: Poi[] }>(favorites)).data.data
  },
  async favorite(id: number, save: boolean) {
    const url = `${favorites}/${id}`
    if (save) await request.put(url)
    else await request.delete(url)
  },
}
