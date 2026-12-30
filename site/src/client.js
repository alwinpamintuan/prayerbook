import { createReader } from './reader/index.js'
import { btn, ic } from './ui.js'
import { anim, content, lang, reduced } from './motion/shared.js'
import { answer, entrance, sunset } from './motion/scene.js'
import { initTour } from './motion/tour.js'
import { initDemo } from './motion/demo.js'

const { t, src, nav } = content
const root = document.documentElement
const mode = document.querySelector('[data-go=mode]')
const dialog = document.querySelector('dialog')
let night = root.dataset.theme === 'night'

const reader = createReader({ lang, night, anim, reduced, answer, ic, t })
const setTourTheme = initTour(night)

function labelMode() {
  mode.title = night ? t('Light mode', 'Maliwanag') : t('Dark mode', 'Madilim')
  mode.setAttribute('aria-label', mode.title)
}

function toggleTheme() {
  night = !night
  root.dataset.theme = night ? 'night' : 'day'
  try {
    localStorage.setItem('prayerbook-theme', root.dataset.theme)
  } catch {
    // Keep this page usable when browser storage is disabled.
  }
  labelMode()
  reader.theme(night)
  setTourTheme(night)
  for (const sun of document.querySelectorAll('.land .sun')) {
    anim(sun, [
      { transform: 'translateY(22px) scale(.85)', opacity: .18 },
      { transform: 'translateY(-2px) scale(1.02)', opacity: 1, offset: .72 },
      { transform: 'none' },
    ], 560)
  }
  anim(document.querySelector('.disc'), [
    { transform: 'rotate(-15deg) scale(.85)' },
    { transform: 'rotate(2deg) scale(1.04)', offset: .71 },
    { transform: 'none' },
  ], 500)
}

function showDialog(kind, label, body) {
  dialog.className = kind
  dialog.setAttribute('aria-label', label)
  dialog.innerHTML = btn('close', ic('x'), 'tool', t('Close', 'Isara')) + body
  dialog.showModal()
  dialog.scrollTop = 0
  anim(dialog, [
    { opacity: 0, transform: 'translateY(12px) scale(.965)' },
    { opacity: 1, transform: 'none' },
  ], 255)
}

function showCredits() {
  showDialog('credits', t('Credits', 'Mga pagkilala'), `
    <h3>Prayerbook</h3>
    <p>${t(
      'Android screens rendered from Prayerbook’s design studies. Studio screenshot from the Windows app.',
      'Mga larawan mula sa disenyo ng Prayerbook para sa Android at sa app na Studio sa Windows.'
    )}</p>
    <p>Fra Angelico · The Annunciation<br>Lora · Manrope · Lucide</p>
    <details><summary>${t('Licenses', 'Mga lisensiya')}</summary>${document.querySelector('#credits').innerHTML}</details>
  `)
}

document.addEventListener('click', event => {
  const action = event.target.closest('[data-go]')?.dataset.go
  if (dialog.open) {
    if (action === 'close' || event.target.closest('a') || event.target === dialog) dialog.close()
    return
  }
  if (!action) return
  if (action === 'mode') sunset(mode, toggleTheme)
  else if (action === 'replay') reader.play(true)
  else if (action === 'menu') showDialog('menu', 'Menu', `<nav>${nav()}</nav>`)
  else if (action === 'credits') showCredits()
  else if (action.startsWith('zoom')) {
    const id = action === 'zoom3' ? reader.phase : action.slice(4)
    const alt = id === 'studio' ? 'Prayerbook Studio' : 'Prayerbook Android'
    showDialog('enlarge', t('Screenshot', 'Larawan'), `<img alt="${alt}" src="${src(id, night)}">`)
  }
})

reduced.addEventListener('change', () => {
  for (const animation of document.getAnimations()) {
    if (animation.id === 'bloom') animation.cancel()
  }
  reader.reset()
})

labelMode()
initDemo()
entrance()
reader.play()
