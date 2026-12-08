// Makes the PNG of each phone of docs/previews/p41-sortie/index.html (one image per <section class="shot">, at the
// width of a phone, 402 px CSS drawn at 2×) into docs/previews/p41-sortie/img/<id>.png.
//
//   node tools/sortie/captures.cjs            (Playwright and its Chromium must be installed)
//   node tools/sortie/captures.cjs 07 21      (only the sections whose id starts with 07 or 21)
//
// The page loads Roboto from Google Fonts; without network, the system's sans-serif is used.
const path = require("node:path");
const { pathToFileURL } = require("node:url");
const { chromium } = require("playwright");

const root = path.resolve(__dirname, "../../docs/previews/p41-sortie");
const only = process.argv.slice(2);

(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 960, height: 1200 }, deviceScaleFactor: 2 });
  await page.goto(pathToFileURL(path.join(root, "index.html")).href, { waitUntil: "networkidle" });
  await page.evaluate(() => document.fonts.ready);
  const ids = await page.$$eval("section.shot", (sections) => sections.map((s) => s.id));
  for (const id of ids) {
    if (only.length > 0 && !only.some((prefix) => id.startsWith(prefix))) continue;
    const card = page.locator(`section[id="${id}"] > figure.card`);
    await card.screenshot({ path: path.join(root, "img", `${id}.png`) });
    console.log(`img/${id}.png`);
  }
  await browser.close();
})();
