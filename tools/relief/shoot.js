// PNG of each preview screen of docs/previews/p41-relief/index.html (412 px wide, device scale 2).
// Usage: node tools/relief/shoot.js docs/previews/p41-relief
const path = require("path");
const { chromium } = require("playwright");

const NAMES = {
  s01: "01-menu-point-actuel", s02: "02-menu-point-A-icone", s03: "03-menu-point-B-ligne",
  s04: "04-menu-principal-actuel", s05: "05-menu-principal-C-tuile", s06: "06-carte-actuel",
  s07: "07-ombre-A", s08: "08-ombre-B-pentes", s09: "09-fiche-A-bande", s10: "10-fiche-B-dome",
  s11: "11-vue-A-visible", s12: "12-vue-B-cache", s13: "13-mesure-actuel", s14: "14-ligne-de-vue",
};

(async () => {
  const dir = path.resolve(process.argv[2]);
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 900, height: 1000 }, deviceScaleFactor: 2 });
  const errors = [];
  page.on("pageerror", e => errors.push(e.message));
  page.on("console", m => { if (m.type() === "error") errors.push(m.text()); });
  await page.goto("file://" + path.join(dir, "index.html"), { waitUntil: "networkidle" });
  await page.evaluate(() => document.fonts.ready);
  for (const [id, name] of Object.entries(NAMES)) {
    await page.locator("section#" + id).screenshot({ path: path.join(dir, "img", name + ".png") });
  }
  await browser.close();
  if (errors.length) { console.error(errors.join("\n")); process.exit(1); }
  console.log("written", Object.keys(NAMES).length, "images");
})();
