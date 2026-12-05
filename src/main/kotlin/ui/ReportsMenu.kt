package ui

import model.User
import solveService
import userService
import utils.formatCubeTime
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Generates and prints a daily summary report of [currentUser]'s solves grouped by
 * completion date, showing solve count, daily best, daily average, and individual solves.
 *
 * @param currentUser The currently authenticated [User].
 */
fun runOwnSameDaySolvesReport(currentUser: User) {
    val ownSolves =
        solveService
            .getSolves()
            .filter { it.userRef == currentUser.id }

    if (ownSolves.isEmpty()) {
        println("No solves recorded for ${currentUser.username}.")
        return
    }

    val solvesByDay =
        ownSolves
            .groupBy { it.dateCompleted.take(10) }
            .toSortedMap(compareByDescending { it })

    println(
        """
        > ----------------------------------
        > OWN SAME-DAY SOLVES REPORT (${currentUser.username})
        > ----------------------------------
        """.trimMargin(">"),
    )

    solvesByDay.forEach { (day, daySolves) ->
        val bestTime = daySolves.minOf { it.time }
        val avgTime = daySolves.map { it.time }.average()
        val formattedBest = formatCubeTime((bestTime * 1_000_000_000).toLong())
        val formattedAvg = formatCubeTime((avgTime * 1_000_000_000).toLong())

        println(" Date: $day | Solves: ${daySolves.size} | Best: $formattedBest | Avg: $formattedAvg")
        daySolves.forEachIndexed { index, solve ->
            val formattedTime = formatCubeTime((solve.time * 1_000_000_000).toLong())
            println("   ${index + 1}) [${solve.eventRef}] $formattedTime | Scramble: ${solve.scramble}")
        }
        println(" ----------------------------------")
    }
}

/**
 * Generates and prints a report of all users' solves grouped by completion date, user,
 * and event—highlighting daily solve volume, best time, and average time per event—as
 * well as listing registered users with no recorded solves.
 */
fun runUsersReport() {
    val allSolves = solveService.getSolves()
    val allUsers = userService.getUsers()

    if (allSolves.isEmpty() && allUsers.isEmpty()) {
        println("No users or solves recorded.")
        return
    }

    println(
        """
        > ----------------------------------
        > USERS REPORT
        > ----------------------------------
        """.trimMargin(">"),
    )

    if (allSolves.isNotEmpty()) {
        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val solvesByDay =
            allSolves
                .groupBy { it.dateCompleted.take(10) }
                .toSortedMap(
                    compareByDescending { dateStr ->
                        runCatching { LocalDate.parse(dateStr, dateFormatter) }.getOrNull()
                    },
                )

        solvesByDay.forEach { (day, daySolves) ->
            println(" Date: $day (Total Solves: ${daySolves.size})")
            val solvesByUser = daySolves.groupBy { it.userRef }

            solvesByUser.forEach { (userRef, userDaySolves) ->
                val user = userService.findUserById(userRef)
                val username = user?.username ?: "Unknown User"
                val country = user?.country ?: "N/A"
                val solvesByEvent = userDaySolves.groupBy { it.eventRef }

                println("   - $username ($country) | Total Solves: ${userDaySolves.size}")
                solvesByEvent.forEach { (eventRef, eventSolves) ->
                    val bestTime = eventSolves.minOf { it.time }
                    val avgTime = eventSolves.map { it.time }.average()
                    val formattedBest = formatCubeTime((bestTime * 1_000_000_000).toLong())
                    val formattedAvg = formatCubeTime((avgTime * 1_000_000_000).toLong())

                    println(
                        "       [$eventRef] Solves: ${eventSolves.size} | Best: $formattedBest | Avg: $formattedAvg",
                    )
                }
            }
            println(" ----------------------------------")
        }
    }

    val userIdsWithSolves = allSolves.map { it.userRef }.toSet()
    val usersWithNoSolves = allUsers.filter { it.id !in userIdsWithSolves }

    if (usersWithNoSolves.isNotEmpty()) {
        println(" Users With No Solves (${usersWithNoSolves.size}):")
        usersWithNoSolves.forEach { user ->
            println("   - ${user.username} (${user.country}) | Solves: 0")
        }
        println(" ----------------------------------")
    }
}
