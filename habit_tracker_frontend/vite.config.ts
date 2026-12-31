import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'
import tailwindcss from '@tailwindcss/vite'
import {VitePWA} from "vite-plugin-pwa";
// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss(),
      VitePWA({
          registerType: 'autoUpdate',

          manifest: {
              name: 'Habitual',
              short_name: 'Habitual',
              description: 'Your personal habit tracking and analytics platform.',
              theme_color: '#bf94ff',
              background_color: '#d0afff',
              display: 'standalone',
              start_url: '/',
              scope:'/',
              icons: [
                  {
                      src: '/pwa-192x192.png',
                      sizes: '192x192',
                      type: 'image/png',
                  },
                  {
                      src: '/pwa-512x512.png',
                      sizes: '512x512',
                      type: 'image/png',
                  },
              ],
          },
      }),],
    server: {
        proxy: {
            '/api': {
                target: 'http://localhost:8080', // Your Spring Boot server port
                changeOrigin: true,
                secure: false,
            },
        },
    },
    preview: {
        proxy: {
            '/api': {
                target: 'http://localhost:8080',
                changeOrigin: true,
                secure: false,
            },
        },
    },
})
