// Turns each screen card of docs/previews/p41-pente-zone/ecrans/*.html into a PNG at device scale 2.
//   node capture.js <ecrans dir> <output dir> [name filter]
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');

(async () => {
  const dir = path.resolve(process.argv[2]);
  const out = path.resolve(process.argv[3] || path.dirname(dir));
  const only = process.argv[4];
  const files = fs.readdirSync(dir).filter((f) => f.endsWith('.html') && (!only || f.includes(only))).sort();
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 400, height: 1000 }, deviceScaleFactor: 2 });
  for (const f of files) {
    await page.goto('file://' + path.join(dir, f), { waitUntil: 'networkidle' });
    await page.evaluate(() => document.fonts.ready);
    const card = await page.$('.card');
    await card.screenshot({ path: path.join(out, f.replace(/\.html$/, '.png')) });
    console.log(f);
  }
  await browser.close();
})();
