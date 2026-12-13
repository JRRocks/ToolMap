# Tuiles d'altitudes réelles (tests de P41.1)

Trois tuiles Terrarium de 256 px, telles que le serveur les donne, pour les tests de parité du moteur natif
(`EngineParityTest`, pente et orientation) :

| Fichier | Lieu |
|---|---|
| `13-4252-2915.png` | vallée de Chamonix (zoom 13, celui des masques) |
| `12-2126-1456.png` | même massif, zoom 12 |
| `10-532-362.png` | de Chamonix à Zermatt, zoom 10 |

Source : AWS Open Data Terrain Tiles (Mapzen), `https://s3.amazonaws.com/elevation-tiles-prod/terrarium/{z}/{x}/{y}.png`.
Attribution demandée : « Altitudes : Mapzen, AWS Terrain Tiles ». Téléchargées par `tools/p41-pente/fetch-dem.sh`.
