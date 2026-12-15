import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, expect, it, vi } from 'vitest'
import { AxiosError } from 'axios'
import request from '../utils/request'
import ActivityEditor from '../views/itinerary/ActivityEditor.vue'
import DayMap from '../views/itinerary/DayMap.vue'
import { saveActivity, removeActivity, type Activity } from '../api/itinerary'

const activity: Activity = {
  itemId: 7, name: '园内散步', activityDate: '2026-12-20', startTime: '10:00', endTime: '11:00',
  activityType: '游览', poiId: 2, locationName: '北海公园', locationAddress: null,
  latitude: 39.92, longitude: 116.39, notes: '', version: 3,
}
afterEach(() => { vi.restoreAllMocks(); vi.unstubAllGlobals() })

it('creates without a version and deletes using the version displayed to the user', async () => {
  const post = vi.spyOn(request, 'post').mockResolvedValue({})
  const del = vi.spyOn(request, 'delete').mockResolvedValue({})
  const input = { name: '休息', activityDate: activity.activityDate, startTime: '12:00', endTime: '12:30',
    activityType: null, poiId: null, locationName: null, locationAddress: null, notes: null }
  await saveActivity('8', input)
  expect(post).toHaveBeenCalledWith('/trips/8/items', input)
  await removeActivity('8', activity)
  expect(del).toHaveBeenCalledWith('/trips/8/items/7', { params: { version: 3 } })
})

it('preserves input and presents a server conflict when editing', async () => {
  vi.spyOn(request, 'get').mockResolvedValue({ data: { data: [] } })
  const conflict = Object.assign(new AxiosError(), { response: { status: 409, data: { message: '活动时间与午餐冲突' } } })
  const put = vi.spyOn(request, 'put').mockRejectedValue(conflict)
  const view = mount(ActivityEditor, { props: { tripId: '8', date: activity.activityDate, dates: [activity.activityDate], item: activity } })
  await view.get('input').setValue('修改后的活动')
  await view.get('form').trigger('submit')
  await flushPromises()
  expect(put).toHaveBeenCalledWith('/trips/8/items/7', expect.objectContaining({ version: 3, name: '修改后的活动' }))
  expect(view.get('[role=alert]').text()).toContain('与午餐冲突')
  expect(view.get('input').element.value).toBe('修改后的活动')
  view.unmount()
})

it('shows located and unlocated activities separately and clears markers when the date changes', async () => {
  vi.stubGlobal('ResizeObserver', class { observe() {} disconnect() {} })
  const view = mount(DayMap, { attachTo: document.body, props: { date: activity.activityDate, activities: [
    activity, { ...activity, itemId: 8, name: '午休', latitude: null, longitude: null },
  ] } })
  expect(view.findAll('.day-map-pin')).toHaveLength(1)
  expect(view.get('.atlas-list button:disabled').text()).toContain('午休')
  await view.get('.atlas-list button').trigger('click')
  expect(view.get('.leaflet-popup-content').text()).toBe('园内散步')
  await view.setProps({ date: '2026-12-21', activities: [] })
  expect(view.findAll('.day-map-pin')).toHaveLength(0)
  expect(view.text()).toContain('当天还没有活动')
  view.unmount()
})
