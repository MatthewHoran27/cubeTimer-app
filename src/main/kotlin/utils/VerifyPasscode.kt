package utils

import model.User
import ui.runUpdateCountryMenu
import ui.runUpdatePasscodeMenu
import ui.runUpdateRetirementMenu
import ui.runUpdateUsernameMenu

fun runVerifyPasscode(currentUser: User, input: Int) {
    val passcode = readNextInt("Enter passcode: ")

    if(currentUser.passcode == passcode) {
        when (input) {
            1 -> runUpdateUsernameMenu(currentUser)
            2 -> runUpdatePasscodeMenu(currentUser)
            3 -> runUpdateCountryMenu(currentUser)
            4 -> runUpdateRetirementMenu(currentUser)
            //5 -> runDeleteSolveMenu(currentUser)   (WIP)
            //6 -> runDeleteAccountMenu(currentUser) (WIP)
            else -> println("Invalid Option")
        }
    }

    if(currentUser.passcode != passcode) {
        println("Passcode does not match")
        runVerifyPasscode(currentUser, input)
    }
}