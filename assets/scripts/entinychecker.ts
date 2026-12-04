import fs from 'node:fs/promises'
import { basename, join, relative } from 'node:path'
import { rootDir, worktreeDir } from './config.js'
import { success, warn } from './lib.js'


interface SlugHit {
  slug: string
  file: string
  line: number
  kind: 'Entry' | 'Page' | 'Alias'
}

const ENTRY_RE = /SearchRegistry\.Entry\(\s*"([^"]+)"/g
const PAGE_RE = /SearchRegistry\.Page\(\s*[\s\S]*?slug\s*=\s*"([^"]+)"/g
const PAGE_REGISTRATION_RE = /^[ \t]*([\w.]+\.(?:PAGE|page)),[ \t]*$/gm
const SCHEMA_PAGE_RE = /\bval \w+ = schema\(\s*"([^"]+)"/g
const SCHEMA_PREF_RE = /(?<![.\w])(?:toggle|choice|slider)\(\s*InuConfig\.(\w+)/g
const SCHEMA_ROW_RE = /\b(?:group|custom|reorder)\(\s*"([^"]+)"|\bslug\s*=\s*"([^"]+)"/g

async function readSchemaSlugs(): Promise<SlugHit[]> {
  const file = 'src/fork/ui/settings/Schemas.kt'
  const [source, config] = await Promise.all([
    fs.readFile(join(rootDir, file), 'utf8'),
    fs.readFile(join(rootDir, 'src/fork/InuConfig.kt'), 'utf8'),
  ])
  const types = new Map([...config.matchAll(/\bclass (\w+)\s*:\s*\w+Item\(\s*"([^"]+)"/g)].map(m => [m[1], m[2]]))
  const keys = new Map([...config.matchAll(/\bval (\w+)\s*=\s*(?:object\s*:\s*)?(\w+Item)\(\s*(?:"([^"]+)"|\))/g)]
    .map(m => [m[1], m[3] ?? types.get(m[2])]))
  const hits: SlugHit[] = []
  const record = (slug: string, position: number, kind: SlugHit['kind']) =>
    hits.push({ slug, file, line: source.slice(0, position).split('\n').length, kind })

  for (const match of source.matchAll(SCHEMA_PAGE_RE)) record(match[1], match.index, 'Page')
  for (const match of source.matchAll(SCHEMA_ROW_RE)) record(match[1] ?? match[2], match.index, 'Entry')
  for (const match of source.matchAll(SCHEMA_PREF_RE)) {
    const key = keys.get(match[1])
    if (!key) throw new Error(`Cannot determine settings search slug for InuConfig.${match[1]}`)
    record(key.replaceAll('_', '-'), match.index, 'Entry')
  }
  const declared = new Set(hits.map(hit => hit.slug))
  for (const match of source.matchAll(/"([^"]+)" to listOf\(([^)]*)\)/g)) {
    if (!declared.has(match[1])) continue
    for (const alias of match[2].matchAll(/"([^"]+)"/g)) record(alias[1], match.index, 'Alias')
  }
  return hits
}

async function walk(dir: string, out: string[], exts: string[] = ['.kt']) {
  for (const entry of await fs.readdir(dir, { withFileTypes: true })) {
    const full = join(dir, entry.name)
    if (entry.isDirectory()) {
      await walk(full, out, exts)
    } else if (exts.some(ext => entry.name.endsWith(ext))) {
      out.push(full)
    }
  }
}

const STRING_KEY_RE = /<string\s+name="(Inu[A-Za-z0-9_]+)"/g
const RSTRING_REF_RE = /R\.string\.(Inu[A-Za-z0-9_]+)/g
const STRING_LITERAL_REF_RE = /["'](Inu[A-Za-z0-9_]+)["']/g
const XML_STRING_REF_RE = /@string\/(Inu[A-Za-z0-9_]+)/g
const PLURAL_SUFFIX_RE = /_(zero|one|two|few|many|other)$/

function pluralStem(key: string) {
  const m = key.match(PLURAL_SUFFIX_RE)
  return m ? key.slice(0, -m[0].length) : null
}

async function findDeadStrings(): Promise<{ dead: string[], total: number }> {
  const baseFile = join(rootDir, 'src/res/values/strings_inu.xml')
  const baseXml = await fs.readFile(baseFile, 'utf8')

  const declared = new Set<string>()
  for (const m of baseXml.matchAll(STRING_KEY_RE)) declared.add(m[1])

  const sourceFiles: string[] = []
  for (const dir of ['src/fork', 'src/fork-app', 'src/kotlin', 'src/kotlin-app']) {
    const full = join(rootDir, dir)
    try {
      await walk(full, sourceFiles, ['.kt'])
    } catch (_) {}
  }
  await walk(worktreeDir, sourceFiles, ['.java'])

  const xmlFiles: string[] = []
  await walk(worktreeDir, xmlFiles, ['.xml'])
  await walk(join(rootDir, 'src/res'), xmlFiles, ['.xml'])

  const used = new Set<string>()
  for (const file of sourceFiles) {
    const content = await fs.readFile(file, 'utf8')
    for (const m of content.matchAll(RSTRING_REF_RE)) used.add(m[1])
    for (const m of content.matchAll(STRING_LITERAL_REF_RE)) used.add(m[1])
  }
  for (const file of xmlFiles) {
    const content = await fs.readFile(file, 'utf8')
    for (const m of content.matchAll(XML_STRING_REF_RE)) used.add(m[1])
  }

  const usedStems = new Set<string>()
  for (const key of used) usedStems.add(key)

  const dead: string[] = []
  for (const key of declared) {
    if (used.has(key)) continue
    const stem = pluralStem(key)
    if (stem && usedStems.has(stem)) continue
    dead.push(key)
  }
  dead.sort()

  return { dead, total: declared.size }
}

const RES_VALUE_RE = /<(string|item)\b([^>]*)>([\s\S]*?)<\/\1>/g
const FORMAT_RE = /%(\d+\$)?[-#+ 0,(]*\d*(?:\.\d+)?([a-zA-Z%])/g

function checkResValue(raw: string): string[] {
  const errs: string[] = []
  const body = raw.replace(/<!\[CDATA\[[\s\S]*?\]\]>/g, '').replace(/<\/?[A-Za-z][^>]*>/g, '')
  const trimmed = body.trim()
  const quoted = trimmed.length >= 2 && trimmed.startsWith('"') && trimmed.endsWith('"')
  const inner = quoted ? trimmed.slice(1, -1) : body
  if (/(?<!\\)&(?!(amp|lt|gt|quot|apos|#\d+|#x[0-9a-fA-F]+);)/.test(raw)) errs.push('bare &')
  if (!quoted && /(?<!\\)'/.test(inner)) errs.push("unescaped '")
  if ((inner.match(/(?<!\\)"/g) ?? []).length % 2 === 1) errs.push('unbalanced "')
  if (/\\u(?![0-9a-fA-F]{4})/.test(body)) errs.push('malformed \\u escape')
  let plain = 0
  let positional = 0
  for (const m of body.matchAll(FORMAT_RE)) {
    if (m[2] === '%' || m[2] === 'n') continue
    if (m[1]) positional++
    else plain++
  }
  if (plain > 1) errs.push('multiple non-positional format args')
  if (plain > 0 && positional > 0) errs.push('mixed positional and non-positional format args')
  return errs
}

async function checkResourceFiles(): Promise<number> {
  const files: string[] = []
  await walk(join(rootDir, 'src/res'), files, ['.xml'])
  let problems = 0
  for (const file of files) {
    const rel = relative(rootDir, file).replaceAll('\\', '/')
    if (!/\/values[^/]*\/[^/]+\.xml$/.test(rel)) continue
    const content = await fs.readFile(file, 'utf8')
    const seen = new Map<string, number>()
    for (const m of content.matchAll(RES_VALUE_RE)) {
      const line = content.slice(0, m.index).split('\n').length
      const name = m[2].match(/\bname="([^"]+)"/)?.[1]
      if (m[1] === 'string' && name) {
        if (seen.has(name)) {
          console.log(`  ${rel}:${line}  duplicate "${name}" (first at line ${seen.get(name)})`)
          problems++
        }
        seen.set(name, line)
      }
      if (m[1] === 'item' && !/quantity=/.test(m[2])) continue
      for (const err of checkResValue(m[3])) {
        console.log(`  ${rel}:${line}  ${name ?? '?'}: ${err}`)
        problems++
      }
    }
    const opens = (content.match(/<string\b/g) ?? []).length
    const closes = (content.match(/<\/string>/g) ?? []).length
    if (opens !== closes) {
      console.log(`  ${rel}  unbalanced <string> tags (${opens} open, ${closes} close)`)
      problems++
    }
  }
  return problems
}

const CONFIG_ITEM_RE = /val ([A-Z][A-Z0-9_]+)\s*=\s*\w*Item\(/g
const CONSTANT_RE = /[A-Z][A-Z0-9_]+/g

async function findUnreadConfigItems(): Promise<{ unread: string[], total: number }> {
  const forkDir = join(rootDir, 'src', 'fork')
  const config = await fs.readFile(join(forkDir, 'InuConfig.kt'), 'utf8')
  const names = [...config.matchAll(CONFIG_ITEM_RE)].map(m => m[1])
  const files: string[] = []
  await walk(forkDir, files, ['.kt', '.java'])
  await walk(join(worktreeDir, 'TMessagesProj', 'src'), files, ['.java'])
  const used = new Set<string>()
  for (const file of files) {
    const rel = relative(forkDir, file).replace(/\\/g, '/')
    if (rel === 'InuConfig.kt' || rel.startsWith('ui/settings/')) continue
    for (const token of (await fs.readFile(file, 'utf8')).match(CONSTANT_RE) ?? []) used.add(token)
  }
  return { unread: names.filter(n => !used.has(n)), total: names.length }
}

async function main() {
  if (process.argv.includes('--res-only')) {
    process.exitCode = (await checkResourceFiles()) === 0 ? 0 : 1
    return
  }

  const files: string[] = []
  for (const dir of ['src/fork', 'src/fork-app', 'src/kotlin']) {
    const full = join(rootDir, dir)
    try {
      await walk(full, files)
    } catch (_) {}
  }

  const hits = await readSchemaSlugs()
  const registryFile = 'src/fork/SearchRegistry.kt'
  const registry = await fs.readFile(join(rootDir, registryFile), 'utf8')
  const registered = new Set<string>()
  for (const match of registry.matchAll(PAGE_REGISTRATION_RE)) {
    if (registered.has(match[1])) {
      const line = registry.slice(0, match.index).split('\n').length
      warn(`Duplicate settings page registration ${match[1]} at ${registryFile}:${line}`)
      process.exitCode = 1
    }
    registered.add(match[1])
  }
  const registeredClasses = new Set([...registered].filter(ref => ref.endsWith('.PAGE'))
    .map(ref => ref.split('.').at(-2)))

  for (const file of files) {
    if (!registeredClasses.has(basename(file, '.kt'))) continue
    const content = await fs.readFile(file, 'utf8')
    const relPath = relative(rootDir, file).replaceAll('\\', '/')

    for (const re of [ENTRY_RE, PAGE_RE]) {
      re.lastIndex = 0
      let match: RegExpExecArray | null
      while ((match = re.exec(content))) {
        const line = content.slice(0, match.index).split('\n').length
        hits.push({
          slug: match[1],
          file: relPath,
          line,
          kind: re === ENTRY_RE ? 'Entry' : 'Page',
        })
      }
    }
    if (content.includes('SearchRegistry.Page(')) {
      for (const match of content.matchAll(/\baliases\s*=\s*listOf\(([^)]*)\)/g)) {
        const line = content.slice(0, match.index).split('\n').length
        for (const alias of match[1].matchAll(/"([^"]+)"/g)) {
          hits.push({ slug: alias[1], file: relPath, line, kind: 'Alias' })
        }
      }
    }
  }

  const bySlug = new Map<string, SlugHit[]>()
  for (const hit of hits) {
    const list = bySlug.get(hit.slug) ?? []
    list.push(hit)
    bySlug.set(hit.slug, list)
  }

  const duplicates = [...bySlug.entries()].filter(([, list]) => list.length > 1)

  if (duplicates.length === 0) {
    success(`No duplicate SearchRegistry slugs across ${hits.length} registered names`)
  } else {
    warn(`Found ${duplicates.length} duplicate SearchRegistry slug(s):`)
    for (const [slug, list] of duplicates) {
      console.log(`\n  "${slug}"`)
      for (const hit of list) {
        console.log(`    ${hit.kind}  ${hit.file}:${hit.line}`)
      }
    }
    process.exitCode = 1
  }

  const resProblems = await checkResourceFiles()
  if (resProblems === 0) {
    success('All values/*.xml resources are aapt2-safe')
  } else {
    warn(`Found ${resProblems} resource problem(s) that can break aapt2 (see above)`)
    process.exitCode = 1
  }

  const { dead, total } = await findDeadStrings()
  if (dead.length === 0) {
    success(`No dead strings across ${total} entries in values/strings_inu.xml`)
  } else {
    warn(`Found ${dead.length} dead string(s) in values/strings_inu.xml (unreferenced by any R.string.*, literal lookup, @string/ in XML, or plural stem):`)
    for (const key of dead) {
      console.log(`  ${key}`)
    }
    console.log(`\n  Remove from values/strings_inu.xml and every values-<locale>/strings_inu.xml.`)
    process.exitCode = 1
  }

  const { unread, total: configTotal } = await findUnreadConfigItems()
  if (unread.length === 0) {
    success(`Every InuConfig item (${configTotal}) is read outside InuConfig and the settings pages`)
  } else {
    warn(`Found ${unread.length} InuConfig item(s) that nothing outside InuConfig and ui/settings reads (a toggle without a hook, or an inugram leftover):`)
    for (const name of unread) {
      console.log(`  ${name}`)
    }
  }
}

main()
