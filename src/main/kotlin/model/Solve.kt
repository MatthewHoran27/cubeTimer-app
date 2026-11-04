package model

data class Solve(
    var id: Int,
    var time: Double,
    var eventRef: String,
    var userRef: Int,
    var scramble: String,
    var dateCompleted: String,
)
