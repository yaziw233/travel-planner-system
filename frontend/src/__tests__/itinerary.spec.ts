import { mount, flushPromises } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { createPinia } from 'pinia'
import { expect, it, vi } from 'vitest'
import { loadScheduleDay, loadScheduleTrip } from '../api/itinerary'
import ItineraryView from '../views/itinerary/ItineraryView.vue'

vi.mock('../api/itinerary', () => ({ loadScheduleDay: vi.fn(), loadScheduleTrip: vi.fn(), listScheduleTrips: vi.fn() }))

it('opens the first day and replaces its activities when another date is selected', async () => {
  const dates = ['2026-12-11', '2026-12-12']
  vi.mocked(loadScheduleTrip).mockResolvedValue({ tripId: 3, name: '北京周末', startDate: dates[0]!, endDate: dates[1]!, destination: '北京' })
  vi.mocked(loadScheduleDay).mockImplementation(async (_, date) => ({
    tripId: 3, dates, activityDate: date || dates[0]!,
    items: date ? [] : [{ itemId: 5, activityDate: dates[0]!, version: 2, poiId: null, latitude: null, longitude: null, name: '北海散步', startTime: '09:00', endTime: '10:00', activityType: '游览', locationName: '北海公园', locationAddress: null, notes: '南门集合' }],
  }))
  const router = createRouter({ history: createMemoryHistory(), routes: [
    { path: '/app/itinerary/:id?', name: 'itinerary', component: ItineraryView },
  ] })
  await router.push('/app/itinerary/3')
  const view = mount(ItineraryView, { global: { plugins: [router, createPinia()] } })
  await flushPromises()
  expect(view.get('article').text()).toContain('南门集合')
  await view.get('nav button:last-child').trigger('click')
  await flushPromises()
  expect(loadScheduleDay).toHaveBeenLastCalledWith('3', dates[1])
  expect(router.currentRoute.value.query.date).toBe(dates[1])
  expect(view.text()).toContain('当天暂无活动')
  expect(view.text()).not.toContain('北海散步')
  view.unmount()
})
