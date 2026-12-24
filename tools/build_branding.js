#!/usr/bin/env node
/*
Render the mod's pixel art from branding/src/ into the files it is used as.

    node tools/build_branding.js              render everything
    node tools/build_branding.js badges icon  only outputs whose path contains a word given
    node tools/build_branding.js --to DIR     write under DIR instead of the repository
    node tools/build_branding.js --sheet      also write branding/sheet.png, every icon, to check by eye

The drawing is in branding/src/ (pixel.js, scene.js, icons.js, art.js), opened
in a headless Chromium through Playwright, so it needs Node and Playwright
(npm install playwright, then npx playwright install chromium).

The version numbers on the badges come from gradle.properties. Run this after
changing mod_version, minecraft_version or neo_version there.
*/
const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..');
const args = process.argv.slice(2);
let outRoot = ROOT, sheet = false;
const filters = [];
for (let i = 0; i < args.length; i++) {
  if (args[i] === '--to') outRoot = path.resolve(args[++i]);
  else if (args[i] === '--sheet') sheet = true;
  else filters.push(args[i]);
}

let chromium;
try {
  ({ chromium } = require('playwright'));
} catch (e) {
  console.error('This needs Playwright: npm install playwright && npx playwright install chromium');
  process.exit(1);
}

const props = Object.fromEntries(fs.readFileSync(path.join(ROOT, 'gradle.properties'), 'utf8')
  .split('\n').map(l => l.trim()).filter(l => l && !l.startsWith('#') && l.includes('='))
  .map(l => [l.slice(0, l.indexOf('=')), l.slice(l.indexOf('=') + 1)]));
const V = {
  version: props.mod_version,
  minecraft: props.minecraft_version,
  // built against one NeoForge version, but runs on any 21.1 (see neoforge.mods.toml)
  neoforge: props.neo_version.split('.').slice(0, 2).join('.') + '.x',
};

const jobs = [
  ['branding/banner.png', 'banner', {
    t: 'DTU x BtB Compat', s1: 'Draggle-Tail Utils and Beyond the Bond', s2: 'flying together without a crash.',
    chips: [`MC ${V.minecraft}`, 'NEOFORGE', 'CLIENT + SERVER'], fine: true,
  }],
  ...['crash', 'fix', 'more', 'tested', 'versions', 'install', 'build', 'update', 'credits']
    .map(k => [`branding/headers/${k}.png`, 'header', { k }]),
  ['branding/icon.png', 'packIcon', { scale: 5 }],
  ['src/main/resources/logo.png', 'packIcon', { scale: 2 }],
  ['branding/badges/minecraft.png', 'badge', { icon: 'grass', cap: 'MINECRAFT', val: V.minecraft }],
  ['branding/badges/neoforge.png', 'badge', { icon: 'anvil', cap: 'NEOFORGE', val: V.neoforge }],
  ['branding/badges/version.png', 'badge', { icon: 'chain', cap: 'VERSION', val: V.version }],
  ['branding/badges/side.png', 'badge', { icon: 'server', cap: 'INSTALL ON', val: 'Client + Server' }],
  ['branding/badges/curseforge.png', 'badge', { icon: 'download', cap: 'GET IT ON', val: 'CurseForge' }],
  ['branding/badges/modrinth.png', 'badge', { icon: 'download', cap: 'GET IT ON', val: 'Modrinth' }],
  ['branding/badges/github.png', 'badge', { icon: 'code', cap: 'SOURCE ON', val: 'GitHub' }],
  ['branding/badges/licence.png', 'badge', { icon: 'scroll', cap: 'LICENCE', val: 'MIT' }],
  ...(sheet ? [['branding/sheet.png', 'sheet', {}]] : []),
].filter(([out]) => !filters.length || filters.some(f => out.includes(f)));

(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage();
  const errors = [];
  page.on('pageerror', e => errors.push(e.message));
  page.on('console', m => { if (m.type() === 'warning' || m.type() === 'error') errors.push(m.text()); });
  await page.goto('file://' + path.join(ROOT, 'branding/src/art.html'));
  await page.evaluate(() => window.ready);
  for (const [out, kind, params] of jobs) {
    const r = await page.evaluate(([k, p]) => render(k, p), [kind, params]);
    const file = path.join(outRoot, out);
    fs.mkdirSync(path.dirname(file), { recursive: true });
    fs.writeFileSync(file, Buffer.from(r.url.split(',')[1], 'base64'));
    console.log(`${out}  ${r.w}x${r.h}`);
  }
  await browser.close();
  if (errors.length) {
    console.error('The art page reported:\n  ' + errors.join('\n  '));
    process.exit(1);
  }
})();
