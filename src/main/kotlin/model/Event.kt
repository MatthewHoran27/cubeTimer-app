package model

data class Event(
    var id: String,
    var possibleMoves: List<String>,
    var scrambleLength: Int,
)
