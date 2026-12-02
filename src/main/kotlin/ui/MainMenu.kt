package ui

import load
import model.User
import save
import utils.readNextInt

fun mainMenu(currentUser: User): Int {
    print(""" 
        > ----------------------------------
        > |        CUBE TIMER APP          |
        > ----------------------------------
        >   Logged in as: ${currentUser.username}
        > ----------------------------------
        > |    1) Open timer               |
        > |    2) Save                     |
        > |    3) Load                     |
        > ----------------------------------
        > |    0) Sign Out                 |
        > ----------------------------------
        > """.trimMargin(">"))
    return readNextInt("==>> ")
}

fun runMainMenu(currentUser: User) {
    var input: Int
    do {
        input = mainMenu(currentUser)
        when (input) {
            1 -> runTimerMenu(currentUser)
            2 -> save()
            3 -> load()
            0 -> signOut(currentUser)
            else -> println("Invalid Option")
        }
    } while (input != 0)
}
