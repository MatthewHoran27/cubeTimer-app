package ui

import model.User
import save
import userService
import utils.readNextInt
import utils.readNextLine

/**
 * Displays the application's login menu options to the console and reads the user's selection.
 *
 * @return The integer menu option chosen by the user.
 */
fun loginMenu(): Int {
    print(
        """ 
        > ----------------------------------
        > CUBE TIMER APP 
        > ----------------------------------
        > LOGIN MENU         
        > 1) Sign in            
        > 2) Sign up             
        > ----------------------------------
        > 0) Exit app           
        > ----------------------------------
        > """.trimMargin(">"),
    )
    return readNextInt("==>> ")
}

/**
 * Runs the main login menu loop, routing user selections to sign-in, sign-up,
 * or application exit until `0` is entered.
 */
fun runLoginMenu() {
    var input: Int
    do {
        input = loginMenu()
        when (input) {
            1 -> signIn()
            2 -> signUp()
            0 -> exitApp()
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

/**
 * Persists all application data via [save] and displays a shutdown message before exiting the application.
 */
fun exitApp() {
    save()
    println("Exiting App")
}

/**
 * Prompts the user for credentials and authenticates them against registered accounts.
 *
 * On successful authentication, transitions to [runMainMenu] with the authenticated [User].
 * If authentication fails, offers the option to retry or return to the login menu.
 */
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

/**
 * Guides a new user through account registration by validating username uniqueness,
 * confirming passcode entry, and collecting country information.
 *
 * Upon successful registration, automatically signs the new [User] in and launches [runMainMenu].
 */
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

/**
 * Logs out the [currentUser] and returns control to [runLoginMenu].
 *
 * @param currentUser The currently authenticated [User] session being terminated.
 */
fun signOut(currentUser: User) {
    println("Logging out ${currentUser.username}...")
    runLoginMenu()
}
