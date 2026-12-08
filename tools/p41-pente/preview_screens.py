#!/usr/bin/env python3
"""Screens of the P41.1 / P41.2 previews (docs/previews/p41-pente-zone/), second version (after the Master's trial of
e8f6eb9 on the emulator).

Every phone is 411 x 914 dp, the size of the captures of the app (docs/previews/p41-captures: 1080 x 2400 px at 420
dpi). The map, the three pills, the centre ring, + − ⇄ and the bottom bar are the real ones: the backgrounds are the
capture « Rando Hiver » at zoom 14, retouched by real_maps.py with the computation the app would do; where the app
lifts the bottom bar above a panel, the bar and + − ⇄ are pieces of the capture. What is new is drawn in HTML with
the sizes and colours measured on the captures; « calibrate » draws three real screens the same way, to lay them over
the captures.

    python3 real_maps.py ../../docs/previews/p41-pente-zone/ecrans/img        # backgrounds and pieces (≈ 2 min)
    python3 preview_screens.py write                                          # ecrans/*.html, index.html
    node capture.js ../../docs/previews/p41-pente-zone/ecrans ../../docs/previews/p41-pente-zone
    python3 preview_screens.py pack                                           # PNG: 256 colours, UI colours exact
    python3 preview_screens.py calibrate                                      # ecrans/_calib-*.html
    node capture.js ../../docs/previews/p41-pente-zone/ecrans <dir> --phone 2.625
    python3 preview_screens.py compare <dir>                                  # capture | mean | replica
"""
import html
import json
import math
import os
import re
import shutil
import sys

from PIL import Image

from md_icons import ICONS

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
OUT = os.path.join(ROOT, "docs", "previews", "p41-pente-zone")
SCREENS = os.path.join(OUT, "ecrans")
IMG = os.path.join(SCREENS, "img")
CAPS = os.path.join(ROOT, "docs", "previews", "p41-captures")

NB = " "  # non-breaking space, as in the app's strings (« 30 % », « 1550 m »)
AP = "’"  # never used: the app writes a straight apostrophe
Q = "'"
DP = 2.625  # px per dp on the captures

# Theme of the app (ui/theme/Theme.kt) and colours measured on the captures.
PET, TQ, PILL, BROWN = "#163A4A", "#14918C", "#7FD6D1", "#9A5B1E"
# Colour sets of the risk layer (slope_proto.PALETTES), level 1 to 5.
SETS = {
    "A": ["#CCFF66", "#FFFF00", "#FF9900", "#FF0000", "#FF0000"],
    "B": ["#FFECA0", "#FFCE40", "#FF8800", "#D62418", "#601050"],
    "C": ["#F9D2D2", "#F4B3B3", "#EE8B8B", "#E76262", "#E13A3A"],
}
IGN_LEGEND = [("30-35°", "#FAE128"), ("35-40°", "#F0A523"), ("40-45°", "#CD2323"), ("45°{NB}+", "#A02878")]
# The real pills of the capture (px): left, top, right, bottom.
PILL_BOXES = [(32, 31, 429, 116), (32, 132, 505, 216), (32, 232, 379, 316)]


def icon(name, size=24, color="currentColor"):
    return (f'<svg width="{size}" height="{size}" viewBox="0 0 24 24" fill="{color}" aria-hidden="true">'
            f'<path d="{ICONS[name]}"/></svg>')


def esc(text):
    return html.escape(text, quote=False)


CSS = """@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');
:root{--pet:#163A4A;--tq:#14918C;--pill:#7FD6D1;--tile:#E2ECEF;--line:#B7C6CC;--mut:#506169;--on:#122027;
--br:#9A5B1E;--sec:#D3EEEC;--onsec:#0B5B57;--shv:#C9D6DC;--div:#DFE6E9;--trk:#E3EDEF}
*{box-sizing:border-box}
body{margin:0;background:#DDE5E8;font-family:Roboto,sans-serif;color:var(--on);-webkit-font-smoothing:antialiased}
.card{width:451px;background:#fff;padding:14px 20px 16px}
.card.wide{width:auto;display:inline-block;max-width:900px}
.tags{display:flex;gap:6px;margin-bottom:6px;flex-wrap:wrap}
.tag{display:inline-flex;align-items:center;height:24px;padding:0 11px;border-radius:12px;font-size:13px;
font-weight:500;white-space:nowrap}
.tag.cur{background:#E2ECEF;color:#163A4A}.tag.new{background:#14918C;color:#fff}
.tag.reco{background:#163A4A;color:#fff}.tag.alt{background:#D3EEEC;color:#0B5B57}
.tag.warn{background:#FBDCC2;color:#3A1E05}.tag.src{background:#F2F5F6;color:#506169;font-weight:400}
h1{font-size:18px;line-height:24px;font-weight:500;color:var(--pet);margin:0 0 10px;display:flex;gap:8px;
align-items:baseline}
h1 .no{flex:none;font-size:13px;font-weight:700;color:#fff;background:var(--pet);border-radius:10px;
padding:1px 8px;line-height:20px}
.cap{font-size:13.5px;line-height:19px;color:var(--mut);margin:10px 0 0}
.cap b{color:var(--on);font-weight:500}
.cap .w{color:#8A3B00}
.phone{position:relative;width:411px;height:914px;overflow:hidden;border-radius:22px;box-shadow:0 0 0 1px #9FB1B8;
background:#d8dde0 0 0/411px 914px no-repeat}
.phone.top{height:330px;border-radius:22px 22px 0 0}
.phone img.full{position:absolute;left:0;top:0;width:411px;height:914px}
.a{position:absolute}
.scrim{position:absolute;inset:0;background:rgba(0,0,0,.32)}
/* the chrome the app lifts above a panel: + − ⇄, the bar, 12 dp of map, the panel */
.dock{position:absolute;left:0;right:0;bottom:0;display:flex;flex-direction:column}
.dock>.fab{width:54.1px;height:155.4px;align-self:flex-end;margin:0 6.4px 4.6px 0;display:block}
.dock>.nav{width:411px;height:76.2px;display:block}
.dock>.gap{height:12.2px;flex:none}
/* bottom panel (Conditions d'affichage, Zone du calque) */
.cp{background:#fff;border-radius:18px 18px 0 0;overflow:hidden;position:relative}
.hd{background:var(--pet);position:relative;color:#fff}
.cp>.hd{height:56.4px;padding:7.4px 56px 0 16px}
.hd .t{font-size:18.5px;line-height:23px;font-weight:500;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.hd .s{font-size:12.2px;line-height:17px;letter-spacing:.2px;color:var(--shv);white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.hd .x{position:absolute;right:15.4px;top:16.2px}
.hd.back{padding-left:60px!important}
.hd .bk{position:absolute;left:16px;top:16.2px}
.body{padding:0 0 7.3px;position:relative}
.row{position:relative;height:64px}
.row .lb{position:absolute;left:16px;top:3.4px;font-size:12px;line-height:16px;font-weight:500;letter-spacing:.5px;color:var(--mut);
white-space:nowrap}
.pillv{position:absolute;left:16px;top:31.2px;height:26.3px;border:1px solid var(--tq);border-radius:13.2px;
display:flex;align-items:center;gap:4px;padding:0 8.5px 0 10px;color:var(--tq);font-size:14.2px;font-weight:700;
white-space:nowrap;background:#fff}
.pillv svg{width:15.5px;height:15.5px;flex:none}
.bar{position:absolute;left:154.1px;width:187px;top:35.8px;height:0}
.bar .tr{position:absolute;left:0;right:0;top:-2.7px;height:5.4px;border-radius:2.7px;background:var(--trk)}
.bar .ac{position:absolute;top:-2.7px;height:5.4px;background:var(--pet)}
.bar .th{position:absolute;top:-10.5px;width:21px;height:21px;border-radius:10.5px;background:var(--pet);margin-left:-10.5px}
.bar .mk{position:absolute;top:-23.8px;width:2.1px;height:47.6px;background:var(--br);margin-left:-1.05px}
.row .rs{position:absolute;left:371.6px;top:24.2px;color:var(--pet)}
.row .rm{position:absolute;left:371.6px;top:24.2px;color:var(--mut)}
.scale{position:relative;height:21px}
.scale span{position:absolute;top:1.6px;font-size:11.2px;line-height:16px;font-weight:500;letter-spacing:.4px;color:var(--mut);
white-space:nowrap}
.scale .c{color:var(--br);transform:translateX(-50%)}
.scale .r{transform:translateX(-100%)}
.seg{display:flex;height:40px;border:1px solid var(--line);border-radius:20px;overflow:hidden;background:#fff}
.seg>div{flex:1;display:flex;align-items:center;justify-content:center;font-size:14px;font-weight:500;letter-spacing:.1px;color:var(--on);
white-space:nowrap;padding:0 6px}
.seg>.on{background:var(--sec);color:var(--onsec)}
.seg>div+div{border-left:1px solid var(--line)}
.cp .seg.etou{width:167.6px;margin:9.8px auto 0}
.sent{text-align:center;font-size:12px;line-height:16px;letter-spacing:.4px;color:var(--mut);margin-top:6px;padding:0 16px}
.addc{display:flex;align-items:center;gap:8px;height:40px;margin:4px 0 0 8px;padding:0 12px 0 8px;color:var(--pet);
font-size:14px;letter-spacing:.1px;font-weight:500;width:max-content;border-radius:20px}
.addc.on{background:var(--sec)}
.rose{position:absolute}
.rose text{font:700 10.5px Roboto,sans-serif;text-anchor:middle;dominant-baseline:central}
.ctr{position:absolute;left:16px;font-size:11.2px;line-height:16px;font-weight:500;letter-spacing:.4px;color:var(--br);white-space:nowrap}
.note{font-size:13.5px;line-height:19px;color:var(--mut)}
.rnote{position:absolute;left:16px;right:16px;font-size:12.6px;line-height:17px;letter-spacing:.2px;color:var(--mut)}
.rnote b{color:var(--on);font-weight:500}
/* menus and dialogs */
.menu{position:absolute;background:#fff;border-radius:12px;box-shadow:0 3px 14px rgba(0,0,0,.30);padding:8px 0}
.menu .it{display:flex;align-items:center;gap:14px;min-height:56px;padding:4px 16px;font-size:16px;color:var(--on)}
.menu .it svg{color:var(--mut);flex:none}
.menu .it .sub{font-size:13.5px;color:var(--mut);display:block;line-height:18px}
.dlg{position:absolute;left:45.7px;width:320px;background:#fff;border-radius:28px;padding:22px 24px 14px}
.dlg .dt{font-size:24px;line-height:32px;color:var(--on);margin:0 0 18px}
.dlg .tx{font-size:15px;line-height:21px;color:var(--mut)}
.dlg .tx b{color:var(--on);font-weight:500}
.dlg .bt{display:flex;justify-content:flex-end;gap:8px;margin-top:20px}
.dlg .bt span{height:40px;display:flex;align-items:center;padding:0 13px;font-size:16px;font-weight:500;color:var(--pet)}
.fld{position:relative;height:56px;border:1px solid #8A9AA1;border-radius:9px;font-size:17px;display:flex;
align-items:center;padding:0 14px;color:var(--on)}
.fld.focus{border:2px solid var(--pet)}
.fld .fl{position:absolute;left:10px;top:-9px;background:#fff;padding:0 4px;font-size:12.5px;color:var(--pet)}
.fld .ph{color:var(--mut);font-size:17px}
.caret{display:inline-block;width:2px;height:22px;background:var(--pet);margin-left:1px;vertical-align:middle}
.help{font-size:13px;line-height:18px;color:var(--mut);margin:7px 0 0 15px}
/* floating sheets (Cartes et calques, a layer's sheet) */
.sheet{position:absolute;left:12.2px;width:386.6px;bottom:100.3px;background:#fff;border-radius:18px;overflow:hidden;
box-shadow:0 1px 5px rgba(0,0,0,.22)}
.sheet>.hd.back{padding:7.6px 56px 0 60px;height:56.4px}
.hd .ic{position:absolute;top:50%;margin-top:-12px}
.chips{display:flex;gap:12px;padding:17.9px 16px 0 13px}
.chips img{height:31.6px;display:block}
.sec{font-size:12.4px;line-height:17px;font-weight:500;letter-spacing:.3px;color:var(--mut);padding:14.6px 16.8px 5px}
.lrow{position:relative;height:56px;display:flex;align-items:center}
.lrow .dr{position:absolute;left:11.6px;color:#506169}
.lrow img.th{position:absolute;left:47.2px;width:35.6px;height:35.6px;border-radius:9px}
.lrow .nm{position:absolute;left:96.4px;right:70px;font-size:13.8px;line-height:19px;letter-spacing:.2px;color:var(--on);white-space:nowrap;
overflow:hidden;text-overflow:ellipsis}
.lrow .nm small{display:block;font-size:12px;line-height:16px;color:var(--onsec);font-weight:500}
.lrow .ey{position:absolute;left:322.5px;color:var(--tq)}
.lrow .cv{position:absolute;left:358.3px;color:#3D4D54}
.lrow.new{background:#F2FAF9}
.foot{display:flex;align-items:center;height:49px;margin-bottom:7.2px;padding:0 16px;gap:28px;font-size:13.6px;letter-spacing:.2px;color:var(--on)}
.foot span{display:flex;align-items:center;gap:12px}
.top1{position:relative;display:flex;align-items:center;gap:14px;padding:19.8px 16px 12.2px;min-height:88.3px}
.top1 img{width:56px;height:56px;border-radius:9px;display:block;flex:none}
.top1 .tt{font-size:17px;line-height:23px;color:var(--on)}
.top1 .ts{font-size:12.6px;line-height:17px;letter-spacing:.2px;color:var(--mut)}
.sw{position:absolute;right:16px;width:52px;height:32px;border-radius:16px;background:var(--tq)}
.sw::after{content:"";position:absolute;right:4px;top:4px;width:24px;height:24px;border-radius:12px;background:#fff}
.sw.off{background:#E3EDEF;border:2px solid #73858C}
.sw.off::after{left:6px;right:auto;top:6px;width:16px;height:16px;background:#73858C}
.frow{position:relative;display:flex;align-items:center;min-height:57px;padding:6px 52px 6px 64px;
border-top:1px solid var(--div)}
.frow .fi{position:absolute;left:16.2px;top:50%;margin-top:-12px;color:var(--on)}
.frow .ft{font-size:16.8px;line-height:22px;color:var(--on)}
.frow .fs{font-size:12.4px;line-height:17px;letter-spacing:.25px;color:var(--mut)}
.frow .fc{position:absolute;right:12.5px;top:50%;margin-top:-12px;color:var(--on)}
.frow.new{background:#F2FAF9}
.sheet .end{height:7.8px}
.opa{position:relative;height:114.3px;border-top:1px solid var(--div)}
.opa .ol{position:absolute;left:16px;top:25.8px;font-size:14.4px;line-height:20px;color:var(--on)}
.opa .op{position:absolute;right:16px;top:20.8px;height:30px;border:1px solid var(--tq);border-radius:15px;
color:var(--tq);font-weight:700;font-size:14.2px;display:flex;align-items:center;gap:4px;padding:0 9px 0 11px}
.opa .op svg{width:17px;height:17px}
.sld{position:absolute;left:16px;right:16px;top:75.4px;height:16.8px}
.sld .a1{position:absolute;left:0;top:0;height:16.8px;border-radius:8.4px 2px 2px 8.4px;background:var(--pet)}
.sld .t1{position:absolute;top:-13.6px;width:4px;height:44px;border-radius:2px;background:var(--pet)}
.sld .i1{position:absolute;right:0;top:0;height:16.8px;border-radius:2px 8.4px 8.4px 2px;background:var(--sec)}
.sld .d1{position:absolute;right:6px;top:6.4px;width:4px;height:4px;border-radius:2px;background:var(--pet)}
/* banners under the three pills (the place and the style of the alert banner « Arrivée … Compris ») */
.ban{position:absolute;left:12.2px;width:386.6px;top:129.5px;background:#D4EEED;border-radius:12px;
padding:9px 14px 10px 16px;color:var(--on);box-shadow:0 1px 3px rgba(0,0,0,.16)}
.ban .b1{font-size:16.5px;line-height:22px;font-weight:500;padding-right:80px}
.ban .b2{font-size:14.5px;line-height:20px;color:#26363D}
.ban .b3{font-size:13.5px;line-height:18px;color:#3D5058;margin-top:2px}
.ban .act{position:absolute;right:14px;top:9px;font-size:16px;font-weight:500;color:var(--pet);height:22px;
display:flex;align-items:center}
.lv{display:flex;gap:4px;margin:5px 0 4px}
.lv span{width:34px;height:19px;border-radius:4px;font-size:12.5px;font-weight:700;display:flex;align-items:center;
justify-content:center;color:#122027;box-shadow:inset 0 0 0 1px rgba(0,0,0,.22)}
.lv span.dim{opacity:.35}
.lv span.on{box-shadow:inset 0 0 0 2px #122027}
.lv span.w{color:#fff}
.lv.ign span{width:58px}
.lv.ign span.w{color:#fff}
.ban.dark{background:#1F3A44;color:#E1ECF2}
.ban.dark .b2{color:#D3E2E8}.ban.dark .b3{color:#A9BCC4}.ban.dark .act{color:var(--pill)}
.ban.dark .lv span.on{box-shadow:inset 0 0 0 2px #E1ECF2}
.ban.grey{background:#E6EBED}
/* pills drawn in HTML (maps no capture covers, dark theme): over the real ones, same boxes */
.pl{position:absolute;height:32.4px;border-radius:16.2px;background:#fff;display:flex;align-items:center;
gap:7.2px;padding:0 11.8px 0 10px;font-size:13.1px;font-weight:500;color:var(--on);box-shadow:0 1px 3px rgba(0,0,0,.18);
white-space:nowrap}
.pl svg{width:15px;height:15px;flex:none}
.pl .m{font-weight:400;color:#5B6B73}
.pl .sb{display:inline-block;width:38.5px;height:6px;border:1.5px solid var(--on);border-top:0;margin-top:3px}
.pl.dk{background:#1A2B33;color:#E1ECF2}.pl.dk .m{color:#A9BCC4}.pl.dk .sb{border-color:#E1ECF2}
.fabh{position:absolute;left:350.5px;top:665.9px;width:54.1px;height:155.4px}
.ring{position:absolute;left:192.3px;top:443.7px;width:26.8px;height:26.8px}
.lbl{position:absolute;font-size:12.5px;font-weight:700;color:#122027;background:rgba(255,255,255,.88);
border-radius:6px;padding:1px 6px;white-space:nowrap;transform:translate(-50%,-50%)}
.lbl.f{background:rgba(22,58,74,.88);color:#fff}
/* full pages (settings, catalogue) */
.page{position:absolute;inset:0;background:#fff}
.tabs{position:absolute;left:0;right:0;top:88px;height:48px;background:var(--pet);overflow:hidden}
.tabs span{position:absolute;top:0;height:48px;display:flex;align-items:center;font-size:16px;font-weight:500;
color:var(--shv);transform:translateX(-50%);white-space:nowrap}
.tabs span.on{color:#fff}
.tabs i{position:absolute;bottom:0;height:3px;border-radius:2px 2px 0 0;background:var(--pill)}
.srow{position:relative;display:flex;align-items:center;padding:8px 16px 8px 56px;min-height:56px}
.srow .si{position:absolute;left:16px;top:50%;margin-top:-12px;color:#506169}
.srow .st{font-size:16px;line-height:24px;color:#0A0F13}
.srow .ss{font-size:14px;line-height:20px;color:#48585F}
.srow .sw{top:50%;margin-top:-16px}
.tf{margin:4px 16px 0 56px;height:56px;border:1px solid #8A9AA1;border-radius:9px;position:relative;display:flex;
align-items:center;padding:0 12px;font-size:16px;letter-spacing:1px;color:var(--on)}
.tf .fl{position:absolute;left:10px;top:-9px;background:#fff;padding:0 4px;font-size:12.5px;color:var(--mut);
letter-spacing:0}
.btn{display:inline-flex;align-items:center;gap:8px;height:40px;padding:0 20px;border-radius:20px;font-size:15px;
font-weight:500}
.btn.tonal{background:var(--sec);color:var(--onsec)}
.ok{color:#1B7F4B;display:flex;align-items:center;gap:4px}
.appbar{position:absolute;left:0;right:0;top:24px;height:64px;background:var(--pet);color:#fff}
.appbar .t{position:absolute;left:64px;top:10px;font-size:21px;line-height:26px}
.appbar .s{position:absolute;left:64px;top:36px;font-size:13.5px;line-height:18px;color:var(--shv)}
.ghead{display:flex;align-items:center;gap:8px;padding:14px 18px 6px 18px}
.ghead .gt{font-size:14px;line-height:20px;font-weight:500;color:var(--pet)}
.ghead .gc{font-size:12.5px;line-height:17px;color:var(--mut)}
.grp{margin:0 16px;background:#fff;border-radius:14px;overflow:hidden}
.mrow{display:flex;align-items:center;gap:12px;padding:10px 4px 10px 12px;position:relative}
.mrow img{width:48px;height:48px;border-radius:8px;flex:none;display:block}
.mrow .mt{flex:1;font-size:16px;line-height:21px;color:var(--on)}
.mrow .mt small{display:block;font-size:13px;line-height:17px;color:var(--mut)}
.efab{position:absolute;right:16px;bottom:24px;height:56px;border-radius:16px;background:var(--pet);color:#fff;
display:flex;align-items:center;gap:10px;padding:0 20px 0 16px;font-size:15px;font-weight:500;
box-shadow:0 3px 8px rgba(0,0,0,.3)}
.mtabs{display:flex;margin:8px 16px 0;border-bottom:1px solid var(--div)}
.mtabs span{flex:1;text-align:center;height:42px;display:flex;align-items:center;justify-content:center;
font-size:15.5px;font-weight:500;color:var(--mut);position:relative}
.mtabs span.on{color:var(--pet)}
.mtabs span.on::after{content:"";position:absolute;left:22%;right:22%;bottom:-1px;height:3px;border-radius:2px;
background:var(--pet)}
.crow{display:flex;align-items:center;gap:14px;min-height:48px;padding:4px 16px;font-size:16px;color:var(--on)}
.crow .cb{width:20px;height:20px;border:2px solid #5B6B73;border-radius:3px;flex:none;position:relative}
.crow .cb.on{background:var(--pet);border-color:var(--pet)}
.crow .cb.on::after{content:"";position:absolute;left:5px;top:1px;width:5px;height:10px;border:solid #fff;
border-width:0 2px 2px 0;transform:rotate(45deg)}
.crow .rb{width:20px;height:20px;border:2px solid #5B6B73;border-radius:10px;flex:none;position:relative}
.crow .rb.on{border-color:var(--pet)}
.crow .rb.on::after{content:"";position:absolute;left:3px;top:3px;width:10px;height:10px;border-radius:5px;
background:var(--pet)}
.crow small{display:block;font-size:13px;line-height:17px;color:var(--mut)}
.crow.dis{color:#9AA8AE}.crow.dis .cb{border-color:#B7C3C8}
.chipr{display:flex;flex-wrap:wrap;gap:8px;padding:8px 16px}
.chip{height:32px;border:1px solid var(--line);border-radius:8px;display:flex;align-items:center;padding:0 12px;
font-size:14px;font-weight:500;color:var(--on);gap:6px;background:#fff}
.chip.on{background:var(--sec);border-color:var(--sec);color:var(--onsec)}
.kbd{position:absolute;left:0;bottom:0;width:411px;height:337.1px}
.qm{position:absolute;width:300px;background:#fff;border-radius:18px;box-shadow:0 4px 16px rgba(0,0,0,.3);
padding:8px 0}
.qm .tile{margin:0 8px;background:var(--tile);border-radius:14px;padding:4px 8px 8px 12px}
.qm .tl{display:flex;align-items:center;gap:8px;min-height:30px;font-size:14px;line-height:20px;color:var(--on)}
.qm .tl.m{color:var(--mut)}
.qm .tl.m b{color:var(--on);font-weight:500;background:#FFF2C6;border-radius:4px;padding:0 3px}
.qm .mi{display:flex;align-items:center;gap:16px;height:48px;padding:0 20px;font-size:16px;color:var(--on)}
.qm .mi svg{color:#3D4D54}
.qm .ic3{display:flex;border-top:1px solid var(--div);margin:4px 16px 0;padding-top:4px}
.qm .ic3 div{flex:1;display:flex;flex-direction:column;align-items:center;font-size:12px;font-weight:500;
color:var(--on);padding:8px 0;gap:2px}
.qm .ic3 svg{color:var(--tq)}
.qtip{position:absolute;width:0;height:0;border-left:9px solid transparent;border-right:9px solid transparent;
border-top:8px solid #fff}
.idx{max-width:1240px;margin:0 auto;padding:20px}
.idx a{color:inherit}
"""


# ---------------------------------------------------------------------------------------------------------------
# Building blocks
# ---------------------------------------------------------------------------------------------------------------

def phone(inner, bg=None, cls=""):
    style = f' style="background-image:url(img/{bg})"' if bg else ""
    c = f"phone {cls}".strip()
    return f'<div class="{c}"{style}>{inner}</div>'


def dock(panel):
    """+ − ⇄ and the bottom bar lifted by the panel, 12 dp of map, the panel (as the app does)."""
    return (f'<div class="dock"><img class="fab" src="img/fab.png" alt=""><img class="nav" src="img/nav.png" alt="">'
            f'<div class="gap"></div>{panel}</div>')


def head(title, subtitle, back=False, close=True):
    b = f'<span class="bk">{icon("back", color="#fff")}</span>' if back else ""
    x = f'<span class="x">{icon("close", color="#fff")}</span>' if close else ""
    cls = "hd back" if back else "hd"
    return f'<div class="{cls}">{b}<div class="t">{esc(title)}</div><div class="s">{esc(subtitle)}</div>{x}</div>'


def pill(text, pencil=True):
    p = icon("edit") if pencil else ""
    return f'<div class="pillv">{esc(text)}{p}</div>'


def bar(lo, hi, marker):
    """Range bar: thumbs at the fractions lo, hi (0..1) of the run, the brown mark of the centre at [marker] dp."""
    def run(f):
        return 187.0 * f  # thumb centres from 154.1 to 341.1 dp of the screen (measured on the captures)
    a, b = run(lo), run(hi)
    m = f'<div class="mk" style="left:{marker:.1f}px"></div>' if marker is not None else ""
    return (f'<div class="bar"><div class="tr"></div><div class="ac" style="left:{a:.1f}px;width:{b - a:.1f}px"></div>'
            f'<div class="th" style="left:{a:.1f}px"></div><div class="th" style="left:{b:.1f}px"></div>{m}</div>')


def range_row(label, pill_text, lo, hi, marker, reset=True, remove=False):
    end = ""
    if remove:
        end = f'<span class="rm">{icon("close")}</span>'
    elif reset:
        end = f'<span class="rs">{icon("reset")}</span>'
    return f'<div class="row"><div class="lb">{esc(label)}</div>{pill(pill_text)}{bar(lo, hi, marker)}{end}</div>'


def scale_row(left, centre, right, centre_x):
    return (f'<div class="scale"><span style="left:142.9px">{esc(left)}</span>'
            f'<span class="c" style="left:{centre_x:.1f}px">{esc(centre)}</span>'
            f'<span class="r" style="left:352.4px">{esc(right)}</span></div>')


# Places on the bars measured on the captures (dp from the thumb at 0, at 154.1 dp from the left of the screen).
BAR_LEFT, BAR_RUN = 154.1, 187.0
ZOOM_MARK = 134.5  # the zoom of the map (14.4), on a bar of zooms 0 to 20 ...
ALT_MARK = 72.2  # ... and 1854 m, the centre of the map, on a bar of 0 to 4800 m (and more)
SLOPE_CENTRE = 34.9  # slope of the centre of the map (degrees), facing SW, from the relief


def zoom_row(min_zoom=None):
    if min_zoom is None:
        return range_row("Zoom", "tous", 0, 1, ZOOM_MARK, reset=False)
    return range_row("Zoom", f"dès {min_zoom}", min_zoom / 20.0, 1, ZOOM_MARK)


def altitude_rows(low=None):
    if low is None:
        rows = range_row("Altitude", "toutes", 0, 1, ALT_MARK, reset=False)
    else:
        rows = range_row("Altitude", f"dès {low}{NB}m", low / 4800.0, 1, ALT_MARK)
    return rows + scale_row(f"0{NB}m", f"centre 1854{NB}m", f"4800{NB}m et +", BAR_LEFT + ALT_MARK)


def slope_rows(low_deg, unit="deg", remove=True):
    """The new « Pente » line: 0 to 60° (« 60° et + »), the slope of the centre in brown."""
    mark = BAR_RUN * SLOPE_CENTRE / 60.0
    if unit == "deg":
        p, l, c, r = f"dès {low_deg}°", "0°", "centre 35°", "60° et +"
    else:  # « Unité de pente » in percent: tan(35°) = 70 %, tan(60°) = 173 %
        p, l, c, r = f"dès 70{NB}%", f"0{NB}%", f"centre 70{NB}%", f"173{NB}% et +"
    return (range_row("Pente", p, low_deg / 60.0, 1, mark, remove=remove)
            + scale_row(l, c, r, BAR_LEFT + mark))


SECT = ["N", "NE", "E", "SE", "S", "SW", "W", "NW"]
SECT_FR = ["N", "NE", "E", "SE", "S", "SO", "O", "NO"]


def rose(selected, size=92.0, centre=None, letters=SECT, fill=PET, empty="#E3EDEF", font=10.5):
    """Eight sectors, north up; [selected]: their names; [centre]: the sector of the centre, outlined in brown."""
    r = size / 2
    ri = r * 0.30
    parts = []
    for i, name in enumerate(SECT):
        a0 = math.radians(-90 + 45 * i - 22.5)
        a1 = math.radians(-90 + 45 * i + 22.5)
        pts = [(r + r * math.cos(a0), r + r * math.sin(a0)), (r + r * math.cos(a1), r + r * math.sin(a1)),
               (r + ri * math.cos(a1), r + ri * math.sin(a1)), (r + ri * math.cos(a0), r + ri * math.sin(a0))]
        on = name in selected
        d = (f"M{pts[0][0]:.2f},{pts[0][1]:.2f} A{r},{r} 0 0 1 {pts[1][0]:.2f},{pts[1][1]:.2f} "
             f"L{pts[2][0]:.2f},{pts[2][1]:.2f} A{ri},{ri} 0 0 0 {pts[3][0]:.2f},{pts[3][1]:.2f} Z")
        parts.append(f'<path d="{d}" fill="{fill if on else empty}" stroke="#fff" stroke-width="1.6"/>')
        am = math.radians(-90 + 45 * i)
        rm = (r + ri) / 2 + 1
        colour = "#fff" if on else "#3D5058"
        parts.append(f'<text x="{r + rm * math.cos(am):.2f}" y="{r + rm * math.sin(am):.2f}" fill="{colour}" '
                     f'style="font-size:{font}px">{letters[i]}</text>')
        if centre == name:
            parts.append(f'<path d="{d}" fill="none" stroke="{BROWN}" stroke-width="2.6"/>')
    return f'<svg width="{size:.0f}" height="{size:.0f}" viewBox="0 0 {size} {size}">{"".join(parts)}</svg>'


def aspect_row(selected, text):
    size = 92.0
    left = BAR_LEFT + BAR_RUN / 2 - size / 2
    return (f'<div class="row" style="height:110px"><div class="lb">Orientation</div>{pill(text)}'
            f'<div class="ctr" style="top:64px">centre SW</div>'
            f'<div class="rose" style="left:{left:.1f}px;top:8px">{rose(selected, size, "SW")}</div>'
            f'<span class="rm" style="top:42px">{icon("close")}</span></div>')


def etou(on="ET"):
    return (f'<div class="seg etou"><div class="{"on" if on == "ET" else ""}">ET</div>'
            f'<div class="{"on" if on == "OU" else ""}">OU</div></div>')


def cond_panel(layer, rows, sentence=None, add=True, add_on=False, body_style=""):
    """The panel « Conditions d'affichage ». ET / OU and the sentence only with a zoom range and another condition,
    as in the app (DisplayConditionsPanel)."""
    a = (f'<div class="addc{" on" if add_on else ""}">{icon("add", 22)}Ajouter une condition</div>' if add else "")
    tail = f'{etou()}<div class="sent">{esc(sentence)}</div>' if sentence else ""
    st = f' style="{body_style}"' if body_style else ""
    return (f'<div class="cp">{head("Conditions d" + Q + "affichage", layer)}<div class="body"{st}>{rows}{a}{tail}'
            f'</div></div>')


# Pills drawn in HTML, over the real ones and of the same size (dark theme).
def pills_dark():
    boxes = [(l / DP - 0.6, t / DP - 0.6, (r - l) / DP + 1.2) for l, t, r, b in PILL_BOXES]
    p1 = f'{icon("pin", 15, PILL)}45.97860, 6.95670'
    p2 = f'{icon("map", 15, "#E1ECF2")}1:84,059<span class="sb"></span><span class="m">500{NB}m</span>'
    p3 = f'{icon("gps", 15, PILL)}±5{NB}m <span class="m">↑ 1409{NB}m</span>'
    return "".join(f'<div class="pl dk" style="left:{x:.1f}px;top:{y:.1f}px;width:{w:.1f}px">{c}</div>'
                   for (x, y, w), c in zip(boxes, (p1, p2, p3)))


def pills_html(coord, scale, dist, alt):
    """Pills for a map no capture covers (other zooms): same left, tops and height as the real ones."""
    tops = [t / DP - 0.5 for _, t, _, _ in PILL_BOXES]
    return (f'<div class="pl" style="left:11.6px;top:{tops[0]:.1f}px;">{icon("pin", 15, PET)}'
            f'{esc(coord)}</div>'
            f'<div class="pl" style="left:11.6px;top:{tops[1]:.1f}px;">{icon("map", 15, PET)}'
            f'{esc(scale)}<span class="sb"></span><span class="m">{esc(dist)}</span></div>'
            f'<div class="pl" style="left:11.6px;top:{tops[2]:.1f}px;">{icon("gps", 15, TQ)}'
            f'±5{NB}m <span class="m">↑ {esc(alt)}</span></div>')


RING = ('<svg class="ring" viewBox="0 0 28 28"><circle cx="14" cy="14" r="10.2" fill="none" stroke="#fff" '
        'stroke-width="5"/><circle cx="14" cy="14" r="10.2" fill="none" stroke="#14918C" stroke-width="2.6"/>'
        '<circle cx="14" cy="14" r="2.2" fill="#14918C"/></svg>')


def map_chrome():
    """The chrome over a drawn map: + − ⇄ and the bar are pieces of the capture, the ring is drawn."""
    return (f'{RING}<img class="fabh" src="img/fab.png" alt="">'
            f'<img class="a" src="img/nav-bas.png" style="left:0;bottom:0;width:411px;height:88.4px" alt="">')


def level_chips(colours, present=(2, 3), white_text=(5,)):
    cells = []
    for lv in range(1, 6):
        cls = ["on" if lv in present else "dim"]
        if lv in white_text:
            cls.append("w")
        cells.append(f'<span class="{" ".join(cls)}" style="background:{colours[lv - 1]}">{lv}</span>')
    return f'<div class="lv">{"".join(cells)}</div>'


def lvbox(colour, level):
    return (f'<span style="width:30px;height:22px;border-radius:4px;display:inline-flex;align-items:center;'
            f'justify-content:center;font-size:13px;font-weight:700;box-shadow:inset 0 0 0 1px rgba(0,0,0,.22);'
            f'background:{colour}">{level}</span>')


def banner(title, lines, chips="", action="Détails", cls=""):
    act = f'<span class="act">{esc(action)}</span>' if action else ""
    body = "".join(f'<div class="{k}">{t}</div>' for k, t in lines)
    return f'<div class="ban {cls}">{act}<div class="b1">{esc(title)}</div>{chips}{body}</div>'


WARN_LINE = "Pentes de 30° et plus. Une pente sans couleur n" + Q + "est pas sûre."


def risk_banner(set_name, dark=False):
    return banner("Risque d" + Q + "avalanche · Mont-Blanc",
                  [("b2", f"3 au-dessus de 2200{NB}m, 2 en dessous · surtout NW à E"),
                   ("b3", f"Météo-France, 8 déc. à 16:00 · {WARN_LINE}")],
                  level_chips(SETS[set_name]), cls="dark" if dark else "")


def scrim_dialog(title, body, buttons, top):
    btns = "".join(f"<span>{esc(b)}</span>" for b in buttons)
    return (f'<div class="scrim"></div><div class="dlg" style="top:{top}px"><div class="dt">{esc(title)}</div>{body}'
            f'<div class="bt">{btns}</div></div>')


# Layer rows of « Cartes et calques » (thumbnails cut from the capture).
LAYERS = [("IGN Pentes (montagne)", "vignette-ign-pentes.png"), ("Traces_ski_yeti_api", "vignette-traces-ski.png"),
          ("Pistes Layer", "vignette-pistes.png"), ("SnowBase Map", "vignette-snowbase.png"),
          ("IGN SCAN 25 Touristique", "vignette-scan25.png")]


def layer_row(name, thumb, sub=None, new=False):
    s = f"<small>{esc(sub)}</small>" if sub else ""
    return (f'<div class="lrow{" new" if new else ""}"><span class="dr">{icon("drag", 24)}</span>'
            f'<img class="th" src="img/{thumb}" alt=""><div class="nm">{esc(name)}{s}</div>'
            f'<span class="ey">{icon("eye")}</span><span class="cv">{icon("chevron")}</span></div>')


def layers_sheet(rows_html, band_title, band_count, drawn):
    hd = (f'<div class="hd" style="height:64.4px;padding:5px 140px 0 16px"><div class="t">Cartes et calques</div>'
          f'<div class="s" style="line-height:16px">{esc(band_title)} · {band_count} cartes</div>'
          f'<div class="s" style="line-height:16px">{drawn} dessinées au zoom 14</div>'
          f'<span class="ic" style="left:249.8px">{icon("share", color="#fff")}</span>'
          f'<span class="ic" style="left:299.8px">{icon("bookmark", color="#fff")}</span>'
          f'<span class="ic" style="left:346.8px">{icon("help", color="#fff")}</span></div>')
    chips = ('<div class="chips"><img src="img/puce-rando-ete.png" alt=""><img src="img/puce-rando-hiver.png" '
             'alt=""></div>')
    foot = (f'<div class="foot"><span>{icon("map", 22)}Cartes disponibles</span>'
            f'<span>{icon("cloud_off", 22)}Hors ligne…</span></div>')
    return (f'<div class="sheet">{hd}{chips}<div class="sec">Du dessus vers le dessous</div>'
            f'{rows_html}{foot}</div>')


def frow(ic, title, sub, end="chevron", new=False, extra="", style=""):
    e = f'<span class="fc">{icon(end)}</span>' if end else ""
    st = f' style="{style}"' if style else ""
    return (f'<div class="frow{" new" if new else ""}"{st}><span class="fi">{icon(ic)}</span><div><div class="ft">'
            f'{esc(title)}</div><div class="fs">{esc(sub)}</div></div>{e}{extra}</div>')


def opacity_block(percent, frac):
    w = 354.6 * frac
    return (f'<div class="opa"><span class="ol">Opacité</span><span class="op">{percent}{NB}%{icon("edit")}</span>'
            f'<div class="sld"><div class="a1" style="width:{w - 6:.1f}px"></div>'
            f'<div class="t1" style="left:{w - 2:.1f}px"></div><div class="i1" style="left:{w + 6:.1f}px"></div>'
            f'<div class="d1"></div></div></div>')


def order_row(rank, count):
    return (f'<div class="frow"><span class="fi">{icon("up")}</span><div><div class="ft">Ordre</div>'
            f'<div class="fs">{rank} sur {count}</div></div><span class="a" style="right:62px;top:16px;color:#3D4D54">'
            f'{icon("up")}</span><span class="a" style="right:14px;top:16px;color:#3D4D54">{icon("down")}</span>'
            f'</div>')


# ---------------------------------------------------------------------------------------------------------------
# Screens
# ---------------------------------------------------------------------------------------------------------------

SCREENS_LIST = []
KINDS = {"Aujourd'hui": "cur", "Proposé": "new", "Recommandé": "reco", "Variante": "alt", "Approché": "warn",
         "Déconseillé": "warn", "Exemple": "src", "Dessiné": "src", "Capture": "src"}


def screen(name, title, tags, body, caption, group):
    num = name.split("-")[0]
    SCREENS_LIST.append({"num": num, "name": name, "title": title, "tags": tags, "body": body, "cap": caption,
                         "group": group})


def tagline(tags):
    out = []
    for t in tags:
        k = next((v for key, v in KINDS.items() if t.startswith(key)), "src")
        out.append(f'<span class="tag {k}">{esc(t)}</span>')
    return "".join(out)


def capture_img(name):
    return f'<img class="full" src="img/cap-{name}.jpg" alt="">'


SENTENCE_A = "Visible à partir du zoom 13, sur les pentes dès 35° des versants NW à E seulement."
APPROX_IGN = ("<span class=w>Carte approchée : IGN Pentes retirée de la capture par calcul (les captures de « Rando "
              "Hiver » sans IGN Pentes et avec IGN Pentes à 100 % la rendraient exacte).</span>")


def build():
    SCREENS_LIST.clear()
    g1 = "Aujourd'hui : captures de l'application 0.4.293"
    g2 = "Le panneau « Conditions d'affichage » (questions 1 et 2)"
    g3 = "La couche « Risque d'avalanche » (questions 3, 4, 5 et 13)"
    g4 = "IGN Pentes, SnowBase Map et « Rando Hiver » selon le bulletin (questions 6 à 8)"
    g5 = "Où l'on règle et où l'on trouve (questions 9 et 13)"
    g6 = "Zone et saison (questions 10 à 12)"
    g7 = "Petites décisions (questions 14 et 15)"

    # --- Today -------------------------------------------------------------------------------------------------
    screen("01-actuel-carte", "« Rando Hiver » au zoom 14", ["Aujourd'hui", "Capture"],
           phone(capture_img("rando-hiver-z14")),
           "Capture de l'émulateur près d'Argentière. Cinq cartes, du dessus vers le dessous : <b>IGN Pentes "
           "(montagne)</b> à 30 % dès le zoom 13, <b>Traces_ski_yeti_api</b> (traits bleus), <b>Pistes Layer</b>, "
           "<b>SnowBase Map</b> au-dessus de 1550 m, <b>IGN SCAN 25 Touristique</b>. Toutes les cartes proposées "
           "partent de cette capture ; le centre (anneau) est à 1854 m, sur une pente de 35° tournée au SW.", g1)
    screen("01-actuel-conditions", "Conditions d'affichage", ["Aujourd'hui", "Capture"],
           phone(capture_img("conditions-zoom-altitude-et-ou")),
           "Capture : un calque avec un zoom et une altitude réglés : pastilles en gras « dès 12 », « dès 1550 m », "
           "barres, repère brun du centre, ET / OU et la phrase (seulement quand un zoom et une altitude sont "
           "réglés). La barre du bas et + − ⇄ remontent au-dessus du panneau ; aucun onglet allumé.", g1)
    screen("01-actuel-calques", "Cartes et calques", ["Aujourd'hui", "Capture"],
           phone(capture_img("cartes-et-calques-rando-hiver")),
           "Capture : le favori « Rando Hiver » appliqué, ses cinq calques, « Cartes disponibles » et « Hors "
           "ligne… ». L'onglet Cartes n'est allumé que pendant que cette liste ou une fiche est ouverte.", g1)
    screen("01-actuel-fiche", "Fiche d'IGN Pentes (montagne)", ["Aujourd'hui", "Capture"],
           phone(capture_img("fiche-ign-pentes")),
           "Capture : actif au zoom 14, visible à partir du zoom 13, opacité 30 %, « À partir du zoom 13 · toutes "
           "altitudes ».", g1)

    # --- Q1 and Q14: the panel ---------------------------------------------------------------------------------
    items = [("landscape", "Pente", "de 0° à 60° et +"), ("explore", "Orientation", "les 8 versants"),
             ("public", "Zone", "pays, massif ou zone de Croquis"), ("event", "Saison", "d" + Q + "une date à l"
                                                                                      + Q + "autre"),
             ("snow", "Neige du bulletin", "au-dessus de la limite du jour")]
    menu = ('<div class="menu" style="left:16px;bottom:49px;width:270px">'
            + "".join(f'<div class="it">{icon(i)}<span>{esc(t)}<span class="sub">{esc(s)}</span></span></div>'
                      for i, t, s in items) + '</div>')
    p = cond_panel("IGN Pentes (montagne)", zoom_row(13) + altitude_rows(None), add_on=True)
    screen("02-A-ajout", "A · « Ajouter une condition »", ["Proposé", "Recommandé", "Q1-A"],
           phone(dock(p) + menu, "rh.jpg"),
           "Le panneau d'<b>IGN Pentes (montagne)</b> de « Rando Hiver », tel qu'aujourd'hui (zoom « dès 13 », "
           "altitude « toutes », donc ni ET / OU ni phrase), plus le bouton <b>Ajouter une condition</b> et sa liste. "
           "Rien n'est encore ajouté : la carte ne change pas. « Neige du bulletin » n'est proposée que si les "
           "bulletins sont réglés (07-cle).", g2)

    rows_a = (zoom_row(13) + altitude_rows(None) + slope_rows(35)
              + aspect_row(["NW", "N", "NE", "E"], "NW à E"))
    p = cond_panel("IGN Pentes (montagne)", rows_a, SENTENCE_A)
    screen("02-A-panneau", "A · Pente et orientation ajoutées", ["Proposé", "Recommandé", "Q1-A", "Approché : carte"],
           phone(dock(p), "rh-ign-conditions.jpg"),
           "Pente « dès 35° » et Orientation « NW à E » ajoutées ; ✕ les retire. Le zoom et une autre condition "
           "étant réglés, ET / OU et la phrase apparaissent, comme aujourd'hui avec l'altitude. La carte suit tout "
           "de suite : IGN Pentes ne reste que sur ces pentes, calculées sur le relief Terrarium comme les bandes "
           "d'altitude. Repères bruns : pente et versant du centre (35°, SW). Unité de pente sur « Degrés » (en "
           "pourcents, le réglage par défaut : 02-A-pourcents). " + APPROX_IGN, g2)

    dlg_body = (f'<div style="display:flex;gap:16px"><div class="fld focus" style="flex:1"><span class="fl">De</span>'
                f'35<span class="caret"></span></div><div class="fld" style="flex:1"><span class="ph">À</span></div>'
                f'</div><div class="help">0 à 60° · vide = sans limite</div>')
    screen("02-A-dialogue", "A · Saisie de la pente", ["Proposé", "Q1-A"],
           phone(dock(cond_panel("IGN Pentes (montagne)", rows_a, SENTENCE_A))
                 + scrim_dialog("Pente du calque", dlg_body, ["Annuler", "OK"], 160)
                 + '<img class="kbd" src="img/clavier.png" alt="">', "rh-ign-conditions.jpg"),
           "Le crayon de la pastille ouvre la même fenêtre que « Zoom du calque » (capture "
           "dialogue-zoom-du-calque) : De / À, aide « 0 à 60° · vide = sans limite », Annuler / OK en bleu foncé ; "
           "le voile couvre la carte, le panneau et la barre du bas ; clavier numérique (pièce de la capture).", g2)

    rows_pc = (zoom_row(13) + altitude_rows(None) + slope_rows(35, "pct")
               + aspect_row(["NW", "N", "NE", "E"], "NW à E"))
    p = cond_panel("IGN Pentes (montagne)", rows_pc,
                   f"Visible à partir du zoom 13, sur les pentes dès 70{NB}% des versants NW à E seulement.")
    screen("02-A-pourcents", "A · En pourcents, le réglage par défaut", ["Proposé", "Recommandé", "Q2-A",
                                                                       "Approché : carte"],
           phone(dock(p), "rh-ign-conditions.jpg"),
           "Le même panneau quand Réglages ▸ Unités ▸ <b>Unité de pente</b> est sur « Pourcents (%) », sa valeur par "
           "défaut : pastille « dès 70 % », barre « 0 % … 173 % et + », phrase et saisie en pourcents. 30° = 58 %, "
           "35° = 70 %, 40° = 84 %, 45° = 100 %, 60° = 173 %. Les légendes de la couche de risque et d'IGN Pentes "
           "suivent le même réglage (question 2).", g2)

    zone_row = ('<div class="row" style="height:62px"><div class="lb">Zone</div>' + pill("partout")
                + f'<span class="rs" style="color:#3D4D54">{icon("chevron")}</span></div>')
    season_row = ('<div class="row" style="height:62px"><div class="lb">Saison</div>' + pill("toute l" + Q + "année")
                  + f'<span class="rs" style="color:#3D4D54">{icon("chevron")}</span></div>')
    snow_row = ('<div class="row" style="height:62px"><div class="lb">Neige du bulletin</div>' + pill("non suivie")
                + '</div>')
    rows_b = (zoom_row(13) + altitude_rows(None) + slope_rows(35, remove=False).replace(
        f'<span class="rm">{icon("close")}</span>', f'<span class="rs">{icon("reset")}</span>')
              + aspect_row(["NW", "N", "NE", "E"], "NW à E").replace(
        f'<span class="rm" style="top:42px">{icon("close")}</span>',
        f'<span class="rs" style="top:42px">{icon("reset")}</span>') + zone_row + season_row + snow_row)
    p = cond_panel("IGN Pentes (montagne)", rows_b, None, add=False,
                   body_style="height:546px;overflow:hidden")
    p = p.replace('<div class="cp">', '<div class="cp"><div class="a" style="right:3px;top:64px;width:4px;'
                  'height:300px;border-radius:2px;background:#B7C6CC;z-index:2"></div>', 1)
    screen("03-B-panneau", "B · Toutes les lignes, toujours", ["Variante", "Q1-B", "Approché : carte"],
           phone(dock(p), "rh-ign-conditions.jpg"),
           "Mêmes réglages et même carte que A. Les sept conditions sont toujours là, réglées ou non (↺ remet une "
           "ligne à « toutes ») : rien à chercher, mais le panneau monte presque jusqu'aux pastilles et défile "
           "(barre à droite) ; ET / OU et la phrase sont plus bas, hors de l'écran.", g2)

    chips_c = ('<div class="chipr" style="padding-top:14px">'
               '<span class="chip">Zoom dès 13</span><span class="chip">Altitude toutes</span>'
               '<span class="chip">Pente dès 35°</span><span class="chip on">Orientation NW à E</span>'
               '<span class="chip">Zone partout</span><span class="chip">Saison toute l' + Q + 'année</span>'
               '<span class="chip">Neige non suivie</span></div>')
    p = cond_panel("IGN Pentes (montagne)", chips_c + aspect_row(["NW", "N", "NE", "E"], "NW à E"), SENTENCE_A,
                   add=False)
    screen("04-C-panneau", "C · Une puce par condition", ["Variante", "Q1-C", "Approché : carte"],
           phone(dock(p), "rh-ign-conditions.jpg"),
           "Mêmes réglages et même carte que A. Les conditions en puces ; la puce touchée (Orientation) ouvre sa "
           "ligne dessous. Panneau court, mais deux gestes pour changer une valeur, et Zoom et Altitude ne sont plus "
           "à leur place d'aujourd'hui.", g2)

    # --- Q2, Q5, Q7, Q12: the risk layer ----------------------------------------------------------------------
    caps = {
        "B": "Crème, jaune, orange, rouge, violet sombre : aucun vert, la couleur fonce du 1 au 5. Pentes de 30° et "
             "plus seulement, fortes sur les versants du bulletin (NW à E), pâles ailleurs (question 4). La légende "
             "se pose <b>sous les trois pastilles</b>, à la place et dans le style du bandeau d'alerte « Arrivée … "
             "Compris » : + − ⇄ et le bas de la carte restent libres. « Détails » ouvre la fiche.",
        "A": "Les couleurs du bulletin européen : le 1 vert-jaune se lit « sans danger », le 2 jaune pur se voit mal "
             "sur la neige claire de SnowBase Map.",
        "C": "Un rouge de plus en plus fort : le 2 et le 3 se distinguent mal, surtout sous IGN Pentes.",
    }
    names = {"B": "Échelle chaude, sans vert", "A": "Échelle européenne (EAWS)", "C": "Une seule couleur"}
    for key, tag in (("B", ["Proposé", "Recommandé", "Q3-B", "Q4-A"]), ("A", ["Variante", "Q3-A"]),
                     ("C", ["Variante", "Q3-C"])):
        screen(f"05-{key}-couleurs", f"{key} · {names[key]}", tag,
               phone(risk_banner(key), f"rh-risque-{key}.jpg"),
               caps[key] + " Bulletin d'exemple : Mont-Blanc, 3 au-dessus de 2200 m, 2 en dessous, versants NW à E.",
               g3)
    screen("05-E-couleurs", "E · Méthode de réduction", ["Variante", "Q3-E", "Déconseillé"],
           phone(banner("Pentes trop raides pour le niveau", [
               ("b2", f"Mont-Blanc · 3 au-dessus de 2200{NB}m, 2 en dessous"),
               ("b3", "Rouge au-delà de 35° au niveau 3, de 40° au niveau 2 (5° plus tôt sur les versants NW à E)")]),
                 "rh-risque-E.jpg"),
           "Rouge seulement au-delà de la pente limite du niveau. Déconseillé : tout ce qui n'est pas rouge paraît "
           "permis, et ToolMap ferait la méthode à la place de l'utilisateur.", g3)
    screen("05-F-versants", "B · Seulement les versants du bulletin", ["Variante", "Q4-B"],
           phone(risk_banner("B"), "rh-risque-versants.jpg"),
           "Comme 05-B, sans les autres versants : la carte est plus lisible, mais une pente raide tournée au sud "
           "reste sans couleur et peut se lire « sans danger ».", g3)

    fiche_risk = (
        '<div class="sheet">' + head("Risque d" + Q + "avalanche", "Rando Hiver (modifié) · 1re carte sur 6",
                                     back=True)
        + '<div class="top1"><img src="img/vignette-risque-grande.png" alt=""><div><div class="tt">Actif au zoom 14'
          '</div><div class="ts">Visible à tous les zooms</div></div><span class="sw" style="top:33px"></span></div>'
        + frow("warning", "Bulletin du Mont-Blanc", f"3 au-dessus de 2200{NB}m, 2 en dessous · 8 déc. à 16:00",
               new=True)
        + opacity_block(100, 1.0)
        + frow("tune", "Conditions d" + Q + "affichage", "Tous les zooms · toutes altitudes")
        + frow("palette", "Couleurs", "Échelle chaude, sans vert · normal", new=True)
        + frow("landscape", "Pente minimale", "30° · les pentes plus douces restent sans couleur", new=True)
        + order_row("1re", 6)
        + frow("more", "Plus", "Détails · mettre à jour · ne plus afficher") + '<div class="end"></div></div>')
    screen("06-fiche-risque", "La fiche de la couche", ["Proposé", "Q3", "Q4-C"],
           phone(fiche_risk, "rh-risque-B-cartes.jpg"),
           "La fiche d'un calque comme aujourd'hui (01-actuel-fiche), pour la couche ajoutée en tête de « Rando "
           "Hiver » (le favori est alors « modifié »). Lignes nouvelles, sur fond vert pâle : <b>Bulletin du "
           "Mont-Blanc</b> (ouvre 06-bulletin), le jeu de couleurs dans « Couleurs », et <b>Pente minimale</b> "
           "seulement si la question 4 choisit C.", g3)

    bulletin = (
        '<div class="sheet">' + head("Bulletin du Mont-Blanc", "Météo-France · risque d" + Q + "avalanche", back=True)
        + '<div style="padding:14px 16px 10px">'
        '<div class="note">Publié le 8 déc. à 16:00 · valable jusqu' + Q + 'au 9 déc. à 16:00</div>'
        '<div style="display:flex;gap:16px;margin-top:12px;align-items:center">'
        f'<div style="flex:none">{rose(["NW", "N", "NE", "E"], 84, None)}</div><div style="flex:1">'
        f'<div style="display:flex;align-items:center;gap:10px;font-size:16.5px;line-height:28px">'
        f'{lvbox(SETS["B"][2], 3)}au-dessus de 2200{NB}m</div>'
        f'<div style="display:flex;align-items:center;gap:10px;font-size:16.5px;line-height:28px">'
        f'{lvbox(SETS["B"][1], 2)}en dessous</div>'
        '<div class="note" style="margin-top:2px">Pentes les plus exposées : NW à E</div></div></div>'
        '<div class="note" style="margin-top:12px"><b style="color:#122027;font-weight:500">Dans la journée :</b> '
        f'2 le matin, 3 l{Q}après-midi au-dessus de 2200{NB}m. La carte montre le plus fort de la journée, 3.</div>'
        f'<div class="note" style="margin-top:8px"><b style="color:#122027;font-weight:500">Neige :</b> dès 1400{NB}m '
        f'au nord, 1800{NB}m au sud.</div>'
        f'<div class="note" style="margin-top:8px"><b style="color:#122027;font-weight:500">Demain :</b> 3, stable.'
        '</div></div>'
        + frow("open", "Bulletin complet", "Le texte de Météo-France, avec les avalanches attendues")
        + frow("download", "Mettre à jour", "Reçu le 8 déc. à 16:12", end=None) + '<div class="end"></div></div>')
    screen("06-bulletin", "Le bulletin, depuis la fiche ou « Détails »", ["Proposé", "Q5-A"],
           phone(bulletin, "rh-risque-B-cartes.jpg"),
           "Le bulletin en clair, heures en HH:mm. « Dans la journée » : la carte garde le niveau le plus fort de la "
           "journée (question 5, A). « Bulletin complet » ouvre le texte de Météo-France. ← revient à la fiche.", g3)

    screen("06-sans-bulletin", "Pas de bulletin valable", ["Proposé", "Q13"],
           phone(banner("Bulletin du 7 déc. expiré", [
               ("b2", "Pentes de 30° et plus en gris : aucun niveau sans bulletin valable."),
               ("b3", "Connectez-vous pour le mettre à jour.")], action="Réessayer", cls="grey"),
               "rh-sans-bulletin.jpg"),
           "Bulletin expiré, absent ou illisible : aucune couleur de niveau, les pentes de 30° et plus en <b>gris</b> "
           "uni, sans hachures (dans Croquis, les hachures ont déjà un sens : « Hachures rouges : Interdit »).", g3)

    screen("20-nuit", "Sous le « Mode nuit » du Menu", ["Proposé", "Q13"],
           phone(risk_banner("B"), "rh-nuit.jpg"),
           "Menu ▸ <b>Mode nuit</b> assombrit les cartes à 60 % ; les traces et les menus restent (AppSettings). La "
           "couche de risque s'assombrit avec les autres cartes : le 3 orange reste lisible, le 2 jaune tourne à "
           "l'ocre. La légende ne s'assombrit pas.", g3)
    screen("20-sombre", "Thème sombre : le haut de l'écran", ["Proposé", "Q13"],
           phone(pills_dark() + risk_banner("B", dark=True), "rh-risque-B.jpg", cls="top"),
           "En thème sombre, la légende prend les couleurs des pastilles et des panneaux sombres (capture "
           "position-panneau-sombre) ; la carte et ses couleurs de risque ne changent pas. Seul le haut de l'écran "
           "est montré : le reste est celui de 05-B.", g3)

    # --- Q3, Q4, Q8 -------------------------------------------------------------------------------------------
    ign_leg = ('<div class="lv ign">' + "".join(
        f'<span class="on{" w" if i >= 2 else ""}" style="background:{c}">{esc(t.format(NB=NB))}</span>'
        for i, (t, c) in enumerate(IGN_LEGEND)) + '</div>')
    screen("08-ign-bulletin", "A · IGN Pentes selon le bulletin", ["Proposé", "Recommandé", "Q6-A", "Q3-D",
                                                                 "Approché : carte"],
           phone(banner("IGN Pentes · bulletin Mont-Blanc", [
               ("b2", f"Versants NW à E : 75{NB}% au-dessus de 2200{NB}m (niveau 3), 55{NB}% en dessous ; 30{NB}% "
                      "ailleurs"),
               ("b3", "Météo-France, 8 déc. à 16:00 · les couleurs disent la pente")], ign_leg),
               "rh-ign-bulletin.jpg"),
           "IGN Pentes garde ses couleurs (elles disent la pente) ; le bulletin règle seulement son opacité. Les "
           "autres calques de « Rando Hiver » ne bougent pas ; zoom « dès 13 » inchangé. <span class=w>Carte "
           "approchée : opacité d'IGN Pentes changée par calcul sur la capture. La tache orange floue en haut à "
           "gauche est une tuile floue de la capture, renforcée elle aussi.</span>", g4)
    screen("08-B-ign-niveaux", "B · IGN Pentes aux couleurs du niveau", ["Variante", "Q6-B", "Approché : carte"],
           phone(banner("IGN Pentes aux couleurs du niveau · Mont-Blanc", [
               ("b2", f"Orange : 3 au-dessus de 2200{NB}m · jaune : 2 en dessous · mêmes opacités que A")],
               level_chips(SETS["B"])), "rh-ign-niveaux.jpg"),
           "Les pentes d'IGN Pentes prennent la couleur du niveau : la même carte voudrait dire tantôt la pente, "
           "tantôt le risque, et ses classes 30 / 35 / 40 / 45° disparaissent. <span class=w>Carte approchée, "
           "comme A.</span>", g4)

    screen("09-neige-actuel", "SnowBase Map aujourd'hui", ["Aujourd'hui", "Capture"],
           phone(capture_img("conditions-snowbase")),
           "Capture : dans « Rando Hiver », SnowBase Map s'affiche à tous les zooms, au-dessus de 1550 m sur tous "
           "les versants. Sans plage de zoom, ni ET / OU ni phrase.", g4)
    snow = ('<div class="row" style="height:126px"><div class="lb">Neige du bulletin</div>'
            + pill("limite du jour")
            + f'<span class="rm">{icon("close")}</span>'
            '<div class="rnote" style="top:64px"><b>Mont-Blanc, 8 déc. :</b> dès 1400 m au nord, 1800 m au sud, '
            '1600 m à l' + Q + 'est et à l' + Q + 'ouest. Sans bulletin valable : l' + Q + 'altitude ci-dessus, dès '
            '1550 m.</div></div>')
    p = cond_panel("SnowBase Map", zoom_row(None) + altitude_rows(1550) + snow)
    screen("09-neige-propose", "A · SnowBase Map au-dessus de la neige du bulletin",
           ["Proposé", "Recommandé", "Q7-A"],
           phone(dock(p), "rh.jpg"),
           "La condition <b>Neige du bulletin</b> ajoutée à SnowBase Map : sa limite basse suit l'enneigement du "
           "bulletin, versant par versant ; l'altitude « dès 1550 m » reste le repli sans bulletin. <span class=w>"
           "Carte non retouchée : sans la capture de « Rando Hiver » sans SnowBase Map, la nouvelle limite ne peut "
           "pas se montrer.</span>", g4)

    rows15a = (layer_row(*LAYERS[0], sub="selon le bulletin", new=True) + layer_row(*LAYERS[1])
               + layer_row(*LAYERS[2]) + layer_row(*LAYERS[3], sub="au-dessus de la neige du bulletin", new=True)
               + layer_row(*LAYERS[4]))
    screen("15-calques-A", "A · « Rando Hiver » suit le bulletin", ["Proposé", "Recommandé", "Q8-A"],
           phone(layers_sheet(rows15a, "Rando Hiver", 5, 5), "rh-cartes.jpg"),
           "Les mêmes cinq cartes. Proposé : une ligne sous le nom des deux calques qui suivent le bulletin (fond "
           "vert pâle), dès que les bulletins sont réglés ; sans bulletin, les réglages d'aujourd'hui.", g4)
    rows15b = layer_row("Risque d" + Q + "avalanche", "vignette-risque.png", new=True) + rows15a
    screen("15-calques-B", "B · … et la couche de risque dans le favori", ["Variante", "Q8-B"],
           phone(layers_sheet(rows15b, "Rando Hiver", 6, 6), "rh-risque-B-cartes.jpg"),
           "Comme A, et la couche « Risque d'avalanche » en tête du favori fourni : six cartes.", g4)
    fiche15 = ('<div class="sheet">' + head("IGN Pentes (montagne)", "Rando Hiver · 1re carte sur 5", back=True)
               + '<div class="top1"><img src="img/vignette-ign-pentes-grande.png" alt=""><div><div class="tt">'
                 'Actif au zoom 14</div><div class="ts">Visible à partir du zoom 13</div></div>'
                 '<span class="sw" style="top:33px"></span></div>'
               + opacity_block(30, 0.30)
               + frow("warning", "Selon le bulletin", "75 % ou 55 % sur les versants du bulletin, 30 % ailleurs",
                      end=None, new=True, extra='<span class="sw" style="top:50%;margin-top:-16px"></span>',
                      style="padding-right:84px")
               + frow("tune", "Conditions d" + Q + "affichage", "À partir du zoom 13 · toutes altitudes")
               + frow("palette", "Couleurs", "Normal · couleurs d" + Q + "origine")
               + order_row("1re", 5)
               + frow("more", "Plus", "Détails · mettre à jour · ne plus afficher") + '<div class="end"></div></div>')
    screen("15-fiche", "A · La fiche d'IGN Pentes", ["Proposé", "Recommandé", "Q6-A", "Q8-A"],
           phone(fiche15, "rh-cartes.jpg"),
           "La fiche réelle (01-actuel-fiche) et une ligne nouvelle, <b>Selon le bulletin</b> (fond vert pâle), sous "
           "l'opacité qu'elle fait varier. Tout le reste est le texte d'aujourd'hui.", g4)

    # --- Q6: settings, catalogue, first activation --------------------------------------------------------------
    tabs = ('<div class="tabs"><span style="left:-8px">Position</span><span style="left:96px">Enregistreur</span>'
            '<span style="left:194px">Alertes</span><span class="on" style="left:290px">Avalanche</span>'
            '<span style="left:384px">Stockage</span><i style="left:248px;width:84px"></i></div>')
    settings = (
        '<div class="page"><img class="a" src="img/reglages-haut.png" style="left:0;top:0;width:411px;height:88px" '
        f'alt="">{tabs}<div class="a" style="left:0;right:0;top:136px">'
        f'<div class="srow"><span class="si">{icon("warning")}</span><div style="padding-right:64px"><div class="st">'
        'Bulletins d' + Q + 'avalanche</div><div class="ss">Pour la couche « Risque d' + Q + 'avalanche » et '
        'les calques qui suivent le bulletin</div></div><span class="sw"></span></div>'
        f'<div class="srow" style="min-height:50px"><span class="si">{icon("globe")}</span><div><div class="st">Source'
        '</div><div class="ss">Météo-France · massifs français</div></div></div>'
        f'<div class="srow" style="padding-bottom:4px"><span class="si">{icon("key")}</span><div><div class="st">Clé '
        'd' + Q + 'API Météo-France</div><div class="ss">Gratuite : un compte sur portail-api.meteofrance.fr, '
        'l' + Q + 'abonnement « Données Publiques BRA », puis la clé ici. Elle reste sur ce téléphone.</div></div>'
        '</div><div class="tf"><span class="fl">Clé</span>••••••••••••••••3f9a</div>'
        '<div style="margin:10px 16px 0 56px;display:flex;align-items:center;gap:12px">'
        f'<span class="btn tonal">Vérifier</span><span class="ss ok" style="font-size:14px">'
        f'{icon("check", 18, "#1B7F4B")}Valable · vérifiée le 8 déc. à 16:12</span></div>'
        f'<div class="srow" style="margin-top:8px"><span class="si">{icon("download")}</span><div style="padding-right:'
        '64px"><div class="st">Télécharger chaque jour</div><div class="ss">Les bulletins des massifs de vos zones '
        'hors ligne, vers 16:30</div></div><span class="sw"></span></div>'
        f'<div class="srow"><span class="si">{icon("history")}</span><div><div class="st">Garder</div>'
        '<div class="ss">7 jours · un bulletin expiré n' + Q + 'est jamais affiché</div></div></div>'
        f'<div class="srow" style="opacity:.55"><span class="si">{icon("public")}</span><div><div class="st">Autres '
        'pays</div><div class="ss">Suisse, Italie, Autriche… : dans une 2e étape</div></div></div></div></div>')
    screen("07-cle", "Réglages ▸ Avalanche", ["Proposé", "Recommandé", "Q9-A"],
           phone(settings),
           "Un onglet <b>Avalanche</b> de plus dans Réglages, entre Alertes et Stockage, avec la barre d'état comme "
           "les autres pages (en haut : pièce de la capture reglages-alertes). Le seul réglage de l'application qui "
           "demande une clé : chacun crée la sienne, aucune clé dans ToolMap. On y arrive aussi par la première "
           "activation (16) et par le bandeau « clé absente ».", g5)

    def catalogue(extra=""):
        groups = "".join(
            f'<div class="ghead"><div style="flex:1"><div class="gt">{esc(g)}</div></div>'
            f'<span style="color:#506169">{icon("expand", 20)}</span></div>'
            for g in ("Cartes OpenStreetMap", "France · Cartes officielles IGN", "Autres cartes"))
        return (
            '<div class="page" style="background:#EEF3F5"><img class="a" src="img/barre-etat.png" '
            'style="left:0;top:0;width:411px;height:24px" alt="">'
            f'<div class="appbar"><span class="a" style="left:16px;top:20px">{icon("back", color="#fff")}</span>'
            '<div class="t">Cartes disponibles</div><div class="s">Fond : IGN SCAN 25 Touristique · 4 calques</div>'
            f'<span class="a" style="right:60px;top:20px">{icon("search", color="#fff")}</span>'
            f'<span class="a" style="right:16px;top:20px">{icon("more", color="#fff")}</span></div>'
            '<div class="a" style="left:0;right:0;top:88px">'
            '<div class="seg" style="margin:12px 16px 4px"><div>Fonds de carte</div><div class="on">Calques</div></div>'
            + groups
            + '<div class="ghead"><div style="flex:1"><div class="gt">Calculées par ToolMap</div><div class="gc">'
              'Bulletins : Météo-France · relief : Mapzen, AWS Terrain Tiles</div></div>'
              f'<span style="color:#506169">{icon("chevron_up", 20)}</span></div>'
              '<div class="grp"><div class="mrow"><img src="img/vignette-risque-grande.png" alt=""><div class="mt">'
              'Risque d' + Q + 'avalanche<small>Zooms 0 à 22 · dessinée sur le téléphone</small></div>'
              '<span class="sw off" style="position:relative;right:0;flex:none"></span><span style="color:#122027">'
            + icon("more") + '</span></div></div></div>'
            f'<div class="efab">{icon("add")}Ajouter une carte</div>{extra}</div>')

    screen("17-catalogue", "Cartes disponibles ▸ Calques", ["Proposé", "Q9"],
           phone(catalogue()),
           "Où trouver la couche : un groupe nouveau, <b>Calculées par ToolMap</b>, après les groupes d'aujourd'hui "
           "(« Cartes OpenStreetMap », « France · Cartes officielles IGN », « Autres cartes », repliés ici). "
           "L'interrupteur l'ajoute en tête de la pile ; la première fois, il ouvre 16.", g5)
    warn = ('<div class="tx">Cette couche colore les pentes de <b>30° et plus</b> selon le bulletin de Météo-France '
            'de leur massif et de leur altitude.</div><div class="tx" style="margin-top:10px">Une pente sans couleur '
            '<b>n' + Q + 'est pas sûre</b> : le bulletin ne voit ni les plaques locales ni la neige du jour, et le '
            'relief est calculé au pas de 30 m.</div><div class="tx" style="margin-top:10px">Lisez le bulletin complet '
            'avant de partir.</div>')
    screen("16-premiere-fois", "Première activation", ["Proposé", "Q13"],
           phone(catalogue(scrim_dialog("Risque d" + Q + "avalanche", warn, ["Annuler", "Afficher"], 238))),
           "Une seule fois, à la première activation (interrupteur de 17). Boutons en bleu foncé ; le voile couvre "
           "toute la page. Sans clé réglée, « Afficher » mène d'abord à Réglages ▸ Avalanche (07).", g5)

    # --- Q9, Q10, Q11: zone and season ------------------------------------------------------------------------
    labels = json.load(open(os.path.join(IMG, "syn-labels.json")))
    massif_names = {"FR-01": "Chablais", "FR-03": "Mont-Blanc", "FR-05": "Beaufortain", "FR-06": "Haute-Tarentaise"}
    lab = ""
    for r, (x, y, _n) in labels["massifs"].items():
        if r in massif_names:
            x = min(max(x, 50.0), 360.0)
            y = min(max(y, 150.0), 825.0)
            lab += f'<span class="lbl f" style="left:{x:.1f}px;top:{y:.1f}px">{massif_names[r]}</span>'
    lab += ('<span class="lbl" style="left:300px;top:250px">Suisse · régions du SLF</span>'
            '<span class="lbl" style="left:290px;top:700px">Vallée d' + Q + 'Aoste</span>')
    n_fr = sum(1 for r in labels["massifs"] if r.startswith("FR"))
    n_ch = sum(1 for r in labels["massifs"] if r.startswith("CH"))
    n_it = sum(1 for r in labels["massifs"] if r.startswith("IT"))
    massif_pills = pills_html("46.00000, 6.95000", "1:672,472", f"5{NB}km", f"1409{NB}m")
    screen("10-massifs", "Chaque massif son bulletin", ["Proposé", "Exemple", "Dessiné : fond"],
           phone(massif_pills + lab + map_chrome(), "syn-massifs.jpg"),
           f"Au zoom 11 autour de Chamonix : {n_fr} massifs français, {n_ch} régions suisses et {n_it} régions de "
           f"la Vallée d'Aoste, {n_fr + n_ch + n_it} zones, chacune colorée par son propre bulletin (exemples). Les "
           "massifs français d'abord ; la Suisse et l'Italie viennent avec leurs bulletins, dans la 2e étape "
           "(P41.1.9). <span class=w>Fond dessiné d'après le relief (aucune capture à ce zoom) ; pastilles "
           "redessinées, + − ⇄ et barre du bas réels.</span>", g6)

    towns = labels["towns"]
    tl = "".join(f'<span class="lbl" style="left:{x}px;top:{y}px">{esc(n)}</span>' for n, (x, y) in towns.items())
    pays_pills = pills_html("46.02000, 7.30000", "1:1,344,944", f"10{NB}km", f"1409{NB}m")
    example = ("<b>Exemple qui suppose deux cartes ajoutées par l'utilisateur</b> : une carte suisse (Swisstopo, du "
               "« Catalogue en ligne ») et une carte italienne importée (.aqx), au-dessus d'IGN SCAN 25 Touristique ; "
               "« Cartes disponibles » n'en a aucune. ")
    screen("11-pays-actuel", "Chamonix – Zermatt aujourd'hui", ["Aujourd'hui", "Exemple", "Dessiné : fond"],
           phone(pays_pills + tl + map_chrome(), "syn-pays-actuel.jpg"),
           example + "Aujourd'hui la carte du dessus couvre aussi les pays voisins (ici en blanc hors de la Suisse). "
           "<span class=w>Cartes dessinées d'après le relief.</span>", g6)
    screen("11-pays-propose", "Chaque carte s'arrête à sa frontière", ["Proposé", "Exemple", "Dessiné : fond"],
           phone(pays_pills + tl + map_chrome(), "syn-pays-propose.jpg"),
           example + "Avec une zone « Suisse » sur la carte suisse et « Italie » sur l'italienne, chaque carte "
           "s'arrête à sa frontière et la carte du dessous apparaît ailleurs : une seule carte continue. Une tuile "
           "hors de sa zone n'est ni lue ni téléchargée. Frontières en pointillés violets : ajoutées pour l'aperçu.",
           g6)

    def zone_sheet(layer, tab, content):
        tabs_html = "".join(f'<span class="{"on" if t == tab else ""}">{t}</span>'
                            for t in ("Pays", "Massif", "Croquis"))
        return (f'<div class="cp">{head("Zone du calque", layer, back=True)}<div class="body">'
                '<div style="display:flex;align-items:center;gap:12px;padding:14px 16px 0">'
                '<div class="seg" style="width:184px"><div class="on">Dedans</div><div>Dehors</div></div>'
                '<span class="note">appliqué tout de suite</span></div>'
                f'<div class="mtabs">{tabs_html}</div>{content}</div></div>')

    pays = ('<div class="crow" style="color:#506169;font-size:15px">' + icon("search", 20, "#506169")
            + 'Rechercher un pays</div>'
            '<div class="crow"><span class="cb"></span>France</div>'
            '<div class="crow"><span class="cb"></span>Italie</div>'
            '<div class="crow"><span class="cb on"></span>Suisse</div>'
            '<div class="crow"><span class="cb"></span>Liechtenstein</div>'
            '<div class="note" style="padding:6px 16px 6px">Contours des pays : © OpenStreetMap contributors</div>')
    screen("12-zone-pays", "Zone : un pays", ["Proposé", "Recommandé", "Q10-A", "Q11-A", "Exemple"],
           phone(pays_pills + tl + dock(zone_sheet("Carte suisse (exemple)", "Pays", pays)), "syn-pays-propose.jpg"),
           "Depuis la ligne Zone du panneau des conditions. La feuille prend la place du panneau et s'applique tout "
           "de suite, comme lui : pas d'Annuler / OK ; ← revient aux conditions. Mention « © OpenStreetMap "
           "contributors », comme dans le catalogue.", g6)
    massif = ('<div class="crow" style="color:#506169;font-size:15px">' + icon("search", 20, "#506169")
              + 'Rechercher un massif</div>'
              '<div class="note" style="padding:2px 16px 0;font-weight:500;color:#163A4A">France · Météo-France</div>'
              '<div class="crow"><span class="cb"></span>Chablais</div>'
              '<div class="crow"><span class="cb on"></span>Mont-Blanc</div>'
              '<div class="crow"><span class="cb"></span>Beaufortain</div>'
              '<div class="note" style="padding:2px 16px 0;font-weight:500;color:#163A4A">Suisse · SLF '
              '(2e étape)</div><div class="crow dis"><span class="cb"></span>Bas-Valais, partie ouest</div>'
              '<div class="note" style="padding:6px 16px 6px">Contours des massifs : EAWS (CC0)</div>')
    screen("12-zone-massif", "Zone : un massif", ["Proposé", "Q10-A", "Dessiné : fond"],
           phone(massif_pills + dock(zone_sheet("IGN Pentes (montagne)", "Massif", massif)), "syn-massif-ign.jpg"),
           "L'onglet Massif : les massifs des bulletins, groupés par service. Ici IGN Pentes seulement dans le "
           "massif du Mont-Blanc (contour bleu foncé ajouté pour l'aperçu). <span class=w>Fond dessiné d'après le "
           "relief.</span>", g6)

    zone_pts = " ".join(f"{x / DP:.1f},{y / DP:.1f}" for x, y in ZONE_PX)
    shape = (f'<svg class="a" style="left:0;top:0" width="411" height="914"><polygon points="{zone_pts}" '
             'fill="rgba(30,136,229,.10)" stroke="#1E88E5" stroke-width="2.6"/></svg>')
    croquis = ('<div class="crow"><span class="rb on"></span><span>Croquis du 8 déc. · zone 1<small>Contour seul, '
               'bleu · 6 points</small></span></div>'
               '<div class="crow"><span class="rb"></span><span>Croquis du 2 déc. · zone 1<small>Plein, gris · '
               '9 points</small></span></div>'
               '<div class="note" style="padding:6px 16px 8px">La zone garde une copie du contour : la supprimer de '
               'Croquis ne change pas le calque. Nouvelle zone : Traces ▸ Croquis, outil Forme ▸ Zone.</div>')
    screen("13-zone-forme", "Zone : une zone de Croquis", ["Proposé", "Recommandé", "Q10-A", "Approché : carte"],
           phone(shape + dock(zone_sheet("IGN Pentes (montagne)", "Croquis", croquis)), "rh-zone-forme.jpg"),
           "L'onglet <b>Croquis</b> liste les zones tracées avec l'outil Forme ▸ Zone (Traces ▸ Croquis, capture "
           "croquis-forme-zone). IGN Pentes ne reste que dedans. Le contour s'affiche tant que la feuille est "
           "ouverte. " + APPROX_IGN.replace("retirée de la capture", "retirée hors de la zone"), g6)

    season_rows = (zoom_row(13) + altitude_rows(None)
                   + '<div class="row" style="height:62px"><div class="lb">Saison</div>' + pill("1 déc. au 30 avr.")
                   + f'<span class="rm">{icon("close")}</span></div>')
    sbg = dock(cond_panel("IGN Pentes (montagne)", season_rows,
                          "Visible à partir du zoom 13, du 1er décembre au 30 avril seulement."))
    season_body = ('<div style="display:flex;gap:16px"><div class="fld focus" style="flex:1"><span class="fl">Du'
                   '</span>1 déc.</div><div class="fld" style="flex:1"><span class="fl" style="color:#506169">Au'
                   '</span>30 avr.</div></div><div class="help">chaque année · vide = toute l' + Q + 'année</div>'
                   '<div class="chipr" style="padding:12px 0 0"><span class="chip on">Hiver</span><span class="chip">'
                   'Été</span><span class="chip">Saison des bulletins</span><span class="chip">Toute l' + Q
                   + 'année</span></div>')
    screen("14-saison", "A · Saison du jour au jour", ["Proposé", "Recommandé", "Q12-A"],
           phone(sbg + scrim_dialog("Saison du calque", season_body, ["Annuler", "OK"], 220), "rh.jpg"),
           "Comme « Zoom du calque » : Du / Au, aide, Annuler / OK ; des préréglages en puces (Hiver : 1er décembre "
           "au 30 avril ; Saison des bulletins : 1er novembre au 31 mai). Hors saison, le calque s'éteint comme hors "
           "de sa plage de zoom.", g6)
    months = "".join(f'<span class="chip{" on" if m in ("déc.", "janv.", "févr.", "mars", "avr.") else ""}">{m}</span>'
                     for m in ("janv.", "févr.", "mars", "avr.", "mai", "juin", "juil.", "août", "sept.", "oct.",
                               "nov.", "déc."))
    screen("14-B-mois", "B · Par mois entiers", ["Variante", "Q12-B"],
           phone(sbg + scrim_dialog("Saison du calque", f'<div class="chipr" style="padding:0">{months}</div>'
                                    '<div class="help" style="margin-left:0">décembre à avril, chaque année</div>',
                                    ["Annuler", "OK"], 250), "rh.jpg"),
           "Douze puces, les mois cochés : simple, mais pas de saison du 15 décembre au 15 avril.", g6)
    presets = "".join(f'<div class="crow" style="padding:4px 0"><span class="rb{" on" if i == 0 else ""}"></span>'
                      f'<span>{a}<small>{b}</small></span></div>'
                      for i, (a, b) in enumerate([("Hiver", "1er décembre au 30 avril"),
                                                  ("Été", "1er juin au 30 septembre"),
                                                  ("Saison des bulletins", "1er novembre au 31 mai"),
                                                  ("Toute l" + Q + "année", "")]))
    screen("14-C-prereglages", "C · Préréglages seulement", ["Variante", "Q12-C"],
           phone(sbg + scrim_dialog("Saison du calque", presets, ["Annuler", "OK"], 250), "rh.jpg"),
           "Quatre choix fixes : le plus simple, mais aucune autre période.", g6)

    # --- Q15, Q16 -----------------------------------------------------------------------------------------------
    roses = ('<div style="display:flex;gap:36px;align-items:flex-start;padding:8px 4px 4px">'
             f'<div style="text-align:center;width:190px">{rose(["NW", "N", "NE", "E"], 150, None, font=13)}'
             '<div class="note" style="margin-top:8px"><b style="color:#122027;font-weight:500">A · N, NE, E, SE, S, '
             'SW, W, NW</b><br>les lettres de l' + Q + 'application aujourd' + Q + 'hui (« cap 265° W »)</div></div>'
             f'<div style="text-align:center;width:190px">{rose(["NW", "N", "NE", "E"], 150, None, SECT_FR, font=13)}'
             '<div class="note" style="margin-top:8px"><b style="color:#122027;font-weight:500">B · N, NE, E, SE, S, '
             'SO, O, NO</b><br>en français, partout (le cap compris)</div></div></div>')
    screen("18-points-cardinaux", "Les lettres des versants", ["Q14"], roses,
           "Les nouveaux écrans écrivent les versants comme l'application écrit le cap aujourd'hui (liste N, NE, E, "
           "SE, S, SW, W, NW de <code>core/…/geo/Navigation.kt</code>) ; B passerait toute l'application en "
           "français.", g7)

    def quick_menu(second_line):
        tip_x, tip_y = 205.7, 457.1 - 15.0
        left = tip_x - 150
        return (f'<div class="qm" style="left:{left:.1f}px;bottom:{914 - tip_y + 8:.1f}px">'
                '<div class="tile">'
                f'<div class="tl">{icon("pin", 18, "#122027")}<span style="flex:1">45.97860, 6.95670</span>'
                f'{icon("expand", 22, "#3D4D54")}</div>'
                f'<div class="tl m">{icon("terrain", 18, "#122027")}<span>{second_line}</span></div></div>'
                f'<div class="mi">{icon("gps", 22)}Définir comme cible</div>'
                f'<div class="mi">{icon("add_location", 22)}Créer un waypoint…</div>'
                f'<div class="mi">{icon("ruler", 22)}Mesurer depuis ici</div>'
                '<div class="ic3">'
                f'<div>{icon("copy", 22)}Copier</div>'
                f'<div>{icon("share", 22)}Partager</div><div>{icon("open", 22)}Ouvrir avec</div></div></div>'
                f'<div class="qtip" style="left:{tip_x - 9:.1f}px;top:{tip_y - 8:.1f}px"></div>')

    screen("19-menu-rapide-actuel", "Menu rapide du centre aujourd'hui", ["Aujourd'hui", "Dessiné : d'après le code"],
           phone(quick_menu(f"1854{NB}m · relief"), "rh.jpg"),
           "Le menu qui s'ouvre en touchant l'anneau du centre (<code>CenterQuickMenu</code>) : coordonnées, "
           "altitude du relief, trois commandes, trois icônes. <span class=w>Dessiné d'après le code : aucune "
           "capture de ce menu (icônes approchées).</span>", g7)
    screen("19-menu-rapide", "A · Pente et versant dans le menu rapide", ["Proposé", "Recommandé", "Q15-A"],
           phone(quick_menu(f"1854{NB}m · <b>pente 35° SW</b> · relief"), "rh.jpg"),
           "La même ligne avec la pente et le versant du centre, tirés du même relief que l'altitude (« relief » "
           "vaut pour les trois) ; en pourcents selon le réglage : « pente 70 % SW ». Surligné jaune pour l'aperçu "
           "seulement.", g7)


# Zone shape of the « Croquis » example, in px of the capture (real_maps.ZONE_PX).
ZONE_PX = [(560, 760), (905, 700), (1010, 1060), (900, 1500), (640, 1580), (470, 1250)]


# ---------------------------------------------------------------------------------------------------------------
# Pages
# ---------------------------------------------------------------------------------------------------------------

def page(body, title):
    return (f'<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>{esc(title)}</title>'
            f'<link rel="stylesheet" href="ecran.css"></head><body>{body}</body></html>')


def card(s):
    wide = "" if s["body"].startswith('<div class="phone') else " wide"
    return (f'<div class="card{wide}"><div class="tags">{tagline(s["tags"])}</div><h1><span class="no">{s["num"]}'
            f'</span>{esc(s["title"])}</h1>{s["body"]}<p class="cap">{s["cap"]}</p></div>')


def write():
    os.makedirs(SCREENS, exist_ok=True)
    os.makedirs(IMG, exist_ok=True)
    for name in ("rando-hiver-z14", "conditions-zoom-altitude-et-ou", "cartes-et-calques-rando-hiver",
                 "fiche-ign-pentes", "conditions-snowbase"):
        shutil.copyfile(os.path.join(CAPS, f"{name}.jpg"), os.path.join(IMG, f"cap-{name}.jpg"))
    risk_thumbs()
    build()
    with open(os.path.join(SCREENS, "ecran.css"), "w") as f:
        f.write(CSS)
    for old in os.listdir(SCREENS):
        if old.endswith(".html"):
            os.remove(os.path.join(SCREENS, old))
    for s in SCREENS_LIST:
        with open(os.path.join(SCREENS, s["name"] + ".html"), "w") as f:
            f.write(page(card(s), s["title"]))
    write_index()
    print(f"{len(SCREENS_LIST)} screens")


def risk_thumbs():
    """Thumbnails of the risk layer: a corner of the computed layer, framed like the real ones."""
    src = os.path.join(IMG, "rh-risque-B.jpg")
    im = Image.open(src).convert("RGB")
    small = im.crop((600, 1260, 760, 1420)).resize((80, 80), Image.LANCZOS)
    frame = Image.open(os.path.join(IMG, "vignette-pistes.png")).convert("RGB")
    out = frame.copy()
    out.paste(small.crop((0, 0, 80, 80)), (7, 7))
    out.save(os.path.join(IMG, "vignette-risque.png"), optimize=True)
    big = im.crop((600, 1260, 746, 1406))
    big.save(os.path.join(IMG, "vignette-risque-grande.png"), optimize=True)


def write_index():
    groups = []
    for s in SCREENS_LIST:
        if not groups or groups[-1][0] != s["group"]:
            groups.append((s["group"], []))
        groups[-1][1].append(s)
    parts = ['<div class="idx"><h1 style="font-size:24px">P41.1 et P41.2 — pente, avalanche, zone, saison : '
             'aperçus</h1><p class="cap">Deuxième version, sur les captures réelles de l' + Q + 'application '
             '(411 × 914 dp, 0.4.293). Chaque image ouvre son écran HTML. Questions : <code>questions.md</code> ; '
             'rapport : <code>rapport.md</code> ; spécification : <code>docs/specs/slope-zone-maps.md</code>.</p>']
    for title, items in groups:
        parts.append(f'<h2 style="font:500 19px Roboto;color:#163A4A;margin:28px 0 10px">{esc(title)}</h2>'
                     '<div style="display:flex;flex-wrap:wrap;gap:16px;align-items:flex-start">')
        for s in items:
            parts.append(f'<a href="ecrans/{s["name"]}.html" style="text-decoration:none;width:230px">'
                         f'<img src="{s["name"]}.png" style="width:230px;display:block;border-radius:6px;'
                         f'box-shadow:0 0 0 1px #B7C6CC" alt=""><div class="cap" style="margin-top:6px"><b>'
                         f'{esc(s["name"])}</b> · {esc(s["title"])}</div></a>')
        parts.append("</div>")
    parts.append("</div>")
    with open(os.path.join(OUT, "index.html"), "w") as f:
        f.write('<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>P41 — aperçus</title>'
                f'<link rel="stylesheet" href="ecrans/ecran.css"></head><body style="background:#F4F7F8">'
                f'{"".join(parts)}</body></html>')


# ---------------------------------------------------------------------------------------------------------------
# Calibration: three real screens drawn with the same pieces, to lay over the captures (calibrate.js)
# ---------------------------------------------------------------------------------------------------------------

def calibrate():
    write()
    p = cond_panel("SnowBase Map", zoom_row(None) + altitude_rows(1550), None, add=False)
    sheets = {
        "conditions-snowbase": phone(dock(p), "rh.jpg"),
        "cartes-et-calques-rando-hiver": phone(layers_sheet("".join(layer_row(n, t) for n, t in LAYERS),
                                                            "Rando Hiver", 5, 5), "rh-cartes.jpg"),
        "fiche-ign-pentes": phone(
            '<div class="sheet">' + head("IGN Pentes (montagne)", "Rando Hiver · 1re carte sur 5", back=True)
            + '<div class="top1"><img src="img/vignette-ign-pentes-grande.png" alt=""><div><div class="tt">'
              'Actif au zoom 14</div><div class="ts">Visible à partir du zoom 13</div></div>'
              '<span class="sw" style="top:33px"></span></div>' + opacity_block(30, 0.30)
            + frow("tune", "Conditions d" + Q + "affichage", "À partir du zoom 13 · toutes altitudes")
            + frow("palette", "Couleurs", "Normal · couleurs d" + Q + "origine") + order_row("1re", 5)
            + frow("more", "Plus", "Détails · mettre à jour · ne plus afficher") + '<div class="end"></div></div>',
            "rh-cartes.jpg"),
    }
    for name, body in sheets.items():
        with open(os.path.join(SCREENS, f"_calib-{name}.html"), "w") as f:
            f.write(page(body, name).replace("<body>", '<body style="margin:0">'))
    print("calibration pages: ecrans/_calib-*.html")


def compare(shots):
    """Lays each calibration shot (node capture.js ecrans <shots> --phone 2.625) over its capture: <name>-diff.png
    shows the capture left, the replica right and their mean in the middle."""
    for name in os.listdir(shots):
        if not (name.startswith("_calib-") and name.endswith(".png")):
            continue
        real = name[len("_calib-"):-len(".png")]
        a = Image.open(os.path.join(CAPS, real + ".jpg")).convert("RGB")
        b = Image.open(os.path.join(shots, name)).convert("RGB").resize(a.size, Image.LANCZOS)
        out = Image.new("RGB", (a.width * 3, a.height), "white")
        out.paste(a, (0, 0))
        out.paste(Image.blend(a, b, 0.5), (a.width, 0))
        out.paste(b, (a.width * 2, 0))
        out.resize((out.width // 3, out.height // 3), Image.LANCZOS).save(os.path.join(shots, real + "-diff.png"))
        print(real)


# ---------------------------------------------------------------------------------------------------------------
# PNG: 256 colours with the colours of the interface kept exact
# ---------------------------------------------------------------------------------------------------------------

def ui_colours():
    text = CSS + open(__file__, encoding="utf-8").read()
    found = sorted(set(h.upper() for h in re.findall(r"#([0-9A-Fa-f]{6})\b", text)))
    cols = [tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) for h in found]
    cols += [(255, 255, 255), (0, 0, 0)]
    return sorted(set(cols))[:110]


def pack():
    fixed = ui_colours()
    total = 0
    for name in sorted(os.listdir(OUT)):
        if not name.endswith(".png"):
            continue
        path = os.path.join(OUT, name)
        img = Image.open(path).convert("RGB")
        adaptive = img.quantize(colors=256 - len(fixed), method=Image.Quantize.MEDIANCUT)
        palette = [c for rgb in fixed for c in rgb] + adaptive.getpalette()[:3 * (256 - len(fixed))]
        palette += [0] * (768 - len(palette))
        pal = Image.new("P", (1, 1))
        pal.putpalette(palette)
        img.quantize(palette=pal, dither=Image.Dither.FLOYDSTEINBERG).save(path, optimize=True)
        total += os.path.getsize(path)
    print(f"packed, {total / 1e6:.1f} MB")


if __name__ == "__main__":
    cmd = sys.argv[1] if len(sys.argv) > 1 else "write"
    if cmd == "write":
        write()
    elif cmd == "pack":
        pack()
    elif cmd == "calibrate":
        calibrate()
    elif cmd == "compare":
        compare(sys.argv[2])
    else:
        raise SystemExit(__doc__)
