// Exports every drawn screen of docs/previews/p41-sans-reseau/index.html (each `.ph` with an id) to
// docs/previews/p41-sans-reseau/img/<id>.png: 360 × 760 CSS px, at twice the density (720 × 1520 px).
// Run from the repository root: node tools/sans-reseau/apercus.cjs [id …]
// The page loads Roboto from Google Fonts: without network, the screens fall back to the system sans-serif.
const { chromium } = require("playwright");
const path = require("node:path");

(async () => {
  const dir = path.resolve(__dirname, "../../docs/previews/p41-sans-reseau");
  const only = new Set(process.argv.slice(2));
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 900, height: 1200 }, deviceScaleFactor: 2 });
  await page.goto("file://" + path.join(dir, "index.html"));
  await page.evaluate(() => document.fonts.ready);
  // The frames of the page have rounded corners and a border: the exported screens have neither.
  await page.addStyleTag({ content: ".frame{border-radius:0!important;border:0!important}" });
  const ids = await page.$$eval(".ph[id]", (els) => els.map((e) => e.id));
  for (const id of ids) {
    if (only.size && !only.has(id)) continue;
    // Each screen is lifted to the corner of the window, so that a frame placed at half a pixel does not give a PNG
    // one pixel too tall: always exactly 720 × 1520.
    const saved = await page.$eval("#" + id, (el) => {
      const before = el.style.cssText;
      el.style.cssText += ";position:fixed;left:0;top:0;right:auto;bottom:auto;width:360px;height:760px;z-index:99999";
      return before;
    });
    await page.screenshot({ path: path.join(dir, "img", id + ".png"), clip: { x: 0, y: 0, width: 360, height: 760 } });
    await page.$eval("#" + id, (el, before) => (el.style.cssText = before), saved);
    console.log("img/" + id + ".png");
  }
  await browser.close();
})();
