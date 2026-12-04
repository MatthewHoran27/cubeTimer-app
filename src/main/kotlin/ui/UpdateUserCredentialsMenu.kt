package ui

import model.User
import userService
import utils.readNextChar
import utils.readNextInt
import utils.readNextLine

fun runUpdateUsernameMenu(currentUser: User) {
    val username = readNextLine("Enter New Username: ")

    if (username.isBlank()) {
        println("Username cannot be empty.")
        runUpdateUsernameMenu(currentUser)
        return
    }

    if (userService.findUserByUsername(username) != null) {
        println("Username is already taken. Please choose another.")
        runUpdateUsernameMenu(currentUser)
        return
    }

    if (username == currentUser.username) {
        println("Username cannot be same as current username.")
        runUpdateUsernameMenu(currentUser)
        return
    }

    println("Updating username...")
    currentUser.username = username
    println("Username updated to ${currentUser.username}")
    runMainMenu(currentUser)
}

fun runUpdatePasscodeMenu(currentUser: User) {
    val passcode = readNextInt("Enter New Passcode: ")
    val confirmPasscode = readNextInt("Confirm New Passcode: ")

    if(passcode == confirmPasscode) {
        if (passcode == currentUser.passcode) {
            println("Passcode cannot be same as current passcode.")
            runUpdatePasscodeMenu(currentUser)
            return
        }

        println("Updating passcode...")
        currentUser.passcode = passcode
        println("Username updated")
        runMainMenu(currentUser)
        return
    }

    println("Passcode could not be confirmed.")
    runUpdatePasscodeMenu(currentUser)
}

fun runUpdateCountryMenu(currentUser: User) {
    val country = readNextLine("Enter New Country: ")

    if (country.isBlank()) {
        println("Country cannot be empty.")
        runUpdateCountryMenu(currentUser)
        return
    }

    if (country == currentUser.country) {
        println("Country cannot be same as current country.")
        runUpdateCountryMenu(currentUser)
        return
    }

    println("Updating country...")
    currentUser.country = country
    println("Country updated to ${currentUser.country}")
    runMainMenu(currentUser)
}


fun runUpdateRetirementMenu(currentUser: User) {
    val confirm = readNextChar("Confirm Retirement Status Update (y/n): ")

    when (confirm) {
        'y', 'Y' -> {
            currentUser.isActive = !currentUser.isActive
        }
        'n', 'N' -> {
            runMainMenu(currentUser)
        }
        else -> {
            println("Invalid Option")
            runUpdateRetirementMenu(currentUser)
        }
    }
}
