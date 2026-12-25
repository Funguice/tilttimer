package com.example.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.acos
import kotlin.math.sqrt

/**
 * Calculates tilt angle from the horizontal plane using gravity or accelerometer data.
 * When the phone is lying flat on a table, the tilt angle is 0 degrees.
 */
class TiltSensorManager(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val sensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
        ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    var onAngleChanged: ((Float) -> Unit)? = null

    private val gravity = FloatArray(3)
    private var hasInitialReading = false
    private var lastDispatchedAngle = -999f
    private val tiltThreshold = 8.0f

    fun startListening() {
        if (sensor != null && sensorManager != null) {
            hasInitialReading = false
            lastDispatchedAngle = -999f
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    fun stopListening() {
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        val x: Float
        val y: Float
        val z: Float

        if (!hasInitialReading) {
            gravity[0] = event.values[0]
            gravity[1] = event.values[1]
            gravity[2] = event.values[2]
            hasInitialReading = true
            x = gravity[0]
            y = gravity[1]
            z = gravity[2]
        } else {
            // Low-pass filter for smooth readings without jitter
            val alpha = 0.6f
            gravity[0] = alpha * gravity[0] + (1 - alpha) * event.values[0]
            gravity[1] = alpha * gravity[1] + (1 - alpha) * event.values[1]
            gravity[2] = alpha * gravity[2] + (1 - alpha) * event.values[2]
            x = gravity[0]
            y = gravity[1]
            z = gravity[2]
        }

        val angle = calculateTiltAngle(x, y, z)
        val wasTilted = lastDispatchedAngle > tiltThreshold
        val isTilted = angle > tiltThreshold
        val stateChanged = wasTilted != isTilted
        val angleChangedSignificantly = kotlin.math.abs(angle - lastDispatchedAngle) >= 0.5f

        if (lastDispatchedAngle < -900f || stateChanged || angleChangedSignificantly) {
            lastDispatchedAngle = angle
            onAngleChanged?.invoke(angle)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No-op
    }

    companion object {
        /**
         * Calculates the angle in degrees between the device screen normal (Z axis)
         * and the true vertical gravity vector.
         * Returns 0 degrees when level horizontal, up to 90 degrees when upright,
         * and 180 degrees when face down.
         */
        fun calculateTiltAngle(x: Float, y: Float, z: Float): Float {
            val norm = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
            if (norm < 0.0001f) return 0f
            val cosZ = (z / norm).coerceIn(-1.0f, 1.0f)
            return Math.toDegrees(acos(cosZ.toDouble())).toFloat()
        }
    }
}
