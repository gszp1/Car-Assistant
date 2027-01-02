package com.github.gszp1.carassistant.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transformLatest

private const val DarkBelowLux = 10f
private const val BrightAboveLux = 40f
private const val SettleDurationMillis = 2_000L

internal fun isDark(illuminanceLux: Float, wasDark: Boolean): Boolean =
    if (wasDark) illuminanceLux <= BrightAboveLux else illuminanceLux < DarkBelowLux

@OptIn(ExperimentalCoroutinesApi::class)
internal fun Flow<Float>.toDarkSurroundings(
    settleDurationMillis: Long = SettleDurationMillis,
): Flow<Boolean> = flow {
    var settledDark: Boolean? = null
    emitAll(
        map { illuminanceLux -> isDark(illuminanceLux, wasDark = settledDark == true) }
            .distinctUntilChanged()
            .transformLatest { dark ->
                if (settledDark != null) delay(settleDurationMillis)
                settledDark = dark
                emit(dark)
            },
    )
}

fun darkSurroundings(context: Context): Flow<Boolean> {
    val sensorManager = context.getSystemService(SensorManager::class.java) ?: return emptyFlow()
    val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) ?: return emptyFlow()
    return sensorManager.illuminance(lightSensor).toDarkSurroundings()
}

private fun SensorManager.illuminance(lightSensor: Sensor): Flow<Float> = callbackFlow {
    val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            trySend(event.values.first())
        }

        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit
    }
    registerListener(listener, lightSensor, SensorManager.SENSOR_DELAY_NORMAL)
    awaitClose { unregisterListener(listener) }
}
