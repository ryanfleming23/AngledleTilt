package com.example.groupproject

import com.google.firebase.database.FirebaseDatabase

class FirebaseWrapper {

    // Make the database instance
    private val db = FirebaseDatabase.getInstance()

    // Writes a player's score for a given game date into Firebase
    fun writeScore(date: String?, score: Int) {
        // if the date is valid then write to the date folder in scores
        if (!date.isNullOrBlank()) {
            db.getReference("scores").child(date).push().setValue(score)
        }
    }

    // Reads the list of scores for the given date from Firebase, then computes what percentage
    // of scores are less than or equal to the given score, then passes that percentile (0 to 99)
    // into onPercentileUpdated()
    fun getPercentile(date: String?, score: Int, onPercentileUpdated: (Int?) -> Unit) {
        if (date.isNullOrBlank()) {
            onPercentileUpdated(null)
            return
        }

        // gets a snapshot of the scores for the given date and waits until its all done
        db.getReference("scores").child(date).get().addOnSuccessListener { dataSnapshot ->
            // checks to see if there are already scores for the given date
            if (!dataSnapshot.exists()) {
                onPercentileUpdated(null)
                return@addOnSuccessListener
            }

            val scores = mutableListOf<Int>()
            // looks through the pushed values
            for (child in dataSnapshot.children) {
                // adds the scores to the local list
                val s = child.getValue(Int::class.java)
                if (s != null) {
                    scores.add(s)
                }
            }
            // goes through scores to count how many are less than or equal to the given score
            var count = 0
            for (s in scores) {
                if (s <= score) {
                    count++
                }
            }
            // find the percentage turns it to an int and makes it between 0 and 99
            val percentile = ((count.toDouble() / scores.size) * 100).toInt().coerceIn(0, 99)
            // calls the function for after its done with the percentile
            onPercentileUpdated(percentile)
        }.addOnFailureListener {
            onPercentileUpdated(null)
        }
    }

    // Saves a user's 1-5 star rating for the given date to Firebase, then calculates and passes average rating into onRatingUpdated()
    fun writeDifficultyRating(date: String?, stars: Int, onRatingUpdated: (Float?) -> Unit) {
        if (date.isNullOrBlank()) {
            onRatingUpdated(null)
            return
        }
        // goes to the ratings folder of the database
        val ratingsRef = db.getReference("ratings").child(date)
        // pushes the new rating to the database with its own id
        ratingsRef.push().setValue(stars).addOnSuccessListener {
            // after doing that it gets all the ratings and calculates the average
            ratingsRef.get().addOnSuccessListener { dataSnapshot ->
                val ratings = mutableListOf<Int>()
                for (child in dataSnapshot.children) {
                    val r = child.getValue(Int::class.java)
                    if (r != null) {
                        ratings.add(r)
                    }
                }
                //if ratings it good it gets pushed to ResultsActivity
                if (ratings.isNotEmpty()) {
                    val average = ratings.average().toFloat()
                    onRatingUpdated(average)
                } else {
                    onRatingUpdated(null)
                }
            //failure listeners
            }.addOnFailureListener {
                onRatingUpdated(null)
            }
        }.addOnFailureListener {
            onRatingUpdated(null)
        }
    }

}