package utils

import model.User
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import solveService
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.PrintStream

class VerifyPasscodeTest {
    private val originalIn = System.`in`
    private val originalOut = System.out
    private lateinit var outputStream: ByteArrayOutputStream
    private lateinit var user: User

    @BeforeEach
    fun setUp() {
        outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))
        user = User(0, "Matthew", 1234, "Ireland", true)
    }

    @AfterEach
    fun tearDown() {
        System.setIn(originalIn)
        System.setOut(originalOut)
    }

    private fun provideInput(data: String) {
        System.setIn(ByteArrayInputStream(data.toByteArray()))
    }

    @Nested
    inner class PasscodeValidationTests {
        @Test
        fun `incorrect passcode prints error and recursively re-prompts until correct passcode is entered`() {
            // Two wrong attempts (1111, 9999), then correct (1234) with invalid menu option (99) so it exits cleanly
            provideInput("1111\n9999\n1234\n")

            runVerifyPasscode(user, 99)
            val output = outputStream.toString()

            val mismatchCount = Regex("Passcode does not match").findAll(output).count()
            assertEquals(2, mismatchCount)

            val promptCount = Regex("Enter passcode: ").findAll(output).count()
            assertEquals(3, promptCount)

            assertTrue(output.contains("Invalid Option"))
        }

        @Test
        fun `matching passcode does not print mismatch error`() {
            provideInput("1234\n")

            runVerifyPasscode(user, 99)
            val output = outputStream.toString()

            assertFalse(output.contains("Passcode does not match"))
            assertTrue(output.contains("Invalid Option"))
        }
    }

    @Nested
    inner class MenuRoutingTests {
        @Test
        fun `option 1 routes to update username menu when passcode matches`() {
            // 1234 (passcode) -> NewMatthew (new username) -> 0 (sign out of MainMenu) -> 0 (exit LoginMenu)
            provideInput("1234\nNewMatthew\n0\n0\n")

            runVerifyPasscode(user, 1)

            assertEquals("NewMatthew", user.username)
        }

        @Test
        fun `option 2 routes to update passcode menu when passcode matches`() {
            // 1234 (current passcode) -> 5678 (new passcode) -> 5678 (confirm) -> 0 (sign out) -> 0 (exit LoginMenu)
            provideInput("1234\n5678\n5678\n0\n0\n")

            runVerifyPasscode(user, 2)

            assertEquals(5678, user.passcode)
        }

        @Test
        fun `option 3 routes to update country menu when passcode matches`() {
            // 1234 (passcode) -> Spain (new country) -> 0 (sign out of MainMenu) -> 0 (exit LoginMenu)
            provideInput("1234\nSpain\n0\n0\n")

            runVerifyPasscode(user, 3)

            assertEquals("Spain", user.country)
        }

        @Test
        fun `option 4 routes to update retirement menu when passcode matches`() {
            // 1234 (passcode) -> y (confirm toggle, returns directly without calling runMainMenu)
            provideInput("1234\ny\n")

            runVerifyPasscode(user, 4)

            assertFalse(user.isActive)
        }

        @Test
        fun `option 5 routes to delete solve menu when passcode matches`() {
            solveService.getSolves().filter { it.userRef == user.id }.forEach {
                solveService.deleteSolve(it.id)
            }
            provideInput("1234\n")

            runVerifyPasscode(user, 5)
            val output = outputStream.toString()

            assertTrue(output.contains("No solves recorded for ${user.username}."))
        }

        @Test
        fun `option 6 routes to delete account menu when passcode matches`() {
            // 1234 (passcode) -> 0 (cancel account deletion so it exits cleanly)
            provideInput("1234\n0\n")

            runVerifyPasscode(user, 6)
            val output = outputStream.toString()

            assertTrue(output.contains("DELETE ACCOUNT (${user.username})"))
            assertTrue(output.contains("Account deletion cancelled."))
        }

        @Test
        fun `unhandled option prints Invalid Option when passcode matches`() {
            provideInput("1234\n")

            runVerifyPasscode(user, 99)
            val output = outputStream.toString()

            assertTrue(output.contains("Invalid Option"))
        }
    }
}
