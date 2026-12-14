// PNG of each preview screen of docs/previews/p41-relief/index.html (412 px wide, device scale 2).
// Usage: PYTHON=venv/bin/python node tools/relief/shoot.js docs/previews/p41-relief [s26 s27 ...]
// With section ids after the folder, only those screens are shot (the others keep their images, byte for byte).
// The screens over a capture of the app go through jpeg444.py (Pillow): JPEG without chroma subsampling.
const fs = require("fs");
const os = require("os");
const path = require("path");
const { spawnSync } = require("child_process");
const { chromium } = require("playwright");

const NAMES = {
  s01: "01-menu-point-actuel", s02: "02-menu-point-A-icone", s03: "03-menu-point-B-ligne",
  s04: "04-menu-principal-actuel", s05: "05-menu-principal-C-tuile", s06: "06-carte-actuel",
  s07: "07-ombre-A", s08: "08-ombre-B-pentes", s09: "09-fiche-A-bande", s10: "10-fiche-B-dome",
  s11: "11-vue-A-visible", s12: "12-vue-B-cache", s13: "13-mesure-actuel", s14: "14-ligne-de-vue",
  s15: "15-fiche-ete", s16: "16-pentes-actuel", s17: "17-pentes-soleil-A", s18: "18-pentes-soleil-B",
  s19: "19-pentes-soleil-C", s20: "20-pentes-vue-A", s21: "21-pentes-vue-B", s22: "22-pentes-vue-C",
  s23: "23-pentes30-actuel", s24: "24-pentes30-soleil-A", s25: "25-pentes30-soleil-B",
  s26: "26-zone-replie-actuel", s27: "27-zone-depliee-actuel", s28: "28-zone-deux-lignes", s29: "29-zone-une-ligne",
  s30: "30-zone-replie-altitudes", s31: "31-zone-replie-sans-mention", s32: "32-zone-replie-noms-coupes",
  s33: "33-repere-actuel", s34: "34-repere-A-epingle", s35: "35-repere-A-carte-deplacee", s36: "36-repere-B-soleil",
  s37: "37-repere-C-croix",
};
// Screens over the capture of the app (question 9) in JPEG: a photograph of a map weighs 2 to 3 MB in PNG.
const JPEG = new Set(["s33", "s34", "s35", "s36", "s37", "s16", "s17", "s18", "s19", "s20", "s21", "s22", "s23", "s24", "s25"]);

(async () => {
  const dir = path.resolve(process.argv[2]);
  const only = new Set(process.argv.slice(3));
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 900, height: 1000 }, deviceScaleFactor: 2 });
  const errors = [];
  page.on("pageerror", e => errors.push(e.message));
  page.on("console", m => { if (m.type() === "error") errors.push(m.text()); });
  await page.goto("file://" + path.join(dir, "index.html"), { waitUntil: "networkidle" });
  await page.evaluate(() => document.fonts.ready);
  const tmp = fs.mkdtempSync(path.join(os.tmpdir(), "p41-shots-"));
  const pairs = [];
  let written = 0;
  for (const [id, name] of Object.entries(NAMES)) {
    if (only.size && !only.has(id)) continue;
    const section = page.locator("section#" + id);
    // A screen that is not on the page is named and skipped: since 2026-12-09, variants a and c of question 9 (17, 19,
    // 20, 22 and 24), not retained, are not drawn.
    if (await section.count() === 0) { console.log("not on the page, skipped:", name); continue; }
    const png = path.join(JPEG.has(id) ? tmp : path.join(dir, "img"), name + ".png");
    // A section alone on its row is centred on a half pixel (32): moved onto a whole one, its image keeps its width.
    await section.evaluate(e => {
      const x = e.getBoundingClientRect().x;
      if (x !== Math.round(x)) { e.style.position = "relative"; e.style.left = (Math.round(x) - x) + "px"; }
    });
    await section.screenshot({ path: png });
    if (JPEG.has(id)) pairs.push(png, path.join(dir, "img", name + ".jpg"));
    written++;
  }
  await browser.close();
  if (errors.length) { console.error(errors.join("\n")); process.exit(1); }
  const py = pairs.length ? spawnSync(process.env.PYTHON || "python3", ["-I", path.join(__dirname, "jpeg444.py"), ...pairs], { stdio: "inherit" }) : { status: 0 };
  fs.rmSync(tmp, { recursive: true, force: true });
  if (py.status !== 0) process.exit(1);
  console.log("written", written, "images");
})();
