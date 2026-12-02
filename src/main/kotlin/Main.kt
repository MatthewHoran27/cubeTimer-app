import utils.readNextInt
import utils.readNextLine
import model.User
import model.Solve
import persistence.JSONSerializer
import service.UserService
import service.EventService
import service.SolveService
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread
import model.Event
import java.time.LocalDate

val userService: UserService = UserService(JSONSerializer(File("users.json")))
val eventService: EventService = EventService(JSONSerializer(File("events.json")))
val solveService: SolveService = SolveService(JSONSerializer(File("solves.json")))

fun loginMenu(): Int {
    print(""" 
        > ----------------------------------
        > |        CUBE TIMER APP          |
        > ----------------------------------
        > | LOGIN MENU                     |
        > |    1) Sign in                  |
        > |    2) Sign up                  |
        > ----------------------------------
        > |    0) Exit app                 |
        > ----------------------------------
        > """.trimMargin(">"))
    return readNextInt("==>> ")
}

fun runLoginMenu() {
    var input: Int
    do {
        input = loginMenu()
        when (input) {
            1 -> signIn()
            2 -> signUp()
            0 -> println("Exiting App")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun signIn() {
    while (true) {
        val username = readNextLine("Enter Your Username: ")
        val user = userService.findUserByUsername(username)
        val passcode = readNextInt("Enter Your Passcode: ")

        if (username.isNotBlank() && user != null && user.passcode == passcode) {
            println("Sign in successful! Welcome back, ${user.username}.")
            runMainMenu(user) // User passed to next menu
            return
        } else {
            println("Invalid Username or Passcode. Try Again.")
            val retry = readNextLine("Try again? (y/n): ")
            if (retry.lowercase() != "y") return
        }
    }
}

fun signUp() {
    val username = readNextLine("Enter Your Username: ")

    if (username.isBlank()) {
        println("Username cannot be empty.")
        return
    }

    if (userService.findUserByUsername(username) != null) {
        println("Username is already taken. Please choose another.")
        return
    }

    val passcode = readNextInt("Enter Your Passcode: ")
    val passcodeConfirmation = readNextInt("Confirm Your Passcode: ")

    if (passcode != passcodeConfirmation) {
        println("Passcodes do not match. Sign up failed.")
        return
    }

    val country = readNextLine("Enter Your Country: ")

    val isAdded = userService.addUser(username, passcode, country)
    if (!isAdded) {
        println("Registration failed. User could not be added.")
        return
    }

    val newUser = userService.findUserByUsername(username)

    if (newUser != null) {
        println("Sign up successful! Welcome, $username.")
        println("Auto-signing in...")
        runMainMenu(newUser) // User passed to next menu
    } else {
        println("Error: Could not log in automatically. Please sign in manually.")
    }
}

fun signOut(currentUser: User) {
    println("Logging out ${currentUser.username}...")
}

fun mainMenu(currentUser: User): Int {
    print(""" 
        > ----------------------------------
        > |        CUBE TIMER APP          |
        > ----------------------------------
        >   Logged in as: ${currentUser.username}
        > ----------------------------------
        > |    1) Open timer               |
        > |    2) Save                     |
        > |    3) Load                     |
        > ----------------------------------
        > |    0) Sign Out                 |
        > ----------------------------------
        > """.trimMargin(">"))
    return readNextInt("==>> ")
}

fun runMainMenu(currentUser: User) {
    var input: Int
    do {
        input = mainMenu(currentUser)
        when (input) {
            1 -> runTimerMenu(currentUser)
            2 -> save()
            3 -> load()
            0 -> signOut(currentUser)
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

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

fun formatCubeTime(nanos: Long): String {
    val totalMillis = nanos / 1_000_000
    val minutes = totalMillis / 60_000
    val seconds = (totalMillis % 60_000) / 1_000
    val millis = totalMillis % 1_000

    return if (minutes > 0) {
        String.format("%d:%02d.%03d", minutes, seconds, millis)
    } else {
        String.format("%02d.%03d", seconds, millis)
    }
}

fun save() {
    try {
        eventService.store()
        solveService.store()
        userService.store()
    } catch (e: Exception) {
        System.err.println("Error writing to file: $e")
    }
}

fun load() {
    try {
        eventService.load()
        solveService.load()
        userService.load()
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
    }
}

fun preload() {
    try {
        eventService.load()
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
    }
}

fun main() {
    preload()
    runLoginMenu()
}