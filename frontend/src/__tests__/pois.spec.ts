import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { createPinia } from 'pinia'
import { afterEach, expect, it, vi } from 'vitest'
import PoiView from '../views/pois/PoiView.vue'
import request from '../utils/request'

const original = request.defaults.adapter
afterEach(() => { request.defaults.adapter = original })

it('filters the catalog and persists a favorite across the detail and collection pages', async () => {
  const poi = { poiId: 12, name: '北海公园', city: '北京', category: '公园', suggestedDuration: 90 }
  let favorite = false
  const adapter = vi.fn(async config => {
    let data
    if (config.url === '/pois') data = [poi]
    else if (config.url === '/pois/12') data = poi
    else if (config.url === '/users/me/favorites') data = favorite ? [poi] : []
    else if (config.url === '/users/me/favorites/12') favorite = config.method === 'put'
    else throw new Error('Unexpected request')
    return { config, status: 200, statusText: 'ok', headers: {}, data: { code: 0, data } }
  })
  request.defaults.adapter = adapter
  const router = createRouter({ history: createMemoryHistory(), routes: [
    { path: '/app/pois', name: 'pois', component: PoiView },
    { path: '/app/pois/:poiId', name: 'poi-detail', component: PoiView },
    { path: '/app/favorites', name: 'favorites', component: PoiView },
  ] })
  await router.push('/app/pois')
  const wrapper = mount(PoiView, { global: { plugins: [router, createPinia()] } })
  await flushPromises()
  const inputs = wrapper.findAll('input')
  await inputs[0]!.setValue('北海')
  await inputs[1]!.setValue('北京')
  await inputs[2]!.setValue('公园')
  await wrapper.get('form').trigger('submit')
  await flushPromises()
  expect(adapter).toHaveBeenCalledWith(expect.objectContaining({
    url: '/pois', params: { keyword: '北海', city: '北京', category: '公园' },
  }))
  await wrapper.get('.poi-card a').trigger('click')
  await flushPromises()
  expect(wrapper.get('dl').text()).toContain('90 分钟')
  await wrapper.get('.poi-detail button').trigger('click')
  await flushPromises()
  expect(favorite).toBe(true)
  await router.push({ name: 'favorites' })
  await flushPromises()
  expect(wrapper.get('.poi-card').text()).toContain('北海公园')
  await wrapper.get('.poi-save').trigger('click')
  await flushPromises()
  expect(favorite).toBe(false)
  expect(wrapper.text()).toContain('还没有收藏的景点')
  wrapper.unmount()
})
