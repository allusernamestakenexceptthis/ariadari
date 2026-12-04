import process from 'node:process'
export default defineNuxtConfig({
  compatibilityDate: '2026-12-05',
  srcDir: '.',
  devtools: { enabled: false },
  css: ['~/assets/css/global.scss'],
  modules: ['@nuxtjs/tailwindcss', '@pinia/nuxt', 'nuxt-security'],
  runtimeConfig: {
    public: { apiBase: process.env.NUXT_PUBLIC_API_BASE || 'https://api.ariadari.com' },
  },
  security: {
    headers: {
      crossOriginEmbedderPolicy: 'unsafe-none',
      contentSecurityPolicy: {
        'img-src': ["'self'", 'data:', 'https:'],
        'connect-src': ["'self'", 'https://api.ariadari.com'],
        'frame-ancestors': ["'none'"],
        'form-action': ["'self'"],
      },
    },
    rateLimiter: false,
  },
  vite: { optimizeDeps: { exclude: ['gsap'] } },
})
