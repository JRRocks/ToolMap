// Exports every drawn screen of docs/previews/p41-sans-reseau/index.html (each `.ph` with an id) to
// docs/previews/p41-sans-reseau/img/<id>.png: 411 × 914 CSS px, the dp of the emulator captures
// (docs/previews/p41-captures, 1080 × 2400 px at 420 dpi), at twice the density (822 × 1828 px), then reduced to 256
// colours by pngquant when it is installed, only if the result reaches quality 95 (a screen over a map capture weighs
// ≈ 3 times less). Below 95, the palette melts the inks of the page into the colours of the map (with 70, the text of
// « Enregistrer… », #0B5B57, came out #32594D): such a screen stays at full colour. A screen marked
// `data-exact-colours` always stays at full colour: its colours are compared with the theme, and even a good palette
// moves them (#D32F2F of the alerts became #D32E2E, #F2B8B5 became #F0B6B4) and adds dithering dots.
// Run from the repository root, after `python3 tools/sans-reseau/fonds.py`: node tools/sans-reseau/apercus.cjs [id …]
// Fonts: Roboto, the font of the application, must be installed (Debian or Ubuntu: apt-get install fonts-roboto);
// without it the screens fall back to the system sans-serif.
const { chromium } = require("playwright");
const path = require("node:path");
const { execFileSync } = require("node:child_process");

const W = 411;
const H = 914;

(async () => {
  const dir = path.resolve(__dirname, "../../docs/previews/p41-sans-reseau");
  const only = new Set(process.argv.slice(2));
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 1000, height: 1200 }, deviceScaleFactor: 2 });
  await page.goto("file://" + path.join(dir, "index.html"), { waitUntil: "networkidle" });
  await page.evaluate(() => document.fonts.ready);
  // The frames of the page have rounded corners and a border: the exported screens have neither.
  await page.addStyleTag({ content: ".frame{border-radius:0!important;border:0!important}" });
  const screens = await page.$$eval(".ph[id]", (els) =>
    els.map((e) => ({ id: e.id, exact: e.hasAttribute("data-exact-colours") })),
  );
  const written = [];
  for (const { id, exact } of screens) {
    if (only.size && !only.has(id)) continue;
    // Each screen is lifted to the corner of the window, so that a frame placed at half a pixel does not give a PNG
    // one pixel too tall: always exactly 822 × 1828.
    const saved = await page.$eval(
      "#" + id,
      (el, size) => {
        const before = el.style.cssText;
        el.style.cssText +=
          `;position:fixed;left:0;top:0;right:auto;bottom:auto;width:${size.w}px;height:${size.h}px;z-index:99999`;
        return before;
      },
      { w: W, h: H },
    );
    const file = path.join(dir, "img", id + ".png");
    await page.screenshot({ path: file, clip: { x: 0, y: 0, width: W, height: H } });
    await page.$eval("#" + id, (el, before) => (el.style.cssText = before), saved);
    if (!exact) written.push(file);
    console.log("img/" + id + ".png" + (exact ? " (couleurs exactes)" : ""));
  }
  await browser.close();
  for (const file of written) {
    try {
      execFileSync("pngquant", ["--force", "--ext", ".png", "--quality", "95-100", "--speed", "1", file]);
    } catch (e) {
      if (e.code === "ENOENT") {
        console.log("pngquant absent: PNG kept at full colour");
        break;
      }
      // Exit status 99: 256 colours do not reach quality 95, the file is left as it is.
      console.log(path.relative(dir, file) + " : couleurs pleines (" + (e.status === 99 ? "qualité 95 non atteinte" : e.message.split("\n")[0]) + ")");
    }
  }
})();
