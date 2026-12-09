package fr.toolmap.settings

import fr.toolmap.data.altitude.PressureSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** A phone with or without a barometer, for the rows of the pressure alert (P41.3.5); it measures nothing. */
class FakePressureSource(
    override val available: Boolean,
) : PressureSource {
    override fun pressures(): Flow<Double> = emptyFlow()
}
