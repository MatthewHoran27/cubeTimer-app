package ui

import model.User
import solveService
import userService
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

/**
 * Prompts [currentUser] to confirm permanent deletion of their account and all
 * associated solve records, then signs out to the login menu if deleted.
 *
 * @param currentUser The currently authenticated [User].
 */
fun runDeleteAccountMenu(currentUser: User) {
    print(
        """
        > ----------------------------------
        > DELETE ACCOUNT (${currentUser.username})
        > ----------------------------------
        > Are you sure? This will permanently
        > delete your profile and all solves.
        > ----------------------------------
        > 1) Confirm Delete Account
        > 0) Cancel
        > ----------------------------------
        > """.trimMargin(">"),
    )

    when (readNextInt("==>> ")) {
        1 -> {
            val removedSolves = solveService.deleteSolvesByUser(currentUser.id)
            if (userService.deleteUser(currentUser.id)) {
                println("Account '${currentUser.username}' and $removedSolves solve(s) deleted.")
                runLoginMenu()
            } else {
                println("Failed to delete account.")
            }
        }

        0 -> {
            println("Account deletion cancelled.")
        }

        else -> {
            println("Invalid Option")
        }
    }
}
