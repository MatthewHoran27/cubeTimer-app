package persistence

import model.Event
import model.Solve
import model.User
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.io.File

class JSONSerializerTest {
    private lateinit var testFile: File
    private lateinit var serializer: Serializer

    @BeforeEach
    fun setUp() {
        testFile = File("json-serializer-test.json")
        serializer = JSONSerializer(testFile)
    }

    @AfterEach
    fun tearDown() {
        if (testFile.exists()) {
            testFile.delete()
        }
    }

    @Nested
    inner class WriteTests {
        @Test
        fun `write creates the target file and writes non-empty pretty-printed JSON`() {
            val user = User(0, "Matthew", 1234, "Ireland", true)

            serializer.write(user)

            assertTrue(testFile.exists())
            val rawContent = testFile.readText()
            assertTrue(rawContent.contains("\"username\" : \"Matthew\"") || rawContent.contains("\"username\": \"Matthew\""))
            assertTrue(rawContent.contains("\n"), "Expected pretty-printed multiline JSON")
        }

        @Test
        fun `write overwrites existing file content cleanly`() {
            serializer.write(listOf("First", "Second", "Third"))
            serializer.write(listOf("OnlyOne"))

            val loaded = serializer.read(Array<String>::class.java).toList()
            assertEquals(listOf("OnlyOne"), loaded)
        }

        @Test
        fun `write handles null object without throwing exception`() {
            assertDoesNotThrow {
                serializer.write(null)
            }
            assertTrue(testFile.exists())
            assertEquals("null", testFile.readText().trim())
        }
    }

    @Nested
    inner class ReadAndRoundTripTests {
        @Test
        fun `write and read preserves single User object`() {
            val user = User(0, "Matthew", 1234, "Ireland", true)

            serializer.write(user)
            val loadedUser = serializer.read(User::class.java)

            assertEquals(user, loadedUser)
        }

        @Test
        fun `write and read preserves array of User objects`() {
            val users =
                listOf(
                    User(0, "Matthew", 1234, "Ireland", true),
                    User(1, "John", 1234, "Spain", true),
                    User(2, "Timmy", 1234, "Japan", false),
                )

            serializer.write(users)
            val loadedUsers = serializer.read(Array<User>::class.java).toList()

            assertEquals(3, loadedUsers.size)
            assertEquals(users, loadedUsers)
        }

        @Test
        fun `write and read preserves array of Event objects including nested move lists`() {
            val events =
                listOf(
                    Event("2x2", listOf("R", "R'", "R2", "U", "U'", "U2", "F", "F'", "F2"), 9),
                    Event("3x3", listOf("R", "R'", "R2", "L", "L'", "L2"), 21),
                )

            serializer.write(events)
            val loadedEvents = serializer.read(Array<Event>::class.java).toList()

            assertEquals(2, loadedEvents.size)
            assertEquals(events, loadedEvents)
        }

        @Test
        fun `write and read preserves array of Solve objects with floating point precision`() {
            val solves =
                listOf(
                    Solve(0, 1.322570649, "3x3", 0, "B' L D2 U D2 U'", "2026-12-02"),
                    Solve(1, 11.483920115, "3x3", 0, "F2 R' U2 L' B2 D2", "2026-12-02"),
                )

            serializer.write(solves)
            val loadedSolves = serializer.read(Array<Solve>::class.java).toList()

            assertEquals(2, loadedSolves.size)
            assertEquals(solves, loadedSolves)
        }

        @Test
        fun `write and read preserves an empty collection`() {
            serializer.write(emptyList<User>())
            val loaded = serializer.read(Array<User>::class.java)

            assertEquals(0, loaded.size)
        }
    }

    @Nested
    inner class ErrorHandlingTests {
        @Test
        fun `read throws exception when target file does not exist`() {
            val missingFileSerializer = JSONSerializer(File("non-existent-file-12345.json"))

            assertThrows(Exception::class.java) {
                missingFileSerializer.read(Array<User>::class.java)
            }
        }

        @Test
        fun `read throws exception when JSON content is malformed`() {
            testFile.writeText("{ invalid json content ]]]")

            assertThrows(Exception::class.java) {
                serializer.read(Array<User>::class.java)
            }
        }
    }
}
