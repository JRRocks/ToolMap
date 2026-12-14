// Renders each band of docs/previews/p41-barometre/index.html into img/<name>.png (P41.3): phones of 411 x 914 dp
// built on the captures of docs/previews/p41-captures, at scale 2.
// Usage: node tools/previews/render-p41-barometre.mjs [fonts-dir] [band-id ...]
// With a fonts directory (roboto.css and its .woff2 from Google Fonts), the fonts are served from it, without network.
import { createRequire } from "node:module";
import { readFile } from "node:fs/promises";
import { basename, join, resolve } from "node:path";
import { fileURLToPath, pathToFileURL } from "node:url";

const require = createRequire(import.meta.url);
const { chromium } = require("playwright");

const dir = resolve(fileURLToPath(new URL("../../docs/previews/p41-barometre/", import.meta.url)));
const page = pathToFileURL(join(dir, "index.html")).href;
const [fonts, ...only] = process.argv.slice(2);
const NAMES = {
  s01: "01-panneau-ligne-pression",
  s02: "02-actuel-carte-boite-gps",
  s03: "03-carte-boite-pression-B",
  s04: "04-carte-boite-pression-B-sombre",
  s05: "05-menu-C",
  s06: "06-barometre-A",
  s07: "07-barometre-B",
  s08: "08-barometre-C-panneau",
  s09: "09-trois-jours-Q8",
  s10: "10-notification",
  s11: "11-bandeau",
  s12: "12-reglages-alertes",
  s13: "13-sans-barometre",
  s14: "14-rythme-batterie",
};

const browser = await chromium.launch();
const context = await browser.newContext({ viewport: { width: 1800, height: 1200 }, deviceScaleFactor: 2 });
if (fonts) {
  await context.route("https://fonts.googleapis.com/**", async (route) =>
    route.fulfill({ contentType: "text/css", body: await readFile(join(fonts, "roboto.css")) }),
  );
  await context.route("https://fonts.gstatic.com/**", async (route) =>
    route.fulfill({ contentType: "font/woff2", body: await readFile(join(fonts, basename(new URL(route.request().url()).pathname))) }),
  );
}
const tab = await context.newPage();
tab.on("pageerror", (e) => console.log("page error:", e.message));
for (const [id, name] of Object.entries(NAMES)) {
  if (only.length && !only.includes(id)) continue;
  await tab.goto(`${page}?s=${id}`);
  await tab.waitForFunction(() => document.body.dataset.ready === "1");
  await tab.evaluate(() => document.fonts.ready);
  await tab.waitForTimeout(250);
  await tab.locator(`#${id}`).screenshot({ path: join(dir, "img", `${name}.png`) });
  console.log(name);
}
await browser.close();
