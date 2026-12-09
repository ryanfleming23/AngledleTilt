package com.example.groupproject

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.roundToInt

class TiltTracker: SensorEventListener {

    private var sensorManager: SensorManager
    private var rotationSensor: Sensor? = null
    private val rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)

    private val onAngleChanged: (Float) -> Unit

    constructor(context: Context, onAngleChanged: (Float) -> Unit) {
        sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        this.onAngleChanged = onAngleChanged
    }

    fun start() {
        rotationSensor?.let { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        rotationSensor?.let { sensor ->
            sensorManager.unregisterListener(this, sensor)
        } ?: sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_GAME_ROTATION_VECTOR ||
            event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {

            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
            SensorManager.getOrientation(rotationMatrix, orientationAngles)

            val pitchRadians = orientationAngles[1].toDouble()
            val rollRadians = orientationAngles[2].toDouble()

            val pitchDegrees = Math.toDegrees(if (pitchRadians.isNaN()) 0.0 else pitchRadians).roundToInt()
            val rollDegrees = Math.toDegrees(if (rollRadians.isNaN()) 0.0 else rollRadians).roundToInt()

            val angle = (if (rollDegrees < 0) 180 + pitchDegrees else 360 - pitchDegrees) % 360.0f
            onAngleChanged(angle)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}