// Layouts for every image in branding/. Each returns { pix, scale } where pix
// is drawn at its pixel-art size and scale is the whole-number factor it is
// saved at. tools/build_branding.js calls render() for each file.
//
// pixel.js, scene.js, icons.js and the fonts come from the Dragon's Edge
// modpack (github.com/ISenseHostility/dragons-edge), so the two share a look.
// This file is this mod's own: two dragons, one for each mod, fly together
// across the moon.

// ---- shared pieces -------------------------------------------------------

const ICON_COLORS = {
  o: '#081420', g: '#f3b867', G: '#c98a3e', h: '#fff3d6', H: '#e6c48c',
  w: '#b07a45', d: '#7a4a2a', D: '#4e2f1c', s: '#a9b4c0', S: '#6b7785', l: '#dde5ee',
  b: '#3f7ca8', B: '#7fb5d8', t: '#2a5d75', r: '#d0524a', R: '#8e2f33',
  e: '#79c35a', E: '#3e8a3e', y: '#ffd76b', f: '#f08a3a', F: '#b8582a',
  p: '#f4e4c1', P: '#d4bb8a', k: '#3a2c2a', m: '#8dffb0', n: '#1d3557', N: '#0c1b33',
  v: '#a58be0', V: '#6a52a8', c: '#e89aa8', K: '#1b2433',
};

// Two chain links, gold and silver, one for each mod, each passing over the
// other once so they read as joined.
ICONS.chain = I => {
  // a link: a two-pixel ring with notched corners, lit on the top and left
  const link = (x, y, w, h, lit, mid, dark) => {
    I.rect(x + 1, y, w - 2, 2, mid); I.rect(x + 1, y + h - 2, w - 2, 2, mid);
    I.rect(x, y + 1, 2, h - 2, mid); I.rect(x + w - 2, y + 1, 2, h - 2, mid);
    I.rect(x + 1, y, w - 2, 1, lit); I.rect(x, y + 1, 1, h - 2, lit);
    I.rect(x + 1, y + h - 1, w - 2, 1, dark); I.rect(x + w - 1, y + 1, 1, h - 2, dark);
  };
  const c = ICON_COLORS;
  link(0, 1, 9, 8, c.h, c.g, c.G);   // gold, upper left
  link(5, 5, 9, 8, c.l, c.s, c.S);   // silver, lower right, over the gold on its right side
  // the gold's bottom bar back over the silver's left side
  I.rect(5, 7, 2, 1, c.g); I.rect(5, 8, 2, 1, c.G);
};

// Chip: a small boxed label in Silkscreen, as under a banner title.
function chip(P, str, x, y, o = {}) {
  const w = textWidth(str, 'silk') + 8;
  P.rect(x + 1, y + 1, w - 2, 9, o.fill || '#0c1b33');
  P.frame(x, y, w, 11, o.border || '#c98a3e');
  P.rect(x + 1, y + 11, w - 2, 1, '#060e1a');
  text(P, str, x + 4, y + 3, { font: 'silk', fill: o.color || '#fff3d6' });
  return w;
}

// Recolour the first dragon's eye: scene.js draws it in C.eye.
function eyeOf(P, s, d, col) {
  const S = s * d.k;
  const ex = Math.floor(DRAGON.eye[0] * S + s * d.tx), ey = Math.floor(DRAGON.eye[1] * S + s * d.ty);
  P.px(ex, ey, col);
  if (d.bigEye) P.px(ex - 1, ey, col);
}

const DTU_EYE = '#8dffb0';  // Draggle-Tail Utils' dragon: the scene's usual green
const BTB_EYE = '#ffcf6b';  // Beyond the Bond's dragon: lamplight gold

// ---- banner ----------------------------------------------------------------

const BANNER = {
  horizon: 212,
  moon: { x: 650, y: 106, r: 82, craters: [[612, 84, 8], [680, 138, 11], [666, 62, 5], [606, 132, 6], [712, 96, 4]] },
  // Draggle-Tail Utils' dragon across the moon, and Beyond the Bond's flying
  // with it, lower and a little ahead
  dragon: { k: 0.6, tx: 500, ty: -16, rim: '#2c4d6e', rimFar: '#2a4a68', farCol: '#11263d' },
  dragon2: { k: 0.36, tx: 662, ty: 118, rim: '#2c4d6e', rimFar: '#2a4a68', farCol: '#11263d' },
  far: [['M0 260v-58l46-12 40 9 52-15 40 10 58-6 44 14 50 14 40 44z', '#0e2136'], ['M376 260l20-30 24 4 30-14 40 18 30 22z', '#0e2136']],
  near: [
    ['M0 260v-38l30-8 26 5 40-10 34 8 50-6 44 10 60-4 46 12 40 31z', '#081420'],
    ['M440 260l8-34 8-7 8 7 9 34z', '#081420', '#1a3450'],
    ['M800 260V196l-8-6-10 8-6 14-12 6-8 16-16 8-10 18z', '#081420', '#1a3450'],
  ],
  lights: [[778, 204]],
  ship: {
    x: 160, y: 0, k: 1,
    hull: 'M330 236q30 12 74 0l10-16-6 2q-40 12-74 0l-8-4z', mast: [365, 186, 232], mastW: 4,
    flag: 'M369 190l22 11-22 11z',
  },
  stars: 46, seed: 23,
};

function twoDragons(L) {
  return {
    ...L,
    postDraw(P, s) {
      eyeOf(P, s, L.dragon, DTU_EYE);
      const d = L.dragon2;
      dragon(P, s, d.k, d.tx, d.ty, d);
      eyeOf(P, s, d, BTB_EYE);
    },
  };
}

function banner(p) {
  const time = (p.frame || 0) / (p.frames || 1), s = p.fine ? 0.5 : 0.25;
  // the second dragon beats its wings a little faster, as the smaller one
  const L = { ...BANNER, s, time, dragon: flying(BANNER.dragon, time, s, 2), dragon2: flying(BANNER.dragon2, time, s, 3) };
  const P = new Pix(400, 130);
  if (p.fine) scene(P, twoDragons({ ...L, stars: 70 }));
  else {
    const Q = new Pix(200, 65);
    scene(Q, twoDragons(L));
    P.stamp(Q, 0, 0, 2);
  }
  const x0 = 22;
  text(P, p.t, x0, 24, {
    font: 'jersey', scale: 2, fill: '#fff3d6', fill2: '#f7d89e', split: 12,
    outline: '#060e1a', outlineSize: 2, shadow: '#060e1a', shadowY: 3,
  });
  text(P, p.s1, x0, 60, { font: 'jersey', fill: '#fff3d6', outline: '#060e1a', outlineSize: 1, shadow: '#060e1a', shadowY: 1 });
  text(P, p.s2, x0, 74, { font: 'jersey', fill: '#f3b867', outline: '#060e1a', outlineSize: 1, shadow: '#060e1a', shadowY: 1 });
  let x = x0;
  for (const c of p.chips) x += chip(P, c, x, 94) + 4;
  P.frame(0, 0, 400, 130, '#060e1a', ['#c98a3e', '#060e1a']);
  return { pix: P, scale: 4 };
}

// ---- section headers -----------------------------------------------------

const HEADERS = {
  crash: ['The Crash', 'bolt'],
  fix: ['The Fix', 'chain'],
  more: ['What Else It Does', 'dragon'],
  tested: ['Tested With', 'shield'],
  versions: ['Other Minecraft Versions', 'map'],
  install: ['Installing', 'download'],
  build: ['Building', 'code'],
  update: ['When the Mods Update', 'scroll'],
  credits: ['Licence & Credits', 'heart'],
};

function header(p) {
  const time = (p.frame || 0) / (p.frames || 1);
  const [title, iconKey] = HEADERS[p.k];
  const W = 400, H = 34;
  const P = new Pix(W, H);
  stops(P, 0, 0, W, H, [[0, '#0a1730'], [0.3, '#0d1c36'], [0.62, '#10223f'], [0.85, '#132849']], 2);
  stars(P, p.k.length * 31 + 5, 24, [150, 3, W - 20, 21], [[W - 52, 13, 15]], time);
  // a strip of the banner's evening on the right: sunset, sea, a sea stack with a hut
  const R = new Pix(W, H), hz = 25, x0 = 236;
  stops(R, 0, 13, W, hz, [[0, '#132849'], [0.25, '#1f4062'], [0.45, '#3a4a64'], [0.62, '#6e5563'], [0.76, '#b0674f'], [0.9, '#e3945a']], 1);
  stops(R, 0, hz, W, H, [[0, '#f3c27c'], [0.12, '#2f6078'], [0.45, '#1f4b63'], [0.8, '#163a50']], 1);
  reflection(R, W - 52, hz, H - 2, 5, 3, time);
  const rock = Q => {
    Q.shape('M400 34V16l-3-3-4 4h-8l-2 4-2 6-5 3-4 4z', '#081420');
    Q.shape('M384 17v-4l4-5 4 5v4z', '#081420');
    Q.px(387, 13, '#ffcf6b');
  };
  rock(R);
  R.shape('M300 34l2-6 2-2 2 2 2 6z', '#0b1a2c');
  for (let x = 0; x < W; x++) {
    const t = Math.max(0, Math.min(1, (x - x0) / 40));
    if (t <= 0) R.x.clearRect(x, 0, 1, H);
    else if (t < 1) for (let y = 0; y < H; y++) if (BAYER[(y & 3) * 4 + (x & 3)] >= t * 16) R.x.clearRect(x, y, 1, 1);
  }
  R.x.clearRect(0, 0, W, 13);
  P.stamp(R);
  moon(P, W - 52, 12, 7.5, [[W - 55, 10, 1.3], [W - 49, 15, 1.6]]);
  if (time) {
    visitor(P, W, time);
    // the rock once more, in front of it
    const Q = new Pix(W, H);
    rock(Q);
    Q.clear(0, 0, W, 13);
    P.stamp(Q);
  }
  // icon and title
  P.stamp(icon(iconKey, time), 8, 9);
  text(P, title, 31, 12, { font: 'jersey', fill: '#fff3d6', fill2: '#f6dcae', split: 6, outline: '#060e1a', shadow: '#060e1a', shadowY: 1 });
  P.frame(0, 0, W, H, '#060e1a', ['#c98a3e', '#060e1a']);
  return { pix: P, scale: 4 };
}

// ---- badges ---------------------------------------------------------------

// A two-line badge: icon, a small caption, and the value under it.
function badge(p) {
  const tw = Math.max(textWidth(p.cap, 'silk'), textWidth(p.val, 'jersey'));
  const W = 3 + 16 + 4 + tw + 6, H = 25;
  const P = new Pix(W, H);
  P.rect(1, 1, W - 2, H - 3, '#13294a');
  P.rect(2, 1, W - 4, 1, '#1f3d63');
  P.rect(2, H - 4, W - 4, 1, '#0c1b33');
  P.frame(0, 0, W, H - 1, '#060e1a');
  P.rect(1, H - 1, W - 2, 1, '#060e1a');
  // icon well
  P.rect(3, 3, 18, 18, '#0c1b33');
  P.stamp(icon(p.icon), 4, 4);
  const x = 3 + 16 + 5;
  text(P, p.cap, x, 4, { font: 'silk', fill: '#f3b867' });
  text(P, p.val, x, 11, { font: 'jersey', fill: '#fff3d6', fill2: '#f6dcae', split: 6, shadow: '#060e1a', shadowY: 1 });
  return { pix: P, scale: 4 };
}

// ---- mod icon --------------------------------------------------------------

const ICON_SCENE = {
  horizon: 296,
  moon: { x: 200, y: 168, r: 104, glow: 0.5, craters: [[156, 128, 14], [236, 214, 18], [214, 108, 8], [150, 214, 9]] },
  dragon: { k: 0.75, tx: 65, ty: 6, rim: '#2c4d6e', rimFar: '#2a4a68', farCol: '#11263d', bigEye: true },
  dragon2: { k: 0.42, tx: 236, ty: 178, rim: '#2c4d6e', rimFar: '#2a4a68', farCol: '#11263d' },
  far: [],
  near: [
    ['M118 400l10-58 8-10 10 6 8 62z', '#0b1a2c'],
    ['M268 400l8-44 9-8 8 8 9 44z', '#0b1a2c'],
    ['M0 400V300l14-8 10-18 16-4 12 14 6 26 18 8 10 22 22 6 12 22 20 32z', '#081420', '#1a3450'],
    ['M400 400V290l-12-14-16-4-12 12-8 30-14 4-10 26-20 8-14 22-22 26z', '#081420', '#1a3450'],
  ],
  lights: [[85, 330], [318, 334]],
  stars: 14, seed: 5,
};

// Frame p.frame of p.frames for the GIF; the first one is the still icon. The
// small dragon beats its wings twice as fast.
function packIcon(p) {
  const N = p.n || 80, s = N / 400;
  const time = (p.frame || 0) / (p.frames || 1);
  const P = new Pix(N, N);
  scene(P, twoDragons({
    ...ICON_SCENE, s, time,
    dragon: flying(ICON_SCENE.dragon, time, s), dragon2: flying(ICON_SCENE.dragon2, time, s, 2),
  }));
  P.frame(0, 0, N, N, '#060e1a', ['#c98a3e']);
  return { pix: P, scale: p.scale || 5 };
}

// ---- render entry point ---------------------------------------------------

function icon16(p) { return { pix: icon(p.k), scale: p.scale || 8 }; }

// Every icon at 6x, for checking them by eye.
function sheet() {
  const keys = Object.keys(ICONS);
  const cols = 8, P = new Pix(cols * 20 + 4, Math.ceil(keys.length / cols) * 20 + 4);
  P.rect(0, 0, P.w, P.h, '#10223f');
  keys.forEach((k, n) => P.stamp(icon(k), 4 + (n % cols) * 20, 4 + Math.floor(n / cols) * 20));
  return { pix: P, scale: 6 };
}

function render(kind, params) {
  const fn = { banner, header, badge, icon16, packIcon, sheet }[kind];
  const { pix, scale, type, quality } = fn(params || {});
  const c = pix.scaled(scale);
  return { url: c.toDataURL(type || 'image/png', quality || 0.95), w: c.width, h: c.height };
}
