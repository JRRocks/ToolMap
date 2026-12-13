// node --test tools/release/release-note.test.mjs
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { noteBlock, parseWhatsNew, releaseNote, requirements } from './release-note.mjs';

const BADGING = `package: name='fr.toolmap' versionCode='401101' versionName='0.4.1101'
minSdkVersion:'26'
targetSdkVersion:'37'
application-label:'ToolMap'
native-code: 'arm64-v8a' 'armeabi-v7a' 'x86_64'
`;

const FILE = `# Nouveautés de ToolMap
<!-- Une ligne courte par changement.
     Quatre lignes au plus. -->

## 2026-12-15
- ⏯️ Une mise à jour coupée reprend où elle s'était arrêtée
- 📦 34 Mo à télécharger au lieu de 83

## 2026-11-25
- 👥 Nouveau mode Opération : allez le tester en groupe
`;

test('the block and the hidden line', () => {
  const note = releaseNote(FILE, BADGING, 'APK de release.');
  assert.equal(
    note,
    '<!-- nouveautes -->\n## 2026-12-15\n- ⏯️ Une mise à jour coupée reprend où elle s\'était arrêtée\n' +
      '- 📦 34 Mo à télécharger au lieu de 83\n\n## 2026-11-25\n- 👥 Nouveau mode Opération : allez le tester en groupe\n\n' +
      '<!-- /nouveautes -->\n<!-- toolmap: minSdk=26 abis=arm64-v8a,armeabi-v7a,x86_64 -->\n\nAPK de release.\n',
  );
});

test('ten dates at most', () => {
  let file = '';
  for (let d = 28; d >= 10; d--) file += `## 2026-11-${d}\n- 🔧 Ligne ${d}\n`;
  assert.equal(parseWhatsNew(noteBlock(file)).length, 10);
});

test('no minSdk or no native code fails', () => {
  assert.throws(() => requirements(BADGING.replace("minSdkVersion:'26'\n", '')), /minSdkVersion/);
  assert.throws(() => requirements(BADGING.replace(/^native-code.*$/m, '')), /native code/);
  assert.throws(() => requirements(BADGING.replace(/^native-code.*$/m, "native-code: 'mips'")), /native code/);
});

test('the file of the app gives a block', () => {
  const file = readFileSync(new URL('../../app/src/main/assets/nouveautes.md', import.meta.url), 'utf8');
  const sections = parseWhatsNew(file);
  assert.ok(sections.length > 0);
  assert.match(noteBlock(file), /^<!-- nouveautes -->\n## \d{4}-\d{2}-\d{2}\n- /);
});
