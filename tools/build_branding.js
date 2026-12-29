#!/usr/bin/env node
/*
Render the mod's pixel art from branding/src/ into the files it is used as.

    node tools/build_branding.js              render everything
    node tools/build_branding.js badges icon  only outputs whose path contains a word given
    node tools/build_branding.js --to DIR     write under DIR instead of the repository
    node tools/build_branding.js --sheet      also write branding/sheet.png, every icon, to check by eye

The drawing is in branding/src/ (pixel.js, scene.js, icons.js, art.js), opened
in a headless Chromium through Playwright, so it needs Node and Playwright
(npm install playwright gifenc pngjs, then npx playwright install chromium).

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

let chromium, GIFEncoder, PNG;
try {
  ({ chromium } = require('playwright'));
  ({ GIFEncoder } = require('gifenc'));
  ({ PNG } = require('pngjs'));
} catch (e) {
  console.error('This needs a few packages: npm install playwright gifenc pngjs && npx playwright install chromium');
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

// A picture that moves is saved twice: the whole loop as a GIF, and its first
// frame as a PNG. The CurseForge page that is online loads the PNGs.
const moving = (out, kind, params) => [
  [`${out}.png`, kind, params],
  [`${out}.gif`, kind, { ...params, frames: 48, delay: 80 }],
];

const jobs = [
  ...moving('branding/banner', 'banner', {
    t: 'DTU x BtB Compat', s1: 'Draggle-Tail Utils and Beyond the Bond', s2: 'flying together without a crash.',
    chips: [`MC ${V.minecraft}`, 'NEOFORGE', 'CLIENT + SERVER'], fine: true,
  }),
  ...['crash', 'fix', 'more', 'tested', 'versions', 'install', 'build', 'update', 'credits']
    .flatMap(k => moving(`branding/headers/${k}`, 'header', { k })),
  ['branding/icon.png', 'packIcon', { scale: 5 }],
  ['branding/icon.gif', 'packIcon', { scale: 5, frames: 24, delay: 80 }],
  ['src/main/resources/logo.png', 'packIcon', { scale: 2 }],
  ['branding/badges/minecraft.png', 'badge', { icon: 'grass', cap: 'MINECRAFT', val: V.minecraft }],
  ['branding/badges/neoforge.png', 'badge', { icon: 'anvil', cap: 'NEOFORGE', val: V.neoforge }],
  ['branding/badges/version.png', 'badge', { icon: 'chain', cap: 'VERSION', val: V.version }],
  ['branding/badges/side.png', 'badge', { icon: 'server', cap: 'INSTALL ON', val: 'Client + Server' }],
  ['branding/badges/curseforge.png', 'badge', { icon: 'download', cap: 'GET IT ON', val: 'CurseForge' }],
  ['branding/badges/github.png', 'badge', { icon: 'code', cap: 'SOURCE ON', val: 'GitHub' }],
  ['branding/badges/licence.png', 'badge', { icon: 'scroll', cap: 'LICENCE', val: 'MIT' }],
  ...(sheet ? [['branding/sheet.png', 'sheet', {}]] : []),
].filter(([out]) => !filters.length || filters.some(f => out.includes(f)));

// PNG frames as one looping GIF. Pixels that stay the same are left out,
// which keeps the file small.
function gif(shots, delay) {
  const frames = shots.map(shot => PNG.sync.read(shot));
  const { width, height } = frames[0], size = width * height;
  const pixels = frames.map(({ data }) => new Uint32Array(data.buffer, data.byteOffset, size)); // each one is 0xAABBGGRR
  const split = color => [color & 255, (color >> 8) & 255, (color >> 16) & 255];
  const seen = new Map();
  for (const frame of pixels) {
    for (let p = 0, from = 0; p < size; from = p) {
      while (++p < size && frame[p] === frame[from]);
      seen.set(frame[from], (seen.get(frame[from]) || 0) + p - from);
    }
  }
  // One palette for the whole loop, or colours would flicker. It holds 255
  // colours, and entry 0 is see-through. With more colours, those that look
  // nearly the same share an entry, the most used ones first.
  const used = [...seen.keys()].filter(color => color >>> 24 > 127).sort((a, b) => seen.get(b) - seen.get(a) || a - b);
  let palette, index;
  for (let apart = 0; !palette || palette.length > 256; apart += 2) {
    palette = [[0, 0, 0]];
    index = new Map();
    for (const color of used) {
      const [r, g, b] = split(color);
      let best = 0, distance = apart * apart;
      for (let i = 1; apart && i < palette.length; i++) {
        const d = (palette[i][0] - r) ** 2 + (palette[i][1] - g) ** 2 + (palette[i][2] - b) ** 2;
        if (d <= distance) { best = i; distance = d; }
      }
      if (!best && palette.push([r, g, b]) > 256) break;
      index.set(color, best || palette.length - 1);
    }
  }
  const encoder = GIFEncoder();
  let shown = null;
  for (const frame of pixels) {
    const full = new Uint8Array(size);
    for (let p = 0, from = 0; p < size; from = p) {
      while (++p < size && frame[p] === frame[from]);
      full.fill(index.get(frame[from]) || 0, from, p);
    }
    const changed = shown ? full.map((color, p) => (color === shown[p] ? 0 : color)) : full;
    encoder.writeFrame(changed, width, height, { palette: shown ? undefined : palette, delay, transparent: true, transparentIndex: 0, dispose: 1, repeat: 0 });
    shown = full;
  }
  encoder.finish();
  return Buffer.from(encoder.bytes());
}

(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage();
  const errors = [];
  page.on('pageerror', e => errors.push(e.message));
  page.on('console', m => { if (m.type() === 'warning' || m.type() === 'error') errors.push(m.text()); });
  await page.goto('file://' + path.join(ROOT, 'branding/src/art.html'));
  await page.evaluate(() => window.ready);
  for (const [out, kind, params] of jobs) {
    // a picture that moves is drawn once for each of its frames
    const shots = [];
    let r;
    for (let frame = 0; frame < (params.frames || 1); frame++) {
      r = await page.evaluate(([k, p]) => render(k, p), [kind, { ...params, frame }]);
      shots.push(Buffer.from(r.url.split(',')[1], 'base64'));
    }
    const file = path.join(outRoot, out);
    fs.mkdirSync(path.dirname(file), { recursive: true });
    fs.writeFileSync(file, params.frames ? gif(shots, params.delay) : shots[0]);
    console.log(`${out}  ${r.w}x${r.h}`);
  }
  await browser.close();
  if (errors.length) {
    console.error('The art page reported:\n  ' + errors.join('\n  '));
    process.exit(1);
  }
})();
