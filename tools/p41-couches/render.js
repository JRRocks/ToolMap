// Renders each <figure class="shot" data-png="…"> of the preview page to its own PNG (device scale 2), so that every
// phone is an image of about 400 CSS px wide, as docs/plan-propositions-2026-12.md § 2.4 asks.
const { chromium } = require('playwright');
const path = require('path');
(async () => {
  const page_url = 'file://' + path.resolve(process.argv[2]);
  const outDir = path.resolve(process.argv[3]);
  const only = process.argv[4] ? new RegExp(process.argv[4]) : null;
  const browser = await chromium.launch();
  const ctx = await browser.newContext({ viewport: { width: 1200, height: 1000 }, deviceScaleFactor: 2 });
  const page = await ctx.newPage();
  const errors = [];
  page.on('console', (m) => { if (m.type() === 'error') errors.push(m.text()); });
  page.on('pageerror', (e) => errors.push(String(e)));
  await page.goto(page_url + '#png', { waitUntil: 'networkidle' });
  await page.evaluate(() => document.fonts.ready);
  await page.waitForTimeout(400);
  const names = await page.$$eval('figure.shot', (fs) => fs.map((f) => f.dataset.png));
  let n = 0;
  for (const name of names) {
    if (!name || (only && !only.test(name))) continue;
    const el = await page.$(`figure.shot[data-png="${name}"]`);
    await el.screenshot({ path: path.join(outDir, name + '.png') });
    n++;
  }
  console.log(`${n} images`);
  if (errors.length) console.log('ERREURS:', errors.join('\n'));
  await browser.close();
})();
