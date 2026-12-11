
import { createApp } from 'vue'
import { createPinia } from 'pinia'

import './assets/main.css'

import App from './App.vue'
import router from './router'

const app = createApp(App)

// 全局状态管理
app.use(createPinia())

// 路由管理
app.use(router)


// 挂载应用
app.mount('#app')

