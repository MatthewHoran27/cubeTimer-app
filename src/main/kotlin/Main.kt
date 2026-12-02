import utils.readNextInt
import utils.readNextLine
import model.User
import persistence.JSONSerializer
import service.UserService
import service.EventService
import service.SolveService
import java.io.File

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

fun signOut() {
    println("Signing out")
    runLoginMenu()
}

fun mainMenu(currentUser: User): Int {
    print(""" 
        > ----------------------------------
        > |        CUBE TIMER APP          |
        > ----------------------------------
        > | Logged in as: ${currentUser.username}
        > ----------------------------------
        > |    1) Save                     |
        > |    2) Load                     |
        > ----------------------------------
        > |    0) Log out                  |
        > ----------------------------------
        > """.trimMargin(">"))
    return readNextInt("==>> ")
}

fun runMainMenu(currentUser: User) {
    var input: Int
    do {
        input = mainMenu(currentUser)
        when (input) {
            1 -> save()
            2 -> load()
//            3 -> instantiate()
            0 -> signOut()
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

//fun instantiate() {
//    eventService.instantiateEvents()
//    solveService.instantiateSolve()
//}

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

fun main() {
    runLoginMenu()
}