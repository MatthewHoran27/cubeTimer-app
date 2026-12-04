package ui

import load
import model.User
import save
import utils.readNextInt
import utils.runVerifyPasscode

fun mainMenu(currentUser: User): Int {
    print(""" 
        > ----------------------------------
        > CUBE TIMER APP
        > ----------------------------------
        > Logged in as: ${currentUser.username}
        > ----------------------------------
        > 1) Open timer                      
        > ----------------------------------
        > 10) View top 50 own solves            (WIP)
        > 11) View top 50 all solves            (WIP)
        > 12) View solve leaderboard            (WIP)
        > ----------------------------------
        > 20) View user by ID         
        > 21) View user by username   
        > 22) View all users                   
        > ----------------------------------
        > 30) Update username                   
        > 31) Update passcode                  
        > 32) Update country                 
        > 33) Update retirement            
        > ----------------------------------
        > 40) Delete solve                      (WIP)
        > 41) Delete account                    (WIP)
        > ----------------------------------
        > 50) Solves report                     (WIP)
        > 51) Users report                      (WIP)
        > ----------------------------------
        > 60) Save                    
        > 61) Load                    
        > ----------------------------------
        > 0) Sign Out                 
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
            20 -> runViewUserByIdPrompt(currentUser)
            21 -> runViewUserByUsernamePrompt(currentUser)
            22 -> runViewAllUsersMenu(currentUser)
            30 -> runVerifyPasscode(currentUser, 1)
            31 -> runVerifyPasscode(currentUser, 2)
            32 -> runVerifyPasscode(currentUser, 3)
            33 -> runVerifyPasscode(currentUser, 4)
            //40 -> runVerifyPasscode(currentUser, 5)
            //41 -> runVerifyPasscode(currentUser, 6)
            60 -> save()
            61 -> load()
            0 -> signOut(currentUser)
            else -> println("Invalid Option")
        }
    } while (input != 0)
}
