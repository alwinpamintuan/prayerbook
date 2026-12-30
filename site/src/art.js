import { btn } from './ui.js'

export function seq(count, render) {
  return Array.from({ length: count }, (_, i) => render(i)).join('')
}

export const logo = `<svg viewBox="-24 -24 48 48" aria-hidden="true" class="mark" fill="currentColor">
  ${seq(12, i => `<path transform="rotate(${i * 30})" d="M-1,-9Q-6,-22 0,-21Q6,-22 1,-9Z"/>`)}
  <path d="M-1.45,-8H1.45L1.15,-3.6 5.4,-3.9V-.7L1.15,-1 1.45,8H-1.45L-1.15,-1 -5.4,-.7V-3.9L-1.15,-3.6Z"/>
</svg>`

export function sparkle(x, y, radius, delay) {
  const stagger = delay === undefined ? '' : ` style="animation-delay:${delay}s"`
  return `<path transform="translate(${x} ${y}) scale(${radius / 10})"${stagger}
    d="M0 -12Q1 -1 9 0Q1 1 0 12Q-1 1 -9 0Q-1 -1 0 -12Z" fill="currentColor"/>`
}

export function rays(x, y, radius, count = 44) {
  return seq(count, i => {
    const length = i % 2 ? 10 : i % 4 ? 18 : 26
    return `<path transform="translate(${x} ${y}) rotate(${i * 360 / count})" d="M0 -${radius}v-${length}"
      stroke="currentColor" opacity="${i % 2 ? '.48' : '.85'}" stroke-width="${i % 2 ? 1.4 : 2}" stroke-linecap="round"/>`
  })
}

export function sprig(x, y, scale, angle) {
  const leaves = [[10, -3, 4], [26, -11, -6], [41, -20, -20], [55, -34, -33]]
  return `<g transform="translate(${x},${y}) rotate(${angle}) scale(${scale})" fill="currentColor">
    <path d="M0 0Q43 -7 73 -59" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round"/>
    ${leaves.map(([u, v, a]) => `<path transform="translate(${u} ${v}) rotate(${a})" d="M0 0Q6-6 24 2Q10 11 0 0ZM0-1Q-4-10 4-25Q12-9 0-1Z"/>`).join('')}
    <path d="M64-45Q64-65 81-73Q81-58 64-45Z"/>
  </g>`
}

export function bloom(x, y, scale, angle, color = '#fff5da') {
  return `<g transform="translate(${x} ${y}) scale(${scale}) rotate(${angle})">
    ${seq(7, i => `<path transform="rotate(${i * 360 / 7})" d="M0 0C-17-18 5-29 7-18Q8-9 0 0" fill="${color}"/>`)}
    <circle r="5" fill="#ea9b45"/><circle r="2" fill="#a65431"/>
  </g>`
}

export function starflower(x, y, scale, angle = 0, color = '#fffdf1', delay) {
  const stagger = delay === undefined ? '' : ` style="animation-delay:${delay}s"`
  return `<g transform="translate(${x} ${y}) rotate(${angle}) scale(${scale})">
    <g class="jasmine"${stagger}>
      ${seq(5, i => `<g transform="rotate(${i * 72})">
        <path fill="${color}" d="M0 1C-14 -9 -6 -28 5 -25C17 -21 7 -7 0 1Z"/>
        <path fill="#edac53" opacity=".25" d="M0 1Q-3 -9 4 -20Q3 -9 0 1Z"/>
      </g>`)}
      <circle r="6.2" fill="#f7ae35"/>
      ${seq(8, i => `<circle transform="rotate(${i * 45})" cy="-5" r="1.2" fill="#ae591c"/>`)}
      <circle r="2.5" fill="#e37b21"/>
    </g>
  </g>`
}

function frond(x, y, angle, scale, color = '#164844', vein = '#317168') {
  return `<g transform="translate(${x} ${y}) rotate(${angle}) scale(${scale})">
    <path fill="${color}" d="M0 0Q-11 -25 27 -39Q55 -48 64 -64Q67 4 0 0"/>
    <path d="M0 0Q37 -18 56 -49M19 -11L19 -24M34 -24L48 -22" stroke="${vein}" stroke-width="1.4" fill="none"/>
  </g>`
}

export function bower() {
  const flower = (x, y, scale, angle, color) => starflower(x, y, scale, angle, color, 0.2 + x / 420)
  const plant = `<path fill="#0a3635" d="M-10 0Q69 41 111 147T360 282H-10Z"/>
    ${frond(31, 162, -38, 1.7)}${frond(30, 169, -4, 1.65, '#186158')}${frond(17, 196, 23, 1.2, '#377c66', '#8ab398')}
    ${frond(119, 242, -31, 1.25, '#0a443d')}${frond(127, 240, 13, 1.3, '#26745f')}
    ${frond(193, 265, 27, 1.15, '#418771', '#9dc481')}${frond(183, 245, 2, 0.76, '#1f574a')}
    <g color="#96bd7b">${sprig(85, 210, 1.28, -56)}${sprig(242, 271, 0.98, 14)}</g>
    <g color="#579b86">${sprig(58, 246, 1.86, -12)}${sprig(8, 138, 1.2, -37)}</g>
    ${flower(48, 137, 1.17, -16)}${flower(96, 207, 1.64, 35)}${flower(148, 172, 0.67, 8, '#ffb264')}
    ${flower(170, 248, 1.02, 24)}${flower(229, 223, 0.68, -9, '#ffd679')}${flower(271, 263, 0.49, 23)}
    <path fill="#062928" d="M-10 136Q58 244 220 298H-10Z"/>
    ${frond(40, 269, 9, 1.28, '#216b5c')}${frond(39, 286, 31, 1.46, '#428573')}${frond(55, 278, -37, 1.3, '#0e4f47')}
    ${flower(13, 227, 1.37, 9, '#ffac76')}${flower(138, 277, 1.19, 5, '#ffb06b')}`
  return `<svg class="bower" viewBox="0 0 350 280" aria-hidden="true">${plant}</svg>
    <svg class="bower right" viewBox="0 0 350 280" aria-hidden="true">${plant}</svg>`
}

export function garden() {
  return `<svg viewBox="0 0 110 58" class="vine" aria-hidden="true">
    <path fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" d="M1 47Q49 57 78 25"/>
    <path fill="currentColor" d="M28 49Q28 32 10 26Q9 43 28 49M47 44Q55 25 40 15Q34 32 47 44M34 47Q47 62 64 51Q46 46 34 47M64 35Q79 46 94 38Q81 31 64 35"/>
    ${starflower(80, 19, 0.71, -15, 'var(--petal)')}
  </svg>`
}

export function halo() {
  return `<svg class="aureole" viewBox="-275 -275 550 550" aria-hidden="true">
    <g class="disc">
      ${seq(14, i => `<circle transform="rotate(${i * 360 / 14})" cy="-155" r="56" fill="currentColor"/>`)}
      <circle r="162" fill="currentColor"/>
    </g>
    <circle r="180" stroke="var(--shine)" fill="none" stroke-width="1.7"/>
    ${seq(20, i => `<g transform="rotate(${(i < 10 ? -121 : 59) + (i % 10) * 7})"><circle cy="-180" r="4.5" class="chime"/></g>`)}
    <g class="rays">
      ${seq(44, i => `<path transform="rotate(${360 * i / 44})" d="M-1 -214L0 -${i % 2 ? 229 : 242}L1 -214Z" fill="var(--shine)"/>`)}
    </g>
    <g color="var(--shine)">
      ${sparkle(212, -143, 13)}${sparkle(235, -113, 5)}${sparkle(-218, -124, 8)}${sparkle(-230, -95, 4)}${sparkle(-198, 123, 12)}
    </g>
  </svg>`
}

export function sunshine() {
  return `<svg class="themeicon" viewBox="0 0 68 38" aria-hidden="true">
    <rect width="68" height="38" rx="19" fill="var(--toggle)"/>
    <g class="orbit">
      <circle cx="19" cy="19" r="15" fill="var(--sky)"/>
      <g class="dayicon" stroke="#ffe69e" stroke-width="1.6" stroke-linecap="round">
        <circle cx="19" cy="19" r="4.2" fill="#ffe69e"/>
        ${seq(8, i => `<path transform="rotate(${45 * i} 19 19)" d="M19 10v1.6"/>`)}
      </g>
      <path class="nighticon" fill="#102d35" d="M23 10Q14 15 20 22Q23 26 28 23A9.5 9.5 0 1 1 23 10"/>
    </g>
    <g class="nighticon" color="#fef9e5">${sparkle(17, 15, 4)}${sparkle(26, 23, 3)}</g>
    <path class="dayicon" d="M39 23q1-4 5-4q4-10 10 0q4-1 5 4" fill="#fff9e5"/>
  </svg>`
}

// The chapel and cypresses share the silhouettes of the Android booklet covers.
const chapel = `<g class="chapel" transform="translate(206 144)" stroke-linejoin="round">
  <path fill="#8a5a80" d="M0 0V-31L18-50L60-34V0"/><path fill="#ffc482" d="M-17 0V-30L0-50L18-31V0"/>
  <path fill="#573356" d="M-22-27L0-56L39-53L66-29L18-29L0-47L-16-27"/>
  <path d="M-8 0V-14A8 8 0 0 1 8-14V0" fill="#6d4668"/>
  <circle cy="-32" r="5" fill="#8c5064"/><circle cy="-32" r="3" fill="#fff3b9"/>
  <path fill="#96516a" d="M20-38V-65H39V-32"/><path fill="#ffe297" d="M17-45V-65H31V-43"/>
  <path fill="#523357" d="M13-64L27-83L43-64ZM21-52V-58A3 3 0 0 1 27-58V-52"/>
  <path stroke="#523357" stroke-width="2" d="M27-94V-79M21-89H33"/>
  <path fill="#ffca7e" d="M28-8v-9a3 3 0 0 1 6 0v9M45-8v-9a3 3 0 0 1 6 0v9"/>
</g>`

function tree(x, y, scale) {
  return `<g transform="translate(${x} ${y}) scale(${scale})">
    <path fill="#302b57" d="M0-70Q-25-2-2-6V4H2V-6Q19-7 0-70"/>
    <path fill="#796796" d="M0-64Q-10-38-4-20L-2-34L3-28Q-2-41 0-64" opacity=".62"/>
  </g>`
}

function sky(desktop) {
  const clouds = desktop
    ? 'M0 100Q13 94 28 103Q50 104 67 114H0'
    : 'M0 60Q31 52 48 66Q78 50 105 73Q140 72 174 82H0M132 116Q170 105 188 111L231 119H115'
  const stars = desktop ? [[495, 26, 5], [460, 77, 3], [18, 99, 4]] : [[186, 50, 5], [214, 68, 3], [121, 107, 3]]
  stars.push([680, 83, 6], [729, 104, 3], [497, 112, 4], [652, 57, 2])
  const birds = (a, b) => `M${a}q9 0 15 5q2-9 15-11q-10 4-14 17q-6-8-16-11M${b}q7-2 11 2q3-6 11-8q-7 4-10 12q-7-5-12-6`
  const pair = desktop ? birds('418 16', '455 36') : birds('109 28', '156 51')
  return `<g class="clouds" fill="var(--cloud)">
      <path d="${clouds}M820 36Q792 24 765 40Q733 31 711 49L669 56H820M474 125Q508 112 555 125Z"/>
    </g>
    <g transform="translate(${desktop ? -151 : 0} 0)">
      <g class="sun" color="#fff4c8">
        <circle cx="550" cy="185" r="107" opacity=".18" fill="currentColor"/>
        <circle cx="550" cy="185" r="82" opacity=".25" fill="currentColor"/>
        <circle cx="550" cy="185" r="63" fill="#fff7d3"/>
        ${rays(550, 185, 71, 68)}
        <circle class="moonshade" cx="571" cy="166" r="53" fill="#173f4d"/>
      </g>
    </g>
    <g class="constellation">
      ${seq(44, i => `<circle cx="${i * 217 % 820}" cy="${i * 137 % 146}" fill="#ffedbf" r="${i % 4 === 0 ? 1.2 : 0.66}" opacity=".7"/>`)}
    </g>
    <g class="stars" color="var(--cloud)">
      ${stars.map(([x, y, size], i) => sparkle(x, y, size, 0.18 * i)).join('')}
    </g>
    <g class="birds" fill="var(--bird)">
      <path d="${pair}M${desktop ? '755 51' : '706 24'}q6-1 9 3q2-5 10-8q-6 5-9 11q-4-4-10-6"/>
      ${desktop ? '' : `<path d="${birds('560 58', '606 83')}"/>`}
    </g>`
}

function hillside(width) {
  return `<path fill="#cc91ac" d="M0 90L99 135L158 114L311 173L381 154L485 184L570 164L651 171L${width} 88V290H0"/>
    <path fill="#9378ab" d="M0 102Q162 182 255 169T428 196Q603 143 713 157L${width} 119V290H0"/>
    <path fill="#716199" d="M0 124Q116 124 284 188Q412 216 576 173Q717 152 ${width} 134V290H0"/>
    <path fill="#564578" d="M0 198Q75 138 230 192Q334 244 566 168L${width} 181V290H0"/>
    ${seq(13, i => tree(409 + i * 10, 200 - i * 1.44, 0.18 + (i % 3) * 0.1))}
    ${tree(657, 182, 1.2)}${tree(678, 178, 0.89)}${tree(692, 177, 1.03)}
    <g transform="translate(353 36)">${chapel}</g>
    <path fill="#494072" d="M0 167Q104 157 259 213Q454 221 544 176Q621 163 751 187L${width} 160V290H0"/>
    <path fill="#302955" d="M0 148Q151 142 398 267Q472 227 ${width} 152V290H0"/>
    <g fill="none" stroke-width="3" stroke="#a47db0">
      ${seq(9, i => `<path d="M0 ${155 + 14 * i}Q136 ${151 + 13 * i} ${373 - i * 10} ${262 + 7 * i}M${545 + i * 14} ${222 + i * 8}L${width} ${162 + i * 14}"/>`)}
    </g>
    <path d="M556 175C525 195 616 194 563 215C521 231 374 242 408 290H516C456 240 635 233 590 204C578 195 541 190 560 175" fill="#ffca83"/>`
}

function landscape(desktop) {
  // Center the chapel in the desktop gap and move it alongside the phone on mobile.
  const shift = desktop ? 151 : 0
  const trees = desktop
    ? [[47, 171, 1.22], [114, 195, 0.88], [73, 182, 0.93], [154, 196, 0.75], [166, 206, 0.53]]
    : [[95, 180, 1.64], [128, 195, 1.12], [77, 182, 0.91], [218, 203, 0.83], [234, 207, 0.62]]
  const flowers = `<path d="M-2 203Q46 213 68 256T196 292H-2" fill="#252144"/>
    <g color="#65639a">${sprig(20, 281, 1.36, -40)}${sprig(60, 299, 1.1, -6)}${sprig(132, 300, 0.71, 11)}</g>
    <g color="#ba83ab">${sprig(-8, 282, 0.7, -15)}${sprig(75, 304, 0.84, -49)}${sprig(108, 302, 0.72, 28)}</g>
    ${bloom(28, 246, 0.79, 21)}${bloom(59, 284, 1.13, 18, '#fff7de')}${bloom(113, 272, 0.61, 45, '#ffb08d')}
    ${bloom(161, 289, 0.58, 3)}${bloom(14, 296, 0.71, 3, '#e897a4')}${bloom(91, 260, 0.28, 5)}`
  return `<svg viewBox="0 0 820 290" class="${desktop ? 'bigScene' : 'wide'}" aria-hidden="true">
    ${sky(desktop)}
    <g transform="translate(${-shift} 0)">${hillside(820 + shift)}</g>
    ${trees.map(coords => tree(...coords)).join('')}${tree(744, 183, 1.68)}${tree(716, 192, 1.12)}
    <g>${flowers}</g><g transform="translate(820 0) scale(-1 1)">${flowers}</g>
  </svg>`
}

export function dawn() {
  return `<div class="land">${landscape(true)}${landscape(false)}</div>`
}

const lily = `<path fill="currentColor" d="M0-28Q17-13 0-2Q-17-13 0-28M-3 1Q-25 2-22-14Q-5-13-3 1M3 1Q25 2 22-14Q5-13 3 1M-2 12Q-14 18-24 3Q-6 0-2 12M2 12Q14 18 24 3Q6 0 2 12M-2 2H2V24H-2Z"/>`

export function rosaryArt() {
  const loop = seq(5, decade => seq(11, i => {
    const angle = (decade + (i ? 0.1 + (i - 1) * 0.089 : 0)) * Math.PI * 2 / 5
    const x = 180 - 101 * Math.sin(angle)
    const y = 85 + 67 * Math.cos(angle)
    const big = i === 0
    return `<g transform="translate(${x} ${y})">
      <circle r="${big ? 8.6 : 5.3}" fill="${big ? '#d99445' : 'var(--key)'}" stroke="var(--paper)" stroke-width="1.4"/>
      <circle r="${big ? 4.5 : 1.5}" cx="${big ? 0 : -1.1}" cy="${big ? 0 : -1.4}" fill="${big ? '#ffdda0' : 'var(--soft)'}" opacity=".85"/>
    </g>`
  }))
  const leaves = sprig(111, 195, 1.01, -68) + sprig(135, 181, 0.76, -120)
  return `<svg viewBox="0 0 360 234" class="rosary" aria-hidden="true">
    <ellipse cx="180" cy="85" rx="88" ry="54" fill="var(--soft)" opacity=".58"/>
    <ellipse cx="180" cy="85" rx="101" ry="67" fill="none" stroke="#c59359" stroke-width="1.7"/>
    <g color="var(--key)">
      ${sparkle(49, 54, 7)}${sparkle(31, 87, 3)}${sparkle(314, 96, 7)}${sparkle(299, 52, 4)}
      <g opacity=".82">${leaves}<g transform="translate(360 0) scale(-1 1)">${leaves}</g></g>
    </g>
    ${bloom(86, 162, 0.52, 20, '#f5c376')}${bloom(276, 157, 0.58, 22, '#f5c376')}${bloom(291, 137, 0.33, 12, 'var(--key)')}
    <g stroke="#cc9647" fill="none" stroke-width="1.7"><path d="M180 152v51"/><circle cx="180" cy="85" r="35"/></g>
    <g fill="var(--key)">
      <path d="M177 193h6v10h10v6h-10v19h-6v-19h-10v-6h10Z"/>
      ${seq(3, i => `<circle cx="180" cy="${164 + i * 10}" r="3.7"/>`)}
    </g>
    ${loop}
    <g transform="translate(180 85)" color="var(--key)">
      ${seq(12, i => `<path transform="rotate(${i * 30})" d="M0-44v4" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>`)}
      ${lily}
    </g>
  </svg>`
}

// One-based positions in the demo's 500 × 505 viewBox. Motion uses the same arc between beads.
const beadRadius = 166
export function beadPoint(n, radius = beadRadius) {
  const angle = (n - 5.5) * 0.551
  return [250 + radius * Math.sin(angle), 220 - radius * Math.cos(angle)]
}

export function wreath(step, t) {
  const garnish = `<g color="var(--stem)">${sprig(213, 448, 1.38, -131)}${sprig(127, 410, 1.02, -94)}${sprig(140, 423, 1.21, -140)}</g>
    ${bloom(117, 398, 0.93, 6, '#ffce86')}${bloom(62, 366, 0.54, 30, 'var(--key)')}${bloom(166, 434, 0.45, 32, 'var(--gold)')}`
  const points = Array.from({ length: 10 }, (_, i) => beadPoint(i + 1))
  const beads = points.map(([x, y], i) =>
    `<circle cx="${x}" cy="${y}" r="18" stroke-width="2.4" stroke="var(--key)" fill="${step > i ? 'var(--key)' : 'var(--paper)'}"/>`
  ).join('')
  const marker = `<svg class="mark" viewBox="-26 -26 52 52" aria-hidden="true" fill="currentColor">
    ${seq(12, j => `<circle transform="rotate(${30 * j})" cy="-15" r="6.5"/>`)}
  </svg><b>${step}</b>`
  const buttons = points.map(([x, y], i) => {
    const n = i + 1
    const current = step === n
    return btn(`bead${n}`, current ? marker : '', current ? 'pearl current' : 'pearl',
      t('Bead ', 'Butil ') + n, `style="--x:${x / 5}%;--y:${y / 5.05}%" aria-pressed="${current}"`)
  }).join('')
  return `<div class="wreath">
    <svg viewBox="0 0 500 505" aria-hidden="true">
      <circle cx="250" cy="220" r="${beadRadius}" fill="none" stroke="var(--stem)" stroke-width="2"/>
      ${beads}
      <g color="var(--gold)">
        ${sparkle(68, 78, 9)}${sparkle(39, 111, 4)}${sparkle(445, 103, 7)}${sparkle(459, 306, 4)}
        ${sparkle(390, 30, 4)}${sparkle(132, 262, 5)}${sparkle(357, 153, 5)}${sparkle(370, 226, 3)}
      </g>
      <g color="var(--stem)">${rays(250, 220, 94, 52)}</g>
      <circle cx="250" cy="220" r="79" fill="none" stroke="var(--gold)" stroke-width="1.5"/>
      <svg x="186" y="151" width="128" height="138" viewBox="-30 -32 60 64" fill="var(--gold)">${lily}</svg>
      ${garnish}<g transform="translate(500) scale(-1 1)">${garnish}</g>
      <path d="M250 386V468" stroke="var(--gold)" stroke-width="2"/>
      ${seq(3, i => `<circle cx="250" cy="${403 + i * 18}" r="6" fill="var(--key)"/>`)}
      <circle cx="250" cy="386" r="10" fill="var(--gold)"/>
      <path fill="var(--gold)" d="M244 452H256V468H272V478H256V502H244V478H228V468H244Z"/>
    </svg>
    ${buttons}
  </div>`
}
