# Simulation du baromètre météo (P41.3)

Produit par `python3 -I tools/baro-sim/sim.py --seeds 100` : 100 tirages par ligne, les mêmes d'une variante
à l'autre. **Erreur de tendance** : tendance sur 3 h estimée moins la vraie (hPa). **Fausse alerte** : la vraie
baisse était inférieure au seuil moins 1 hPa. **Baisses vues / manquées** : alertes d'un baromètre parfait
retrouvées (ou non) dans l'heure qui précède et les 4 h qui suivent. **Délai** : après le baromètre parfait.
Règles : **R1** baisse ≥ seuil ; **R2** (proposée) R1, et pas plus de 30 min « aveugles » (en mouvement sans
position) dans les 3 h ; **R3** (prudente) R2, et baisse ≥ seuil + 1 hPa quand la fenêtre n'est pas au repos
aux deux tiers ; **R4** (comme les montres) fenêtre de 3 h au repos à 90 %. Filtres : **altitude**, le filtre
de Kalman de l'altitude tel qu'il est (dérive 1 hPa/h, altitude GPS toutes les 30 s, ± 8 m au mieux) ;
**météo** (proposé), un second filtre plus lent (dérive 0,7 hPa/h, altitude GPS une fois par 2 min, ± 15 m
au mieux). Les deux reçoivent la référence « repos » (± 1,5 m).

## A. Bivouac à 2 300 m : position allumée 30 min à l'arrivée, puis coupée ; veille du baromètre

**Front de 1,5 hPa/h pendant 4 h, à 4 h du matin (−6 hPa)**, une mesure toutes les 10 min, filtre de l'altitude — erreur de tendance : RMS 0.13 hPa, 95 % ≤ 0.27, max 0.73

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R2 | 0 | 99 | 0 | +5 min (90 % ≤ +10) |
| 4 hPa | R2 | 0 | 61 | 2 | +5 min (90 % ≤ +10) |

**Front de 1,5 hPa/h pendant 4 h, à 4 h du matin (−6 hPa)**, une mesure toutes les 10 min, filtre météo — erreur de tendance : RMS 0.14 hPa, 95 % ≤ 0.29, max 0.79

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R2 | 0 | 99 | 0 | +5 min (90 % ≤ +10) |
| 4 hPa | R2 | 0 | 59 | 4 | +5 min (90 % ≤ +15) |

**Front de 1,5 hPa/h pendant 4 h, à 4 h du matin (−6 hPa)**, une mesure toutes les 15 min, filtre météo — erreur de tendance : RMS 0.19 hPa, 95 % ≤ 0.40, max 1.10

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R2 | 0 | 99 | 0 | +10 min (90 % ≤ +20) |
| 4 hPa | R2 | 0 | 59 | 4 | +10 min (90 % ≤ +21) |

**Front de 1,5 hPa/h pendant 4 h, à 4 h du matin (−6 hPa)**, une mesure toutes les 30 min, filtre météo — erreur de tendance : RMS 0.31 hPa, 95 % ≤ 0.65, max 1.82

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R2 | 0 | 99 | 0 | +20 min (90 % ≤ +30) |
| 4 hPa | R2 | 0 | 55 | 8 | +15 min (90 % ≤ +33) |

**Temps stable (marée de 0,5 hPa, dérive lente)**, une mesure toutes les 10 min, filtre de l'altitude — erreur de tendance : RMS 0.12 hPa, 95 % ≤ 0.25, max 0.67

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R2 | 0 | 0 | 0 | — |
| 4 hPa | R2 | 0 | 0 | 0 | — |

**Temps stable (marée de 0,5 hPa, dérive lente)**, une mesure toutes les 10 min, filtre météo — erreur de tendance : RMS 0.13 hPa, 95 % ≤ 0.26, max 0.68

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R2 | 0 | 0 | 0 | — |
| 4 hPa | R2 | 0 | 0 | 0 | — |

**Temps stable (marée de 0,5 hPa, dérive lente)**, une mesure toutes les 15 min, filtre météo — erreur de tendance : RMS 0.17 hPa, 95 % ≤ 0.36, max 1.02

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R2 | 0 | 0 | 0 | — |
| 4 hPa | R2 | 0 | 0 | 0 | — |

**Temps stable (marée de 0,5 hPa, dérive lente)**, une mesure toutes les 30 min, filtre météo — erreur de tendance : RMS 0.27 hPa, 95 % ≤ 0.56, max 1.54

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R2 | 0 | 0 | 0 | — |
| 4 hPa | R2 | 0 | 0 | 0 | — |

## B. Randonnée enregistrée (position toutes les 2 s) : 1 200 m de montée en 4 h, 30 min au sommet,
descente en 3 h 30, 10 min de pause par heure, puis refuge avec la position allumée

**Temps stable**, bonnes références (relief ± 10 m, GPS ± 8 m), filtre de l'altitude tel quel — erreur de tendance en marchant : RMS 0.76 hPa, 95 % ≤ 1.47, max 2.89

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R1 | 6 | 0 | 0 | — |
| 3 hPa | R2 | 6 | 0 | 0 | — |
| 3 hPa | R3 | 0 | 0 | 0 | — |
| 3 hPa | R4 | 0 | 0 | 0 | — |
| 4 hPa | R1 | 0 | 0 | 0 | — |
| 4 hPa | R2 | 0 | 0 | 0 | — |
| 4 hPa | R3 | 0 | 0 | 0 | — |
| 4 hPa | R4 | 0 | 0 | 0 | — |

**Temps stable**, bonnes références (relief ± 10 m, GPS ± 8 m), filtre météo (proposé) — erreur de tendance en marchant : RMS 0.50 hPa, 95 % ≤ 0.97, max 2.02

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R1 | 0 | 0 | 0 | — |
| 3 hPa | R2 | 0 | 0 | 0 | — |
| 3 hPa | R3 | 0 | 0 | 0 | — |
| 3 hPa | R4 | 0 | 0 | 0 | — |
| 4 hPa | R1 | 0 | 0 | 0 | — |
| 4 hPa | R2 | 0 | 0 | 0 | — |
| 4 hPa | R3 | 0 | 0 | 0 | — |
| 4 hPa | R4 | 0 | 0 | 0 | — |

**Temps stable**, références médiocres (relief ± 20 m, GPS ± 15 m), filtre de l'altitude tel quel — erreur de tendance en marchant : RMS 1.58 hPa, 95 % ≤ 3.10, max 7.10

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R1 | 157 | 0 | 0 | — |
| 3 hPa | R2 | 157 | 0 | 0 | — |
| 3 hPa | R3 | 69 | 0 | 0 | — |
| 3 hPa | R4 | 0 | 0 | 0 | — |
| 4 hPa | R1 | 77 | 0 | 0 | — |
| 4 hPa | R2 | 77 | 0 | 0 | — |
| 4 hPa | R3 | 27 | 0 | 0 | — |
| 4 hPa | R4 | 0 | 0 | 0 | — |

**Temps stable**, références médiocres (relief ± 20 m, GPS ± 15 m), filtre météo (proposé) — erreur de tendance en marchant : RMS 0.77 hPa, 95 % ≤ 1.51, max 6.31

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R1 | 3 | 0 | 0 | — |
| 3 hPa | R2 | 3 | 0 | 0 | — |
| 3 hPa | R3 | 0 | 0 | 0 | — |
| 3 hPa | R4 | 0 | 0 | 0 | — |
| 4 hPa | R1 | 0 | 0 | 0 | — |
| 4 hPa | R2 | 0 | 0 | 0 | — |
| 4 hPa | R3 | 0 | 0 | 0 | — |
| 4 hPa | R4 | 0 | 0 | 0 | — |

**Front de 1,5 hPa/h dès la 3e heure, pendant 4 h**, bonnes références (relief ± 10 m, GPS ± 8 m), filtre de l'altitude tel quel — erreur de tendance en marchant : RMS 0.78 hPa, 95 % ≤ 1.52, max 3.05

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R1 | 12 | 99 | 1 | -5 min (90 % ≤ +25) |
| 3 hPa | R2 | 12 | 99 | 1 | -5 min (90 % ≤ +25) |
| 3 hPa | R3 | 0 | 100 | 0 | +30 min (90 % ≤ +55) |
| 3 hPa | R4 | 0 | 0 | 100 | — |
| 4 hPa | R1 | 6 | 98 | 2 | +0 min (90 % ≤ +25) |
| 4 hPa | R2 | 6 | 98 | 2 | +0 min (90 % ≤ +25) |
| 4 hPa | R3 | 0 | 96 | 4 | +30 min (90 % ≤ +72) |
| 4 hPa | R4 | 0 | 0 | 100 | — |

**Front de 1,5 hPa/h dès la 3e heure, pendant 4 h**, bonnes références (relief ± 10 m, GPS ± 8 m), filtre météo (proposé) — erreur de tendance en marchant : RMS 1.06 hPa, 95 % ≤ 1.81, max 2.72

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R1 | 0 | 100 | 0 | +35 min (90 % ≤ +56) |
| 3 hPa | R2 | 0 | 100 | 0 | +35 min (90 % ≤ +56) |
| 3 hPa | R3 | 0 | 98 | 2 | +75 min (90 % ≤ +110) |
| 3 hPa | R4 | 0 | 0 | 100 | — |
| 4 hPa | R1 | 0 | 98 | 2 | +45 min (90 % ≤ +71) |
| 4 hPa | R2 | 0 | 98 | 2 | +45 min (90 % ≤ +71) |
| 4 hPa | R3 | 0 | 63 | 37 | +80 min (90 % ≤ +115) |
| 4 hPa | R4 | 0 | 0 | 100 | — |

**Front de 1,5 hPa/h dès la 3e heure, pendant 4 h**, références médiocres (relief ± 20 m, GPS ± 15 m), filtre de l'altitude tel quel — erreur de tendance en marchant : RMS 1.57 hPa, 95 % ≤ 3.06, max 6.32

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R1 | 82 | 97 | 3 | -15 min (90 % ≤ +27) |
| 3 hPa | R2 | 82 | 97 | 3 | -15 min (90 % ≤ +27) |
| 3 hPa | R3 | 32 | 99 | 1 | +5 min (90 % ≤ +45) |
| 3 hPa | R4 | 0 | 0 | 100 | — |
| 4 hPa | R1 | 80 | 94 | 6 | -20 min (90 % ≤ +20) |
| 4 hPa | R2 | 80 | 94 | 6 | -20 min (90 % ≤ +20) |
| 4 hPa | R3 | 34 | 99 | 1 | +15 min (90 % ≤ +51) |
| 4 hPa | R4 | 0 | 0 | 100 | — |

**Front de 1,5 hPa/h dès la 3e heure, pendant 4 h**, références médiocres (relief ± 20 m, GPS ± 15 m), filtre météo (proposé) — erreur de tendance en marchant : RMS 1.23 hPa, 95 % ≤ 2.27, max 7.15

| Seuil | Règle | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| 3 hPa | R1 | 1 | 100 | 0 | +35 min (90 % ≤ +65) |
| 3 hPa | R2 | 1 | 100 | 0 | +35 min (90 % ≤ +65) |
| 3 hPa | R3 | 0 | 97 | 3 | +70 min (90 % ≤ +115) |
| 3 hPa | R4 | 0 | 0 | 100 | — |
| 4 hPa | R1 | 0 | 97 | 3 | +40 min (90 % ≤ +80) |
| 4 hPa | R2 | 0 | 97 | 3 | +40 min (90 % ≤ +80) |
| 4 hPa | R3 | 0 | 73 | 27 | +70 min (90 % ≤ +115) |
| 4 hPa | R4 | 0 | 0 | 100 | — |

## D. Marche position coupée (veille seule, toutes les 10 min), puis refuge ; temps stable ; filtre météo

| Montée | Signal de mouvement | Fausses alertes à 3 hPa (R2) | Erreur de tendance max |
|---|---|---|---|
| 600 m en 2 h | oui (mouvement ou podomètre) | 0 sur 100 | 1.6 hPa |
| 600 m en 2 h | non (baromètre seul) | 0 sur 100 | 2.0 hPa |
| 45 m en 3 h | oui (mouvement ou podomètre) | 0 sur 100 | 2.1 hPa |
| 45 m en 3 h | non (baromètre seul) | 7 sur 100 | 4.7 hPa |

## E. Seuils plus bas (2 et 2,5 hPa en 3 h) ; filtre météo, règle R2

Fausse alerte : la vraie baisse était inférieure au seuil moins 1 hPa (moins de 1 hPa pour le seuil 2).

| Cas | Seuil | Fausses alertes | Baisses vues | Baisses manquées | Délai (médiane, 90 %) |
|---|---|---|---|---|---|
| Bivouac, temps stable | 2 hPa | 0 | 30 | 9 | +5 min (90 % ≤ +15) |
| Bivouac, temps stable | 2,5 hPa | 0 | 3 | 0 | +5 min (90 % ≤ +9) |
| Bivouac, front de 1,5 hPa/h pendant 4 h | 2 hPa | 0 | 124 | 10 | +5 min (90 % ≤ +10) |
| Bivouac, front de 1,5 hPa/h pendant 4 h | 2,5 hPa | 0 | 103 | 0 | +5 min (90 % ≤ +10) |
| Randonnée, temps stable, bonnes références | 2 hPa | 0 | 8 | 6 | +18 min (90 % ≤ +66) |
| Randonnée, temps stable, bonnes références | 2,5 hPa | 0 | 0 | 0 | — |
| Randonnée, temps stable, références médiocres | 2 hPa | 16 | 7 | 7 | +10 min (90 % ≤ +52) |
| Randonnée, temps stable, références médiocres | 2,5 hPa | 10 | 0 | 0 | — |
| Randonnée, front pendant la marche, bonnes références | 2 hPa | 0 | 100 | 0 | +35 min (90 % ≤ +51) |
| Randonnée, front pendant la marche, bonnes références | 2,5 hPa | 0 | 100 | 0 | +35 min (90 % ≤ +51) |
| Randonnée, front pendant la marche, références médiocres | 2 hPa | 5 | 100 | 0 | +30 min (90 % ≤ +56) |
| Randonnée, front pendant la marche, références médiocres | 2,5 hPa | 3 | 100 | 0 | +30 min (90 % ≤ +66) |

