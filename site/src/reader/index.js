import skin from './reader.css?inline'
import { glyphs, screen, thread } from './markup.js'

// These IDs also select the matching enlarged screenshots.
const GUIDE = 3
const RESPONSE = 7
const NEXT_BEAD = 8

export function createReader({ lang, night, anim, reduced, answer, ic, t }) {
  const phone = document.querySelector('.handset .phone')
  const replay = document.querySelector('.replay')
  const frame = document.createElement('span')
  frame.className = 'sim'
  frame.lang = lang ? 'fil' : 'en'
  frame.inert = true
  const shadow = frame.attachShadow({ mode: 'open' })
  shadow.innerHTML = `<style>${skin}</style>${screen(t)}`

  const root = shadow.querySelector('.root')
  const verses = root.querySelectorAll('.verse')
  const strand = root.querySelector('.thread')
  const control = root.querySelector('.play')
  root.classList.toggle('dark', night)
  verses[0].classList.add('activeLine')

  phone.setAttribute('aria-label', t('Enlarge the app preview', 'Palakihin ang preview'))
  phone.replaceChildren(frame)
  function fit() {
    frame.style.transform = `scale(${phone.clientWidth / 412})`
  }
  const resize = new ResizeObserver(fit)
  resize.observe(phone)
  fit()

  let phase = GUIDE
  let timer = null

  function highlight(verse) {
    const previous = root.querySelector('.activeLine')
    if (previous === verse) return
    // Both verses share the same offset parent. Use local pixels even when the phone tilts.
    const dy = previous.offsetTop - verse.offsetTop
    const ratio = previous.offsetHeight / verse.offsetHeight
    previous.classList.remove('activeLine')
    verse.classList.add('activeLine')
    anim(verse.querySelector('.wash'), [
      { transform: `translateY(${dy}px) scaleY(${ratio})` },
      { transform: 'none' },
    ], 275)
    anim(verse.querySelector('p'), [{ opacity: .75 }, { opacity: 1 }], 240)
  }

  function pose(next, playing) {
    const advance = next === NEXT_BEAD
    if (advance !== (phase === NEXT_BEAD)) {
      strand.innerHTML = thread(advance ? 6 : 5, t)
      anim(strand.querySelector('.chosen'), [
        { translate: advance ? '-36px' : '36px', scale: .9 },
        { translate: '0px', scale: 1 },
      ], 270)
    }
    phase = next
    answer(phase, playing)
    highlight(verses[phase === RESPONSE ? 1 : 0])
    root.classList.toggle('speaking', playing)
    control.innerHTML = playing ? glyphs.pause : glyphs.play
    const [symbol, label, description] = playing
      ? ['pause', t('Pause', 'Ihinto'), t('Pause the silent preview', 'Ihinto ang preview')]
      : advance
        ? ['rotate-ccw', t('Replay', 'Ulitin'), t('Replay the silent preview', 'Ulitin ang preview')]
        : ['play', t('Play preview', 'Simulan'), t('Play preview without sound', 'Simulan ang preview')]
    replay.innerHTML = ic(symbol) + label
    replay.dataset.playing = String(playing)
    replay.setAttribute('aria-label', description)
  }

  function stop() {
    clearTimeout(timer)
    timer = null
  }

  function finish() {
    stop()
    pose(NEXT_BEAD, false)
  }

  function play(manual = false) {
    const pause = manual && timer !== null
    stop()
    if (pause) return pose(phase, false)
    if (reduced.matches && !manual) return pose(GUIDE, false)
    if (phase === RESPONSE) {
      pose(RESPONSE, true)
      timer = setTimeout(finish, 1550)
    } else {
      pose(GUIDE, true)
      timer = setTimeout(() => {
        pose(RESPONSE, true)
        timer = setTimeout(finish, 1750)
      }, 1700)
    }
  }

  return {
    play,
    get phase() { return phase },
    theme(dark) { root.classList.toggle('dark', dark) },
    reset() {
      stop()
      for (const effect of shadow.getAnimations()) {
        if (effect.id === 'bloom') effect.cancel()
      }
      pose(GUIDE, false)
    },
    destroy() {
      stop()
      resize.disconnect()
    },
  }
}
