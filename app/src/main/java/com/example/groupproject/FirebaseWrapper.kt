package com.example.groupproject

class FirebaseWrapper {

    // Writes a player's score for a given game date into Firebase
    fun writeScore(date: String?, score: Int) {

    }

    // Reads the list of scores for the given date from Firebase, then computes what percentage
    // of scores are less than or equal to the given score, then passes that percentile (0 to 99)
    // into onPercentileUpdated()
    fun getPercentile(date: String?, score: Int, onPercentileUpdated: (Int?) -> Unit) {
        onPercentileUpdated(null)
    }

    // Saves a user's 1-5 star rating for the given date to Firebase, return average rating
    fun writeDifficultyRating(date: String?, stars: Int): Float? {
        return null
    }

}