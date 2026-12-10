
import axios from 'axios'

const request = axios.create({
  // 后端 API 地址，后续与 Spring Boot 对接
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',

  // 请求超时时间
  timeout: 10000,

  // 默认请求格式
  headers: {
    'Content-Type': 'application/json'
  }
})

export default request
