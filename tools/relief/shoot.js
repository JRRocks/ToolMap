// PNG of each preview screen of docs/previews/p41-relief/index.html (412 px wide, device scale 2).
// Usage: node tools/relief/shoot.js docs/previews/p41-relief
const path = require("path");
const { chromium } = require("playwright");

const NAMES = {
  s01: "01-menu-point-actuel", s02: "02-menu-point-A-icone", s03: "03-menu-point-B-ligne",
  s04: "04-menu-principal-actuel", s05: "05-menu-principal-C-tuile", s06: "06-carte-actuel",
  s07: "07-ombre-A", s08: "08-ombre-B-pentes", s09: "09-fiche-A-bande", s10: "10-fiche-B-dome",
  s11: "11-vue-A-visible", s12: "12-vue-B-cache", s13: "13-mesure-actuel", s14: "14-ligne-de-vue",
  s15: "15-fiche-ete", s16: "16-pentes-actuel", s17: "17-pentes-soleil-A", s18: "18-pentes-soleil-B",
  s19: "19-pentes-soleil-C", s20: "20-pentes-vue-A", s21: "21-pentes-vue-B", s22: "22-pentes-vue-C",
  s23: "23-pentes30-actuel", s24: "24-pentes30-soleil-A", s25: "25-pentes30-soleil-B",
};
// Screens over the capture of the app (question 9) in JPEG: a photograph of a map weighs 2 to 3 MB in PNG.
const JPEG = new Set(["s16", "s17", "s18", "s19", "s20", "s21", "s22", "s23", "s24", "s25"]);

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
    const shot = JPEG.has(id) ? { path: path.join(dir, "img", name + ".jpg"), type: "jpeg", quality: 85 } : { path: path.join(dir, "img", name + ".png") };
    await page.locator("section#" + id).screenshot(shot);
  }
  await browser.close();
  if (errors.length) { console.error(errors.join("\n")); process.exit(1); }
  console.log("written", Object.keys(NAMES).length, "images");
})();
