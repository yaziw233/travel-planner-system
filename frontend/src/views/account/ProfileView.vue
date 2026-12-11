<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { account, accountError, expired, type ProfileChanges } from '../../api/account'
import { useAccountStore } from '../../stores/account'
import './account.css'

const store = useAccountStore()
const router = useRouter()
const fields = ['nickname', 'email', 'phone'] as const
const form = reactive({ nickname: '', email: '', phone: '' })
const changes = computed(() => {
  const patch: ProfileChanges = {}
  for (const field of fields) {
    if (form[field].trim() !== (store.profile?.[field] ?? '')) patch[field] = form[field].trim()
  }
  return patch
})
const busy = ref(false)
const ready = ref(false)
const error = ref('')
const notice = ref('')

function reset() {
  for (const field of fields) form[field] = store.profile?.[field] ?? ''
}
async function perform(action: 'load' | 'save' | 'logout') {
  if (busy.value) return
  busy.value = true
  error.value = notice.value = ''
  try {
    if (action === 'logout') {
      await account.logout()
      store.profile = null
      await router.replace('/login')
      return
    }
    store.profile = action === 'load' ? await account.current() : await account.update(changes.value)
    reset()
    ready.value = true
    if (action === 'save') notice.value = '个人信息已保存。'
  } catch (cause) {
    if (expired(cause)) {
      store.profile = null
      await router.replace({ name: 'login', query: { next: 'profile' } })
    } else error.value = accountError(cause)
  } finally {
    busy.value = false
  }
}
onMounted(() => perform('load'))
</script>

<template>
  <section class="account-profile">
    <header class="profile-banner"><div class="profile-monogram">{{ (store.profile?.nickname || store.profile?.username || '旅').slice(0, 1) }}</div>
      <div><h1>个人信息</h1><span>{{ store.profile?.username }}</span></div>
    </header>
    <div class="account-panel">
      <p v-if="error" class="account-error" role="alert">{{ error }}</p>
      <template v-if="!ready"><p v-if="busy" role="status">正在读取个人信息…</p><button v-else class="account-secondary" @click="perform('load')">重新加载</button></template>
      <form v-else @submit.prevent="perform('save')" @input="notice = ''">
        <fieldset :disabled="busy">
          <label>用户名<input :value="store.profile?.username" readonly /></label>
          <label>昵称<input v-model="form.nickname" maxlength="50" autocomplete="nickname" placeholder="填写昵称" /></label>
          <label>邮箱<input v-model="form.email" type="email" autocomplete="email" maxlength="254" placeholder="填写邮箱" /></label>
          <label>联系电话<input v-model="form.phone" type="tel" autocomplete="tel" maxlength="32" placeholder="填写联系电话" /></label>
          <p v-if="notice" role="status">{{ notice }}</p>
          <div class="account-actions"><button class="account-primary" :disabled="!Object.keys(changes).length">保存修改</button><button type="button" class="account-secondary" @click="perform('logout')">退出登录</button></div>
        </fieldset>
      </form>
    </div>
  </section>
</template>
