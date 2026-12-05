package ui

import model.User
import solveService
import utils.formatCubeTime
import utils.readNextInt

/**
 * Displays all solves recorded by [currentUser], prompts for a solve selection
 * to delete, and removes the chosen solve from [solveService].
 *
 * @param currentUser The currently authenticated [User].
 */
fun runDeleteSolveMenu(currentUser: User) {
    val ownSolves =
        solveService
            .getSolves()
            .filter { it.userRef == currentUser.id }

    if (ownSolves.isEmpty()) {
        println("No solves recorded for ${currentUser.username}.")
        return
    }

    println(
        """
        > ----------------------------------
        > DELETE SOLVE (${currentUser.username})
        > ----------------------------------
        """.trimMargin(">"),
    )
    ownSolves.forEachIndexed { index, solve ->
        val formattedTime = formatCubeTime((solve.time * 1_000_000_000).toLong())
        println(
            " ${index + 1}) [${solve.eventRef}] $formattedTime | Date: ${solve.dateCompleted} | Scramble: ${solve.scramble}",
        )
    }
    print(
        """
        > ----------------------------------
        > 0) Cancel
        > ----------------------------------
        > """.trimMargin(">"),
    )

    val choice = readNextInt("==>> ")
    when {
        choice == 0 -> {
            println("Delete cancelled.")
        }

        choice in 1..ownSolves.size -> {
            val solveToDelete = ownSolves[choice - 1]
            if (solveService.deleteSolve(solveToDelete.id)) {
                println("Solve #${solveToDelete.id} (${solveToDelete.eventRef}) deleted successfully.")
            } else {
                println("Failed to delete solve.")
            }
        }

        else -> {
            println("Invalid Option")
        }
    }
}
