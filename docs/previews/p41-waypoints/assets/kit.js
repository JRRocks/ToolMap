
/* P29 preview kit — the « Crête » style of ToolMap (ADR-074, ui/theme/Theme.kt) as HTML helpers.
 * Every helper returns an HTML string drawn for a 360 × 760 phone (dp ≈ px), in the theme of K.t (day or night).
 * Built into each docs/previews/design-NN-*.html by build.js (ICONS and MAP are injected before this file). */
(function () {
  'use strict';
  const LIGHT = {
    night: false,
    shell: '#163A4A', onShell: '#FFFFFF', onShellVar: '#C9D6DC', navInd: '#7FD6D1', onNavInd: '#06302E',
    acc: '#14918C', onAcc: '#FFFFFF', panel: '#FFFFFF', tile: '#E2ECEF', onTile: '#163A4A',
    info: '#FFFFFF', onInfo: '#163A4A', onInfoVar: '#506169',
    bg: '#F2F5F6', on: '#122027', on2: '#506169', pri: '#163A4A', onPri: '#FFFFFF',
    priC: '#D3E6EC', onPriC: '#0B2A36', sec: '#14918C', secC: '#D3EEEC', onSecC: '#0B5B57',
    ter: '#9A5B1E', terC: '#FBDCC2', onTerC: '#3A1E05', err: '#BA1A1A', errC: '#FFDAD6', onErrC: '#410002',
    outline: '#B7C6CC', line: '#D5DEE2', sc: '#EEF3F5', scLow: '#F7F9FA', scHigh: '#E8EFF2', scHighest: '#E2ECEF',
    invSurf: '#27353B', invOn: '#EEF3F5', invPri: '#8FCDE0', scrim: 'rgba(0,0,0,.32)', rec: '#E53935',
  };
  const DARK = {
    night: true,
    shell: '#133442', onShell: '#FFFFFF', onShellVar: '#B4C7CF', navInd: '#7FD6D1', onNavInd: '#06302E',
    acc: '#5CC9C2', onAcc: '#003734', panel: '#11222A', tile: '#213842', onTile: '#CDEBF3',
    info: '#11222A', onInfo: '#DDE7EA', onInfoVar: '#A9BAC1',
    bg: '#0C1A20', on: '#DDE7EA', on2: '#A9BAC1', pri: '#7FD6D1', onPri: '#003734',
    priC: '#1E4D5E', onPriC: '#CDEBF3', sec: '#5CC9C2', secC: '#0E4F4B', onSecC: '#BFEFEB',
    ter: '#F0B784', terC: '#6A3D10', onTerC: '#FFDCC2', err: '#FFB4AB', errC: '#93000A', onErrC: '#FFDAD6',
    outline: '#6F8790', line: '#2C4049', sc: '#152830', scLow: '#11222A', scHigh: '#1A2F38', scHighest: '#213842',
    invSurf: '#DDE7EA', invOn: '#1A2F38', invPri: '#163A4A', scrim: 'rgba(0,0,0,.5)', rec: '#FF6B5E',
  };
  const ICONS = (typeof window.__K_ICONS === 'object' && window.__K_ICONS) || {};
  const MAP = window.__K_MAP || '';
  const K = { LIGHT, DARK, t: LIGHT, W: 360, H: 760, BAR: 76, SB: 24 };
  const esc = (s) => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;');
  K.esc = esc;
  K.addIcons = (o) => Object.assign(ICONS, o);
  const missing = new Set();
  /** A Material « filled » icon (node_modules/@material-design-icons/svg/filled/<name>.svg), or a path added by K.addIcons. */
  K.ic = function (name, color, size, extra) {
    const s = size || 24, c = color || K.t.on;
    const body = ICONS[name];
    if (!body) {
      if (!missing.has(name)) { missing.add(name); console.warn('KIT-MISSING-ICON ' + name); }
      return `<span title="icône manquante : ${esc(name)}" style="flex:none;display:inline-block;width:${s}px;height:${s}px;background:#ff00aa"></span>`;
    }
    const inner = body.startsWith('<') ? body : `<path d="${body}"/>`;
    return `<svg width="${s}" height="${s}" viewBox="0 0 24 24" fill="${c}" aria-hidden="true" style="flex:none;display:block;${extra || ''}">${inner}</svg>`;
  };
  const ic = K.ic;
  K.at = (x, y, css) => `position:absolute;left:${x}px;top:${y}px;${css || ''}`;
  K.SH1 = 'box-shadow:0 1px 3px rgba(0,0,0,.22);';
  K.SH2 = 'box-shadow:0 2px 8px rgba(0,0,0,.18);';
  K.SH3 = 'box-shadow:0 6px 18px rgba(0,0,0,.24);';

  /** Status bar (24 px): white icons on a band, theme colour on a plain background. */
  K.statusBar = function (onBand, bg) {
    const c = onBand ? '#FFFFFF' : K.t.on;
    return `<div style="height:24px;display:flex;align-items:center;padding:0 14px 0 18px;font-size:12.5px;font-weight:500;color:${c};${bg ? 'background:' + bg + ';' : ''}"><span style="flex:1">9:41</span>${ic('signal_cellular_alt', c, 15)}${ic('wifi', c, 15, 'margin-left:4px')}${ic('battery_full', c, 15, 'margin-left:4px;transform:rotate(90deg)')}</div>`;
  };
  /** The one top bar (ToolMapTopBar): petrol band under the status bar, back arrow (or ✕), title + subtitle, icon actions. */
  K.topBar = function (title, sub, actions, opts) {
    const o = opts || {}, t = K.t;
    const nav = o.nav === 'none' ? '' : `<div style="width:48px;height:48px;display:flex;align-items:center;justify-content:center;flex:none">${ic(o.nav === 'close' ? 'close' : 'arrow_back', t.onShell)}</div>`;
    const acts = (actions || []).map((a) => (a.startsWith('<') ? a : `<div style="width:48px;height:48px;display:flex;align-items:center;justify-content:center;flex:none">${ic(a, t.onShell)}</div>`)).join('');
    return `<div style="background:${t.shell};color:${t.onShell};flex:none">${K.statusBar(true)}<div style="height:64px;display:flex;align-items:center;padding:0 4px">${nav}<div style="flex:1;min-width:0;padding-left:${o.nav === 'none' ? 16 : 4}px"><div style="font-size:22px;line-height:28px;font-weight:400;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${title}</div>${sub ? `<div style="font-size:12px;line-height:16px;color:${t.onShellVar};white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${sub}</div>` : ''}</div>${acts}</div>${o.below || ''}</div>`;
  };
  /** A full screen: top bar + scrolling body on the background colour (+ optional fixed bottom html, e.g. a FAB). */
  K.screen = function (top, body, over, opts) {
    const o = opts || {};
    return `<div style="position:absolute;inset:0;display:flex;flex-direction:column;background:${o.bg || K.t.bg};color:${K.t.on}">${top}<div style="flex:1;min-height:0;overflow:hidden;position:relative">${body}</div></div>${over || ''}${K.gestureBar()}`;
  };
  K.gestureBar = () => `<div style="position:absolute;left:130px;bottom:6px;width:100px;height:4px;border-radius:2px;background:${K.t.night ? 'rgba(255,255,255,.55)' : 'rgba(0,0,0,.45)'}"></div>`;

  /** The real IGN map of the emulator (Fort Barraux), full screen; rot rotates it (degrees). */
  K.mapBg = function (opts) {
    const o = opts || {};
    const f = o.dim ? 'filter:brightness(.55) saturate(.8);' : '';
    if (!MAP) return `<div style="position:absolute;inset:0;background:#E4EBCF"></div>`;
    return `<div style="position:absolute;inset:0;overflow:hidden"><img alt="" src="${MAP}" style="position:absolute;left:0;top:0;width:360px;height:760px;${o.rot ? `transform:rotate(${o.rot}deg) scale(1.4);` : ''}${f}"></div>`;
  };
  /** What the map shows today (0.4.79+, P29.1 « Pastilles »): position + scale chips, round zoom, credit. */
  K.mapChrome = function (opts) {
    const o = opts || {}, t = K.t;
    const chip = (y, html) => `<div style="${K.at(12, y, `height:32px;padding:0 10px;background:${t.night ? 'rgba(17,34,42,.94)' : 'rgba(255,255,255,.94)'};border-radius:12px;${K.SH1}display:flex;align-items:center;gap:6px;font-size:13px;color:${t.on}`)}">${html}</div>`;
    let h = chip(12, `${ic('place', t.onInfo, 16)}<b style="font-weight:500">31T GL 34213 36394</b>`);
    h += chip(50, `${ic('map', t.onInfo, 16)}<b style="font-weight:500">1:25 000</b><span style="display:inline-block;width:36px;height:6px;border:2px solid ${t.on};border-top:0"></span><span style="color:${t.on2}">500 m</span>`);
    if (!o.noZoom) {
      const zb = o.zoomBottom || 96;
      h += ['add', 'remove'].map((n, i) => `<div style="${K.at(304, 760 - K.BAR - zb - 52 + i * 52, `width:44px;height:44px;border-radius:50%;background:${t.info};${K.SH2}display:flex;align-items:center;justify-content:center`)}">${ic(n, t.night ? '#7FD6D1' : t.shell)}</div>`).join('');
    }
    return h;
  };
  const BAR_ITEMS = [['terrain', 'Menu'], ['map', 'Cartes'], ['flag', 'Traces'], ['my_location', 'Position']];
  /** Bottom bar (P29.0): full width, petrol, named items; active = index 0..3 (−1 none). */
  K.bottomBar = function (active, items) {
    const t = K.t, it = items || BAR_ITEMS;
    return `<div style="position:absolute;left:0;right:0;bottom:0;height:${K.BAR}px;background:${t.shell};display:flex;padding-bottom:6px">${it.map((x, k) => `<div style="flex:1;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:4px"><div style="width:56px;height:32px;border-radius:16px;display:flex;align-items:center;justify-content:center;background:${k === active ? t.navInd : 'transparent'}">${ic(x[0], k === active ? t.onNavInd : '#FFFFFF')}</div><div style="font-size:12px;line-height:16px;color:#fff;font-weight:${k === active ? 500 : 400}">${x[1]}</div></div>`).join('')}</div>`;
  };
  /** The map screen with a panel of the bar open: map + chips + panel above the bottom bar. */
  K.mapWithPanel = function (active, panelHtml, opts) {
    const o = opts || {};
    return K.mapBg(o) + (o.noChrome ? '' : K.mapChrome({ noZoom: true })) + (o.scrim ? `<div style="position:absolute;inset:0;background:${K.t.scrim}"></div>` : '') + panelHtml + K.bottomBar(active);
  };
  /** Panel of the bar (BarPanel): 18 dp corners, 10 px from the sides, 10 px above the bottom bar. */
  K.panel = function (html, opts) {
    const o = opts || {}, t = K.t;
    const bottom = o.bottom != null ? o.bottom : K.BAR + 10;
    const maxH = o.maxH || 760 - bottom - (o.top != null ? o.top : 110);
    return `<div style="position:absolute;left:${o.left != null ? o.left : 10}px;right:${o.right != null ? o.right : 10}px;bottom:${bottom}px;${o.top != null ? 'top:' + o.top + 'px;' : 'max-height:' + maxH + 'px;'}background:${t.panel};border-radius:18px;${K.SH3}overflow:hidden;display:flex;flex-direction:column;color:${t.on}">${html}</div>`;
  };
  /** Panel band (PanelBand): 56 px petrol band, 18 sp title, optional subtitle, leading and trailing icons. */
  K.band = function (title, opts) {
    const o = opts || {}, t = K.t;
    const lead = o.lead ? `<div style="width:48px;height:48px;display:flex;align-items:center;justify-content:center;flex:none">${ic(o.lead, t.onShell)}</div>` : '';
    const trail = (o.trail === undefined ? ['help_outline'] : o.trail || []).map((a) => (a.startsWith('<') ? a : `<div style="width:48px;height:48px;display:flex;align-items:center;justify-content:center;flex:none">${ic(a, t.onShell)}</div>`)).join('');
    return `<div style="flex:none;min-height:56px;display:flex;align-items:center;padding:4px 4px 4px ${o.lead ? 4 : 16}px;background:${t.shell};color:${t.onShell}"> ${lead}<div style="flex:1;min-width:0;padding-left:${o.lead ? 4 : 0}px"><div style="font-size:18px;line-height:24px;font-weight:500;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${title}</div>${o.sub ? `<div style="font-size:12px;line-height:16px;color:${t.onShellVar};white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${o.sub}</div>` : ''}</div>${trail}</div>`;
  };
  K.body = (html, pad) => `<div style="flex:1;min-height:0;overflow:hidden;padding:${pad == null ? '8px 0' : pad}">${html}</div>`;
  /** Small grey caption above a group (PanelCaption, labelMedium) — never a kicker above a title. */
  K.caption = (text, opts) => `<div style="padding:${(opts && opts.pad) || '12px 16px 4px'};font-size:12px;line-height:16px;font-weight:500;color:${K.t.on2}">${text}</div>`;
  /** Menu row (MenuRow): 56 px, 24 px icon in a 40 px box, bodyLarge label, bodySmall subtitle, trailing html. */
  K.row = function (icon, label, sub, trailing, opts) {
    const o = opts || {}, t = K.t;
    const col = o.color || t.on;
    return `<div style="display:flex;align-items:center;min-height:${o.h || 56}px;padding:0 ${trailing ? 8 : 16}px 0 ${o.indent ? 40 : 16}px;${o.bg ? 'background:' + o.bg + ';' : ''}${o.sep ? 'border-top:1px solid ' + t.line + ';' : ''}">${icon ? `<div style="width:40px;flex:none;display:flex;align-items:center">${icon.startsWith('<') ? icon : ic(icon, o.iconColor || col)}</div>` : ''}<div style="flex:1;min-width:0;padding:6px 8px"><div style="font-size:16px;line-height:22px;color:${col};${o.bold ? 'font-weight:500;' : ''}">${label}</div>${sub ? `<div style="font-size:12px;line-height:16px;color:${t.on2}">${sub}</div>` : ''}</div>${trailing || ''}</div>`;
  };
  /** Switch (turquoise when on, ui/theme/Controls.kt). */
  K.sw = function (on) {
    const t = K.t;
    const tr = on ? t.acc : t.tile, bd = on ? t.acc : t.outline === '#B7C6CC' ? '#6F8790' : t.outline, th = on ? t.onAcc : (t.night ? '#A9BAC1' : '#506169');
    return `<div style="flex:none;width:52px;height:32px;margin:0 8px;border-radius:16px;background:${tr};border:2px solid ${bd};position:relative"><div style="position:absolute;top:50%;${on ? 'right:2px' : 'left:6px'};transform:translateY(-50%);width:${on ? 24 : 16}px;height:${on ? 24 : 16}px;border-radius:50%;background:${th}"></div></div>`;
  };
  K.chev = (c) => `<div style="padding:0 4px">${ic('keyboard_arrow_right', c || K.t.on2)}</div>`;
  K.expand = (open, c) => `<div style="padding:0 4px">${ic(open ? 'keyboard_arrow_up' : 'keyboard_arrow_down', c || K.t.on2)}</div>`;
  K.more = (c) => `<div style="width:40px;height:48px;display:flex;align-items:center;justify-content:center;flex:none">${ic('more_vert', c || K.t.on2)}</div>`;
  /** A 40 px round icon on the panel colour (StateIcon). */
  K.stateIcon = (name, opts) => { const o = opts || {}; return `<div style="flex:none;width:${o.s || 40}px;height:${o.s || 40}px;border-radius:50%;background:${o.bg || K.t.panel};display:flex;align-items:center;justify-content:center">${ic(name, o.c || K.t.onTile, o.is || 22)}</div>`; };
  /** State card (StateCard): tile colour, 14 dp corners, leading html, title, subtitle, trailing. */
  K.stateCard = function (lead, title, sub, trailing, opts) {
    const o = opts || {}, t = K.t;
    return `<div style="margin:${o.m || '4px 12px'};min-height:64px;padding:10px ${trailing ? 4 : 12}px 10px 10px;border-radius:14px;background:${o.bg || t.tile};display:flex;align-items:center;gap:12px;color:${t.on}">${lead || ''}<div style="flex:1;min-width:0"><div style="font-size:16px;line-height:22px;font-weight:500">${title}</div>${sub ? `<div style="font-size:12px;line-height:16px;color:${t.on2}">${sub}</div>` : ''}</div>${trailing || ''}</div>`;
  };
  /** Action tiles (ActionTiles): equal tiles 70 px high, icon over a labelMedium label. */
  K.tiles = function (items, opts) {
    const o = opts || {}, t = K.t;
    return `<div style="display:flex;gap:8px;padding:${o.pad || '4px 12px'}">${items.map((x) => `<div style="flex:1;min-width:0;min-height:${o.h || 70}px;border-radius:14px;background:${x[2] === 'on' ? t.secC : t.tile};display:flex;flex-direction:column;align-items:center;justify-content:center;gap:5px;padding:8px 4px;color:${x[2] === 'on' ? t.onSecC : t.onTile}">${ic(x[0], x[2] === 'on' ? t.onSecC : t.onTile)}<div style="font-size:12px;line-height:16px;font-weight:500;text-align:center">${x[1]}</div></div>`).join('')}</div>`;
  };
  /** Buttons (ui/theme/Controls.kt): filled (one per screen), outlined 1.5 dp, tonal, text; 12 dp corners. */
  K.btn = function (label, kind, opts) {
    const o = opts || {}, t = K.t, k = kind || 'filled';
    const st = {
      filled: `background:${t.pri};color:${t.onPri};`,
      outlined: `border:1.5px solid ${t.pri};color:${t.pri};`,
      tonal: `background:${t.priC};color:${t.onPriC};`,
      text: `color:${t.pri};`,
      danger: `background:${t.err};color:${t.night ? '#690005' : '#FFFFFF'};`,
      accent: `background:${t.acc};color:${t.onAcc};`,
    }[k];
    const fg = { filled: t.onPri, outlined: t.pri, tonal: t.onPriC, text: t.pri, danger: t.night ? '#690005' : '#FFFFFF', accent: t.onAcc }[k];
    return `<div style="${o.full ? 'display:flex;width:100%;' : 'display:inline-flex;'}flex:${o.flex || 'none'};height:${o.h || 40}px;padding:0 ${k === 'text' ? 12 : 20}px 0 ${o.icon ? 16 : k === 'text' ? 12 : 20}px;border-radius:12px;align-items:center;justify-content:center;gap:8px;font-size:14px;font-weight:500;white-space:nowrap;${st}${o.css || ''}">${o.icon ? ic(o.icon, fg, 18) : ''}${label}</div>`;
  };
  /** Extended FAB: 56 px, 14 dp corners, petrol. */
  K.fab = function (label, icon, opts) {
    const o = opts || {}, t = K.t;
    return `<div style="position:absolute;right:${o.right || 16}px;bottom:${o.bottom || 24}px;height:56px;border-radius:14px;background:${t.night ? t.priC : t.shell};color:${t.night ? t.onPriC : '#fff'};${K.SH2}display:flex;align-items:center;gap:10px;padding:0 ${label ? 20 : 16}px 0 16px;font-size:14px;font-weight:500">${ic(icon || 'add', t.night ? t.onPriC : '#fff')}${label || ''}</div>`;
  };
  /** Outlined text field (12 dp corners) with label, value, leading/trailing icons. */
  K.field = function (label, value, opts) {
    const o = opts || {}, t = K.t;
    return `<div style="position:relative;margin:${o.m || '8px 16px'};height:${o.h || 56}px;border:${o.focus ? 2 : 1}px solid ${o.focus ? t.pri : t.outline};border-radius:12px;display:flex;align-items:center;gap:12px;padding:0 12px 0 ${o.lead ? 12 : 16}px;background:${o.bg || 'transparent'}">${o.lead ? ic(o.lead, t.on2) : ''}<div style="flex:1;min-width:0;font-size:16px;color:${value ? t.on : t.on2};white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${value || label}</div>${o.trail ? ic(o.trail, t.on2) : ''}${value && label ? `<div style="position:absolute;left:12px;top:-9px;padding:0 4px;font-size:12px;line-height:16px;color:${o.focus ? t.pri : t.on2};background:${o.labelBg || t.bg}">${label}</div>` : ''}</div>`;
  };
  /** Search bar: tile-coloured, 28 px corners as in the « Traces » panel today. */
  K.searchBar = function (placeholder, opts) {
    const o = opts || {}, t = K.t;
    return `<div style="margin:${o.m || '8px 12px'};height:${o.h || 52}px;border-radius:${o.r || 26}px;background:${o.bg || t.tile};display:flex;align-items:center;gap:14px;padding:0 16px;color:${t.on2};font-size:16px">${ic('search', t.on)}<span style="flex:1;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${placeholder}</span>${o.trail ? ic(o.trail, t.on2) : ''}</div>`;
  };
  /** Filter / choice chip: 32 px, 12 dp corners; selected = secondary container with a check. */
  K.chip = function (label, sel, opts) {
    const o = opts || {}, t = K.t;
    return `<div style="flex:none;display:inline-flex;align-items:center;gap:6px;height:32px;padding:0 12px 0 ${sel || o.icon ? 8 : 12}px;border-radius:12px;${sel ? `background:${t.secC};color:${t.onSecC};` : `border:1px solid ${t.outline};color:${t.on};`}font-size:14px;font-weight:500;white-space:nowrap">${sel ? ic('check', t.onSecC, 18) : o.icon ? ic(o.icon, t.on2, 18) : ''}${label}</div>`;
  };
  /** Segmented buttons (Material 3): outlined, 40 px, selected segment in secondary container. */
  K.segmented = function (opts, idx, o2) {
    const t = K.t, o = o2 || {};
    return `<div style="margin:${o.m || '4px 12px'};display:flex;height:40px;border:1px solid ${t.outline};border-radius:${o.r || 20}px;overflow:hidden">${opts.map((x, k) => `<div style="flex:1;display:flex;align-items:center;justify-content:center;gap:4px;font-size:13.5px;font-weight:500;${k ? 'border-left:1px solid ' + t.outline + ';' : ''}${k === idx ? `background:${t.secC};color:${t.onSecC};` : `color:${t.on};`}">${k === idx && !o.noCheck ? ic('check', t.onSecC, 16) : ''}${x}</div>`).join('')}</div>`;
  };
  /** Grouped list: rows on the panel colour, 14 dp corners, hairline separators. */
  K.group = function (items, opts) {
    const o = opts || {}, t = K.t;
    return `<div style="margin:${o.m || '0 12px'};background:${o.bg || t.panel};border-radius:14px;overflow:hidden">${items.map((x, k) => `<div style="${k ? 'border-top:1px solid ' + t.line + ';' : ''}">${x}</div>`).join('')}</div>`;
  };
  /** Group header of a list: titleSmall in the primary colour, meta at the end, expand arrow. */
  K.groupHeader = function (title, meta, open, opts) {
    const o = opts || {}, t = K.t;
    return `<div style="display:flex;align-items:center;gap:8px;padding:${o.pad || '14px 12px 6px 16px'}"><div style="flex:1;min-width:0"><div style="font-size:14px;line-height:20px;font-weight:500;color:${t.night ? t.pri : t.shell}">${title}</div>${o.sub ? `<div style="font-size:12px;line-height:16px;color:${t.on2}">${o.sub}</div>` : ''}</div>${meta ? `<div style="font-size:12.5px;color:${t.on2}">${meta}</div>` : ''}${open === undefined ? '' : ic(open ? 'keyboard_arrow_up' : 'keyboard_arrow_down', t.on2, 20)}</div>`;
  };
  /** Map thumbnail cut from the real IGN map; v picks the place and a look (0 IGN, 1 OSM-ish, 2 ortho-ish, 3 slopes, 4 snow). */
  K.thumb = function (v, size, r) {
    const s = size || 48, i = v || 0;
    const looks = ['', 'filter:saturate(.55) hue-rotate(-20deg) brightness(1.08);', 'filter:sepia(.5) saturate(1.6) hue-rotate(40deg) brightness(.72) contrast(1.15);', 'filter:hue-rotate(250deg) saturate(1.4);', 'filter:grayscale(1) brightness(1.25) contrast(.9);'];
    const fr = [[0.2, 0.15], [0.7, 0.55], [0.1, 0.75], [0.55, 0.3], [0.35, 0.9], [0.9, 0.05]][i % 6];
    const f = 0.5 * s / 48, iw = 360 * f, ih = 760 * f;
    if (!MAP) return `<div style="flex:none;width:${s}px;height:${s}px;border-radius:${r == null ? 8 : r}px;background:#DCE7C3"></div>`;
    return `<div style="flex:none;width:${s}px;height:${s}px;border-radius:${r == null ? 8 : r}px;overflow:hidden;position:relative"><img alt="" src="${MAP}" style="position:absolute;left:${(-fr[0] * (iw - s)).toFixed(1)}px;top:${(-fr[1] * (ih - s)).toFixed(1)}px;width:${iw}px;height:${ih}px;max-width:none;${looks[i % 5]}"></div>`;
  };
  /** Linear progress (track in outline variant, fill in primary or accent). */
  K.progress = (p, opts) => { const o = opts || {}, t = K.t; return `<div style="height:${o.h || 6}px;border-radius:3px;background:${o.track || t.line};overflow:hidden;margin:${o.m || '0'}"><div style="width:${Math.round(p * 100)}%;height:100%;border-radius:3px;background:${o.c || t.pri}"></div></div>`; };
  /** A pill badge (« Affichée »): secondary container. kind 'warn' | 'err' | 'neutral'. */
  K.badge = function (text, kind) {
    const t = K.t;
    const c = { warn: [t.terC, t.onTerC], err: [t.errC, t.onErrC], neutral: [t.tile, t.onTile] }[kind] || [t.secC, t.onSecC];
    return `<span style="display:inline-flex;align-items:center;height:22px;padding:0 10px;border-radius:11px;background:${c[0]};color:${c[1]};font-size:12px;font-weight:500;white-space:nowrap">${text}</span>`;
  };
  K.divider = (m) => `<div style="height:1px;background:${K.t.line};margin:${m || '6px 0'}"></div>`;
  K.scrim = () => `<div style="position:absolute;inset:0;background:${K.t.scrim}"></div>`;
  /** Dialog (18 dp corners): title, body html, actions (text buttons by default). */
  K.dialog = function (title, body, actions, opts) {
    const o = opts || {}, t = K.t;
    return `${o.noScrim ? '' : K.scrim()}<div style="position:absolute;left:${o.x || 24}px;right:${o.x || 24}px;top:${o.top || 170}px;background:${t.night ? t.scHigh : t.panel};border-radius:18px;${K.SH3}padding:24px 24px 16px;color:${t.on}">${o.icon ? `<div style="display:flex;justify-content:center;margin-bottom:12px">${ic(o.icon, t.night ? t.pri : t.shell)}</div>` : ''}<div style="font-size:22px;line-height:28px;margin-bottom:14px;${o.icon ? 'text-align:center;' : ''}">${title}</div><div style="font-size:14px;line-height:20px;color:${t.on2}">${body}</div><div style="display:flex;justify-content:flex-end;gap:8px;margin-top:20px">${(actions || []).join('')}</div></div>`;
  };
  /** Bottom sheet: 18 dp top corners, drag handle, content. */
  K.sheet = function (html, opts) {
    const o = opts || {}, t = K.t;
    return `${o.noScrim ? '' : K.scrim()}<div style="position:absolute;left:0;right:0;bottom:0;${o.top != null ? 'top:' + o.top + 'px;' : ''}background:${t.night ? t.scLow : t.panel};border-radius:18px 18px 0 0;${K.SH3}overflow:hidden;color:${t.on};padding-bottom:16px"><div style="display:flex;justify-content:center;padding:10px 0 6px"><div style="width:32px;height:4px;border-radius:2px;background:${t.outline}"></div></div>${html}</div>`;
  };
  /** Dropdown menu (12 dp corners): items [icon, label, sub?]; at x,y with width w. */
  K.menu = function (items, x, y, w) {
    const t = K.t;
    return `<div style="${K.at(x, y, `width:${w || 220}px;background:${t.night ? t.scHigh : t.panel};border-radius:12px;${K.SH3}padding:8px 0;color:${t.on}`)}">${items.map((it) => (it === '-' ? K.divider('8px 0') : `<div style="min-height:48px;display:flex;align-items:center;gap:12px;padding:0 16px">${it[0] ? ic(it[0], t.on2) : ''}<div style="flex:1;min-width:0"><div style="font-size:14px;line-height:20px">${it[1]}</div>${it[2] ? `<div style="font-size:12px;line-height:16px;color:${t.on2}">${it[2]}</div>` : ''}</div></div>`)).join('')}</div>`;
  };
  K.snackbar = (text, action, bottom) => { const t = K.t; return `<div style="position:absolute;left:12px;right:12px;bottom:${bottom || 24}px;min-height:48px;border-radius:12px;background:${t.invSurf};color:${t.invOn};${K.SH2}display:flex;align-items:center;padding:6px 8px 6px 16px;font-size:14px"><span style="flex:1">${text}</span>${action ? `<span style="color:${t.invPri};font-weight:500;padding:0 8px">${action}</span>` : ''}</div>`; };
  /** Number + small label block (statistics). */
  K.stat = (v, l, opts) => { const o = opts || {}, t = K.t; return `<div style="flex:1;min-width:0;${o.css || ''}"><div style="font-size:${o.size || 18}px;line-height:1.2;font-weight:500;font-variant-numeric:tabular-nums;color:${o.c || t.on};white-space:nowrap">${v}</div><div style="font-size:12px;line-height:16px;color:${t.on2};white-space:nowrap">${l}</div></div>`; };
  /** Simple elevation profile (svg). */
  K.profile = function (w, h, opts) {
    const o = opts || {}, t = K.t;
    const pts = o.pts || [0.15, 0.2, 0.32, 0.3, 0.45, 0.62, 0.58, 0.74, 0.9, 0.82, 0.7, 0.55, 0.5, 0.38, 0.3, 0.22];
    const step = w / (pts.length - 1);
    const d = pts.map((p, i) => `${i ? 'L' : 'M'}${(i * step).toFixed(1)} ${(h - p * (h - 6) - 2).toFixed(1)}`).join(' ');
    return `<svg width="${w}" height="${h}" style="display:block"><path d="${d} L${w} ${h} L0 ${h}Z" fill="${o.fill || (t.night ? 'rgba(92,201,194,.22)' : 'rgba(20,145,140,.16)')}"/><path d="${d}" fill="none" stroke="${o.c || t.acc}" stroke-width="2"/></svg>`;
  };
  /** A track drawn over the map (svg polyline), colour c. */
  K.trackLine = function (c, opts) {
    const o = opts || {};
    const d = o.d || 'M70 610 C110 560 150 560 170 500 S230 420 220 360 S260 260 300 230';
    return `<svg width="360" height="760" style="position:absolute;left:0;top:0;pointer-events:none"><path d="${d}" fill="none" stroke="#fff" stroke-width="${(o.w || 5) + 3}" stroke-linecap="round" opacity=".9"/><path d="${d}" fill="none" stroke="${c || '#E53935'}" stroke-width="${o.w || 5}" stroke-linecap="round"/></svg>`;
  };

  /* ---------- Page: switcher, phones, night, pick ---------- */
  let CFG = null, cur = null, night = false;
  function toast(msg) {
    let el = document.getElementById('k-toast');
    if (!el) { el = document.createElement('div'); el.id = 'k-toast'; el.className = 'k-toast'; el.setAttribute('role', 'status'); document.body.appendChild(el); }
    el.textContent = msg; el.classList.add('on'); clearTimeout(el._t); el._t = setTimeout(() => el.classList.remove('on'), 4200);
  }
  K.pick = function (key) {
    const v = CFG.variants[key];
    const text = `${CFG.pickLabel} : je choisis la variante ${v.name}.`;
    // Noted for the summary page (same origin), which stores it with the others.
    try {
      const all = JSON.parse(localStorage.getItem('p29-choices') || '{}');
      all[CFG.step.toLowerCase().replace('.', '-')] = { key, name: v.name, step: CFG.step, at: new Date().toISOString() };
      localStorage.setItem('p29-choices', JSON.stringify(all));
    } catch (e) { /* storage off */ }
    document.querySelectorAll('#k-pick button[data-p]').forEach((b) => b.setAttribute('aria-pressed', b.dataset.p === key ? 'true' : 'false'));
    try { window.parent && window.parent !== window && window.parent.postMessage({ type: 'p29-pick', step: CFG.step, key, name: v.name, text }, '*'); } catch (e) { /* no parent */ }
    if (typeof window.sendPrompt === 'function') { window.sendPrompt(text); return; }
    const done = () => toast(`Choix noté et copié : « ${text} » Revenez à la page de choix, ou collez-le dans la conversation.`);
    try { navigator.clipboard.writeText(text).then(done, () => toast(`Choix noté : « ${text} » Revenez à la page de choix, ou écrivez-le dans la conversation.`)); } catch (e) { toast(`Choix noté : « ${text} »`); }
  };
  function render() {
    K.t = night ? DARK : LIGHT;
    const v = CFG.variants[cur];
    CFG.screens.forEach((s) => {
      const el = document.getElementById('k-scr-' + s.id), cap = document.getElementById('k-cap-' + s.id);
      const fn = v.screens[s.id];
      try { el.innerHTML = fn ? fn(K.t) : `<div style="position:absolute;inset:0;display:flex;align-items:center;justify-content:center;padding:24px;text-align:center;background:${K.t.bg};color:${K.t.on2};font-size:15px">Inchangé dans cette variante</div>`; } catch (e) { console.error('KIT-RENDER-ERROR ' + cur + '/' + s.id + ': ' + e.message); el.innerHTML = `<div style="padding:20px;color:#c00">Erreur : ${esc(e.message)}</div>`; }
      cap.innerHTML = (v.caps && v.caps[s.id]) || s.cap;
    });
    document.getElementById('k-note').innerHTML = v.note;
    document.querySelectorAll('#k-sw button[data-k]').forEach((b) => b.setAttribute('aria-pressed', b.dataset.k === cur ? 'true' : 'false'));
    document.querySelectorAll('#k-sw button[data-n]').forEach((b) => b.setAttribute('aria-pressed', (b.dataset.n === '1') === night ? 'true' : 'false'));
    try { history.replaceState(null, '', `#${cur}${night ? '-nuit' : ''}`); } catch (e) { /* file:// or sandbox */ }
    window.KIT_READY = true;
  }
  K.show = (k, n) => { if (k) cur = k; if (n !== undefined) night = !!n; render(); };
  /** cfg: {step, pickLabel, mount (element id), screens:[{id,cap}], variants:{cur,A..E:{name,note,caps?,screens:{id:fn}}}, start} */
  K.page = function (cfg) {
    CFG = cfg;
    const root = document.getElementById(cfg.mount || 'k-root');
    const keys = Object.keys(cfg.variants);
    root.innerHTML = `<div class="k-sw" id="k-sw" role="group" aria-label="Variante">${keys.map((k) => `<button type="button" data-k="${k}">${cfg.variants[k].name}</button>`).join('')}<span class="k-sep"></span><button type="button" data-n="0">Jour</button><button type="button" data-n="1">Nuit</button></div><div class="k-grid">${cfg.screens.map((s) => `<div><div class="k-ph"><div class="k-in" id="k-scr-${s.id}"></div></div><div class="k-cap" id="k-cap-${s.id}"></div></div>`).join('')}</div><div class="k-note" id="k-note"></div><div class="k-pick" id="k-pick">${keys.filter((k) => k !== 'cur').map((k) => `<button type="button" data-p="${k}">Je choisis ${cfg.variants[k].name}</button>`).join('')}</div>`;
    root.querySelectorAll('button[data-k]').forEach((b) => b.addEventListener('click', () => K.show(b.dataset.k)));
    root.querySelectorAll('button[data-n]').forEach((b) => b.addEventListener('click', () => K.show(null, b.dataset.n === '1')));
    root.querySelectorAll('button[data-p]').forEach((b) => b.addEventListener('click', () => K.pick(b.dataset.p)));
    const m = /^#(?:v=)?([A-Za-z]+)/.exec(location.hash), n = /nuit|n=1/.test(location.hash);
    cur = m && cfg.variants[m[1]] ? m[1] : cfg.start || 'A';
    night = n;
    render();
  };
  window.K = K;
})();

