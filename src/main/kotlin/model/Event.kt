package model

/**
 * Represents a puzzle event category along with its scramble generation rules.
 *
 * @property id The unique identifier for the event (e.g., `"3x3"`, `"4x4"`).
 * @property possibleMoves The list of valid move notations permitted when generating scrambles for this event.
 * @property scrambleLength The total number of moves generated in a standard scramble sequence for this event.
 */
data class Event(
    var id: String,
    var possibleMoves: List<String>,
    var scrambleLength: Int,
)
