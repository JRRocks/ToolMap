#!/usr/bin/env python3
"""Design prototype of P41.6 (latest turnaround time), session p41-sortie, 2026-12-08.

Not app code: it checks the numbers of docs/specs/sortie.md and of the previews in docs/previews/p41-sortie/.
Made-up outing (no real place): a car park at 1 180 m, a summit at 2 071 m, 45° N 6° E, 8 December 2026.

    python3 tools/sortie/demi_tour.py

What it shows:
- the time left by DIN 33466 (the rule of the app today) and by a learned pace (flat, up, down, pauses, today);
- sunset and end of civil dusk by the NOAA algorithm, the one of the Library engine `astro-soleil-lune`;
- the latest turnaround time: the last moment at which turning back still brings the walker to the start before
  the night, found by bisection along the planned way (spec § 2.4).
"""

import datetime
import math
import zoneinfo

ZONE = zoneinfo.ZoneInfo("Europe/Paris")
DAY = datetime.date(2026, 12, 8)
LAT, LON = 45.0, 6.0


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

NOW = datetime.datetime(2026, 12, 8, 12, 5, tzinfo=ZONE)
WALKED_KM, WALKED_UP_M = 5.2, 520.0  # from the car park (1 180 m) to here (1 650 m), as recorded
LEFT_KM, LEFT_UP_M = 3.06, 421.0  # from here to the summit (2 071 m), the way of « Aller vers »
HERE_ELE = 1650.0


def back_hours(pace, x_km):
    """Time from the point x_km further along the way back to the car park, by the same way (climbs become descents)."""
    up_per_km = LEFT_UP_M / LEFT_KM
    return pace.hours(WALKED_KM + x_km, 0.0, WALKED_UP_M + up_per_km * x_km)


def ahead_hours(pace, x_km):
    """Time from here to the point x_km further along the way (a steady slope: a prototype, not the app)."""
    up_per_km = LEFT_UP_M / LEFT_KM
    return pace.hours(x_km, up_per_km * x_km, 0.0)


def turnaround(pace, night):
    """The last (time, km) at which turning back reaches the car park by `night`; None if even now is too late."""

    def home(x_km):
        return NOW + datetime.timedelta(hours=ahead_hours(pace, x_km) + back_hours(pace, x_km))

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
    return NOW + datetime.timedelta(hours=ahead_hours(pace, lo)), lo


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


def main():
    sunset = sun_event(DAY, LAT, LON, 90.833)
    dusk = sun_event(DAY, LAT, LON, 96.0)
    print(f"Soleil le {DAY} à {LAT}° N {LON}° E : coucher {clock(sunset)}, fin du crépuscule civil {clock(dusk)}")
    for name, pace in (("règle DIN 33466", DIN), ("allure apprise", LEARNED)):
        up = ahead_hours(pace, LEFT_KM)
        down = back_hours(pace, LEFT_KM)
        summit = NOW + datetime.timedelta(hours=up)
        home = summit + datetime.timedelta(hours=down)
        print(f"\n{name} : sommet en {hm(up)} ({clock(summit)}), retour au parking en {hm(down)} ({clock(home)})")
        for label, night in (("coucher", sunset), ("fin du crépuscule civil", dusk)):
            found = turnaround(pace, night)
            if found is None:
                print(f"  {label} {clock(night)} : même en faisant demi-tour à {clock(NOW)}, retour après la nuit")
                continue
            t, x = found
            where = "au sommet" if x >= LEFT_KM else f"à {x:.1f} km d'ici, vers {HERE_ELE + LEFT_UP_M / LEFT_KM * x:.0f} m"
            print(f"  {label} {clock(night)} : demi-tour avant {clock(floor5(t))} (calcul {clock(t)}), {where}")


if __name__ == "__main__":
    main()
