// The note of a release android-<version> (docs/specs/app-update.md § 3.3 and § 3.5, P41.18.7, P41.18.9): the 10 latest
// dates of app/src/main/assets/nouveautes.md between <!-- nouveautes --> and <!-- /nouveautes -->, the hidden line of
// what the APK asks of a phone, <!-- toolmap: minSdk=… abis=… -->, read from `aapt2 dump badging`, then the technical
// paragraph. The same block and the same line as WhatsNew.noteBlock and ApkRequirements.toNoteLine in :core.
//
//   node tools/release/release-note.mjs <nouveautes.md> <badging.txt> <paragraph> > note.md
//
// It fails, and nothing is published, when the badging gives no minSdk or no native code: an app could not tell
// whether the version goes on its phone (§ 3.3).

import { readFileSync } from 'node:fs';
import { pathToFileURL } from 'node:url';

export const NOTE_DATES = 10;
export const KNOWN_ABIS = ['arm64-v8a', 'armeabi-v7a', 'x86', 'x86_64'];

/** The sections of the file: [{ date, lines: ['<emoji> <text>'] }], in their order; comments skipped. */
export function parseWhatsNew(text) {
  const sections = [];
  let current = null;
  let inComment = false;
  for (const raw of text.split(/\r?\n/)) {
    const line = raw.trim();
    if (inComment) {
      if (line.includes('-->')) inComment = false;
      continue;
    }
    if (line.startsWith('<!--')) {
      inComment = !line.includes('-->');
      continue;
    }
    const date = /^##\s+(\d{4}-\d{2}-\d{2})\s*$/.exec(line);
    if (date) {
      if (current && current.lines.length > 0) sections.push(current);
      current = { date: date[1], lines: [] };
      continue;
    }
    const item = /^-\s+(\S+)\s+(.+?)\s*$/.exec(line);
    if (item && current) current.lines.push(`${item[1]} ${item[2]}`);
  }
  if (current && current.lines.length > 0) sections.push(current);
  return sections;
}

/** The block of the note, as WhatsNew.noteBlock writes it. */
export function noteBlock(text) {
  let out = '<!-- nouveautes -->\n';
  for (const section of parseWhatsNew(text).slice(0, NOTE_DATES)) {
    out += `## ${section.date}\n`;
    for (const line of section.lines) out += `- ${line}\n`;
    out += '\n';
  }
  return out + '<!-- /nouveautes -->';
}

/** { minSdk, abis } from `aapt2 dump badging`; throws when either is missing. */
export function requirements(badging) {
  const sdk = /^(?:minSdkVersion|sdkVersion):'(\d{1,3})'/m.exec(badging);
  if (!sdk) throw new Error('aapt2 badging: no minSdkVersion');
  const native = /^native-code:(.*)$/m.exec(badging);
  const abis = native ? [...native[1].matchAll(/'([^']+)'/g)].map((m) => m[1]).filter((a) => KNOWN_ABIS.includes(a)) : [];
  if (abis.length === 0) throw new Error('aapt2 badging: no native code for a known processor');
  return { minSdk: Number(sdk[1]), abis: [...new Set(abis)] };
}

/** The hidden line, as ApkRequirements.toNoteLine writes it. */
export function requirementsLine({ minSdk, abis }) {
  return `<!-- toolmap: minSdk=${minSdk} abis=${abis.join(',')} -->`;
}

export function releaseNote(whatsNew, badging, paragraph) {
  return `${noteBlock(whatsNew)}\n${requirementsLine(requirements(badging))}\n\n${paragraph}\n`;
}

if (import.meta.url === pathToFileURL(process.argv[1] ?? '').href) {
  const [whatsNewPath, badgingPath, paragraph] = process.argv.slice(2);
  if (!whatsNewPath || !badgingPath || !paragraph) {
    console.error('usage: release-note.mjs <nouveautes.md> <badging.txt> <paragraph>');
    process.exit(2);
  }
  process.stdout.write(releaseNote(readFileSync(whatsNewPath, 'utf8'), readFileSync(badgingPath, 'utf8'), paragraph));
}
