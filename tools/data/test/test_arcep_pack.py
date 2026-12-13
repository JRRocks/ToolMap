import gzip
import os
import struct
import sys
import tempfile
import unittest
import zlib

import numpy as np

sys.path.insert(0, os.path.join(os.path.dirname(__file__), ".."))
import arcep_pack  # noqa: E402


class ArcepPackTest(unittest.TestCase):
    def test_plane_round_trip_and_bit_order(self):
        plane = np.zeros((256, 256), dtype=np.uint8)
        plane[0, :4] = [3, 2, 1, 0]
        plane[255, 255] = 2
        packed = arcep_pack.pack_plane(plane)
        self.assertEqual(16384, len(packed))
        self.assertEqual(0b11100100, packed[0])
        self.assertEqual(0b00000010, packed[-1])
        self.assertTrue(np.array_equal(plane, arcep_pack.unpack_plane(packed)))

    def test_empty_tile_has_no_blob(self):
        self.assertEqual(b"", arcep_pack.pack_tile([np.zeros((256, 256), dtype=np.uint8)] * 10))

    def test_all_networks_is_the_best_of_the_four(self):
        planes = [np.full((256, 256), v, dtype=np.uint8) for v in [1, 0, 3, 1, 0, 2, 2, 0]]
        layers = arcep_pack.with_all(planes)
        self.assertEqual(10, len(layers))
        self.assertEqual(3, layers[8][0, 0])  # voice: orange 1, sfr 3, bouygues 0, free 2
        self.assertEqual(2, layers[9][0, 0])  # internet: 0, 1, 2, 0
        self.assertEqual(["orange-voix", "orange-internet"], arcep_pack.layer_names()[:2])
        self.assertEqual("tous-internet", arcep_pack.layer_names()[9])

    def test_pack_writes_index_and_tiles(self):
        bands = [np.zeros((256, 512), dtype=np.uint8) for _ in range(8)]
        bands[3][10, 300] = 2  # sfr internet, second tile
        with tempfile.TemporaryDirectory() as out:
            count, size = arcep_pack.pack("2026-06-30", out, {"grid": (2000, 1400, 2, 1), "layers": bands},
                                          lambda band, row: band)
            self.assertEqual(1, count)
            with gzip.open(f"{out}/arcep-index.bin.gz") as f:
                index = f.read()
            with open(f"{out}/arcep-tuiles.bin", "rb") as f:
                tiles = f.read()
        self.assertEqual(size, len(tiles))
        self.assertEqual(b"TMAR", index[:4])
        version, zoom, layers, _, x0, y0, nx, ny = struct.unpack(">BBBBHHHH", index[4:16])
        self.assertEqual((1, 12, 10, 2000, 1400, 2, 1), (version, zoom, layers, x0, y0, nx, ny))
        self.assertEqual(b"2026-06-30", index[16:26])
        (label,) = struct.unpack(">H", index[26:28])
        names = index[28:28 + label].decode().split(",")
        self.assertEqual(arcep_pack.layer_names(), names)
        entries = [struct.unpack(">QI", index[28 + label + 12 * i:40 + label + 12 * i]) for i in range(2)]
        self.assertEqual((0, 0), entries[0])
        offset, length = entries[1]
        planes = arcep_pack.unpack_tile(tiles[offset:offset + length], 10)
        self.assertEqual(2, planes[3][10, 300 - 256])
        self.assertEqual(2, planes[9][10, 300 - 256])
        self.assertEqual(1, int(np.count_nonzero(planes[3])))
        self.assertEqual(len(zlib.decompress(tiles)), 10 * 16384)

    def test_tile_of_a_point(self):
        # Paris (2.35 E, 48.86 N) is in the tile (2074, 1409) at zoom 12.
        self.assertEqual((2074, 1409), arcep_pack.tile_of(261600.8, 6251139.6))

    def test_area_by_class_at_the_equator_and_at_60_degrees(self):
        classes = np.full((1, 4), 2, dtype=np.uint8)
        area = arcep_pack.area_by_class(classes, arcep_pack.RES / 2)  # one row centred on the equator
        self.assertAlmostEqual(4 * arcep_pack.RES ** 2, area[2], delta=1)
        my60 = arcep_pack.EARTH / np.pi * np.log(np.tan(np.pi / 4 + np.radians(60) / 2))
        area = arcep_pack.area_by_class(classes, my60 + arcep_pack.RES / 2)
        self.assertAlmostEqual(arcep_pack.RES ** 2, area[2], delta=1)


if __name__ == "__main__":
    unittest.main()
