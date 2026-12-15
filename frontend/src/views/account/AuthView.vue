<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { account, accountError } from '../../api/account'
import { useAccountStore } from '../../stores/account'
import './account.css'
import DestinationCover from './DestinationCover.vue'

const props = defineProps<{ mode: 'login' | 'register' }>()
const register = computed(() => props.mode === 'register')
const route = useRoute()
const router = useRouter()
const store = useAccountStore()
const username = ref('')
const password = ref('')
const email = ref('')
const confirm = ref('')
const visible = ref(false)
const busy = ref(false)
const error = ref('')
const notice = ref('')
watch(() => props.mode, () => {
  password.value = confirm.value = email.value = error.value = notice.value = ''
  visible.value = false
})

async function submit() {
  if (busy.value) return
  error.value = ''
  if (!password.value.trim() || new TextEncoder().encode(password.value).length > 72) {
    error.value = '密码不能为空，且 UTF-8 长度最多为 72 字节。'
    return
  }
  if (register.value && password.value !== confirm.value) {
    error.value = '两次输入的密码不一致。'
    return
  }
  busy.value = true
  try {
    const body = { username: username.value, password: password.value }
    if (register.value) {
      await account.register({ ...body, email: email.value.trim() || undefined })
      await router.replace({ name: 'login', query: route.query })
      notice.value = '注册成功，请使用新账号登录。'
    } else {
      store.profile = await account.login(body)
     const next = route.query.next

const returnPage =
  typeof next === 'string' &&
  (
    /^\/app\/(?:pois(?:\/\d+)?|favorites|itinerary(?:\/\d+)?)(?:\?|$)/.test(next) ||
    /^\/join\?token=[A-Za-z0-9_-]+$/.test(next)
  )

await router.replace(
  returnPage
    ? next
    : next === 'profile'
      ? '/app/profile'
      : '/app/dashboard'
)
    }
  } catch (cause) {
    error.value = accountError(cause)
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <main class="account-page">
    <div class="account-shell">
      <DestinationCover :key="mode" />
      <section class="account-panel">
        <RouterLink class="account-back" to="/">← 返回首页</RouterLink>
        <h1>{{ register ? '创建账号' : '欢迎回来' }}</h1>
        <p>{{ register ? '注册旅途同行，开始规划你的第一段旅程。' : '登录旅途同行，继续你的旅行计划。' }}</p>
        <form @submit.prevent="submit">
          <fieldset :disabled="busy">
            <label>用户名<input v-model="username" autocomplete="username" required maxlength="50" pattern="\S+" title="用户名不能包含空格" /></label>
            <label v-if="register">邮箱（选填）<input v-model="email" type="email" autocomplete="email" maxlength="254" /></label>
            <label>密码<span class="account-password"><input v-model="password" :type="visible ? 'text' : 'password'" :autocomplete="register ? 'new-password' : 'current-password'" required maxlength="72" /><button type="button" :aria-pressed="visible" @click="visible = !visible">{{ visible ? '隐藏' : '显示' }}</button></span></label>
            <label v-if="register">确认密码<input v-model="confirm" :type="visible ? 'text' : 'password'" autocomplete="new-password" required maxlength="72" /></label>
            <p v-if="error" class="account-error" role="alert">{{ error }}</p>
            <p v-if="notice" role="status">{{ notice }}</p>
            <button class="account-primary">{{ busy ? '提交中…' : register ? '创建账号' : '登录' }}</button>
          </fieldset>
        </form>
        <p class="account-switch">{{ register ? '已有账号？' : '还没有账号？' }}
          <RouterLink v-if="!busy" :to="{ name: register ? 'login' : 'register', query: route.query }">{{ register ? '去登录' : '立即注册' }}</RouterLink>
        </p>
      </section>
    </div>
  </main>
</template>
