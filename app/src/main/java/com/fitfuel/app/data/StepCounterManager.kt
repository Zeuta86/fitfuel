package com.fitfuel.app.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

/**
 * Lightweight listener for Android's inbuilt low-power hardware pedometer
 * (Sensor.TYPE_STEP_COUNTER). Reports cumulative steps since last device reboot.
 */
class StepCounterManager(
    context: Context,
    private val onCumulativeSteps: (Long) -> Unit
) : SensorEventListener {

    private val sensorManager = context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val stepCounterSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private var isRegistered = false

    val hasStepSensor: Boolean
        get() = stepCounterSensor != null

    fun start() {
        val sensor = stepCounterSensor ?: return
        if (isRegistered) return
        isRegistered = sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
    }

    fun stop() {
        if (!isRegistered) return
        sensorManager.unregisterListener(this)
        isRegistered = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_STEP_COUNTER) return
        val totalStepsSinceBoot = event.values.firstOrNull()?.toLong() ?: return
        onCumulativeSteps(totalStepsSinceBoot)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No-op
    }
}
