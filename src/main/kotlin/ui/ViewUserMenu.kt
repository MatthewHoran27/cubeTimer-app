package ui

import model.User
import userService
import utils.readNextInt
import utils.readNextLine

/**
 * Prompts the user to enter a numeric user ID and looks up the corresponding [User].
 *
 * Re-prompts if no matching user is found; otherwise launches [runViewUserMenu] to display
 * the located user's profile.
 *
 * @param currentUser The currently authenticated [User] session.
 */
fun runViewUserByIdPrompt(currentUser: User) {
    val userId = readNextLine("Enter user ID: ")
    val user = userService.findUserById(userId.toInt())

    if (user == null) {
        println("User not found")
        runViewUserByIdPrompt(currentUser)
        return
    }
    runViewUserMenu(user, currentUser)
}

/**
 * Prompts the user to enter a username and looks up the corresponding [User].
 *
 * Re-prompts if no matching user is found; otherwise launches [runViewUserMenu] to display
 * the located user's profile.
 *
 * @param currentUser The currently authenticated [User] session.
 */
fun runViewUserByUsernamePrompt(currentUser: User) {
    val username = readNextLine("Enter username: ")
    val user = userService.findUserByUsername(username)

    if (user == null) {
        println("User not found")
        runViewUserByUsernamePrompt(currentUser)
        return
    }
    runViewUserMenu(user, currentUser)
}

/**
 * Runs the profile view menu loop for a target [user], allowing the [currentUser] to
 * look up another user by ID or username, list all users, or return to [runMainMenu].
 *
 * @param user The [User] whose profile details are currently being displayed.
 * @param currentUser The currently authenticated [User] session.
 */
fun runViewUserMenu(
    user: User,
    currentUser: User,
) {
    var input: Int
    do {
        input = viewUserMenu(user)
        when (input) {
            1 -> runViewUserByIdPrompt(currentUser)
            2 -> runViewUserByUsernamePrompt(currentUser)
            3 -> runViewAllUsersMenu(currentUser)
            0 -> runMainMenu(currentUser)
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

/**
 * Displays the profile details for [user] along with navigation options and reads
 * the user's menu selection from the console.
 *
 * @param user The [User] whose profile information is rendered.
 * @return The integer menu option selected by the user.
 */
fun viewUserMenu(user: User): Int {
    print(
        """ 
        > ----------------------------------
        > ${user.username}'s Profile     
        > ----------------------------------
        > ID: ${user.id} | ${user.username} (${user.country}) | Active: ${user.isActive}
        > ----------------------------------
        >  1) View user by ID         
        >  2) View user by Username    
        >  3) View all users           
        > ----------------------------------
        > 0) Return to main menu      
        > ----------------------------------
        > """.trimMargin(">"),
    )
    return readNextInt("==>> ")
}

/**
 * Runs the all-users directory menu loop for the [currentUser], handling navigation to
 * individual user lookups or returning to [runMainMenu] when `0` is entered.
 *
 * @param currentUser The currently authenticated [User] session.
 */
fun runViewAllUsersMenu(currentUser: User) {
    var input: Int
    do {
        input = viewAllUsersMenu()
        when (input) {
            1 -> runViewUserByIdPrompt(currentUser)
            2 -> runViewUserByUsernamePrompt(currentUser)
            0 -> runMainMenu(currentUser)
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

/**
 * Displays a summary list of all registered users retrieved via [getUsers], prints navigation
 * options, and reads the user's menu selection.
 *
 * @param getUsers A supplier function returning the list of [User] records to display;
 * defaults to `userService::getUsers`.
 * @return The integer menu option selected by the user.
 */
fun viewAllUsersMenu(getUsers: () -> List<User> = userService::getUsers): Int {
    val allUsers = getUsers()
    println("----------------------------------")
    println("All Users")
    println("----------------------------------")
    if (allUsers.isEmpty()) {
        println("No users found")
    } else {
        allUsers.forEach { user ->
            println("ID: ${user.id} | ${user.username} (${user.country}) | Active: ${user.isActive}")
        }
    }
    print(
        """
        > ----------------------------------
        > 1) View user by ID          
        > 2) View user by Username    
        > ----------------------------------
        > 0) Return to main menu     
        > ----------------------------------
        > """.trimMargin(">"),
    )
    return readNextInt("==>> ")
}
