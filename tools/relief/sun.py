"""Prototype of the sun computations proposed for :core (fr.toolmap.core.sun), written to be ported to Kotlin as is.

NOAA solar position (the algorithm of the Library's `astro-soleil-lune` SolarCalculator), extended to any instant:
elevation and azimuth, refraction, and events found by solving elevation(t) = h0 with the declination at the event.
"""
import math

DEG = math.pi / 180.0


def julian_day(epoch_ms):
    return epoch_ms / 86400000.0 + 2440587.5


def julian_centuries(jd):
    return (jd - 2451545.0) / 36525.0


def geom_mean_long_sun(t):
    l0 = 280.46646 + t * (36000.76983 + t * 0.0003032)
    l0 %= 360.0
    if l0 < 0:
        l0 += 360.0
    return l0


def geom_mean_anomaly_sun(t):
    return 357.52911 + t * (35999.05029 - 0.0001537 * t)


def eccentricity(t):
    return 0.016708634 - t * (0.000042037 + 0.0000001267 * t)


def eq_of_center(t):
    m = geom_mean_anomaly_sun(t) * DEG
    return (math.sin(m) * (1.914602 - t * (0.004817 + 0.000014 * t))
            + math.sin(2 * m) * (0.019993 - 0.000101 * t)
            + math.sin(3 * m) * 0.000289)


def apparent_long(t):
    true_long = geom_mean_long_sun(t) + eq_of_center(t)
    omega = 125.04 - 1934.136 * t
    return true_long - 0.00569 - 0.00478 * math.sin(omega * DEG)


def obliquity(t):
    seconds = 21.448 - t * (46.815 + t * (0.00059 - t * 0.001813))
    e0 = 23.0 + (26.0 + seconds / 60.0) / 60.0
    omega = 125.04 - 1934.136 * t
    return e0 + 0.00256 * math.cos(omega * DEG)


def declination(t):
    return math.asin(math.sin(obliquity(t) * DEG) * math.sin(apparent_long(t) * DEG)) / DEG


def equation_of_time(t):
    eps = obliquity(t) * DEG
    l0 = geom_mean_long_sun(t) * DEG
    e = eccentricity(t)
    m = geom_mean_anomaly_sun(t) * DEG
    y = math.tan(eps / 2.0) ** 2
    et = (y * math.sin(2 * l0) - 2 * e * math.sin(m) + 4 * e * y * math.sin(m) * math.cos(2 * l0)
          - 0.5 * y * y * math.sin(4 * l0) - 1.25 * e * e * math.sin(2 * m))
    return et / DEG * 4.0


def refraction(elevation_deg):
    """NOAA's atmospheric refraction correction (degrees), for a geometric elevation."""
    e = elevation_deg
    if e > 85.0:
        return 0.0
    te = math.tan(e * DEG)
    if e > 5.0:
        r = 58.1 / te - 0.07 / te ** 3 + 0.000086 / te ** 5
    elif e > -0.575:
        r = 1735.0 + e * (-518.2 + e * (103.4 + e * (-12.79 + e * 0.711)))
    else:
        r = -20.772 / te
    return r / 3600.0


def position(epoch_ms, lat, lon, refract=True):
    """(elevation, azimuth) in degrees; azimuth from north, clockwise. Elevation apparent if refract."""
    jd = julian_day(epoch_ms)
    t = julian_centuries(jd)
    dec = declination(t)
    eqt = equation_of_time(t)
    minutes = ((epoch_ms / 60000.0) % 1440.0 + 1440.0) % 1440.0
    tst = minutes + eqt + 4.0 * lon
    ha = tst / 4.0 - 180.0
    latr, decr, har = lat * DEG, dec * DEG, ha * DEG
    cosz = math.sin(latr) * math.sin(decr) + math.cos(latr) * math.cos(decr) * math.cos(har)
    cosz = max(-1.0, min(1.0, cosz))
    elev = 90.0 - math.acos(cosz) / DEG
    az = math.atan2(math.sin(har), math.cos(har) * math.sin(latr) - math.tan(decr) * math.cos(latr)) / DEG + 180.0
    az %= 360.0
    if refract:
        elev += refraction(elev)
    return elev, az


def noon_ms(day_start_utc_ms, lon):
    """Solar noon (epoch ms) of the UTC day that starts at day_start_utc_ms, two passes as NOAA does."""
    t = julian_centuries(julian_day(day_start_utc_ms + 12 * 3600000.0))
    noon = 720.0 - 4.0 * lon - equation_of_time(t)
    t = julian_centuries(julian_day(day_start_utc_ms + noon * 60000.0))
    noon = 720.0 - 4.0 * lon - equation_of_time(t)
    return day_start_utc_ms + noon * 60000.0


def event_ms(noon, lat, lon, h0, rising):
    """Instant when the geometric elevation of the sun's centre is h0 (degrees), before (rising) or after noon.
    Iterates the hour angle with the declination at the estimate (3 passes). None if it never happens."""
    est = noon
    for _ in range(4):
        t = julian_centuries(julian_day(est))
        dec = declination(t) * DEG
        latr = lat * DEG
        cosh = (math.sin(h0 * DEG) - math.sin(latr) * math.sin(dec)) / (math.cos(latr) * math.cos(dec))
        if cosh > 1.0 or cosh < -1.0:
            return None
        h = math.acos(cosh) / DEG  # degrees of hour angle
        # Noon of the estimate's day moves a little with the equation of time: recompute around it.
        eqt = equation_of_time(t)
        day_start = math.floor(noon / 86400000.0) * 86400000.0
        noon_here = day_start + (720.0 - 4.0 * lon - eqt) * 60000.0
        est = noon_here + (-1 if rising else 1) * h * 4.0 * 60000.0
    return est


def day_events(day_start_utc_ms, lat, lon):
    n = noon_ms(day_start_utc_ms, lon)
    ev = {"noon": n}
    for name, h0 in (("sun", -0.833), ("civil", -6.0), ("nautical", -12.0), ("astro", -18.0), ("golden", 6.0), ("blue", -4.0)):
        ev[name + "_rise"] = event_ms(n, lat, lon, h0, True)
        ev[name + "_set"] = event_ms(n, lat, lon, h0, False)
    return ev
