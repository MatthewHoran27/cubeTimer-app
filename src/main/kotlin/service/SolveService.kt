package service

import model.Event
import model.Solve
import persistence.Serializer
import utils.NxNCube

/**
 * Service class responsible for managing [Solve] records, generating puzzle scrambles,
 * and rendering cube scramble states.
 *
 * @param serializerType The [Serializer] implementation used to persist and retrieve solve data.
 */
class SolveService(
    serializerType: Serializer,
) {
    private var solves = ArrayList<Solve>()
    private var serializer: Serializer = serializerType
    private var lastId = 0

    /**
     * Generates and returns the next unique sequential identifier for a [Solve].
     *
     * @return The next available integer ID.
     */
    private fun getId(): Int = lastId++

    /**
     * Loads saved solves from persistent storage into the in-memory [solves] list
     * using the configured [serializer].
     */
    fun load() {
        val array = serializer.read(Array<Solve>::class.java)
        solves = array.toCollection(ArrayList())
    }

    // @Throws(Exception::class)

    /**
     * Persists the current in-memory [solves] list to storage using the configured [serializer].
     */
    fun store() {
        serializer.write(solves)
    }

    /**
     * Assigns a unique ID to the given [solve] and adds it to the in-memory collection.
     *
     * @param solve The [Solve] instance to record.
     */
    fun addSolve(solve: Solve) {
        solve.id = getId()
        solves.add(solve)
    }

    /**
     * Retrieves all recorded solves.
     *
     * @return A read-only [List] of [Solve] objects.
     */
    fun getSolves(): List<Solve> = solves

    /**
     * Generates a random scramble sequence for the specified [event], ensuring no two
     * consecutive moves share the same base face/axis.
     *
     * @param event The [Event] defining the scramble length and allowed moves.
     * @return A space-separated string representing the generated scramble sequence.
     */
    fun generateScramble(event: Event): String {
        val scramble = mutableListOf<String>()

        for (i in 0 until event.scrambleLength) {
            val lastBaseMove = scramble.lastOrNull()?.let { getBaseMove(it) }

            val validMoves =
                event.possibleMoves.filter { move ->
                    getBaseMove(move) != lastBaseMove
                }

            scramble.add(validMoves.random())
        }

        return scramble.joinToString(" ")
    }

    /**
     * Extracts the base move notation by stripping directional or repetition modifiers
     * (such as `'` or `2`) from a move string.
     *
     * @param move The raw move notation (e.g., `"R'"`, `"U2"`, `"F"`).
     * @return The underlying base move string (e.g., `"R"`, `"U"`, `"F"`).
     */
    private fun getBaseMove(move: String): String = move.trimEnd('\'', '2')

    /**
     * Simulates applying a [scramble] to an NxN cube derived from the [event] ID
     * and prints the resulting cube state to the console.
     *
     * If the event ID does not begin with a valid integer cube dimension (e.g., `"3x3"`),
     * the operation returns without rendering.
     *
     * @param event The [Event] specifying the cube dimension and valid moves.
     * @param scramble The space-separated scramble sequence to apply.
     */
    fun drawScramble(
        event: Event,
        scramble: String,
    ) {
        val size = event.id.substringBefore("x").toIntOrNull() ?: return
        val cube = NxNCube(size, event.possibleMoves)
        cube.applyScramble(scramble)
        cube.printToConsole()
    }

    /**
     * Removes the solve matching the given [id] from the in-memory collection.
     *
     * @param id The unique identifier of the [Solve] to delete.
     * @return `true` if a matching solve was found and removed, or `false` otherwise.
     */
    fun deleteSolve(id: Int): Boolean = solves.removeIf { it.id == id }

    /**
     * Removes all solves belonging to the user identified by [userRef].
     *
     * @param userRef The unique identifier of the [model.User] whose solves should be removed.
     * @return The number of solves removed.
     */
    fun deleteSolvesByUser(userRef: Int): Int {
        val initialSize = solves.size
        solves.removeIf { it.userRef == userRef }
        return initialSize - solves.size
    }
}
