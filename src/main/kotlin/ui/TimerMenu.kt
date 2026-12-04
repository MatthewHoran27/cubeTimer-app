package ui

import eventService
import model.Event
import model.Solve
import model.User
import solveService
import utils.formatCubeTime
import utils.readNextInt
import utils.readNextLine
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

/**
 * Displays a numbered list of available puzzle [events] and reads the user's selection.
 *
 * @param events The list of [Event] options to display in the menu.
 * @return The integer menu option entered by the user (`1..events.size` for an event, or `0` to go back).
 */
fun pickEventMenu(events: List<Event>): Int {
    println(
        """
        > ----------------------------------
        > PICK EVENT            
        > ----------------------------------""".trimMargin(">"),
    )

    if (events.isEmpty()) {
        println(" |   No events available!         |")
    } else {
        events.forEachIndexed { index, event ->
            println(" |    ${index + 1}) ${event.id.padEnd(25)}|")
        }
    }

    print(
        """
        > ----------------------------------
        > 0) Back 
        > ----------------------------------
        > """.trimMargin(">"),
    )

    return readNextInt("==>> ")
}

/**
 * Runs the event selection menu loop for the [currentUser], launching [runSolveMenu]
 * when a valid event is chosen until `0` is entered.
 *
 * @param currentUser The currently authenticated [User].
 */
fun runTimerMenu(currentUser: User) {
    var input: Int
    do {
        val events = eventService.getEvents()
        input = pickEventMenu(events)

        if (input in 1..events.size) {
            val selectedEvent = events[input - 1]
            runSolveMenu(currentUser, selectedEvent)
        } else if (input != 0) {
            println("Invalid Option")
        }
    } while (input != 0)
}

/**
 * Displays the solve action menu for the selected [event] and reads the user's choice.
 *
 * @param event The currently selected [Event].
 * @return The integer menu option selected by the user.
 */
fun solveMenu(event: Event): Int {
    print(
        """ 
        > ----------------------------------
        > Event:
        > ----------------------------------
        > 1) Start solve           
        > ----------------------------------
        > 0) Back to Events      
        > ----------------------------------
        > """.trimMargin(">"),
    )
    return readNextInt("==>> ")
}

/**
 * Runs the solve menu loop for a specific [event], allowing the [currentUser] to start
 * timed solves or return to event selection when `0` is entered.
 *
 * @param currentUser The currently authenticated [User].
 * @param event The [Event] for which solves are being performed.
 */
fun runSolveMenu(
    currentUser: User,
    event: Event,
) {
    var input: Int
    do {
        input = solveMenu(event)
        when (input) {
            1 -> startCubeTimer(currentUser, event)
            0 -> println("Returning to Event selection...")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

/**
 * Executes an interactive cube timing session for the [currentUser] and selected [event].
 *
 * Generates and displays a formatted scramble along with its visual preview, waits for the user
 * to start and stop the timer via `[ENTER]` while updating elapsed time on a background daemon
 * thread, and records the completed [Solve] in [solveService].
 *
 * @param currentUser The [User] performing the solve.
 * @param event The [Event] being solved.
 */
fun startCubeTimer(
    currentUser: User,
    event: Event,
) {
    val scramble = solveService.generateScramble(event)
    val formattedScramble =
        scramble
            .split(" ")
            .chunked(21)
            .joinToString("\n") { it.joinToString(" ") }

    println("\n--- ${event.id} SOLVE (${currentUser.username}) ---")
    println("Scramble:\n$formattedScramble\n")
    solveService.drawScramble(event, scramble)
    readNextLine("Press [ENTER] to START solve...")

    val isRunning = AtomicBoolean(true)
    val startTime = System.nanoTime()

    println("Press [ENTER] to STOP solve... ")

    val displayThread =
        thread(isDaemon = true) {
            while (isRunning.get()) {
                val elapsedNanos = System.nanoTime() - startTime
                print("\rTime: ${formatCubeTime(elapsedNanos)}   ")
                System.out.flush()
                Thread.sleep(10)
            }
        }

    readlnOrNull()
    val endTime = System.nanoTime()
    isRunning.set(false)
    displayThread.join(100)

    val finalNanos = endTime - startTime
    val finalSeconds = finalNanos / 1_000_000_000.0
    println("\r ${event.id} solve complete: ${formatCubeTime(finalNanos)}          ")

    solveService.addSolve(
        Solve(
            id = 0,
            time = finalSeconds,
            eventRef = event.id,
            userRef = currentUser.id,
            scramble = scramble,
            dateCompleted = LocalDate.now().toString(),
        ),
    )
}
