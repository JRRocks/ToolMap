"""Sites of the ANFR observatory file around the preview window (statut « En service » or « Techniquement
opérationnel »), grouped by support: position, height, azimuths, systems per operator."""
import csv, json, sys, collections
src, out = sys.argv[1], sys.argv[2]
S, N, W, E = float(sys.argv[3]), float(sys.argv[4]), float(sys.argv[5]), float(sys.argv[6])
OPS = {"ORANGE": "orange", "SFR": "sfr", "BOUYGUES TELECOM": "bouygues", "FREE MOBILE": "free"}
sites = {}
statuts = collections.Counter(); systems = collections.Counter(); ops = collections.Counter()
with open(src, encoding="utf-8", newline="") as f:
    r = csv.DictReader(f, delimiter=";")
    for row in r:
        try:
            lat_s, lon_s = row["coordonnees"].split(",")
            lat, lon = float(lat_s), float(lon_s)
        except Exception:
            continue
        if not (S <= lat <= N and W <= lon <= E):
            continue
        statuts[row["statut"]] += 1
        if row["statut"] not in ("En service", "Techniquement opérationnel"):
            continue
        op = OPS.get(row["adm_lb_nom"].strip().upper())
        ops[row["adm_lb_nom"]] += 1
        if not op:
            continue
        sysname = row["emr_lb_systeme"].strip()
        systems[sysname] += 1
        key = row["sup_id"]
        s = sites.setdefault(key, dict(sup_id=key, lat=lat, lon=lon, height=None, azimuths=set(), systems=set(),
                                       commune=row["adr_lb_lieu"], cp=row["adr_nm_cp"], insee=row["com_cd_insee"],
                                       nat=row["nat_id"], anfr=set(), dates={}))
        try:
            hh = float(row["sup_nm_haut"].replace(",", "."))
            s["height"] = max(s["height"] or 0, hh)
        except ValueError:
            pass
        az = []
        for a in (row["list_azimut"] or "").replace(";", "|").replace(",", "|").split("|"):
            a = a.strip()
            if a:
                try:
                    az.append(round(float(a)))
                except ValueError:
                    pass
        s["azimuths"].update(az)
        s["systems"].add((op, sysname, row["generation"], "|".join(str(a) for a in sorted(set(az)))))
        s["anfr"].add(row["sta_nm_anfr"])
        d = row["emr_dt"]
        if d and (op not in s["dates"] or d < s["dates"][op]):
            s["dates"][op] = d
res = []
for s in sites.values():
    s["azimuths"] = sorted(s["azimuths"]); s["systems"] = sorted(s["systems"]); s["anfr"] = sorted(s["anfr"])
    res.append(s)
json.dump(res, open(out, "w"), ensure_ascii=False)
print(len(res), "supports;", "statuts", dict(statuts))
print("opérateurs", dict(ops))
print("systèmes", systems.most_common(20))
