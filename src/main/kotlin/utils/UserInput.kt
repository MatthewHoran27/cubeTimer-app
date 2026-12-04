package utils

/**
 * Displays an optional [prompt] and repeatedly reads lines from standard input until
 * a valid integer is entered.
 *
 * @param prompt The message printed before reading user input. Defaults to an empty string.
 * @return The parsed [Int] value entered by the user.
 */
fun readNextInt(prompt: String = ""): Int {
    while (true) {
        print(prompt)

        val value = readln().trim().toIntOrNull()
        if (value != null) {
            return value
        }

        println("Please enter a valid integer.")
    }
}

/**
 * Displays an optional [prompt] and reads a single line of text from standard input.
 *
 * @param prompt The message printed before reading user input. Defaults to an empty string.
 * @return The [String] line entered by the user.
 */
fun readNextLine(prompt: String = ""): String {
    print(prompt)
    return readln()
}

/**
 * Displays an optional [prompt] and repeatedly reads trimmed lines from standard input until
 * a single character is entered.
 *
 * @param prompt The message printed before reading user input. Defaults to an empty string.
 * @return The single [Char] entered by the user.
 */
fun readNextChar(prompt: String = ""): Char {
    while (true) {
        print(prompt)
        val input = readln().trim()

        if (input.length == 1) {
            return input[0]
        }

        println("Please enter exactly one character.")
    }
}
