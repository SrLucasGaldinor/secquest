import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'
import { VitePWA } from 'vite-plugin-pwa'

// O proxy vale para `npm run dev` e também para `npm run preview`.
export default defineConfig({
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
  plugins: [
    react(),
    VitePWA({
      registerType: 'autoUpdate',
      manifest: {
        id: '/',
        name: 'SecQuest',
        short_name: 'SecQuest',
        lang: 'pt-BR',
        display: 'standalone',
        theme_color: '#080c10',
        background_color: '#080c10',
        icons: [
          { src: 'icon-192.png', sizes: '192x192', type: 'image/png' },
          { src: 'icon-512.png', sizes: '512x512', type: 'image/png' },
          { src: 'icon-maskable-512.png', sizes: '512x512', type: 'image/png', purpose: 'maskable' },
        ],
      },
      workbox: {
        // Somente o shell do app é guardado. Não há runtimeCaching:
        // as chamadas /api vão sempre para a rede.
        globPatterns: ['**/*.{js,css,html,png,webp,woff2}'],
        navigateFallbackDenylist: [/^\/api\//],
      },
    }),
  ],
})
