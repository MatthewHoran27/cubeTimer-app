package ui

import model.User
import utils.readNextLine
import userService
import utils.readNextInt

fun runViewUserByIdPrompt(currentUser: User) {
    val userId = readNextLine("Enter user ID: ")
    val user = userService.findUserById(userId.toInt())

    if(user == null) {
        println("User not found")
        runViewUserByIdPrompt(currentUser)
        return
    }
    runViewUserMenu(user, currentUser)
}

fun runViewUserByUsernamePrompt(currentUser: User) {
    val username = readNextLine("Enter username: ")
    val user = userService.findUserByUsername(username)

    if(user == null) {
        println("User not found")
        runViewUserByUsernamePrompt(currentUser)
        return
    }
    runViewUserMenu(user, currentUser)
}

fun runViewUserMenu(user: User, currentUser: User) {
    var input: Int
    do {
        input = viewUserMenu(user)
        when (input) {
            1 -> runViewUserByIdPrompt(currentUser)
            2 -> runViewUserByUsernamePrompt(currentUser)
//            3 -> runViewAllUsersPrompt(currentUser)
            0 -> runMainMenu(currentUser)
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun viewUserMenu(user: User): Int {
    print(""" 
        > ----------------------------------
        > | ${user.username}'s Profile     |
        > ----------------------------------
        > | ID: ${user.id}                 |
        > | Username: ${user.username}     |
        > | Country: ${user.country}       |
        > | Activity: ${user.isActive}
        > ----------------------------------
        > |    1) View user by ID          |
        > |    2) View user by Username    |
        > |    3) View all users           |
        > ----------------------------------
        > |    0) Return to main menu      |
        > ----------------------------------
        > """.trimMargin(">"))
    return readNextInt("==>> ")
}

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

fun viewAllUsersMenu(getUsers: () -> List<User> = userService::getUsers): Int {
    val allUsers = getUsers()
    println("----------------------------------")
    println("| All Users                      |")
    println("----------------------------------")
    if (allUsers.isEmpty()) {
        println("| No users found                 |")
    } else {
        allUsers.forEach { user ->
            println("| ID: ${user.id} | ${user.username} (${user.country}) | Active: ${user.isActive}")
        }
    }
    print("""
        > ----------------------------------
        > |    1) View user by ID          |
        > |    2) View user by Username    |
        > ----------------------------------
        > |    0) Return to main menu      |
        > ----------------------------------
        > """.trimMargin(">"))
    return readNextInt("==>> ")
}
