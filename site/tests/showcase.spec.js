import { test as base, expect } from '@playwright/test'
import { preview } from 'astro'

// A site can work on localhost at / and still break under the Pages project path.
const test = base.extend({
  // Bind a free loopback port per worker and close it without shell subprocesses.
  projectURL: [
    async ({}, use) => {
      const server = await preview({ server: { host: '127.0.0.1', port: 0 }, logLevel: 'error' })
      try {
        await use(`http://127.0.0.1:${server.port}/prayerbook/`)
      } finally {
        await server.stop()
      }
    },
    { scope: 'worker' },
  ],
  baseURL: async ({ projectURL }, use) => use(projectURL),
  page: async ({ page, baseURL }, use) => {
    const errors = []
    page.on('pageerror', (error) => errors.push(error.message))
    page.on('console', (message) => {
      if (message.type() === 'error') errors.push(message.text())
    })
    page.on('request', (request) => {
      const url = request.url()
      if (url.startsWith('http') && !url.startsWith(baseURL)) errors.push(url)
    })
    page.on('response', (response) => {
      if (response.status() >= 400) errors.push(`${response.status()} ${response.url()}`)
    })
    await page.goto('./')
    await use(page)
    expect(errors).toEqual([])
  },
})

async function verifyDownloads(page) {
  await expect(page.locator('#downloads')).toContainText('1.0')
  await expect(page.locator('#downloads a, a[download], a[href*="/releases/"]')).toHaveCount(0)
  expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(
    page.viewportSize().width,
  )
}

test('language pages retain the theme and reserve downloads for 1.0', async ({ page, baseURL }) => {
  const mode = page.locator('[data-go=mode]')
  const phone = page.locator('.sim .root')
  const tour = page.locator('.tourDevice .phone img').first()
  const language = page.locator('a.lang')
  await expect(phone).toBeVisible()
  await expect(page.locator('.replay')).toHaveAttribute('data-playing', 'false')
  await expect(page.locator('.sim .chosen')).toHaveText('5')
  await expect(tour).toHaveAttribute('src', '/prayerbook/screens/enday1.webp')
  await mode.click()
  await expect(phone).toHaveClass(/\bdark\b/)
  await expect(tour).toHaveAttribute('src', '/prayerbook/screens/endark1.webp')

  await language.click()
  await expect(page).toHaveURL(baseURL + 'fil/')
  await expect(page.locator('html')).toHaveAttribute('lang', 'fil')
  await expect(phone).toHaveClass(/\bdark\b/)
  await expect(phone.locator('.title')).toHaveText('Aba Ginoong Maria')
  await expect(tour).toHaveAttribute('src', '/prayerbook/screens/fildark1.webp')
  await mode.click()
  await expect(phone).not.toHaveClass(/\bdark\b/)
  await expect(tour).toHaveAttribute('src', '/prayerbook/screens/filday1.webp')
  await verifyDownloads(page)
  await language.click()
  await expect(page).toHaveURL(baseURL)
  await expect(page.locator('html')).toHaveAttribute('lang', 'en')
  await expect(phone.locator('.title')).toHaveText('Hail Mary')
  await verifyDownloads(page)
})

test('tour, screenshots, rosary, and credits are usable with reduced motion', async ({
  page,
  isMobile,
}) => {
  const go = (name) => page.locator(`[data-go="${name}"]`)
  const dialog = page.locator('dialog')
  const count = page.locator('.sample b')

  if (isMobile) {
    await go('menu').click()
    await dialog.locator('a[href="#tour"]').click()
    await expect(dialog).not.toBeVisible()
  } else {
    await page.locator('header a[href="#tour"]').click()
  }
  await expect(page).toHaveURL(/#tour$/)
  await go('forward').click()
  await expect(go('slide1')).toHaveAttribute('aria-pressed', 'true')
  await go('previous').click()
  await expect(go('slide0')).toHaveAttribute('aria-pressed', 'true')
  for (const [index, id] of [1, 2, 5, 6].entries()) {
    await go('slide' + index).click()
    await go('zoom' + id).click()
    const image = dialog.locator('img')
    await expect(image).toHaveAttribute('src', `/prayerbook/screens/enday${id}.webp`)
    await image.evaluate((img) => img.decode())
    await page.keyboard.press('Escape')
  }

  await go('bead10').click()
  await expect(page.locator('.wreath .flowers .jasmine')).toHaveCount(10)
  await expect(count).toHaveText('Bead 10 of 10')
  await go('switch').click()
  await expect(count).toHaveText('Butil 10 sa 10')
  await go('reset').click()
  await go('move').click()
  await expect(count).toHaveText('Bead 6 of 10')
  await go('zoomstudio').click()
  await dialog.locator('img').evaluate((img) => img.decode())
  await go('close').click()
  await go('credits').click()
  await dialog.locator('summary').click()
  await expect(dialog.locator('details')).toContainText('Lucide')
  for (const link of await dialog.locator('details a').all()) {
    const license = await page.request.get(await link.getAttribute('href'))
    expect(license.ok()).toBeTruthy()
  }
})

test.describe('animated reader', () => {
  test.use({ reducedMotion: 'no-preference' })

  test('advances once and stops when reduced motion is enabled', async ({ page }) => {
    const bead = page.locator('.sim .chosen')
    const replay = page.locator('.replay')
    await expect(bead).toHaveText('6', { timeout: 10000 })
    await expect(replay).toHaveAttribute('data-playing', 'false')
    await replay.click()
    await expect(replay).toHaveAttribute('data-playing', 'true')
    await page.emulateMedia({ reducedMotion: 'reduce' })
    await expect(replay).toHaveAttribute('data-playing', 'false')
    await expect(bead).toHaveText('5')
    await page.locator('.handset .phone').click()
    await expect(page.locator('dialog img')).toHaveAttribute('src', '/prayerbook/screens/enday3.webp')
  })
})
