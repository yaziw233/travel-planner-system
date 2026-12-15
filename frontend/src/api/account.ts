import { isAxiosError } from 'axios'
import request from '../utils/request'

export interface Profile {
  userId: number
  username: string
  nickname: string | null
  email: string | null
  phone: string | null
  systemRole: string
}

interface Reply<T> { code: number; message: string; data: T }
interface Credentials { username: string; password: string }
export type ProfileChanges = Partial<Record<'nickname' | 'email' | 'phone', string>>

export const account = {
  async register(body: Credentials & { email?: string }) {
    await request.post('/auth/register', body)
  },
  async login(body: Credentials) {
    return (await request.post<Reply<Profile>>('/auth/login', body)).data.data
  },
  async current() {
    return (await request.get<Reply<Profile>>('/auth/me')).data.data
  },
  async update(body: ProfileChanges) {
    return (await request.patch<Reply<Profile>>('/users/me', body)).data.data
  },
  async logout() {
    await request.post('/auth/logout')
  },
}

export function expired(error: unknown) {
  return isAxiosError(error) && error.response?.status === 401
}

export function accountError(error: unknown) {
  if (isAxiosError(error)) {
    const message = error.response?.data?.message
    if (typeof message === 'string' && message) return message
    if (error.response?.status === 403) return '当前账号没有操作权限'
  }
  return '暂时无法连接账号服务，请稍后重试。'
}
