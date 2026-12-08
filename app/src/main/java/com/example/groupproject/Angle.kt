package com.example.groupproject

import kotlin.random.Random

class Angle {

    private var angle: Int = 0

    constructor(date: String?) {
        if (date != null) {
            val randGenerator = Random(date.hashCode())
            angle = randGenerator.nextInt(361)
        }
    }

    fun getAngle(): Int {
        return angle
    }

    fun getScore(guess: Int): Int {
        return 100 - ((guess - angle) / 360)
    }
}