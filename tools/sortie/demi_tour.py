#!/usr/bin/env python3
"""Design prototype of P41.6 (latest turnaround time), session p41-sortie, 2026-12-08.

Not app code: it checks the numbers of docs/specs/sortie.md and of the previews in docs/previews/p41-sortie/.
Made-up outing from the centre of Chamonix (45.9237, 6.8694, 1041 m: the point of the session p41-relief, so that the
sun times are the same), up to a made-up summit at 1932 m, Tuesday 8 December 2026.

    python3 tools/sortie/demi_tour.py

What it shows:
- the time left by DIN 33466 (the rule of the app today) and by a learned pace (flat, up, down, pauses, today);
- sunset and end of civil dusk by the NOAA algorithm, the one of the Library engine `astro-soleil-lune`; the last
  direct sun behind the ridges (16:06) is taken from p41-relief, which computes it from the relief around the point;
- the latest turnaround time: the last moment at which turning back still brings the walker to the start before
  the night, found by bisection along the planned way (spec § 2.4).
"""

import datetime
import math
import zoneinfo

ZONE = zoneinfo.ZoneInfo("Europe/Paris")
DAY = datetime.date(2026, 12, 8)
LAT, LON = 45.9237, 6.8694  # centre of Chamonix, as in p41-relief
RIDGES = datetime.datetime(2026, 12, 8, 16, 6, tzinfo=ZONE)  # last direct sun there, from p41-relief


# ---- pace -----------------------------------------------------------------------------------------------------------


class Pace:
    """Speeds of DIN 33466 or learned ones; `today` and `pauses` multiply the moving time."""

    def __init__(self, flat_kmh, up_mh, down_mh, today=1.0, pauses=0.0):
        self.flat_kmh, self.up_mh, self.down_mh = flat_kmh, up_mh, down_mh
        self.today, self.pauses = today, pauses

    def hours(self, km, up_m, down_m):
        """DIN 33466 form: the longer of the horizontal and vertical times plus half of the shorter one."""
        horizontal = km / self.flat_kmh
        vertical = up_m / self.up_mh + down_m / self.down_mh
        moving = max(horizontal, vertical) + min(horizontal, vertical) / 2
        return moving * self.today * (1 + self.pauses)


DIN = Pace(4.0, 300.0, 500.0)
LEARNED = Pace(4.2, 330.0, 480.0, today=1.15, pauses=0.12)


# ---- the outing -----------------------------------------------------------------------------------------------------

START = datetime.datetime(2026, 12, 8, 9, 7, tzinfo=ZONE)
NOW = datetime.datetime(2026, 12, 8, 12, 5, tzinfo=ZONE)
START_ELE = 1041.0  # the car park
WALKED_KM, WALKED_UP_M, WALKED_DOWN_M = 5.2, 520.0, 50.0  # from the car park to here, as recorded
LEFT_KM, LEFT_UP_M = 3.06, 421.0  # from here to the summit, the way of « Aller vers »
HERE_ELE = START_ELE + WALKED_UP_M - WALKED_DOWN_M  # 1511 m
SUMMIT_ELE = HERE_ELE + LEFT_UP_M  # 1932 m


def back_hours(pace, x_km):
    """Time from the point x_km further along the way back to the car park, by the same way (climbs become descents)."""
    up_per_km = LEFT_UP_M / LEFT_KM
    return pace.hours(WALKED_KM + x_km, WALKED_DOWN_M, WALKED_UP_M + up_per_km * x_km)


def ahead_hours(pace, x_km):
    """Time from here to the point x_km further along the way (a steady slope: a prototype, not the app)."""
    up_per_km = LEFT_UP_M / LEFT_KM
    return pace.hours(x_km, up_per_km * x_km, 0.0)


def turnaround(pace, night, now=NOW):
    """The last (time, km) at which turning back reaches the car park by `night`, from « here » (5.2 km of the trail)
    at `now`; None if even now is too late."""

    def home(x_km):
        return now + datetime.timedelta(hours=ahead_hours(pace, x_km) + back_hours(pace, x_km))

    if home(0.0) > night:
        return None
    if home(LEFT_KM) <= night:
        # The summit is reached in time: the deadline is the latest time to leave it.
        return night - datetime.timedelta(hours=back_hours(pace, LEFT_KM)), LEFT_KM
    lo, hi = 0.0, LEFT_KM
    for _ in range(60):
        mid = (lo + hi) / 2
        if home(mid) <= night:
            lo = mid
        else:
            hi = mid
    return now + datetime.timedelta(hours=ahead_hours(pace, lo)), lo


# ---- sun (NOAA, as SolarCalculator of the Library) ------------------------------------------------------------------


def julian_day(day):
    y, m, d = day.year, day.month, day.day
    if m <= 2:
        y, m = y - 1, m + 12
    a = y // 100
    b = 2 - a + a // 4
    return int(365.25 * (y + 4716)) + int(30.6001 * (m + 1)) + d + b - 1524.5


def sun_event(day, lat, lon, zenith):
    """Evening time (local) at which the sun centre reaches `zenith` degrees: 90.833 sunset, 96 civil dusk."""

    def utc_minutes(guess):
        t = (julian_day(day) + guess / 1440.0 - 2451545.0) / 36525.0
        l0 = (280.46646 + t * (36000.76983 + 0.0003032 * t)) % 360
        m = 357.52911 + t * (35999.05029 - 0.0001537 * t)
        e = 0.016708634 - t * (0.000042037 + 0.0000001267 * t)
        c = (
            math.sin(math.radians(m)) * (1.914602 - t * (0.004817 + 0.000014 * t))
            + math.sin(math.radians(2 * m)) * (0.019993 - 0.000101 * t)
            + math.sin(math.radians(3 * m)) * 0.000289
        )
        omega = 125.04 - 1934.136 * t
        lam = l0 + c - 0.00569 - 0.00478 * math.sin(math.radians(omega))
        eps0 = 23 + (26 + (21.448 - t * (46.815 + t * (0.00059 - t * 0.001813))) / 60) / 60
        eps = eps0 + 0.00256 * math.cos(math.radians(omega))
        decl = math.degrees(math.asin(math.sin(math.radians(eps)) * math.sin(math.radians(lam))))
        y = math.tan(math.radians(eps / 2)) ** 2
        eot = 4 * math.degrees(
            y * math.sin(2 * math.radians(l0))
            - 2 * e * math.sin(math.radians(m))
            + 4 * e * y * math.sin(math.radians(m)) * math.cos(2 * math.radians(l0))
            - 0.5 * y * y * math.sin(4 * math.radians(l0))
            - 1.25 * e * e * math.sin(2 * math.radians(m))
        )
        cos_h = math.cos(math.radians(zenith)) / (
            math.cos(math.radians(lat)) * math.cos(math.radians(decl))
        ) - math.tan(math.radians(lat)) * math.tan(math.radians(decl))
        hour_angle = math.degrees(math.acos(cos_h))
        return 720 - 4 * lon - eot + 4 * hour_angle

    minutes = 1000.0
    for _ in range(5):
        minutes = utc_minutes(minutes)
    start = datetime.datetime(day.year, day.month, day.day, tzinfo=datetime.timezone.utc)
    return (start + datetime.timedelta(minutes=minutes)).astimezone(ZONE)


# ---- report ---------------------------------------------------------------------------------------------------------


def hm(hours):
    total = round(hours * 60)
    return f"{total // 60} h {total % 60:02d}"


def clock(t):
    return t.strftime("%H:%M")


def floor5(t):
    return t.replace(minute=t.minute - t.minute % 5, second=0, microsecond=0)


def nearest(t):
    """The time to the nearest minute, as the screens give an arrival."""
    return (t + datetime.timedelta(seconds=30)).replace(second=0, microsecond=0)


def at(t):
    return clock(nearest(t))


def main():
    sunset = sun_event(DAY, LAT, LON, 90.833)
    dusk = sun_event(DAY, LAT, LON, 96.0)
    print(f"Soleil le {DAY} au centre de Chamonix ({LAT}, {LON}) : coucher {at(sunset)}, fin du crépuscule civil "
          f"{at(dusk)} ; dernier soleil derrière les crêtes {clock(RIDGES)} (p41-relief)")
    print(f"Départ {clock(START)} du parking ({START_ELE:.0f} m) ; à {clock(NOW)} : {WALKED_KM} km, "
          f"↑ {WALKED_UP_M:.0f} m, ↓ {WALKED_DOWN_M:.0f} m faits, {HERE_ELE:.0f} m ; sommet à {LEFT_KM} km, "
          f"↑ {LEFT_UP_M:.0f} m, {SUMMIT_ELE:.0f} m")
    nights = (
        ("dernier soleil derrière les crêtes (choix du 2026-12-08)", RIDGES),
        ("dernier soleil, marge 15 min,", RIDGES - datetime.timedelta(minutes=15)),
        ("dernier soleil, marge 30 min,", RIDGES - datetime.timedelta(minutes=30)),
        ("coucher (repli sans altitudes, question 15 A)", sunset),
        ("coucher moins 30 min (question 15 B),", sunset - datetime.timedelta(minutes=30)),
        ("fin du crépuscule civil", dusk),
    )
    for name, pace in (("règle DIN 33466", DIN), ("allure apprise", LEARNED)):
        up = ahead_hours(pace, LEFT_KM)
        down = back_hours(pace, LEFT_KM)
        summit = NOW + datetime.timedelta(hours=up)
        home = summit + datetime.timedelta(hours=down)
        back_now = back_hours(pace, 0.0)
        print(f"\n{name} : sommet en {hm(up)} ({at(summit)}), retour au parking en {hm(down)} ({at(home)})")
        print(f"  revenir maintenant par le même chemin : {hm(back_now)}, au parking à "
              f"{at(NOW + datetime.timedelta(hours=back_now))}")
        whole_up = pace.hours(WALKED_KM + LEFT_KM, WALKED_UP_M + LEFT_UP_M, WALKED_DOWN_M)
        whole_down = pace.hours(WALKED_KM + LEFT_KM, WALKED_DOWN_M, WALKED_UP_M + LEFT_UP_M)
        print(f"  sortie entière depuis le parking à {clock(START)} : montée {hm(whole_up)}, descente "
              f"{hm(whole_down)}, retour à {at(START + datetime.timedelta(hours=whole_up + whole_down))}")
        for label, night in nights:
            found = turnaround(pace, night)
            if found is None:
                print(f"  {label} {at(night)} : même en faisant demi-tour à {clock(NOW)}, retour après la nuit")
                continue
            t, x = found
            where = "au sommet" if x >= LEFT_KM else f"à {x:.1f} km d'ici, vers {HERE_ELE + LEFT_UP_M / LEFT_KM * x:.0f} m"
            turn = floor5(t)
            x_turn = x if x >= LEFT_KM else None
            back = back_hours(pace, x) if x >= LEFT_KM else None
            print(f"  {label} {at(night)} : demi-tour avant {clock(turn)} (calcul {clock(t)}), {where}")


def position_at(pace, t, now=NOW):
    """How far beyond « here » (km) the walker is at time t, walking on from « here » at `now` at `pace` (bisection)."""
    lo, hi = 0.0, LEFT_KM
    for _ in range(60):
        mid = (lo + hi) / 2
        if now + datetime.timedelta(hours=ahead_hours(pace, mid)) <= t:
            lo = mid
        else:
            hi = mid
    return lo


def way_up_down(km):
    """Ascent and descent from the car park to the point `km` along the outward way (a steady slope per part)."""
    if km <= WALKED_KM:
        return WALKED_UP_M * km / WALKED_KM, WALKED_DOWN_M * km / WALKED_KM
    return WALKED_UP_M + LEFT_UP_M / LEFT_KM * (km - WALKED_KM), WALKED_DOWN_M


def ele_at(km):
    up, down = way_up_down(km)
    return START_ELE + up - down


def story(deadline=RIDGES, name="dernier soleil"):
    """The numbers of the previews, image by image (docs/previews/p41-sortie/), for the time not to pass."""
    normal = Pace(LEARNED.flat_kmh, LEARNED.up_mh, LEARNED.down_mh, today=1.0, pauses=LEARNED.pauses)
    total_km, total_up = WALKED_KM + LEFT_KM, WALKED_UP_M + LEFT_UP_M
    print(f"\n---- Les aperçus ({name} {clock(deadline)}) ----")
    # The start sheet at the car park, before setting off: no rhythm of the day yet.
    din_up = DIN.hours(total_km, total_up, WALKED_DOWN_M)
    up = normal.hours(total_km, total_up, WALKED_DOWN_M)
    down = normal.hours(total_km, WALKED_DOWN_M, total_up)
    home = START + datetime.timedelta(hours=up + down)
    print(f"Feuille de départ à {clock(START)} : {total_km:.2f} km, ↑ {total_up:.0f} m ; DIN {hm(din_up)} "
          f"(arrivée {at(START + datetime.timedelta(hours=din_up))}) ; apprise {hm(up)} "
          f"(arrivée {at(START + datetime.timedelta(hours=up))}), descente {hm(down)}, retour {at(home)}")

    def from_start(km):
        u, d = way_up_down(km)
        return START + datetime.timedelta(hours=normal.hours(km, u, d) + normal.hours(km, d, u))

    if from_start(total_km) > deadline:
        lo, hi = 0.0, total_km
        for _ in range(60):
            mid = (lo + hi) / 2
            if from_start(mid) <= deadline:
                lo = mid
            else:
                hi = mid
        u, d = way_up_down(lo)
        t = START + datetime.timedelta(hours=normal.hours(lo, u, d))
        print(f"  au départ, à l'allure habituelle : demi-tour avant {clock(floor5(t))} (calcul {clock(t)}), "
              f"à {lo:.2f} km du parking, vers {ele_at(lo):.0f} m")
    # The rhythm of the day at 12:05.
    expected = normal.hours(WALKED_KM, WALKED_UP_M, WALKED_DOWN_M)
    elapsed = (NOW - START).total_seconds() / 3600
    print(f"Rythme du jour à {clock(NOW)} : {hm(elapsed)} pour {hm(expected)} prévues, facteur {elapsed / expected:.3f}")
    t, x = turnaround(LEARNED, deadline)
    turn = floor5(t)
    print(f"Demi-tour à {clock(NOW)} : avant {clock(turn)} (calcul {clock(t)}), à {x:.2f} km d'ici, "
          f"vers {HERE_ELE + LEFT_UP_M / LEFT_KM * x:.0f} m")
    for label, when in (("bientôt (bande ambre)", turn - datetime.timedelta(minutes=30)), ("maintenant", turn)):
        x_at = position_at(LEARNED, when)
        left = ahead_hours(LEARNED, LEFT_KM) - ahead_hours(LEARNED, x_at)
        back = back_hours(LEARNED, x_at)
        km = WALKED_KM + x_at
        u, _ = way_up_down(km)
        print(f"À {clock(when)} ({label}) : {km:.2f} km du parking, ↑ {u:.0f} m faits, "
              f"{HERE_ELE + LEFT_UP_M / LEFT_KM * x_at:.0f} m ; sommet à {LEFT_KM - x_at:.2f} km, "
              f"↑ {LEFT_UP_M / LEFT_KM * (LEFT_KM - x_at):.0f} m, {hm(left)}, arrivée "
              f"{at(when + datetime.timedelta(hours=left))} ; demi-tour là : {km:.2f} km à refaire, {hm(back)}, "
              f"au parking à {at(when + datetime.timedelta(hours=back))}")
    # The return, followed from the turnaround (images 14, 14a, 14b).
    x_turn = position_at(LEARNED, turn)
    frozen = WALKED_KM + x_turn
    back = back_hours(LEARNED, x_turn)
    for minutes in (55,):
        when = turn + datetime.timedelta(minutes=minutes)
        lo, hi = 0.0, frozen
        for _ in range(60):
            mid = (lo + hi) / 2
            # Time to walk back `mid` km from the turnaround point, the same way, slopes reversed.
            done = back - back_hours_from(LEARNED, frozen - mid)
            if turn + datetime.timedelta(hours=done) <= when:
                lo = mid
            else:
                hi = mid
        where = frozen - lo
        u, d = way_up_down(frozen)
        u_here, d_here = way_up_down(where)
        # Walked back, the climbs of the way out are descents and its descents climbs.
        up_rec, down_rec = u + (d - d_here), d + (u - u_here)
        print(f"Retour suivi à {clock(when)} : {lo:.2f} km parcourus, {where:.2f} km restants sur {frozen:.2f} "
              f"(au km {where:.2f} depuis le parking, vers {ele_at(where):.0f} m), au parking à "
              f"{at(turn + datetime.timedelta(hours=back))} ; enregistrement {hm((when - START).total_seconds() / 3600)}"
              f" · {frozen + lo:.2f} km, ↑ {up_rec:.0f} m, ↓ {down_rec:.0f} m ; part faite {lo / frozen:.3f}")


def walked_back(turn, frozen, back, when):
    """How far (km) the walker has come back by `when`, from the turnaround at `turn` at `frozen` km of the trail, the
    way back taking `back` hours (the same way, slopes reversed; bisection)."""
    lo, hi = 0.0, frozen
    for _ in range(60):
        mid = (lo + hi) / 2
        done = back - back_hours_from(LEARNED, frozen - mid)
        if turn + datetime.timedelta(hours=done) <= when:
            lo = mid
        else:
            hi = mid
    return lo


LAKE_KM, SPUR_KM = 3.35, 0.64  # the out-and-back to the shore of Lac Vert (tools/sortie/scenes.py), on the flat


def detour_story(deadline=RIDGES):
    """Images 14a and 14b, an example of their own (question 6): the same walker on the same day, whose way out went to
    the shore of Lac Vert and back at 3.35 km (0.64 km on the flat) at the pace of the day. The way back is the one of
    the variant, and so is the turnaround time (spec § 2.4, `retour(x)` by the way back): A skips the out-and-back, B
    walks it again (12 min more), so B turns back earlier. A is shown 55 min after its turnaround, as image 14; B one
    minute later (56 min), so that the figures on screen add up once rounded (turnaround + out-and-back + way back =
    recording; way back + left = way out), which they do not by 0.01 km at 55 min."""
    spur = LEARNED.hours(SPUR_KM, 0.0, 0.0)
    here = NOW + datetime.timedelta(hours=spur)  # at 5.2 km of the trail, later than without the out-and-back
    print(f"\n---- Images 14a et 14b, exemple à part : l'aller est passé par le Lac Vert ({SPUR_KM} km aller-retour, "
          f"{hm(spur)} à l'allure du jour) ----")
    print(f"À 5,2 km du sentier à {at(here)} au lieu de {clock(NOW)}, {WALKED_KM + SPUR_KM:.2f} km enregistrés")
    for name, image, extra, shown in (("A, sans le crochet", "14a", 0.0, 55), ("B, avec le crochet", "14b", spur, 56)):
        t, _ = turnaround(LEARNED, deadline - datetime.timedelta(hours=extra), now=here)
        turn = floor5(t)
        x_turn = position_at(LEARNED, turn, now=here)
        frozen = WALKED_KM + x_turn
        back = back_hours(LEARNED, x_turn)
        home = turn + datetime.timedelta(hours=back + extra)
        when = turn + datetime.timedelta(minutes=shown)
        lo = walked_back(turn, frozen, back, when)
        where = frozen - lo
        left = where + (SPUR_KM if extra else 0.0)
        u, d = way_up_down(frozen)
        u_here, d_here = way_up_down(where)
        up_rec, down_rec = u + (d - d_here), d + (u - u_here)
        since = frozen - walked_back(turn, frozen, back, when - datetime.timedelta(minutes=30))
        print(f"  {name} (image {image}) : demi-tour avant {clock(turn)} (calcul {clock(t)}), à {frozen:.2f} km du "
              f"parking par le sentier, vers {ele_at(frozen):.0f} m ; retour {hm(back + extra)}, au parking vers "
              f"{at(home)}")
        print(f"    à {clock(when)} : {lo:.2f} km faits au retour, au km {where:.2f} du sentier, vers {ele_at(where):.0f} m "
              f"(30 min plus tôt au km {since:.2f}) ; {left:.2f} km restants, part faite {lo / (lo + left):.3f} ; "
              f"enregistrement {hm((when - START).total_seconds() / 3600)} · {frozen + SPUR_KM + lo:.2f} km, "
              f"↑ {up_rec:.0f} m, ↓ {down_rec:.0f} m")


def back_hours_from(pace, km_from_start):
    """Time from the point `km_from_start` along the outward way back to the car park (a steady slope per part)."""
    if km_from_start <= WALKED_KM:
        f = km_from_start / WALKED_KM
        return pace.hours(km_from_start, WALKED_DOWN_M * f, WALKED_UP_M * f)
    return back_hours(pace, km_from_start - WALKED_KM)


def saturday():
    """P41.8: the same outing, confided to a watcher, on Saturday 12 December (images 19 to 25)."""
    day = datetime.date(2026, 12, 12)
    sunset = sun_event(day, LAT, LON, 90.833)
    dusk = sun_event(day, LAT, LON, 96.0)
    normal = Pace(LEARNED.flat_kmh, LEARNED.up_mh, LEARNED.down_mh, today=1.0, pauses=LEARNED.pauses)
    start = datetime.datetime(2026, 12, 12, 9, 7, tzinfo=ZONE)
    total_km, total_up = WALKED_KM + LEFT_KM, WALKED_UP_M + LEFT_UP_M
    up = normal.hours(total_km, total_up, WALKED_DOWN_M)
    down = normal.hours(total_km, WALKED_DOWN_M, total_up)
    summit = start + datetime.timedelta(hours=up)
    home = summit + datetime.timedelta(hours=down)
    quarter = (nearest(home) + datetime.timedelta(minutes=7)).replace(minute=0) + datetime.timedelta(
        minutes=15 * ((nearest(home).minute + 7) // 15))
    print(f"\n---- Samedi {day} (P41.8) ----")
    print(f"Soleil : coucher {at(sunset)}, fin du crépuscule civil {at(dusk)}")
    print(f"Départ {clock(start)} : sommet {at(summit)}, retour au parking {at(home)} (allure apprise, rythme habituel), "
          f"retour prévu proposé {clock(quarter)}")
    last = datetime.datetime(2026, 12, 12, 16, 42, tzinfo=ZONE)
    left = (home - last).total_seconds() / 3600
    lo, hi = 0.0, total_km
    for _ in range(60):
        mid = (lo + hi) / 2
        if back_hours_from(normal, mid) <= left:
            lo = mid
        else:
            hi = mid
    ele = START_ELE + (WALKED_UP_M - WALKED_DOWN_M) * lo / WALKED_KM if lo <= WALKED_KM else HERE_ELE
    print(f"Dernière position {clock(last)} : à {lo:.2f} km du parking par le chemin, vers {ele:.0f} m, "
          f"{left * 60:.0f} min avant l'arrivée prévue")


if __name__ == "__main__":
    main()
    story()
    detour_story()
    # Image 7b: without the altitudes around the car park, the alert falls back on the sunset (spec § 2.3).
    story(sun_event(DAY, LAT, LON, 90.833), "repli sans altitudes : coucher du soleil")
    saturday()
