#!/usr/bin/env python3
"""
P41.3 (design): simulation of the weather barometer of ToolMap.

What it does: replays days of weather, walks and rests, feeds a port of ToolMap's barometric altimeter with simulated
sensor readings and reference altitudes, runs the estimator proposed in docs/specs/barometer-weather.md (sea-level
pressure history, 3-hour tendency, rapid-drop alert) and compares its alerts with those of a perfect barometer.

Ported as they are in the repository (to keep in step if they change):
  - core/src/main/kotlin/fr/toolmap/core/altitude/Atmosphere.kt and BarometricAltimeter.kt (BaroConfig defaults);
  - the reference cadence of data/src/main/kotlin/fr/toolmap/data/altitude/AltitudeService.kt (terrain every 5 min
    or 500 m with sigma 20 m, GPS above sea level every 30 s with sigma max(vAcc, 8 m), EGM96 on by default).
New, as proposed by the spec: rest detection, the « rest » pseudo-reference, the 5-minute history, the tendency and
four alert rules (R1 plain, R2 proposed, R3 prudent, R4 at rest only).

Run (no dependency beyond numpy):  python3 -I tools/baro-sim/sim.py --seeds 100 > tools/baro-sim/results.md
Deterministic: the same seeds give the same table.
"""

import argparse
import math
from collections import deque

import numpy as np

# --- Atmosphere.kt -----------------------------------------------------------------------------------------------
HEIGHT_SCALE = 44_330.77
EXPONENT = 5.255876
MIN_PLAUSIBLE_HPA = 300.0
MAX_PLAUSIBLE_HPA = 1100.0


def altitude_m(p, p0):
    return HEIGHT_SCALE * (1.0 - (p / p0) ** (1.0 / EXPONENT))


def sea_level_hpa(p, h):
    return p / (1.0 - h / HEIGHT_SCALE) ** EXPONENT


def sea_level_hpa_per_m(p0, h):
    return p0 * EXPONENT / (HEIGHT_SCALE - h)


def station_hpa(p0, h):
    return p0 * (1.0 - h / HEIGHT_SCALE) ** EXPONENT


# --- BarometricAltimeter.kt (BaroConfig defaults) ---------------------------------------------------------------
TERRAIN, GPS_MSL, GPS_UNKNOWN_DATUM, MANUAL, REST = "TERRAIN", "GPS_MSL", "GPS_UNKNOWN_DATUM", "MANUAL", "REST"
ACCEPTED, THROTTLED, REJECTED_OUTLIER, NO_PRESSURE, INVALID = range(5)


class Altimeter:
    def __init__(self, drift=1.0, tau=4.0, min_gap=30_000, gate=4.0, max_rej=5, stale=30_000, noise_m=1.0):
        self.drift, self.tau, self.min_gap, self.gate = drift, tau, min_gap, gate
        self.max_rej, self.stale, self.noise_m = max_rej, stale, noise_m
        self.pressure = None
        self.pressure_ms = 0
        self.sea = None
        self.var = 0.0
        self.filter_ms = 0
        self.rej = 0
        self.last_ref = {}

    def on_pressure(self, hpa, t):
        if not math.isfinite(hpa) or hpa < MIN_PLAUSIBLE_HPA or hpa > MAX_PLAUSIBLE_HPA:
            return
        prev = self.pressure
        if prev is None or t - self.pressure_ms > self.stale:
            self.pressure = hpa
        else:
            dt = max((t - self.pressure_ms) / 1000.0, 0.0)
            alpha = 1.0 - math.exp(-dt / self.tau)
            self.pressure = prev + alpha * (hpa - prev)
        self.pressure_ms = t

    def current_pressure(self, t):
        if self.pressure is None or abs(t - self.pressure_ms) > self.stale:
            return None
        return self.pressure

    def predicted_variance(self, t):
        sec = max((t - self.filter_ms) / 1000.0, 0.0)
        return self.var + self.drift * self.drift / 3600.0 * sec

    def _start(self, sea, var, t):
        self.sea, self.var, self.filter_ms, self.rej = sea, var, t, 0

    def on_reference(self, h, sigma, t, source):
        p = self.current_pressure(t)
        if p is None:
            return NO_PRESSURE
        if not math.isfinite(h) or h < -500 or h > 9000 or not math.isfinite(sigma) or sigma <= 0:
            return INVALID
        last = self.last_ref.get(source)
        if source != MANUAL and last is not None and abs(t - last) < self.min_gap:
            return THROTTLED
        measured = sea_level_hpa(p, h)
        noise = sigma * sea_level_hpa_per_m(measured, h)
        r = noise * noise
        if self.sea is None or source == MANUAL:
            self._start(measured, r, t)
        else:
            pred = self.predicted_variance(t)
            innov = measured - self.sea
            if abs(innov) > self.gate * math.sqrt(pred + r):
                self.rej += 1
                if self.rej < self.max_rej:
                    return REJECTED_OUTLIER
                self._start(measured, r, t)
            else:
                k = pred / (pred + r)
                self.sea = self.sea + k * innov
                self.var = (1.0 - k) * pred
                self.filter_ms = t
                self.rej = 0
        self.last_ref[source] = t
        return ACCEPTED

    def reading(self, t):
        p = self.current_pressure(t)
        if p is None or self.sea is None:
            return None
        alt = altitude_m(p, self.sea)
        unc = math.sqrt(self.predicted_variance(t)) / sea_level_hpa_per_m(self.sea, alt) + self.noise_m
        return alt, unc


# --- The estimator proposed by the spec -------------------------------------------------------------------------
REST_SIGMA_M = 1.5  # the phone moved a little in the tent or on the table
REST_WINDOW_S = 180  # GPS on: at rest when the last 3 minutes stay within REST_RADIUS_M
REST_RADIUS_M = 30.0
BURST_RATE_HPA = 0.35  # GPS off, no motion signal: a change above this between two bursts (10 min) is a climb
HISTORY_STEP_S = 300
WINDOW_S = 3 * 3600


class Estimator:
    """Feeds the altimeter like AltitudeService, adds the rest pseudo-reference and keeps the 5-minute history."""

    def __init__(self, use_rest=True, motion_signal=True, smooth=False):
        # smooth: the second filter proposed for the weather, slower than the altitude's own: GPS altitudes count for
        # one in two minutes and never better than 15 m (their errors last minutes), the weather drifts 0.7 hPa/h.
        self.alt = Altimeter(drift=0.7, min_gap=120_000) if smooth else Altimeter()
        self.gps_min_sigma = 15.0 if smooth else 8.0
        self.use_rest = use_rest
        self.motion_signal = motion_signal
        self.rest_alt = None
        self.positions = deque()  # (t_s, x_m) of the last REST_WINDOW_S while the GPS runs
        self.last_lookup = None  # (t_ms, x)
        self.retry_at = 0
        self.last_terrain_ms = None
        self.prev_burst = None  # (t_s, hpa) of the previous burst, GPS off
        self.history = []  # (t_s, p0 or None, state) every 5 minutes
        self.next_point = 0
        self.state = "BLIND"

    # GPS on: one fix (with its pressure already given to the altimeter)
    def on_fix(self, t_s, x_m, dem_ele, gps_msl, vacc, acc=6.0):
        t = int(t_s * 1000)
        # feedFromGps: EGM96 is on by default, so the GPS altitude counts as above sea level
        if acc <= 50.0 and gps_msl is not None:
            self.alt.on_reference(gps_msl, max(vacc, self.gps_min_sigma), t, GPS_MSL)
        # maybeLookUpTerrain
        if acc <= 50.0 and t >= self.retry_at:
            ok = self.last_lookup is None or not (t - self.last_lookup[0] < 300_000 and abs(x_m - self.last_lookup[1]) < 500.0)
            if ok:
                res = self.alt.on_reference(dem_ele, 20.0, t, TERRAIN)
                if res == ACCEPTED:
                    self.last_lookup = (t, x_m)
                    self.last_terrain_ms = t
                elif res == NO_PRESSURE:
                    self.retry_at = t + 10_000
                else:
                    self.last_lookup = (t, x_m)
        self.positions.append((t_s, x_m))
        while self.positions and self.positions[0][0] < t_s - REST_WINDOW_S:
            self.positions.popleft()
        span = t_s - self.positions[0][0]
        still = span >= REST_WINDOW_S - 5 and max(abs(x - x_m) for _, x in self.positions) < REST_RADIUS_M
        self._set_state("REST" if still else "WALK", t)

    # GPS off: one burst of the veille (pressure already given), moved = the motion signal since the last burst
    def on_burst(self, t_s, hpa, moved):
        t = int(t_s * 1000)
        if self.motion_signal:
            still = not moved
        else:
            still = self.prev_burst is None or abs(hpa - self.prev_burst[1]) <= BURST_RATE_HPA
        self.prev_burst = (t_s, hpa)
        self._set_state("REST" if still else "BLIND", t)

    def _set_state(self, state, t):
        self.state = state
        if state == "REST" and self.use_rest:
            if self.rest_alt is None:
                r = self.alt.reading(t)
                self.rest_alt = r[0] if r is not None else None
            if self.rest_alt is not None:
                self.alt.on_reference(self.rest_alt, REST_SIGMA_M, t, REST)
        else:
            self.rest_alt = None

    def tick(self, t_s):
        while t_s >= self.next_point:
            self.history.append((self.next_point, self.alt.sea, self.state))
            self.next_point += HISTORY_STEP_S


# --- Tendency and alert rules -----------------------------------------------------------------------------------
def tendency(history, i, step=HISTORY_STEP_S):
    """3-hour change ending at point i: median of 3 points now minus median of 3 points 3 h earlier."""
    back = WINDOW_S // step
    if i - back - 2 < 0:
        return None
    now = [history[j][1] for j in range(i - 2, i + 1)]
    then = [history[j][1] for j in range(i - back - 2, i - back + 1)]
    if any(v is None for v in now + then):
        return None
    return float(np.median(now) - np.median(then))


def states_in_window(history, i, step=HISTORY_STEP_S):
    back = WINDOW_S // step
    w = [history[j][2] for j in range(i - back, i + 1)]
    return w.count("REST") / len(w), w.count("BLIND") / len(w)


def alerts(history, thr, rule, truth=False):
    """Times of the alerts of a rule over a history; an episode ends when the tendency is above -thr/2."""
    out = []
    armed = True
    for i in range(len(history)):
        d = tendency(history, i)
        if d is None:
            continue
        if not armed:
            if d > -thr / 2:
                armed = True
            continue
        fire = d <= -thr
        if fire and not truth:
            rest, blind = states_in_window(history, i)
            if rule == "R2":
                fire = blind <= 1 / 6
            elif rule == "R3":
                fire = blind <= 1 / 6 and (rest >= 2 / 3 or d <= -(thr + 1.0))
            elif rule == "R4":
                fire = rest >= 0.9
        if fire:
            out.append(history[i][0])
            armed = False
    return out


# --- Truth: weather, route, sensor ------------------------------------------------------------------------------
def weather(rng, hours, fronts):
    """Sea-level pressure every second: 1015 hPa, semidiurnal tide (0.5 hPa, maxima at 10 h and 22 h), slow synoptic
    wander (Ornstein-Uhlenbeck, sigma 1 hPa, 12 h) and fronts (start_h, rate_hpa_per_h, duration_h)."""
    n = int(hours * 3600) + 1
    t = np.arange(n)
    th = t / 3600.0
    tide = 0.5 * np.cos(2 * math.pi * (th + START_HOUR - 10.0) / 12.0)
    ou = np.zeros(n)
    k = 60
    coarse = np.zeros(n // k + 2)
    a = math.exp(-k / (12 * 3600.0))
    for i in range(1, len(coarse)):
        coarse[i] = a * coarse[i - 1] + 1.0 * math.sqrt(1 - a * a) * rng.standard_normal()
    ou = np.interp(t, np.arange(len(coarse)) * k, coarse)
    front = np.zeros(n)
    for start, rate, dur in fronts:
        front -= np.clip(th - start, 0, dur) * rate
    return 1015.0 + tide + ou + front


START_HOUR = 8.0  # every scenario starts at 8 h in the morning


def hike_profile(hours_up=4.0, gain=1200.0, top_h=0.5, hours_down=3.5, start_alt=1100.0, breaks=True):
    """Ground altitude, distance along the path and moving flag every second, then the rest of the day at the hut.
    The walk clock stops during a 10-minute break at the end of every hour of the day (minutes 50 to 60)."""

    def walk_seconds(ts):
        if not breaks:
            return ts
        hours, rest = divmod(ts, 3600.0)
        return hours * 3000.0 + min(rest, 3000.0)

    def at(ts):
        th = walk_seconds(ts) / 3600.0
        on_break = breaks and (ts % 3600.0) >= 3000.0
        if th < hours_up:
            alt, x, moving = start_alt + gain * th / hours_up, 3000.0 * th, True
        elif th < hours_up + top_h:
            alt, x, moving = start_alt + gain, 3000.0 * hours_up, False
        elif th < hours_up + top_h + hours_down:
            phase = (th - hours_up - top_h) / hours_down
            alt, x, moving = start_alt + gain * (1 - phase), 3000.0 * hours_up + 3400.0 * (th - hours_up - top_h), True
        else:
            alt, x, moving = start_alt, 3000.0 * hours_up + 3400.0 * hours_down, False
        return alt, x, moving and not on_break

    return at


def dem_error(rng, length_m, sigma, corr_m=200.0, step=10.0):
    """Error of the elevation model along the path: AR(1) in distance."""
    n = int(length_m / step) + 2
    a = math.exp(-step / corr_m)
    e = np.zeros(n)
    e[0] = sigma * rng.standard_normal()
    for i in range(1, n):
        e[i] = a * e[i - 1] + sigma * math.sqrt(1 - a * a) * rng.standard_normal()
    return lambda x: float(np.interp(x / step, np.arange(n), e))


def gps_alt_error(rng, n_s, sigma=8.0, tau=180.0):
    a = math.exp(-1.0 / tau)
    e = np.zeros(n_s)
    e[0] = sigma * rng.standard_normal()
    noise = rng.standard_normal(n_s) * sigma * math.sqrt(1 - a * a)
    for i in range(1, n_s):
        e[i] = a * e[i - 1] + noise[i]
    return e


def sensor(rng, p_true, temp_drift_hpa=0.0):
    """One reading: true station pressure, white noise of 0.02 hPa and the slow offset of the sensor's temperature."""
    return p_true + 0.02 * rng.standard_normal() + temp_drift_hpa


# --- Scenarios ---------------------------------------------------------------------------------------------------
def run_bivouac(seed, front_start=20.0, rate=1.2, dur=5.0, hours=36.0, motion_signal=True, use_rest=True, every_s=600,
                smooth=True):
    """Arrival at a bivouac at 2300 m with the position on for 30 minutes, then the position off all night: the
    veille reads the barometer every 10 minutes. A front comes at front_start hours."""
    rng = np.random.default_rng(seed)
    p0 = weather(rng, hours, [(front_start, rate, dur)] if rate else [])
    h_ground = 2300.0
    dem = h_ground + 10.0 * rng.standard_normal()  # the elevation model is off by a few meters here
    gerr = gps_alt_error(rng, 1800)
    est = Estimator(use_rest=use_rest, motion_signal=motion_signal, smooth=smooth)
    truth = []
    for ts in range(0, int(hours * 3600) + 1):
        th = ts / 3600.0
        # the phone cools down in the tent at night: up to 0.12 hPa of offset (0.6 Pa/K over 20 K)
        drift = 0.12 * min(max((th - 3.0) / 4.0, 0.0), 1.0)
        if ts < 1800:
            if ts % 2 == 0:
                est.alt.on_pressure(sensor(rng, station_hpa(p0[ts], h_ground + 1.0), drift), ts * 1000)
                est.on_fix(ts, 3.0 * rng.standard_normal(), dem, h_ground + 1.0 + gerr[ts], 8.0)
        elif ts % every_s == 0:
            burst = np.mean([sensor(rng, station_hpa(p0[ts], h_ground + 1.0), drift) for _ in range(10)])
            est.alt.on_pressure(float(burst), ts * 1000)
            est.on_burst(ts, float(burst), moved=False)
        est.tick(ts)
        if ts % HISTORY_STEP_S == 0:
            truth.append((ts, float(p0[ts]), "REST"))
    return est.history, truth


def run_hike(seed, fronts, dem_sigma=10.0, gps_sigma=8.0, use_rest=True, hours=10.0, smooth=False):
    """A recorded hike (GPS every 2 s): 1200 m up in 4 h, 30 min at the top, down in 3 h 30, a 10-minute break
    every hour; then the hut with the position still on until the end."""
    rng = np.random.default_rng(seed)
    p0 = weather(rng, hours, fronts)
    route = hike_profile()
    dem = dem_error(rng, 30_000.0, dem_sigma)
    n = int(hours * 3600) + 1
    gerr = gps_alt_error(rng, n, sigma=gps_sigma)
    est = Estimator(use_rest=use_rest, smooth=smooth)
    truth = []
    for ts in range(0, n, 2):
        alt, x, moving = route(ts)
        h = alt + 1.0
        est.alt.on_pressure(sensor(rng, station_hpa(p0[ts], h)), ts * 1000)
        gx = x + 4.0 * rng.standard_normal()
        est.on_fix(ts, gx, alt + dem(gx) + 2.0 * rng.standard_normal(), h + gerr[ts], 8.0)
        est.tick(ts)
        if ts % HISTORY_STEP_S == 0:
            truth.append((ts, float(p0[ts]), "REST"))
    return est.history, truth


def run_blind_walk(seed, climb_m=600.0, climb_h=2.0, motion_signal=False, hours=12.0, front=None, smooth=True):
    """Calibrated at a car park (position on 10 min), then a walk with the position OFF (phone in the pocket, only the
    veille every 10 minutes): climb_m in climb_h hours, then a hut, position still off."""
    rng = np.random.default_rng(seed)
    p0 = weather(rng, hours, [front] if front else [])
    start = 1000.0
    est = Estimator(motion_signal=motion_signal, smooth=smooth)
    gerr = gps_alt_error(rng, 600)
    truth = []
    last_moved = False
    for ts in range(0, int(hours * 3600) + 1):
        th = ts / 3600.0
        if th < 1 / 6:
            h, moving = start, False
        elif th < 1 / 6 + climb_h:
            h, moving = start + climb_m * (th - 1 / 6) / climb_h, True
        else:
            h, moving = start + climb_m, False
        last_moved = last_moved or moving
        if ts < 600:
            if ts % 2 == 0:
                est.alt.on_pressure(sensor(rng, station_hpa(p0[ts], h + 1.0)), ts * 1000)
                est.on_fix(ts, 3.0 * rng.standard_normal(), start + 8.0 * rng.standard_normal(), h + 1 + gerr[ts], 8.0)
        elif ts % 600 == 0:
            burst = float(np.mean([sensor(rng, station_hpa(p0[ts], h + 1.0)) for _ in range(10)]))
            est.alt.on_pressure(burst, ts * 1000)
            est.on_burst(ts, burst, moved=last_moved)
            last_moved = False
        est.tick(ts)
        if ts % HISTORY_STEP_S == 0:
            truth.append((ts, float(p0[ts]), "REST"))
    return est.history, truth


# --- Metrics -----------------------------------------------------------------------------------------------------
def true_tendency_at(truth, t_s):
    i = t_s // HISTORY_STEP_S
    return tendency(truth, i)


def score(histories, truths, thr, rule, tol=1.0):
    """False alerts (true drop smaller than thr - tol at that time), detections and their delay after the alert of a
    perfect barometer, misses."""
    false_alerts = detections = misses = 0
    delays = []
    for hist, truth in zip(histories, truths):
        got = alerts(hist, thr, rule)
        ideal = alerts(truth, thr, "R1", truth=True)
        for a in got:
            d = true_tendency_at(truth, a)
            if d is not None and d > -(thr - tol):
                false_alerts += 1
        for a in ideal:
            match = [g for g in got if a - 3600 <= g <= a + 4 * 3600]
            if match:
                detections += 1
                delays.append((match[0] - a) / 60.0)
            else:
                misses += 1
    return false_alerts, detections, misses, delays


def tendency_errors(histories, truths, state=None):
    errs = []
    for hist, truth in zip(histories, truths):
        for i in range(len(hist)):
            d = tendency(hist, i)
            e = tendency(truth, i)
            if d is None or e is None:
                continue
            if state is not None:
                rest, blind = states_in_window(hist, i)
                if state == "REST" and rest < 0.9:
                    continue
                if state == "WALK" and rest > 0.5:
                    continue
            errs.append(d - e)
    a = np.abs(np.array(errs)) if errs else np.array([float("nan")])
    return float(np.sqrt(np.mean(np.square(a)))), float(np.percentile(a, 95)), float(np.max(a))


def fmt_delays(delays):
    if not delays:
        return "—"
    d = np.array(delays)
    return f"{np.median(d):+.0f} min (90 % ≤ {np.percentile(d, 90):+.0f})"


def table(rows):
    print("| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |")
    print("|---|---|---|---|---|---|")
    for r in rows:
        print("| " + " | ".join(r) + " |")
    print()


def scored_rows(hs, ts, thresholds, rules):
    rows = []
    for thr in thresholds:
        for rule in rules:
            fa, de, mi, dl = score(hs, ts, thr, rule)
            rows.append([f"{thr:.0f} hPa", rule, str(fa), str(de), str(mi), fmt_delays(dl)])
    return rows


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--seeds", type=int, default=100)
    args = ap.parse_args()
    seeds = range(1, args.seeds + 1)
    n = len(seeds)
    print("# Simulation du baromètre météo (P41.3)\n")
    print(f"Produit par `python3 -I tools/baro-sim/sim.py --seeds {n}` : {n} tirages par ligne, les mêmes d'une variante")
    print("à l'autre. **Erreur de tendance** : tendance sur 3 h estimée moins la vraie (hPa). **Fausse alerte** : la vraie")
    print("baisse était inférieure au seuil moins 1 hPa. **Baisses vues / manquées** : alertes d'un baromètre parfait")
    print("retrouvées (ou non) dans l'heure qui précède et les 4 h qui suivent. **Délai** : après le baromètre parfait.")
    print("Règles : **R1** baisse ≥ seuil ; **R2** (proposée) R1, et pas plus de 30 min « aveugles » (en mouvement sans")
    print("position) dans les 3 h ; **R3** (prudente) R2, et baisse ≥ seuil + 1 hPa quand la fenêtre n'est pas au repos")
    print("aux deux tiers ; **R4** (comme les montres) fenêtre de 3 h au repos à 90 %. Filtres : **altitude**, le filtre")
    print("de Kalman de l'altitude tel qu'il est (dérive 1 hPa/h, altitude GPS toutes les 30 s, ± 8 m au mieux) ;")
    print("**météo** (proposé), un second filtre plus lent (dérive 0,7 hPa/h, altitude GPS une fois par 2 min, ± 15 m")
    print("au mieux). Les deux reçoivent la référence « repos » (± 1,5 m).\n")

    print("## A. Bivouac à 2 300 m : position allumée 30 min à l'arrivée, puis coupée ; veille du baromètre\n")
    for label, kw in [
        ("Front de 1,5 hPa/h pendant 4 h, à 4 h du matin (−6 hPa)", dict(rate=1.5, dur=4.0)),
        ("Temps stable (marée de 0,5 hPa, dérive lente)", dict(rate=0.0)),
    ]:
        for every, smooth in ((600, False), (600, True), (900, True), (1800, True)):
            runs = [run_bivouac(s, every_s=every, smooth=smooth, **kw) for s in seeds]
            hs, ts = [r[0] for r in runs], [r[1] for r in runs]
            rms, p95, mx = tendency_errors(hs, ts)
            tag = "filtre météo" if smooth else "filtre de l'altitude"
            print(f"**{label}**, une mesure toutes les {every // 60} min, {tag} — erreur de tendance : RMS {rms:.2f} hPa,"
                  f" 95 % ≤ {p95:.2f}, max {mx:.2f}\n")
            table(scored_rows(hs, ts, (3.0, 4.0), ("R2",)))

    print("## B. Randonnée enregistrée (position toutes les 2 s) : 1 200 m de montée en 4 h, 30 min au sommet,")
    print("descente en 3 h 30, 10 min de pause par heure, puis refuge avec la position allumée\n")
    for label, fronts in [("Temps stable", []), ("Front de 1,5 hPa/h dès la 3e heure, pendant 4 h", [(3.0, 1.5, 4.0)])]:
        for dem_sigma, gps_sigma, q in ((10.0, 8.0, "bonnes références (relief ± 10 m, GPS ± 8 m)"),
                                        (20.0, 15.0, "références médiocres (relief ± 20 m, GPS ± 15 m)")):
            for smooth in (False, True):
                runs = [run_hike(s, fronts, dem_sigma=dem_sigma, gps_sigma=gps_sigma, smooth=smooth) for s in seeds]
                hs, ts = [r[0] for r in runs], [r[1] for r in runs]
                rms_w, p95_w, mx_w = tendency_errors(hs, ts, "WALK")
                tag = "filtre météo (proposé)" if smooth else "filtre de l'altitude tel quel"
                print(f"**{label}**, {q}, {tag} — erreur de tendance en marchant : RMS {rms_w:.2f} hPa,"
                      f" 95 % ≤ {p95_w:.2f}, max {mx_w:.2f}\n")
                table(scored_rows(hs, ts, (3.0, 4.0), ("R1", "R2", "R3", "R4")))

    print("## D. Marche position coupée (veille seule, toutes les 10 min), puis refuge ; temps stable ; filtre météo\n")
    print("| Montée | Signal de mouvement | Fausses alertes à 3 hPa (R2) | Erreur de tendance max |")
    print("|---|---|---|---|")
    for climb_m, climb_h in ((600.0, 2.0), (45.0, 3.0)):
        for motion in (True, False):
            runs = [run_blind_walk(s, climb_m=climb_m, climb_h=climb_h, motion_signal=motion) for s in seeds]
            hs, ts = [r[0] for r in runs], [r[1] for r in runs]
            fa, _, _, _ = score(hs, ts, 3.0, "R2")
            _, _, mx = tendency_errors(hs, ts)
            sig = "oui (mouvement ou podomètre)" if motion else "non (baromètre seul)"
            print(f"| {climb_m:.0f} m en {climb_h:.0f} h | {sig} | {fa} sur {n} | {mx:.1f} hPa |")
    print()

    print("## E. Seuils plus bas (2 et 2,5 hPa en 3 h) ; filtre météo, règle R2\n")
    print("Fausse alerte : la vraie baisse était inférieure au seuil moins 1 hPa (moins de 1 hPa pour le seuil 2).\n")
    rows = []
    for label, kw in [("Bivouac, temps stable", dict(rate=0.0)),
                      ("Bivouac, front de 1,5 hPa/h pendant 4 h", dict(rate=1.5, dur=4.0))]:
        runs = [run_bivouac(s, every_s=600, **kw) for s in seeds]
        hs, ts = [r[0] for r in runs], [r[1] for r in runs]
        for thr in (2.0, 2.5):
            fa, de, mi, dl = score(hs, ts, thr, "R2")
            rows.append([label, f"{thr:g} hPa".replace(".", ","), str(fa), str(de), str(mi), fmt_delays(dl)])
    for label, fronts in [("Randonnée, temps stable", []), ("Randonnée, front pendant la marche", [(3.0, 1.5, 4.0)])]:
        for dem_sigma, gps_sigma, q in ((10.0, 8.0, "bonnes références"), (20.0, 15.0, "références médiocres")):
            runs = [run_hike(s, fronts, dem_sigma=dem_sigma, gps_sigma=gps_sigma, smooth=True) for s in seeds]
            hs, ts = [r[0] for r in runs], [r[1] for r in runs]
            for thr in (2.0, 2.5):
                fa, de, mi, dl = score(hs, ts, thr, "R2")
                rows.append([f"{label}, {q}", f"{thr:g} hPa".replace(".", ","), str(fa), str(de), str(mi),
                             fmt_delays(dl)])
    print("| Cas | Seuil | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |")
    print("|---|---|---|---|---|---|")
    for r in rows:
        print("| " + " | ".join(r) + " |")
    print()


if __name__ == "__main__":
    main()
