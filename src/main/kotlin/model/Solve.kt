package model

/**
 * Represents a single completed puzzle solve attempt recorded by a user.
 *
 * @property id The unique sequential identifier for the solve.
 * @property time The recorded duration of the solve in seconds.
 * @property eventRef The identifier referencing the associated [Event] (e.g., `"3x3"`).
 * @property userRef The identifier referencing the [User] who completed the solve.
 * @property scramble The scramble sequence applied to the puzzle prior to solving.
 * @property dateCompleted The timestamp or date string indicating when the solve was completed.
 */
data class Solve(
    var id: Int,
    var time: Double,
    var eventRef: String,
    var userRef: Int,
    var scramble: String,
    var dateCompleted: String,
)
