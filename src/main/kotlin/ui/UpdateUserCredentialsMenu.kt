package ui

import model.User
import userService
import utils.readNextChar
import utils.readNextInt
import utils.readNextLine

/**
 * Prompts the [currentUser] to enter and apply a new unique username.
 *
 * Validates that the input is non-blank, not already registered to another account,
 * and distinct from the user's existing username—re-prompting on failure—before updating
 * the profile and returning to [runMainMenu].
 *
 * @param currentUser The authenticated [User] whose username is being updated.
 */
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

/**
 * Prompts the [currentUser] to enter and confirm a new numeric passcode.
 *
 * Ensures the confirmation matches and differs from the existing passcode—re-prompting
 * on mismatch or duplicate entry—before saving the change and returning to [runMainMenu].
 *
 * @param currentUser The authenticated [User] whose passcode is being updated.
 */
fun runUpdatePasscodeMenu(currentUser: User) {
    val passcode = readNextInt("Enter New Passcode: ")
    val confirmPasscode = readNextInt("Confirm New Passcode: ")

    if (passcode == confirmPasscode) {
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

/**
 * Prompts the [currentUser] to enter and apply a new country of residence.
 *
 * Validates that the country string is non-blank and differs from the current value—re-prompting
 * on invalid input—before updating the profile and returning to [runMainMenu].
 *
 * @param currentUser The authenticated [User] whose country is being updated.
 */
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

/**
 * Prompts the [currentUser] to confirm toggling their active/retirement status (`isActive`).
 *
 * Flips [User.isActive] when confirmed with `'y'`/`'Y'`, returns to [runMainMenu] if declined
 * with `'n'`/`'N'`, or re-prompts on unrecognized input.
 *
 * @param currentUser The authenticated [User] whose retirement status is being toggled.
 */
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
