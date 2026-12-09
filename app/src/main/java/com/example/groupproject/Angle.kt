package com.example.groupproject

import kotlin.math.abs
import kotlin.random.Random

class Angle {

    private var angle: Int = 0

    constructor(date: String) {
        val randGenerator = Random(date.hashCode())
        angle = randGenerator.nextInt(361)
    }

    fun getAngle(): Int {
        return angle
    }

    fun getScore(guess: Int): Int {
        val diff = abs(guess - angle)
        return 100 - ((minOf(diff, 360 - diff) * 100) / 360)
    }
}