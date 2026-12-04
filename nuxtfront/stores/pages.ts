import { defineStore } from 'pinia'
import type { Page } from '@/types/page'

export const usePagesStore = defineStore('pages', () => {
  const pages = ref<Page[]>([])
  const isLoaded = ref(false)
  const unavailable = ref(false)
  const fetchPages = async () => {
    if (isLoaded.value) return
    try {
      const { data, error } = await useFetch<Page[]>(`${useRuntimeConfig().public.apiBase}/get/allpages`, {
        timeout: 5000, retry: 0,
      })
      pages.value = Array.isArray(data.value) ? data.value : []
      unavailable.value = !!error.value || !Array.isArray(data.value)
    } catch {
      pages.value = []
      unavailable.value = true
    }
    isLoaded.value = true
  }
  return { pages, isLoaded, unavailable, fetchPages }
})
