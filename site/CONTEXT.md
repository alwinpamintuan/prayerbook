# Prayerbook website

The public [English](https://alwinpamintuan.github.io/prayerbook/) and [Filipino](https://alwinpamintuan.github.io/prayerbook/fil/) pages introduce the Android app and Windows editor. The Rosary is a silent interaction sample. It has no access to app data.

## Inputs

- [Bloom artwork](src/art.js), [bilingual page](src/pages/%5B...locale%5D.astro), [interface copy](src/ui.js) and [reader preview](src/reader/index.js).
- [Screens](public/screens) use approved sample data. Android captures come from the 0.12 blue-theme design study. The Studio views come from the English and Filipino Evening Prayers test album. The social preview shows the rendered English page.
- Lora and Manrope mirror the Android font resources. The [license files](public/licenses) cover those fonts and the bundled Lucide icons. The Annunciation follows the [artwork notes](../design/artwork.md).

## Process

With Node 24 and npm, run these commands from this directory.

```sh
npm ci
npm run dev
```

Open [the local site](http://localhost:4321/prayerbook/). Use the header for language and theme. Only the theme is saved locally. All asset URLs must work under the project path in [Astro's config](astro.config.mjs).

## Outputs

The [Pages workflow](../.github/workflows/pages.yml) builds and tests site changes on pull requests. A qualifying push or manual run on main deploys only `site/dist`. Use the GitHub Pages environment to inspect a deployment. Changes to the Android app or Studio alone do not redeploy the website.

Downloads stay informational until 1.0. At launch, replace the notices with the approved signed artifacts from the published stable release and update the download tests. Do not link family builds, tags, or CI artifacts as downloads.

## Check

```sh
npm audit
npm run build
npx playwright install chromium --only-shell
npm test
npm run preview
```

Browser tests use the built output. Check both languages at phone and desktop widths. Compare the moving speaker highlight, dark screens, tour swipes and tenth-bead flowers with the approved Bloom design. Confirm enlarged text fits and reduced motion stops automatic playback. Keep recordings, personal data and machine-specific captures out of the site.
