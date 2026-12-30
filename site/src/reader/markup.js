// Drawable paths from the Prayerbook Android study, including Lucide icons.
function icon(path, size, weight, fill = 'none') {
  return `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="${fill}">
    <path stroke="currentColor" stroke-width="${weight}" stroke-linecap="round"
      stroke-linejoin="round" d="${path}" />
  </svg>`
}

export const glyphs = {
  status: '<svg width="65" height="18" viewBox="0 0 65 18" fill="currentColor"><path d="M1 5Q9-2 17 5L9 15Z"></path><path d="M21 15 34 2v13Z"></path><rect x="41" y="3" width="21" height="12" rx="3.4" fill="none" stroke="currentColor" stroke-width="1.5"></rect><rect x="43" y="5" width="15" height="8" rx="1.6"></rect><path d="M64 7v4" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"></path></svg>',
  back: icon('M19 12H5 M12 5L5 12 12 19', 23, 1.75),
  next: icon('M9 18L15 12 9 6', 18, 1.75),
  settings: icon('M14 17H5 M19 7H10 M17,14A3,3,0,0,0,17,20A3,3,0,0,0,17,14Z M7,4A3,3,0,0,0,7,10A3,3,0,0,0,7,4Z', 23, 1.75),
  wave: icon('M2 10V13 M6 6V17 M10 3V21 M14 8V15 M18 5V18 M22 10V13', 16, 1.75),
  guide: icon('M12 5V21 M20.001 19A2 2 0 0 0 22 17V5A2 2 0 0 0 20.001 3L16 3.002A5 5 0 0 0 12 5 5 5 0 0 0 8 3H4A2 2 0 0 0 2 5V17A2 2 0 0 0 3.999 19H8A5 5 0 0 1 12 21 5 5 0 0 1 16 19Z', 18, 1.75),
  family: icon('M3 10L12 3L21 10M5 9V21H19V9M12 17C4 12 10 9 12 12C14 9 20 12 12 17Z', 18, 1.7),
  forward: icon('M9 18L15 12 9 6', 16, 1.75),
  previous: icon('M6,5V19M19,6L9,12L19,18Z', 26, 1.85),
  pause: icon('M15,3H18A1,1,0,0,1,19,4V20A1,1,0,0,1,18,21H15A1,1,0,0,1,14,20V4A1,1,0,0,1,15,3Z M6,3H9A1,1,0,0,1,10,4V20A1,1,0,0,1,9,21H6A1,1,0,0,1,5,20V4A1,1,0,0,1,6,3Z', 32, 1.75, 'currentColor'),
  skip: icon('M18,5V19M5,6L15,12L5,18Z', 26, 1.85),
  music: icon('M19 6L13.8 2.1A0.5 0.5 0 0 0 13 2.5V18 M13 18A4 4 0 1 1 5 18A4 4 0 1 1 13 18', 23, 1.9),
  play: icon('M5 5A2 2 0 0 1 8.008 3.272L20.005 10.27A2 2 0 0 1 20.008 13.728L8.008 20.728A2 2 0 0 1 5 19Z', 32, 1.75, 'currentColor'),
}

const repeat = (count, draw) => Array.from({ length: count }, (_, index) => draw(index)).join('')

function waves() {
  const bars = repeat(47, i => {
    const height = 2 + Math.sin((i + 1) * .56) ** 2 * (4 + 24 * Math.sin(i * .153) ** 2) * (i % 2 ? .84 : 1)
    return `<path stroke-opacity="${.34 + (i % 7) / 10}" style="--i:${(i * 7) % 13}"
      d="M${19 + i * 7} ${50 - height}v${height * 2}"/>`
  })
  return `<svg class="audioart" viewBox="0 0 360 100">
    <g stroke="var(--key)" stroke-width="3.2" stroke-linecap="round">${bars}</g>
    <circle cx="180" cy="50" r="48" fill="var(--paper)"/>
    <g transform="translate(180 50)" fill="var(--soft)">
      ${repeat(12, i => `<circle cy="-30" r="12" transform="rotate(${30 * i})"/>`)}
      <circle r="32"/>
      <path fill="var(--deep)" d="M-4-21H4L3-9H17V-2H3L4 21H-4L-3-2H-17V-9H-3Z"/>
    </g>
  </svg>`
}

// Rounded 12-lobed marker used for the current bead in the app.
const marker = Array.from({ length: 120 }, (_, i) => {
  const a = i * Math.PI / 60
  const r = 47 + 3 * Math.cos(12 * a)
  return `${50 + r * Math.cos(a)}% ${50 + r * Math.sin(a)}%`
}).join(',')

export function thread(bead, t) {
  const points = Array.from({ length: 10 }, (_, i) => {
    const x = 22 + 36.45 * i
    return { x, y: 44 - 35 * ((x - 186) / 188) ** 2 }
  })
  const current = points[bead - 1]
  const beads = points.map(({ x, y }, i) => {
    if (i === bead - 1) return ''
    const done = i < bead
    return `<circle cx="${x}" cy="${y}" r="6.3" stroke-width="1.2"
      stroke="var(${done ? '--key' : '--sub'})" fill="var(${done ? '--key' : '--raised'})"/>`
  }).join('')
  return `<div class="strand">
    <svg width="372" height="64" viewBox="0 0 372 64">
      <path d="M-2 9 Q186 79 374 9" fill="none" stroke="var(--line)" stroke-width="1.75"/>
      ${beads}
    </svg>
    <b class="chosen" style="left:${current.x}px;top:${current.y}px;clip-path:polygon(${marker})">${bead}</b>
  </div>
  <div class="beadLabel">${t(`Bead ${bead} of 10`, `Butil ${bead} sa 10`)}${glyphs.forward}</div>`
}

function verse(speaker, words) {
  return `<div class="verse">
    <span class="wash"></span>
    <div class="speaker">${speaker}</div>
    <p>${words}</p>
  </div>`
}

export function screen(t) {
  return `<div class="root">
    <div class="status"><span>7:18</span>${glyphs.status}</div>
    <div class="bar">
      <span class="icon">${glyphs.back}</span>
      <div class="topic">
        <div class="steps"><i></i><i></i><i></i><i></i><i></i></div>
        <span>${t('The Annunciation', 'Ang Pagbati ng Anghel kay Maria')}${glyphs.next}</span>
      </div>
      <span class="icon tinted">${glyphs.settings}</span>
    </div>
    <div class="flow">
      <div class="paper">
        ${waves()}
        <div class="title">${t('Hail Mary', 'Aba Ginoong Maria')}</div>
        <div class="set">${glyphs.wave}${t('Pray with me', 'Sabay tayo')}${glyphs.next}</div>
        ${verse(glyphs.guide + t('Guide', 'Gabay'), t(
          'Hail Mary, full of grace, the Lord is with thee. Blessed art thou among women, and blessed is the fruit of thy womb, Jesus.',
          'Aba Ginoong Maria, napupuno ka ng grasya. Ang Panginoon ay sumasaiyo. Bukod kang pinagpala sa babaeng lahat, at pinagpala naman ang iyong anak na si Hesus.'
        ))}
        ${verse(glyphs.family + t('All', 'Lahat'), t(
          'Holy Mary, Mother of God, pray for us sinners, now and at the hour of our death. Amen.',
          'Santa Maria, Ina ng Diyos, ipanalangin mo kaming makasalanan, ngayon at kung kami’y mamamatay. Amen.'
        ))}
      </div>
    </div>
    <div class="dock">
      <div class="thread">${thread(5, t)}</div>
      <div class="transport">
        <span class="tiny">0.9×</span>
        <span class="icon skip">${glyphs.previous}</span>
        <span class="icon play">${glyphs.play}</span>
        <span class="icon skip">${glyphs.skip}</span>
        <span class="icon">${glyphs.music}</span>
      </div>
    </div>
    <div class="navline"></div>
  </div>`
}
