package service

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.JSONSerializer
import java.io.File

class UserServiceTest {
    private lateinit var emptyUserService: UserService
    private lateinit var populatedUserService: UserService

    private val emptyTestFile = File("empty-users-test.json")
    private val populatedTestFile = File("populated-users-test.json")

    @BeforeEach
    fun setUp() {
        emptyUserService = UserService(JSONSerializer(emptyTestFile))
        populatedUserService = UserService(JSONSerializer(populatedTestFile))

        populatedUserService.addUser("Matthew", 1234, "Ireland")
        populatedUserService.addUser("John", 1234, "Spain")
        populatedUserService.addUser("Timmy", 1234, "Japan")
    }

    @AfterEach
    fun tearDown() {
        if (emptyTestFile.exists()) emptyTestFile.delete()
        if (populatedTestFile.exists()) populatedTestFile.delete()
    }

    @Nested
    inner class AddUsers {
        @Test
        fun `addUser to an empty service returns true and increases size`() {
            assertEquals(0, emptyUserService.getUsers().size)

            val added = emptyUserService.addUser("Matthew", 1234, "Ireland")

            assertTrue(added)
            assertEquals(1, emptyUserService.getUsers().size)
        }

        @Test
        fun `addUser to a populated service returns true and increases size`() {
            assertEquals(3, populatedUserService.getUsers().size)

            val added = populatedUserService.addUser("Sarah", 5678, "France")

            assertTrue(added)
            assertEquals(4, populatedUserService.getUsers().size)
        }

        @Test
        fun `addUser stores exact fields and sets isActive to true by default`() {
            emptyUserService.addUser("Matthew", 1234, "Ireland")

            val retrieved = emptyUserService.getUsers().first()
            assertEquals(0, retrieved.id)
            assertEquals("Matthew", retrieved.username)
            assertEquals(1234, retrieved.passcode)
            assertEquals("Ireland", retrieved.country)
            assertTrue(retrieved.isActive)
        }

        @Test
        fun `addUser assigns sequential unique ids`() {
            assertEquals(0, populatedUserService.findUserByUsername("Matthew")?.id)
            assertEquals(1, populatedUserService.findUserByUsername("John")?.id)
            assertEquals(2, populatedUserService.findUserByUsername("Timmy")?.id)
        }

        @Test
        fun `addUser with duplicate username returns false and does not add user`() {
            val sizeBefore = populatedUserService.getUsers().size

            val added = populatedUserService.addUser("Matthew", 9999, "Germany")

            assertFalse(added)
            assertEquals(sizeBefore, populatedUserService.getUsers().size)
            // Ensure original user data was not overwritten
            assertEquals(1234, populatedUserService.findUserByUsername("Matthew")?.passcode)
            assertEquals("Ireland", populatedUserService.findUserByUsername("Matthew")?.country)
        }
    }

    @Nested
    inner class GetUsers {
        @Test
        fun `getUsers returns an empty list when service is empty`() {
            assertTrue(emptyUserService.getUsers().isEmpty())
        }

        @Test
        fun `getUsers returns all stored users when service is populated`() {
            val users = populatedUserService.getUsers()

            assertEquals(3, users.size)
            assertEquals(listOf("Matthew", "John", "Timmy"), users.map { it.username })
        }
    }

    @Nested
    inner class FindUsers {
        @Test
        fun `findUserById returns matching user when id exists`() {
            val found = populatedUserService.findUserById(1)

            assertNotNull(found)
            assertEquals(1, found?.id)
            assertEquals("John", found?.username)
            assertEquals(1234, found?.passcode)
            assertEquals("Spain", found?.country)
            assertTrue(found?.isActive == true)
        }

        @Test
        fun `findUserById returns null when id does not exist in populated service`() {
            assertNull(populatedUserService.findUserById(99))
        }

        @Test
        fun `findUserById returns null when service is empty`() {
            assertNull(emptyUserService.findUserById(0))
        }

        @Test
        fun `findUserByUsername returns matching user when username exists`() {
            val found = populatedUserService.findUserByUsername("Timmy")

            assertNotNull(found)
            assertEquals(2, found?.id)
            assertEquals("Timmy", found?.username)
            assertEquals("Japan", found?.country)
        }

        @Test
        fun `findUserByUsername returns null when username does not exist in populated service`() {
            assertNull(populatedUserService.findUserByUsername("UnknownUser"))
        }

        @Test
        fun `findUserByUsername returns null when service is empty`() {
            assertNull(emptyUserService.findUserByUsername("Matthew"))
        }

        @Test
        fun `findUserByUsername is case sensitive`() {
            assertNull(populatedUserService.findUserByUsername("matthew"))
        }
    }

    @Nested
    inner class PersistenceTests {
        @Test
        fun `saving and loading an empty collection in JSON doesn't crash app`() {
            val storingUsers = UserService(JSONSerializer(emptyTestFile))
            storingUsers.store()

            val loadedUsers = UserService(JSONSerializer(emptyTestFile))
            loadedUsers.load()

            assertEquals(0, storingUsers.getUsers().size)
            assertEquals(0, loadedUsers.getUsers().size)
        }

        @Test
        fun `saving users to JSON and loading them preserves all data`() {
            val storingUsers = UserService(JSONSerializer(populatedTestFile))
            storingUsers.addUser("Matthew", 1234, "Ireland")
            storingUsers.addUser("John", 1234, "Spain")
            storingUsers.addUser("Timmy", 1234, "Japan")
            storingUsers.store()

            val loadedUsers = UserService(JSONSerializer(populatedTestFile))
            loadedUsers.load()

            assertEquals(3, loadedUsers.getUsers().size)
            assertEquals(storingUsers.findUserById(0), loadedUsers.findUserById(0))
            assertEquals(storingUsers.findUserById(1), loadedUsers.findUserById(1))
            assertEquals(storingUsers.findUserById(2), loadedUsers.findUserById(2))
        }
    }

    @Nested
    inner class DeleteUsers {
        @Test
        fun `deleteUser returns false when service is empty`() {
            assertFalse(emptyUserService.deleteUser(0))
        }

        @Test
        fun `deleteUser returns false when id does not exist in populated service`() {
            assertFalse(populatedUserService.deleteUser(99))
            assertEquals(3, populatedUserService.getUsers().size)
        }

        @Test
        fun `deleteUser removes matching user and returns true`() {
            assertTrue(populatedUserService.deleteUser(1))
            assertEquals(2, populatedUserService.getUsers().size)
            assertNull(populatedUserService.findUserById(1))
            assertNotNull(populatedUserService.findUserById(0))
            assertNotNull(populatedUserService.findUserById(2))
        }
    }
}
