
import axios from 'axios'

const request = axios.create({
  // 通过 Vite 代理访问 Spring Boot
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',

  timeout: 10000,

  // 支持后端 Cookie Session
  withCredentials: true,

  headers: {
    'Content-Type': 'application/json'
  }
})

export default request
