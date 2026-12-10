package com.example.groupproject

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ResultsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_results)

        val date = intent.getStringExtra("DATE")
        val score = intent.getIntExtra("SCORE", 0)

        val scoreText: TextView = findViewById(R.id.score_text)
        val percentileText: TextView = findViewById(R.id.percentile_text)
        val difficultyRatingBar: RatingBar = findViewById(R.id.rating_bar)
        val archiveButton: Button = findViewById(R.id.archive_button)
        val ratingAverageText: TextView = findViewById(R.id.rating_average_text)

        scoreText.text = "Score: $score"

        val firebase = FirebaseWrapper()
        firebase.writeScore(date, score)

        firebase.getPercentile(date, score) { percentile ->
            percentileText.text = if (percentile != null) {
                if (percentile > 93) {
                    "You did better than\n$percentile% of players!"
                } else {
                    "You did better than\n$percentile% of players"
                }
            } else {
                "Check your internet connection\nto compare your score to others!"
            }
        }

        difficultyRatingBar.setOnRatingBarChangeListener { _, rating, fromUser ->
            if (fromUser && rating >= 1f) {
                val stars = rating.toInt()
                difficultyRatingBar.setIsIndicator(true)

                // lambda waits to get the average after writing the rating
                firebase.writeDifficultyRating(date, stars) { average ->
                    if (average != null) {
                        ratingAverageText.text = "Average Difficulty: ${"%.1f".format(average)}"
                        ratingAverageText.visibility = View.VISIBLE
                    }
                }

                Toast.makeText(this, "Saved $stars-star difficulty", Toast.LENGTH_SHORT).show()
            }
        }

        archiveButton.setOnClickListener {
            val intent = Intent(this, ArchiveActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }

    }
}