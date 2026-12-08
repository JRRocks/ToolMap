// Turns each screen card of docs/previews/p41-pente-zone/ecrans/*.html into a PNG at device scale 2.
//   node capture.js <ecrans dir> <output dir> [name filter] [--boxes <file.json>]
// With --boxes, also writes where each banner (.ban) and sheet of a screen lies, in dp from the top of the screen.
// With --phone <scale>, shoots the .phone element alone at that device scale (2.625 = the 1080 x 2400 px of the
// captures), for the calibration pages ecrans/_calib-*.html.
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');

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
    console.log(f);
  }
  await browser.close();
  if (boxesFile) fs.writeFileSync(boxesFile, JSON.stringify(boxes, null, 1));
})();
