import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Profile } from '../api/account'

export const useAccountStore = defineStore('account', () => {
  const profile = ref<Profile | null>(null)
  return { profile }
})
