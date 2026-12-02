import persistence.JSONSerializer
import service.UserService
import service.EventService
import service.SolveService
import java.io.File
import ui.runLoginMenu

val userService: UserService = UserService(JSONSerializer(File("users.json")))
val eventService: EventService = EventService(JSONSerializer(File("events.json")))
val solveService: SolveService = SolveService(JSONSerializer(File("solves.json")))

fun main() {
    load()
    runLoginMenu()
}

fun save() {
    try {
        eventService.load()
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


