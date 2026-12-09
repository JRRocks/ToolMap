/* P41 previews: the app's own parts, rebuilt from its code (Compose sizes, M3 type scale, theme colours) and checked
 * pixel against the captures of docs/previews/p41-captures (bench in rapport.md § Méthode): the sheet of a waypoint,
 * the map under it, menus, dialogs. Coordinates are those of the captured phone, in dp (411.43 × 914.29). */
(function () {
  'use strict';
  const P = window.P41;
  const { ic, L, D, CW, CH, box, fill, tcss } = P;
  P.K.addIcons({
    // mdi:flag-variant (Apache 2.0): the default symbol of a waypoint (res/drawable/ic_wp_waypoint.xml).
    wpt_flag: 'M6,3A1,1 0 0,1 7,4V4.88C8.06,4.44 9.5,4 11,4C14,4 14,6 16,6C19,6 20,4 20,4V12C20,12 19,14 16,14C13,14 13,12 11,12C8,12 7,14 7,14V21H5V4A1,1 0 0,1 6,3Z',
  });
  const T0 = 529; // top of the sheet of a waypoint on the captures

  /** A line of text whose line box starts at (x, y). */
  const tx = (x, y, text, style, c, css) => `<div style="position:absolute;left:${x}px;top:${y}px;${tcss(style, c)};white-space:nowrap;${css || ''}">${text}</div>`;
  /** The icon of a waypoint: a disc of its colour, its white glyph at 62 % (WaypointIconBadge). */
  const wptBadge = (x, y, s, color, glyph) => box(x, y, s, s, `border-radius:50%;background:${color || P.RED};display:flex;align-items:center;justify-content:center`, ic(glyph || 'wpt_flag', '#fff', s * 0.62));

  /* ---------- the sheet of a waypoint (tracks/TappedItemSheet.kt) ---------- */
  /** One action tile (map/PanelParts.kt ActionTile): 70 dp, its icon over a short name, shapes.medium. */
  const tile = (t, x, y, w, icon, label, o) => {
    const q = o || {};
    const bg = q.lit ? t.secC : t.tile, fg = q.lit ? t.onSecC : t.onTile;
    return box(x, y, w, 70.1, `border-radius:14px;background:${bg};display:flex;flex-direction:column;align-items:center;justify-content:center;padding:0 4px`,
      `${q.iconHtml || ic(icon, fg, 24)}<div style="height:5px"></div><div style="${tcss('labelMedium', fg)};text-align:center">${label}</div>`);
  };
  /** A row of tiles sharing the width (ActionTiles): 12 dp each side, 8 between. */
  const tiles = (t, y, items) => {
    const n = items.length, w = (CW - 24 - 8 * (n - 1)) / n;
    return items.map((it, i) => tile(t, 12 + i * (w + 8), y, w, it[0], it[1], it[2])).join('');
  };
  /** The main button of a sheet (PrimaryAction): 48 dp, 12 dp each side, its icon then its name. */
  const mainButton = (t, y, icon, label, o) => {
    const q = o || {};
    const bg = q.tonal ? t.secC : t.primary, fg = q.tonal ? t.onSecC : t.onPrimary;
    return box(12, y, CW - 24, 48.4, `border-radius:12px;background:${bg};display:flex;align-items:center;justify-content:center`,
      `${ic(icon, fg, 18)}<div style="${tcss('labelLarge', fg)};margin-left:8px">${label}</div>`);
  };

  /**
   * The sheet of a waypoint, laid out as the code does it, from the top of the sheet: handle (48 dp), head row, notes,
   * bearing reading, « Aller vers ce point », tiles. Blocks given in o.after (by name: handle, head, desc) are put
   * after that part, with their height: the sheet grows upwards. Returns { html, top }.
   */
  function fiche(t, o) {
    const q = Object.assign({
      name: 'Aiguille du Midi', sub: '3842 m · 45.87861, 6.88750', desc: 'Gare du telepherique', dist: '5,21 km', deg: 164,
      cap: 'cap 164° S', tiles: [['notifications', 'Alerte de proximité'], ['edit', 'Modifier']], after: {},
    }, o || {});
    const parts = [];
    const add = (h, fn) => parts.push({ h, fn });
    const extra = (k) => (q.after[k] || []).forEach((b) => add(b.h, b.html));
    add(50, (y) => box(189.7, y + 22.3, 32, 4, `border-radius:2px;background:${t.handle}`));
    extra('handle');
    add(52, (y) => wptBadge(16, y + 4, 40, q.color, q.glyph) +
      tx(68, y + 1.15, q.name, 'titleLarge', t.on) + tx(68, y + 28, q.sub, 'bodyMedium', t.on2) +
      box(372, y + 13, 24, 24, '', ic('more_vert', t.on2, 24)));
    extra('head');
    if (q.desc) add(24, (y) => tx(16, y + 5.1, q.desc, 'bodyMedium', t.on));
    extra('desc');
    add(88.2, (y) => `<div style="position:absolute;left:16px;top:${y + 15.9}px;height:36px;display:flex;align-items:center;gap:12px">
        <div style="${tcss('headlineMedium', t.on)};font-weight:500;white-space:nowrap">${q.dist}</div>${ic('tm_north', t.primary, 32, `transform:rotate(${q.deg}deg)`)}<div style="${tcss('bodyLarge', t.on)};white-space:nowrap">${q.cap}</div></div>` +
      tx(16, y + 51.1, 'depuis votre position', 'bodySmall', t.on2));
    extra('bearing');
    add(48.4, (y) => mainButton(t, y, 'near_me', 'Aller vers ce point'));
    add(82.3, (y) => tiles(t, y + 12.2, q.tiles));
    add(40.39, () => '');
    const total = parts.reduce((s, p) => s + p.h, 0);
    const top = CH - total;
    let y = top, inner = '';
    for (const p of parts) { inner += p.fn(y); y += p.h; }
    const html = box(0, top, CW, CH - top, `background:${t.sheet};border-radius:18px 18px 0 0`) + inner + P.gestureBar(t);
    return { html, top };
  }

  /* ---------- the map under a sheet ---------- */
  const SUR = 'waypoint-sur-la-carte.jpg'; // the map of the captures: Aiguille du Midi at WPT, 1:10,527, centre ring
  const FL = 'waypoint-fiche-menu.jpg', FD = 'waypoint-fiche-sombre.jpg'; // boxes and map under the scrim
  const WPT = [277.22, 385.16];
  const UNDIM = 'filter:brightness(1.4706)'; // undoes the scrim of a capture (0.68 of the light kept)
  /** The three boxes of the map (MapInfoBoxes: coordinates, scale, GPS), at top (36.19 under the status bar,
   *  12.19 without it), from the capture of the theme; coords rewrites the coordinates of the centre. */
  function mapBoxes(o) {
    const q = o || {}, f = q.dark ? FD : FL, dy = (q.top == null ? 36.19 : q.top) - 36.19;
    const p = (y, w) => P.patch(f, 12.19, y, w, 32, 12.19, y + dy, `border-radius:12px;${UNDIM}`);
    let h = p(36.19, 151.24) + p(74.29, 202.7) + (q.gps === false ? '' : p(112.38, 125));
    if (q.coords) {
      const bg = q.dark ? '#1C2933' : '#FAFAFA', fg = q.dark ? D.on : L.on;
      h += box(42, 42 + dy, 119, 20, `background:${bg}`) + tx(44, 43.7 + dy, q.coords, 'chipValue', fg);
    }
    return h;
  }
  /**
   * The map of the captures, slid up by dy (0, or at least 84 dp so that its own boxes leave the screen), its own
   * centre ring hidden when it moved; then what goes on the map (marks), the boxes, the scrim of a sheet or a dialog,
   * the status bar (a sheet shows that of the fiche captures, the map alone hides it).
   */
  function mapLayer(o) {
    const q = o || {}, dy = q.dy || 0;
    let h = P.cap(SUR, 0, dy);
    if (dy) {
      // The capture moved: its own centre ring and its + and − go with it; hide them (map around them).
      h += P.patch(SUR, 168, 445.2, 24, 24, 194.04, 445.17 + dy, 'border-radius:50%') + fill(345, 712 + dy, CW - 345, 112, GLACIER);
    }
    h += q.marks || '';
    if (dy) h += P.ring(205.71, 457.14); // the centre ring stays at the centre of the screen
    const coords = q.coords || (dy ? centre(dy) : null);
    if (q.sheet) h += mapBoxes({ dark: q.dark, coords });
    else if (dy) h += mapBoxes({ top: 12.19, coords }) + P.patch(SUR, 352, 718, 50, 104, 352, 718) + P.patch(SUR, 0, 825.9, CW, CH - 825.9, 0, 825.9);
    else if (q.gps !== false) h += P.patch(FL, 12.19, 112.38, 125, 32, 12.19, 88.38, `border-radius:12px;${UNDIM}`);
    if (q.scrim !== false && (q.sheet || q.dialog)) h += P.scrim();
    // A sheet shows the status bar of the fiche captures, unless the caller lays it over a scrim of its own (bar: false).
    if (q.sheet && q.bar !== false) h += P.ficheBar(q.dark);
    else if (q.status) h += P.statusBar(q.dark);
    return h;
  }
  const GLACIER = '#DDEDED'; // the glacier of the map around + and −
  /** The coordinates of the centre of the screen when the map of the captures slid by dy (DD, 5 decimals). */
  const centre = (dy) => `${(45.87754 + dy * 1.50126e-5).toFixed(5)}, 6.88596`;
  /** Screen position of a point of the map given by its offset in dp from Aiguille du Midi on the capture. */
  const onMap = (dx, dyy, dy) => [WPT[0] + dx, WPT[1] + dyy + (dy || 0)];


  /* ---------- menus, dialogs, sheets: the app's Material 3 parts (ui/theme/Theme.kt shapes: extraSmall and small
   * 12 dp, medium and large 14 dp, extraLarge 18 dp), measured on the captures ---------- */
  const POP_SHADOW = 'box-shadow:0 2px 6px 2px rgba(0,0,0,.15),0 1px 2px rgba(0,0,0,.3)';
  /**
   * A menu (DropdownMenu): 12 dp corners, white, 8 dp above and under, 48 dp items in labelLarge, 12 dp each side, at
   * least 112 dp wide, the longest item sets the width. Items: text, or { t, sub, icon } (the menu of a download:
   * icon, then the label over a hint in bodySmall). o.right: x of its right edge; o.top (it opens downwards) or
   * o.bottom (upwards); o.w: a fixed width.
   */
  function menu(t, items, o) {
    const q = o || {};
    const rows = items.map((it) => {
      const x = typeof it === 'string' ? { t: it } : it;
      const lead = x.icon ? `<div style="flex:none;width:24px;height:24px;margin-right:12px">${ic(x.icon, t.on2, 24)}</div>` : '';
      const label = x.sub ? `<div><div style="${tcss('labelLarge', x.c || t.on)}">${x.t}</div><div style="${tcss('bodySmall', t.on2)}">${x.sub}</div></div>`
        : `<div style="${tcss('labelLarge', x.c || t.on)}">${x.t}</div>`;
      return `<div style="display:flex;align-items:center;height:48px;padding:0 12px;white-space:nowrap">${lead}${label}</div>`;
    }).join('');
    const pos = `right:${CW - q.right}px;` + (q.bottom != null ? `bottom:${CH - q.bottom}px;` : `top:${q.top}px;`);
    return `<div style="position:absolute;${pos}${q.w ? `width:${q.w}px;` : 'min-width:112px;'}box-sizing:border-box;padding:8px 0;border-radius:12px;background:${t.popup};${POP_SHADOW}">${rows}</div>`;
  }

  /** A button: text (TextButton), tonal (FilledTonalButton), filled (Button) or disabled; 40 dp, 12 dp corners. */
  function btn(t, label, kind, o) {
    const q = o || {};
    const k = kind || 'text';
    const bg = { text: 'transparent', outlined: 'transparent', tonal: t.secC, filled: t.primary, disabled: t.dark ? 'rgba(221,231,234,.12)' : 'rgba(18,32,39,.12)' }[k];
    const fg = { text: q.c || t.primary, outlined: q.c || t.primary, tonal: t.onSecC, filled: t.onPrimary, disabled: t.dark ? 'rgba(221,231,234,.38)' : 'rgba(18,32,39,.38)' }[k];
    // the outline of an OutlinedButton of the app: 1.5 dp of primary (Controls.kt outlinedBorder), drawn inside the
    // button as an inset shadow (a border of 1.5 px is drawn 1 dp wide by the renderer of the PNG)
    const border = k === 'outlined' ? `box-shadow:inset 0 0 0 1.5px ${q.border || t.primary};` : '';
    const icon = q.icon ? `<div style="margin-right:8px;display:flex">${ic(q.icon, fg, 18)}</div>` : '';
    return `<div style="flex:none;height:40px;${q.w ? `width:${q.w}px;` : ''}padding:0 ${k === 'text' ? 12 : 16}px;box-sizing:border-box;border-radius:12px;${border}background:${bg};display:flex;align-items:center;justify-content:center">${icon}<div style="${tcss('labelLarge', fg)};white-space:nowrap">${label}</div></div>`;
  }

  /**
   * A dialog (AlertDialog of the app): 320 dp wide, 18 dp corners, white, 24 dp inside; the title in headlineSmall,
   * 16 dp, the blocks (html laid in the flow), 24 dp, the row of buttons (48 dp). Centred between y0 and y1: the
   * screen, or the space above the keyboard. o.buttons: html of the row; o.split: the first button on the left.
   */
  function dialog(t, o) {
    const q = Object.assign({ y0: 0, y1: CH, bg: t.dark ? t.popup : '#FFFFFF' }, o);
    const title = q.title ? `<div style="${tcss('headlineSmall', t.on)};margin-bottom:16px">${q.title}</div>` : '';
    return `<div style="position:absolute;left:0;top:${q.y0}px;width:${CW}px;height:${q.y1 - q.y0}px;display:flex;align-items:center;justify-content:center">
      <div style="position:relative;width:320px;box-sizing:border-box;padding:24px;border-radius:18px;background:${q.bg}">${title}${q.body || ''}
        <div style="display:flex;align-items:center;justify-content:${q.split ? 'space-between' : 'flex-end'};gap:8px;height:48px;margin-top:24px">${q.buttons || ''}</div></div></div>`;
  }
  /** The text of a dialog (bodyMedium, on2). */
  const dialogText = (t, html) => `<div style="${tcss('bodyMedium', t.on2)};white-space:normal">${html}</div>`;
  /** An outlined text field (OutlinedTextField: 56 dp, 12 dp corners, its label on the border), with its 8 dp of label
   *  room on top: 64 dp in all. o.w: width (272 by default), o.sel: the text selected, o.focus: petrol border. */
  function field(t, label, value, o) {
    const q = o || {};
    const w = q.w || 272, border = q.focus ? `2px solid ${t.primary}` : `1px solid ${t.dark ? '#6F8790' : '#BAC5C9'}`;
    const lc = q.focus ? t.primary : t.on2;
    const text = q.sel ? `<span style="background:${t.dark ? '#2F5C6B' : '#B9DCEB'}">${value}</span>` : value;
    return `<div style="position:relative;width:${w}px;height:64px;flex:none">
      <div style="position:absolute;left:0;top:8px;width:${w}px;height:56px;box-sizing:border-box;border:${border};border-radius:12px"></div>
      <div style="position:absolute;left:12px;top:1px;padding:0 4px;background:${q.bg || (t.dark ? t.popup : '#FFFFFF')};${tcss('bodySmall', lc)}">${label}</div>
      <div style="position:absolute;left:16px;top:26px;${tcss('bodyMedium', t.on)};white-space:nowrap">${text}${q.caret ? `<span style="display:inline-block;width:2px;height:20px;margin-left:1px;vertical-align:-4px;background:${t.primary}"></span>` : ''}</div></div>`;
  }
  /** The grey box of a position in the dialog of a waypoint: rows of 48 dp, 4 dp above and under, 12 dp corners. A
   *  row: [icon, html, right html] (icons 18 dp at 12 dp from the edge, text 8 dp after, bodyMedium), or { html, h }. */
  function posBox(t, rows) {
    const inner = rows.map((r) => (Array.isArray(r)
      ? `<div style="display:flex;align-items:center;height:48px;padding:0 12px">${ic(r[0], t.on2, 18)}<div style="margin-left:8px;flex:1;${tcss('bodyMedium', r[3] || t.on2)};white-space:nowrap">${r[1]}</div>${r[2] || ''}</div>`
      : `<div style="height:${r.h}px;padding:0 12px">${r.html}</div>`)).join('');
    return `<div style="width:272px;padding:4px 0;border-radius:12px;background:${t.field};margin-top:12px">${inner}</div>`;
  }
  /** « DD ▾ » at the end of the row of the coordinates. */
  const ddMenu = (t) => `<div style="display:flex;align-items:center;${tcss('labelLarge', t.on)}">DD${ic('arrow_drop_down', t.on, 18, 'margin-left:1px')}</div>`;
  /** A text button on its own row of 48 dp (« + Ajouter une description »): icon 18, 6 dp, labelLarge, petrol. */
  const textRow = (t, icon, label, o) => `<div style="height:48px;display:flex;align-items:center;padding-left:12.9px;${(o && o.mt) ? `margin-top:${o.mt}px;` : ''}">${ic(icon, t.primary, 18)}<div style="margin-left:6px;${tcss('labelLarge', t.primary)}">${label}</div></div>`;
  /** The icon of a waypoint in its dialog: a 48 dp disc and the small pencil that says it can be changed. */
  const dialogBadge = (color, glyph) => `<div style="position:relative;flex:none;width:48px;height:48px;margin-top:8px">${wptBadge(0, 0, 48, color, glyph)}
    <div style="position:absolute;left:31px;top:31px;width:18px;height:18px;border-radius:50%;background:#FFFFFF;display:flex;align-items:center;justify-content:center">${ic('edit', '#506169', 12)}</div></div>`;
  /** The row of the name in the dialog of a waypoint: icon, 12 dp, the field « Nom ». */
  const nameRow = (t, name, o) => `<div style="display:flex;gap:12px">${dialogBadge(o && o.color, o && o.glyph)}${field(t, 'Nom', name, Object.assign({ w: 212 }, o))}</div>`;

  /**
   * A modal bottom sheet of the app (ModalBottomSheet): 18 dp corners, sheet colour, handle in its 48 dp, then the
   * title (titleMedium, 24 dp, 6 dp under it) and the rows; 30.6 dp under the last row (navigation bar); returns
   * { html, top }. o.title, o.sub (bodySmall under the title), o.body (html with its height o.h).
   */
  function sheet(t, o) {
    const q = o || {};
    const titleH = q.title ? (q.sub ? 24 + 16 : 24) + 6 : 0;
    const h = 48 + titleH + q.h + 30.6;
    const top = CH - h;
    const title = q.title ? `<div style="position:absolute;left:16px;top:${top + 48}px;${tcss('titleMedium', t.on)};white-space:nowrap">${q.title}</div>${q.sub ? `<div style="position:absolute;left:16px;top:${top + 72}px;${tcss('bodySmall', t.on2)};white-space:nowrap">${q.sub}</div>` : ''}` : '';
    const html = box(0, top, CW, h, `background:${t.sheet};border-radius:18px 18px 0 0`) +
      box(189.71, top + 22.4, 32, 4, `border-radius:2px;background:${t.handle}`) + title +
      `<div style="position:absolute;left:0;top:${top + 48 + titleH}px;width:${CW}px">${q.body}</div>` + P.gestureBar(t);
    return { html, top };
  }
  /** A row of a sheet (64 dp with a subtitle, 52 without): icon 24 at 16 dp, text at 60 dp, bodyLarge over bodySmall. */
  const sheetRow = (t, icon, title, sub, o) => {
    const q = o || {};
    const c = q.c || t.on;
    return `<div style="display:flex;align-items:center;height:${sub ? 64 : 52}px;padding:0 12px 0 16px;box-sizing:border-box">${q.lead || ic(icon, q.ic || (q.c ? c : t.on2), 24)}
      <div style="margin-left:20px;flex:1;min-width:0"><div style="${tcss('bodyLarge', c)};white-space:nowrap">${title}</div>${sub ? `<div style="${tcss('bodySmall', t.on2)};white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${sub}</div>` : ''}</div>${q.trail || ''}</div>`;
  };

  /** The extended button of a list (ExtendedFloatingActionButton): 56 dp, 14 dp corners, petrol, icon then text; its
   *  right edge 16 dp from the screen's, its foot 16 dp above the navigation bar. o.small: the collapsed form (+), 56 dp, same corners. */
  function fab(t, label, icon, o) {
    const q = o || {};
    const right = q.right || 395.43, bottom = q.bottom || 873.9;
    const shadow = 'box-shadow:0 3px 5px rgba(0,0,0,.2),0 1px 18px rgba(0,0,0,.12),0 6px 10px rgba(0,0,0,.14)';
    if (q.small) return box(right - 56, bottom - 56, 56, 56, `border-radius:14px;background:${t.primary};${shadow};display:flex;align-items:center;justify-content:center`, ic(icon, t.onPrimary, 24));
    return `<div style="position:absolute;right:${CW - right}px;top:${bottom - 56}px;height:56px;padding:0 20px 0 16px;border-radius:14px;background:${t.primary};${shadow};display:flex;align-items:center">${ic(icon, t.onPrimary, 24)}<div style="margin-left:12px;${tcss('labelLarge', t.onPrimary)}">${label}</div></div>`;
  }
  /** A snackbar (inverse colours of the app, 12 dp corners, 48 dp for one line): text and its action. */
  function snackbar(t, text, action, o) {
    const q = o || {};
    const bottom = q.bottom || (CH - 24 - 12);
    const bg = t.dark ? '#DDE7EA' : '#27353B', fg = t.dark ? '#1A2F38' : '#EEF3F5', ac = t.dark ? L.primary : '#8FCDE0';
    return `<div style="position:absolute;left:12px;width:${CW - 24}px;top:${bottom - 48}px;height:48px;box-sizing:border-box;padding:0 8px 0 16px;border-radius:12px;background:${bg};display:flex;align-items:center;box-shadow:0 3px 5px rgba(0,0,0,.2)">
      <div style="flex:1;${tcss('bodyMedium', fg)};white-space:nowrap">${text}</div>${action ? `<div style="height:40px;padding:0 12px;display:flex;align-items:center;${tcss('labelLarge', ac)}">${action}</div>` : ''}</div>`;
  }
  /** The keyboard of the emulator, from nouveau-waypoint-clavier.jpg (its top at 577.9 dp), with the navigation bar
   *  of the app above it under the scrim when navBar. */
  const KB = 'nouveau-waypoint-clavier.jpg', KB_TOP = 577.9;
  const keyboard = () => P.patch(KB, 0, KB_TOP, CW, CH - KB_TOP, 0, KB_TOP);
  /** A Material switch (M3: 52 × 32, thumb 24 when on). */
  const switchM3 = (t, on) => on
    ? `<div style="flex:none;width:52px;height:32px;border-radius:16px;background:${t.primary};position:relative"><div style="position:absolute;right:4px;top:4px;width:24px;height:24px;border-radius:50%;background:${t.onPrimary}"></div></div>`
    : `<div style="flex:none;width:52px;height:32px;box-sizing:border-box;border-radius:16px;border:2px solid ${t.outline};background:${t.tile};position:relative"><div style="position:absolute;left:6px;top:6px;width:16px;height:16px;border-radius:50%;background:${t.outline}"></div></div>`;

  P.centre = centre; P.GLACIER = GLACIER; P.SUR = SUR; P.FL = FL; P.FD = FD; P.WPT = WPT; P.UNDIM = UNDIM; P.mapBoxes = mapBoxes; P.mapLayer = mapLayer; P.onMap = onMap;
  P.menu = menu; P.btn = btn; P.dialog = dialog; P.dialogText = dialogText; P.field = field; P.posBox = posBox; P.ddMenu = ddMenu; P.textRow = textRow; P.dialogBadge = dialogBadge; P.nameRow = nameRow;
  P.sheet = sheet; P.sheetRow = sheetRow; P.fab = fab; P.snackbar = snackbar; P.keyboard = keyboard; P.KB = KB; P.KB_TOP = KB_TOP; P.switchM3 = switchM3; P.POP_SHADOW = POP_SHADOW;
  P.tx = tx; P.wptBadge = wptBadge; P.tile = tile; P.tiles = tiles; P.mainButton = mainButton; P.fiche = fiche; P.T0 = T0;
  P.bench = {
    marker: () => P.cap(SUR) + P.wpt(WPT[0], WPT[1]),
    boxes: () => P.cap(FL) + P.scrim() + mapBoxes({ coords: '45.87861, 6.88750' }) + P.scrim(),
    boxesRaw: () => P.cap(FL) + P.scrim() + mapBoxes({}) + P.scrim(),
    dialog: () => P.cap('waypoint-modifier-dialogue.jpg') + P.dialog(L, { title: 'Modifier le waypoint', split: true,
      body: P.nameRow(L, 'Aiguille du Midi') + P.posBox(L, [['place', '45.878610, 6.887500', P.ddMenu(L)], ['terrain', '3842 m', ic('edit', L.on2, 24)]]) + `<div style="margin-top:12px">${P.field(L, 'Description', 'Gare du telepherique')}</div>`,
      buttons: P.btn(L, 'Annuler') + `<div style="display:flex;gap:8px">${P.btn(L, 'Y aller', 'tonal', { w: 67.43 })}${P.btn(L, 'Enregistrer', 'filled', { w: 96.76 })}</div>` }),
    fiche: (a) => { const t = a && a.dark ? D : L; return P.cap(a && a.dark ? 'waypoint-fiche-sombre.jpg' : 'waypoint-fiche-menu.jpg') + fiche(t).html; },
  };
})();
