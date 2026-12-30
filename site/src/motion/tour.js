import { ic } from '../ui.js'
import { featureSymbol, silhouette } from './decoration.js'
import { anim, content, reduced } from './shared.js'

const { src, tour, t } = content

function bindSwipe(phone, advance) {
  let start
  let suppressClickUntil = 0
  phone.addEventListener('pointerdown', event => {
    if (event.pointerType === 'mouse' || !event.isPrimary) return
    start = event
    suppressClickUntil = 0
  })
  phone.addEventListener('pointercancel', () => { start = null })
  phone.addEventListener('pointerup', event => {
    if (event.pointerId !== start?.pointerId) return
    const dx = start.clientX - event.clientX
    const dy = start.clientY - event.clientY
    start = null

    // Some touch browsers omit the first click after a swipe. Handle taps on
    // release and suppress the matching compatibility click, never the keyboard.
    suppressClickUntil = performance.now() + 360
    if (Math.hypot(dx, dy) < 9) phone.click()
    else if (Math.abs(dx) >= 38 && Math.abs(dx) >= 1.4 * Math.abs(dy)) advance(Math.sign(dx))
  })
  phone.addEventListener('click', event => {
    if (event.detail && performance.now() < suppressClickUntil) {
      event.stopPropagation()
      event.preventDefault()
      suppressClickUntil = 0
    }
  })
}

function changeBackdrop(host, index, direction) {
  const burst = host.querySelector('.burst')
  const path = burst.querySelector('path')
  const before = path.getAttribute('d')
  const after = silhouette(index)
  path.setAttribute('d', after)
  if (CSS.supports('d', `path("${after}")`)) {
    anim(path, [{ d: `path("${before}")` }, { d: `path("${after}")` }], 440)
  }
  anim(burst, [
    { transform: `rotate(${-direction * 15}deg) scale(.96)` },
    { transform: `rotate(${direction * 2}deg) scale(1.04)`, offset: .74 },
    { transform: 'none' },
  ], 440)
  host.querySelector('.featureSymbol').innerHTML = featureSymbol(index)
  anim(host.querySelector('.seal'), [
    { transform: 'scale(.65) rotate(-42deg)' },
    { transform: 'scale(1.09) rotate(4deg)', offset: .65 },
    { transform: 'none' },
  ], 410)
  host.querySelectorAll('.switcher i').forEach((dot, i) => dot.classList.toggle('on', i === index))
}

function expandRow(rows, index) {
  const old = rows.map(row => row.getBoundingClientRect().top)
  rows.forEach((row, i) => {
    const button = row.querySelector('button')
    button.setAttribute('aria-pressed', String(i === index))
    button.lastElementChild.outerHTML = ic(i === index ? 'check' : 'chevron-right')
    row.querySelector('p').hidden = i !== index
  })
  const shifts = rows.map((row, i) => old[i] - row.getBoundingClientRect().top)
  shifts.forEach((dy, i) => {
    if (dy) anim(rows[i], [{ transform: `translateY(${dy}px)` }, { transform: 'none' }], 250)
  })
  anim(rows[index].querySelector('p'), [
    { opacity: 0, transform: 'translateY(-6px)' }, { opacity: 1, transform: 'none' },
  ], 190, 55)
  anim(rows[index].querySelector('.icon'), [
    { transform: 'scale(.83) rotate(-13deg)' },
    { transform: 'scale(1.08) rotate(2deg)', offset: .67 },
    { transform: 'none' },
  ], 275)
}

export function initTour(night) {
  const host = document.querySelector('#tour')
  const phone = host.querySelector('.phone')
  const image = phone.querySelector('img')
  const rows = [...host.querySelectorAll('.list > div')]
  const features = tour()
  let slide = 0

  async function showImage(direction = 0) {
    const [id, label] = features[slide]
    const url = src(id, night)
    const old = image.cloneNode()
    phone.querySelector('.old')?.remove()
    phone.dataset.go = 'zoom' + id
    phone.title = t('Enlarge Android preview', 'Palakihin ang larawan') + ' · ' + label
    phone.setAttribute('aria-label', phone.title)
    image.alt = label
    image.src = url
    if (reduced.matches || !direction) return

    // Avoid revealing a partially loaded image or applying the previous
    // animation after a second swipe overtakes the network request.
    old.className = 'old'
    old.alt = ''
    old.setAttribute('aria-hidden', 'true')
    phone.append(old)
    try {
      await image.decode()
      if (!old.isConnected || reduced.matches) return
      anim(image, [{ transform: `translateY(${direction * 15}%) scale(.96)` }, { transform: 'none' }], 280)
      await anim(old, [
        { opacity: 1, transform: 'translateY(0)' },
        { opacity: 0, transform: `translateY(${-direction * 12}%)` },
      ], 255)?.finished
    } catch {
      // Interrupted animations and replaced image requests are expected here.
    } finally {
      old.remove()
    }
  }

  function select(index, direction = Math.sign(index - slide)) {
    if (index === slide) return
    slide = index
    host.dataset.slide = index
    changeBackdrop(host, index, direction)
    showImage(direction)
    expandRow(rows, index)
    if (innerWidth <= 760 && phone.getBoundingClientRect().top < -35) {
      phone.scrollIntoView({ block: 'start', behavior: reduced.matches ? 'instant' : 'smooth' })
    }
  }

  function advance(direction) {
    select((slide + features.length + direction) % features.length, direction)
  }

  host.querySelector('[data-go=previous]').addEventListener('click', () => advance(-1))
  host.querySelector('[data-go=forward]').addEventListener('click', () => advance(1))
  rows.forEach((row, i) => row.querySelector('button').addEventListener('click', () => select(i)))
  bindSwipe(phone, advance)
  if (night) showImage()
  return dark => {
    night = dark
    showImage()
  }
}
