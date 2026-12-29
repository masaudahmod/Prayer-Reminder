package com.example.location

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Qibla

data class CompassHeadingState(
    val azimuthDegrees: Float = 0f,
    val hasSensor: Boolean = false,
)

object QiblaMath {
    /**
     * Exact Qibla bearing in degrees clockwise from True North (0..360)
     * calculated via Adhan library toward Makkah (21.4225, 39.8262).
     */
    fun calculateBearing(latitude: Double, longitude: Double): Double {
        val raw = Qibla(Coordinates(latitude, longitude)).direction
        return ((raw % 360.0) + 360.0) % 360.0
    }

    fun getBanglaCardinalDirection(degrees: Double): String {
        val d = ((degrees % 360.0) + 360.0) % 360.0
        return when {
            d < 22.5 || d >= 337.5 -> "উত্তর"
            d < 67.5 -> "উত্তর-পূর্ব"
            d < 112.5 -> "পূর্ব"
            d < 157.5 -> "দক্ষিণ-পূর্ব"
            d < 202.5 -> "দক্ষিণ"
            d < 247.5 -> "দক্ষিণ-পশ্চিম"
            d < 292.5 -> "পশ্চিম"
            else -> "পশ্চিম-উত্তর-পশ্চিম"
        }
    }
}

@Composable
fun rememberCompassHeading(): State<CompassHeadingState> {
    val context = LocalContext.current
    val state = remember { mutableStateOf(CompassHeadingState()) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sensorManager == null || (rotationSensor == null && (accelSensor == null || magnetSensor == null))) {
            state.value = CompassHeadingState(azimuthDegrees = 0f, hasSensor = false)
            return@DisposableEffect onDispose { }
        }

        val displayManager = context.getSystemService(DisplayManager::class.java)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMagnet = false
        val rotationMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        var smoothedAzimuth = 0f
        var initialized = false

        fun pushMatrix(matrix: FloatArray) {
            val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
            val (axisX, axisY) = when (rotation) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            SensorManager.remapCoordinateSystem(matrix, axisX, axisY, remappedMatrix)
            SensorManager.getOrientation(remappedMatrix, orientation)
            val rawDegrees = ((Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f)

            if (!initialized) {
                smoothedAzimuth = rawDegrees
                initialized = true
            } else {
                var delta = rawDegrees - smoothedAzimuth
                if (delta > 180f) delta -= 360f
                if (delta < -180f) delta += 360f
                smoothedAzimuth = (smoothedAzimuth + delta * 0.18f + 360f) % 360f
            }
            state.value = CompassHeadingState(azimuthDegrees = smoothedAzimuth, hasSensor = true)
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        pushMatrix(rotationMatrix)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                        if (hasMagnet && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            pushMatrix(rotationMatrix)
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMagnet = true
                        if (hasGravity && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            pushMatrix(rotationMatrix)
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magnetSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }

        state.value = state.value.copy(hasSensor = true)

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    return state
}
