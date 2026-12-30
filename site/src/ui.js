const icons = import.meta.glob('./icons/*.svg', { eager: true, query: '?raw', import: 'default' })
export function ic(name) {
  const svg = icons[`./icons/${name}.svg`]
  if (!svg) throw new Error(`Unknown icon ${name}`)
  return svg.slice(svg.indexOf('<svg')).replace(/class="lucide [^"]+"/, 'class="ic" aria-hidden="true"')
}

// Button text and attributes come only from this site's own translations and icons.
export function btn(key, body, cls = '', name = '', attrs = '') {
  const label = name ? `aria-label="${name}" title="${name}"` : ''
  return `<button type="button" data-go="${key}" class="${cls}" ${label} ${attrs}>${body}</button>`
}
export function makeContent(lang) {
  const t = (english, filipino) => (lang ? filipino : english)
  const src = (id, night = false) => {
    const palette = id === 'studio' ? '' : night ? 'dark' : 'day'
    return `${import.meta.env.BASE_URL}screens/${lang ? 'fil' : 'en'}${palette}${id}.webp`
  }
  const demoText = (step, example, changed) => ({
    name: example ? 'Aba Ginoong Maria' : 'Hail Mary',
    count: example ? `Butil ${step} sa 10` : `Bead ${step} of 10`,
    switchLabel: example
      ? t('Switch to English', 'Lumipat sa Ingles')
      : t('Switch to Filipino', 'Lumipat sa Filipino'),
    status: changed ? t(`Your place is still on bead ${step}.`, `Nasa butil ${step} ka pa rin.`) : '',
  })
  const tour = () => [
    [
      1,
      t('Choose your pace', 'Piliin ang bilis mo'),
      t(
        'Pray with a guide, leave time for your response, or follow in silence. The English Hail Mary includes two voices. Filipino uses timed text.',
        'Sumabay sa gabay, maglaan ng oras sa pagtugon, o magdasal nang tahimik. May dalawang tinig ang Hail Mary sa Ingles. May takdang oras ang teksto sa Filipino.',
      ),
    ],
    [
      2,
      t('Reflect on each mystery', 'Pagnilayan ang bawat misteryo'),
      t(
        'See a painting and a short reflection before each decade. Return to the same bead whenever you’re ready.',
        'Bago ang bawat dekada, tingnan ang larawan at basahin ang pagninilay. Bumalik sa parehong butil kapag handa ka na.',
      ),
    ],
    [
      5,
      t('Use your own rosary', 'Gamitin ang sariling rosaryo'),
      t(
        'Keep your beads in hand. See the order of prayers at a glance while the ten Hail Marys share one line.',
        'Hawakan ang iyong rosaryo. Tingnan ang pagkakasunod ng mga dasal sa isang pahina, na may isang hanay para sa sampung Aba Ginoong Maria.',
      ),
    ],
    [
      6,
      t('Make room for silence', 'Maglaan ng katahimikan'),
      t(
        'Pause for a minute or stay as long as you like. Even when the timer ends, you decide when to continue.',
        'Tumigil ng isang minuto o manatili hangga’t gusto mo. Kahit tapos na ang oras, ikaw ang magpapasya kung kailan magpapatuloy.',
      ),
    ],
  ]
  const nav = () =>
    `<a href="#tour">${t('App tour', 'Silip sa app')}</a><a href="#demo">Demo</a><a href="#studio">Studio</a><a href="#downloads">${t('Downloads', 'Mga download')}</a>`
  return { t, src, demoText, tour, nav }
}
