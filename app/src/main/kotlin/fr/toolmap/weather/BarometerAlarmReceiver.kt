package fr.toolmap.weather

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import fr.toolmap.data.weather.BarometerWatch

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WeatherEntryPoint {
    fun watch(): BarometerWatch
}

/**
 * The alarm of the barometer's watch went off (P41.3, spec § 7.3): one measure of 2 s, given to the weather barometer,
 * and the next alarm. Android gives a receiver 10 s: the work goes on after [onReceive] returns (`goAsync`) and ends
 * within [BarometerWatch.ALARM_BUDGET_MILLIS].
 */
class BarometerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action != AndroidWatchAlarm.ACTION) return
        val pending = goAsync()
        EntryPointAccessors.fromApplication(context, WeatherEntryPoint::class.java).watch().onAlarm { pending.finish() }
    }
}

/**
 * Sets the alarm of the barometer's watch again when the phone has restarted or ToolMap was updated (P41.3, spec
 * § 7.3): Android forgets the alarms then. `RECEIVE_BOOT_COMPLETED` is already declared (sharing, P22.3).
 */
class BarometerBootReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val pending = goAsync()
        EntryPointAccessors.fromApplication(context, WeatherEntryPoint::class.java).watch().onBoot { pending.finish() }
    }
}
