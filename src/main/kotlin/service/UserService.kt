package service

import model.User

class UserService {
    private val users = ArrayList<User>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    fun addUser(username: String, passcode: Int, country: String): Boolean {
        if (findUserByUsername(username) != null) {
            return false
        }

        val newUser = User(
            id = getId(),
            username = username,
            passcode = passcode,
            country = country,
            isActive = true
        )

        users.add(newUser)
        return true
    }

    fun getUsers(): List<User> {
        return users
    }

    fun findUserById(id: Int): User? {
        return users.find { it.id == id }
    }

    fun findUserByUsername(username: String): User? {
        return users.find { it.username == username }
    }
}