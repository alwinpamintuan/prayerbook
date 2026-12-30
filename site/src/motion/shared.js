import { makeContent } from '../ui.js'

export const lang = Number(document.documentElement.lang === 'fil')
export const content = makeContent(lang)
export const reduced = matchMedia('(prefers-reduced-motion: reduce)')

// Restart only the effect we own. The same element can have independent CSS motion.
export function anim(element, frames, duration = 240, delay = 0, easing = 'cubic-bezier(.22,1,.36,1)') {
  if (reduced.matches || !element?.animate) return
  for (const effect of element.getAnimations()) {
    if (effect.id === 'bloom') effect.cancel()
  }
  return element.animate(frames, { duration, delay, easing, fill: 'backwards', id: 'bloom' })
}
