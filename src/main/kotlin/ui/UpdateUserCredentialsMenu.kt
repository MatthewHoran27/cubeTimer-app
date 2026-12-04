package ui

import model.User
import userService
import utils.readNextInt
import utils.readNextLine

fun runVerifyPassword(currentUser: User, input: Int) {
    val passcode = readNextInt("Enter passcode: ")

    if(currentUser.passcode == passcode) {
        when (input) {
            1 -> runUpdateUsernameMenu(currentUser)
            2 -> runUpdatePasswordMenu(currentUser)
            3 -> runUpdateCountryMenu(currentUser)
            4 -> runUpdateRetirementMenu(currentUser)
            else -> println("Invalid Option")
        }
    }

    if(currentUser.passcode != passcode) {
        println("Passcode does not match")
        runVerifyPassword(currentUser, input)
    }
}

fun runUpdateUsernameMenu(currentUser: User) {
    val username = readNextLine("Enter New Username: ")

    if (username.isBlank()) {
        println("Username cannot be empty.")
        runUpdateUsernameMenu(currentUser)
    }

    if (userService.findUserByUsername(username) != null) {
        println("Username is already taken. Please choose another.")
        runUpdateUsernameMenu(currentUser)
    }

    if (username == currentUser.username) {
        println("Username cannot be same as current username.")
        runUpdateUsernameMenu(currentUser)
    }

    println("Updating username...")
    currentUser.username = username
    println("Username updated to ${currentUser.username}")
    runMainMenu(currentUser)
}

fun runUpdatePasswordMenu(currentUser: User) {

}

fun runUpdateCountryMenu(currentUser: User) {

}

fun updateCountryMenu(currentUser: User) {

}

fun runUpdateRetirementMenu(currentUser: User) {

}

fun updateRetirementMenu(currentUser: User) {

}