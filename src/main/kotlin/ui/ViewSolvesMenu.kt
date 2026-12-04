package ui

import eventService
import model.Event
import model.Solve
import model.User
import solveService
import userService
import utils.formatCubeTime
import utils.readNextInt

/**
 * Displays a numbered menu of all available events from [eventService] and reads
 * the user's selection.
 *
 * @return The selected [Event], or `null` if no events exist or the user chooses `0) Exit`.
 */
fun selectEventMenu(): Event? {
    val events = eventService.getEvents()

    if (events.isEmpty()) {
        println("No events available.")
        return null
    }

    while (true) {
        println(
            """
            > ----------------------------------
            > SELECT EVENT
            > ----------------------------------
            """.trimMargin(">"),
        )
        events.forEachIndexed { index, event ->
            println(" ${index + 1}) ${event.id}")
        }
        print(
            """
            > ----------------------------------
            > 0) Exit
            > ----------------------------------
            > """.trimMargin(">"),
        )

        val choice = readNextInt("==>> ")
        when {
            choice == 0 -> {
                println("Returning to Main Menu...")
                return null
            }

            choice in 1..events.size -> {
                return events[choice - 1]
            }

            else -> {
                println("Invalid Option")
            }
        }
    }
}

/**
 * Displays a standardized sort submenu with the given [title] and reads the user's
 * sorting selection.
 *
 * @param title The heading displayed at the top of the sort submenu.
 * @return The integer menu option selected by the user (`1`–`4` for sort orders, `0` to exit).
 */
fun solveSortMenu(title: String): Int {
    print(
        """
        > ----------------------------------
        > $title
        > ----------------------------------
        > 1) Sort solves by Fastest
        > 2) Sort solves by Slowest
        > 3) Sort solves by Newest
        > 4) Sort solves by Oldest
        > ----------------------------------
        > 0) Exit
        > ----------------------------------
        > """.trimMargin(">"),
    )
    return readNextInt("==>> ")
}

/**
 * Sorts and caps the given [solves] list to at most 50 entries based on [sortOption].
 *
 * @param solves The collection of [Solve] records to sort.
 * @param sortOption The selected sort mode (`1` = Fastest, `2` = Slowest, `3` = Newest, `4` = Oldest).
 * @return The sorted and capped [List] of [Solve] objects, or `null` if [sortOption] is `0` or invalid.
 */
private fun sortSolves(
    solves: List<Solve>,
    sortOption: Int,
): List<Solve>? =
    when (sortOption) {
        1 -> {
            solves.sortedBy { it.time }.take(50)
        }

        2 -> {
            solves.sortedByDescending { it.time }.take(50)
        }

        3 -> {
            solves
                .sortedWith(compareByDescending<Solve> { it.dateCompleted }.thenByDescending { it.id })
                .take(50)
        }

        4 -> {
            solves
                .sortedWith(compareBy<Solve> { it.dateCompleted }.thenBy { it.id })
                .take(50)
        }

        0 -> {
            println("Returning to Main Menu...")
            null
        }

        else -> {
            println("Invalid Option")
            null
        }
    }

/**
 * Prompts the user to select an event via [selectEventMenu], verifies that solves exist
 * for [currentUser] in that event, and runs an interactive submenu to view up to 50
 * of those solves sorted by time or completion date.
 *
 * @param currentUser The currently authenticated [User].
 */
fun runViewTop50OwnSolvesMenu(currentUser: User) {
    val selectedEvent = selectEventMenu() ?: return
    val eventRef = selectedEvent.id

    val userEventSolves =
        solveService
            .getSolves()
            .filter { it.userRef == currentUser.id && it.eventRef.equals(eventRef, ignoreCase = true) }

    if (userEventSolves.isEmpty()) {
        println("No solves recorded for ${currentUser.username} in $eventRef.")
        return
    }

    var input: Int
    do {
        input = solveSortMenu("VIEW 50 OWN SOLVES ($eventRef)")
        val sortedSolves = sortSolves(userEventSolves, input)

        if (sortedSolves != null) {
            println(
                """
                > ----------------------------------
                > OWN SOLVES ($eventRef - Showing ${sortedSolves.size})
                > ----------------------------------
                """.trimMargin(">"),
            )
            sortedSolves.forEachIndexed { index, solve ->
                val formattedTime = formatCubeTime((solve.time * 1_000_000_000).toLong())
                println(" ${index + 1}) $formattedTime | Date: ${solve.dateCompleted} | Scramble: ${solve.scramble}")
            }
            println(" ----------------------------------")
        }
    } while (input != 0)
}

/**
 * Prompts the user to select an event via [selectEventMenu] and runs an interactive
 * submenu to display up to 50 recorded solves across all users for that event,
 * sorted by time or completion date.
 */
fun runViewTop50AllSolvesMenu() {
    val selectedEvent = selectEventMenu() ?: return
    val eventRef = selectedEvent.id

    val eventSolves =
        solveService
            .getSolves()
            .filter { it.eventRef.equals(eventRef, ignoreCase = true) }

    if (eventSolves.isEmpty()) {
        println("No solves recorded for $eventRef.")
        return
    }

    var input: Int
    do {
        input = solveSortMenu("VIEW 50 ALL SOLVES ($eventRef)")
        val sortedSolves = sortSolves(eventSolves, input)

        if (sortedSolves != null) {
            println(
                """
                > ----------------------------------
                > ALL SOLVES ($eventRef - Showing ${sortedSolves.size})
                > ----------------------------------
                """.trimMargin(">"),
            )
            sortedSolves.forEachIndexed { index, solve ->
                val user = userService.findUserById(solve.userRef)
                val username = user?.username ?: "Unknown User"
                val country = user?.country ?: "N/A"
                val formattedTime = formatCubeTime((solve.time * 1_000_000_000).toLong())
                println(
                    " ${index + 1}) $formattedTime | $username ($country) | Date: ${solve.dateCompleted} | Scramble: ${solve.scramble}",
                )
            }
            println(" ----------------------------------")
        }
    } while (input != 0)
}

/**
 * Prompts the user to select an event via [selectEventMenu], selects each user's single
 * fastest (personal best) solve for that event (capped at the top 50), and runs an
 * interactive submenu to sort and display the leaderboard entries.
 */
fun runViewSolveLeaderboardMenu() {
    val selectedEvent = selectEventMenu() ?: return
    val eventRef = selectedEvent.id

    val personalBests =
        solveService
            .getSolves()
            .filter { it.eventRef.equals(eventRef, ignoreCase = true) }
            .groupBy { it.userRef }
            .mapNotNull { (_, userSolves) -> userSolves.minByOrNull { it.time } }
            .sortedBy { it.time }
            .take(50)

    if (personalBests.isEmpty()) {
        println("No solves recorded for $eventRef leaderboard.")
        return
    }

    var input: Int
    do {
        input = solveSortMenu("VIEW 50 SOLVES LEADERBOARD ($eventRef)")
        val sortedLeaderboard = sortSolves(personalBests, input)

        if (sortedLeaderboard != null) {
            println(
                """
                > ----------------------------------
                > $eventRef LEADERBOARD (Showing ${sortedLeaderboard.size})
                > ----------------------------------
                """.trimMargin(">"),
            )
            sortedLeaderboard.forEachIndexed { index, bestSolve ->
                val user = userService.findUserById(bestSolve.userRef)
                val username = user?.username ?: "Unknown User"
                val country = user?.country ?: "N/A"
                val formattedTime = formatCubeTime((bestSolve.time * 1_000_000_000).toLong())
                println(" ${index + 1}) $username ($country) | PB: $formattedTime | Date: ${bestSolve.dateCompleted}")
            }
            println(" ----------------------------------")
        }
    } while (input != 0)
}
