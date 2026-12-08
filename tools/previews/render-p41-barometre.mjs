// Renders each band of docs/previews/p41-barometre/index.html into img/<band>.png (P41.3), at the width of a phone
// (400 px CSS, scale 2). Usage: node tools/previews/render-p41-barometre.mjs [fonts-dir]
// With a fonts directory (roboto.css and its .woff2 from Google Fonts), the fonts are served from it, without network.
import { createRequire } from "node:module";
import { readFile } from "node:fs/promises";
import { basename, join, resolve } from "node:path";
import { fileURLToPath, pathToFileURL } from "node:url";

const require = createRequire(import.meta.url);
const { chromium } = require("playwright");

const dir = resolve(fileURLToPath(new URL("../../docs/previews/p41-barometre/", import.meta.url)));
const page = pathToFileURL(join(dir, "index.html")).href;
const fonts = process.argv[2];
const NAMES = {
  s01: "01-actuel-position",
  s02: "02-actuel-boite-gps",
  s03: "03-actuel-alertes",
  s04: "04-position-ligne-pression",
  s05: "05-barometre-A",
  s06: "06-barometre-B",
  s07: "07-barometre-C-panneau",
  s08: "08-alerte-notification",
  s09: "09-reglages-alertes",
  s10: "10-carte-boite-B",
  s11: "11-sans-barometre",
  s12: "12-rythme-batterie",
};

const browser = await chromium.launch();
const context = await browser.newContext({ viewport: { width: 400, height: 900 }, deviceScaleFactor: 2 });
if (fonts) {
  await context.route("https://fonts.googleapis.com/**", async (route) =>
    route.fulfill({ contentType: "text/css", body: await readFile(join(fonts, "roboto.css")) }),
  );
  await context.route("https://fonts.gstatic.com/**", async (route) =>
    route.fulfill({ contentType: "font/woff2", body: await readFile(join(fonts, basename(new URL(route.request().url()).pathname))) }),
  );
}
const tab = await context.newPage();
for (const [id, name] of Object.entries(NAMES)) {
  await tab.goto(`${page}?s=${id}`);
  await tab.evaluate(() => document.fonts.ready);
  await tab.waitForTimeout(150);
  const band = tab.locator(`#${id}`);
  await band.screenshot({ path: join(dir, "img", `${name}.png`) });
  console.log(name);
}
await browser.close();
