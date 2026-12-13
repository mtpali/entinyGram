import type { SvgToDrawableOptions } from './svg-to-vector.js'
import { readFileSync } from 'node:fs'
import { dirname, join, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

export const upstreamUrl = 'https://github.com/TelegramMessenger/Telegram-Android'
export const rootDir = resolve(dirname(fileURLToPath(import.meta.url)), '../..')
export const worktreeDir = join(rootDir, 'worktree')
export const patchesDir = join(rootDir, 'patches')
export const upstreamCommitFile = join(rootDir, 'upstream-commit')
export const assetsDir = join(rootDir, 'src/res/assets')

export const debugAppId = 'ua.entaytion.entinygram'
// commit authorship that counts as entinyGram's own; anything else came in through inugram
export const forkAuthorEmails = ['entaytion@gmail.com']
export interface SubmodulePatch {
  submodule: string
  patch: string
}

const wallet = 'TMessagesProj/jni/wallet-engine'
const media = 'TMessagesProj_Modules/media'
function nativePatch(submodule: string, name: string): SubmodulePatch {
  return {
    submodule,
    patch: join(rootDir, `patches-native/${name}.patch`),
  }
}

// changes carried against a submodule's pinned commit, applied to its working tree after
// `git submodule update --init`. the pin stays upstream's, so nothing here needs a fork.
export const submodulePatches: SubmodulePatch[] = [
  nativePatch(wallet, 'wallet-engine-private-key'),
  nativePatch(media, 'media-auto-quality'),
  nativePatch(media, 'media-format-document-id'),
]

export interface ForkSyncFile {
  source: string
  target: string
  directory?: boolean
}

const resTarget = 'TMessagesProj/src/main/res'
function res(source: string, dir: string, extra: Partial<ForkSyncFile> = {}): ForkSyncFile {
  return { source: `src/res/${source}`, target: `${resTarget}/${dir}`, ...extra }
}

// a new locale needs a values-<iso>/strings_inu.xml, an entry here, and a localeFilters entry in
// TMessagesProj_App/build.gradle (entiny__build-configuration)
const locales = ['fa']
const splashColorDirs = ['values', 'values-night-v31', 'values-v34']

export const forkSyncFiles: ForkSyncFile[] = [
  res('xml/provider_paths.xml', 'xml'),
  // code
  { source: 'src/fork', target: 'TMessagesProj/src/inu/kotlin/desu/inugram', directory: true },
  { source: 'src/fork-app', target: 'TMessagesProj_App/src/main/kotlin/desu/inugram', directory: true },
  { source: 'src/kotlin-osmdroid', target: 'TMessagesProj/src/main/kotlin-osmdroid/desu/inugram/helpers/maps/osm', directory: true },
  { source: 'src/core', target: 'InuCore', directory: true },
  { source: 'src/vendor/google_material', target: 'TMessagesProj/src/main/java/google_material', directory: true },
  // values
  res('animator/*.xml', 'animator'),
  ...splashColorDirs.map(dir => res(`${dir}/colors_inu_splash.xml`, dir)),
  res('values-v31/*_inu_splash.xml', 'values-v31'),
  res('mipmap-anydpi-v26/inu_splash_concept_*.xml', 'mipmap-anydpi-v26'),
  res('values/strings_inu.xml', 'values'),
  res('values/ids_inu.xml', 'values'),
  res('values/styles_inu.xml', 'values'),
  ...locales.map(iso => res(`values-${iso}/strings_inu.xml`, `values-${iso}`)),
  res('values-night/styles.xml', 'values-night'),
  // drawables
  res('drawable/icplaceholder.jpg', 'drawable'),
  res('drawable/sticker.webp', 'drawable'),
  res('drawable-xxhdpi/*', 'drawable-xxhdpi'),
  res('drawable/solar/*', 'drawable'),
  res('drawable/*.xml', 'drawable'),
  // assets
  { source: 'src/res/assets/icon_packs', target: 'TMessagesProj/src/main/assets/icon_packs', directory: true },
  { source: 'src/res/assets/*', target: 'TMessagesProj/src/main/assets' },
  res('raw/*', 'raw'),
  // launcher icons, produced by `bun run generate-icons`
  res('launcher/generated/drawable/*', 'drawable'),
  res('launcher/generated/mipmap/*', 'mipmap-anydpi-v26'),
  res('launcher/concepts/webp/*', 'drawable-nodpi'),
  res('launcher/concepts/generated/mipmap/*', 'mipmap-anydpi-v26'),
  { source: 'src/res/launcher/generated/mipmap-debug/*', target: 'TMessagesProj_App/src/debug/res/mipmap-anydpi-v26' },
  { source: 'src/firebase/google-services.json', target: 'TMessagesProj' },
  { source: 'src/firebase/google-services.json', target: 'TMessagesProj_App' },
  { source: 'src/google-services.json', target: 'TMessagesProj' },
  { source: 'src/google-services.json', target: 'TMessagesProj_App' },
]

for (const density of ['mdpi', 'hdpi', 'xhdpi', 'xxhdpi', 'xxxhdpi']) {
  for (const type of ['mipmap', 'drawable']) {
    forkSyncFiles.push(res(`launcher/generated/${type}-${density}/*`, `${type}-${density}`))
  }
}

export interface IconSet {
  options?: SvgToDrawableOptions
  filePrefix?: string
  icons: string[]
}

export interface IconPack {
  icons: Record<string, { body: string, width?: number, height?: number }>
  width?: number
  height?: number
}

export const loadIconPack = (prefix: string): IconPack => {
  const path = prefix === 'tabler' ? '@iconify-json/tabler/icons.json' : 'entiny-icons/icons.json'
  return JSON.parse(readFileSync(join(rootDir, 'node_modules', path), 'utf8'))
}

// every glyph here becomes a vector drawable `inu_<set>_<name>` when `bun run setup` runs
export const ICON_SETS: Record<string, IconSet> = {
  'entiny': { filePrefix: 'entiny', icons: Object.keys(loadIconPack('entiny').icons).filter(name => !/plugin|recent[-_]chat|cache[-_]recent/.test(name)) },
  'tabler': {
    options: { overrideStrokeWidth: 1.67, paddingInset: 1 },
    icons: [
      'brand-telegram', 'cloud', 'credit-card', 'currency-bitcoin', 'currency-ethereum', 'currency-solana',
      'device-floppy', 'diamond', 'heart', 'list', 'menu-2', 'pig-money', 'server', 'terminal-2', 'trash-x', 'world',
    ],
  },
}
