# Corpus des positions dans un texte (P41.10, `PositionExtractor`)

Textes inventés, positions publiques (sommets, stations, villes) : aucune vraie position de personne, aucun numéro réel.

- `positives.txt` : blocs séparés par une ligne vide. Lignes `> ` : le texte (plusieurs lignes jointes par un saut de
  ligne) ; lignes `= lat lon [étiquette]` : position attendue à 10⁻⁶ ° près, dans l'ordre du texte (l'étiquette,
  si elle est écrite, doit être exacte ; `=` sans étiquette ne la vérifie pas, `=-` exige qu'il n'y en ait pas) ;
  `~ lat lon` : référence de quadrillage (UTM, MGRS, Lambert 93) arrondie au mètre, attendue à 1,5 m près ;
  `+alt <m>`, `+acc <m>`, `+time <s>` : altitude, précision et heure de la position d'au-dessus ;
  `!unresolved <requête ou ->` : lien qui demande le réseau ou une recherche.
- `negatives.txt` : un texte par ligne (`\n` pour un saut de ligne) ; aucune position ne doit en sortir.
