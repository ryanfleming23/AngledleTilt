package com.example.groupproject

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class TiltActivity : AppCompatActivity() {
    private lateinit var angle: Angle
    private lateinit var tiltTracker: TiltTracker

    private var isLocked: Boolean = false

    private lateinit var angleText: TextView
    private lateinit var angleView: AngleView
    private lateinit var doubleTapText: TextView
    private lateinit var resultsButton: Button

    @SuppressLint("ClickableViewAccessibility", "SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tilt)

        angle = Angle(intent.getStringExtra("DATE"))

        angleText = findViewById(R.id.angle_text)
        angleView = findViewById(R.id.angle_view)
        doubleTapText = findViewById(R.id.double_tap_text)
        resultsButton = findViewById(R.id.results_button)

        angleText.text = "Estimate ${angle.getAngle()}°"

        val mainLayout: RelativeLayout = findViewById(R.id.tilt_main)
        val doubleTapDetector = GestureDetector(
            this,
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onDoubleTap(e: MotionEvent): Boolean {
                    lockGuess()
                    return true
                }
            }
        )

        mainLayout.isClickable = true
        mainLayout.setOnTouchListener { _, event ->
            doubleTapDetector.onTouchEvent(event)
            true
        }

        resultsButton.setOnClickListener {
            // TODO go to results page, passing the date and score
            Log.d("TiltActivity", "Intent to go to results page")

            // Just going to another angle guess for now
            val intent = Intent(this, TiltActivity::class.java).putExtra(
                "DATE", "${Random.nextInt()}" // Placeholder date, can be any consistent format
            )
            startActivity(intent)
        }

        tiltTracker = TiltTracker(this) { currAngle ->
            if (!isLocked) {
                angleView.updateMeasuredAngle(currAngle)
                Log.d("TiltActivity", "Current measured angle: $currAngle")
            }
        }
    }

    private fun lockGuess() {
        if (!isLocked) {
            isLocked = true
            tiltTracker.stop()

            doubleTapText.visibility = View.INVISIBLE
            resultsButton.visibility = View.VISIBLE

            angleView.revealActualAngle(angle.getAngle())
        }
    }

    override fun onResume() {
        super.onResume()
        tiltTracker.start()
    }

    override fun onPause() {
        super.onPause()
        tiltTracker.stop()
    }
}