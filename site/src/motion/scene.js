import { anim, reduced } from './shared.js'

function rise(element, offset, duration, delay = 0) {
  anim(element, [
    { opacity: 0, transform: `translateY(${offset}px)` },
    { opacity: 1, transform: 'none' },
  ], duration, delay)
}

function reveal(section) {
  rise(section.querySelector('h2'), 19, 480)
  rise(section.querySelector('article > p'), 10, 470, 75)
  anim(section.querySelector('.desktop, .tourDevice .phone'), [
    { opacity: .1, transform: 'translateY(38px) scale(.955)' },
    { opacity: 1, transform: 'none' },
  ], 560, 60)
  anim(section.querySelector('.burst'), [
    { transform: 'rotate(-20deg) scale(.86)' },
    { transform: 'rotate(2deg) scale(1.03)', offset: .68 },
    { transform: 'none' },
  ], 690)
  anim(section.querySelector('.model'), [
    { opacity: .15, transform: 'rotate(-9deg) scale(.9)' },
    { opacity: 1, transform: 'rotate(1deg) scale(1.015)', offset: .72 },
    { transform: 'none' },
  ], 630)
  section.querySelectorAll('.entry, .releases > div').forEach((item, i) => rise(item, 10, 320, 80 + i * 50))
}

function parallax() {
  const hero = document.querySelector('#top')
  const handset = hero.querySelector('.handset')
  const halo = hero.querySelector('.aureole')
  const birds = hero.querySelector('.bigScene .birds')
  const wide = matchMedia('(min-width: 900px)')
  let frame = 0
  function reset() {
    cancelAnimationFrame(frame)
    handset.style.transform = ''
    halo.style.translate = ''
    birds.style.translate = ''
  }
  hero.addEventListener('pointermove', event => {
    if (event.pointerType !== 'mouse' || reduced.matches || !wide.matches) return
    cancelAnimationFrame(frame)
    frame = requestAnimationFrame(() => {
      const size = hero.getBoundingClientRect()
      const x = event.clientX / size.width - .5
      const y = (event.clientY - size.top) / size.height - .5
      handset.style.transform = `perspective(1100px) rotateY(${x * 11}deg) rotateX(${-y * 9}deg) rotate(${4 - 5 * x}deg)`
      halo.style.translate = `${-x * 20}px ${-y * 16}px`
      birds.style.translate = `${-x * 30}px ${-y * 12}px`
    })
  })
  hero.addEventListener('pointerleave', reset)
  wide.addEventListener('change', reset)
  reduced.addEventListener('change', reset)
}

export function entrance() {
  parallax()
  rise(document.querySelector('.lead h1'), 22, 540)
  rise(document.querySelector('.lead p'), 12, 440, 70)
  rise(document.querySelector('.lead .actions'), 12, 410, 140)
  anim(document.querySelector('.device'), [
    { opacity: 0, transform: 'translateY(52px) rotate(3deg) scale(.94)' },
    { opacity: 1, transform: 'translateY(-4px) rotate(-.35deg)', offset: .72 },
    { opacity: 1, transform: 'none' },
  ], 720, 80)
  anim(document.querySelector('.brand .mark'), [{ transform: 'rotate(-50deg)' }, { transform: 'none' }], 550)
  const observer = new IntersectionObserver(entries => {
    for (const entry of entries) {
      if (!entry.isIntersecting) continue
      observer.unobserve(entry.target)
      reveal(entry.target)
    }
  }, { threshold: .12 })
  document.querySelectorAll('.block').forEach(section => observer.observe(section))
}

// The guide and the response send a pulse around the halo in opposite directions.
export function answer(phase, playing) {
  if (reduced.matches || (!playing && phase !== 8)) return
  const halo = document.querySelector('.aureole')
  const guide = phase === 3
  anim(halo.querySelector('.disc'), [
    { transform: 'none' },
    { transform: `rotate(${guide ? -9 : 9}deg) scale(1.056)`, offset: .37 },
    { transform: 'none' },
  ], 820, 0, 'cubic-bezier(.24,.72,.31,1)')
  anim(halo.querySelector('.rays'), [
    { scale: .92, opacity: .32 }, { scale: 1.08, opacity: 1, offset: .39 }, { scale: 1, opacity: 1 },
  ], 925)
  const dots = halo.querySelectorAll('.chime')
  dots.forEach((dot, i) => {
    const delay = (guide ? i : dots.length - 1 - i) * 29
    anim(dot, [{ scale: 1 }, { scale: 2.6, offset: .48 }, { scale: 1 }], 480, delay, 'ease-in-out')
  })
}

export function sunset(button, toggle) {
  if (!document.startViewTransition || reduced.matches) return toggle()
  const rect = button.getBoundingClientRect()
  const x = rect.left + rect.width / 2
  const y = rect.top + rect.height / 2
  const radius = Math.hypot(Math.max(x, innerWidth - x), Math.max(y, innerHeight - y))
  const transition = document.startViewTransition(toggle)
  transition.ready.then(() => {
    if (reduced.matches) return
    document.documentElement.animate({
      clipPath: [`circle(0 at ${x}px ${y}px)`, `circle(${radius}px at ${x}px ${y}px)`],
    }, {
      pseudoElement: '::view-transition-new(root)',
      duration: 575,
      easing: 'cubic-bezier(.24,.72,.22,1)',
      id: 'bloom',
    })
  }, () => { /* Another navigation or toggle skipped the transition. */ })
}
