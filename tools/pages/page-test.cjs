// Test of the page of the SMS link (P41.9.2, docs/specs/sans-reseau.md § 3.3), without any network access:
//
//   node tools/pages/page-test.cjs [output folder]
//
// The page is served by Playwright at its real address (https://jrrocks.github.io/ToolMap/p), from pages/p.html. Checks
// that the fragment is read (coordinates, altitude, time, accuracy), that the buttons carry the right links (geo:,
// intent://…;scheme=toolmap, OpenStreetMap), that « Copier les coordonnées » copies them, that a link without a valid
// position says so, and that no request leaves the page: its own document only, never the position. Leaves a capture
// of each case in the output folder. Sample position of the spec only.
"use strict";
const fs = require("fs");
const path = require("path");
const { chromium } = require("playwright");

const page = fs.readFileSync(path.join(__dirname, "..", "..", "pages", "p.html"), "utf8");
const out = process.argv[2] || path.join(__dirname, "out");
fs.mkdirSync(out, { recursive: true });

let failures = 0;
function check(what, ok, detail) {
  console.log((ok ? "ok    " : "FAIL  ") + what + (ok ? "" : " : " + detail));
  if (!ok) failures++;
}

async function open(browser, fragment, name, options = {}) {
  const context = await browser.newContext({
    viewport: { width: 412, height: 915 },
    deviceScaleFactor: 1,
    locale: "fr-FR",
    timezoneId: "Europe/Paris",
    colorScheme: options.dark ? "dark" : "light",
  });
  await context.grantPermissions(["clipboard-read", "clipboard-write"], { origin: "https://jrrocks.github.io" });
  const requests = [];
  context.on("request", r => requests.push(r.url()));
  await context.route("**/*", route => {
    const url = route.request().url();
    if (url === "https://jrrocks.github.io/ToolMap/p") {
      return route.fulfill({ status: 200, contentType: "text/html; charset=utf-8", body: page });
    }
    return route.abort();
  });
  const tab = await context.newPage();
  const errors = [];
  tab.on("pageerror", e => errors.push(String(e)));
  await tab.goto("https://jrrocks.github.io/ToolMap/p" + fragment);
  await tab.waitForTimeout(300);
  await tab.screenshot({ path: path.join(out, name + ".png") });
  return { context, tab, requests, errors };
}

(async () => {
  const browser = await chromium.launch();
  const link = "#45.09210,6.07030,1824,5,1796736720";

  const full = await open(browser, link, "page-full");
  const t = full.tab;
  check("coordinates", (await t.textContent("#coords")) === "45.09210, 6.07030", await t.textContent("#coords"));
  check("altitude, time of the reading, accuracy (another day: the day first)",
    (await t.textContent("#details")) === "1824 m · relevée le 08/12 à 14:32 · ± 5 m", await t.textContent("#details"));
  check("geo: button", (await t.getAttribute("#geo", "href")) === "geo:45.09210,6.07030?q=45.09210,6.07030",
    await t.getAttribute("#geo", "href"));
  const intent = await t.getAttribute("#app", "href");
  check("« Ouvrir dans ToolMap » button",
    intent === "intent://p?d=45.09210,6.07030,1824,5,1796736720#Intent;scheme=toolmap;package=fr.toolmap;" +
      "S.browser_fallback_url=https%3A%2F%2Fgithub.com%2FJRRocks%2FToolMap%2Freleases%2Flatest;end", intent);
  check("OpenStreetMap button",
    (await t.getAttribute("#osm", "href")) ===
      "https://www.openstreetmap.org/?mlat=45.09210&mlon=6.07030#map=15/45.09210/6.07030",
    await t.getAttribute("#osm", "href"));
  await t.click("#copy");
  await t.waitForTimeout(200);
  check("« Copier les coordonnées »", (await t.evaluate(() => navigator.clipboard.readText())) === "45.09210, 6.07030",
    await t.evaluate(() => navigator.clipboard.readText()));
  check("no script error", full.errors.length === 0, full.errors.join(" | "));
  check("one request, the page itself", full.requests.length === 1 && full.requests[0] === "https://jrrocks.github.io/ToolMap/p",
    full.requests.join(" "));
  check("no request carries the position", full.requests.every(u => !u.includes("45.09") && !u.includes("6.07")),
    full.requests.join(" "));
  await full.context.close();

  const short = await open(browser, "#45.09210,6.07030", "page-coordinates-only");
  check("coordinates only: no line of details", await short.tab.isHidden("#details"), "the details line is shown");
  await short.context.close();

  const dark = await open(browser, link, "page-full-dark", { dark: true });
  await dark.context.close();

  for (const bad of ["", "#", "#hello", "#91.0,6.0", "#0,0", "#45.0921,6.0703,abc", "#45.09210,6.07030\"><b>x"]) {
    const s = await open(browser, bad, "page-missing");
    check("no position in " + JSON.stringify(bad), await s.tab.isVisible("#missing") && await s.tab.isHidden("#actions"),
      "the buttons are shown");
    check("no script error for " + JSON.stringify(bad), s.errors.length === 0, s.errors.join(" | "));
    await s.context.close();
  }

  await browser.close();
  console.log(failures === 0 ? "Page of the link: all checks passed." : failures + " check(s) failed.");
  process.exit(failures === 0 ? 0 : 1);
})().catch(e => {
  console.error(e);
  process.exit(1);
});
