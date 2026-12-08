(function () {
  // ---------- icons: Material (24) and two of ToolMap's own drawables (tower, animal) ----------
  const P = {
    close: "M19 6.41 17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z",
    back: "M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z",
    share: "M18 16.08c-.76 0-1.44.3-1.96.77L8.91 12.7c.05-.23.09-.46.09-.7s-.04-.47-.09-.7l7.05-4.11c.54.5 1.25.81 2.04.81 1.66 0 3-1.34 3-3s-1.34-3-3-3-3 1.34-3 3c0 .24.04.47.09.7L8.04 9.81C7.5 9.31 6.79 9 6 9c-1.66 0-3 1.34-3 3s1.34 3 3 3c.79 0 1.5-.31 2.04-.81l7.12 4.16c-.05.21-.08.43-.08.65 0 1.61 1.31 2.92 2.92 2.92 1.61 0 2.92-1.31 2.92-2.92s-1.31-2.92-2.92-2.92z",
    bookadd: "M21 7h-2v2h-2V7h-2V5h2V3h2v2h2v2zm-2 14-7-3-7 3V5c0-1.1.9-2 2-2h7a5.002 5.002 0 0 0 5 7.9V21z",
    help: "M11 18h2v-2h-2v2zm1-16C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8zm0-14c-2.21 0-4 1.79-4 4h2c0-1.1.9-2 2-2s2 .9 2 2c0 2-3 1.75-3 5h2c0-2.25 3-2.5 3-5 0-2.21-1.79-4-4-4z",
    grip: "M11 18c0 1.1-.9 2-2 2s-2-.9-2-2 .9-2 2-2 2 .9 2 2zm-2-8c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm0-6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm6 4c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2zm0 2c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm0 6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z",
    more: "M16.59 8.59 12 13.17 7.41 8.59 6 10l6 6 6-6z",
    less: "m12 8-6 6 1.41 1.41L12 10.83l4.59 4.58L18 14z",
    chev: "M10 6 8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z",
    drop: "m7 10 5 5 5-5z",
    eye: "M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z",
    map: "m20.5 3-.16.03L15 5.1 9 3 3.36 4.9c-.21.07-.36.25-.36.48V20.5c0 .28.22.5.5.5l.16-.03L9 18.9l6 2.1 5.64-1.9c.21-.07.36-.25.36-.48V3.5c0-.28-.22-.5-.5-.5zM15 19l-6-2.11V5l6 2.11V19z",
    layers: "m11.99 18.54-7.37-5.73L3 14.07l9 7 9-7-1.63-1.27-7.38 5.74zM12 16l7.36-5.73L21 9l-9-7-9 7 1.63 1.27L12 16z",
    cloudoff: "M19.35 10.04A7.49 7.49 0 0 0 12 4c-1.48 0-2.85.43-4.01 1.17l1.46 1.46A5.497 5.497 0 0 1 17.5 11.5v.5H19c1.66 0 3 1.34 3 3 0 1.13-.64 2.11-1.56 2.62l1.45 1.45C23.16 18.16 24 16.68 24 15c0-2.64-2.05-4.78-4.65-4.96zM3 5.27l2.75 2.74C2.56 8.15 0 10.77 0 14c0 3.31 2.69 6 6 6h11.73l2 2L21 20.73 4.27 4 3 5.27zM7.73 10l8 8H6c-2.21 0-4-1.79-4-4s1.79-4 4-4h1.73z",
    tune: "M3 17v2h6v-2H3zM3 5v2h10V5H3zm10 16v-2h8v-2h-8v-2h-2v6h2zM7 9v2H3v2h4v2h2V9H7zm14 4v-2H11v2h10zm-6-4h2V7h4V5h-4V3h-2v6z",
    palette: "M12 3a9 9 0 0 0 0 18c.83 0 1.5-.67 1.5-1.5 0-.39-.15-.74-.39-1.01-.23-.26-.38-.61-.38-.99 0-.83.67-1.5 1.5-1.5H16c2.76 0 5-2.24 5-5 0-4.42-4.03-8-9-8zm-5.5 9c-.83 0-1.5-.67-1.5-1.5S5.67 9 6.5 9 8 9.67 8 10.5 7.33 12 6.5 12zm3-4C8.67 8 8 7.33 8 6.5S8.67 5 9.5 5s1.5.67 1.5 1.5S10.33 8 9.5 8zm5 0c-.83 0-1.5-.67-1.5-1.5S13.67 5 14.5 5s1.5.67 1.5 1.5S15.33 8 14.5 8zm3 4c-.83 0-1.5-.67-1.5-1.5S16.67 9 17.5 9s1.5.67 1.5 1.5-.67 1.5-1.5 1.5z",
    up: "M4 12l1.41 1.41L11 7.83V20h2V7.83l5.58 5.59L20 12l-8-8-8 8z",
    down: "m20 12-1.41-1.41L13 16.17V4h-2v12.17l-5.58-5.59L4 12l8 8 8-8z",
    vert: "M12 8c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2zm0 2c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm0 6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z",
    add: "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z",
    remove: "M19 13H5v-2h14v2z",
    mount: "m14 6-3.75 5 2.85 3.8-1.6 1.2C9.81 13.75 7 10 7 10l-6 8h22L14 6z",
    flag: "M14.4 6 14 4H5v17h2v-7h5.6l.4 2h7V6z",
    loc: "M12 8c-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4-1.79-4-4-4zm8.94 3A8.994 8.994 0 0 0 13 3.06V1h-2v2.06A8.994 8.994 0 0 0 3.06 11H1v2h2.06A8.994 8.994 0 0 0 11 20.94V23h2v-2.06A8.994 8.994 0 0 0 20.94 13H23v-2h-2.06zM12 19c-3.87 0-7-3.13-7-7s3.13-7 7-7 7 3.13 7 7-3.13 7-7 7z",
    batt: "M15.67 4H14V2h-4v2H8.33C7.6 4 7 4.6 7 5.33v15.33C7 21.4 7.6 22 8.33 22h7.33c.74 0 1.34-.6 1.34-1.33V5.33C17 4.6 16.4 4 15.67 4z",
    sig: "M2 22h20V2z",
    search: "M15.5 14h-.79l-.28-.27A6.471 6.471 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z",
    check: "M9 16.17 4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z",
    place: "M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5a2.5 2.5 0 0 1 0-5 2.5 2.5 0 0 1 0 5z",
    target: "M12 2C6.49 2 2 6.49 2 12s4.49 10 10 10 10-4.49 10-10S17.51 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8zm3-8c0 1.66-1.34 3-3 3s-3-1.34-3-3 1.34-3 3-3 3 1.34 3 3z",
    addloc: "M13 7h-2v3H8v2h3v3h2v-3h3v-2h-3V7zm-1-5C8.14 2 5 5.14 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.86-3.14-7-7-7zm0 17.17C9.29 15.99 7 12.33 7 9c0-2.76 2.24-5 5-5s5 2.24 5 5c0 3.33-2.29 6.99-5 10.17z",
    ruler: "M21 6H3c-1.1 0-2 .9-2 2v8c0 1.1.9 2 2 2h18c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2zm0 10H3V8h2v4h2V8h2v4h2V8h2v4h2V8h2v4h2V8h2v8z",
    copy: "M16 1H4c-1.1 0-2 .9-2 2v14h2V3h12V1zm3 4H8c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h11c1.1 0 2-.9 2-2V7c0-1.1-.9-2-2-2zm0 16H8V7h11v14z",
    open: "M19 19H5V5h7V3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14c1.1 0 2-.9 2-2v-7h-2v7zM14 3v2h3.59l-9.83 9.83 1.41 1.41L19 6.41V10h2V3h-7z",
    nearme: "M21 3 3 10.53v.98l6.84 2.65L12.48 21h.98L21 3z",
    warn: "M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z",
    info: "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z",
    undo: "M12.5 8c-2.65 0-5.05.99-6.9 2.6L2 7v9h9l-3.62-3.62c1.39-1.16 3.16-1.88 5.12-1.88 3.54 0 6.55 2.31 7.6 5.5l2.37-.78C21.08 11.03 17.15 8 12.5 8z",
    redo: "M18.4 10.6C16.55 8.99 14.15 8 11.5 8c-4.65 0-8.58 3.03-9.96 7.22L3.9 16c1.05-3.19 4.05-5.5 7.6-5.5 1.95 0 3.73.72 5.12 1.88L13 16h9V7l-3.6 3.6z",
    route: "M19 15.18V7c0-2.21-1.79-4-4-4s-4 1.79-4 4v10c0 1.1-.9 2-2 2s-2-.9-2-2V8.82C8.16 8.4 9 7.3 9 6c0-1.66-1.34-3-3-3S3 4.34 3 6c0 1.3.84 2.4 2 2.82V17c0 2.21 1.79 4 4 4s4-1.79 4-4V7c0-1.1.9-2 2-2s2 .9 2 2v8.18A2.996 2.996 0 0 0 18 21c1.66 0 3-1.34 3-3 0-1.3-.84-2.4-2-2.82z",
    dl: "M5 20h14v-2H5v2zM19 9h-4V3H9v6H5l7 7 7-7z",
    phone: "M15.5 1h-8A2.5 2.5 0 0 0 5 3.5v17A2.5 2.5 0 0 0 7.5 23h8a2.5 2.5 0 0 0 2.5-2.5v-17A2.5 2.5 0 0 0 15.5 1zm-4 21c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zm4.5-4H7V4h9v14z",
    calc: "M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-5.97 4.06L14.09 6l1.41 1.41L16.91 6l1.06 1.06-1.41 1.41 1.41 1.41-1.06 1.06-1.41-1.4-1.41 1.41-1.06-1.06 1.41-1.41-1.41-1.42zm-6.78.66h5v1.5h-5v-1.5zM11.5 16h-2v2H8v-2H6v-1.5h2v-2h1.5v2h2V16zm6.5 1.25h-5v-1.5h5v1.5zm0-2.5h-5v-1.5h5v1.5z",
    people: "M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z",
    bell: "M12 22c1.1 0 2-.9 2-2h-4c0 1.1.89 2 2 2zm6-6v-5c0-3.07-1.64-5.64-4.5-6.32V4c0-.83-.67-1.5-1.5-1.5s-1.5.67-1.5 1.5v.68C7.63 5.36 6 7.92 6 11v5l-2 2v1h16v-1l-2-2z",
    refresh: "M17.65 6.35A7.958 7.958 0 0 0 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08A5.99 5.99 0 0 1 12 18c-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z"
  };
  // ToolMap drawables (app/src/main/res/drawable): ic_wp_tower_communication (15 x 15), ic_wp_animal (24 x 24), ic_wp_peak (15 x 15).
  const OWN = {
    tower: ["0 0 15 15", "M10 3.15L10 4.5C10 5 9 5 9 4.5C9 4.5 9 3 9 3C9 3 8 3 8 3C8 3 8.5 14.5 8.5 14.5C8.5 15 6.5 15 6.5 14.5C6.5 14.5 7 3 7 3C7 3 6 3 6 3C6 3 6 4.5 6 4.5C6 5 5 5 5 4.5L5 3.15L4 3.5L4 5.5C4 6 3 6 3 5.5C3 5.5 3 1.5 3 1.5C3 1 4 1 4 1.5C4 1.5 4 2.5 4 2.5L5 2.15C5 2.15 5 0.5 5 0.5C5 0 6 0 6 0.5C6 0.5 6 2 6 2C6 2 7 2 7 2C7 2 7 1 7 1C7 0.5 8 0.5 8 1C8 1 8 2 8 2C8 2 9 2 9 2C9 0.5 9 0.5 9 0.5C9 0 10 0 10 0.5C10 0.5 10 2.15 10 2.15L11 2.5C11 2.5 11 1.5 11 1.5C11 1 12 1 12 1.5C12 1.5 12 5.5 12 5.5C12 6 11 6 11 5.5L11 3.5L10 3.15z"],
    animal: ["0 0 24 24", "M8.35,3C9.53,2.83 10.78,4.12 11.14,5.9C11.5,7.67 10.85,9.25 9.67,9.43C8.5,9.61 7.24,8.32 6.87,6.54C6.5,4.77 7.17,3.19 8.35,3M15.5,3C16.69,3.19 17.35,4.77 17,6.54C16.62,8.32 15.37,9.61 14.19,9.43C13,9.25 12.35,7.67 12.72,5.9C13.08,4.12 14.33,2.83 15.5,3M3,7.6C4.14,7.11 5.69,8 6.5,9.55C7.26,11.13 7,12.79 5.87,13.28C4.74,13.77 3.2,12.89 2.41,11.32C1.62,9.75 1.9,8.08 3,7.6M21,7.6C22.1,8.08 22.38,9.75 21.59,11.32C20.8,12.89 19.26,13.77 18.13,13.28C17,12.79 16.74,11.13 17.5,9.55C18.31,8 19.86,7.11 21,7.6M19.33,18.38C19.37,19.32 18.65,20.36 17.79,20.75C16,21.57 13.88,19.87 11.89,19.87C9.9,19.87 7.76,21.64 6,20.75C5,20.26 4.31,18.96 4.44,17.88C4.62,16.39 6.41,15.59 7.47,14.5C8.88,13.09 9.88,10.44 11.89,10.44C13.89,10.44 14.95,13.05 16.3,14.5C17.41,15.72 19.26,16.75 19.33,18.38Z"],
    peak: ["0 0 15 15", "m7.5 1c-.3 0-.4.2-.6.4l-5.8 9.5c-.1.1-.1.3-.1.4 0 .5.4.7.7.7h11.6c.4 0 .7-.2.7-.7 0-.2 0-.2-.1-.4l-5.7-9.5c-.2-.2-.4-.4-.7-.4zm0 1.5 3.3 5.5h-.8l-1.5-1.5-1 1.5-1-1.5-1.5 1.5h-.9z"]
  };
  const ic = (n, cls) => OWN[n]
    ? `<svg class="i${cls ? " " + cls : ""}" viewBox="${OWN[n][0]}" aria-hidden="true"><path d="${OWN[n][1]}"/></svg>`
    : `<svg class="i${cls ? " " + cls : ""}" viewBox="0 0 24 24" aria-hidden="true"><path d="${P[n]}"/></svg>`;

  // ---------- data from the build (real antennas, real zones, computed levels) ----------
  const R = D.reseau || {}, Q = D.quietude || {}, DT = D.dates || {};
  const img = (f) => `assets/${f}`;
  const CLS = D.palettes || {};
  const sw4 = (pal) => `<span class="sw4">${(CLS[pal] || []).map((c) => `<i style="background:${c}"></i>`).join("")}</span>`;
  const hatch = (c) => `repeating-linear-gradient(135deg, ${c} 0 2px, transparent 2px 5px)`;
  const swatches = (pal, labels) => `<div class="swl">${(CLS[pal] || []).map((c, k) => `<span><i style="background:${c}${k === 3 && pal !== "B" ? ";background:" + hatch(c) + ",#fff" : ""}"></i>${labels[k]}</span>`).join("")}</div>`;

  // ---------- building blocks ----------
  const status = () => `<div class="status"><span>9:41</span><span style="display:flex;gap:4px">${ic("sig", "s16")}${ic("batt", "s16")}</span></div>`;
  const nav = (on = "Cartes") => `<div class="nav">${[["mount", "Menu"], ["map", "Cartes"], ["flag", "Traces"], ["loc", "Position"]].map(([i, l]) => `<div class="${l === on ? "on" : ""}"><span class="np">${ic(i)}</span>${l}</div>`).join("")}</div>`;
  const infobox = (w) => `<div class="infobox">${ic("map", "s20")}<div><div>${w.scale} · ${w.zoom}/18</div><div style="display:flex;align-items:flex-end;gap:6px">${w.bar}<span class="sb" style="width:${w.barPx}px"></span></div></div></div>`;
  const zooms = (bottom) => `<div class="zoomb" style="bottom:${bottom + 52}px">${ic("add")}</div><div class="zoomb" style="bottom:${bottom}px">${ic("remove")}</div>`;
  const ring = (x = 180, y = 380) => `<div class="ring" style="left:${x}px;top:${y}px"></div>`;
  const map = (win, layers = [], svg = "", shift = 0) => `<div class="map" style="background-image:url('${img(win.fond)}')${shift ? `;transform:translateY(${-shift}px)` : ""}">${layers.map((l) => `<img class="ov" src="${img(l.src)}" style="opacity:${l.op == null ? 1 : l.op}" alt="">`).join("")}${svg ? `<svg class="vec" viewBox="0 0 360 760">${svg}</svg>` : ""}</div>`;
  const band = (title, sub, icons, left) => `<div class="pband${left ? " l" : ""}">${left ? `<span class="ib">${ic(left)}</span>` : ""}<span class="t">${title}${sub ? `<span class="st">${sub}</span>` : ""}</span>${icons.map((n) => `<span class="ib">${ic(n)}</span>`).join("")}</div>`;
  const panel = (top, inner, bottom = 87) => `<div class="panel" style="top:${top}px;bottom:${bottom}px">${inner}</div>`;
  const phone = (inner) => `<div class="ph"><div class="in">${inner}</div></div>`;
  const tagOf = (t) => t ? `<span class="${t[0]}">${t[1]}</span>` : "";
  const shot = (png, tag, inner, cap) => `<figure class="shot" data-png="${png}"><div class="ftag">${tagOf(tag)}<span class="fn">${png}.png</span></div>${phone(inner)}<figcaption>${cap}</figcaption></figure>`;
  const actual = (png, file, cap) => shot(png, ["cur", "Actuel"], `<img class="shotimg" src="${img(file)}" alt="">`, cap);
  const eye = (on) => `<span class="eye${on ? " on" : ""}">${ic("eye")}</span>`;
  const swc = (on) => `<span class="sw${on ? " on" : ""}"></span>`;
  const lrow = (icon, t1, t2, right) => `<div class="lrow">${icon ? `<span class="ic">${ic(icon)}</span>` : ""}<div class="l"><div class="t1">${t1}</div>${t2 ? `<div class="t2">${t2}</div>` : ""}</div>${right != null ? right : `<span class="ic">${ic("chev")}</span>`}</div>`;
  const ddb = (k, v) => `<div class="ddb" style="flex:1"><span class="v">${v}</span>${ic("drop", "s20")}</div>`;
  const legend = (bottom, lines) => `<div class="legend" style="bottom:${bottom}px">${lines.map((l) => `<div class="lg"><span class="lt">${l[0]}</span>${l[1]}</div>`).join("")}</div>`;

  // vector helpers (coordinates already in phone CSS px)
  const antennas = (list, op, z) => (list || []).map((a) => {
    const has = !op || op === "tous" || (a.ops || []).includes(op);
    const c = has ? "#163a4a" : "#8a9aa1";
    return `<g transform="translate(${a.x.toFixed(1)},${a.y.toFixed(1)})"><circle r="11" fill="#fff" stroke="${c}" stroke-width="1.5" opacity=".95"/><svg x="-8" y="-8" width="16" height="16" viewBox="0 0 15 15"><path d="${OWN.tower[1]}" fill="${c}"/></svg></g>`;
  }).join("");
  const zonesSvg = (zones, mode) => (zones || []).map((zn) => {
    if (zn.reg) return `<path d="${zn.d}" fill="url(#hreg)" stroke="#7b3fa0" stroke-width="2" fill-rule="evenodd"/>`;
    if (zn.active || mode === "C") return `<path d="${zn.d}" fill="rgba(67,160,71,.22)" stroke="#2e7d32" stroke-width="2" fill-rule="evenodd"/><path d="${zn.d}" fill="url(#hdots)" fill-rule="evenodd"/>`;
    if (mode === "B") return "";
    return `<path d="${zn.d}" fill="none" stroke="#6d7b80" stroke-width="1.6" stroke-dasharray="5 4" fill-rule="evenodd"/>`;
  }).join("");
  const defs = `<defs><pattern id="hdots" width="9" height="9" patternUnits="userSpaceOnUse"><circle cx="4.5" cy="4.5" r="1.6" fill="#2e7d32"/></pattern><pattern id="hreg" width="8" height="8" patternUnits="userSpaceOnUse" patternTransform="rotate(45)"><rect width="8" height="8" fill="rgba(123,63,160,.10)"/><rect width="2" height="8" fill="rgba(123,63,160,.55)"/></pattern></defs>`;
  const me = (p) => p ? `<circle cx="${p.x}" cy="${p.y}" r="16" fill="rgba(30,136,229,.18)"/><circle cx="${p.x}" cy="${p.y}" r="7.5" fill="#1e88e5" stroke="#fff" stroke-width="2.5"/>` : "";

  // ---------- the windows of the examples ----------
  const W = R.win || { fond: "", scale: "1:25 000", zoom: 13, bar: "1 km", barPx: 56 };
  const WQ = Q.win || W;
  const opName = { sfr: "SFR", orange: "Orange", bouygues: "Bouygues Telecom", free: "Free", tous: "Tous les réseaux" };

  // ======================================================================================================
  // 1. Today
  const b1 = [
    actual("01-actuel-cartes-disponibles", "00-actuel-cartes-disponibles-calques.png", "<b>Cartes disponibles ▸ Calques</b> : les calques se rangent par fournisseur. Rendu du test <code>AvailableMapsRenderTest</code>, version 0.4.293."),
    actual("01-actuel-cartes-et-calques", "00-actuel-cartes-et-calques.png", "<b>Cartes et calques</b> : la pile, du dessus vers le dessous. Rendu de <code>MapsPanelRenderTest</code> (carte vide sous le panneau)."),
    actual("01-actuel-fiche-du-calque", "00-actuel-fiche-du-calque.png", "<b>Fiche d'un calque</b> (P34) : état, opacité, conditions, couleurs, ordre, Plus. Rendu de <code>MapsPanelRenderTest</code>."),
    actual("01-actuel-enregistrer-une-zone", "00-actuel-enregistrer-une-zone.png", "<b>Enregistrer une zone</b> : poids, zoom maximal, une ligne par carte. Rendu de <code>OfflineRenderTest</code>.")
  ];

  // 2. Where they are added (Q8) and one or two layers (Q1, variant B)
  const availPage = (rows3) => `${status()}<div class="tb"><span class="ib">${ic("back")}</span><span class="t">Cartes disponibles<span class="st">Fond : IGN Cartes · ${rows3 ? 4 : 3} calques</span></span><span class="ib">${ic("search")}</span><span class="ib">${ic("vert")}</span></div>
    <div class="page"><div class="seg" style="margin:14px 16px 4px;height:40px"><div>Fonds de carte</div><div class="on">${ic("check", "s18")}Calques</div></div>
    <div class="ghead"><div class="l"><div class="t1">France · Cartes officielles IGN</div><div class="t2">© IGN · data.geopf.fr</div></div><span style="color:var(--on-v)">${ic("less", "s20")}</span></div>
    <div class="mcard"><span class="tl">${ic("layers")}</span><div class="l"><div class="n">IGN Pentes (montagne)</div><div class="s">Zooms 1 à 16</div></div>${swc(true)}<span class="ib" style="color:var(--on-v)">${ic("vert")}</span></div>
    <div class="ghead"><div class="l"><div class="t1">Données ouvertes</div><div class="t2">ANFR · ARCEP · Biodiv'Sports · dessinées par ToolMap</div></div><span style="color:var(--on-v)">${ic("less", "s20")}</span></div>
    ${rows3 ? `<div class="mcard"><span class="tl">${ic("tower")}</span><div class="l"><div class="n">Réseau mobile calculé<span class="new">nouveau</span></div><div class="s">Antennes ANFR et relief</div></div>${swc(true)}<span class="ib" style="color:var(--on-v)">${ic("vert")}</span></div>
    <div class="mcard"><span class="tl">${ic("map")}</span><div class="l"><div class="n">Couverture ARCEP<span class="new">nouveau</span></div><div class="s">Cartes des opérateurs</div></div>${swc(false)}<span class="ib" style="color:var(--on-v)">${ic("vert")}</span></div>`
    : `<div class="mcard"><span class="tl">${ic("tower")}</span><div class="l"><div class="n">Réseau mobile<span class="new">nouveau</span></div><div class="s">Calculé (antennes ANFR) ou carte ARCEP</div></div>${swc(true)}<span class="ib" style="color:var(--on-v)">${ic("vert")}</span></div>`}
    <div class="mcard"><span class="tl">${ic("animal")}</span><div class="l"><div class="n">Zones de quiétude de la faune<span class="new">nouveau</span></div><div class="s">Biodiv'Sports · périodes sensibles</div></div>${swc(true)}<span class="ib" style="color:var(--on-v)">${ic("vert")}</span></div>
    <div class="ghead"><div class="l"><div class="t1">Autres cartes</div></div><span style="color:var(--on-v)">${ic("more", "s20")}</span></div>
    <div class="fab">${ic("add")}Ajouter une carte</div></div>`;
  const b2 = [
    shot("02-cartes-disponibles-A", ["reco", "A · recommandé"], availPage(false), "<b>Un groupe « Données ouvertes »</b> après les cartes IGN, avec deux calques ; « Réseau mobile » a ses deux modes dans sa fiche (image 04). Le groupe OpenStreetMap, plus haut, est hors de l'écran."),
    shot("02-cartes-disponibles-B", ["alt", "B"], availPage(true), "<b>Deux calques pour le réseau</b> : « Réseau mobile calculé » et « Couverture ARCEP », chacun sa ligne, sa fiche et son œil ; on peut les superposer.")
  ];

  // 3. On the map: palettes (Q2) and the legend (Q9)
  const LEG = { A: ["Bon", "Moyen", "Faible", "Aucun"], B: ["Bon", "Moyen", "Faible", "Aucun"], C: ["", "", "Faible", "Aucun"] };
  const netMap = (pal, o = {}) => {
    const lay = [{ src: R.ov ? R.ov[o.ov || pal] : "", op: 1 }];
    let svg = defs + (o.ants === false ? "" : antennas(R.antennas, o.op || "sfr"));
    if (o.me) svg += me(R.me);
    if (o.extra) svg += o.extra;
    return map(W, lay, svg);
  };
  const legNet = (pal, label, bottom = 96) => legend(bottom, [[label || "Réseau SFR · appels", sw4(pal)]]);
  const mapScreen = (pal, o = {}) => `${netMap(pal, o)}${status()}${infobox(W)}${ring()}${zooms(96)}${o.noLegend ? "" : legNet(pal, o.label)}${nav()}`;
  const b3 = [
    shot("03-reseau-carte-A", ["reco", "A · recommandé"], mapScreen("A"), "<b>Bleus et hachures rouges</b> : bleu foncé « bon », moyen, clair « faible » ; hachures rouges (le motif « Interdit » des croquis) là où rien ne passe. Pylônes : antennes ANFR, grisées quand elles n'ont pas SFR."),
    shot("03-reseau-carte-B", ["alt", "B"], mapScreen("B"), "<b>Feu tricolore</b> : vert, jaune, orange, rouge. Plus parlant seul, mais il se confond avec les forêts, les pentes de l'IGN et les itinéraires rouges."),
    shot("03-reseau-carte-C", ["alt", "C"], mapScreen("C"), "<b>Seulement là où ça coince</b> : rien là où l'on capte, hachures orange (faible) et rouges (aucun). La carte reste nette ; on ne voit plus où le signal est bon."),
    shot("03-reseau-sans-legende", ["alt", "Légende : B"], mapScreen("A", { noLegend: true }), "<b>Sans pastille de légende</b> (question 9, B) : la carte seule ; l'opérateur et la légende ne se lisent que dans la fiche du calque.")
  ];

  // 4. The layer sheet of « Réseau mobile » (Q1 A, Q3, Q7)
  const netSheet = (o = {}) => {
    const arcep = o.mode === "arcep";
    const pal = "A";
    const labels = arcep ? ["Très bonne", "Bonne", "Limitée", "Aucune"] : LEG.A;
    const date = arcep ? `${ic("info", "s16")}Carte ARCEP du ${DT.arcep || "…"} · déclarée par les opérateurs`
      : (o.notHere ? `${ic("info", "s16")}<span>Pas encore calculé ici</span>` : `${ic("info", "s16")}Antennes ANFR du ${DT.anfr || "…"} · ${R.sites || "…"} sites`);
    const block = `<div class="card"><div class="seg" style="height:38px;background:var(--panel)"><div class="${arcep ? "" : "on"}">${arcep ? "" : ic("check", "s18")}Calculé</div><div class="${arcep ? "on" : ""}">${arcep ? ic("check", "s18") : ""}Carte ARCEP</div></div>
      <div style="display:flex;gap:8px">${ddb("Opérateur", o.opLabel || "SFR (SIM)")}${ddb("Usage", o.use || "Appels et SMS")}</div>
      ${swatches(pal, labels)}<div class="datel">${date}</div>${o.notHere ? `<div style="display:flex;justify-content:flex-end;gap:8px;margin-top:-4px"><span class="btnt tn">${ic("calc", "s18")}Calculer ici · ${R.calcHere || "5 Mo"}</span></div>` : ""}</div>`;
    return `<div class="pband l"><span class="ib">${ic("back")}</span><span class="t">Réseau mobile<span class="st">2e carte sur 4</span></span><span class="ib">${ic("close")}</span></div>
      <div class="pbody"><div class="lrow" style="min-height:66px;padding-left:12px"><span class="tl th drawn" style="width:44px;height:44px;border-radius:10px">${ic("tower")}</span><div class="l"><div class="t1" style="font-weight:500">Actif au zoom 13</div><div class="t2">Visible à tous les zooms</div></div>${swc(true)}</div><div class="hr"></div>
      ${block}
      <div class="lrow" style="min-height:44px"><div class="l"><div class="t1" style="font-size:14px">Opacité</div></div><span class="vpill">70 %</span></div><div class="slider"><i style="width:70%"></i><b style="left:70%"></b></div><div class="hr"></div>
      ${lrow("tune", "Conditions d'affichage", "Tous les zooms · toutes altitudes")}<div class="hr in52"></div>
      ${lrow("tower", "Antennes sur la carte", "À partir du zoom 13", swc(!arcep))}<div class="hr in52"></div>
      ${lrow("palette", "Couleurs", "Normal · couleurs d'origine")}<div class="hr in52"></div>
      ${lrow("vert", "Plus", "Source · date · mettre à jour · ne plus afficher")}</div>`;
  };
  const sheetScreen = (o = {}) => `${netMap("A", { ov: o.mode === "arcep" ? "arcep" : "A", ants: o.mode !== "arcep" })}${status()}${panel(o.top || 36, netSheet(o))}${o.extra || ""}${nav()}`;
  const opMenu = `<div class="menu" style="left:22px;top:${36 + 56 + 66 + 1 + 8 + 10 + 38 + 10 + 40 + 2}px;width:262px">
      <div class="on"><span class="rd on"></span><span>SFR<span class="sub">Votre carte SIM</span></span></div>
      <div><span class="rd"></span>Orange</div><div><span class="rd"></span>Bouygues Telecom</div><div><span class="rd"></span>Free</div>
      <div class="sep"></div><div><span class="rd"></span><span>Tous les réseaux<span class="sub">Appel d'urgence 112 : n'importe quel réseau</span></span></div></div>`;
  const b4 = [
    shot("04-fiche-reseau-A", ["reco", "A · recommandé"], sheetScreen(), "<b>Fiche du calque « Réseau mobile »</b> : sous l'état, le bloc « Ce que montre le calque » : mode Calculé / Carte ARCEP, opérateur, usage, légende et date des données ; puis les réglages de tout calque."),
    shot("04-fiche-reseau-operateur", ["reco", "Opérateur : A"], sheetScreen({ extra: opMenu }), "<b>Menu Opérateur</b> : celui de la carte SIM coché d'office ; « Tous les réseaux » montre le meilleur des quatre, ce qui compte pour un appel au 112."),
    shot("04-fiche-reseau-arcep", ["reco", "Mode Carte ARCEP"], sheetScreen({ mode: "arcep" }), "<b>Mode Carte ARCEP</b> : mêmes couleurs, avec les quatre niveaux de l'ARCEP pour les appels ; date du trimestre. Les antennes se cachent d'office dans ce mode."),
    shot("04-fiche-reseau-calculer-ici", ["reco", "Hors zone : A"], sheetScreen({ notHere: true }), `<b>Hors des zones enregistrées</b>, en ligne : « Pas encore calculé ici » et « Calculer ici · ${R.calcHere || "5 Mo"} » (altitudes de l'écran et de 30 km autour, effacées après le calcul). Question 7.`)
  ];

  // 5. The centre point (Q10) and the nearest network
  const qmenu = (o = {}) => {
    const top = o.top || 120;
    return `<div class="qmenu" style="top:${top}px"><div class="blk">
      <div class="r">${ic("place", "s18")}<span style="flex:1">${R.centerText || "45.29878° N, 5.80000° E"}</span><span class="ddb" style="height:28px;border:0;padding:0 2px;font-size:13px;color:var(--primary)">DD${ic("drop", "s18")}</span></div>
      <div class="r v">${ic("peak", "s18")}${R.centerAlt || "1 000 m"} · relief</div>
      <div class="r nw">${ic("tower", "s18")}<span><b style="font-weight:500">SFR : ${R.centerClass || "faible"}</b> · tous réseaux : ${R.centerAll || "bon"}</span></div>
      ${o.zone ? `<div class="r nw">${ic("animal", "s18")}<span>Zone de quiétude · ${o.zone}</span></div>` : ""}</div>
      <div class="mi"><span class="ic">${ic("target")}</span>Définir comme cible</div>
      <div class="mi"><span class="ic">${ic("addloc")}</span>Créer un waypoint…</div>
      <div class="mi"><span class="ic">${ic("ruler")}</span>Mesurer depuis ici</div>
      ${o.near === false ? "" : `<div class="mi nw"><span class="ic">${ic("tower")}</span>Réseau le plus proche</div>`}
      <div class="icons"><div>${ic("copy")}Copier</div><div>${ic("share")}Partager</div><div>${ic("open")}Ouvrir avec</div></div></div>`;
  };
  const nearSvg = () => {
    const n = R.near, m = R.me;
    if (!n || !m) return "";
    return `<line x1="${m.x}" y1="${m.y}" x2="${n.x}" y2="${n.y}" stroke="#163a4a" stroke-width="3" stroke-dasharray="7 5" stroke-linecap="round"/><g transform="translate(${n.x},${n.y})"><path d="M0 0 C-4 -9 -13 -13 -13 -22 A13 13 0 1 1 13 -22 C13 -13 4 -9 0 0Z" fill="#14918c" stroke="#fff" stroke-width="2"/><svg x="-8" y="-31" width="16" height="16" viewBox="0 0 15 15"><path d="${OWN.tower[1]}" fill="#fff"/></svg></g>`;
  };
  const b5 = [
    shot("05-point-central-A", ["reco", "A · recommandé"], `${netMap("A", { ants: true })}${status()}${qmenu({ top: 70 })}${ring(180, 380)}${nav()}`, `<b>Menu du point central</b> : le bloc teinté gagne la ligne du réseau au point (« SFR : ${R.centerClass || "…"} · tous réseaux : ${R.centerAll || "…"} », valeurs calculées pour ce point), et le menu la commande « Réseau le plus proche ».`),
    shot("05-reseau-le-plus-proche", ["reco", "Réseau le plus proche"], `${netMap("A", { me: true, extra: nearSvg() })}${status()}<div class="mpill" style="top:34px">${ic("tower")}<div class="l"><div class="t1">Réseau SFR moyen à ${R.nearText || "650 m"}</div><div class="t2">${R.nearDetail || "au nord-est · 120 m plus haut"}</div></div><span class="btnt tn" style="padding:0 10px">${ic("target", "s18")}Cible</span><span style="color:var(--on-v)">${ic("close", "s20")}</span></div>${zooms(96)}${legNet("A")}${nav()}`, "<b>Le résultat</b> : depuis le point (ici une position d'exemple, en bleu, là où le calcul ne donne aucun réseau SFR), la case la plus proche où SFR passe au moins « moyen », avec distance, direction et dénivelé ; « Cible » lance le guidage existant."),
    shot("05-point-central-B", ["alt", "B"], `${netMap("A", { ants: true })}${status()}${qmenu({ top: 94, near: false })}${ring(180, 380)}${nav()}`, "<b>Sans « Réseau le plus proche »</b> : seulement la ligne du réseau au point.")
  ];

  // 6. Antenna sheet
  const ant = R.antSheet || {};
  const b6 = [
    shot("06-fiche-antenne", ["reco", "Proposé"], `${netMap("A", { ants: true })}${status()}<div class="scrim"></div><div class="sheet"><div class="handle"></div>
      <div class="shead"><span class="badge" style="background:#163a4a">${ic("tower")}</span><div class="l"><div class="t">${ant.title || "Antenne"}</div><div class="f">${ant.fig || ""}</div></div><span class="ib" style="color:var(--on-v)">${ic("vert")}</span></div>
      ${(ant.rows || []).map((r) => `<div class="lrow" style="min-height:46px"><div class="l"><div class="t1" style="font-size:14.5px;font-weight:500">${r[0]}</div><div class="t2">${r[1]}</div></div></div>`).join("")}
      <div class="stext v" style="padding-top:6px">${ant.foot || ""}</div></div>`,
      "<b>Appui sur un pylône</b> : opérateurs, technologies et bandes, hauteur, secteurs, date de mise en service, numéro de support ANFR, date du fichier. Données réelles de l'ANFR.")
  ];

  // 7. Quiet zones on the map (Q4, Q5)
  const qMap = (mode, o = {}) => map(WQ, [], defs + zonesSvg(Q.zones, mode) + (o.extra || ""), o.shift || 0);
  const legQ = (mode, bottom = 96) => legend(bottom, [["Quiétude · " + (Q.month || "décembre"), `<span class="sw4"><i style="background:rgba(67,160,71,.38);box-shadow:inset 0 0 0 1.5px #2e7d32"></i>${mode === "A" ? `<i style="background:#fff;box-shadow:inset 0 0 0 1.5px #6d7b80"></i>` : ""}<i style="background:${hatch("rgba(123,63,160,.7)")},#fff;box-shadow:inset 0 0 0 1.5px #7b3fa0"></i></span>`]]);
  const qScreen = (mode, o = {}) => `${qMap(mode, o)}${status()}${infobox(WQ)}${ring()}${zooms(96)}${legQ(mode)}${nav()}`;
  const b7 = [
    shot("07-quietude-carte-A", ["reco", "A · recommandé"], qScreen("A"), `<b>Actives ce mois-ci</b> : vert, contour plein, points (le motif « À préserver » des croquis ; pas d'orange, couleur des itinéraires) ; <b>hors période</b> : contour gris pointillé (ici l'aigle royal, de janvier à juillet) ; <b>réglementée</b> : hachures violettes. ${Q.caption || ""}`),
    shot("07-quietude-carte-B", ["alt", "B"], qScreen("B"), "<b>Hors période cachées</b> : seulement ce qui compte ce mois-ci ; on ne voit pas qu'une zone existe pour une autre saison."),
    shot("07-quietude-carte-C", ["alt", "C"], qScreen("C"), "<b>Toutes pareilles</b>, quelle que soit la période : la fiche de chaque zone dit ses mois.")
  ];

  // 8. Zone sheet and quiet-zone layer sheet
  const zs = Q.sheet || {};
  const monthsBar = (act, cur) => `<div class="months">${Array.from({ length: 12 }, (_, k) => `<i class="${act[k] ? "a" : ""}${k === cur ? " cur" : ""}"></i>`).join("")}</div><div class="mlab">${"JFMAMJJASOND".split("").map((c) => `<span>${c}</span>`).join("")}</div>`;
  const qLayerSheet = () => `<div class="pband l"><span class="ib">${ic("back")}</span><span class="t">Zones de quiétude<span class="st">1re carte sur 4</span></span><span class="ib">${ic("close")}</span></div>
    <div class="pbody"><div class="lrow" style="min-height:66px;padding-left:12px"><span class="tl th drawn" style="width:44px;height:44px;border-radius:10px">${ic("animal")}</span><div class="l"><div class="t1" style="font-weight:500">Actif au zoom 13</div><div class="t2">Visible à tous les zooms</div></div>${swc(true)}</div><div class="hr"></div>
    <div class="card"><div style="display:flex;gap:8px">${ddb("Mois", (Q.month || "décembre").replace(/^./, (c) => c.toUpperCase()))}${ddb("Pratiques", "Toutes")}</div>
    <div class="swl"><span><i style="background:rgba(67,160,71,.38);box-shadow:inset 0 0 0 1.5px #2e7d32"></i>Active ce mois-ci</span><span><i style="background:#fff;box-shadow:inset 0 0 0 1.5px #6d7b80"></i>Hors période</span><span><i style="background:${hatch("rgba(123,63,160,.7)")},#fff"></i>Réglementée</span></div>
    <div class="datel">${ic("info", "s16")}Biodiv'Sports du ${DT.biodiv || "…"} · ${Q.count || "…"} zones ici</div></div>
    ${lrow("bell", "Alerte à l'entrée", "Pendant l'enregistrement ou le suivi", swc(false))}<div class="hr in52"></div>
    <div class="lrow" style="min-height:44px"><div class="l"><div class="t1" style="font-size:14px">Opacité</div></div><span class="vpill">100 %</span></div><div class="slider"><i style="width:100%"></i><b style="left:calc(100% - 4px)"></b></div><div class="hr"></div>
    ${lrow("tune", "Conditions d'affichage", "Tous les zooms · toutes altitudes")}<div class="hr in52"></div>
    ${lrow("vert", "Plus", "Source · date · mettre à jour · ne plus afficher")}</div>`;
  const b8 = [
    shot("08-fiche-zone", ["reco", "Proposé"], `${qMap("A")}${status()}<div class="scrim"></div><div class="sheet"><div class="handle"></div>
      <div class="shead"><span class="badge" style="background:#2e7d32">${ic("animal")}</span><div class="l"><div class="t">${zs.title || "Zone de quiétude"}</div><div class="f">${zs.fig || ""}</div></div><span class="ib" style="color:var(--on-v)">${ic("vert")}</span></div>
      ${monthsBar(zs.months || [], zs.cur == null ? 11 : zs.cur)}
      <div class="stext v" style="padding-top:8px">${zs.period || ""}</div>
      <div class="chips" style="padding-top:8px">${(zs.practices || []).map((p) => `<span class="chip">${p}</span>`).join("")}</div>
      <div class="stext" style="padding-top:10px">${zs.text || ""}</div>
      <div class="stext v" style="padding-top:8px">${zs.foot || ""}</div>
      <div style="display:flex;gap:8px;padding:10px 16px 0"><span class="btnt o" style="flex:1">${ic("open", "s18")}En savoir plus</span><span class="btnt tn" style="flex:1">${ic("route", "s18")}Éviter</span></div></div>`,
      "<b>Appui sur une zone</b> : espèce, les douze mois (en orange la période, le mois en cours cerclé), pratiques, recommandations, qui l'a saisie et quand ; « En savoir plus » ouvre la page Biodiv'Sports (en ligne)."),
    shot("08-fiche-calque-quietude", ["reco", "Proposé"], `${qMap("A")}${status()}${panel(36, qLayerSheet())}${nav()}`, "<b>Fiche du calque « Zones de quiétude »</b> : mois (le mois en cours d'office, question 5), pratiques, légende, date ; l'alerte à l'entrée (question 12) est ici, éteinte d'office.")
  ];

  // 9. Route planning (Q6)
  const routePanel = (o) => `<div class="panel" style="bottom:87px;top:auto">${band("Itinéraire", o.figs || "", ["close"])}
    ${o.warn ? `<div class="warnrow"><div class="h">${ic("animal", "s20")}<span>${o.warn}</span></div>${o.acts ? `<div class="acts">${o.acts}</div>` : ""}</div>` : ""}
    <div class="tiles"><div class="tile main">${ic("add", "s20")}Ajouter ici</div><div class="tile">${ic("place", "s20")}Déplacer ici</div></div>
    <div style="display:flex;align-items:center;padding:8px 8px 10px 8px;gap:2px"><span class="ib" style="color:var(--on-v)">${ic("undo")}</span><span class="ib" style="color:var(--on-v)">${ic("redo")}</span><span class="btnt tx">Outils${ic("drop", "s18")}</span><span style="flex:1"></span><span class="btnt" style="background:var(--primary);color:var(--on-primary);height:40px;padding:0 18px">Enregistrer</span></div></div>`;
  // Route as P19 draws it (EditLayers.kt): orange line #F57C00, start A green #43A047, end B red #E53935.
  const routeSvg = (d, color = "#F57C00") => d ? `<path d="${d}" fill="none" stroke="#fff" stroke-width="8" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" fill="none" stroke="${color}" stroke-width="4.5" stroke-linecap="round" stroke-linejoin="round"/>` : "";
  const stop = (p, letter, color) => p ? `<g transform="translate(${p.x},${p.y})"><circle r="10" fill="${color}" stroke="#fff" stroke-width="2.5"/><text y="4.5" text-anchor="middle" font-family="Roboto, sans-serif" font-size="12.5" font-weight="700" fill="#fff">${letter}</text></g>` : "";
  const routeScreen = (o) => `${qMap("A", { shift: Q.routeShift || 0, extra: routeSvg(o.avoid ? Q.routeAvoid : Q.route) + stop(Q.start, "A", "#43A047") + stop(Q.end, "B", "#E53935") })}${status()}${routePanel(Object.assign({ figs: o.avoid ? Q.routeAvoidFigs : Q.routeFigs }, o))}${nav()}`;
  const zname = Q.crossText || "1 zone de quiétude active : tétras-lyre, jusqu'au 30 juin";
  const b9 = [
    shot("09-itineraire-A", ["reco", "A · recommandé"], routeScreen({ warn: `<b style="font-weight:500">Traverse ${zname}</b>`, acts: `<span class="btnt tx" style="color:var(--on-warn-c)">Voir</span><span class="btnt" style="background:var(--on-warn-c);color:var(--warn-c)">Éviter</span>` }), "<b>Avertissement et « Éviter »</b> : le panneau de l'itinéraire dit qu'il traverse une zone active ; « Éviter » recalcule avec la zone en polygone à éviter (BRouter)."),
    shot("09-itineraire-A-evite", ["reco", "A, après « Éviter »"], routeScreen({ avoid: true, figs: Q.routeAvoidFigs, warn: "Contourne 1 zone de quiétude active", acts: `<span class="btnt tx" style="color:var(--on-warn-c)">Annuler</span>` }), "<b>Après « Éviter »</b> : l'itinéraire passe à côté ; les chiffres changent ; « Annuler » revient au tracé d'avant."),
    shot("09-itineraire-B", ["alt", "B"], routeScreen({ warn: `<b style="font-weight:500">Traverse ${zname}</b>`, acts: `<span class="btnt tx" style="color:var(--on-warn-c)">Voir</span>` }), "<b>Avertissement seul</b> : on modifie l'itinéraire à la main (« Déplacer ici »)."),
    shot("09-itineraire-C", ["alt", "C"], routeScreen({ avoid: true, figs: Q.routeAvoidFigs, warn: "Les zones de quiétude actives sont évitées d'office" }), "<b>Évitées d'office</b> : BRouter contourne toujours les zones actives du mois ; on ne sait pas qu'il y en avait une.")
  ];

  // 10. Download with the zone (Q7)
  const zoneFrame = (Q.frame || R.frame) ? "" : "";
  const zsheetBody = () => `${band("Enregistrer une zone", "", ["help", "close"])}
    <div style="display:flex;align-items:flex-end;padding:12px 16px 0"><div style="flex:1"><div class="big">${D.zone ? D.zone.total : "…"}</div><div class="t2" style="font-size:13.5px;color:var(--on-v)">${D.zone ? D.zone.tiles : ""}</div></div><div style="display:flex;align-items:center;gap:6px;color:var(--on-v);font-size:13px;padding-bottom:22px">${ic("phone", "s18")}5,0 Go libres</div></div>
    <div style="display:flex;align-items:center;padding:8px 16px 0"><span style="flex:1;font-size:15px">Zoom maximal</span><b style="font-weight:500;font-size:15px">16</b></div><div class="slider" style="margin:8px 16px 10px"><i style="width:88%"></i><b style="left:88%"></b></div><div class="hr"></div>
    <div class="lrow" style="min-height:52px">${ic("layers")}<div class="l"><div class="t1">Cartes</div><div class="t2">IGN Cartes · 1 sur 2</div></div><span class="ic">${ic("more")}</span></div><div class="hr"></div>
    <div class="lrow" style="min-height:52px"><span class="ic dk">${ic("tower")}</span><div class="l"><div class="t1">Données</div><div class="t2">Réseau mobile, Zones de quiétude · 2 sur 2</div></div><span class="ic">${ic("less")}</span></div>
    ${(D.zone ? D.zone.rows : []).map((r) => `<div class="zrow"><span class="cb on">${ic("check", "s18")}</span><div class="l"><div class="n">${r[0]}</div><div class="s">${r[1]}</div></div></div>`).join("")}
    <div class="btnf" style="margin-top:8px">Enregistrer la zone</div><div style="height:12px"></div>`;
  const zoneSvg = () => { const f = D.zone && D.zone.frame; if (!f) return ""; return `<rect x="${f[0]}" y="${f[1]}" width="${f[2]}" height="${f[3]}" fill="rgba(20,145,140,.08)" stroke="#14918c" stroke-width="2.5"/>` + [[f[0], f[1]], [f[0] + f[2], f[1]], [f[0], f[1] + f[3]], [f[0] + f[2], f[1] + f[3]]].map(([x, y]) => `<circle cx="${x}" cy="${y}" r="9" fill="#fff" stroke="#14918c" stroke-width="3"/>`).join(""); };
  const b10 = [
    shot("10-enregistrer-zone-A", ["reco", "A · recommandé"], `${map(W, [{ src: R.ov ? R.ov.A : "", op: .85 }], defs + zonesSvg(Q.zonesOnNet, "A") + zoneSvg())}${status()}<div class="zsheet" style="top:${D.zone ? D.zone.top : 300}px">${zsheetBody()}</div>`, "<b>Une ligne « Données »</b> sous « Cartes », dépliée ici : une ligne par calque de données de la pile, cochée d'office, avec ce qui sera téléchargé, calculé et gardé ; les poids entrent dans le total.")
  ];

  // 11. Silent member (Q11) and entry alert (Q12)
  const members = `<div class="panel" style="top:300px">${band("Partage de position", "Groupe « Sortie du dimanche » · 3 membres", ["vert"])}
    <div class="memrow"><span class="av" style="background:#1e88e5">C</span><div class="l"><div class="n">Membre C</div><div class="s">il y a 2 min · 1,2 km au sud</div></div></div><div class="hr in16"></div>
    <div class="memrow"><span class="av" style="background:#8e24aa">B</span><div class="l"><div class="n">Membre B</div><div class="s">il y a 48 min · 3,4 km au nord-ouest</div><span class="s w">Dernière position sans réseau (calcul)</span></div></div><div class="hr in16"></div>
    <div class="memrow"><span class="av" style="background:#43a047">A</span><div class="l"><div class="n">Vous</div><div class="s">position partagée</div></div></div></div>`;
  const b11 = [
    shot("11-membre-sans-reseau", ["reco", "A · recommandé"], `${netMap("A", { op: "tous", ov: "tous", ants: false, extra: R.memberB ? `<g transform="translate(${R.memberB.x},${R.memberB.y})"><circle r="15" fill="#8e24aa" stroke="#fff" stroke-width="3"/><text y="5.5" text-anchor="middle" font-family="Roboto, sans-serif" font-size="15" font-weight="500" fill="#fff">B</text></g>` : "" })}${status()}${members}${nav("Position")}`, "<b>Membre silencieux</b> : sa dernière position tombe là où aucun réseau ne passe d'après le calcul (« Tous les réseaux ») : on sait pourquoi il ne répond pas. Noms et groupe inventés ; l'écran du partage est simplifié."),
    shot("12-alerte-entree", ["reco", "Proposé"], `${qMap("A", { extra: me(Q.meIn) })}${status()}<div class="notif"><span class="badge" style="background:#2e7d32;width:36px;height:36px">${ic("animal", "s20")}</span><div style="flex:1"><div style="font-weight:500;font-size:14.5px">Zone de quiétude active</div><div style="font-size:13px;color:var(--on-v);line-height:18px">${Q.alertText || "Tétras-lyre · jusqu'au 30 juin. Restez sur l'itinéraire."}</div></div></div>${zooms(96)}${legQ("A")}${nav()}`, "<b>Alerte à l'entrée</b> (option, éteinte d'office) : pendant l'enregistrement ou le suivi d'une trace, une alerte comme celles du suivi existant quand on entre dans une zone active.")
  ];

  // 12. Calculated against ARCEP (measurement, Cervières)
  const C = D.calage || {};
  const mfig = (png, tag, file, lines, cap) => `<figure class="shot" data-png="${png}"><div class="ftag">${tagOf(tag)}<span class="fn">${png}.png</span></div><div class="mbox"><img src="${img(file)}" alt=""><div class="mleg">${lines.map((l) => `<div class="lg">${l}</div>`).join("")}</div></div><figcaption>${cap}</figcaption></figure>`;
  const sq = (bg, hatched) => `<i style="background:${hatched ? hatch(bg) + ",#fff" : bg}"></i>`;
  const b12 = [
    mfig("13-calage-arcep", ["cur", "ARCEP 2026 T2"], "calage-arcep.jpg", [`${sq("rgba(211,47,47,.85)", true)}Aucun réseau d'appel · ${C.arcepNone || "…"} de la zone`], "<b>Carte ARCEP</b> (situation au 30/06/2026) : zones où aucun des quatre opérateurs ne déclare de couverture pour les appels (2G / 3G). Polygones réels, extraits par un projet tiers sous Licence Ouverte."),
    mfig("13-calage-calcul", ["alt", "Calculé"], "calage-calcul.jpg", [`${sq("rgba(211,47,47,.85)", true)}Aucun réseau d'appel · ${C.modelNone || "…"} de la zone`], `<b>Mode Calculé</b> sur les mêmes 226 km², antennes ANFR du 03/12/2026 (${C.sites || "…"} sites, ${C.calc || "…"}), seuils de départ, sans calage.`),
    mfig("13-calage-accord", ["reco", "Accord"], "calage-accord.jpg", [`${sq("rgba(211,47,47,.8)")}Aucun réseau pour les deux · ${C.both || "…"}`, `${sq("rgba(239,108,0,.8)", true)}Seulement pour l'ARCEP · ${C.arcepOnly || "…"}`, `${sq("rgba(30,136,229,.8)", true)}Seulement pour le calcul · ${C.modelOnly || "…"}`], `<b>Accord des deux cartes</b> : ${C.agree || "…"} de la zone classée pareil (réseau ou pas). Le calcul est trop optimiste ; il faudrait placer le seuil « Aucun » à ${C.thr || "…"} au lieu de −20 dB pour retrouver la surface de l'ARCEP (rapport § 4.4).`)
  ];

  // ======================================================================================================
  const BANDS = [
    { n: "", t: "Aujourd'hui", d: "Les écrans que les deux calques touchent, tels qu'ils sont dans la version 0.4.293 (rendus des tests Robolectric, sans carte sous les panneaux).", f: b1 },
    { n: 1, t: "Où l'on ajoute les calques, et un ou deux calques pour le réseau (questions 8 et 1)", d: "Les calques de données s'ajoutent comme les autres, dans « Cartes disponibles ▸ Calques ». A : un seul « Réseau mobile » avec deux modes ; B : deux calques.", f: b2 },
    { n: 2, t: "Le réseau mobile sur la carte : palette et légende (questions 2 et 9)", d: "Mode Calculé, SFR, appels et SMS, sur les Hauts-Plateaux du Vercors au-dessus de Gresse-en-Vercors : niveaux calculés par le prototype à partir des antennes réelles de l'ANFR (268 sites dans un rayon de 30 km) et du relief Terrarium. Fond : relief seul, dessiné à partir des altitudes (les tuiles IGN et OSM ne sont pas joignables depuis la session de conception).", f: b3 },
    { n: 3, t: "La fiche du calque « Réseau mobile » (questions 1, 3 et 7)", d: "Le bloc « Ce que montre le calque » se glisse sous l'état ; le reste de la fiche ne change pas.", f: b4 },
    { n: 4, t: "Au point central : le réseau ici, le réseau le plus proche (question 10)", d: "Le menu du point central (G12) reconstitué d'après <code>CenterQuickMenu.kt</code> ; les lignes nouvelles sont sur fond teinté.", f: b5 },
    { n: 5, t: "La fiche d'une antenne", d: "Un appui sur un pylône, à partir du zoom 13.", f: b6 },
    { n: 6, t: "Les zones de quiétude sur la carte (questions 4 et 5)", d: "Même endroit que le réseau (Hauts-Plateaux du Vercors), mois de décembre. <b>Formes dessinées pour l'aperçu</b> : Biodiv'Sports n'est pas joignable depuis la session de conception ; les noms sont ceux de son catalogue (tétras-lyre, aigle royal, réserve naturelle nationale des Hauts-Plateaux du Vercors).", f: b7 },
    { n: 7, t: "Fiche d'une zone et fiche du calque", d: "Fiche d'une zone en feuille du bas, comme celle d'un waypoint ; fiche du calque comme celle du réseau. Texte et structure d'exemple.", f: b8 },
    { n: 8, t: "En préparant un itinéraire (question 6)", d: "Itinéraire calculé pour l'aperçu sur le relief (le plus court en temps de marche, DIN 33466, falaises refusées), puis de nouveau avec la zone active pesée vingt fois, comme le ferait BRouter avec un polygone à éviter. Le panneau « Itinéraire » est simplifié (profil omis).", f: b9 },
    { n: 9, t: "Le téléchargement avec la zone (question 7)", d: "« Enregistrer une zone » avec la ligne « Données » ; poids estimés pour le cadre d'exemple (rapport § 4.5).", f: b10 },
    { n: 10, t: "Pour le groupe et sur le terrain (questions 11 et 12)", d: "Deux options : la mention d'un membre silencieux et l'alerte à l'entrée d'une zone active.", f: b11 },
    { n: 11, t: "Calculé contre carte ARCEP : mesure sur Cervières (questions 13 et 14)", d: "Pas un écran : une mesure. Seule carte ARCEP réelle disponible ici (les serveurs de l'ARCEP ne sont pas joignables depuis la session) : zones sans aucun réseau d'appel, tous opérateurs, Cervières (Hautes-Alpes). Relief en gris ; même découpage pour les trois images.", f: b12 }
  ];
  document.getElementById("bands").innerHTML = BANDS.map((b) => `<section class="band"><header><h2>${b.n !== "" ? `<span class="num">${b.n}</span>` : ""}${b.t}</h2><p class="lighten">${b.d}</p></header><div class="phones">${b.f.join("")}</div></section>`).join("");
  document.getElementById("lead-data").innerHTML = D.lead || "";

  // ---------- day / night ----------
  const wrap = document.getElementById("wrap");
  const tN = document.getElementById("t-night"), tD = document.getElementById("t-day");
  const setNight = (on) => { wrap.classList.toggle("night", on); tN.setAttribute("aria-pressed", String(on)); tD.setAttribute("aria-pressed", String(!on)); };
  tN.addEventListener("click", () => setNight(true));
  tD.addEventListener("click", () => setNight(false));
  if (/png/.test(location.hash)) document.documentElement.classList.add("png");
  if (/night/.test(location.hash)) setNight(true);
})();
