package service

import model.User
import persistence.Serializer

/**
 * Service class responsible for managing [User] accounts, including registration,
 * persistence, and user lookup operations.
 *
 * @param serializerType The [Serializer] implementation used to persist and retrieve user data.
 */
class UserService(
    serializerType: Serializer,
) {
    private var users = ArrayList<User>()
    private var serializer: Serializer = serializerType
    private var lastId = 0

    /**
     * Generates and returns the next unique sequential identifier for a [User].
     *
     * @return The next available integer ID.
     */
    private fun getId(): Int = lastId++

    /**
     * Loads saved users from persistent storage into the in-memory [users] list
     * using the configured [serializer].
     */
    fun load() {
        val array = serializer.read(Array<User>::class.java)
        users = array.toCollection(ArrayList())
    }

    // @Throws(Exception::class)

    /**
     * Persists the current in-memory [users] list to storage using the configured [serializer].
     */
    fun store() {
        serializer.write(users)
    }

    /**
     * Registers a new active user if the given [username] is not already taken.
     *
     * @param username The unique username for the new account.
     * @param passcode The numeric passcode associated with the user.
     * @param country The user's country of residence.
     * @return `true` if the user was successfully created and added, or `false` if the [username] already exists.
     */
    fun addUser(
        username: String,
        passcode: Int,
        country: String,
    ): Boolean {
        if (findUserByUsername(username) != null) {
            return false
        }

        val newUser =
            User(
                id = getId(),
                username = username,
                passcode = passcode,
                country = country,
                isActive = true,
            )

        users.add(newUser)
        return true
    }

    /**
     * Retrieves all registered users.
     *
     * @return A read-only [List] of [User] objects.
     */
    fun getUsers(): List<User> = users

    /**
     * Searches for a user matching the specified unique identifier.
     *
     * @param id The unique integer identifier of the user to find.
     * @return The matching [User] if found, or `null` if no user matches [id].
     */
    fun findUserById(id: Int): User? = users.find { it.id == id }

    /**
     * Searches for a user matching the specified username.
     *
     * @param username The username of the user to find.
     * @return The matching [User] if found, or `null` if no user matches [username].
     */
    fun findUserByUsername(username: String): User? = users.find { it.username == username }

    /**
     * Removes the user matching the specified [id] from the in-memory collection.
     *
     * @param id The unique identifier of the [User] to delete.
     * @return `true` if the user was found and removed, or `false` otherwise.
     */
    fun deleteUser(id: Int): Boolean = users.removeIf { it.id == id }
}
