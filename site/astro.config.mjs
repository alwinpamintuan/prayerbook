import { defineConfig } from 'astro/config'

export default defineConfig({
  site: 'https://alwinpamintuan.github.io',
  base: '/prayerbook/',
  trailingSlash: 'always',
  output: 'static',
  devToolbar: { enabled: false },
})
