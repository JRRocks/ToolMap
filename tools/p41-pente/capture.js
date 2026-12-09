// Turns each screen card of docs/previews/p41-pente-zone/ecrans/*.html into a PNG at device scale 2.
//   node capture.js <ecrans dir> <output dir> [name filter] [--boxes <file.json>]
// With --boxes, also writes where each banner (.ban) and sheet of a screen lies, in dp from the top of the screen.
// With --phone <scale>, shoots the .phone element alone at that device scale (2.625 = the 1080 x 2400 px of the
// captures), for the calibration pages ecrans/_calib-*.html.
// Also reports, for the title and the caption of each card, a guillemet alone at the end (« ) or at the start ( »)
// of a line, a short quotation (16 characters or less, « DD ▾ ») cut over two lines, a % or ° alone at the start
// of a line (the generator ties them with no-break spaces), a range of numbers cut at its hyphen or en dash
// (« 58- » / « 70 % ») or a word cut at one of its hyphens: the name of an image (« 15- » / « calques-A »), of a
// capture (« rando-hiver- » / « z14-mode-nuit »), a date or a compound word (the generator wraps them in a span that
// does not wrap), a spaced en dash at the start of a line (« Chamonix » / « – Zermatt » : a no-break space before
// it), a « : », « ; », « ? » or « ! » at the start of a line, « SCAN 25 » or a multiplication (« × 0,40 ») cut
// over two lines (no-break spaces); a card's title in more than one block beside its number (its row is a flex box:
// each element or bare text in it is a column). Then the same for the titles and the paragraphs of index.html,
// when the output directory has one.
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');

const typography = (selector) => {
  const found = [];
  for (const el of document.querySelectorAll(selector)) {
    const chars = [];
    const walker = document.createTreeWalker(el, NodeFilter.SHOW_TEXT);
    for (let n = walker.nextNode(); n; n = walker.nextNode()) {
      for (let i = 0; i < n.data.length; i++) {
        const r = document.createRange();
        r.setStart(n, i);
        r.setEnd(n, i + 1);
        const rect = r.getClientRects()[0];
        if (rect) chars.push({ c: n.data[i], top: rect.top });
      }
    }
    const seen = (from, step) => {
      for (let j = from + step; j >= 0 && j < chars.length; j += step) {
        if (!/[\s\u2060]/.test(chars[j].c)) return chars[j];
      }
      return null;
    };
    const around = (i) => chars.slice(Math.max(0, i - 24), i + 8).map((x) => x.c).join('');
    chars.forEach((ch, i) => {
      const next = seen(i, 1);
      const prev = seen(i, -1);
      if (ch.c === '«' && next && next.top > ch.top + 3) found.push(`« ends a line: ${around(i)}`);
      if (ch.c === '»' && prev && prev.top + 3 < ch.top) found.push(`» starts a line: ${around(i)}`);
      if ((ch.c === '%' || ch.c === '°') && prev && /\d/.test(prev.c) && prev.top + 3 < ch.top) {
        found.push(`${ch.c} starts a line: ${around(i)}`);
      }
      if (/[-\u2011–]/.test(ch.c) && prev && next && /\d/.test(prev.c) && /\d/.test(next.c)
          && (next.top > ch.top + 3 || prev.top + 3 < ch.top)) {
        found.push(`range cut: ${around(i)}`);
      }
      if (ch.c === '–' && prev && prev.top + 3 < ch.top && !(/\d/.test(prev.c) && next && /\d/.test(next.c))) {
        found.push(`– starts a line: ${around(i)}`);
      }
      if (/[:;?!]/.test(ch.c) && prev && prev.top + 3 < ch.top) found.push(`${ch.c} starts a line: ${around(i)}`);
      if (ch.c === '×' && ((next && /[\d(]/.test(next.c) && next.top > ch.top + 3)
          || (prev && /\d/.test(prev.c) && prev.top + 3 < ch.top))) {
        found.push(`multiplication cut: ${around(i)}`);
      }
      if (ch.c === '«') {
        const end = chars.findIndex((x, j) => j > i && x.c === '»');
        if (end > i && end - i - 1 <= 16 && chars[end].top > ch.top + 3) {
          found.push(`short quotation cut: ${chars.slice(i, end + 1).map((x) => x.c).join('')}`);
        }
      }
    });
    const text = chars.map((x) => x.c).join('');
    const cut = (m) => {
      const span = chars.slice(m.index, m.index + m[0].length);
      return span.some((x) => Math.abs(x.top - span[0].top) > 3);
    };
    for (const m of text.matchAll(/(?<![\p{L}\p{N}\u2011-])[\p{L}\p{N}]+(?:[-\u2011][\p{L}\p{N}]+)+/gu)) {
      if (cut(m)) found.push(`${/^\d\d[-\u2011]\D/.test(m[0]) ? 'image name' : 'hyphenated word'} cut: ${m[0]}`);
    }
    for (const m of text.matchAll(/SCAN[\s\u00a0]25/g)) if (cut(m)) found.push(`SCAN 25 cut: ${m[0]}`);
  }
  return found;
};

(async () => {
  const args = process.argv.slice(2);
  let phoneScale = null;
  const at = args.indexOf('--phone');
  if (at >= 0) { phoneScale = parseFloat(args[at + 1]); args.splice(at, 2); }
  let boxesFile = null;
  const bx = args.indexOf('--boxes');
  if (bx >= 0) { boxesFile = path.resolve(args[bx + 1]); args.splice(bx, 2); }
  const boxes = {};
  const dir = path.resolve(args[0]);
  const out = path.resolve(args[1] || path.dirname(dir));
  const only = args[2];
  const files = fs.readdirSync(dir)
    .filter((f) => f.endsWith('.html') && (!only || f.includes(only)) && (phoneScale ? f.startsWith('_calib') : !f.startsWith('_')))
    .sort();
  const browser = await chromium.launch();
  const page = await browser.newPage({
    viewport: { width: phoneScale ? 411 : 960, height: phoneScale ? 914 : 1100 },
    deviceScaleFactor: phoneScale || 2,
  });
  let typoProblems = 0;
  for (const f of files) {
    await page.goto('file://' + path.join(dir, f), { waitUntil: 'networkidle' });
    await page.evaluate(() => document.fonts.ready);
    const el = await page.$(phoneScale ? '.phone' : '.card');
    await el.screenshot({ path: path.join(out, f.replace(/\.html$/, '.png')) });
    if (boxesFile) {
      boxes[f.replace(/\.html$/, '')] = await page.evaluate(() => {
        const ph = document.querySelector('.phone');
        if (!ph) return [];
        const o = ph.getBoundingClientRect();
        return [...ph.querySelectorAll('.ban, .sheet, .cp, .dock')].map((e) => {
          const r = e.getBoundingClientRect();
          return { cls: e.className, top: +(r.top - o.top).toFixed(1), bottom: +(r.bottom - o.top).toFixed(1) };
        });
      });
    }
    const typo = phoneScale ? [] : await page.evaluate(typography, '.card > h1, .card > .cap');
    // A title is one block of text beside its number: in its flex row, any other element or bare text would be a
    // column of its own (round 12).
    if (!phoneScale) {
      typo.push(...await page.evaluate(() => [...document.querySelectorAll('.card > h1')].flatMap((h) => {
        const items = [...h.childNodes].filter((n) => !(n.nodeType === 1 && n.classList.contains('no'))
          && n.textContent.trim() !== '');
        return items.length === 1 && items[0].nodeType === 1 ? []
          : [`title in ${items.length} blocks: ${h.textContent.trim()}`];
      })));
    }
    typo.forEach((t) => console.log(`${f}: ${t}`));
    typoProblems += typo.length;
    console.log(f);
  }
  const index = path.join(out, 'index.html');
  if (!phoneScale && !only && fs.existsSync(index)) {
    await page.goto('file://' + index, { waitUntil: 'networkidle' });
    await page.evaluate(() => document.fonts.ready);
    const typo = await page.evaluate(typography, '.idx h1, .idx h2, .idx .cap, .idx > p');
    typo.forEach((t) => console.log(`index.html: ${t}`));
    typoProblems += typo.length;
    console.log('index.html');
  }
  if (!phoneScale) console.log(typoProblems ? `${typoProblems} typography problems` : 'typography: no problem');
  await browser.close();
  if (boxesFile) fs.writeFileSync(boxesFile, JSON.stringify(boxes, null, 1));
})();
