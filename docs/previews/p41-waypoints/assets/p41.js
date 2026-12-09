/* P41.14 and P41.15 previews (docs/previews/p41-waypoints): photos of the waypoints, sharing them, two gestures of
 * the library. Every screen is the real phone of the captures (docs/previews/p41-captures: emulator, ToolMap 0.4.293,
 * French, 411 × 914 dp): « actuel » screens are captures, proposals are drawn on captures, the new parts measured on
 * them (positions, sizes and colours of the app's own sheet, menus, dialogs and boxes). 1 CSS px = 1 dp. */
(function () {
  'use strict';
  const K = window.K;
  const ic = K.ic;
  const W = 411, H = 914;
  const CW = 1080 / 2.625, CH = 2400 / 2.625; // a capture, in dp (411.43 × 914.29)
  const CAPS = '../p41-captures/';
  /** The colours of the app (ui/theme/Theme.kt), by day and by night. */
  const L = {
    dark: false, sheet: '#F7F9FA', bg: '#F2F5F6', on: '#122027', on2: '#506169', primary: '#163A4A', onPrimary: '#FFFFFF',
    tile: '#E2ECEF', onTile: '#163A4A', popup: '#FFFFFF', handle: '#506169', gesture: '#626463', outline: '#B7C6CC',
    outlineVar: '#D5DEE2', secC: '#D3EEEC', onSecC: '#0B5B57', tertiary: '#9A5B1E', error: '#BA1A1A', accent: '#14918C',
    info: '#FFFFFF', onInfo: '#163A4A', field: '#E2ECEF', card: '#FFFFFF',
  };
  const D = {
    dark: true, sheet: '#11222A', bg: '#0C1A20', on: '#DDE7EA', on2: '#A9BAC1', primary: '#7FD6D1', onPrimary: '#003734',
    tile: '#213842', onTile: '#CDEBF3', popup: '#1A2F38', handle: '#A9BAC1', gesture: '#F0EFED', outline: '#6F8790',
    outlineVar: '#2C4049', secC: '#0E4F4B', onSecC: '#BFEFEB', tertiary: '#F0B784', error: '#FFB4AB', accent: '#5CC9C2',
    info: '#11222A', onInfo: '#DDE7EA', field: '#213842', card: '#11222A',
  };
  const RED = '#E53935'; // a waypoint's disc on the map (measured on waypoint-sur-la-carte.jpg)
  const TURQ = '#14918C';

  /* ---------- the captures ---------- */
  /** A whole capture, moved by (dx, dy). */
  const cap = (f, dx, dy, css) => `<div style="position:absolute;left:${dx || 0}px;top:${dy || 0}px;width:${CW}px;height:${CH}px;background:url(${CAPS}${f}) 0 0/${CW}px ${CH}px no-repeat;${css || ''}"></div>`;
  /** The part (x, y, w, h) of a capture, laid at (tx, ty). */
  const patch = (f, x, y, w, h, tx, ty, css) => `<div style="position:absolute;left:${tx}px;top:${ty}px;width:${w}px;height:${h}px;background:url(${CAPS}${f}) ${-x}px ${-y}px/${CW}px ${CH}px no-repeat;${css || ''}"></div>`;
  /** The part (x, y, w, h) of a capture laid at (tx, ty), drawn as the whole capture moved and clipped: it lines up with
   *  cap() to the pixel, where a small patch() is drawn about 0.4 px aside (a kink where a line or an edge crosses). */
  const clipCap = (f, x, y, w, h, tx, ty) => cap(f, tx - x, ty - y, `clip-path:inset(${y}px ${CW - x - w}px ${CH - y - h}px ${x}px)`);
  const box = (x, y, w, h, css, inner) => `<div style="position:absolute;left:${x}px;top:${y}px;width:${w}px;height:${h}px;${css || ''}">${inner || ''}</div>`;
  const fill = (x, y, w, h, c, css) => box(x, y, w, h, `background:${c};${css || ''}`);
  /** The scrim of a sheet or a dialog (measured: the map under the sheet of a waypoint keeps 0.68 of its light). */
  const scrim = () => fill(0, 0, W, H, 'rgba(0,0,0,.32)');
  /** The status bar of the captures (glyphs taken from bibliotheque-ligne-menu.jpg, assets/barre-etat-*.png). */
  const statusBar = (white) => `<img src="assets/barre-etat-${white ? 'blanche' : 'noire'}.png" alt="" style="position:absolute;left:0;top:0;width:${CW}px;height:24px">`;
  /** The status bar of the fiche captures, over any map: waypoint-fiche-menu.jpg (6:07, location in use, black glyphs)
   *  or, dark, waypoint-fiche-sombre.jpg (6:19, white glyphs); glyphs unmixed from the map under them. onBlack: the
   *  6:07 bar in white glyphs, for the black screens opened from the fiche (camera, viewer). */
  const ficheBar = (dark, onBlack) => `<img src="assets/barre-etat-fiche${dark ? '-sombre' : onBlack ? '-blanche' : ''}.png" alt="" style="position:absolute;left:0;top:0;width:${CW}px;height:24px">`;
  /** The gesture bar of Android at the foot of the screen (measured). */
  const gestureBar = (t) => fill(151.6, 900.6, 107.8, 3.8, t.gesture, 'border-radius:2px');
  /** Material type scale of the app (M3 defaults, ui/theme/Theme.kt has no typography): size, line, weight, letter
   *  spacing. The spacing is tuned so that Chromium's lines are as long as the captured ones (Android drew them 1 to 3 %
   *  narrower with the M3 values: titleLarge 0, bodyMedium 0.25, bodySmall 0.4, labelLarge 0.1, labelMedium 0.5…). */
  const TY = {
    headlineMedium: [28, 36, 400, -0.14], headlineSmall: [24, 32, 400, -0.12], titleLarge: [22, 28, 400, -0.15],
    titleMedium: [16, 24, 500, 0.05], titleSmall: [14, 20, 500, 0], bodyLarge: [16, 24, 400, 0.54],
    bodyMedium: [14, 20, 400, 0.05], bodySmall: [12, 16, 400, 0.33], labelLarge: [14, 20, 500, -0.02],
    labelMedium: [12, 16, 500, 0.44], labelSmall: [11, 16, 500, 0.44],
    chipValue: [13, 18, 500, 0], chipText: [13, 18, 400, 0.1], // the boxes of the map (MapInfoBoxes.kt)
  };
  /** CSS of a style of the type scale. */
  const tcss = (style, c) => { const [s, l, w, ls] = TY[style]; return `font-size:${s}px;line-height:${l}px;font-weight:${w};letter-spacing:${ls}px;color:${c}`; };
  /** One line of text in a style, its line box at (x, y). */
  const ts = (x, y, text, style, c, css) => `<div style="position:absolute;left:${x}px;top:${y}px;${tcss(style, c)};white-space:nowrap;${css || ''}">${text}</div>`;

  /* ---------- drawings standing for the photos (no person; places drawn, not photographed) ---------- */
  let uid = 0;
  const ART = {
    // The Aiguille du Midi seen from its snow ridge: a rock spire, the station on top, the ridge in front.
    arete: (id) => `<defs><linearGradient id="${id}s" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#2F6DB5"/><stop offset=".75" stop-color="#9CC6EA"/><stop offset="1" stop-color="#D9EAF6"/></linearGradient><linearGradient id="${id}r" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="#5B5E63"/><stop offset=".55" stop-color="#8A8D91"/><stop offset="1" stop-color="#6B6E72"/></linearGradient></defs>
      <rect width="400" height="300" fill="url(#${id}s)"/>
      <path d="M0 210 L60 170 L110 186 L150 160 L180 175 L180 300 L0 300Z" fill="#C9D9E6"/><path d="M300 300 L300 170 L340 150 L400 168 L400 300Z" fill="#C9D9E6"/>
      <path d="M150 300 L178 140 L196 96 L214 60 L232 98 L250 128 L276 300Z" fill="url(#${id}r)"/>
      <path d="M196 96 L214 60 L222 80 L206 150 L188 160Z" fill="#45484C" opacity=".55"/><path d="M232 98 L250 128 L262 220 L240 170Z" fill="#45484C" opacity=".35"/>
      <rect x="200" y="44" width="30" height="20" fill="#D8D9DB"/><rect x="204" y="49" width="22" height="5" fill="#5D6E80"/><rect x="213" y="14" width="3" height="32" fill="#E9EAEC"/><rect x="210" y="22" width="9" height="3" fill="#E9EAEC"/>
      <path d="M0 300 L0 262 Q90 236 170 250 Q230 258 260 238 Q330 214 400 228 L400 300Z" fill="#F4F8FB"/>
      <path d="M0 300 L0 280 Q120 262 200 276 Q300 290 400 270 L400 300Z" fill="#DCE8F1"/>
      <path d="M60 268 Q140 254 214 262" stroke="#B9CBD9" stroke-width="3" fill="none" stroke-dasharray="6 7"/>`,
    // From the terrace of the station, down to the valley and its town, far below.
    vallee: (id) => `<defs><linearGradient id="${id}s" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#3D7CC4"/><stop offset="1" stop-color="#CFE3F3"/></linearGradient><linearGradient id="${id}v" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#7E9F63"/><stop offset="1" stop-color="#5C7E45"/></linearGradient></defs>
      <rect width="400" height="300" fill="url(#${id}s)"/>
      <path d="M0 120 L50 96 L95 110 L150 84 L210 104 L262 88 L320 108 L400 92 L400 300 L0 300Z" fill="#AEBFCF"/>
      <path d="M0 150 L70 128 L120 142 L170 122 L230 146 L290 126 L350 140 L400 130 L400 300 L0 300Z" fill="#8FA4B6"/>
      <path d="M0 196 Q100 178 200 186 T400 180 L400 230 L0 236Z" fill="url(#${id}v)"/>
      ${[[150, 190], [162, 188], [171, 192], [184, 187], [196, 191], [208, 189], [220, 192], [232, 188]].map(([x, y]) => `<rect x="${x}" y="${y}" width="7" height="4" fill="#E9E4DA"/>`).join('')}
      <path d="M0 300 L0 228 L60 214 L120 240 L170 226 L240 252 L300 232 L400 246 L400 300Z" fill="#6E6A66"/>
      <path d="M0 300 L0 252 L80 238 L150 262 L230 248 L320 270 L400 258 L400 300Z" fill="#EEF3F7"/>
      <path d="M260 300 L262 258 L330 250 L330 300Z" fill="#9CA3A9"/><rect x="262" y="250" width="70" height="5" fill="#C7CCD0"/>`,
    // The signposts at the station, a photo from the gallery.
    panneau: (id) => `<defs><linearGradient id="${id}s" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#4C8DD2"/><stop offset="1" stop-color="#D4E8F6"/></linearGradient></defs>
      <rect width="400" height="300" fill="url(#${id}s)"/>
      <path d="M0 214 Q100 184 210 204 T400 196 L400 300 L0 300Z" fill="#DCE7EF"/><path d="M0 250 Q140 230 260 246 T400 240 L400 300 L0 300Z" fill="#F4F8FB"/>
      <rect x="192" y="60" width="16" height="240" fill="#7B5A3A"/><rect x="192" y="60" width="5" height="240" fill="#93704C"/>
      <rect x="150" y="52" width="100" height="26" rx="3" fill="#F6F1E2"/><rect x="164" y="61" width="72" height="8" rx="2" fill="#3A3226"/>
      <path d="M112 92 H272 L294 112 L272 132 H112Z" fill="#F2C230"/><rect x="124" y="103" width="96" height="8" rx="2" fill="#3A3226"/><rect x="124" y="116" width="58" height="6" rx="2" fill="#3A3226" opacity=".8"/><rect x="236" y="104" width="26" height="12" rx="2" fill="#3A3226"/>
      <path d="M108 146 H276 V186 H108 L86 166Z" fill="#F2C230"/><rect x="124" y="156" width="80" height="8" rx="2" fill="#3A3226"/><rect x="124" y="169" width="104" height="6" rx="2" fill="#3A3226" opacity=".8"/><rect x="240" y="157" width="26" height="12" rx="2" fill="#3A3226"/>`,
    // An open crevasse across the track on the glacier: the photo of a point of the group.
    crevasse: (id) => `<defs><linearGradient id="${id}s" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#3F7FC6"/><stop offset="1" stop-color="#D2E5F4"/></linearGradient><linearGradient id="${id}c" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#2E6F9E"/><stop offset="1" stop-color="#0D2F4A"/></linearGradient></defs>
      <rect width="400" height="300" fill="url(#${id}s)"/>
      <path d="M0 120 L60 92 L130 110 L200 70 L270 104 L340 84 L400 100 L400 300 L0 300Z" fill="#C3D2DE"/><path d="M200 70 L230 96 L214 118 L190 96Z" fill="#9FB0BE"/>
      <path d="M0 150 Q120 132 240 142 T400 136 L400 300 L0 300Z" fill="#F3F7FA"/>
      <path d="M40 300 Q110 250 170 242 Q240 232 300 214 Q350 200 400 196 L400 300Z" fill="#E6EEF4"/>
      <path d="M0 236 Q70 222 140 228 Q210 236 270 222 Q330 208 400 212 L400 236 Q330 232 272 246 Q206 262 138 252 Q70 244 0 262Z" fill="url(#${id}c)"/>
      <path d="M0 236 Q70 222 140 228 Q210 236 270 222 Q330 208 400 212" stroke="#FFFFFF" stroke-width="3" fill="none" opacity=".8"/>
      <path d="M150 300 Q170 270 182 250 M196 300 Q206 272 214 248" stroke="#C9D6E0" stroke-width="5" fill="none" stroke-linecap="round"/>`,
    // A hut on the glacier, skis planted in the snow: the image of « Refuge du Requin », a point of a KMZ imported
    // before the walk (15-ecrit-B, -C).
    abri: (id) => `<defs><linearGradient id="${id}s" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#3A78C0"/><stop offset="1" stop-color="#CFE2F2"/></linearGradient></defs>
      <rect width="400" height="300" fill="url(#${id}s)"/>
      <path d="M0 150 L70 110 L120 128 L190 80 L250 120 L310 96 L400 132 L400 300 L0 300Z" fill="#BCCBD8"/>
      <path d="M0 190 Q120 170 240 182 T400 176 L400 300 L0 300Z" fill="#F1F6FA"/>
      <path d="M150 200 L150 152 L210 126 L270 152 L270 200Z" fill="#9A6A3E"/><path d="M140 156 L210 120 L280 156 L274 162 L210 130 L146 162Z" fill="#5F6B75"/>
      <rect x="196" y="166" width="26" height="34" fill="#5A3F25"/><rect x="164" y="160" width="20" height="16" fill="#CFE0EC"/><rect x="236" y="160" width="20" height="16" fill="#CFE0EC"/>
      <path d="M0 300 L0 236 Q140 214 260 226 T400 222 L400 300Z" fill="#FBFDFE"/>
      ${[[96, 190], [104, 192], [300, 196], [310, 194]].map(([x, y]) => `<rect x="${x}" y="${y}" width="4" height="46" rx="2" fill="#D9452F" transform="rotate(-8 ${x} ${y})"/>`).join('')}`,
    // The icefall of « Séracs »: blocks of blue ice under a ridge (its one photo, Q5 note: 04-cone-17-toucher).
    seracs: (id) => `<defs><linearGradient id="${id}s" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#3B7BC3"/><stop offset="1" stop-color="#D0E4F3"/></linearGradient></defs>
      <rect width="400" height="300" fill="url(#${id}s)"/>
      <path d="M0 128 L70 98 L140 116 L220 72 L300 106 L400 88 L400 300 L0 300Z" fill="#BFCFDC"/>
      <path d="M0 300 L0 196 L40 168 L72 184 L98 148 L132 170 L162 136 L198 166 L228 128 L264 158 L294 126 L332 156 L366 134 L400 158 L400 300Z" fill="#EAF2F8"/>
      <path d="M40 168 L72 184 L68 228 L34 218Z M98 148 L132 170 L126 224 L94 212Z M162 136 L198 166 L192 220 L156 208Z M228 128 L264 158 L258 214 L222 202Z M294 126 L332 156 L324 212 L290 198Z" fill="#9CC3DD"/>
      <path d="M0 300 L0 244 Q120 224 220 236 T400 230 L400 300Z" fill="#F7FAFC"/>`,
  };
  /** A drawing standing for a photo, w × h, corners r, with html laid over it. */
  function pic(kind, w, h, r, over, css) {
    const id = 'p41a' + ++uid;
    return `<div style="flex:none;width:${w}px;height:${h}px;border-radius:${r || 0}px;overflow:hidden;position:relative;${css || ''}"><svg width="${w}" height="${h}" viewBox="0 0 400 300" preserveAspectRatio="xMidYMid slice" style="display:block">${ART[kind](id)}</svg>${over || ''}</div>`;
  }

  /* ---------- the photos of « Aiguille du Midi » (one story everywhere) ---------- */
  // 1: from the equipped ridge, 180 m east-north-east of the station, towards it (240° SW); 2: from the station, down
  // to Chamonix (344° N); 3: from the gallery, no direction. Directions in the app's eight points. 1 and 2 were taken
  // with the camera of the phone (Q2 B), their direction given on return: aimed with the phone (1), set by hand (2).
  const PHOTOS = [
    { art: 'arete', deg: 240, pt: 'SW', date: '8 déc. à 10:42', how: 'Visée avec le téléphone', origin: true },
    { art: 'vallee', deg: 344, pt: 'N', date: '8 déc. à 11:05', how: 'Réglée à la main' },
    { art: 'panneau', deg: null, date: '8 déc. à 11:20', how: 'Photo de la galerie, sans direction' },
  ];
  /** The bearing written on a photo (« ↑ 224° »), bottom left; big on a large photo. */
  const bearingChip = (deg, big) => `<div style="position:absolute;left:${big ? 8 : 5}px;bottom:${big ? 8 : 5}px;height:${big ? 24 : 18}px;padding:0 ${big ? 8 : 5}px 0 ${big ? 4 : 2}px;border-radius:${big ? 12 : 9}px;background:rgba(0,0,0,.55);color:#fff;font-size:${big ? 13 : 11}px;font-weight:500;display:flex;align-items:center;gap:1px">${ic('arrow_upward', '#fff', big ? 16 : 13, `transform:rotate(${deg}deg)`)}${deg}°</div>`;

  /* ---------- map: the app's markers, the cones of the photos ---------- */
  /** The camera badge of a waypoint that has photos (Q5 A): a 15 dp petrol disc, top right of the 24 dp marker. */
  const badge = (x, y) => box(x + 3, y - 17, 15, 15, `border-radius:50%;background:${L.primary};border:1.5px solid #fff;box-sizing:border-box;display:flex;align-items:center;justify-content:center`, ic('photo_camera', '#fff', 9));
  /** A waypoint on the map as the app draws it (map/TrackOverlay.kt): a 23.4 dp disc of its colour, 1.9 dp white
   *  border, soft shadow (no name beside it on the captures); badge: it has photos. */
  function wpt(x, y, o) {
    const q = o || {}, c = q.color || RED;
    return box(x - 10.7, y - 9.2, 21.4, 21.4, 'border-radius:50%;background:rgba(0,0,0,.35);filter:blur(1.2px)') +
      box(x - 11.7, y - 11.7, 23.4, 23.4, `border-radius:50%;background:${c};border:1.9px solid #fff;box-sizing:border-box`) + (q.badge ? badge(x, y) : '');
  }
  /** The centre ring of the map (teal, white edges), as on the captures. */
  const ring = (x, y) => box(x - 9.5, y - 9.5, 19, 19, `border-radius:50%;border:2.4px solid ${TURQ};box-sizing:border-box;box-shadow:0 0 0 .9px #fff,inset 0 0 0 .8px #fff`);
  /** A shot direction: a sector of the field of view, fixed size on the screen, from (x, y) towards deg. */
  function cone(x, y, deg, o) {
    const q = o || {}, len = q.len || 64, fov = q.fov || 60, c = q.color || RED, a = (fov / 2) * Math.PI / 180;
    const Lh = len + 2;
    const x1 = Lh + len * Math.sin(-a), y1 = Lh - len * Math.cos(-a), x2 = Lh + len * Math.sin(a), y2 = Lh - len * Math.cos(a);
    const d = `M${Lh} ${Lh} L${x1.toFixed(1)} ${y1.toFixed(1)} A${len} ${len} 0 0 1 ${x2.toFixed(1)} ${y2.toFixed(1)}Z`;
    return `<svg width="${2 * Lh}" height="${2 * Lh}" style="position:absolute;left:${x - Lh}px;top:${y - Lh}px;transform:rotate(${deg}deg);transform-origin:${Lh}px ${Lh}px;overflow:visible"><path d="${d}" fill="${c}" fill-opacity="${q.strong ? 0.5 : 0.3}" stroke="${c}" stroke-opacity="${q.strong ? 0.95 : 0.7}" stroke-width="${q.strong ? 2 : 1.5}"/></svg>`;
  }
  /** Dotted line between the place of a shot and the waypoint. */
  const dotted = (x1, y1, x2, y2) => `<svg width="${W}" height="${H}" style="position:absolute;left:0;top:0;overflow:visible"><line x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}" stroke="#fff" stroke-width="4" stroke-linecap="round" opacity=".9"/><line x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}" stroke="${L.primary}" stroke-width="2" stroke-dasharray="4 5" stroke-linecap="round"/></svg>`;
  /** The place of a shot: a small white disc with a camera. */
  const shotPlace = (x, y) => box(x - 10, y - 10, 20, 20, `border-radius:50%;background:#fff;border:2px solid ${L.primary};box-sizing:border-box;display:flex;align-items:center;justify-content:center;box-shadow:0 1px 3px rgba(0,0,0,.3)`, ic('photo_camera', L.primary, 11));

  window.P41 = { S: {}, K, ic, L, D, W, H, CW, CH, CAPS, cap, patch, clipCap, box, fill, scrim, statusBar, ficheBar, gestureBar, TY, tcss, ts, pic, ART, PHOTOS, bearingChip, badge, wpt, ring, cone, dotted, shotPlace, RED, TURQ };
})();
