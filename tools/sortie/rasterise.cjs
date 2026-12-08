// Turns the maps of the scenes (tools/sortie/scenes.py) into PNG at 2 px per dp, the density of the renders of
// OutingSceneRenderTest (w411dp-h914dp-xhdpi). Usage: node tools/sortie/rasterise.cjs <folder> (reads <folder>/maps).
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');

(async () => {
  const folder = path.resolve(process.argv[2], 'maps');
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 411, height: 914 }, deviceScaleFactor: 2 });
  for (const file of fs.readdirSync(folder).filter((f) => f.endsWith('.svg'))) {
    await page.goto('file://' + path.join(folder, file));
    await page.screenshot({ path: path.join(folder, file.replace(/\.svg$/, '.png')) });
  }
  await browser.close();
})();
