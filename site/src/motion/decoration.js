import { rosaryArt, seq, sparkle, sprig, starflower } from '../art.js'
import { btn, ic } from '../ui.js'

export function demoSky() {
  return `<svg class="sky" viewBox="0 0 1440 700" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
    <path d="M-30 577Q180 504 483 646T1100 656Q1269 596 1460 507V710H-30Z" fill="#104047"/>
    <path d="M-30 622Q87 558 334 660Q636 780 988 654T1460 609V720H-30Z" fill="#0b343c"/>
    ${seq(62, i => `<circle cx="${(i * 229) % 1440}" cy="${(i * 131) % 700}"
      r="${i % 3 === 1 ? 1.6 : 1}" opacity="${i % 3 === 1 ? .54 : .3}" fill="#ffe9a0"/>`)}
    ${sparkle(718, 150, 9)}${sparkle(1370, 260, 10)}${sparkle(683, 495, 6)}
  </svg>`
}

export function studioArt() {
  return `<div class="studioArt" aria-hidden="true">${rosaryArt()}</div>`
}

export function garland() {
  const leaves = sprig(132, 60, .78, -125) + sprig(137, 59, 1, -138)
  return `<svg class="garland" viewBox="0 0 320 108" aria-hidden="true">
    <g color="#437d70">${leaves}<g transform="translate(320 0) scale(-1 1)">${leaves}</g></g>
    ${starflower(116, 53, .66, 16, '#ffb25c')}${starflower(204, 53, .66, -16, '#ffb25c')}
    ${starflower(160, 53, 1.45)}
  </svg>`
}

// Each outline samples the same angles so SVG path interpolation can carry one
// silhouette into the next without changing the number or order of commands.
export function silhouette(index) {
  const points = Array.from({ length: 128 }, (_, i) => {
    const angle = i * Math.PI / 64
    const x = Math.sin(angle)
    const y = -Math.cos(angle)
    const radius = [
      185 + 10 * Math.cos(12 * angle),
      184 * (Math.abs(x) ** 4.2 + Math.abs(y) ** 4.2) ** (-1 / 4.2),
      174 + 23 * Math.cos(6 * angle),
      185 + 12 * Math.cos(4 * angle + .85),
    ][index]
    return `${(x * radius).toFixed(1)} ${(y * radius).toFixed(1)}`
  })
  return `M${points.join('L')}Z`
}

export function burst(index) {
  return `<svg aria-hidden="true" class="burst" viewBox="-205 -205 410 410">
    <path fill="currentColor" d="${silhouette(index)}"/>
  </svg>`
}

export function featureSymbol(index) {
  const bars = [5, 10, 16, 9, 19, 13, 6]
  return [
    `<g stroke="currentColor" stroke-linecap="round" stroke-width="3.5">
      ${bars.map((r, i) => `<path d="M${12 + i * 6} ${32 - r}v${2 * r}"/>`).join('')}
    </g>`,
    '<path fill="currentColor" d="M4 11Q16 6 30 16V55Q18 46 4 50ZM60 11Q48 6 34 16V55Q46 46 60 50Z"/>',
    `<g fill="none" stroke="currentColor" stroke-width="4">
      <ellipse cx="32" cy="25" rx="21" ry="17" stroke-dasharray=".1 7" stroke-linecap="round"/>
      <path d="M32 42V58M25 51H39"/>
    </g>`,
    '<path fill="currentColor" d="M32 3Q51 22 32 30Q18 22 32 3ZM27 34H37V54H47L44 58H20L17 54H27Z"/>',
  ][index]
}

export function stageShapes(index) {
  return `<div class="stageShapes" aria-hidden="true"><svg viewBox="0 0 480 480">
    <g opacity=".65" stroke="currentColor" stroke-width="1.8" fill="none">
      <circle cx="240" cy="240" r="200" stroke-dasharray="1 10" stroke-linecap="round"/>
      <circle cx="240" cy="240" r="183"/>
    </g>
    <g class="sway">
      ${sprig(112, 391, 1.36, -101)}${sprig(118, 394, 1.16, -151)}
      ${starflower(65, 339, 1.12, 30)}${starflower(92, 380, .65, 4, '#ffaf49')}
    </g>
    ${sparkle(59, 144, 12)}${sparkle(33, 165, 5)}${sparkle(383, 371, 9)}
    <g transform="translate(391 116)"><g class="seal">
      ${seq(10, i => `<circle transform="rotate(${36 * i})" cy="-33" r="21" fill="var(--stamp)"/>`)}
      <circle r="41" fill="var(--stamp)"/>
      <g class="featureSymbol" transform="translate(-32 -32)" color="var(--sig)">${featureSymbol(index)}</g>
    </g></g>
  </svg></div>`
}

export function switcher(index, t) {
  return `<div class="switcher">
    ${btn('previous', ic('arrow-left'), 'tool', t('Previous feature', 'Nakaraan'))}
    <span aria-hidden="true">${seq(4, i => `<i class="${i === index ? 'on' : ''}"></i>`)}</span>
    ${btn('forward', ic('arrow-right'), 'tool', t('Next feature', 'Susunod'))}
  </div>`
}
