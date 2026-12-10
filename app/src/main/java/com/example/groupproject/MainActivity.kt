package com.example.groupproject

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var adView: AdView

    companion object {
        fun formatDate(calendar: Calendar): String {
            return SimpleDateFormat("M-d-yyyy", Locale.US).format(calendar.time)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val startButton: Button = findViewById(R.id.startButton)
        val archiveButton: Button = findViewById(R.id.archiveButton)
        adView = findViewById(R.id.adView)

        startButton.setOnClickListener {
            val currDate = formatDate(Calendar.getInstance())
            val pref = getSharedPreferences(packageName + "_preferences", Context.MODE_PRIVATE)
            val savedScore = pref.getInt(currDate, -1)

            if (savedScore != -1) {
                Toast.makeText(
                    this,
                    "You already played today!\nYou got $savedScore points.",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                val intent = Intent(this, TiltActivity::class.java)
                intent.putExtra("DATE", currDate)
                startActivity(intent)
            }
        }

        archiveButton.setOnClickListener {
            val intent = Intent(this, ArchiveActivity::class.java)
            startActivity(intent)
        }

        MobileAds.initialize(this)
        adView.loadAd(AdRequest.Builder().build())
    }

    override fun onPause() {
        adView.pause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        adView.resume()
    }

    override fun onDestroy() {
        adView.destroy()
        super.onDestroy()
    }

}