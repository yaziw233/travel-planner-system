<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { isAxiosError } from 'axios'
import { account } from '../../api/account'
import { sharing, type ShareLink } from '../../api/sharing'

const props = defineProps<{ tripId: string; creatorId: number; verifiedUserId?: number }>()
const router = useRouter()
const owner = ref(false)
const busy = ref(false)
const link = ref<ShareLink>()
const notice = ref('')
const savedKey = `travel-share-link:${props.creatorId}:${props.tripId}`
const stored = Number(localStorage.getItem(savedKey))
const linkId = ref(stored > 0 ? stored : undefined)
const url = computed(() => link.value ? new URL(router.resolve({ name: 'shared-trip', params: { token: link.value.token } }).href, location.origin).href : '')
onMounted(async () => {
  try { owner.value = (props.verifiedUserId ?? (await account.current()).userId) === props.creatorId } catch { owner.value = false }
})
async function change(revoke: boolean) {
  if (busy.value) return
  busy.value = true
  notice.value = ''
  try {
    if (revoke && linkId.value) {
      await sharing.revoke(props.tripId, linkId.value)
      localStorage.removeItem(savedKey)
      link.value = linkId.value = undefined
      notice.value = '分享已撤销。'
    } else {
      link.value = await sharing.create(props.tripId)
      linkId.value = link.value.linkId
      localStorage.setItem(savedKey, String(linkId.value))
    }
  } catch (e) {
    notice.value = isAxiosError(e) && e.response?.data?.message || '操作失败，请稍后重试。'
  } finally { busy.value = false }
}
async function copy() {
  try { await navigator.clipboard.writeText(url.value); notice.value = '链接已复制。' }
  catch { notice.value = '请选中链接并复制。' }
}
</script>
<template>
  <details v-if="owner" class="share-panel" :open="verifiedUserId !== undefined"><summary>分享只读行程</summary>
    <p>持有链接的访客可以查看旅行日期、活动时间和地点。</p>
    <button v-if="!linkId" :disabled="busy" @click="change(false)">生成分享链接</button>
    <template v-if="link"><input aria-label="访客分享地址" readonly :value="url" /><button @click="copy">复制链接</button><p>有效期至 {{ link.expiresAt.replace('T', ' ') }}</p></template>
    <template v-if="linkId"><p v-if="!link">此设备记录了一条已生成的链接，可撤销后重新生成。</p><button :disabled="busy" @click="change(true)">撤销分享</button></template>
    <p v-if="notice" role="status">{{ notice }}</p>
  </details>
</template>
<style scoped>
.share-panel { margin: 16px 0; padding: 12px 16px; border: 1px solid #d4dccc; background: #f3f6eb; border-radius: 8px; }
summary { cursor: pointer; font-weight: 600; } p { font-size: 14px; } input { width: 100%; margin-bottom: 8px; padding: 8px; }
button { padding: 7px 12px; cursor: pointer; }
</style>
