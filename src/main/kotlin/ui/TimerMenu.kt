package ui

import eventService
import utils.formatCubeTime
import model.Event
import model.Solve
import model.User
import solveService
import utils.readNextInt
import utils.readNextLine
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

fun pickEventMenu(events: List<Event>): Int {
    println("""
        > ----------------------------------
        > |          PICK EVENT            |
        > ----------------------------------""".trimMargin(">"))

    if (events.isEmpty()) {
        println(" |   No events available!         |")
    } else {
        events.forEachIndexed { index, event ->
            // Pads the event ID so the right border stays aligned
            println(" |    ${index + 1}) ${event.id.padEnd(25)}|")
        }
    }

    print("""
        > ----------------------------------
        > |    0) Back                     |
        > ----------------------------------
        > """.trimMargin(">"))

    return readNextInt("==>> ")
}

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

fun solveMenu(event: Event): Int {
    print(""" 
        > ----------------------------------
        > | Event: ${event.id.padEnd(26)}|
        > ----------------------------------
        > |    1) Start solve              |
        > ----------------------------------
        > |    0) Back to Events           |
        > ----------------------------------
        > """.trimMargin(">"))
    return readNextInt("==>> ")
}

fun runSolveMenu(currentUser: User, event: Event) {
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

fun startCubeTimer(currentUser: User, event: Event) {
    val scramble = solveService.generateScramble(event)
    val formattedScramble = scramble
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

    val displayThread = thread(isDaemon = true) {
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
            dateCompleted = LocalDate.now().toString()
        )
    )
}