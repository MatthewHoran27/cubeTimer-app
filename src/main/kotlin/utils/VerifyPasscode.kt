package utils

import model.User
import ui.runDeleteAccountMenu
import ui.runDeleteSolveMenu
import ui.runUpdateCountryMenu
import ui.runUpdatePasscodeMenu
import ui.runUpdateRetirementMenu
import ui.runUpdateUsernameMenu

/**
 * Prompts the [currentUser] to verify their numeric passcode before executing a protected
 * account action identified by [input].
 *
 * Re-prompts recursively if the entered passcode does not match [User.passcode]; upon
 * successful verification, routes to the corresponding protected menu (`1` for username,
 * `2` for passcode, `3` for country, `4` for retirement status, `5` for deleting a solve,
 * `6` for deleting the account).
 *
 * @param currentUser The authenticated [User] whose passcode is being verified.
 * @param input The action code specifying which protected menu to launch after verification.
 */
fun runVerifyPasscode(
    currentUser: User,
    input: Int,
) {
    val passcode = readNextInt("Enter passcode: ")

    if (currentUser.passcode == passcode) {
        when (input) {
            1 -> runUpdateUsernameMenu(currentUser)
            2 -> runUpdatePasscodeMenu(currentUser)
            3 -> runUpdateCountryMenu(currentUser)
            4 -> runUpdateRetirementMenu(currentUser)
            5 -> runDeleteSolveMenu(currentUser)
            6 -> runDeleteAccountMenu(currentUser)
            else -> println("Invalid Option")
        }
    } else {
        println("Passcode does not match")
        runVerifyPasscode(currentUser, input)
    }
}
