package ui

import load
import model.User
import save
import utils.readNextInt
import utils.runVerifyPasscode

/**
 * Displays the main application menu options for the currently authenticated [currentUser]
 * and reads their menu selection from the console.
 *
 * @param currentUser The currently logged-in [User] whose username is displayed in the menu header.
 * @return The integer menu option selected by the user.
 */
fun mainMenu(currentUser: User): Int {
    print(
        """ 
        > ----------------------------------
        > CUBE TIMER APP
        > ----------------------------------
        > Logged in as: ${currentUser.username}
        > ----------------------------------
        > 1) Open timer                      
        > ----------------------------------
        > 10) View top 50 own solves            
        > 11) View top 50 all solves            
        > 12) View solve leaderboard          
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
        > 40) Delete solve                      
        > 41) Delete account                   
        > ----------------------------------
        > 50) Solves report                    
        > 51) Users report                      
        > ----------------------------------
        > 60) Save                    
        > 61) Load                    
        > ----------------------------------
        > 0) Sign Out                 
        > ----------------------------------
        > """.trimMargin(">"),
    )
    return readNextInt("==>> ")
}

/**
 * Runs the main menu loop for the authenticated [currentUser], dispatching selections
 * to timer workflows, user lookups, passcode-protected account updates, persistence operations,
 * or sign-out until `0` is entered.
 *
 * @param currentUser The currently logged-in [User] session.
 */
fun runMainMenu(currentUser: User) {
    var input: Int
    do {
        input = mainMenu(currentUser)
        when (input) {
            1 -> runTimerMenu(currentUser)
            10 -> runViewTop50OwnSolvesMenu(currentUser)
            11 -> runViewTop50AllSolvesMenu()
            12 -> runViewSolveLeaderboardMenu()
            20 -> runViewUserByIdPrompt(currentUser)
            21 -> runViewUserByUsernamePrompt(currentUser)
            22 -> runViewAllUsersMenu(currentUser)
            30 -> runVerifyPasscode(currentUser, 1)
            31 -> runVerifyPasscode(currentUser, 2)
            32 -> runVerifyPasscode(currentUser, 3)
            33 -> runVerifyPasscode(currentUser, 4)
            40 -> runVerifyPasscode(currentUser, 5)
            41 -> runVerifyPasscode(currentUser, 6)
            50 -> runOwnSameDaySolvesReport(currentUser)
            51 -> runUsersReport()
            60 -> save()
            61 -> load()
            0 -> signOut(currentUser)
            else -> println("Invalid Option")
        }
    } while (input != 0)
}
