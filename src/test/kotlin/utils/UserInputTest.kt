package utils

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.PrintStream

class UserInputTest {
    private val originalIn = System.`in`
    private val originalOut = System.out
    private lateinit var outputStream: ByteArrayOutputStream

    @BeforeEach
    fun setUp() {
        outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))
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
    inner class ReadNextIntTests {
        @Test
        fun `returns valid integer on first attempt`() {
            provideInput("42\n")

            val result = readNextInt("Enter number: ")

            assertEquals(42, result)
            assertEquals("Enter number: ", outputStream.toString())
        }

        @Test
        fun `trims whitespace and handles negative integers`() {
            provideInput("   -17   \n")

            val result = readNextInt()

            assertEquals(-17, result)
            assertEquals("", outputStream.toString())
        }

        @Test
        fun `re-prompts after non-integer and empty inputs until valid integer is entered`() {
            provideInput("abc\n\n3.14\n99\n")

            val result = readNextInt("Choice: ")
            val output = outputStream.toString()

            assertEquals(99, result)
            val errorOccurrences = Regex("Please enter a valid integer\\.").findAll(output).count()
            assertEquals(3, errorOccurrences)
            val promptOccurrences = Regex("Choice: ").findAll(output).count()
            assertEquals(4, promptOccurrences)
        }
    }

    @Nested
    inner class ReadNextLineTests {
        @Test
        fun `returns exact line entered including leading and trailing spaces`() {
            provideInput("  Hello World  \n")

            val result = readNextLine("Enter text: ")

            assertEquals("  Hello World  ", result)
            assertEquals("Enter text: ", outputStream.toString())
        }

        @Test
        fun `returns empty string when blank line is entered`() {
            provideInput("\n")

            val result = readNextLine()

            assertEquals("", result)
            assertEquals("", outputStream.toString())
        }

        @Test
        fun `reads only the first line when multiple lines are queued`() {
            provideInput("First line\nSecond line\n")

            val first = readNextLine()
            val second = readNextLine()

            assertEquals("First line", first)
            assertEquals("Second line", second)
        }
    }

    @Nested
    inner class ReadNextCharTests {
        @Test
        fun `returns single character when valid input is provided`() {
            provideInput("y\n")

            val result = readNextChar("Confirm (y/n): ")

            assertEquals('y', result)
            assertEquals("Confirm (y/n): ", outputStream.toString())
        }

        @Test
        fun `trims surrounding whitespace before checking single character length`() {
            provideInput("   A   \n")

            val result = readNextChar()

            assertEquals('A', result)
        }

        @Test
        fun `re-prompts when empty, whitespace-only, or multi-character strings are entered`() {
            provideInput("\n   \nyes\n12\nQ\n")

            val result = readNextChar("Option: ")
            val output = outputStream.toString()

            assertEquals('Q', result)
            val errorOccurrences = Regex("Please enter exactly one character\\.").findAll(output).count()
            assertEquals(4, errorOccurrences)
            assertTrue(output.startsWith("Option: "))
        }
    }
}
