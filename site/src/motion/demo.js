import { beadPoint, seq, starflower, wreath } from '../art.js'
import { ic } from '../ui.js'
import { anim, content, lang, reduced } from './shared.js'

const { t, demoText } = content

function completeDecade(svg) {
  const flowers = seq(10, i => {
    const [x, y] = beadPoint(i + 1, 119)
    return starflower(x, y, .43, i * 24, i % 2 ? '#ffcd72' : '#fffae7')
  })
  svg.insertAdjacentHTML('beforeend', `<g class="flowers">${flowers}</g>`)
  svg.querySelectorAll('.flowers .jasmine').forEach((flower, i) => {
    anim(flower, [
      { transform: 'scale(0) rotate(-65deg)' },
      { transform: 'scale(1.22) rotate(8deg)', offset: .67 },
      { transform: 'none' },
    ], 430, 75 + i * 36)
  })
  anim(svg.querySelector('svg'), [{ scale: .89 }, { scale: 1.16, offset: .6 }, { scale: 1 }], 560, 260)
}

function moveBead(model, from, to) {
  model.innerHTML = wreath(to, t)
  const svg = model.querySelector('.wreath > svg')
  if (to === 10) completeDecade(svg)
  if (reduced.matches) return

  // Animate along the same curve that positions each button in the SVG.
  const marker = model.querySelector('.current')
  const bounds = svg.getBoundingClientRect()
  const scale = bounds.width / svg.viewBox.baseVal.width
  const [x, y] = beadPoint(to)
  const frames = Array.from({ length: 19 }, (_, i) => {
    const progress = i / 18
    const [left, top] = beadPoint(from + (to - from) * progress)
    const size = 1 + Math.sin(progress * Math.PI) * .17
    return { transform: `translate(${(left - x) * scale}px,${(top - y) * scale}px) scale(${size})` }
  })
  anim(marker, frames, Math.min(285, 195 + Math.abs(to - from) * 15), 0, 'cubic-bezier(.23,1,.32,1)')
  anim(marker.querySelector('svg'), [{ transform: 'rotate(-35deg)' }, { transform: 'none' }], 280)
  const beads = [...svg.querySelectorAll(':scope > circle')].slice(1, 11)
  for (let n = Math.min(from, to); n <= Math.max(from, to); n++) {
    anim(beads[n - 1], [{ scale: .85 }, { scale: 1.12, offset: .6 }, { scale: 1 }], 185, Math.abs(from - n) * 12)
  }
}

function updateLine(element, text) {
  if (element.textContent === text) return
  element.textContent = text
  anim(element, [{ opacity: .1, transform: 'translateY(9px)' }, { opacity: 1, transform: 'none' }], 210)
}

export function initDemo() {
  const demo = document.querySelector('#demo')
  const model = demo.querySelector('.model')
  const sample = demo.querySelector('.sample')
  const status = demo.querySelector('.status')
  let step = 5
  let example = lang

  demo.addEventListener('click', event => {
    const action = event.target.closest('[data-go]')?.dataset.go
    if (!action) return

    const from = step
    if (action === 'switch') {
      example = 1 - example
      anim(model.querySelector('.wreath > svg > svg'), [
        { transform: 'rotate(-10deg) scale(.85)' },
        { transform: 'rotate(4deg) scale(1.1)', offset: .67 },
        { transform: 'none' },
      ], 420)
      anim(model.querySelector('.current'), [{ scale: .85 }, { scale: 1.17, offset: .52 }, { scale: 1 }], 270)
    } else if (action === 'reset') {
      step = 5
      example = lang
      anim(demo.querySelector('[data-go=reset] svg'), [{ transform: 'rotate(-235deg)' }, { transform: 'none' }], 290)
    } else if (action === 'move') {
      step = step % 10 + 1
    } else if (action.startsWith('bead')) {
      step = Number(action.slice(4))
    } else return

    if (step !== from) {
      moveBead(model, from, step)
      if (action.startsWith('bead')) model.querySelector('.current').focus({ preventScroll: true })
    }
    const text = demoText(step, example, action === 'switch')
    sample.lang = example ? 'fil' : 'en'
    updateLine(sample.querySelector('span'), text.name)
    updateLine(sample.querySelector('b'), text.count)
    demo.querySelector('[data-go=switch]').innerHTML = ic('languages') + text.switchLabel
    status.textContent = text.status
    if (text.status) anim(status, [{ opacity: 0 }, { opacity: 1 }], 200)
  })
}
