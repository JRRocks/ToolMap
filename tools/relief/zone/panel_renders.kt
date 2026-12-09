    // ---- p41-relief, questions 10 and 11 -------------------------------------------------------------------------
    // Put by tools/relief/zone/apply.py (branch of p41-relief) into a scratch copy of this test, branch
    // claude/gifted-bell-dgm6e5 at d3ae078: images 26 to 32 of docs/previews/p41-relief. Never pushed here.

    /** 26: « Enregistrer une zone » today at its opening, « Cartes » folded. */
    @Test
    fun p41ReliefFoldedToday() = p41Relief("26-zone-replie-actuel", P41Variant.TODAY, unfold = false)

    /** 27: today, « Cartes » unfolded (as 7c of p41-sortie). */
    @Test
    fun p41ReliefUnfoldedToday() = p41Relief("27-zone-depliee-actuel", P41Variant.TODAY, unfold = true)

    /** 28: question 10 a, a row of its own that counts the tiles it adds to the row of the maps. */
    @Test
    fun p41ReliefTwoRows() = p41Relief("28-zone-deux-lignes", P41Variant.TWO_ROWS, unfold = true)

    /**
     * 29: question 10 b, the row of the maps widened to the needs of the tool. The list as it opens, from the top: it
     * scrolls by 14 dp only, too little to hide the title of the first row, which a scrolled list would cut in two.
     */
    @Test
    fun p41ReliefOneRow() = p41Relief("29-zone-une-ligne", P41Variant.ONE_ROW, unfold = true)

    /** 30: question 11 a, folded, the summary of « Cartes » names the elevation tiles and their weight. */
    @Test
    fun p41ReliefFoldedNamed() =
        p41Relief("30-zone-replie-altitudes", P41Variant.TWO_ROWS, unfold = false, mention = true)

    /** 31: question 11 b, folded as today: the elevation tiles only in the total. */
    @Test
    fun p41ReliefFoldedPlain() = p41Relief("31-zone-replie-sans-mention", P41Variant.TWO_ROWS, unfold = false)

    /**
     * 32: question 11 a when the summary does not hold in two lines: four maps, the last name cut, the mention whole.
     */
    @Test
    fun p41ReliefFoldedCut() =
        p41Relief(
            "32-zone-replie-noms-coupes",
            P41Variant.TWO_ROWS,
            unfold = false,
            mention = true,
            under = listOf("ign-ortho", "osm"),
        )

    private enum class P41Variant { TODAY, TWO_ROWS, ONE_ROW }

    /** The panel's resources, with the label of the row of the tool and, on request, the mention of the summary. */
    private class P41Resources(
        base: Resources,
    ) : Resources(base.assets, base.displayMetrics, base.configuration) {
        var mention: String? = null

        override fun getString(
            id: Int,
            vararg formatArgs: Any?,
        ): String =
            if (id == R.string.sa_elevation_row && formatArgs.singleOrNull() == RELIEF_FOR) {
                "Altitudes ($RELIEF_FOR)"
            } else {
                super.getString(id, *formatArgs)
            }

        override fun getQuantityString(
            id: Int,
            quantity: Int,
            vararg formatArgs: Any?,
        ): String {
            val text = super.getQuantityString(id, quantity, *formatArgs)
            val more = mention
            return if (id == R.plurals.sa_maps_count && more != null) "$text · $more" else text
        }
    }

    private fun p41Relief(
        name: String,
        variant: P41Variant,
        unfold: Boolean,
        mention: Boolean = false,
        under: List<String> = emptyList(),
    ) {
        val out = folder()
        val fixture = MapsPanelFixture(builtin = true)
        // With more maps (32), the summary cuts their names first, as P41.4.6 is to code it (SaveAreaPanel.kt here).
        P41Summary.keepTail = under.isNotEmpty()
        try {
            ShadowStatFs.registerStats(RuntimeEnvironment.getApplication().filesDir, 1_250_000, 1_220_000, 1_220_000)
            val vm = fixture.vm
            for (layer in vm.state.value.stack.topToBottom()) vm.removeLayer(layer.id)
            for (id in under) vm.addLayer(id)
            vm.addLayer("opentopomap")
            vm.addLayer("ign-pentes")
            val slopes = vm.state.value.stack.topToBottom().first { it.sourceId == "ign-pentes" }
            vm.setElevationRange(slopes.id, SLOPES_FROM, null, RangeLogic.AND)
            val density = RuntimeEnvironment.getApplication().resources.displayMetrics.density
            val frame = ZoneMap.frame(density)
            val camera = ZoneMap.camera
            val (north, west) = frame.ground(0.0, 0.0)
            val (south, east) = frame.ground(SCREEN_WIDTH.value.toDouble(), SCREEN_HEIGHT_DP)
            val tileZoom = ZoomMapping.forScreen(density.toDouble(), 1.0).toTileZoom(camera.zoom).toInt()
            fixture.maps.openSaveArea(ZoneShape.Rectangle(west, south, east, north), tileZoom, vm.state.value.stack)
            val zone = ZoneMap.zone
            fixture.maps.dragCorner(AreaCorner.NORTH_WEST, zone.north, zone.west)
            fixture.maps.dragCorner(AreaCorner.SOUTH_EAST, zone.south, zone.east)
            var shown by mutableStateOf<SaveAreaUi?>(null)
            var board: MarkBoard? = null
            var labels: P41Resources? = null
            rule.setContent {
                Themed(false) {
                    MarkLayer(Modifier.fillMaxSize()) {
                        val marks = LocalMarkBoard.current
                        val base = LocalResources.current
                        val own = remember(base) { P41Resources(base) }
                        SideEffect {
                            board = marks
                            labels = own
                        }
                        shown?.let { ZoneScene(map("zone"), camera, frame, it, fixture.maps, own) }
                    }
                }
            }
            val end = System.currentTimeMillis() + ESTIMATE_TIMEOUT_MS
            while (fixture.maps.area.value?.estimating != false || fixture.maps.storageFigures.value == null) {
                check(System.currentTimeMillis() < end) { "Timed out waiting for the estimate of the zone" }
                rule.waitForIdle()
                Thread.sleep(POLL_MS)
            }
            val today = checkNotNull(fixture.maps.area.value)
            val ui = p41Variant(today, variant)
            val ready = ui.estimate as ZoneEstimate.Ready
            val elevation = ui.rows.filter { it.checked && it.isElevation }
            val elevationBytes = elevation.sumOf { ready.perSource.getValue(it.source.id).bytes }
            // The words of the mention do not break: « altitudes 12,4 Mo » goes to the next line as a whole.
            val words = "altitudes ${formatBytes(elevationBytes)}".replace(' ', ' ')
            if (mention) checkNotNull(labels).mention = words
            shown = ui
            rule.waitForIdle()
            if (unfold) {
                rule.onNodeWithText("Cartes").performClick()
                rule.waitForIdle()
                if (variant != P41Variant.ONE_ROW) {
                    val target = if (variant == P41Variant.TWO_ROWS) "Altitudes ($RELIEF_FOR)" else "Altitudes (pour"
                    rule.onNode(hasText(target, substring = true)).performScrollTo()
                    rule.waitForIdle()
                }
            }
            val edge = 4 * density
            val outset = Rect(edge, edge, edge, edge)
            // Around words in a line of small text, 1.5 dp thick: 2 dp clear of the descenders of the line above,
            // 1 dp of its own capitals (30, 32: 9 px between the two lines).
            val words3 = Rect(3 * density, -0.5f * density, 3 * density, 0f)
            // 32: the mention follows « 4 sur 4 · » on its line: 2 dp clear of the « · », 1.5 dp of the « a ».
            val after = Rect(2.5f * density, -0.5f * density, 3 * density, 0f)
            // Around « 4,6 Mo » (28), as thin: 2 dp clear of the « · » before it, 1.5 dp of the « 4 », 5 dp of the
            // title, 7 of the strip.
            val wide = Rect(2.5f * density, 2 * density, 3 * density, 2 * density)
            val corner = 12 * density
            val small = 6 * density
            val marks =
                when {
                    unfold && variant == P41Variant.TWO_ROWS -> {
                        val maps = ui.rows.first { it.isElevation && it.source.id != RELIEF_ID }
                        val weight = formatBytes(ready.perSource.getValue(maps.source.id).bytes)
                        listOf(
                            MarkedArea(row("Altitudes ($RELIEF_FOR)"), outset, true, corner, "NOUVEAU"),
                            MarkedArea(p41TextBox(weight), wide, true, small, "MODIFIÉE", beside = true, thin = true),
                        )
                    }

                    unfold && variant == P41Variant.ONE_ROW -> {
                        listOf(MarkedArea(row("Altitudes (pour", substring = true), outset, true, corner, "MODIFIÉE"))
                    }

                    mention -> {
                        // Beside the outline (30); above its right end when the mention ends a full line (32).
                        val full = under.isNotEmpty()
                        val box = p41TextBox(words)
                        listOf(
                            MarkedArea(
                                box,
                                if (full) after else words3,
                                true,
                                small,
                                "NOUVEAU",
                                beside = !full,
                                above = full,
                                thin = true,
                            ),
                        )
                    }

                    else -> {
                        emptyList()
                    }
                }
            if (marks.isNotEmpty()) {
                rule.runOnIdle { marks.forEachIndexed { i, mark -> checkNotNull(board).marks["p41-$i"] = mark } }
                rule.waitForIdle()
            }
            save(rule.onRoot().captureToImage(), out, name)
            val figures =
                JSONObject()
                    .put("tiles", ready.tiles)
                    .put("bytes", ready.bytes)
                    .put("total", formatBytes(ready.bytes))
                    .put("elevationBytes", elevationBytes)
                    .put("mention", words)
            for (r in ui.rows) {
                val e = ready.perSource[r.source.id]
                figures.put(r.source.id, if (e == null) "unchecked" else "${e.tiles} tiles, ${formatBytes(e.bytes)}")
            }
            File(out, "$name.figures.json").writeText(figures.toString(2))
        } finally {
            P41Summary.keepTail = false
            fixture.close()
        }
    }

    /** Where [words] are drawn in the text that holds them, in pixels of the window. */
    private fun p41TextBox(words: String): Rect {
        val node = rule.onNode(hasText(words, substring = true), useUnmergedTree = true).fetchSemanticsNode()
        val layouts = mutableListOf<TextLayoutResult>()
        checkNotNull(node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action).invoke(layouts)
        val layout = layouts.first()
        val start = layout.layoutInput.text.text.indexOf(words)
        check(start >= 0) { "No « $words » in the text" }
        var left = Float.MAX_VALUE
        var top = Float.MAX_VALUE
        var right = -Float.MAX_VALUE
        var bottom = -Float.MAX_VALUE
        for (i in start until start + words.length) {
            val b = layout.getBoundingBox(i)
            left = minOf(left, b.left)
            top = minOf(top, b.top)
            right = maxOf(right, b.right)
            bottom = maxOf(bottom, b.bottom)
        }
        return Rect(left, top, right, bottom).translate(node.positionInRoot)
    }

    /**
     * The panel of [today] in [variant]. The elevation tiles at 124 Kio each, as the spec of p41-relief proposes for a
     * source without stored tiles to average (§ 9; the app guesses 20 kB, the size of a tile of a map).
     */
    private fun p41Variant(
        today: SaveAreaUi,
        variant: P41Variant,
    ): SaveAreaUi {
        if (variant == P41Variant.TODAY) return today
        val ready = today.estimate as ZoneEstimate.Ready
        val dem = today.rows.first { it.isElevation }
        val zone = today.selection
        val box = Bounds(zone.west, zone.south, zone.east, zone.north)
        val forMaps = TilePlanner.tiles(DownloadArea.Rectangle(box), dem.minZoom..dem.maxZoom).toSet()
        check(forMaps.size.toLong() == ready.perSource.getValue(dem.source.id).tiles) { "Not the tiles of the app" }
        val forTool = p41ToolTiles(zone)
        return when (variant) {
            P41Variant.TWO_ROWS -> {
                val row =
                    AreaRow(dem.source.copy(id = RELIEF_ID), true, forMaps = listOf(RELIEF_FOR), minZoom = 9, maxZoom = 13)
                val perSource =
                    ready.perSource + (dem.source.id to p41Estimate(forMaps)) + (RELIEF_ID to p41Estimate(forTool - forMaps))
                today.copy(rows = today.rows + row, estimate = ZoneEstimate.Ready(perSource))
            }

            else -> {
                val widened = dem.copy(forMaps = dem.forMaps + RELIEF_FOR)
                val perSource = ready.perSource + (dem.source.id to p41Estimate(forMaps + forTool))
                today.copy(
                    rows = today.rows.map { if (it.isElevation) widened else it },
                    estimate = ZoneEstimate.Ready(perSource),
                )
            }
        }
    }

    private fun p41Estimate(tiles: Set<TileId>): SourceEstimate =
        SourceEstimate(
            tiles.size.toLong(),
            tiles.size * RELIEF_TILE_BYTES,
            tiles.groupingBy { it.z }.eachCount().mapValues { it.value.toLong() }.toSortedMap(),
        )

    /** The tiles of the relief tools around [zone] (spec of p41-relief, § 9): the zone grown by the band of each zoom. */
    private fun p41ToolTiles(zone: AreaSelection): Set<TileId> {
        val middle = Math.toRadians((zone.north + zone.south) / 2)
        val tiles = mutableSetOf<TileId>()
        for ((z, km) in RELIEF_BANDS) {
            val dLat = km * 1000 / 111_132.0
            val dLon = km * 1000 / (111_320.0 * cos(middle))
            val box = Bounds(zone.west - dLon, zone.south - dLat, zone.east + dLon, zone.north + dLat)
            tiles += TilePlanner.tiles(DownloadArea.Rectangle(box), z..z)
        }
        return tiles
    }
