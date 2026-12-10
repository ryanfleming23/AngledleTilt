package com.example.groupproject

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.CalendarView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Calendar
import android.content.Intent
import android.widget.Toast
import com.example.groupproject.MainActivity.Companion.formatDate


class ArchiveActivity: AppCompatActivity() {

    private var selectedDateMillis: Long = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_archive)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.archive)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val calendarView: CalendarView = findViewById(R.id.calendarView)
        val playButton: Button = findViewById(R.id.playButton)

        // set maximum day (today)
        val now = System.currentTimeMillis()
        calendarView.maxDate = now

        // set the minimum day (can really choose whenever)
        val firstDay = Calendar.getInstance()
        firstDay.set(2000, Calendar.JANUARY, 1, 0, 0, 0)
        calendarView.minDate = firstDay.timeInMillis

        calendarView.date = selectedDateMillis
        playButton.text = "Play ${selectedDateString()}"

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val picked = Calendar.getInstance()
            picked.set(year, month, dayOfMonth)
            selectedDateMillis = picked.timeInMillis
            playButton.text = "Play ${selectedDateString()}"
        }

        playButton.setOnClickListener {
            val intent = Intent(this, TiltActivity::class.java)
            intent.putExtra("DATE", selectedDateString())
            startActivity(intent)
        }

        playButton.setOnClickListener {
            val currDate = selectedDateString()
            val pref = getSharedPreferences(packageName + "_preferences", Context.MODE_PRIVATE)
            val savedScore = pref.getInt(currDate, -1)

            if (savedScore != -1) {
                Toast.makeText(
                    this,
                    "You already played that day!\nYou got $savedScore points.",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                val intent = Intent(this, TiltActivity::class.java)
                intent.putExtra("DATE", currDate)
                startActivity(intent)
            }
        }
    }
    private fun selectedDateString(): String {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = selectedDateMillis
        return formatDate(calendar)
    }

}