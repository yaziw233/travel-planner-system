import { flushPromises, mount } from '@vue/test-utils'
import { createPinia } from 'pinia'
import { createMemoryHistory, createRouter } from 'vue-router'
import { afterEach, expect, it, vi } from 'vitest'
import App from '../App.vue'
import AuthView from '../views/account/AuthView.vue'
import ProfileView from '../views/account/ProfileView.vue'
import request from '../utils/request'

const originalAdapter = request.defaults.adapter
afterEach(() => { request.defaults.adapter = originalAdapter })

it('registers, signs in, edits only changed fields and signs out through the account pages', async () => {
  const profile = { userId: 1, username: 'traveler', nickname: null, email: null, phone: null, systemRole: 'USER' }
  const adapter = vi.fn(async (config) => ({
    config, status: config.url === '/auth/register' ? 201 : 200, statusText: '', headers: {},
    data: { code: 0, message: 'ok', data: { ...profile, ...JSON.parse(config.data || '{}') } },
  }))
  request.defaults.adapter = adapter
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', component: App },
      { path: '/login', name: 'login', component: AuthView, props: { mode: 'login' } },
      { path: '/register', name: 'register', component: AuthView, props: { mode: 'register' } },
      { path: '/app/profile', component: ProfileView },
    ],
  })
  await router.push('/register?next=profile')
  const wrapper = mount(App, { global: { plugins: [createPinia(), router] } })
  async function submit() {
    await wrapper.get('form').trigger('submit')
    await flushPromises()
  }
  await wrapper.get('input[autocomplete=username]').setValue('traveler')
  for (const field of wrapper.findAll('input[type=password]')) await field.setValue('travel-test')
  await submit()
  expect(router.currentRoute.value.name).toBe('login')
  expect(wrapper.get('input[type=password]').element).toHaveProperty('value', '')
  await wrapper.get('input[type=password]').setValue('travel-test')
  await submit()
  await wrapper.get('input[autocomplete=nickname]').setValue('旅人')
  await submit()
  expect(adapter.mock.calls.map(([config]) => config.url)).toEqual([
    '/auth/register', '/auth/login', '/auth/me', '/users/me',
  ])
  expect(JSON.parse(adapter.mock.calls[3]![0].data)).toEqual({ nickname: '旅人' })
  await wrapper.get('.account-secondary').trigger('click')
  await flushPromises()
  expect(adapter).toHaveBeenLastCalledWith(expect.objectContaining({ url: '/auth/logout' }))
  expect(router.currentRoute.value.name).toBe('login')
  wrapper.unmount()
})
