/* P41 previews: the screens (each S[<file>] returns one 411.43 × 914.29 dp screen; index.html lays them out and
 * names them; img/<file>.png is the same screen in PNG). One story everywhere (rapport.md § Une seule histoire): the
 * phone of the captures, your position at the centre of Chamonix, the waypoint « Aiguille du Midi » and its photos. */
(function () {
  'use strict';
  const P = window.P41, S = P.S;
  const { ic, L, D, CW, CH, box, fill, tcss, tx } = P;

  /* ---------- places and figures shared by every screen ---------- */
  const KY = 1.50126e-5, KX = 2.15653e-5; // degrees per dp on the map of the captures (1:10,527)
  /** Screen position of a place on waypoint-sur-la-carte.jpg, the map slid by dy. */
  const at = (lat, lon, dy) => [P.WPT[0] + (lon - 6.8875) / KX, P.WPT[1] - (lat - 45.87861) / KY + (dy || 0)];
  const ME = [45.9237, 6.8694]; // your position: the centre of Chamonix (position-panneau.jpg)
  /** Distance and bearing from your position, written as the sheet of a waypoint writes them. */
  function fromMe(lat, lon) {
    const dn = (lat - ME[0]) * 111195, de = (lon - ME[1]) * 111195 * Math.cos(((lat + ME[0]) / 2) * Math.PI / 180);
    const deg = Math.round((Math.atan2(de, dn) * 180 / Math.PI + 360) % 360);
    const pt = ['N', 'NE', 'E', 'SE', 'S', 'SW', 'W', 'NW'][Math.round(deg / 45) % 8];
    return { dist: (Math.hypot(dn, de) / 1000).toFixed(2).replace('.', ',') + ' km', deg, cap: `cap ${deg}° ${pt}` };
  }
  const AIG = { name: 'Aiguille du Midi', lat: 45.87861, lon: 6.8875, alt: 3842, desc: 'Gare du telepherique' };
  const ABRI = { name: 'Abri Simond', lat: 45.87498, lon: 6.88467, alt: 3600 }; // imported, on the shelter of the map
  const SERACS = { name: 'Séracs', lat: 45.876, lon: 6.883, alt: 3460, deg: 200 }; // one photo
  const SHOT1 = { lat: 45.87942, lon: 6.88951 }; // photo 1 was taken there, on the ridge, 180 m from the station
  const sub = (w) => `${w.alt} m · ${w.lat.toFixed(5)}, ${w.lon.toFixed(5)}`;
  const PH = P.PHOTOS;
  /** The colour of what a preview adds and the app does not draw: a frame round what changes, a label on a sketch. */
  const MARK = '#F57C00';
  /** A label written on a preview, not part of the app: white on orange, centred on x, its top at y. */
  const markLabel = (x, y, text) => `<div style="position:absolute;left:${x}px;top:${y}px;transform:translateX(-50%);padding:6px 14px;border-radius:8px;background:${MARK};${tcss('labelLarge', '#FFFFFF')};white-space:nowrap;box-shadow:0 1px 3px rgba(0,0,0,.3)">${text}</div>`;

  /** The sheet of a waypoint (its distance and bearing from your position). */
  const wptFiche = (t, w, o) => { const m = fromMe(w.lat, w.lon); return P.fiche(t, Object.assign({ name: w.name, sub: sub(w), desc: w.desc || null, dist: m.dist, deg: m.deg, cap: m.cap }, o)); };
  /** How far the map slides up under a sheet whose top is T: the waypoint to the middle of the band between the
   *  boxes and the sheet, and at least 84 dp, so that the boxes of the capture (no status bar on it) leave the screen
   *  for those of the sheet's screen, 24 dp lower under the status bar. */
  const slide = (T, w) => Math.min(-84, Math.round((144.4 + T) / 2 - at(w.lat, w.lon)[1]));
  /** Aiguille du Midi on the map: its disc with the camera badge (Q5 A); its cones when it is tapped (sel: the photo
   *  shown, darker), photo 1 from the place where it was taken, joined by a dotted line (Q6 A), or from the
   *  waypoint (fromWpt, Q6 B); gone: 0, photo 1 deleted from the gallery and nothing kept by ToolMap (Q17 B), its
   *  cone goes. */
  function aig(o) {
    const q = o || {}, dy = q.dy || 0;
    const [wx, wy] = at(AIG.lat, AIG.lon, dy);
    if (!q.cones) return P.wpt(wx, wy, { badge: q.badge !== false });
    const one = q.gone !== 0, far = one && !q.fromWpt;
    const [sx, sy] = q.fromWpt ? [wx, wy] : at(SHOT1.lat, SHOT1.lon, dy);
    let h = (one ? P.cone(sx, sy, 240, { strong: q.sel === 0 }) : '') + P.cone(wx, wy, 344, { strong: q.sel === 1 });
    if (far) h += P.dotted(sx, sy, wx, wy);
    h += P.wpt(wx, wy, { badge: q.badge !== false });
    if (far) h += P.shotPlace(sx, sy);
    return h;
  }
  /** The other waypoints of the phone on this map: « Séracs » (one photo) and « Abri Simond » (imported). */
  function others(o) {
    const q = o || {}, dy = q.dy || 0;
    const [sx, sy] = at(SERACS.lat, SERACS.lon, dy), [ax, ay] = at(ABRI.lat, ABRI.lon, dy);
    return (q.cones ? P.cone(sx, sy, SERACS.deg) : '') + P.wpt(sx, sy, { badge: q.badge !== false }) + P.wpt(ax, ay);
  }

  /* ---------- 1. The sheet of a waypoint and its photos (Q1) ---------- */
  /** The strip of photos under the name (Q1 A): 72 dp thumbnails, 8 apart, the direction on each, « Ajouter » last;
   *  sel: the photo whose cone is darker on the map; o.photos: its photos (those of Aiguille du Midi by default);
   *  o.gone: the index of a photo deleted from the gallery when ToolMap keeps nothing of it (Q17 B); o.lost: every
   *  photo is in the gallery but no longer read by ToolMap (reinstalled, its backup restored without the photos). */
  const strip = (t, sel, o) => ({ h: 84, html: (y) => {
    const q = o || {};
    let h = '', x = 16;
    (q.photos || PH).forEach((p, i) => {
      h += q.lost
        ? box(x, y + 4, 72, 72, `border-radius:12px;background:${t.tile};display:flex;flex-direction:column;align-items:center;justify-content:center;text-align:center${i === sel ? `;box-shadow:0 0 0 2px ${t.sheet},0 0 0 4px ${t.primary}` : ''}`,
          ic('image', t.on2, 24) + `<div style="margin-top:4px;${tcss('labelMedium', t.on2)};white-space:normal;width:60px">Dans la galerie</div>`)
        : i === q.gone
        ? box(x, y + 4, 72, 72, `border-radius:12px;background:${t.tile};display:flex;flex-direction:column;align-items:center;justify-content:center`,
          ic('broken_image', t.on2, 24) + `<div style="margin-top:4px;${tcss('labelMedium', t.on2)}">Effacée</div>`)
        : `<div style="position:absolute;left:${x}px;top:${y + 4}px">${P.pic(p.art, 72, 72, 12, p.deg != null ? P.bearingChip(p.deg) : '', i === sel ? `box-shadow:0 0 0 2px ${t.sheet},0 0 0 4px ${t.primary}` : '')}</div>`;
      x += 80;
    });
    return h + box(x, y + 4, 72, 72, `border-radius:12px;background:${t.tile};display:flex;flex-direction:column;align-items:center;justify-content:center`,
      ic('add_a_photo', t.onTile, 24) + `<div style="margin-top:4px;${tcss('labelMedium', t.onTile)}">Ajouter</div>`);
  } });
  /** The sheet of Aiguille du Midi with its strip, on the map, its cones drawn (Q5 A, Q6 A); { html, top }. bar: false
   *  leaves out the status bar, for a caller that lays a scrim over the sheet (the bar stays above every scrim);
   *  photos: its photos, when a photo was added (Q20 B). */
  function ficheAParts(t, o) {
    const q = Object.assign({ sel: 0 }, o);
    const fi = wptFiche(t, AIG, { after: { head: [strip(t, q.sel, { gone: q.gone, lost: q.lost, photos: q.photos })] } });
    const dy = slide(fi.top, AIG);
    return { html: P.mapLayer({ sheet: true, dark: t.dark, bar: q.bar, dy, marks: others({ dy }) + aig({ dy, cones: true, sel: q.sel, fromWpt: q.fromWpt, gone: q.gone }) }) + fi.html, top: fi.top };
  }
  const ficheA = (t, o) => ficheAParts(t, o).html;
  const FL = P.FL, FD = P.FD;
  S['01-fiche-actuel'] = () => P.cap(FL) +
    // The menu ⋮ of the capture taken away: the map under it from the dark capture (same map, same scrim), the
    // corner of the sheet under it redrawn.
    P.patch(FD, 289, 366, CW - 289, 163, 289, 366) + P.patch(FD, 393, 511, CW - 393, 18, 393, 529) +
    fill(289, 529, CW - 289, 60, L.sheet, 'border-top-right-radius:18px');
  S['01-fiche-A'] = () => ficheA(L);
  S['01-fiche-A-sans-photo'] = () => {
    const link = { h: 36, html: (y) => `<div style="position:absolute;left:16px;top:${y + 4}px;height:28px;display:flex;align-items:center;gap:8px;white-space:nowrap">${ic('link', L.primary, 20)}<span style="${tcss('bodyMedium', L.primary)}">Fiche de l'abri</span><span style="${tcss('bodySmall', L.on2)}">refuges.info</span>${ic('open_in_new', L.on2, 16)}</div>` };
    const fi = wptFiche(L, ABRI, { tiles: [['notifications', 'Alerte de proximité'], ['edit', 'Modifier'], ['add_a_photo', 'Photo']], after: { head: [link] } });
    const dy = slide(fi.top, ABRI);
    return P.mapLayer({ sheet: true, dy, marks: others({ dy }) + aig({ dy }) }) + fi.html;
  };
  S['01-fiche-B'] = () => {
    const big = { h: 212, html: (y) => `<div style="position:absolute;left:16px;top:${y}px">${P.pic('arete', CW - 32, 200, 14,
      P.bearingChip(240, true) + `<div style="position:absolute;right:8px;top:8px;height:24px;padding:0 9px;border-radius:12px;background:rgba(0,0,0,.55);color:#fff;font-size:13px;font-weight:500;line-height:24px">1 / 3</div>` +
      `<div style="position:absolute;left:0;right:0;bottom:10px;display:flex;justify-content:center;gap:6px">${[1, 0, 0].map((on) => `<div style="width:7px;height:7px;border-radius:50%;background:${on ? '#fff' : 'rgba(255,255,255,.5)'}"></div>`).join('')}</div>`)}</div>` };
    const fi = wptFiche(L, AIG, { after: { handle: [big] } });
    const dy = slide(fi.top, AIG);
    return P.mapLayer({ sheet: true, dy, marks: others({ dy }) + aig({ dy, cones: true, sel: 0 }) }) + fi.html;
  };
  S['01-fiche-C'] = () => {
    const stack = `<div style="position:relative;width:30px;height:24px">${P.pic('vallee', 22, 17, 3, '', 'position:absolute;left:8px;top:0;border:1.5px solid #fff')}${P.pic('arete', 22, 17, 3, '', 'position:absolute;left:0;top:6px;border:1.5px solid #fff')}</div>`;
    const fi = wptFiche(L, AIG, { tiles: [['notifications', 'Alerte de proximité'], ['edit', 'Modifier'], ['', 'Photos · 3', { iconHtml: stack }]] });
    const dy = slide(fi.top, AIG);
    return P.mapLayer({ sheet: true, dy, marks: others({ dy }) + aig({ dy, cones: true, sel: 0 }) }) + fi.html;
  };
  S['01-fiche-sombre'] = () => ficheA(D);

  /* ---------- 2. Adding a photo (Q2, Q3) ---------- */
  const MOD = 'waypoint-modifier-dialogue.jpg';
  /** The block « Photos » of the dialog of a waypoint: its label, the thumbnails (56 dp) and « Ajouter ». */
  const photosBlock = (t) => `<div style="margin-top:12px;height:78px"><div style="${tcss('bodySmall', t.on2)}">Photos</div><div style="display:flex;gap:8px;margin-top:6px">${
    PH.map((p) => P.pic(p.art, 56, 56, 10, p.deg != null ? P.bearingChip(p.deg) : '')).join('')}${box(0, 0, 56, 56, `position:relative;border-radius:10px;background:${t.tile};display:flex;align-items:center;justify-content:center`, ic('add_a_photo', t.onTile, 24))}</div></div>`;
  /** « Modifier le waypoint » of Aiguille du Midi, as on the capture, with the block of its photos (Q2). */
  const modDialog = (o) => P.dialog(L, Object.assign({ title: 'Modifier le waypoint', split: true,
    body: P.nameRow(L, 'Aiguille du Midi', (o && o.nameOpts) || {}) + P.posBox(L, [['place', '45.878610, 6.887500', P.ddMenu(L)], ['terrain', '3842 m', ic('edit', L.on2, 24)]]) + photosBlock(L) +
      `<div style="margin-top:12px">${P.field(L, 'Description', 'Gare du telepherique')}</div>`,
    buttons: P.btn(L, 'Annuler') + `<div style="display:flex;gap:8px">${P.btn(L, 'Y aller', 'tonal', { w: 67.43 })}${P.btn(L, 'Enregistrer', 'filled', { w: 96.76 })}</div>` }, o));
  S['02-dialogue-actuel'] = () => P.cap(MOD);
  S['02-dialogue'] = () => P.cap(MOD) + modDialog();
  S['02-dialogue-clavier'] = () => {
    // The keyboard is out (Nom touched), over the map of 02-dialogue (waypoint-modifier-dialogue.jpg, under its scrim):
    // the map gets shorter and keeps its centre, as on nouveau-waypoint-clavier.jpg, whose box gives the position of its
    // dialog; it goes up by half of what it loses, (825.9 − 489.5) / 2 = 168.2 dp. Its boxes stay at the top (the same
    // texts: « 45.87861, 6.88750 »), its + and − go up with the bar of the app (336.4 dp). The boxes: pills of 32 dp,
    // corners of 12 dp; the buttons: discs of 22 dp, centred at x 377.14 (y 743.5 and 796.5 on the capture), taken with
    // the shadow under them and not the map around them. A road name runs along the rim of the + on the capture: the +
    // gets the rim and the shadow of the −, and only its inside from its own disc.
    const up = 825.9 - 489.5, PLUS_Y = 743.5, MINUS_Y = 796.5;
    const pill = (y, x1) => P.cap(MOD, 0, 0, `clip-path:inset(${y}px ${CW - x1}px ${CH - y - 32}px 12.19px round 12px)`);
    const minusDisc = (to) => P.cap(MOD, 0, to - MINUS_Y - up, `clip-path:circle(23.5px at 377.14px ${MINUS_Y + 1.5}px)`);
    const zoom = minusDisc(PLUS_Y) + P.cap(MOD, 0, -up, `clip-path:circle(21.6px at 377.14px ${PLUS_Y}px)`) + minusDisc(MINUS_Y);
    return P.cap(MOD, 0, -up / 2) + pill(12.19, 162.67) + pill(50.29, 214.48) + pill(88.38, 136.76) + zoom +
      P.patch(P.KB, 0, 489.5, CW, CH - 489.5, 0, 489.5) +
      modDialog({ y1: P.KB_TOP, nameOpts: { focus: true, caret: true } });
  };
  /** The sheet « Ajouter une photo » over the sheet of the waypoint. */
  const addSheet = (rows) => {
    const sh = P.sheet(L, { title: 'Ajouter une photo', sub: 'Aiguille du Midi · 3 photos', h: rows.length * 64, body: rows.join('') });
    return ficheA(L, { bar: false }) + P.scrim() + P.ficheBar(false) + sh.html;
  };
  const rowCam = P.sheetRow(L, 'photo_camera', 'Prendre une photo', 'Avec ToolMap : la direction de prise de vue est notée');
  const rowGal = P.sheetRow(L, 'photo_library', 'Choisir dans la galerie', "Jusqu'à 10 photos ; leur direction est souvent inconnue");
  // Q2 B, chosen on 2026-12-09: the camera of the phone, the direction given on return (02-direction).
  const rowPhone = P.sheetRow(L, 'photo_camera', 'Prendre une photo', 'Appareil photo du téléphone, puis la direction');
  S['02-ajout'] = () => addSheet([rowPhone, rowGal]);
  S['02-ajout-C'] = () => addSheet([rowCam, P.sheetRow(L, 'phone_android', 'Appareil photo du téléphone', 'Ses meilleures photos, sans la direction'), rowGal]);

  /** The camera of ToolMap (Q2 A): the view, the compass tape over it, the shutter. state: 'ok', 'calibrate', 'kept'. */
  function viewfinder(state) {
    const deg = 344, x0 = CW / 2, k = 3.6;
    let tape = '';
    for (let d = Math.ceil((deg - 60) / 5) * 5; d <= deg + 60; d += 5) {
      const x = x0 + (d - deg) * k;
      if (x < 4 || x > CW - 4) continue;
      const dd = (d + 360) % 360, card = dd % 45 === 0, mid = dd % 15 === 0;
      tape += box(x - 0.75, card ? 0 : mid ? 4 : 8, 1.5, card ? 14 : mid ? 10 : 6, `background:${card ? '#fff' : 'rgba(255,255,255,.7)'}`);
      if (card || mid) tape += `<div style="position:absolute;left:${x - 20}px;top:17px;width:40px;text-align:center;font-size:${card ? 13 : 11}px;line-height:16px;font-weight:${card ? 500 : 400};color:${card ? '#fff' : 'rgba(255,255,255,.75)'}">${card ? ['N', 'NE', 'E', 'SE', 'S', 'SW', 'W', 'NW'][dd / 45] : dd}</div>`;
    }
    const cal = state === 'calibrate';
    const chip = cal
      ? `<div style="display:flex;align-items:center;gap:6px;height:32px;padding:0 12px 0 8px;border-radius:16px;background:#F6C343;color:#3A2A00;${tcss('labelLarge', '#3A2A00')}">${ic('compass_calibration', '#3A2A00', 20)}Boussole à calibrer</div>`
      : `<div style="display:flex;align-items:center;gap:6px;height:32px;padding:0 12px 0 8px;border-radius:16px;background:rgba(0,0,0,.55);${tcss('labelLarge', '#fff')}">${ic('explore', '#FFD54F', 20)}${deg}° N${state === 'kept' ? ' · notée' : ''}</div>`;
    let h = fill(0, 0, CW, CH, '#000') + `<div style="position:absolute;left:0;top:112px">${P.pic('vallee', CW, 548, 0)}</div>` + P.ficheBar(false, true) +
      box(4, 28, 48, 48, 'display:flex;align-items:center;justify-content:center', ic('close', '#fff', 24)) +
      box(CW - 52, 28, 48, 48, 'display:flex;align-items:center;justify-content:center', ic('flash_auto', '#fff', 24)) +
      `<div style="position:absolute;left:0;width:${CW}px;top:36px;display:flex;justify-content:center">${chip}</div>`;
    if (state !== 'kept') {
      h += `<div style="position:absolute;left:0;top:80px;width:${CW}px;height:34px;${cal ? 'opacity:.35;' : ''}">${tape}</div>` + box(x0 - 1.5, 78, 3, 20, 'background:#FFD54F;border-radius:1.5px');
      // The hint: two lines, the bubble as wide as the longer one, 24 dp at least from each edge.
      if (cal) h += `<div style="position:absolute;left:24px;width:${CW - 48}px;top:126px;text-align:center"><span style="display:inline-block;padding:6px 12px;border-radius:12px;background:rgba(0,0,0,.55);${tcss('bodyMedium', '#fff')}">Faites des huit avec le téléphone\u00A0;<br>la photo sera notée «\u00A0direction imprécise\u00A0»</span></div>`;
      h += `<div style="position:absolute;left:0;width:${CW}px;top:684px;text-align:center;${tcss('bodySmall', 'rgba(255,255,255,.75)')}">Aiguille du Midi · 3 photos</div>` +
        `<div style="position:absolute;left:28px;top:748px">${P.pic(PH[2].art, 52, 52, 12, '', 'border:2px solid rgba(255,255,255,.8);box-sizing:border-box')}</div>` +
        box(x0 - 38, 736, 76, 76, 'border-radius:50%;border:4px solid #fff;box-sizing:border-box;display:flex;align-items:center;justify-content:center', '<div style="width:60px;height:60px;border-radius:50%;background:#fff"></div>');
    } else {
      h += `<div style="position:absolute;left:0;width:${CW}px;top:690px;text-align:center;${tcss('bodyMedium', 'rgba(255,255,255,.85)')}">Photo 4 de « Aiguille du Midi » · direction 344° N</div>` +
        // the buttons of the app (40 dp, 12 dp corners): outlined in white on the dark view, tonal
        `<div style="position:absolute;left:24px;right:24px;top:746px;display:flex;justify-content:space-between">${
          P.btn(L, 'Reprendre', 'outlined', { icon: 'replay', c: '#FFFFFF', border: '#FFFFFF' })}${P.btn(L, 'Garder', 'tonal', { icon: 'check' })}</div>`;
    }
    return h + fill(151.6, 900.6, 107.8, 3.8, 'rgba(255,255,255,.85)', 'border-radius:2px');
  }
  S['02-viseur'] = () => viewfinder('ok');
  S['02-viseur-calibrer'] = () => viewfinder('calibrate');
  S['02-viseur-garder'] = () => viewfinder('kept');

  /** + and − of the map of the captures (discs of 43.4 dp at x 377.14, y 743.62 and 795.9 on waypoint-sur-la-carte.jpg),
   *  moved so that the − ends 12.24 dp above a sheet whose top is T, 52.28 dp between them, as in the zone tool
   *  (measured on enregistrer-une-zone.jpg). A road name runs along the rim of the + on the captures: the + gets the
   *  rim and the shadow of the −, and only its inside from its own disc. */
  function zoomAbove(T) {
    const PLUS_Y = 743.62, MINUS_Y = 795.9, minus = T - 12.24 - 21.71, plus = minus - 52.28;
    const minusDisc = (to) => P.cap(P.SUR, 0, to - MINUS_Y, `clip-path:circle(23.5px at 377.14px ${MINUS_Y + 1.5}px)`);
    return minusDisc(plus) + P.cap(P.SUR, 0, plus - PLUS_Y, `clip-path:circle(21.6px at 377.14px ${PLUS_Y}px)`) + minusDisc(minus);
  }
  /** The band of a tool on the map (PanelBand, as on enregistrer-une-zone.jpg): 56 dp of petrol, corners of 18 dp, the
   *  title in 18 sp, ? and ✕ copied from the capture; over any map (zoneBand copies the map of its capture as well). */
  const toolBand = (title, top) => fill(0, top, CW, 56, L.primary, 'border-radius:18px 18px 0 0') + P.patch(ZN, 316, ZTOP + 12, 84, 34, 316, top + 12) +
    tx(16, top + 16, title, 'titleMedium', '#FFFFFF', 'font-size:18px;line-height:24px;letter-spacing:0');
  /**
   * Back from the camera of the phone (Q2 B, Q20 A): « Direction de la photo », a tool on the map like « Enregistrer une
   * zone » (its band, its main button, + and − above its sheet). The map is centred on the place of the shot: photo 4 of
   * Aiguille du Midi was taken at the centre of the map of the captures (SHOT4, under its centre ring, so the box of the
   * coordinates gives the place of the shot), towards the summit. Its cone follows the compass of the phone (the phone
   * aimed at what the photo shows) until « Garder la direction »; a finger turns it (then « Réglée à la main »); ✕ keeps
   * the photo without a direction.
   */
  const DIR_TOP = 600;
  const SHOT4 = { lat: 45.87754, lon: 6.88596, alt: 3760, deg: 45, pt: 'NE' }; // 168 m from the station
  const CENTRE = [205.71, 457.14]; // the centre ring of waypoint-sur-la-carte.jpg
  /**
   * The GPS box of the map captures gives the altitude of the place where they were taken, in the valley (« ↑ 984 m »);
   * on this screen one stands at the place of the shot: its altitude replaces it, the box one digit wider (Roboto
   * digits: 0.5625 em of 13 dp, plus the letter spacing of chipText), as the app sizes the box to its text.
   */
  const gpsAltitude = (alt) => box(86, 88.38, 137.19 + (String(alt).length - 3) * 7.41 - 86, 32, 'background:#FAFAFA;border-radius:0 12px 12px 0') +
    tx(89.4, 95.85, `${alt}\u00A0m`, 'chipText', '#4C5458');
  S['02-direction'] = () => {
    const T = DIR_TOP, y0 = T + 56;
    const [sx, sy] = CENTRE, [wx, wy] = at(AIG.lat, AIG.lon);
    // The ring is drawn by the app over the map, so over the place of the shot as well.
    let h = P.mapLayer({ marks: P.cone(sx, sy, SHOT4.deg, { strong: true }) + P.dotted(sx, sy, wx, wy) + P.wpt(wx, wy, { badge: true }) + P.shotPlace(sx, sy) + P.ring(sx, sy) }) +
      gpsAltitude(SHOT4.alt) + zoomAbove(T) + toolBand('Direction de la photo', T) + fill(0, y0, CW, CH - y0, '#FFFFFF');
    h += `<div style="position:absolute;left:16px;top:${y0 + 16}px">${P.pic('arete', 96, 72, 12)}</div>` +
      tx(128, y0 + 14, `${SHOT4.deg}° ${SHOT4.pt}`, 'headlineMedium', L.on) +
      `<div style="position:absolute;left:128px;top:${y0 + 54}px;display:flex;align-items:center;gap:6px;white-space:nowrap">${ic('explore', L.accent, 18)}<span style="${tcss('bodyMedium', L.on2)}">Suit la boussole du téléphone</span></div>` +
      `<div style="position:absolute;left:16px;width:${CW - 32}px;top:${y0 + 104}px;${tcss('bodyMedium', L.on2)};white-space:normal">Visez ce que montre la photo, comme pour la prendre, puis touchez «\u00A0Garder la direction\u00A0». Ou tournez le cône d'un doigt\u00A0; ✕\u00A0garde la photo sans direction.</div>` +
      zoneButton(L.primary, `<div style="${tcss('labelLarge', '#FFFFFF')}">Garder la direction</div>`);
    return h; // no gesture bar over the map screens
  };
  /** Q20 B: no screen after the photo; back on the sheet, photo 4 at the end of the strip (the strip scrolled to it is
   *  not needed: four photos and « Ajouter » fit), its border on, no direction on it and no cone on the map. */
  S['02-retour-B'] = () => ficheA(L, { sel: 3, photos: PH.concat([{ art: 'arete', deg: null }]) });

  /* ---------- 3. The viewer (Q4: the photo is in the gallery, album « ToolMap ») ---------- */
  /** o.menu: its ⋮ open; o.gone: the original deleted from the gallery, the copy kept by ToolMap shown (Q17 A, not
   *  kept); o.missing: what ToolMap shows instead of the photo when it keeps only the link (Q17 B): 'gone', deleted from
   *  the gallery (« Effacée »), or 'lost', still in the gallery but no longer read since ToolMap was reinstalled. */
  function viewer(o) {
    const q = o || {}, p = PH[0], G = '#B4C7CF';
    let h = fill(0, 0, CW, CH, '#000') + P.ficheBar(false, true) +
      box(4, 32, 48, 48, 'display:flex;align-items:center;justify-content:center', ic('arrow_back', '#fff', 24)) +
      tx(60, 32, 'Aiguille du Midi', 'titleLarge', '#fff') + tx(60, 60, 'Photo 1 sur 3', 'bodySmall', G) +
      box(CW - 52, 32, 48, 48, 'display:flex;align-items:center;justify-content:center', ic('more_vert', '#fff', 24)) +
      (q.missing ? missingPanel(q.missing, G) : `<div style="position:absolute;left:0;top:206px">${P.pic(p.art, CW, 308, 0)}</div>`) +
      `<div style="position:absolute;left:0;width:${CW}px;top:530px;display:flex;justify-content:center;gap:8px">${[1, 0, 0].map((on) => `<div style="width:8px;height:8px;border-radius:50%;background:${on ? '#fff' : 'rgba(255,255,255,.4)'}"></div>`).join('')}</div>`;
    const line = (y, icon, a, b, rot) => `<div style="position:absolute;left:20px;top:${y}px;display:flex;align-items:flex-start;gap:14px">${ic(icon, G, 20, rot ? `transform:rotate(${rot}deg);margin-top:2px` : 'margin-top:2px')}<div><div style="${tcss('bodyLarge', '#fff')}">${a}</div>${b ? `<div style="${tcss('bodySmall', G)}">${b}</div>` : ''}</div></div>`;
    h += line(578, 'schedule', '8 déc. à 10:42', 'Appareil photo du téléphone') + line(630, 'arrow_upward', 'Direction 240° SW', p.how, 240) + line(682, 'place', 'Prise à 180 m du waypoint', '45.87942, 6.88951') +
      (q.gone ? line(734, 'image', 'Copie de ToolMap', "L'original n'est plus dans la galerie · 2048 × 1536")
        : q.missing === 'gone' ? line(734, 'broken_image', 'Effacée de la galerie', SHOT_FILE)
          : q.missing === 'lost' ? line(734, 'photo_library', 'Dans la galerie', SHOT_FILE)
            : line(734, 'photo_library', 'Dans la galerie', 'Album ToolMap · 4000 × 3000 · 3,6 Mo')) +
      // No cone for a deleted photo (§ 4.3 of the spec): nothing to show on the map.
      (q.missing === 'gone' ? '' : `<div style="position:absolute;left:20px;right:20px;top:806px;height:48px;border-radius:12px;background:#D3EEEC;display:flex;align-items:center;justify-content:center;gap:8px;${tcss('labelLarge', '#0B5B57')}">${ic('map', '#0B5B57', 20)}Voir sur la carte</div>`) +
      fill(151.6, 900.6, 107.8, 3.8, 'rgba(255,255,255,.85)', 'border-radius:2px');
    // The line that changes when the original is gone, framed in orange in the preview (not in the app).
    if (q.gone || q.missing) h += box(10, 726, CW - 20, 56, `border:2px solid ${MARK};border-radius:10px`);
    if (q.missing) h += box(6, 202, CW - 12, 316, `border:2px solid ${MARK};border-radius:10px`);
    if (q.menu) h += P.menu(L, ['Partager cette photo', 'Ouvrir dans la galerie', 'Mettre en premier', 'Régler la direction', 'Retirer du waypoint'], { right: 407.33, top: 80 });
    return h;
  }
  /** The name of the original of photo 1 in the gallery (galleryName), shown when ToolMap no longer reads it. */
  const SHOT_FILE = 'ToolMap_20261208_104212.jpg';
  /** In place of the photo (y 206 to 514), on a dark panel: the icon of the state, what happened, and the gestures that
   *  mend it, as outlined buttons (Q17 B: ToolMap keeps only the link). */
  function missingPanel(kind, G) {
    const gone = kind === 'gone';
    const text = gone ? 'Photo effacée de la galerie' : 'Photo dans la galerie, que ToolMap ne lit plus depuis sa réinstallation';
    const sub = gone ? "Effacée à la main, ou retirée du téléphone par une application de sauvegarde en ligne" : '';
    const acts = gone ? ['Choisir de nouveau dans la galerie…', 'Retirer du waypoint'] : ['Ouvrir dans la galerie', 'Choisir de nouveau dans la galerie…'];
    const button = (y, label) => `<div style="position:absolute;left:50%;top:${y}px;transform:translateX(-50%);height:40px;padding:0 24px;border-radius:20px;border:1px solid rgba(255,255,255,.55);box-sizing:border-box;display:flex;align-items:center;white-space:nowrap;${tcss('labelLarge', '#FFFFFF')}">${label}</div>`;
    return fill(0, 206, CW, 308, '#1C1C1C') +
      box(CW / 2 - 24, 236, 48, 48, 'display:flex;align-items:center;justify-content:center', ic(gone ? 'broken_image' : 'image', G, 48)) +
      `<div style="position:absolute;left:40px;width:${CW - 80}px;top:296px;text-align:center;white-space:normal;${tcss('bodyLarge', '#FFFFFF')}">${text}</div>` +
      (sub ? `<div style="position:absolute;left:48px;width:${CW - 96}px;top:324px;text-align:center;white-space:normal;${tcss('bodySmall', G)}">${sub}</div>` : '') +
      button(384, acts[0]) + button(436, acts[1]);
  }
  S['03-visionneuse'] = () => viewer();
  S['03-visionneuse-menu'] = () => viewer({ menu: true });

  /* ---------- 4. Directions on the map (Q5, Q6) ---------- */
  /** Today: a waypoint is a disc, no badge, no cone (the same map as Q5 C, not kept). */
  S['04-carte-actuel'] = () => P.mapLayer({ marks: others({ badge: false }) + aig({ badge: false }) });
  S['04-cone-A'] = () => P.mapLayer({ marks: others() + aig() });
  S['04-cone-A-choisi'] = () => ficheA(L, { sel: 1 });
  S['04-cone-B'] = () => {
    const [sx, sy] = at(SHOT1.lat, SHOT1.lon), [wx, wy] = at(AIG.lat, AIG.lon);
    return P.mapLayer({ marks: others({ cones: true, badge: false }) + P.cone(sx, sy, 240) + P.cone(wx, wy, 344) + P.dotted(sx, sy, wx, wy) + P.wpt(wx, wy) + P.shotPlace(sx, sy) });
  };
  S['04-cone-C'] = () => P.mapLayer({ marks: others({ badge: false }) + aig({ badge: false }) });
  S['04-origine-A'] = () => ficheA(L, { sel: 0 });
  S['04-origine-B'] = () => ficheA(L, { sel: 0, fromWpt: true });
  /* Q18, the note of Q5 (« the cones appear at a certain zoom, 17 »): the map of the captures is at zoom 17 (1:10,527).
   * A: from zoom 17 every cone is drawn without a touch. B: from zoom 17, those of a waypoint when it is touched (at
   * rest, the map of 04-cone-A). Under zoom 17, in both, the badges only, and a touched waypoint opens its sheet without
   * cones. */
  S['04-cone-17-office'] = () => P.mapLayer({ marks: others({ cones: true }) + aig({ cones: true }) }) + markLabel(CW / 2, 776, "Zoom 17 : les cônes sont dessinés d'office");
  S['04-cone-17-toucher'] = () => {
    const fi = wptFiche(L, SERACS, { after: { head: [strip(L, 0, { photos: [{ art: 'seracs', deg: SERACS.deg }] })] } });
    const dy = slide(fi.top, SERACS);
    const [sx, sy] = at(SERACS.lat, SERACS.lon, dy), [ax, ay] = at(ABRI.lat, ABRI.lon, dy);
    return P.mapLayer({ sheet: true, dy, marks: aig({ dy }) + P.cone(sx, sy, SERACS.deg, { strong: true }) + P.wpt(sx, sy, { badge: true }) + P.wpt(ax, ay) }) + fi.html;
  };

  /* ---------- 5. Sharing a waypoint and its photos out of ToolMap (Q7, Q8) ---------- */
  /** The ⋮ of the sheet of a waypoint: upwards, flush with the right edge, its foot 51 dp under the top of the sheet
   *  (waypoint-fiche-menu.jpg: 112 dp wide, from 372 to 580 for four items). */
  const ficheMenu = (t, top, items) => P.menu(t, items, { right: 407.24, bottom: top + 51 });
  /** A sheet of choices over the sheet of Aiguille du Midi (its own scrim over the first, the status bar above both);
   *  rows of 64 dp. */
  const overFiche = (title, sub, rows) => {
    const sh = P.sheet(L, { title, sub, h: rows.length * 64, body: rows.join('') });
    return ficheA(L, { bar: false }) + P.scrim() + P.ficheBar(false) + sh.html;
  };
  S['05-partage-actuel'] = () => P.cap(FL);
  S['05-partage-A'] = () => overFiche('Partager « Aiguille du Midi »', 'Waypoint et 3 photos', [
    P.sheetRow(L, 'photo_library', 'Photos et position', 'Pour une messagerie : 3 photos, nom et coordonnées', { ic: L.on2 }),
    P.sheetRow(L, 'map', 'Fichier KMZ', 'Pour une application de cartes, photos comprises · 10,8 Mo', { ic: L.on2 }),
    P.sheetRow(L, 'route', 'Fichier GPX', "Sans les photos, comme aujourd'hui", { ic: L.on2 }),
    P.sheetRow(L, 'groups', 'Envoyer au groupe', 'Avec une photo réduite (10 Ko) ; dans un groupe seulement', { ic: L.on2 }),
  ]);
  S['05-partage-B'] = () => {
    const f = ficheAParts(L);
    return f.html + ficheMenu(L, f.top, ['Partager (GPX)', 'Partager les photos', 'Envoyer au groupe', 'Exporter', 'Masquer', 'Supprimer']);
  };
  /** Q7 C: one sending with everything, in the share sheet of Android (the apps of the phone, generic names). */
  S['05-partage-C'] = () => {
    const top = 440, bg = '#F4F3F7', on = '#1B1B1F', on2 = '#46464F', line = '#C6C5D0';
    let h = ficheA(L, { bar: false }) + P.scrim() + P.ficheBar(false) + box(0, top, CW, CH - top, `background:${bg};border-radius:28px 28px 0 0`) +
      box(CW / 2 - 16, top + 14, 32, 4, `border-radius:2px;background:${line}`);
    const py = top + 36;
    h += `<div style="position:absolute;left:0;width:${CW}px;top:${py}px;display:flex;justify-content:center;gap:6px">` +
      PH.map((p) => P.pic(p.art, 64, 64, 10)).join('') +
      `<div style="flex:none;width:64px;height:64px;border-radius:10px;background:#E3E2EC;display:flex;flex-direction:column;align-items:center;justify-content:center">${ic('description', on2, 26)}<div style="font-size:11px;line-height:14px;font-weight:500;color:${on2};margin-top:2px">GPX</div></div></div>` +
      `<div style="position:absolute;left:0;width:${CW}px;top:${py + 76}px;text-align:center;font-size:14px;line-height:20px;color:${on}">Aiguille du Midi · 3 photos et 1 fichier</div>` +
      `<div style="position:absolute;left:0;width:${CW}px;top:${py + 98}px;text-align:center;font-size:12px;line-height:16px;color:${on2}">Avec le texte : « Aiguille du Midi, 45.87861, 6.88750 »</div>` +
      `<div style="position:absolute;left:0;width:${CW}px;top:${py + 126}px;display:flex;justify-content:center"><div style="height:32px;padding:0 14px 0 10px;border-radius:8px;border:1px solid ${line};display:flex;align-items:center;gap:6px;font-size:14px;font-weight:500;color:${on}">${ic('content_copy', on, 18)}Copier</div></div>`;
    const apps = [['sms', 'Messages', '#2E7D32'], ['mail', 'E-mail', '#C62828'], ['folder', 'Fichiers', '#1565C0'], ['bluetooth', 'Bluetooth', '#1E88E5'],
      ['chat_bubble', 'Messagerie', '#00897B'], ['map', 'Cartes', '#6D4C41'], ['description', 'Notes', '#F9A825'], ['cloud_upload', 'Stockage en ligne', '#5E35B1']];
    const gy = py + 186, cw = (CW - 32) / 4;
    h += box(16, gy - 14, CW - 32, 1, `background:${line}`);
    apps.forEach(([icn, name, c], i) => {
      const x = 16 + (i % 4) * cw, y = gy + Math.floor(i / 4) * 94;
      h += `<div style="position:absolute;left:${x}px;top:${y}px;width:${cw}px;display:flex;flex-direction:column;align-items:center"><div style="width:52px;height:52px;border-radius:50%;background:${c};display:flex;align-items:center;justify-content:center">${ic(icn, '#fff', 26)}</div><div style="margin-top:8px;font-size:12px;line-height:16px;color:${on};text-align:center;width:88px">${name}</div></div>`;
    });
    return h + fill(151.6, 900.6, 107.8, 3.8, '#626463', 'border-radius:2px') + markLabel(CW / 2, top - 46, 'Schéma de la feuille de partage d\'Android');
  };
  /** « Exporter » of the sheet (Q8 C, and A when the waypoint has photos): which file. */
  S['05-exporter'] = () => overFiche('Exporter « Aiguille du Midi »', 'Le fichier est enregistré là où vous le choisissez', [
    P.sheetRow(L, 'map', 'Fichier KMZ', 'Avec les 3 photos · 10,8 Mo', { ic: L.on2 }),
    P.sheetRow(L, 'route', 'Fichier GPX', 'Sans les photos', { ic: L.on2 }),
  ]);

  /* ---------- 6. The group (Q9, Q10) ---------- */
  const GE = 'groupe-envoyer-un-waypoint.jpg';
  /** « Envoyer au groupe » as the app draws it (GroupShares.kt): Nom, the row of the duration and the mode, then the
   *  block of the photo (Q9). */
  const sendDialog = (photo) => P.dialog(L, { title: 'Envoyer au groupe',
    body: P.field(L, 'Nom', 'Aiguille du Midi') +
      `<div style="display:flex;align-items:center;height:52px;margin-top:8px">${ic('place', L.on2, 24)}<div style="margin-left:16px;flex:1"><div style="${tcss('bodyMedium', L.on2)}">Waypoint · 2 h · Silencieux</div><div style="${tcss('bodySmall', L.on2)}">Toucher pour changer</div></div>${ic('keyboard_arrow_right', L.on2, 24)}</div>` + (photo || ''),
    buttons: P.btn(L, 'Annuler') + P.btn(L, 'Envoyer') });
  /** The photo of the point: the switch, the photo with its size, « Autre photo… »; note: a line under it. */
  const sendPhoto = (how, size, note) => `<div style="display:flex;align-items:center;height:52px;margin-top:8px">${ic('image', L.on2, 24)}<div style="margin-left:16px;flex:1"><div style="${tcss('bodyMedium', L.on2)}">Joindre une photo</div><div style="${tcss('bodySmall', L.on2)}">${how}</div></div>${P.switchM3(L, true)}</div>
    <div style="display:flex;gap:12px;margin-top:4px">${P.pic('arete', 112, 84, 12, P.bearingChip(240))}<div style="padding-top:2px;white-space:nowrap"><div style="${tcss('bodyMedium', L.on)}">Photo 1 sur 3</div><div style="${tcss('bodySmall', L.on2)}">${size}</div><div style="margin:6px 0 0 -12px">${P.btn(L, 'Autre photo…')}</div></div></div>` +
    (note ? `<div style="margin-top:8px;${tcss('bodySmall', L.tertiary)};white-space:normal">${note}</div>` : '');
  S['06-groupe-actuel'] = () => P.cap(GE);
  S['06-groupe-A'] = () => P.cap(GE) + sendDialog(sendPhoto('Réduite, dans le point lui-même', '480 × 360 · 10 Ko'));
  S['06-groupe-B'] = () => P.cap(GE) + sendDialog(sendPhoto('En bonne qualité', '1280 × 960 · 115 Ko', 'Envoyée en 10 messages ; un membre qui n\'a pas mis ToolMap à jour ne la voit pas.'));

  const PG = 'partage-groupe-serveur-injoignable.jpg';
  const PIXEL = '#1E6FD9'; // the colour of the member « Pixel 8 »
  /** « Partage de position » of a group of two (this phone and « Pixel 8 »), from the capture of a group of one: the
   *  count of the bar, « En ligne », the member and « Dans le groupe » (GroupItems) redrawn as ShareScreen.kt lays them. */
  function sharePage() {
    const card = (y, hh) => box(12.19, y, CW - 24.38, hh, 'background:#FFFFFF;border-radius:14px');
    let h = P.patch(PG, 0, 0, CW, 400, 0, 0) + fill(0, 400, CW, CH - 400, L.bg) +
      fill(139.3, 62.5, 8.2, 16, L.primary) + tx(140.1, 62.3, '1', 'bodySmall', '#C9D6DC') +
      fill(265.5, 133, 27.5, 15, '#FFFFFF') + tx(266.1, 131.6, 'En ligne', 'bodySmall', L.on2) + fill(90, 150, 28, 15, '#FFFFFF') +
      P.patch(PG, 0, 400, 180, 32, 0, 400) + card(436, 64) +
      box(28.19, 448, 40, 40, `border-radius:50%;background:#E6EEFB;border:3.2px solid ${PIXEL};box-sizing:border-box;display:flex;align-items:center;justify-content:center;${tcss('labelLarge', PIXEL)};font-weight:700`, 'P8') +
      tx(82.19, 446, 'Pixel 8', 'bodyLarge', L.on) + tx(82.19, 470, 'En ligne · il y a 1 minute', 'bodySmall', L.on2) +
      box(318, 456, 24, 24, '', ic('wifi', L.accent, 24)) + box(358.5, 456, 24, 24, '', ic('map', L.on2, 24)) +
      P.patch(PG, 0, 481, CW, 72, 0, 505) +
      tx(16, 592, 'Dans le groupe', 'titleSmall', L.on) + tx(388, 594, '1', 'bodySmall', L.on2) + card(620, 64) +
      box(28.19, 640, 24, 24, '', ic('place', PIXEL, 24)) + tx(72.19, 632, 'Crevasse ouverte', 'bodyLarge', L.on) + tx(72.19, 656, 'Waypoint · Pixel 8 · encore 1 h 40', 'bodySmall', L.on2);
    return h;
  }
  /** The sheet of a point of the group (GroupItemSheet): its head, the photo (Q9 A), Voir, Garder, Retirer. */
  function itemSheet(photo) {
    const hh = 48 + 44 + (photo ? 186 : 0) + 52 + 64 + 52 + 30.6, top = CH - hh;
    let h = box(0, top, CW, hh, `background:${L.sheet};border-radius:18px 18px 0 0`) + box(189.71, top + 22.4, 32, 4, `border-radius:2px;background:${L.handle}`);
    let y = top + 48;
    h += box(16, y + 8, 24, 24, '', ic('place', PIXEL, 24)) + tx(60, y, 'Crevasse ouverte', 'titleMedium', L.on) + tx(60, y + 24, 'Waypoint · Pixel 8 · encore 1 h 40', 'bodySmall', L.on2);
    y += 44;
    if (photo) {
      h += `<div style="position:absolute;left:16px;top:${y + 6}px">${P.pic('crevasse', CW - 32, 170, 14, P.bearingChip(70, true))}</div>`;
      y += 186;
    }
    h += `<div style="position:absolute;left:0;top:${y}px;width:${CW}px">` + P.sheetRow(L, 'place', 'Voir sur la carte', null, { ic: L.on2 }) +
      P.sheetRow(L, 'add', 'Garder dans mes waypoints', photo ? 'Une copie à vous, avec sa photo, qui reste après le groupe' : 'Une copie à vous, qui reste après le groupe', { ic: L.on2 }) +
      P.sheetRow(L, 'delete', 'Retirer du groupe', null, { c: L.error }) + '</div>';
    return h + P.gestureBar(L);
  }
  S['06-groupe-recu-actuel'] = () => sharePage() + P.scrim() + itemSheet(false);
  S['06-groupe-recu'] = () => sharePage() + P.scrim() + itemSheet(true);

  /* ---------- 7. The original and the photo of the group (Q17 B, Q9 A): two real landscape photos (CC0) ---------- */
  S['07-qualite'] = () => {
    const t = L, w = (CW - 32 - 12) / 2;
    let h = fill(0, 0, CW, CH, t.bg) + P.statusBar(false) + tx(16, 36, "L'original et la photo du groupe", 'titleLarge', t.on) +
      `<div style="position:absolute;left:16px;width:${CW - 32}px;top:70px;${tcss('bodyMedium', t.on2)};white-space:normal">L'original reste dans la galerie (Q3 B) et ToolMap n'en garde que le lien (Q17 B) ; le groupe en reçoit 480 px (Q9 A). Dessous, le même détail agrandi.</div>`;
    const img = (x, y, ww, hh, css) => box(x, y, ww, hh, `border-radius:12px;background:#ccc ${css};image-rendering:auto`);
    const caption = (x, y, a, b) => tx(x, y, a, 'bodySmall', t.on) + tx(x, y + 16, b, 'bodySmall', t.on2);
    const block = (y, title, f, kept, group, gpos) => {
      const dh = w * 289 / 488;
      return tx(16, y, title, 'titleSmall', t.on) +
        img(16, y + 26, w, 124, `url(assets/${f}-vue.jpg) center/cover`) + img(16 + w + 12, y + 26, w, 124, `url(assets/${f}-groupe.webp) center/cover`) +
        caption(16, y + 156, "L'original, dans la galerie", kept) + caption(28 + w, y + 156, 'Envoyée au groupe', group) +
        img(16, y + 198, w, dh, `url(assets/${f}-detail.jpg) center/cover`) + img(16 + w + 12, y + 198, w, dh, `url(assets/${f}-groupe.webp) ${gpos}`) +
        tx(16, y + 202 + dh, 'Détail', 'bodySmall', t.on2) + tx(28 + w, y + 202 + dh, 'Le même détail', 'bodySmall', t.on2);
    };
    // The detail is the region (439, 818)–(1354, 1360) of the 3840 px lake, (2212, 1912)–(3127, 2454) of the tea garden:
    // 915 × 542 px of the original, cut from it and shown in a box of 488 × 289 proportions; the group photo is drawn
    // 3840/915 times the width of a box, moved to that region.
    const gw = w * 3840 / 915;
    h += block(140, 'Lac sous la neige', 'lac', '3840 × 2880 · 2,2 Mo', '480 × 360 · 10 Ko', `${(-439 / 3840 * gw).toFixed(1)}px ${(-818 / 3840 * gw).toFixed(1)}px/${gw.toFixed(1)}px auto no-repeat`);
    h += block(495, 'Plantation de thé', 'plantation', '3840 × 2560 · 1,4 Mo', '480 × 320 · 11 Ko · qualité 40', `${(-2212 / 3840 * gw).toFixed(1)}px ${(-1912 / 3840 * gw).toFixed(1)}px/${gw.toFixed(1)}px auto no-repeat`);
    h += `<div style="position:absolute;left:16px;top:846px;width:${CW - 32}px;${tcss('bodySmall', t.on2)};white-space:normal">Photos sous CC0 : paquets Ubuntu budgie-wallpapers 24.04 et budgie-backgrounds 3.0</div>`;
    return h + P.gestureBar(t);
  };

  /* ---------- 8. The backup (Q11) ---------- */
  const BK = 'sauvegarde-carte-cochee.jpg';
  /**
   * « Sauvegarde et restauration » ▸ Sauvegarder, from its capture, with the values of the common set (rapport.md):
   * the heading card redrawn (BackupScreen.kt WeightGauge), the offline maps in their order of weight. o.photos: 'row'
   * (Q11 A: a row « Photos », three parts in the gauge), 'in' (Q11 B: in « Traces et waypoints »), none: today;
   * o.orig: the row holds the 4 originals read from the gallery, 4 × 3,6 Mo (Q17 B, chosen), not copies of ToolMap
   * (Q17 A, not kept: 2,0 Mo; 08-sauvegarde-B keeps them, drawn before the choice).
   */
  function backup(o) {
    const q = o || {}, t = L, pc = t.tertiary; // the colour of the photos, here and in Stockage hors ligne
    // the sum, as WeightGauge: 149 Ko + 7,23 Mo (+ 1,98 Mo of copies, or + 14,4 Mo of originals)
    const total = q.orig ? '21,8 Mo' : { row: '9,4 Mo', in: '9,4 Mo' }[q.photos] || '7,4 Mo';
    const phW = q.orig ? '14,4 Mo' : '2,0 Mo';
    const parts = q.photos === 'row' ? [['Données 149 Ko', t.primary, 149], ['Photos ' + phW, pc, q.orig ? 14400 : 2000], ['Cartes hors ligne 7,2 Mo', t.accent, 7230]]
      : q.photos === 'in' ? [['Données 2,1 Mo', t.primary, 2149], ['Cartes hors ligne 7,2 Mo', t.accent, 7230]]
        : [['Données 149 Ko', t.primary, 149], ['Cartes hors ligne 7,2 Mo', t.accent, 7230]];
    const legendH = parts.length > 2 ? 36 : 16, cardB = 258.48 + legendH - 16 + 12, grow = cardB - 270.48;
    const gw = 347.43, sum = parts.reduce((s, p) => s + p[2], 0);
    let gx = 0, gauge = '';
    parts.forEach((p, i) => { const pw = i === parts.length - 1 ? gw - gx : Math.max(4, gw * p[2] / sum); gauge += box(gx, 0, pw, 10, `background:${p[1]}`); gx += pw; });
    let h = P.patch(BK, 0, 0, CW, 164.48, 0, 0) + fill(0, 164.48, CW, CH - 164.48, t.bg) +
      box(16, 164.48, 379.43, cardB - 164.48, 'background:#FFFFFF;border-radius:14px') +
      `<div style="position:absolute;left:32px;top:178.48px;display:flex;align-items:baseline;gap:8px;white-space:nowrap"><span style="${tcss('headlineMedium', t.on)};font-weight:500">${total}</span><span style="${tcss('bodyMedium', t.on2)}">fichier .zip</span></div>` +
      box(32, 224.48, gw, 10, `border-radius:5px;overflow:hidden;background:${t.tile}`, gauge) +
      `<div style="position:absolute;left:32px;top:242.48px;width:${gw}px;display:flex;flex-wrap:wrap;column-gap:14px;row-gap:4px">${parts.map((p) => `<div style="display:flex;align-items:center;gap:6px;height:16px"><div style="width:10px;height:10px;border-radius:3px;background:${p[1]}"></div><span style="${tcss('bodySmall', t.on2)}">${p[0]}</span></div>`).join('')}</div>`;
    // « Données et réglages » and its card: the first row, then « Photos » (A), then the other rows, moved down.
    let y = 270.48 + grow;
    h += P.patch(BK, 0, 270.76, CW, 36.19, 0, y); y += 36.19;
    const cardTop = y;
    if (q.photos === 'in') {
      // « Traces et waypoints » with its photos: 2,1 Mo, « dont 4 photos (2,0 Mo) » under its name, 56 dp.
      h += box(16, y, 379.43, 56, 'background:#FFFFFF;border-radius:14px 14px 0 0') + P.patch(BK, 16, 316, 40, 30, 16, y + 13) +
        tx(72, y + 8, 'Traces et waypoints', 'bodyLarge', t.on) + tx(72, y + 32, 'dont 4 photos (2,0 Mo)', 'bodySmall', t.on2) +
        `<div style="position:absolute;right:${CW - 343.43}px;top:${y + 18}px;${tcss('bodyMedium', t.on2)}">2,1 Mo</div>` + P.patch(BK, 343.43, 316, 48, 30, 343.43, y + 13);
      y += 56;
      h += P.patch(BK, 16, 355.38, 379.43, 561.05 - 355.38, 16, y); y += 561.05 - 355.38;
    } else {
      h += P.patch(BK, 16, 306.95, 379.43, 355.38 - 306.95, 16, y, 'border-radius:14px 14px 0 0'); y += 355.38 - 306.95;
      if (q.photos === 'row') {
        h += fill(72, y, 322.67, 1.14, t.outlineVar) + fill(16, y + 1.14, 379.43, 56, '#FFFFFF') +
          box(32, y + 17.14, 24, 24, '', ic('photo_library', t.on2, 24)) + tx(72, y + 9.14, 'Photos', 'bodyLarge', t.on) + tx(72, y + 33.14, '4 photos des waypoints', 'bodySmall', t.on2) +
          `<div style="position:absolute;right:${CW - 343.43}px;top:${y + 19.14}px;${tcss('bodyMedium', t.on2)}">${phW}</div>` + P.patch(BK, 343.43, 316, 48, 30, 343.43, y + 14.14);
        y += 57.14;
      }
      h += P.patch(BK, 16, 355.38, 379.43, 561.05 - 355.38, 16, y); y += 561.05 - 355.38;
    }
    // « Cartes hors ligne » in the order of their weight: OpenStreetMap, Terrarium, SnowBase, IGN Photographies aériennes.
    // The card as on the capture (its rows, their lines, the rounded foot of the last one); in each row, the thumbnail,
    // the name and the bar of the map that comes there (x 24 to 292, 8 dp inside the lines and the foot).
    const dy = y - 561.05;
    h += P.patch(BK, 0, 561.05, CW, 36.19, 0, y) + P.patch(BK, 16, 597.24, 379.43, 821.24 - 597.24, 16, y + 36.19, 'border-radius:14px 14px 0 0');
    const rowAt = (src, k) => P.patch(BK, 24, src + 8, 268, 42, 24, 653 + dy + k * 57.14 + 8);
    h += rowAt(767.29, 0) + rowAt(653, 1) + rowAt(710.14, 2);
    // Each bar is the weight of its map against the heaviest, 3 % at least (BackupScreen.kt: share = bytes / heaviest,
    // MAP_BAR_MIN): Terrarium, 296 Ko against 7,2 Mo, fills 4,1 % of the 120 dp, 1,3 dp more than the 3 % of the capture;
    // SnowBase and IGN stay at 3 %. The fill of the capture ends at 209 px of the capture (79,6 dp: 3 %); it is
    // lengthened to barEnd with its own full columns, 204 to 209 px, copied from 79 dp (a whole dp: the renderer puts
    // the box there, its picture with it) and cut at barEnd (161,8 px) by a clip, on the 9 rows of the PNG that the bar
    // of the capture covers, 31 to 35,5 dp under the top of the patch of the row (a box of 5 dp, the renderer keeps
    // whole dp; the clip takes its last half dp, one row of the PNG). The band reads the same rows of the
    // capture as that patch (the renderer puts the patch on a whole dp, its picture keeping the patch's offset): the
    // edge rows of the lengthened part are those of the capture's fill.
    const pTop = Math.round(653 + dy + 8), srcTop = 767.29 + 8, barEnd = 76 + 120 * Math.max(0.03, 296 / 7230);
    const bandTop = pTop + 31;
    h += P.patch(BK, 204 / 2.625, srcTop + bandTop - pTop, 2, 5, 79, bandTop, `clip-path:inset(0 ${(81 - barEnd).toFixed(3)}px 0.5px 0)`);
    const val = (yy, v) => fill(296, yy + 615 - 597.24 - 2, 48, 20, '#FFFFFF') + `<div style="position:absolute;right:${CW - 343.43}px;top:${yy + 615 - 597.24}px;${tcss('bodyMedium', t.on2)}">${v}</div>`;
    const r0 = 597.24 + dy;
    h += val(r0, '7,2 Mo') + val(r0 + 57.14, '296 Ko') + val(r0 + 2 * 57.14, '192 Ko') + val(r0 + 3 * 57.14, '156 Ko');
    // The foot stays: « Sans les cartes hors ligne : » and its weight, « Créer une sauvegarde… ».
    h += P.patch(BK, 0, 821.24, CW, CH - 821.24, 0, 821.24) + fill(16, 856.5, 60, 18, '#FFFFFF') +
      tx(16.6, 855.5, q.orig ? '14,5 Mo' : q.photos ? '2,1 Mo' : '149 Ko', 'bodySmall', t.on2);
    return h;
  }
  S['08-sauvegarde-actuel'] = () => backup();
  S['08-sauvegarde-A'] = () => backup({ photos: 'row', orig: true });
  S['08-sauvegarde-B'] = () => backup({ photos: 'in' });

  /* ---------- 9. Creating from the library (Q13) ---------- */
  const BL = 'bibliotheque-ligne-menu.jpg', BLD = 'bibliotheque-dossier-menu.jpg', BS = 'bibliotheque-sombre.jpg';
  const ROW0 = 244.38, ROW = 150 / 2.625; // top of the first row under the folder on the captures; a row: 150 px of them
  const TOP_NOW = 184.38, TOP_A = 136.38, FOOT = 890.3; // top of the list with and without « + Nouveau dossier », its foot
  /** The list of the captures without the menu of a row: rows 6 and 7 from the capture of the menu of the folder, the
   *  eye and the ⋮ of rows 0 to 5 from row 8 (both captures have the same scroll). */
  /** The list of the light captures without the menu of bibliotheque-ligne-menu.jpg: assets/bibliotheque-sans-menu.jpg,
   *  made at the capture's own resolution (rapport.md § 12, point 10), where a row copied from another row keeps its
   *  line on the very same pixels: right of x 250, row 8; x 200 to 250, white and the row's own line; rows 6 and 7 from
   *  bibliotheque-dossier-menu.jpg. */
  const BLC = '../p41-waypoints/assets/bibliotheque-sans-menu.jpg';
  const libClean = (dark) => P.cap(dark ? BS : BLC);
  /** The rows after the last one of the captures (« ACTIVE LOG #3 », cut by the foot), as the list writes them
   *  (fixtures/gpx/cerknicko-jezero.gpx in the folder, then the waypoints of the root). */
  const T3 = { name: 'ACTIVE LOG #3', sub: '873 m · ↑ 5 m · 5 août 2010', track: '#1E88E5' };
  const T2 = { name: 'ACTIVE LOG #2', sub: '1,91 km · ↑ 29 m · 5 août 2010', track: '#E53935' };
  const W001 = { name: '001', sub: '5 août 2010', wpt: '#1565C0' };
  const WAIG = { name: 'Aiguille du Midi', sub: '3842 m · 8 déc.', wpt: P.RED, root: true, photo: true };
  const WSER = { name: 'Séracs', sub: '3460 m · 8 déc.', wpt: P.RED, root: true, photo: true };
  const WABRI = { name: 'Abri Simond', sub: '3600 m · 8 déc.', wpt: P.RED, root: true };
  const WNEW = { name: 'Waypoint 1', sub: '1035 m · 8 déc.', wpt: P.RED, root: true };
  /** The waypoints of the root, newest first as the list orders them (createdAt DESC): « Séracs » on the way down,
   *  « Aiguille du Midi » (the capture), « Abri Simond » imported before the walk. */
  const ROOT = [WSER, WAIG, WABRI];
  /** The counts under the title, redrawn on the capture (« 8 waypoints » there): the 7 of the folder and the root. */
  const libCount = (t, n) => fill(55, 59.5, 245, 18, t.dark ? '#133442' : '#163A4A') +
    tx(56.6, 61.9, `7 traces · aucun itinéraire · ${n} waypoints`, 'bodySmall', t.dark ? '#B4C7CF' : '#C9D6DC');
  /** A row of the list as TracksScreen.kt lays it: a line on top, the mark in its 40 dp box (the line of a track in its
   *  colour, 26 dp, a pale halo at night; the disc of a waypoint, 32 dp), the name over its figures, the eye, the ⋮; a
   *  root item 20 dp to the left of an item of the folder. hl: the row just created. dy: where the list lies on the
   *  screen (whole dp); the line, 1 dp, is put on a whole dp of the screen, where the capture's line of 3 px has its
   *  middle: the renderer of the PNG puts every edge on a whole dp, and a line of 1.14 dp became 1 or 2 dp by its
   *  place. first: the row that follows the captured ones, whose fill starts 1 dp higher to cover the capture's own
   *  line under it (a single line at the junction).
   *  The row moves as one block: every part is laid from the top of its line (RG, dp), at the place it has under the
   *  line of a row of the captures (rapport.md § 14), rounded to the nearest half dp; a half dp is one pixel of the PNG,
   *  given by translateY, which the renderer does not round. */
  const RG = { disc: 13.5, badge: 12, track: 16.5, title: 9.5, subWpt: 33, subTrack: 33.5, eye: 17.5, more: 17.5 };
  /** The parts laid at a whole number of dp plus a half: one pixel lower in the PNG. */
  const halfDp = (html) => `<div style="position:absolute;left:0;top:0;transform:translateY(.5px)">${html}</div>`;
  /** html at a top of v dp in the row (a whole dp, or a whole dp and a half). */
  const rowAt = (v, mk) => v % 1 ? halfDp(mk(Math.floor(v))) : mk(v);
  const lineTop = (y, dy) => Math.round(y - 0.4 + 1.14 / 2 - 0.5 + dy) - dy;
  function libRow(t, y, r, last, dy, first) {
    const x = r.root ? -20 : 0, card = t.dark ? D.sheet : '#FFFFFF', line = t.dark ? '#2D4047' : '#D9DDE0';
    const ly = lineTop(y, dy), top = first ? -1 : 0, bottom = last ? y + ROW - ly : lineTop(y + ROW, dy) - ly;
    let h = fill(12.19, top, 387.05, bottom - top, r.hl ? t.secC : card, last ? 'border-radius:0 0 14px 14px' : '') + fill(12.19, 0, 387.05, 1, line);
    if (r.track) {
      if (t.dark) h += rowAt(RG.track - 1.5, (v) => box(50.1 + x, v, 29, 29, '', ic('polyline', 'rgba(255,255,255,.55)', 29)));
      h += rowAt(RG.track, (v) => box(51.6 + x, v, 26, 26, '', ic('polyline', r.track, 26)));
    } else {
      h += rowAt(RG.disc, (v) => P.wptBadge(48.76 + x, v, 32, r.wpt));
      if (r.photo) h += rowAt(RG.badge, (v) => P.badge(48.76 + x + 32 - 14.5, v + 17));
    }
    const on = r.hl ? t.onSecC : t.on, on2 = r.hl ? t.onSecC : t.on2;
    h += rowAt(RG.title, (v) => tx(94.6 + x, v, r.name, 'bodyLarge', on)) +
      rowAt(r.track ? RG.subTrack : RG.subWpt, (v) => tx(94.6 + x, v, r.sub, 'bodySmall', on2)) +
      rowAt(RG.eye, (v) => box(316.14, v, 24, 24, '', ic('visibility', t.primary, 24))) +
      rowAt(RG.more, (v) => box(363.52, v, 24, 24, '', ic('more_vert', t.on2, 24)));
    return `<div style="position:absolute;left:0;top:${ly}px;width:${CW}px;height:0">${h}</div>`;
  }
  /** Where the row of index k (0: first row under the folder) of the list lies on the screen. */
  const rowY = (k, dy) => ROW0 + k * ROW + dy;
  /**
   * « Traces et waypoints » from its capture: the bar and the chips (with « + Nouveau dossier » when o.top is TOP_NOW),
   * the list between o.top and o.foot moved up by o.scroll, the rows after the captured ones redrawn (o.more). o.end:
   * scrolled to the end of the list, 88 dp of margin under its last row (16 + the button + 16), o.endPad while a
   * message pushes the button up. Returns { html, dy }.
   */
  function library(t, o) {
    const q = Object.assign({ top: TOP_A, foot: FOOT, scroll: 0, more: [T3, T2, W001].concat(ROOT) }, o);
    const f = t.dark ? BS : BL, n = 11 + q.more.length;
    let dy = q.top - TOP_NOW - q.scroll;
    if (q.end) dy = q.foot - (ROW0 + n * ROW + (q.endPad || 88));
    // the list and its clip on whole dp, where the renderer puts them anyway, so that the lines of the rows are placed
    // against the capture as it is drawn
    dy = Math.round(dy);
    const clipTop = Math.round(q.top);
    const inner = libClean(t.dark) + q.more.map((r, i) => libRow(t, ROW0 + (11 + i) * ROW, r, i === q.more.length - 1, dy, i === 0)).join('');
    const html = P.patch(f, 0, 0, CW, q.top, 0, 0) + libCount(t, 7 + q.more.filter((r) => r.root).length) + fill(0, q.top, CW, CH - q.top, t.bg) +
      `<div style="position:absolute;left:0;top:${clipTop}px;width:${CW}px;height:${q.foot - clipTop}px;overflow:hidden"><div style="position:absolute;left:0;top:${dy - clipTop}px;width:${CW}px;height:${ROW0 + (n + 2) * ROW}px">${inner}</div></div>` +
      (q.foot === FOOT ? P.gestureBar(t) : '');
    return { html, dy };
  }
  const lib = (t, o) => library(t, o).html;
  const NEW = (t, o) => P.fab(t, 'Nouveau', 'add', o);
  const PLUS = (t, o) => P.fab(t, '', 'add', Object.assign({ small: true }, o));
  /** The sheet « Créer » (Q13 A), its rows as those of « Partager dans le groupe » (icons in petrol). */
  const createSheet = (title) => P.sheet(L, { title, h: 4 * 64, body: [
    P.sheetRow(L, 'place', 'Nouveau waypoint', 'À votre position ou au centre de la carte'),
    P.sheetRow(L, 'polyline', 'Nouveau tracé', 'Dessiné sur la carte'),
    P.sheetRow(L, 'directions', 'Nouvel itinéraire', 'Calculé sur les chemins, étape par étape'),
    P.sheetRow(L, 'create_new_folder', 'Nouveau dossier', 'Pour ranger traces et waypoints'),
  ].join('') }).html;
  S['09-bibliotheque-actuel'] = () => lib(L, { top: TOP_NOW });
  S['09-bibliotheque-A'] = () => lib(L) + NEW(L);
  S['09-bibliotheque-A-replie'] = () => lib(L, { scroll: 2 * ROW }) + PLUS(L);
  S['09-bibliotheque-A-fin'] = () => lib(L, { end: true }) + PLUS(L);
  S['09-bibliotheque-A-creer'] = () => lib(L) + NEW(L) + P.scrim() + P.statusBar(true) + createSheet('Créer');
  S['09-bibliotheque-dossier-actuel'] = () => P.cap(BLD) + libCount(L, 10);
  S['09-bibliotheque-dossier'] = () => lib(L) + NEW(L) + P.menu(L, ['Renommer', 'Créer dans ce dossier…', 'Déplacer vers…', 'Exporter en GPX…', 'Exporter en KMZ…', 'Partager', 'Supprimer'], { right: 397.6, top: 240.4 - 48 });
  S['09-bibliotheque-dossier-creer'] = () => lib(L) + NEW(L) + P.scrim() + P.statusBar(true) + createSheet('Créer dans « cerknicko-jezero »');
  S['09-bibliotheque-ligne-actuel'] = () => P.cap(BL) + libCount(L, 10);
  S['09-bibliotheque-ligne'] = () => {
    const l = library(L, { end: true });
    const y = rowY(15, l.dy); // « Aiguille du Midi », near the end: no room below, its menu opens above its ⋮ (DropdownMenu)
    return l.html + PLUS(L) + P.menu(L, ['Modifier…', 'Afficher sur la carte', 'Renommer', 'Déplacer vers…', 'Exporter en GPX…', 'Exporter en KMZ…', 'Partager', 'Supprimer'], { right: 397.6, bottom: y + 4.57 });
  };
  /** Q13 B: « + » in the bar of the screen, before the search; the counts no longer fit. */
  S['09-bibliotheque-B'] = () => lib(L, { top: TOP_A }) + fill(50, 30, 263, 56, L.primary) +
    tx(56.6, 33.93, 'Traces et waypoints', 'titleLarge', '#FFFFFF') +
    `<div style="position:absolute;left:56.6px;top:61.9px;width:201px;${tcss('bodySmall', '#C9D6DC')};white-space:nowrap;overflow:hidden;text-overflow:ellipsis">7 traces · aucun itinéraire · 10 waypoints</div>` +
    box(275.6, 44, 24, 24, '', ic('add', '#FFFFFF', 24));
  /** Q13 C: « + Nouveau dossier » becomes « + Nouveau… », in the same place. */
  S['09-bibliotheque-C'] = () => lib(L, { top: TOP_NOW }) + fill(42, 140, 120, 36, L.bg) + tx(44, 149.7, 'Nouveau…', 'labelLarge', L.primary);
  /** The empty library (EmptyLibrary): its mark, its texts, « Importer un fichier… », and the button. */
  S['09-bibliotheque-vide'] = () => {
    const t = L;
    return P.patch(BL, 0, 0, CW, 88, 0, 0) + fill(50, 30, 263, 56, L.primary) + tx(56.6, 41.26, 'Traces et waypoints', 'titleLarge', '#FFFFFF') +
      fill(0, 88, CW, CH - 88, t.bg) +
      `<div style="position:absolute;left:32px;top:136px;width:${CW - 64}px;display:flex;flex-direction:column;align-items:center;text-align:center">
        <div style="width:64px;height:64px;border-radius:50%;background:${t.tile};display:flex;align-items:center;justify-content:center">${ic('route', t.onTile, 32)}</div>
        <div style="margin-top:16px;${tcss('titleMedium', t.on)}">Vos traces et waypoints s'afficheront ici</div>
        <div style="margin-top:8px;${tcss('bodyMedium', t.on2)}">Importez un fichier GPX, KML, KMZ ou GeoJSON, ou ouvrez-le avec ToolMap depuis une autre application. Vous pouvez aussi dessiner une trace sur la carte.</div>
        <div style="margin-top:24px">${P.btn(t, 'Importer un fichier…', 'filled', { icon: 'upload_file' })}</div>
        <div style="margin-top:4px">${P.btn(t, 'Dessiner un itinéraire sur la carte')}</div></div>` + NEW(t) + P.gestureBar(t);
  };
  S['09-bibliotheque-sombre-actuel'] = () => P.cap(BS) + libCount(D, 10);
  S['09-bibliotheque-sombre'] = () => lib(D) + NEW(D);

  /* ---------- 10. A waypoint created from the list (Q14) ---------- */
  /** The chip under the coordinates: where the position comes from; swap: it can be touched to take the other one. */
  const posChip = (icon, text, swap) => ({ h: 44, html: `<div style="height:44px;display:flex;align-items:center;padding-left:26px"><div style="height:32px;padding:0 ${swap ? 8 : 12}px 0 8px;border-radius:12px;background:${L.secC};display:flex;align-items:center;gap:6px;${tcss('labelLarge', L.onSecC)};white-space:nowrap">${ic(icon, L.onSecC, 18)}${text}${swap ? ic('swap_horiz', L.onSecC, 18, 'margin-left:2px') : ''}</div></div>` });
  /** « Nouveau waypoint » over the list, the keyboard out on « Nom » (nouveau-waypoint-clavier.jpg): the list ends
   *  over the keyboard, the dialog is centred above it. rows: the box of the position; save: the state of Enregistrer. */
  function newWpt(rows, o) {
    const q = o || {};
    const body = P.nameRow(L, 'Waypoint 1', { focus: true, sel: true }) + P.posBox(L, rows) + (q.note || '') +
      P.textRow(L, 'add_a_photo', 'Ajouter une photo', { mt: 4 }) + P.textRow(L, 'add', 'Ajouter une description');
    return lib(L, { foot: P.KB_TOP }) + NEW(L, { bottom: P.KB_TOP - 16 }) + P.scrim() + P.statusBar(true) + P.keyboard() +
      P.dialog(L, { title: 'Nouveau waypoint', split: true, y0: 24, y1: P.KB_TOP, body,
        buttons: P.btn(L, 'Annuler') + `<div style="display:flex;gap:8px">${P.btn(L, 'Y aller', q.save === 'disabled' ? 'disabled' : 'tonal', { w: 67.43 })}${P.btn(L, 'Enregistrer', q.save || 'filled', { w: 96.76 })}</div>` });
  }
  const DD = P.ddMenu(L), PEN = ic('edit', L.on2, 24);
  S['10-waypoint-liste'] = () => newWpt([['place', '45.923700, 6.869400', DD], posChip('gps_fixed', 'Votre position · ± 5 m', true), ['terrain', '1035 m · relief', PEN]]);
  S['10-waypoint-liste-centre'] = () => newWpt([['place', '45.877540, 6.885960', DD], posChip('crop_free', 'Centre de la carte', true), ['terrain', '3760 m · relief', PEN]]);
  S['10-waypoint-liste-B'] = () => newWpt([['place', '45.877540, 6.885960', DD], posChip('crop_free', 'Centre de la carte'), ['terrain', '3760 m · relief', PEN]]);
  S['10-waypoint-liste-C'] = () => newWpt([['gps_fixed', 'En attente de votre position…', ''], ['edit_location_alt', 'Saisir les coordonnées', '', L.primary]], { save: 'disabled' });
  /** Saved: the list scrolled to the new row, a moment highlighted, and the message with « Voir sur la carte »; the
   *  button rises above the message and the margin under the last row grows as much (88 + 60 dp). */
  S['10-waypoint-enregistre'] = () => lib(L, { end: true, endPad: 148, more: [T3, T2, W001, Object.assign({ hl: true }, WNEW)].concat(ROOT) }) +
    PLUS(L, { bottom: FOOT - 12 - 48 - 16 }) + P.snackbar(L, 'Waypoint enregistré.', 'Voir sur la carte', { bottom: FOOT - 12 });


  /* ---------- 11. Stockage hors ligne (Q15, and the photos of A10) ---------- */
  const ST = 'stockage-menu.jpg';
  /** The offline maps of the common set (rapport.md § Une seule histoire), heaviest first. */
  const MAPS = [
    { name: 'OpenStreetMap', size: '7,2 Mo', kb: 7200, sub: '247 tuiles · zooms 7 à 17' },
    { name: 'Terrarium (altitudes)', size: '296 Ko', kb: 296, sub: '2 tuiles · zoom 13' },
    { name: 'SnowBase Map', size: '192 Ko', kb: 192, sub: '1 tuile · zoom 12' },
    { name: 'IGN Photographies aériennes', size: '156 Ko', kb: 156, sub: '1 tuile · zoom 12' },
  ];
  /** After « Effacer une zone » on OpenStreetMap: 36 tiles and 1,0 Mo fewer. */
  const MAPS_AFTER = [Object.assign({}, MAPS[0], { size: '6,2 Mo', kb: 6200, sub: '211 tuiles · zooms 7 à 17' })].concat(MAPS.slice(1));
  const ROW_ST = 70.95; // a row of the block of the maps (StorageScreen.kt UsageRow), its line included
  /**
   * « Stockage hors ligne » as StorageScreen.kt lays it, its bar from the capture: the space of the phone and its gauge
   * (the tiles of ToolMap, then the rest of the phone, 2 dp apart, each at least 8 dp), the legend, the maps in a white
   * block. o.photos: the photos of the waypoints in the gauge and in a second line of the legend (A10, same colour as in
   * the backup). Returns { html, top } (top: the top of the block of the maps).
   */
  function storage(o) {
    const q = Object.assign({ maps: MAPS, tiles: '7,9 Mo' }, o), t = L, gw = 379.43;
    let h = P.patch(ST, 0, 0, CW, 88, 0, 0) + fill(0, 88, CW, CH - 88, t.bg) +
      tx(16, 104, '2,6 Go utilisés', 'titleMedium', t.on) + `<div style="position:absolute;right:16px;top:108px;${tcss('bodyMedium', t.on2)}">sur 8,3 Go</div>`;
    let x = 0, g = '';
    const part = (w, c) => { g += box(x, 0, w, 10, `background:${c}`); x += w + 2; };
    part(8, t.accent);
    if (q.photos) part(8, t.tertiary);
    g += box(x, 0, gw * 2.6 / 8.3 - x, 10, `background:${t.on2}`);
    h += box(16, 138, gw, 10, `border-radius:5px;overflow:hidden;background:${t.outlineVar}`, g);
    const legend = (y, c, text) => box(16, y + 5, 10, 10, `border-radius:2px;background:${c}`) + tx(34, y, text, 'bodyMedium', t.on2);
    h += legend(156, t.accent, `Tuiles de ToolMap : ${q.tiles} · 4 cartes`);
    let y = 176;
    // Only the images ToolMap keeps itself (received, imported, restored: spec § 4.2); none in the story (Q17 B), so no
    // screen sets o.photos since 2026-12-12.
    if (q.photos) { h += legend(180, t.tertiary, 'Photos des waypoints : 22 Ko · 2 photos'); y = 200; }
    h += tx(20, y + 18, 'De la plus lourde à la plus légère', 'labelLarge', t.on2);
    const top = y + 46, total = q.maps.reduce((s, m) => s + m.kb, 0);
    h += box(16, top, gw, q.maps.length * ROW_ST, 'background:#FFFFFF;border-radius:14px');
    q.maps.forEach((m, k) => {
      const ry = top + k * ROW_ST;
      if (k) h += fill(16, ry - 0.4, gw, 0.76, '#D8DCDF');
      h += tx(32, ry + 8, m.name, 'bodyLarge', t.on) +
        `<div style="position:absolute;right:${CW - 347.43}px;top:${ry + 8}px;${tcss('bodyLarge', t.primary)};font-weight:500;white-space:nowrap">${m.size}</div>` +
        tx(32, ry + 34, m.sub, 'bodySmall', t.on2) +
        box(32, ry + 58, 315.43, 4, `border-radius:2px;background:${t.outlineVar}`) + box(32, ry + 58, Math.max(4, 315.43 * m.kb / total), 4, `border-radius:2px;background:${t.accent}`) +
        box(359.43, ry + 23, 24, 24, '', ic('more_vert', t.on2, 24));
    });
    return { html: h + P.gestureBar(t), top };
  }
  /** The ⋮ of a map (text only, about 222 dp wide), under its button. */
  const stMenu = (top, items) => P.menu(L, items, { right: 395.43, top: top + 58.96 });
  S['11-stockage-actuel'] = () => P.cap(ST);
  S['11-stockage-menu'] = () => { const s = storage(); return s.html + stMenu(s.top, ['Exporter', 'Effacer les tuiles de plus de 30 j', 'Effacer une zone…', 'Tout effacer']); };

  /* ---------- 12. Effacer une zone (Q15) ---------- */
  const ZN = 'enregistrer-une-zone.jpg', ZTOP = 584; // the zone tool: the map of the capture, its sheet from ZTOP
  const FRAME = [61.7, 185.9, 349.7, 491.8]; // the frame of the capture: centres of its handles
  /** The dark band of the sheet (PanelBand: title in 18 sp, ? and ✕ from the capture). */
  const zoneBand = (title, top) => P.patch(ZN, 0, ZTOP, CW, 56, 0, top) + fill(12, top + 10, 230, 36, L.primary) +
    tx(16, top + 16, title, 'titleMedium', '#FFFFFF', 'font-size:18px;line-height:24px;letter-spacing:0');
  /** The slider of the zooms of the capture (0 to 19, a tick at each zoom), with two thumbs: a to b. */
  const zx = (z) => 25.9 + 18.92 * z;
  function rangeSlider(a, b, dark, light) {
    const y = 757.1, xa = zx(a), xb = zx(b);
    let s = box(17.9, y, xa - 8.1 - 17.9, 16, `background:${light};border-radius:8px 2px 2px 8px`) +
      box(xa + 8.1, y, xb - xa - 16.2, 16, `background:${dark};border-radius:2px`) +
      box(xb + 8.1, y, 393.14 - xb - 8.1, 16, `background:${light};border-radius:2px 8px 8px 2px`) +
      box(xa - 2.1, y - 14.2, 4.2, 44.2, `background:${dark};border-radius:2px`) + box(xb - 2.1, y - 14.2, 4.2, 44.2, `background:${dark};border-radius:2px`);
    for (let z = 0; z <= 19; z++) {
      const x = zx(z);
      if (Math.abs(x - xa) < 10 || Math.abs(x - xb) < 10) continue;
      s += box(x - 2, y + 6, 4, 4, `border-radius:50%;background:${z > a && z < b ? light : dark}`);
    }
    return s;
  }
  /** The button of the sheet (48 dp, 12 dp corners), or a state in its place. */
  const zoneButton = (bg, html) => box(16, 850.29, 379.43, 48, `border-radius:12px;background:${bg};display:flex;align-items:center;justify-content:center;overflow:hidden`, html);
  /**
   * « Effacer une zone » (Q15 A): the map and the frame of « Enregistrer une zone » (enregistrer-une-zone.jpg, same
   * handles), its sheet: the weight to free and the free space, the tiles to erase, the zooms (two thumbs), the maps,
   * the button. o.red: the colour of errors (a choice shown, not recommended); o.top: the top of the sheet (variant B:
   * a row of choice under the band); o.title; o.button: html in place of the button.
   */
  function purge(o) {
    const q = Object.assign({ top: ZTOP, title: 'Effacer une zone' }, o);
    const dark = q.red ? L.error : L.primary, light = q.red ? '#FFDAD6' : L.secC, d = q.top - ZTOP;
    let h = P.patch(ZN, 0, 0, CW, Math.min(ZTOP, q.top), 0, 0);
    // + and − stay 12 dp above the sheet (measured: discs of 44 dp centred at x 377.2, y 497.5 and 549.7). The old + is
    // covered by the map that the new + hides; both new discs are copies of the − (the handle of the frame touches the +),
    // the + getting its sign back.
    if (d) {
      const disc = (cy) => P.patch(ZN, 355.2, 527.7, 44, 44, 355.2, cy - 22, 'border-radius:50%;box-shadow:0 1px 3px rgba(0,0,0,.25)');
      h += P.patch(ZN, 354.7, 497.5 + d - 22.5, 45, 45, 354.7, 475, 'border-radius:50%') +
        disc(497.5 + d) + P.patch(ZN, 367.2, 487.5, 20, 20, 367.2, 487.5 + d) + disc(549.7 + d);
    }
    if (q.red) {
      const [x0, y0, x1, y1] = FRAME;
      h += box(x0 - 0.95, y0 - 0.95, x1 - x0 + 1.9, y1 - y0 + 1.9, `border:1.9px solid ${L.error};box-sizing:border-box`) +
        [[x0, y0], [x1, y0], [x0, y1], [x1, y1]].map(([x, y]) => box(x - 9.2, y - 9.2, 18.4, 18.4, `border-radius:50%;background:#FFFFFF;border:2px solid ${L.error};box-sizing:border-box`)).join('');
    }
    h += zoneBand(q.title, q.top) + fill(0, q.top + 56, CW, CH - q.top - 56, '#FFFFFF') + (q.choice || '');
    const b = 640 + d + (q.choice ? 56 : 0) - 640; // everything under the band moves with it
    const at = (y) => y + b;
    h += `<div style="position:absolute;left:0;top:${b}px;width:${CW}px;height:${CH}px">` +
      tx(16, 652.2, '1,0 Mo', 'headlineMedium', L.on) + P.patch(ZN, 296, 655, CW - 296, 33, 296, 655) +
      tx(16, 688.1, '36 tuiles à effacer', 'bodyMedium', L.on2) +
      tx(16, 716.2, 'Zooms', 'bodyLarge', L.on) + `<div style="position:absolute;right:16px;top:716.2px;${tcss('bodyLarge', L.on)};font-weight:500">13 à 17</div>` +
      rangeSlider(13, 17, dark, light) + P.patch(ZN, 0, 788.5, CW, 850.29 - 788.5, 0, 788.5) + '</div>';
    if (at(898.29) <= 898.3) h += zoneButton(q.button ? L.secC : dark, q.button || `<div style="${tcss('labelLarge', '#FFFFFF')}">Effacer la zone</div>`);
    return h; // no gesture bar over the map screens (measured on enregistrer-une-zone.jpg and carte.jpg)
  }
  S['12-zone-actuel'] = () => P.cap(ZN);
  S['12-purge-A'] = () => purge();
  S['12-purge-A-rouge'] = () => purge({ red: true });
  S['12-purge-confirmation'] = () => purge() + P.scrim() + P.dialog(L, { title: 'OpenStreetMap',
    body: P.dialogText(L, 'Effacer 36 tuiles (1,0 Mo) de « OpenStreetMap » dans le cadre, zooms 13 à 17 ? Elles ne seront plus disponibles hors ligne.'),
    buttons: P.btn(L, 'Annuler') + P.btn(L, 'Confirmer') });
  /** While it erases, then compacts the file: the button shows the work going (the sheet can be closed). */
  const working = (label, done) => `<div style="position:absolute;left:0;top:0;bottom:0;width:${done == null ? '38%' : (done * 100).toFixed(1) + '%'};${done == null ? 'left:30%;' : ''}background:rgba(11,91,87,.18)"></div><div style="position:relative;${tcss('labelLarge', L.onSecC)}">${label}</div>`;
  S['12-purge-effacement'] = () => purge({ button: working('Effacement… 24 sur 36 tuiles', 24 / 36) });
  S['12-purge-compactage'] = () => purge({ button: working('Compactage du fichier…', null) });
  S['12-purge-fin'] = () => {
    const s = storage({ maps: MAPS_AFTER, tiles: '6,9 Mo' });
    return s.html + P.snackbar(L, 'Tuiles effacées : 36 · 1,0 Mo libérés', null, { bottom: FOOT - 12 });
  };
  /** Q15 B: one tool for the zone, « Enregistrer | Effacer » under its band. */
  const segmented = (top) => `<div style="position:absolute;left:16px;top:${top + 56 + 12}px;width:${CW - 32}px;height:40px;display:flex;border:1px solid ${L.outline};border-radius:20px;overflow:hidden;box-sizing:border-box">
      <div style="flex:1;display:flex;align-items:center;justify-content:center;gap:8px;${tcss('labelLarge', L.on)}">${ic('download', L.on, 18)}Enregistrer</div>
      <div style="flex:1;display:flex;align-items:center;justify-content:center;gap:8px;background:${L.secC};border-left:1px solid ${L.outline};${tcss('labelLarge', L.onSecC)}">${ic('check', L.onSecC, 18)}Effacer</div></div>`;
  S['12-purge-B'] = () => purge({ top: ZTOP - 56, title: 'Zone hors ligne', choice: segmented(ZTOP - 56) });

  /** « Cartes et calques » ▸ « Hors ligne… » (OfflinePage.kt): the capture hors-ligne-clair.jpg as it is. */
  const HL = 'hors-ligne-clair.jpg';
  S['12-hors-ligne-actuel'] = () => P.cap(HL);
  /** Q15 B: only the third entry changes (its icon stays), framed in orange in the preview; the texts sit where the
   *  capture writes « Enregistrer une zone » and « Pour l'utiliser hors ligne » (glyphs measured to 0.2 dp). */
  S['12-hors-ligne-B'] = () => P.cap(HL) + fill(70, 637, 292, 52.5, '#FFFFFF') +
    tx(76.3, 644.1, 'Zone hors ligne', 'bodyLarge', L.on) + tx(76.6, 667.2, 'Enregistrer ou effacer les tuiles d\'une zone', 'bodySmall', L.on2) +
    box(14.2, 636.4, 382.6, 54, `border:2px solid ${MARK};border-radius:8px`);

  /* ---------- 13. Téléchargements (Q15 A) ---------- */
  /** « Téléchargements » and the ⋮ of a zone: the capture telechargements-menu.jpg (telechargements.jpg is the same screen,
   *  menu closed). */
  const DL = 'telechargements-menu.jpg';
  S['13-telechargements-actuel'] = () => P.cap(DL);
  /** Q15 A: the menu of the capture one item longer. An item is 48 dp: DownloadScreen.kt draws a DropdownMenuItem of
   *  Material 3 (48 dp at least; its two lines take 36) in a menu with 8 dp above and under its items; on the capture
   *  the card of one item runs from y 186.7 to 250.5 (63.8 dp). Its lower edge and shadow moved down by 48 dp, white
   *  between, its edges copies of a straight band of the capture's own edges, then « Effacer ses tuiles » laid out as
   *  the item above, 48 dp under it (icon box at x 157.1, texts at x 193.1; on the capture, the glyphs of « Retirer de
   *  la liste » start at y 205.0, its icon's box at y 207). */
  S['13-telechargements-menu'] = () => {
    // Card sides: copies of the band y 220–236, where both edges are straight (from y 215.5 to 237 in the capture), from
    // y 236 down under the lower edge, each overlapping the previous one; clipped captures, so no kink where they meet.
    const ITEM = 48, band = (x, y, w, h, ty) => P.clipCap(DL, x, y, w, h, x, ty);
    let side = '';
    for (let y = 236; y < 238.7 + ITEM; y += 15) side += band(136, 220, 11, 16, y) + band(391, 220, 13, 16, y);
    return P.cap(DL) + fill(147, 242.7, 244, ITEM, '#FFFFFF') + side + band(136, 238.7, 268, 26, 238.7 + ITEM) +
      box(157.1, 207 + ITEM, 24, 24, '', ic('layers_clear', L.on2, 24)) +
      // the renderer puts a text box on a whole dp, its glyphs 4.5 dp under it: moved by half a dp, they start exactly 48 dp
      // under those of the capture
      `<div style="position:absolute;left:0;top:0;transform:translateY(0.5px)">${tx(193.1, 200 + ITEM, 'Effacer ses tuiles', 'labelLarge', L.on) +
        tx(193.1, 220 + ITEM, '299 Ko ; les autres zones restent', 'bodySmall', L.on2)}</div>`;
  };

  /* ---------- 14. Where a photo is: the gallery of the phone (the note of Q4, Q17) ---------- */
  /** A schema of the gallery of the phone (it differs from one phone to another: generic colours): its albums, the
   *  album « ToolMap » where the camera of the phone puts the photos taken from ToolMap (Q2 B) opened under them, and
   *  the file of photo 1. The photo chosen in the gallery (the signposts) stays where it was, in « Appareil photo ». */
  const GAL_ON = '#1B1B1F', GAL_ON2 = '#46464F';
  /** Another photo of the camera, not drawn: a grey tile. */
  const otherPhoto = (x, y, s) => box(x, y, s, s, 'border-radius:4px;background:#E3E2E6;display:flex;align-items:center;justify-content:center', ic('image', '#A9A8AD', 32));
  /** v: 'A' the album « ToolMap » (Q17 bis A, recommended), 'B' the folder of the camera (Q17 bis B), 'actuel' today:
   *  ToolMap puts nothing in the gallery. */
  function gallery(v) {
    const on = GAL_ON, on2 = GAL_ON2, w = (CW - 32 - 12) / 2, tw = (CW - 32 - 8) / 3;
    let h = fill(0, 0, CW, CH, '#FFFFFF') + P.statusBar(false) + tx(16, 44, 'Albums', 'headlineSmall', on);
    const album = (x, art, name, count) => `<div style="position:absolute;left:${x}px;top:96px">${P.pic(art, w, w, 16)}</div>` +
      tx(x + 2, 104 + w, name, 'bodyLarge', on) + tx(x + 2, 128 + w, count, 'bodySmall', on2);
    const frame = (x, y, s, r) => box(x, y, s, s, `border:2px solid ${MARK};border-radius:${r}px`);
    const y2 = 192 + w, gy = y2 + 64, tile = (i) => 16 + i * (tw + 4);
    // A phone gallery shows the newest photo first, and on the album's cover: Séracs (on the way down), the signposts
    // (11:20, taken with the phone's camera), the valley (11:05), the ridge (10:42).
    let rows = 1;
    if (v === 'A') {
      h += album(16, 'panneau', 'Appareil photo', '214 photos') + album(28 + w, 'seracs', 'ToolMap', '3 photos') +
        box(22 + w, 90, w + 12, w + 62, `border:2px solid ${MARK};border-radius:20px`);
      h += tx(16, y2, 'ToolMap', 'titleLarge', on) + tx(16, y2 + 30, '3 photos · DCIM/ToolMap', 'bodyMedium', on2);
      ['seracs', 'vallee', 'arete'].forEach((a, i) => { h += `<div style="position:absolute;left:${tile(i)}px;top:${gy}px">${P.pic(a, tw, tw, 4)}</div>`; });
    } else if (v === 'B') {
      h += album(16, 'seracs', 'Appareil photo', '217 photos');
      h += tx(16, y2, 'Appareil photo', 'titleLarge', on) + tx(16, y2 + 30, '217 photos · DCIM/Camera', 'bodyMedium', on2);
      // Two rows: the three photos taken from ToolMap (framed) among the others.
      ['seracs', 'panneau', 'vallee', 'arete'].forEach((a, i) => {
        const x = tile(i % 3), y = gy + Math.floor(i / 3) * (tw + 4);
        h += `<div style="position:absolute;left:${x}px;top:${y}px">${P.pic(a, tw, tw, 4)}</div>` + (a === 'panneau' ? '' : frame(x - 4, y - 4, tw + 8, 8));
      });
      h += otherPhoto(tile(1), gy + tw + 4, tw) + otherPhoto(tile(2), gy + tw + 4, tw);
      rows = 2;
    } else {
      h += album(16, 'panneau', 'Appareil photo', '214 photos');
      h += tx(16, y2, 'Appareil photo', 'titleLarge', on) + tx(16, y2 + 30, '214 photos · DCIM/Camera', 'bodyMedium', on2);
      h += `<div style="position:absolute;left:${tile(0)}px;top:${gy}px">${P.pic('panneau', tw, tw, 4)}</div>` + otherPhoto(tile(1), gy, tw) + otherPhoto(tile(2), gy, tw);
    }
    if (v !== 'actuel') {
      const y3 = y2 + 84 + tw + (rows - 1) * (tw + 4), dir = v === 'A' ? 'DCIM/ToolMap' : 'DCIM/Camera';
      h += box(16, y3, CW - 32, 88, 'border-radius:16px;background:#F1F0F4') + `<div style="position:absolute;left:32px;top:${y3 + 16}px">${P.pic('arete', 56, 56, 8)}</div>` +
        tx(100, y3 + 18, 'ToolMap_20261208_104212.jpg', 'bodyLarge', on) + tx(100, y3 + 44, `4000 × 3000 · 3,6 Mo · ${dir}`, 'bodySmall', on2);
    }
    return h + P.gestureBar(L) + markLabel(CW / 2, CH - 72, v === 'actuel' ? "Schéma de la galerie : aujourd'hui" : 'Schéma de la galerie du téléphone');
  }
  S['14-galerie-actuel'] = () => gallery('actuel');
  S['14-galerie'] = () => gallery('A');
  S['14-galerie-B'] = () => gallery('B');
  /** Q17 A: photo 1 deleted from the gallery; the viewer shows the copy kept by ToolMap. */
  S['14-galerie-effacee-A'] = () => viewer({ gone: true });
  /** Q17 B: ToolMap keeps nothing of photo 1; deleted from the gallery, its thumbnail says so and its cone goes. */
  S['14-galerie-effacee-B'] = () => {
    const f = ficheAParts(L, { sel: 1, gone: 0 });
    return f.html + box(11, f.top + 101, 82, 82, `border:2px solid ${MARK};border-radius:15px`);
  };
  /** Q17 B: the viewer of photo 1, deleted from the gallery. */
  S['14-galerie-effacee-B-visionneuse'] = () => viewer({ missing: 'gone' });
  /** Q17 B: the backup reads the 4 originals from the gallery (4 × 3,6 Mo): the same screen as 08-sauvegarde-A. */
  S['14-sauvegarde-originaux'] = () => backup({ photos: 'row', orig: true });
  /** Q17 B, after a reinstall whose backup was restored without its photos: ToolMap no longer reads the originals; the
   *  thumbnails say « Dans la galerie », the cones stay (the directions are in the base). */
  S['14-reinstallee'] = () => {
    const f = ficheAParts(L, { sel: 0, lost: true });
    // The frame stands 2 dp off the ring of the photo shown (4 dp around its thumbnail); the note sits above the sheet.
    return f.html + box(8, f.top + 98, 88 + 2 * 80, 88, `border:2px solid ${MARK};border-radius:17px`) +
      markNote(16, f.top - 12 - 52, CW - 32, 'Après une réinstallation de ToolMap, sauvegarde restaurée sans la ligne « Photos »');
  };
  /** The viewer of such a photo: « Ouvrir dans la galerie », « Choisir de nouveau dans la galerie… ». */
  S['14-reinstallee-visionneuse'] = () => viewer({ missing: 'lost' });

  /* ---------- 15. What ToolMap writes in the gallery (Q19) ---------- */
  /** A note of the preview, not in the phone: white on orange like markLabel, on several lines; y is its top, or its
   *  middle when mid is set. */
  const markNote = (x, y, w, text, mid) => `<div style="position:absolute;left:${x}px;top:${y}px;width:${w}px;box-sizing:border-box;${mid ? 'transform:translateY(-50%);' : ''}padding:6px 12px;border-radius:8px;background:${MARK};${tcss('labelLarge', '#FFFFFF')};white-space:normal;box-shadow:0 1px 3px rgba(0,0,0,.3)">${text}</div>`;
  /** The album of the photos taken from ToolMap, opened, and the details of photo 1 as a gallery shows them (the date,
   *  the file, the place when the file has one). v: 'A' nothing but the photo taken (recommended), 'B' also the image
   *  of a KMZ imported before the walk (and the photos restored without their original), 'C' as B, and the direction
   *  and the place of the shot written in the original. Orange frames: what ToolMap added; orange notes: what the
   *  preview explains. Neither is in the phone. */
  function writes(v) {
    const on = GAL_ON, on2 = GAL_ON2, tw = (CW - 32 - 8) / 3, more = v !== 'A', c = v === 'C';
    const frame = (x, y, w, hh, r) => box(x, y, w, hh, `border:2px solid ${MARK};border-radius:${r}px`);
    let h = fill(0, 0, CW, CH, '#FFFFFF') + P.statusBar(false) +
      box(4, 34, 48, 48, 'display:flex;align-items:center;justify-content:center', ic('arrow_back', on, 24)) +
      tx(60, 36, 'ToolMap', 'titleLarge', on) + tx(60, 64, `${more ? 4 : 3} photos · DCIM/ToolMap`, 'bodyMedium', on2);
    // The newest first, as in 14-galerie; the KMZ was imported before the walk, so its image comes last.
    const arts = more ? ['seracs', 'vallee', 'arete', 'abri'] : ['seracs', 'vallee', 'arete'];
    const gy = 104;
    arts.forEach((a, i) => {
      const x = 16 + (i % 3) * (tw + 4), y = gy + Math.floor(i / 3) * (tw + 4);
      h += `<div style="position:absolute;left:${x}px;top:${y}px">${P.pic(a, tw, tw, 4)}</div>`;
      if (a === 'abri') h += frame(x - 4, y - 4, tw + 8, tw + 8, 8);
    });
    if (more) {
      const nx = 16 + tw + 4 + 12;
      h += markNote(nx, gy + tw + 4 + tw / 2, CW - 16 - nx, "L'image du « Refuge du Requin », un point d'un KMZ importé avant la marche, mise dans l'album par ToolMap", true);
    }
    let y = gy + (more ? 2 : 1) * (tw + 4) + 12;
    const row = (yy, icon, a, b) => `<div style="position:absolute;left:32px;top:${yy}px;display:flex;align-items:flex-start;gap:16px">${ic(icon, on2, 24)}<div><div style="${tcss('bodyLarge', on)}">${a}</div>${b ? `<div style="${tcss('bodySmall', on2)}">${b}</div>` : ''}</div></div>`;
    const hh = 56 + (c ? 3 : 2) * 60;
    h += box(16, y, CW - 32, hh, 'border-radius:16px;background:#F1F0F4') + tx(32, y + 16, 'Détails', 'titleMedium', on);
    let ry = y + 56;
    h += row(ry, 'schedule', '8 déc. 2026 · 10:42', 'Appareil photo du téléphone'); ry += 60;
    h += row(ry, 'image', 'ToolMap_20261208_104212.jpg', '4000 × 3000 · 3,6 Mo · DCIM/ToolMap'); ry += 60;
    // C: the place written by ToolMap, which the gallery shows; the direction is in the file too, but not shown.
    if (c) h += row(ry + 10, 'place', '45.87942, 6.88951') + frame(22, ry - 8, CW - 44, 58, 10);
    h += markNote(16, y + hh + 12, CW - 32, c
      ? "Cadre orange\u00A0: le lieu de la prise de vue, écrit par ToolMap dans l'original. Il y écrit aussi la direction, 240°\u00A0SW\u00A0: les galeries courantes ne la montrent pas."
      : "Pas de lieu\u00A0: l'appareil photo est réglé pour ne pas en noter, et ToolMap n'écrit rien dans l'original.");
    return h + P.gestureBar(L) + markLabel(CW / 2, CH - 72, 'Schéma de la galerie du téléphone');
  }
  S['15-ecrit-A'] = () => writes('A');
  S['15-ecrit-B'] = () => writes('B');
  S['15-ecrit-C'] = () => writes('C');

  P.E = { at, fromMe, AIG, ABRI, SERACS, SHOT1, sub, wptFiche, slide, aig, others, ficheA, ficheAParts, strip, photosBlock, MOD, ficheMenu, overFiche, PIXEL };
})();
