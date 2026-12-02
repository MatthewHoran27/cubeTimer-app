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
    preload()
    runLoginMenu()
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

