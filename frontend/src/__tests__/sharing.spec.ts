import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { expect, it, vi } from 'vitest'
import { sharing } from '../api/sharing'
import SharedTripView from '../views/sharing/SharedTripView.vue'

it('reads only a validated public trip and clears it on an invalid link', async () => {
  const router = createRouter({ history: createMemoryHistory(), routes: [{ path: '/share/:token', component: SharedTripView }] })
  const validate = vi.spyOn(sharing, 'validate').mockResolvedValueOnce({ valid: true, message: '' }).mockResolvedValueOnce({ valid: false, message: '已撤销' })
  const read = vi.spyOn(sharing, 'view').mockResolvedValue({ tripName: '北京旅行', startDate: '2026-12-12', endDate: '2026-12-13',
    itinerary: [{ itemId: 1, name: '公园散步', activityDate: '2026-12-12', startTime: '09:00', endTime: '10:00', locationName: '北海公园', locationAddress: null }] })
  try {
    await router.push('/share/valid')
    const page = mount(SharedTripView, { global: { plugins: [router] } })
    await flushPromises()
    expect(page.text()).toContain('北海公园')
    expect(page.findAll('button').map(button => button.text())).toEqual(['打印行程'])
    await router.push('/share/revoked')
    await flushPromises()
    expect(page.text()).toContain('已撤销')
    expect(page.text()).not.toContain('北京旅行')
    expect(read).toHaveBeenCalledTimes(1)
    page.unmount()
  } finally { validate.mockRestore(); read.mockRestore() }
})
