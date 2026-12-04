import persistence.JSONSerializer
import service.EventService
import service.SolveService
import service.UserService
import ui.runLoginMenu
import java.io.File

/** Global [UserService] instance backed by `users.json`. */
val userService: UserService = UserService(JSONSerializer(File("users.json")))

/** Global [EventService] instance backed by `events.json`. */
val eventService: EventService = EventService(JSONSerializer(File("events.json")))

/** Global [SolveService] instance backed by `solves.json`. */
val solveService: SolveService = SolveService(JSONSerializer(File("solves.json")))

/**
 * Application entry point. Loads persisted data from disk and launches the login menu.
 */
fun main() {
    load()
    runLoginMenu()
}

/**
 * Refreshes event definitions and persists all in-memory solve and user data to their
 * respective JSON files, logging any I/O or serialization errors to standard error.
 */
fun save() {
    try {
        eventService.load()
        solveService.store()
        userService.store()
    } catch (e: Exception) {
        System.err.println("Error writing to file: $e")
    }
}

/**
 * Loads event definitions, solve history, and user accounts from their respective JSON files
 * into memory, logging any I/O or deserialization errors to standard error.
 */
fun load() {
    try {
        eventService.load()
        solveService.load()
        userService.load()
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
    }
}
