/* P41.14 and P41.15 previews (docs/previews/p41-waypoints): photos of the waypoints, sharing them, two gestures of
 * the library. Every screen is drawn for a 360 × 760 phone (dp ≈ px) with the P29 kit (assets/kit.js, the « Crête »
 * style of ToolMap); « actuel » screens are PNG renders of today's code (Robolectric), sometimes retouched. */
(function () {
  'use strict';
  const K = window.K;
  K.t = K.LIGHT;
  const t = K.t, ic = K.ic, at = K.at;
  const SB = '#F7F9FA'; // sheet colour of the renders (surface container low)
  const GREEN = '#5A7A00', ORANGE = '#EF6C00', BLUE = '#1AB1E6', PETROL = '#163A4A', TEAL = '#14918C';
  let uid = 0;

  /* ---------- illustrations: drawings standing for photos (no real place, no real person) ---------- */
  const ART = {
    sommet: (id) => `<defs><linearGradient id="${id}s" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#4F8FD0"/><stop offset=".7" stop-color="#B9D9F2"/><stop offset="1" stop-color="#E4F0F8"/></linearGradient><linearGradient id="${id}g" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#86A851"/><stop offset="1" stop-color="#4C6B2B"/></linearGradient><linearGradient id="${id}r" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="#7E8287"/><stop offset="1" stop-color="#A9ADB1"/></linearGradient></defs>
      <rect width="400" height="300" fill="url(#${id}s)"/>
      <ellipse cx="300" cy="55" rx="55" ry="11" fill="#fff" opacity=".75"/><ellipse cx="335" cy="47" rx="30" ry="9" fill="#fff" opacity=".8"/><ellipse cx="70" cy="80" rx="40" ry="8" fill="#fff" opacity=".6"/>
      <path d="M0 200 L50 170 L95 185 L150 150 L210 178 L275 152 L330 172 L400 160 L400 300 L0 300Z" fill="#9FB4C6"/>
      <path d="M30 245 L118 112 L150 150 L198 92 L242 148 L286 116 L372 245Z" fill="url(#${id}r)"/>
      <path d="M118 112 L131 245 L30 245Z" fill="#5F6368" opacity=".5"/><path d="M198 92 L208 245 L150 150Z" fill="#5F6368" opacity=".45"/><path d="M286 116 L295 245 L242 148Z" fill="#5F6368" opacity=".4"/>
      <path d="M118 112 L103 135 L113 131 L121 139 L130 128 L135 131Z" fill="#fff"/><path d="M198 92 L183 115 L194 110 L202 119 L211 106 L216 110Z" fill="#fff"/><path d="M286 116 L272 136 L282 132 L289 139 L297 129 L301 132Z" fill="#fff"/>
      <path d="M0 252 Q90 214 200 236 T400 226 L400 300 L0 300Z" fill="url(#${id}g)"/>
      <path d="M0 280 Q120 258 230 274 T400 268 L400 300 L0 300Z" fill="#3F5A24" opacity=".6"/>
      <ellipse cx="70" cy="262" rx="14" ry="6" fill="#8D8F86"/><ellipse cx="320" cy="258" rx="10" ry="5" fill="#8D8F86"/>`,
    arbre: (id) => `<defs><linearGradient id="${id}s" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#DCEBD6"/><stop offset="1" stop-color="#9DBF94"/></linearGradient><linearGradient id="${id}p" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#D8C59C"/><stop offset="1" stop-color="#B0925F"/></linearGradient></defs>
      <rect width="400" height="300" fill="url(#${id}s)"/>
      ${[[-10, 40], [30, 70], [70, 30], [110, 60], [255, 50], [300, 25], [345, 65], [385, 35]].map(([x, y]) => `<path d="M${x - 32} 215 L${x} ${y} L${x + 32} 215Z" fill="#2F5A34"/>`).join('')}
      ${[[5, 95], [60, 110], [140, 120], [235, 115], [320, 100], [395, 120]].map(([x, y]) => `<path d="M${x - 26} 222 L${x} ${y} L${x + 26} 222Z" fill="#3E7244"/>`).join('')}
      <rect y="205" width="400" height="95" fill="#5E7F3A"/>
      <path d="M140 300 L188 205 L214 205 L300 300Z" fill="url(#${id}p)"/>
      <g transform="rotate(-13 200 248)"><path d="M120 240 l-22 -20 M160 236 l-10 -26 M300 244 l14 -22" stroke="#6B4728" stroke-width="5" stroke-linecap="round"/><rect x="50" y="234" width="300" height="28" rx="14" fill="#7A5230"/><rect x="50" y="234" width="300" height="9" rx="5" fill="#9A6B42" opacity=".85"/><ellipse cx="350" cy="248" rx="9" ry="14" fill="#C99E6E"/><ellipse cx="350" cy="248" rx="4" ry="7" fill="#A97E4F"/><ellipse cx="92" cy="226" rx="10" ry="5" fill="#4E8A3E"/><ellipse cx="150" cy="232" rx="8" ry="4" fill="#5C9A48"/></g>
      <path d="M0 300 L0 262 Q30 252 60 266 L80 300Z" fill="#3D5A24"/><path d="M400 300 L400 258 Q370 250 340 268 L325 300Z" fill="#3D5A24"/>`,
    panneau: (id) => `<defs><linearGradient id="${id}s" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#6AA6DC"/><stop offset="1" stop-color="#D4E8F6"/></linearGradient></defs>
      <rect width="400" height="300" fill="url(#${id}s)"/>
      <path d="M0 210 Q100 170 210 196 T400 186 L400 300 L0 300Z" fill="#7FA556"/><path d="M0 250 Q140 226 260 246 T400 240 L400 300 L0 300Z" fill="#5D8238"/>
      <rect x="192" y="60" width="16" height="240" fill="#7B5A3A"/><rect x="192" y="60" width="5" height="240" fill="#93704C"/>
      <rect x="150" y="52" width="100" height="26" rx="3" fill="#F6F1E2"/><rect x="164" y="61" width="72" height="8" rx="2" fill="#3A3226"/>
      <path d="M112 92 H272 L294 112 L272 132 H112Z" fill="#F2C230"/><rect x="124" y="103" width="96" height="8" rx="2" fill="#3A3226"/><rect x="124" y="116" width="58" height="6" rx="2" fill="#3A3226" opacity=".8"/><rect x="236" y="104" width="26" height="12" rx="2" fill="#3A3226"/>
      <path d="M108 146 H276 V186 H108 L86 166Z" fill="#F2C230"/><rect x="124" y="156" width="80" height="8" rx="2" fill="#3A3226"/><rect x="124" y="169" width="104" height="6" rx="2" fill="#3A3226" opacity=".8"/><rect x="240" y="157" width="26" height="12" rx="2" fill="#3A3226"/>`,
  };
  /** A drawing standing for a photo, w × h, corners r, with html laid over it. */
  function pic(kind, w, h, r, over) {
    const id = 'p41a' + ++uid;
    return `<div style="flex:none;width:${w}px;height:${h}px;border-radius:${r || 0}px;overflow:hidden;position:relative"><svg width="${w}" height="${h}" viewBox="0 0 400 300" preserveAspectRatio="xMidYMid slice" style="display:block">${ART[kind](id)}</svg>${over || ''}</div>`;
  }
  /** The bearing written on a photo (« ↑ 146° »), bottom left. */
  const bearingChip = (deg, big) => `<div style="position:absolute;left:${big ? 8 : 5}px;bottom:${big ? 8 : 5}px;height:${big ? 24 : 18}px;padding:0 ${big ? 8 : 5}px 0 ${big ? 4 : 2}px;border-radius:${big ? 12 : 9}px;background:rgba(0,0,0,.55);color:#fff;font-size:${big ? 13 : 11}px;font-weight:500;display:flex;align-items:center;gap:1px">${ic('arrow_upward', '#fff', big ? 16 : 13, `transform:rotate(${deg}deg)`)}${deg}°</div>`;

  /* ---------- map: waypoint markers, cones ---------- */
  const GLYPH = { sommet: 'terrain', arbre: 'park', parking: 'local_parking', rdv: 'groups', drapeau: 'flag' };
  /** A waypoint on the map: 32 dp round icon, white ring, its name under it; badge = has photos; sel = chosen. */
  function marker(x, y, o) {
    const s = 32, c = o.color || GREEN;
    let h = '';
    if (o.sel) h += `<div style="${at(x - 24, y - 24, 'width:48px;height:48px;border-radius:50%;background:rgba(22,58,74,.18);border:2px solid ' + PETROL)}"></div>`;
    h += `<div style="${at(x - s / 2, y - s / 2, `width:${s}px;height:${s}px;border-radius:50%;background:${c};border:2px solid #fff;box-sizing:border-box;${K.SH2}display:flex;align-items:center;justify-content:center`)}">${ic(GLYPH[o.glyph] || o.glyph || 'terrain', '#fff', 18)}</div>`;
    if (o.badge) h += `<div style="${at(x + 7, y - 21, `width:19px;height:19px;border-radius:50%;background:${PETROL};border:2px solid #fff;box-sizing:border-box;display:flex;align-items:center;justify-content:center;${K.SH1}`)}">${ic('photo_camera', '#fff', 11)}</div>`;
    if (o.label) h += `<div style="${at(x - 80, y + 18, 'width:160px;text-align:center;font-size:12.5px;line-height:15px;font-weight:500;color:#102A35;text-shadow:0 0 2px #fff,0 0 2px #fff,0 0 3px #fff,0 0 4px #fff')}">${o.label}</div>`;
    return h;
  }
  /** A shot direction: a sector of the field of view, drawn at a fixed size on the screen, from (x, y) towards deg. */
  function cone(x, y, deg, o) {
    const q = o || {}, len = q.len || 70, fov = q.fov || 60, c = q.color || GREEN, a = (fov / 2) * Math.PI / 180;
    const L = len + 2;
    const x1 = L + len * Math.sin(-a), y1 = L - len * Math.cos(-a), x2 = L + len * Math.sin(a), y2 = L - len * Math.cos(a);
    const d = `M${L} ${L} L${x1.toFixed(1)} ${y1.toFixed(1)} A${len} ${len} 0 0 1 ${x2.toFixed(1)} ${y2.toFixed(1)}Z`;
    return `<svg width="${2 * L}" height="${2 * L}" style="${at(x - L, y - L, `transform:rotate(${deg}deg);transform-origin:${L}px ${L}px;overflow:visible`)}"><path d="${d}" fill="${c}" fill-opacity="${q.strong ? 0.5 : 0.3}" stroke="${c}" stroke-opacity="${q.strong ? 0.95 : 0.7}" stroke-width="${q.strong ? 2 : 1.5}"/></svg>`;
  }
  /** Dotted line between the place of the shot and the waypoint. */
  const dotted = (x1, y1, x2, y2, c) => `<svg width="360" height="760" style="position:absolute;left:0;top:0;overflow:visible"><line x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}" stroke="#fff" stroke-width="4" stroke-linecap="round" opacity=".9"/><line x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}" stroke="${c || PETROL}" stroke-width="2" stroke-dasharray="4 5" stroke-linecap="round"/></svg>`;
  /** The place of a shot: a small camera disc. */
  const shotPlace = (x, y) => `<div style="${at(x - 11, y - 11, `width:22px;height:22px;border-radius:50%;background:#fff;border:2px solid ${PETROL};box-sizing:border-box;display:flex;align-items:center;justify-content:center;${K.SH1}`)}">${ic('photo_camera', PETROL, 12)}</div>`;

  /* ---------- the sheet of a waypoint (tracks/TappedItemSheet.kt, measured on its render) ---------- */
  const W3 = { name: 'Les Trois Têtes', sub: '1020 m · 45.49000, 5.99000' };
  function tile(icon, label, extra) {
    return `<div style="flex:1;min-width:0;height:70px;border-radius:14px;background:#E2ECEF;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:4px;color:${PETROL};padding:0 4px">${extra || ic(icon, PETROL, 24)}<div style="font-size:14px;line-height:17px;font-weight:500;text-align:center">${label}</div></div>`;
  }
  /** The photo strip of variant A: 76 dp thumbnails (three and « + » fill 360 dp), the bearing on each, « + » last. */
  function strip(items, size) {
    const s = size || 76;
    return `<div style="display:flex;gap:8px;padding:0 16px;overflow:hidden">${items.map((p) => pic(p[0], s, s, 12, p[1] != null ? bearingChip(p[1]) : '')).join('')}<div style="flex:none;width:${s}px;height:${s}px;border-radius:12px;border:1.5px dashed #8FA3AB;box-sizing:border-box;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:2px;color:${PETROL};font-size:13px;font-weight:500">${ic('add_a_photo', PETROL, 26)}Ajouter</div></div>`;
  }
  const PHOTOS = [['sommet', 146], ['panneau', 212], ['arbre', null]];
  function wptSheet(o) {
    const v = o.variant || 'none';
    const head = `<div style="display:flex;align-items:center;padding:0 4px 0 16px;height:52px"><div style="flex:none;width:40px;height:40px;border-radius:50%;background:${GREEN};display:flex;align-items:center;justify-content:center">${ic('terrain', '#fff', 24)}</div><div style="flex:1;min-width:0;padding-left:12px"><div style="font-size:22px;line-height:28px;color:#122027;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${W3.name}</div><div style="font-size:14px;line-height:20px;color:#506169">${W3.sub}</div></div>${K.more('#506169')}</div>`;
    const banner = v === 'B' ? `<div style="padding:0 16px 14px">${pic('sommet', 328, 184, 14, `<div style="position:absolute;right:8px;top:8px;height:24px;padding:0 10px;border-radius:12px;background:rgba(0,0,0,.55);color:#fff;font-size:13px;font-weight:500;display:flex;align-items:center">1 / 3</div>${bearingChip(146, true)}<div style="position:absolute;left:0;right:0;bottom:8px;display:flex;justify-content:center;gap:6px">${[1, 0, 0].map((on) => `<span style="width:7px;height:7px;border-radius:50%;background:#fff;opacity:${on ? 1 : 0.55}"></span>`).join('')}</div>`)}</div>` : '';
    const stripA = v === 'A' ? `<div style="padding-top:12px">${strip(PHOTOS)}</div>` : '';
    const links = o.links ? `<div style="display:flex;align-items:center;gap:14px;margin:10px 12px 0;padding:8px 12px;border-radius:14px;background:#fff;border:1px solid #D5DEE2">${ic('link', PETROL, 22)}<div style="flex:1;min-width:0"><div style="font-size:15px;line-height:20px;color:#122027">Page du sommet</div><div style="font-size:13px;line-height:18px;color:#506169">fr.wikipedia.org</div></div>${ic('open_in_new', '#506169', 20)}</div>` : '';
    const dist = `<div style="padding:${v === 'A' ? 14 : 18}px 16px 0"><div style="display:flex;align-items:center;gap:18px"><div style="font-size:34px;line-height:40px;font-weight:700;color:#122027">3.90 km</div>${ic('south_east', PETROL, 30)}<div style="font-size:19px;color:#122027">cap 146° SE</div></div><div style="font-size:14px;line-height:20px;color:#506169;margin-top:2px">depuis votre position</div></div>`;
    const go = `<div style="margin:16px 12px 0;height:48px;border-radius:14px;background:${PETROL};color:#fff;display:flex;align-items:center;justify-content:center;gap:12px;font-size:16px;font-weight:500">${ic('near_me', '#fff', 22)}Aller vers ce point</div>`;
    const stack = `<div style="position:relative;width:34px;height:26px"><div style="position:absolute;left:8px;top:0;width:24px;height:20px;border-radius:4px;background:#9FB4C6;border:1.5px solid #fff"></div><div style="position:absolute;left:0;top:5px;width:26px;height:21px;border-radius:4px;overflow:hidden;border:1.5px solid #fff;box-sizing:border-box">${pic('sommet', 26, 21, 0)}</div></div>`;
    const third = v === 'C' ? tile('', 'Photos · 3', stack) : o.addTile ? tile('add_a_photo', 'Photo') : '';
    const tiles = `<div style="display:flex;gap:8px;margin:12px 12px 0">${tile('notifications', 'Alerte de proximité')}${tile('edit', 'Modifier')}${third}</div>`;
    return `<div style="position:absolute;left:0;right:0;bottom:0;background:${SB};border-radius:28px 28px 0 0;${K.SH3}padding-bottom:16px;color:#122027"><div style="display:flex;justify-content:center;padding:22px 0 ${v === 'B' ? 14 : 28}px"><div style="width:32px;height:4px;border-radius:2px;background:#506169"></div></div>${banner}${head}${stripA}${links}${dist}${go}${tiles}</div>`;
  }

  /* ---------- small parts ---------- */
  /** A dropdown menu of text items (Material 3, as the app's ⋮ menus). */
  /** The ⋮ menu of the app (ui/theme/Controls.kt): white, 12 dp corners, labels in Medium 14 sp (M3 labelLarge). */
  function menu(items, x, y, w) {
    return `<div style="${at(x, y, `width:${w}px;background:#fff;border-radius:12px;${K.SH3}padding:8px 0;color:#122027`)}">${items.map((it) => {
      if (it === '-') return '<div style="height:1px;background:#D5DEE2;margin:8px 0"></div>';
      const o = typeof it === 'string' ? { l: it } : it;
      const col = o.danger ? '#BA1A1A' : '#122027';
      return `<div style="min-height:48px;display:flex;align-items:center;gap:12px;padding:4px 12px;${o.hi ? 'background:#D3EEEC;' : ''}">${o.i ? ic(o.i, o.danger ? '#BA1A1A' : '#506169', 24) : ''}<div style="flex:1;min-width:0;padding-left:${o.i ? 0 : 4}px"><div style="font-size:14px;line-height:20px;letter-spacing:.1px;font-weight:500;color:${col}">${o.l}</div>${o.s ? `<div style="font-size:12px;line-height:16px;color:#506169">${o.s}</div>` : ''}</div>${o.badge ? `<span style="font-size:11px;font-weight:500;color:#0B5B57">${o.badge}</span>` : ''}</div>`;
    }).join('')}</div>`;
  }
  /** A row of a sheet (share/GroupShares.kt SheetRow): icon, title, subtitle. */
  const sheetRow = (icon, title, sub, o) => `<div style="display:flex;align-items:center;gap:16px;min-height:64px;padding:6px 16px;${(o && o.hi) ? 'background:#E6F4F3;' : ''}">${ic(icon, (o && o.c) || PETROL, 24)}<div style="flex:1;min-width:0"><div style="font-size:16px;line-height:22px;color:#122027">${title}</div>${sub ? `<div style="font-size:14px;line-height:19px;color:#506169">${sub}</div>` : ''}</div>${(o && o.chev) ? ic('keyboard_arrow_right', '#506169', 22) : ''}</div>`;
  /** A Material bottom sheet on the light sheet colour, with its handle. */
  const sheet = (html, scrim) => `${scrim === false ? '' : '<div style="position:absolute;inset:0;background:rgba(0,0,0,.32)"></div>'}<div style="position:absolute;left:0;right:0;bottom:0;background:${SB};border-radius:28px 28px 0 0;${K.SH3}padding-bottom:16px;color:#122027"><div style="display:flex;justify-content:center;padding:22px 0 18px"><div style="width:32px;height:4px;border-radius:2px;background:#506169"></div></div>${html}</div>`;
  const scrim = () => '<div style="position:absolute;inset:0;background:rgba(0,0,0,.32)"></div>';
  /** A retouched render: the PNG of today's code (360 × 760), cut and moved by slices [[fromY, toY, atY]]. */
  function render(file, slices) {
    const sl = slices || [[0, 760, 0]];
    return sl.map(([a, b, y]) => `<div style="${at(0, y, `width:360px;height:${b - a}px;background:url(img/${file}) 0 ${-a}px/360px 760px no-repeat`)}"></div>`).join('');
  }
  const cover = (x, y, w, h, c) => `<div style="${at(x, y, `width:${w}px;height:${h}px;background:${c}`)}"></div>`;
  const textAt = (x, y, html, css) => `<div style="${at(x, y, css || '')}">${html}</div>`;
  const btnText = (l, c) => `<div style="height:40px;padding:0 12px;display:flex;align-items:center;font-size:14px;font-weight:500;color:${c || PETROL}">${l}</div>`;
  /** Outlined text field of the app (label in the border). */
  const field = (label, value, w) => `<div style="position:relative;width:${w || '100%'};height:56px;border:1px solid #A9BAC1;border-radius:12px;box-sizing:border-box;display:flex;align-items:center;padding:0 16px;font-size:16px;color:#122027"><span style="position:absolute;left:12px;top:-9px;padding:0 4px;background:#fff;font-size:12px;color:#506169">${label}</span>${value}</div>`;
  /** The position box of the waypoint dialog (waypoints/WaypointDialog.kt). */
  const posBox = (coords, extra) => `<div style="border-radius:16px;background:#E2ECEF;padding:8px 14px 8px 12px;display:flex;flex-direction:column;gap:2px"><div style="display:flex;align-items:center;gap:12px;height:40px">${ic('place', '#506169', 24)}<span style="flex:1;font-size:15.5px;color:#506169">${coords}</span><span style="font-size:15px;font-weight:500;color:${PETROL};display:flex;align-items:center">DD${ic('arrow_drop_down', PETROL, 22)}</span></div>${extra || ''}<div style="display:flex;align-items:center;gap:12px;height:40px">${ic('terrain', '#506169', 24)}<span style="flex:1;font-size:15.5px;color:#506169">442 m · relief</span>${ic('edit', '#506169', 22)}</div></div>`;
  const flagBadge = `<div style="position:relative;flex:none;width:48px;height:48px;border-radius:50%;background:#E53935;display:flex;align-items:center;justify-content:center">${ic('flag', '#fff', 28)}<div style="position:absolute;right:-2px;bottom:-2px;width:20px;height:20px;border-radius:50%;background:#fff;display:flex;align-items:center;justify-content:center">${ic('edit', '#506169', 13)}</div></div>`;
  const dialogBtns = (third) => `<div style="display:flex;align-items:center;justify-content:flex-end;gap:8px;margin-top:18px">${btnText('Annuler')}<div style="height:40px;padding:0 16px;border-radius:14px;background:#D3EEEC;color:#0B5B57;display:flex;align-items:center;font-size:14px;font-weight:500">${third || 'Y aller'}</div><div style="height:40px;padding:0 18px;border-radius:14px;background:${PETROL};color:#fff;display:flex;align-items:center;font-size:14px;font-weight:500">Enregistrer</div></div>`;

  /* ---------- the screens ---------- */
  const S = {};

  // 1. The sheet of a waypoint
  const mapTop = (o) => K.mapBg() + (o && o.cones ? cone(232, 70, 146, { strong: true }) + cone(232, 70, 212) : '') + marker(232, 70, { glyph: 'sommet', color: GREEN, label: 'Les Trois Têtes', sel: true, badge: o && o.badge });
  S['01-fiche-A'] = () => mapTop({ cones: true }) + wptSheet({ variant: 'A' });
  S['01-fiche-A-sans-photo'] = () => K.mapBg() + marker(232, 120, { glyph: 'sommet', label: 'Les Trois Têtes', sel: true }) + wptSheet({ variant: 'none', addTile: true, links: true });
  S['01-fiche-B'] = () => mapTop({ cones: true }) + wptSheet({ variant: 'B' });
  S['01-fiche-C'] = () => mapTop({ cones: true }) + wptSheet({ variant: 'C' });

  // 2. Adding a photo: the dialog, the choice, the camera of ToolMap
  S['02-dialogue'] = () => K.mapBg() + scrim() + `<div style="${at(20, 130, `width:320px;background:#fff;border-radius:28px;${K.SH3}padding:24px 24px 16px;box-sizing:border-box;color:#122027`)}"><div style="font-size:24px;line-height:32px;margin-bottom:18px">Nouveau waypoint</div><div style="display:flex;align-items:center;gap:12px;margin-bottom:12px">${flagBadge}${field('Nom', '<span style="background:#A9BAC1;color:#122027;padding:2px 0">Waypoint 1</span>', '212px')}</div>${posBox('45.455300, 5.979000')}<div style="margin-top:14px"><div style="font-size:12px;line-height:16px;font-weight:500;color:#506169;margin:0 0 6px 2px">Photos</div><div style="display:flex;gap:8px;align-items:center">${pic('sommet', 56, 56, 10, bearingChip(146))}<div style="flex:none;height:56px;padding:0 14px;border-radius:10px;border:1.5px dashed #8FA3AB;box-sizing:border-box;display:flex;align-items:center;gap:8px;color:${PETROL};font-size:14px;font-weight:500">${ic('add_a_photo', PETROL, 22)}Ajouter une photo</div></div></div><div style="display:flex;align-items:center;gap:10px;height:44px;margin-top:6px;padding-left:12px;color:${PETROL};font-size:15px;font-weight:500">${ic('add', PETROL, 22)}Ajouter une description</div>${dialogBtns()}</div>`;
  S['02-ajout'] = () => K.mapBg() + marker(232, 120, { glyph: 'sommet', label: 'Les Trois Têtes' }) + sheet(`<div style="padding:0 16px 8px;font-size:16px;font-weight:500">Ajouter une photo</div>${sheetRow('photo_camera', 'Prendre une photo', 'La direction de prise de vue est notée')}${sheetRow('photo_library', 'Choisir dans la galerie', "Jusqu'à 10 photos ; leur direction est souvent inconnue")}`);
  S['02-viseur'] = () => {
    const ticks = [];
    for (let d = 100; d <= 192; d += 5) {
      const x = 180 + (d - 146) * 3.6;
      const major = d % 45 === 0, mid = d % 15 === 0;
      ticks.push(`<div style="${at(x - 0.75, major ? 0 : mid ? 4 : 8, `width:1.5px;height:${major ? 14 : mid ? 10 : 6}px;background:#fff;opacity:${major ? 1 : 0.8}`)}"></div>`);
      if (major) ticks.push(`<div style="${at(x - 15, 16, 'width:30px;text-align:center;font-size:12px;font-weight:700;color:#fff')}">${d === 135 ? 'SE' : d === 180 ? 'S' : 'E'}</div>`);
      else if (mid) ticks.push(`<div style="${at(x - 15, 16, 'width:30px;text-align:center;font-size:11px;color:#fff;opacity:.85')}">${d}</div>`);
    }
    return `<div style="position:absolute;inset:0;background:#000"></div>${K.statusBar(true, '#000')}
      <div style="${at(0, 84)}">${pic('sommet', 360, 480, 0)}</div>
      <div style="${at(0, 84, 'width:360px;height:120px;background:linear-gradient(rgba(0,0,0,.55),rgba(0,0,0,0))')}"></div>
      <div style="${at(0, 96, 'width:360px;height:36px;overflow:hidden')}">${ticks.join('')}</div>
      <div style="${at(173, 92, 'width:0;height:0;border-left:7px solid transparent;border-right:7px solid transparent;border-top:9px solid #FFD54F')}"></div>
      <div style="${at(8, 28, 'width:48px;height:48px;display:flex;align-items:center;justify-content:center')}">${ic('close', '#fff', 26)}</div>
      <div style="${at(110, 34, 'width:140px;height:36px;border-radius:18px;background:rgba(255,255,255,.16);display:flex;align-items:center;justify-content:center;gap:6px;color:#fff;font-size:17px;font-weight:500')}">${ic('explore', '#FFD54F', 20)}146° SE</div>
      <div style="${at(304, 28, 'width:48px;height:48px;display:flex;align-items:center;justify-content:center')}">${ic('flash_auto', '#fff', 24)}</div>
      <div style="${at(60, 524, 'width:240px;height:28px;border-radius:14px;background:rgba(0,0,0,.55);color:#fff;font-size:13px;display:flex;align-items:center;justify-content:center;gap:6px')}">${ic('explore', '#fff', 16)}Direction notée au déclenchement</div>
      <div style="${at(0, 564, 'width:360px;height:196px;background:#000')}"></div>
      <div style="${at(36, 618)}">${pic('panneau', 48, 48, 12)}</div>
      <div style="${at(144, 606, 'width:72px;height:72px;border-radius:50%;border:4px solid #fff;box-sizing:border-box;display:flex;align-items:center;justify-content:center')}"><div style="width:56px;height:56px;border-radius:50%;background:#fff"></div></div>
      <div style="${at(276, 618, 'width:48px;height:48px;border-radius:50%;background:rgba(255,255,255,.16);display:flex;align-items:center;justify-content:center')}">${ic('cameraswitch', '#fff', 26)}</div>
      <div style="${at(0, 700, 'width:360px;text-align:center;font-size:13px;color:#C9D6DC')}">Les Trois Têtes · 2 photos</div>`;
  };

  // 3. The viewer
  S['03-visionneuse'] = (withMenu) => `<div style="position:absolute;inset:0;background:#000"></div>${K.statusBar(true, '#000')}
    <div style="${at(0, 24, 'width:360px;height:64px;display:flex;align-items:center;padding:0 4px;box-sizing:border-box;color:#fff')}"><div style="width:48px;height:48px;display:flex;align-items:center;justify-content:center">${ic('arrow_back', '#fff')}</div><div style="flex:1;padding-left:8px"><div style="font-size:19px;line-height:24px">Les Trois Têtes</div><div style="font-size:13px;line-height:18px;color:#B4C7CF">Photo 1 sur 3</div></div><div style="width:48px;height:48px;display:flex;align-items:center;justify-content:center">${ic('more_vert', '#fff')}</div></div>
    <div style="${at(0, 168)}">${pic('sommet', 360, 270, 0)}</div>
    <div style="${at(0, 452, 'width:360px;display:flex;justify-content:center;gap:7px')}">${[1, 0, 0].map((on) => `<span style="width:7px;height:7px;border-radius:50%;background:#fff;opacity:${on ? 1 : 0.4}"></span>`).join('')}</div>
    <div style="${at(16, 520, 'width:328px;color:#fff')}"><div style="display:flex;align-items:center;gap:12px;font-size:16px;line-height:24px">${ic('schedule', '#B4C7CF', 20)}21 oct. 2026 à 10:42</div><div style="display:flex;align-items:center;gap:12px;font-size:16px;line-height:24px;margin-top:8px">${ic('arrow_upward', '#FFD54F', 20, 'transform:rotate(146deg)')}Direction 146° SE</div><div style="font-size:13px;line-height:18px;color:#B4C7CF;margin:2px 0 0 32px">Notée par la boussole · fiable</div></div>
    <div style="${at(16, 640, 'width:328px;height:48px;border-radius:14px;background:rgba(255,255,255,.14);color:#fff;display:flex;align-items:center;justify-content:center;gap:10px;font-size:15px;font-weight:500')}">${ic('map', '#fff', 22)}Voir sur la carte</div>
    ${withMenu ? menu([{ i: 'share', l: 'Partager cette photo' }, { i: 'save_alt', l: 'Enregistrer dans la galerie', hi: true }, { i: 'vertical_align_top', l: 'Mettre en premier' }, { i: 'explore', l: 'Régler la direction' }, '-', { i: 'delete', l: 'Supprimer la photo', danger: true }], 120, 64, 232) : ''}`;
  S['03-visionneuse-menu'] = () => S['03-visionneuse'](true);

  // 4. Cones on the map
  const otherMarkers = (badges) => marker(124, 300, { glyph: 'arbre', color: ORANGE, label: 'Arbre tombé', badge: badges }) + marker(196, 420, { glyph: 'parking', color: BLUE, label: 'Parking du fort' }) + marker(70, 520, { glyph: 'drapeau', color: '#E53935', label: 'Point de vue', badge: badges });
  S['04-cone-A'] = () => K.mapBg() + otherMarkers(true) + marker(232, 120, { glyph: 'sommet', label: 'Les Trois Têtes', badge: true }) + K.mapChrome({ noZoom: true }) + K.bottomBar(-1);
  S['04-cone-A-choisi'] = () => K.mapBg() + cone(232, 70, 146, { strong: true }) + cone(232, 70, 212) + otherMarkers(true) + marker(232, 70, { glyph: 'sommet', label: 'Les Trois Têtes', sel: true, badge: true }) + wptSheet({ variant: 'A' });
  S['04-cone-B'] = () => K.mapBg() + cone(232, 120, 146) + cone(232, 120, 212) + cone(124, 300, 20, { color: ORANGE }) + cone(70, 520, 75, { color: '#E53935' }) + otherMarkers(false) + marker(232, 120, { glyph: 'sommet', label: 'Les Trois Têtes' }) + K.mapChrome({ noZoom: true }) + K.bottomBar(-1);
  S['04-cone-C'] = () => K.mapBg() + otherMarkers(false) + marker(232, 120, { glyph: 'sommet', label: 'Les Trois Têtes' }) + K.mapChrome({ noZoom: true }) + K.bottomBar(-1);
  S['04-origine-A'] = () => K.mapBg() + dotted(300, 330, 232, 120) + cone(300, 330, 342, { strong: true, len: 80 }) + shotPlace(300, 330) + marker(232, 120, { glyph: 'sommet', label: 'Les Trois Têtes', sel: true, badge: true }) + textAt(196, 344, 'Photo prise d\'ici', 'width:200px;font-size:12px;font-weight:500;color:#102A35;text-shadow:0 0 2px #fff,0 0 2px #fff,0 0 3px #fff') + K.mapChrome({ noZoom: true }) + K.bottomBar(-1);
  S['04-origine-B'] = () => K.mapBg() + cone(232, 120, 342, { strong: true, len: 80 }) + marker(232, 120, { glyph: 'sommet', label: 'Les Trois Têtes', sel: true, badge: true }) + K.mapChrome({ noZoom: true }) + K.bottomBar(-1);

  // 5. Sharing outside ToolMap
  S['05-partage-actuel'] = () => render('01-fiche-actuel.png') + menu(['Partager', 'Exporter', 'Masquer', 'Supprimer'], 196, 524, 152);
  S['05-partage-A'] = () => mapTop({ cones: true }) + sheet(`<div style="padding:0 16px 2px;font-size:16px;font-weight:500">Partager « Les Trois Têtes »</div><div style="padding:0 16px 8px;font-size:13px;color:#506169">Waypoint et 3 photos</div>${sheetRow('photo_library', 'Photos et position', 'Pour une messagerie : les 3 photos, le nom et les coordonnées')}${sheetRow('folder_zip', 'Fichier KMZ', 'Pour une autre application de cartes, avec les photos')}${sheetRow('description', 'Fichier GPX', 'Sans les photos')}${sheetRow('groups', 'Envoyer au groupe', 'Le point et une photo réduite (11 Ko)')}`);
  S['05-partage-B'] = () => mapTop({ cones: true }) + wptSheet({ variant: 'A' }) + menu(['Partager (GPX)', { l: 'Partager les photos', hi: true }, 'Exporter', 'Masquer', 'Supprimer'], 176, 420, 172);

  // 6. The group
  const sendDialog = (photo, quality) => `<div style="${at(20, quality ? 150 : 190, `width:320px;background:#fff;border-radius:28px;${K.SH3}padding:24px 24px 14px;box-sizing:border-box;color:#122027`)}"><div style="font-size:24px;line-height:32px;margin-bottom:18px">Envoyer au groupe</div>${field('Nom', 'Les Trois Têtes')}<div style="display:flex;align-items:center;min-height:52px;margin-top:10px">${ic('place', '#506169', 24)}<div style="flex:1;padding-left:16px"><div style="font-size:15.5px;line-height:22px;color:#506169">Waypoint · 2 h · Silencieux</div><div style="font-size:13px;line-height:18px;color:#506169">Toucher pour changer</div></div>${ic('keyboard_arrow_right', '#506169', 24)}</div>${photo ? `<div style="margin-top:10px;padding:8px 12px 12px;border-radius:16px;background:#EEF3F5"><div style="display:flex;align-items:center;height:36px"><div style="flex:1;font-size:15px;line-height:20px;color:#122027">Joindre la photo</div>${K.sw(true).replace('margin:0 8px', 'margin:0')}</div><div style="display:flex;align-items:center;gap:12px;margin-top:6px">${pic('sommet', 56, 56, 10, bearingChip(146))}<div style="flex:1;min-width:0"><div style="font-size:13px;line-height:18px;color:#506169">${quality ? 'Photo 1 sur 3' : 'Réduite pour le groupe'}</div>${quality ? '' : '<div style="font-size:13px;line-height:18px;color:#506169">480 × 360 · 11 Ko</div>'}<div style="font-size:13px;line-height:18px;color:${TEAL};font-weight:500;margin-top:2px">Choisir une autre photo</div></div></div></div>` : ''}${quality ? `<div style="margin-top:12px;font-size:12px;font-weight:500;color:#506169">Qualité de la photo</div><div style="display:flex;height:40px;margin-top:6px;border:1px solid #B7C6CC;border-radius:20px;overflow:hidden"><div style="flex:1;display:flex;align-items:center;justify-content:center;gap:6px;font-size:14px;font-weight:500;color:#122027">Réduite · 11 Ko</div><div style="flex:1;display:flex;align-items:center;justify-content:center;gap:6px;font-size:14px;font-weight:500;background:#D3EEEC;color:#0B5B57;border-left:1px solid #B7C6CC">${ic('check', '#0B5B57', 18)}Bonne · 120 Ko</div></div><div style="font-size:12.5px;line-height:17px;color:#9A5B1E;margin-top:8px">En 10 messages ; invisible pour les membres qui n'ont pas mis ToolMap à jour.</div>` : ''}<div style="display:flex;justify-content:flex-end;gap:8px;margin-top:16px">${btnText('Annuler')}${btnText('Envoyer')}</div></div>`;
  S['06-groupe-A'] = () => K.mapBg() + scrim() + sendDialog(true);
  S['06-groupe-B'] = () => K.mapBg() + scrim() + sendDialog(true, true);
  S['06-groupe-recu'] = () => K.mapBg() + cone(170, 150, 20, { color: ORANGE, strong: true }) + marker(170, 150, { glyph: 'arbre', color: ORANGE, label: 'Arbre tombé', sel: true, badge: true }) + sheet(`<div style="padding:0 16px">${pic('arbre', 328, 200, 14, bearingChip(20, true) + '<div style="position:absolute;right:8px;top:8px;height:24px;padding:0 10px;border-radius:12px;background:rgba(0,0,0,.55);color:#fff;font-size:12px;font-weight:500;display:flex;align-items:center">Réduite · 10 Ko</div>')}</div><div style="display:flex;align-items:center;gap:16px;padding:14px 16px 6px">${ic('place', ORANGE, 30)}<div style="flex:1;min-width:0"><div style="font-size:17px;line-height:22px;font-weight:500">Arbre tombé</div><div style="font-size:14px;line-height:19px;color:#506169">Waypoint · Galaxy A54 · encore 1 h 50</div></div></div>${sheetRow('place', 'Voir sur la carte', '', { c: '#506169' })}${sheetRow('add', 'Garder dans mes waypoints', 'Une copie à vous, avec la photo, qui reste après le groupe', { c: '#506169' })}${sheetRow('delete', '<span style="color:#BA1A1A">Retirer du groupe</span>', '', { c: '#BA1A1A' })}`, false);

  // 7. What the group receives (real photos: SpaceX, public domain; grass, CC0; see the page)
  S['07-qualite'] = () => {
    // Two 148 dp pictures side by side (312 dp inside the card), then the same detail enlarged under them.
    const W = 148;
    const shot = (src, h, cap) => `<figure style="margin:0;width:${W}px"><div style="width:${W}px;height:${h}px;overflow:hidden;border-radius:8px;background:#ddd"><img src="${src}" alt="" style="width:${W}px;height:${h}px;object-fit:cover;display:block"></div><figcaption style="font-size:11.5px;line-height:15px;color:#506169;margin-top:4px;white-space:nowrap">${cap}</figcaption></figure>`;
    const zoom = (src, h) => `<div style="width:${W}px;height:84px;overflow:hidden;border-radius:8px;position:relative"><img src="${src}" alt="" style="position:absolute;width:${W * 2.4}px;left:${-W * 0.7}px;top:${-h * 0.5}px"></div>`;
    const pair = (orig, small, h, title, a, b, note) => `<div style="margin:0 12px 12px;padding:10px 12px 10px;border-radius:14px;background:#fff"><div style="font-size:14px;font-weight:500;color:#122027;margin-bottom:6px">${title}</div><div style="display:flex;gap:8px">${shot(orig, h, a)}${shot(small, h, b)}</div><div style="display:flex;gap:8px;margin-top:6px">${zoom(orig, h)}${zoom(small, h)}</div>${note ? `<div style="font-size:11px;line-height:15px;color:#6F8790;margin-top:4px">${note}</div>` : ''}</div>`;
    // The content is positioned so that it paints above the absolute background.
    return `<div style="position:absolute;inset:0;background:#F2F5F6"></div><div style="position:relative"><div style="padding:12px 16px 8px"><div style="font-size:18px;line-height:24px;font-weight:500;color:${PETROL}">Ce que le groupe reçoit</div><div style="font-size:13px;line-height:18px;color:#506169;margin-top:2px">À gauche la photo gardée par le téléphone, à droite celle qui tient dans un point du groupe (11,5 Kio au plus).</div></div>${pair('assets/fusee-origine.jpg', 'assets/fusee-groupe.webp', 99, 'Photo ordinaire (paysage, ciel)', 'Gardée : 640 × 427', 'Groupe : 480 × 320 · 9 Ko', 'Dessous : le même détail agrandi.')}${pair('assets/herbe-origine.jpg', 'assets/herbe-groupe.webp', 112, 'Pire cas : herbe, feuillage', 'Gardée : 512 × 512', 'Groupe : 240 × 240 · 10,6 Ko')}<div style="padding:0 16px;font-size:11px;line-height:15px;color:#6F8790">Photos libres : lancement de DSCOVR par SpaceX (domaine public) et herbe (CC0), échantillons de scikit-image.</div></div>`;
  };

  // 8. Backup
  S['08-sauvegarde-A'] = () => {
    // Today's render (positions measured on it, in dp). « Photos » goes under « Traces et waypoints »: the « Favoris »
    // row is copied as a template (same checkbox and divider), its icon and texts replaced; the rows under it move
    // down by one row (49 dp) and scroll under the bottom bar.
    const GREY = '#506169';
    const base = render('08-sauvegarde-actuel.png', [[0, 331, 0], [331, 380, 331], [331, 642, 380], [691, 760, 691]]);
    const newRow = cover(30, 340, 270, 30, '#fff') + textAt(32, 343, ic('photo_library', GREY, 24)) +
      textAt(72, 344.5, 'Photos', 'font-size:16px;line-height:20px;letter-spacing:.5px;font-weight:400;color:#122027') +
      textAt(0, 345.2, '48.0 Mo', `width:291px;text-align:right;font-size:14px;line-height:20px;letter-spacing:.25px;font-weight:400;color:${GREY}`);
    // the size card: the total and its gauge count the photos
    const card = cover(18, 150, 323, 88, '#fff') +
      `<div style="${at(31.5, 153.4, 'display:flex;align-items:baseline;gap:8px;line-height:36px;white-space:nowrap')}"><span style="font-size:28px;font-weight:700;color:#122027">51.3 Mo</span><span style="font-size:14px;font-weight:400;color:${GREY}">fichier .zip</span></div>` +
      `<div style="${at(32, 200, 'width:295.5px;height:10px;border-radius:5px;overflow:hidden;display:flex;gap:2px')}"><div style="width:19px;background:${PETROL}"></div><div style="flex:1;background:${TEAL}"></div></div>` +
      `<div style="${at(32, 218.5, `display:flex;gap:16px;font-size:13px;line-height:16px;font-weight:400;color:${GREY};white-space:nowrap`)}"><span style="display:flex;align-items:center;gap:7px"><span style="width:10px;height:10px;border-radius:2px;background:${PETROL}"></span>Données 3.3 Mo</span><span style="display:flex;align-items:center;gap:7px"><span style="width:10px;height:10px;border-radius:2px;background:${TEAL}"></span>Photos 48.0 Mo</span></div>`;
    const bottom = cover(14, 700, 128, 50, '#fff') + textAt(16, 709, 'Sans les cartes hors<br>ligne : 51.3 Mo', `font-size:13px;line-height:16px;font-weight:400;color:${GREY};white-space:nowrap`);
    return base + newRow + card + bottom;
  };

  // 9. Library: create from the list (« + Nouveau dossier » row cut out: y 112 → 156)
  const LIST_CUT = [[0, 112, 0], [156, 760, 112]];
  /** The list moved up by the 44 dp of « + Nouveau dossier »: the row of the 5th waypoint, under it, comes into view.
   *  The « Les Trois Têtes » row (651 to 708 on the render) is copied as a template, icon and texts replaced. The last
   *  5 dp of « Fort Barraux », under the bottom of the render, are its white card (x 12 to 348). */
  const listUp = () => render('09-bibliotheque-actuel.png', LIST_CUT) + cover(12, 716, 336, 5, '#fff') + render('09-bibliotheque-actuel.png', [[651, 708, 721]]) +
    cover(24, 730, 40, 38, '#fff') + `<div style="${at(28, 733.5, 'width:32px;height:32px;border-radius:50%;background:#E53935;display:flex;align-items:center;justify-content:center')}">${ic('flag', '#fff', 18)}</div>` +
    cover(70, 731, 190, 36, '#fff') + textAt(73, 731, 'Point de vue', 'font-size:16px;line-height:20px;letter-spacing:.5px;font-weight:400;color:#122027') +
    textAt(73, 752.9, '342 m · 21 oct.', 'font-size:12px;line-height:16px;letter-spacing:.4px;font-weight:400;color:#506169');
  S['09-bibliotheque-A'] = () => listUp() + K.fab('Nouveau', 'add', { right: 16, bottom: 20 });
  S['09-bibliotheque-A-menu'] = () => listUp() + sheet(`<div style="padding:0 16px 2px;font-size:16px;font-weight:500">Créer</div><div style="padding:0 16px 8px;font-size:13px;color:#506169">En haut de la bibliothèque</div>${sheetRow('add_location_alt', 'Waypoint', 'À votre position ou au centre de la carte')}${sheetRow('gesture', 'Trace dessinée', 'Tracée à la main sur la carte')}${sheetRow('directions', 'Itinéraire', 'Calculé sur les chemins, étape par étape')}${sheetRow('create_new_folder', 'Dossier', 'Pour ranger vos traces et waypoints')}`);
  S['09-bibliotheque-dossier'] = () => listUp() + menu(['Renommer', { l: 'Créer dans ce dossier…', hi: true }, 'Déplacer vers…', 'Exporter en GPX…', 'Partager', 'Supprimer'], 148, 172, 200);
  S['09-bibliotheque-B'] = () => listUp() + `<div style="${at(0, 0, `width:360px;height:64px;background:${PETROL};display:flex;align-items:center;padding:0 4px;box-sizing:border-box;color:#fff`)}"><div style="width:48px;height:48px;display:flex;align-items:center;justify-content:center">${ic('arrow_back', '#fff')}</div><div style="flex:1;min-width:0;padding-left:8px"><div style="font-size:21px;line-height:26px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Traces et waypoints</div><div style="font-size:13px;line-height:18px;color:#C9D6DC;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">3 traces · 1 itinéraire · 5 waypoints</div></div><div style="width:44px;height:48px;display:flex;align-items:center;justify-content:center;background:rgba(127,214,209,.22);border-radius:12px">${ic('add', '#fff')}</div><div style="width:44px;height:48px;display:flex;align-items:center;justify-content:center">${ic('search', '#fff')}</div><div style="width:44px;height:48px;display:flex;align-items:center;justify-content:center">${ic('upload_file', '#fff')}</div></div>`;
  S['09-bibliotheque-C'] = () => render('09-bibliotheque-actuel.png') + cover(14, 118, 200, 40, '#F2F5F6') + `<div style="${at(18, 120, `height:36px;display:flex;align-items:center;gap:8px;font-size:15.5px;font-weight:500;color:${PETROL}`)}">${ic('add', PETROL, 22)}Nouveau…</div>`;

  // 10. A waypoint made from the list
  S['10-waypoint-liste'] = () => listUp() + scrim() + `<div style="${at(20, 120, `width:320px;background:#fff;border-radius:28px;${K.SH3}padding:24px 24px 16px;box-sizing:border-box;color:#122027`)}"><div style="font-size:24px;line-height:32px;margin-bottom:18px">Nouveau waypoint</div><div style="display:flex;align-items:center;gap:12px;margin-bottom:12px">${flagBadge}${field('Nom', '<span style="background:#A9BAC1;color:#122027;padding:2px 0">Waypoint 6</span>', '212px')}</div>${posBox('45.457210, 5.972140', `<div style="display:flex;align-items:center;gap:8px;margin:2px 0 4px 36px"><div style="height:32px;padding:0 10px 0 8px;border-radius:10px;background:#D3EEEC;color:#0B5B57;display:flex;align-items:center;gap:6px;font-size:13.5px;font-weight:500">${ic('my_location', '#0B5B57', 18)}Votre position · ± 8 m${ic('swap_horiz', '#0B5B57', 18)}</div></div>`)}<div style="font-size:12.5px;line-height:17px;color:#506169;margin:8px 4px 0">Touchez la pastille pour prendre le centre de la carte.</div><div style="display:flex;align-items:center;gap:10px;height:44px;margin-top:4px;padding-left:12px;color:${PETROL};font-size:15px;font-weight:500">${ic('add_a_photo', PETROL, 22)}Ajouter une photo</div><div style="display:flex;align-items:center;gap:10px;height:40px;padding-left:12px;color:${PETROL};font-size:15px;font-weight:500">${ic('add', PETROL, 22)}Ajouter une description</div>${dialogBtns()}</div>`;

  // 11. Offline storage: the menu of a storage, the weight of the photos under the gauge
  S['11-stockage-menu'] = () => render('11-stockage-actuel.png', [[0, 156, 0], [156, 760, 180]]) + `<div style="${at(16, 154, 'display:flex;align-items:center;gap:8px;font-size:14px;letter-spacing:.25px;font-weight:400;color:#506169')}"><span style="width:10px;height:10px;border-radius:2px;background:#9A5B1E"></span>Photos des waypoints : 48.0 Mo · 96 photos</div>` + cover(25, 114, 5, 10, '#9A5B1E') + menu(['Exporter', 'Effacer les tuiles de plus de 30 j', { l: 'Effacer une zone…', hi: true }, 'Tout effacer'], 96, 281, 252);

  // 12. Erasing the tiles of an area
  const frame = (x, y, w, h) => `<div style="${at(0, 0, 'width:360px;height:760px;background:rgba(10,30,38,.28)')};clip-path:polygon(0 0,360px 0,360px 760px,0 760px,0 ${y}px,${x}px ${y}px,${x}px ${y + h}px,${x + w}px ${y + h}px,${x + w}px ${y}px,0 ${y}px)"></div><div style="${at(x, y, `width:${w}px;height:${h}px;border:2px solid #BA1A1A;box-sizing:border-box`)}"></div>${[[x, y], [x + w, y], [x, y + h], [x + w, y + h]].map(([cx, cy]) => `<div style="${at(cx - 6, cy - 6, 'width:12px;height:12px;border-radius:3px;background:#fff;border:2px solid #BA1A1A;box-sizing:border-box')}"></div>`).join('')}<div style="${at(x + w - 18, y + h - 18, `width:36px;height:36px;border-radius:18px;background:#BA1A1A;display:flex;align-items:center;justify-content:center;${K.SH2}`)}">${ic('open_in_full', '#fff', 20)}</div>`;
  const slider2 = () => {
    const dots = [];
    for (let z = 8; z <= 17; z++) dots.push(z);
    return `<div style="position:relative;height:40px;margin:0 16px"><div style="position:absolute;left:0;right:0;top:12px;height:16px;border-radius:8px;background:#E2ECEF"></div><div style="position:absolute;left:${(12 - 8) / 9 * 100}%;right:0;top:12px;height:16px;border-radius:8px;background:#BA1A1A"></div>${dots.map((z) => `<div style="position:absolute;left:calc(${(z - 8) / 9 * 100}% - 2px);top:18px;width:4px;height:4px;border-radius:2px;background:${z >= 12 ? '#fff' : '#506169'}"></div>`).join('')}<div style="position:absolute;left:calc(${(12 - 8) / 9 * 100}% - 2px);top:0;width:4px;height:40px;border-radius:2px;background:#410002"></div><div style="position:absolute;right:-2px;top:0;width:4px;height:40px;border-radius:2px;background:#410002"></div></div>`;
  };
  const purgeBody = (segmented) => `${segmented ? `<div style="display:flex;height:40px;margin:12px 16px 2px;border:1px solid #B7C6CC;border-radius:20px;overflow:hidden"><div style="flex:1;display:flex;align-items:center;justify-content:center;font-size:14px;font-weight:500;color:#122027">${ic('download', '#122027', 18)}&nbsp;Enregistrer</div><div style="flex:1;display:flex;align-items:center;justify-content:center;gap:4px;font-size:14px;font-weight:500;background:#FFDAD6;color:#410002;border-left:1px solid #B7C6CC">${ic('check', '#410002', 18)}Effacer</div></div>` : ''}<div style="display:flex;align-items:flex-start;padding:${segmented ? 8 : 14}px 16px 0"><div style="flex:1"><div style="font-size:32px;line-height:38px;font-weight:700;color:#122027">38.2 Mo</div><div style="font-size:15px;line-height:20px;color:#506169">2 340 tuiles à effacer</div></div><div style="display:flex;align-items:center;gap:6px;font-size:14px;color:#506169;padding-top:8px">${ic('phone_android', '#506169', 20)}5.0 Go libres</div></div><div style="display:flex;align-items:center;padding:10px 16px 4px;font-size:16px;color:#122027"><span style="flex:1">Zooms</span><b style="font-weight:700">12 à 17</b></div>${slider2()}<div style="height:1px;background:#D5DEE2;margin:8px 0 0"></div><div style="display:flex;align-items:center;gap:16px;padding:10px 16px">${ic('layers', '#122027', 24)}<div style="flex:1;min-width:0"><div style="font-size:16px;line-height:22px">Cartes</div><div style="font-size:13.5px;line-height:18px;color:#506169">IGN Cartes · aussi IGN Cartes + relief</div></div><span style="font-size:13.5px;color:#506169">1 sur 3</span>${ic('keyboard_arrow_down', '#506169', 24)}</div><div style="margin:4px 16px 0;height:48px;border-radius:14px;background:#BA1A1A;color:#fff;display:flex;align-items:center;justify-content:center;gap:10px;font-size:16px;font-weight:500">${ic('layers_clear', '#fff', 22)}Effacer la zone</div>`;
  const purgeSheet = (title, segmented) => `<div style="position:absolute;left:0;right:0;bottom:0;background:#fff;border-radius:28px 28px 0 0;overflow:hidden;${K.SH3}padding-bottom:16px"><div style="height:56px;background:${PETROL};color:#fff;display:flex;align-items:center;padding:0 4px 0 16px"><div style="flex:1;font-size:19px;font-weight:500">${title}</div><div style="width:48px;height:48px;display:flex;align-items:center;justify-content:center">${ic('help_outline', '#fff')}</div><div style="width:48px;height:48px;display:flex;align-items:center;justify-content:center">${ic('close', '#fff')}</div></div>${purgeBody(segmented)}</div>`;
  S['12-purge-A'] = () => K.mapBg() + frame(60, 60, 240, 300) + purgeSheet('Effacer une zone');
  S['12-purge-confirmation'] = () => K.mapBg() + frame(60, 60, 240, 300) + purgeSheet('Effacer une zone') + scrim() + `<div style="${at(24, 230, `width:312px;background:#fff;border-radius:28px;${K.SH3}padding:24px 24px 14px;box-sizing:border-box;color:#122027`)}"><div style="display:flex;justify-content:center;margin-bottom:12px">${ic('layers_clear', '#BA1A1A', 26)}</div><div style="font-size:22px;line-height:28px;text-align:center;margin-bottom:14px">Effacer cette zone ?</div><div style="font-size:14.5px;line-height:21px;color:#506169">2 340 tuiles (38.2 Mo) de « IGN Cartes » dans le cadre, zooms 12 à 17. Elles ne seront plus disponibles hors ligne.</div><div style="font-size:14.5px;line-height:21px;color:#506169;margin-top:8px">« IGN Cartes + relief », qui partage ces tuiles, les perd aussi.</div><div style="display:flex;justify-content:flex-end;gap:8px;margin-top:18px">${btnText('Annuler')}${btnText('Effacer', '#BA1A1A')}</div></div>`;
  S['12-purge-B'] = () => K.mapBg() + frame(60, 50, 240, 270) + purgeSheet('Zone hors ligne', true);

  // 13. Downloads: the menu of a finished area
  S['13-telechargements-menu'] = () => render('13-telechargements-actuel.png') + menu([{ i: 'delete', l: 'Retirer de la liste', s: 'Les tuiles restent sur le téléphone' }, { i: 'layers_clear', l: 'Effacer ses tuiles', s: 'Libère 41.3 Mo ; celles d\'une autre zone restent', hi: true }], 72, 506, 276);

  window.P41 = { S, pic };
})();
