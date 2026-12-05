package service

import model.Event
import model.Solve
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.JSONSerializer
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream

class SolveServiceTest {
    private lateinit var emptySolveService: SolveService
    private lateinit var populatedSolveService: SolveService

    private lateinit var solve1: Solve
    private lateinit var solve2: Solve
    private lateinit var solve3: Solve
    private lateinit var solve4: Solve
    private lateinit var solve5: Solve

    private val emptyTestFile = File("empty-solves-test.json")
    private val populatedTestFile = File("populated-solves-test.json")

    private val moves2x2 = listOf("R", "R'", "R2", "U", "U'", "U2", "F", "F'", "F2")
    private val moves3x3 =
        listOf(
            "R",
            "R'",
            "R2",
            "L",
            "L'",
            "L2",
            "F",
            "F'",
            "F2",
            "B",
            "B'",
            "B2",
            "U",
            "U'",
            "U2",
            "D",
            "D'",
            "D2",
        )

    private val event2x2 = Event("2x2", moves2x2, 9)
    private val event3x3 = Event("3x3", moves3x3, 21)

    @BeforeEach
    fun setUp() {
        solve1 =
            Solve(
                id = 0,
                time = 1.322570649,
                eventRef = "3x3",
                userRef = 0,
                scramble = "B' L D2 U D2 U' R2 B2 R2 L' U' L2 D2 L F' L' B' L D2 L2 R'",
                dateCompleted = "2026-12-02",
            )
        solve2 =
            Solve(
                id = 0,
                time = 11.483920115,
                eventRef = "3x3",
                userRef = 0,
                scramble = "F2 R' U2 L' B2 D2 R U2 F2 R D2 F' L D' B2 U L' F D2 R2 U' R2",
                dateCompleted = "2026-12-02",
            )
        solve3 =
            Solve(
                id = 0,
                time = 3.418762094,
                eventRef = "2x2",
                userRef = 1,
                scramble = "R' U2 F' R2 U F2 R' U' F2",
                dateCompleted = "2026-12-02",
            )
        solve4 =
            Solve(
                id = 0,
                time = 15.872104552,
                eventRef = "3x3 One Handed",
                userRef = 1,
                scramble = "U2 R2 B2 D' L2 U' F2 D2 B2 R2 D' B' L' U2 F R' D' B2 U' L2 F2 U2",
                dateCompleted = "2026-12-01",
            )
        // Not added in setUp — used for addSolve tests
        solve5 =
            Solve(
                id = 0,
                time = 46.238910772,
                eventRef = "4x4",
                userRef = 2,
                scramble = "R2 Uw2 F' Rw2 B' U2 Fw2 L2 D2 Rw2 U' F2",
                dateCompleted = "2026-11-28",
            )

        emptySolveService = SolveService(JSONSerializer(emptyTestFile))
        populatedSolveService = SolveService(JSONSerializer(populatedTestFile))

        populatedSolveService.addSolve(solve1)
        populatedSolveService.addSolve(solve2)
        populatedSolveService.addSolve(solve3)
        populatedSolveService.addSolve(solve4)
    }

    @AfterEach
    fun tearDown() {
        if (emptyTestFile.exists()) emptyTestFile.delete()
        if (populatedTestFile.exists()) populatedTestFile.delete()
    }

    @Nested
    inner class AddSolves {
        @Test
        fun `addSolve to an empty service increases size correctly`() {
            assertEquals(0, emptySolveService.getSolves().size)
            emptySolveService.addSolve(solve1)
            assertEquals(1, emptySolveService.getSolves().size)
        }

        @Test
        fun `addSolve to a populated service increases size correctly`() {
            assertEquals(4, populatedSolveService.getSolves().size)
            populatedSolveService.addSolve(solve5)
            assertEquals(5, populatedSolveService.getSolves().size)
        }

        @Test
        fun `addSolve stores exact solve fields`() {
            emptySolveService.addSolve(solve1)

            val retrieved = emptySolveService.getSolves().first()
            assertEquals(0, retrieved.id)
            assertEquals(solve1.time, retrieved.time)
            assertEquals(solve1.eventRef, retrieved.eventRef)
            assertEquals(solve1.userRef, retrieved.userRef)
            assertEquals(solve1.scramble, retrieved.scramble)
            assertEquals(solve1.dateCompleted, retrieved.dateCompleted)
        }

        @Test
        fun `addSolve assigns sequential unique ids`() {
            val solves = populatedSolveService.getSolves()
            assertEquals(listOf(0, 1, 2, 3), solves.map { it.id })

            populatedSolveService.addSolve(solve5)
            assertEquals(4, populatedSolveService.getSolves().last().id)
        }
    }

    @Nested
    inner class GetSolves {
        @Test
        fun `getSolves returns an empty list when service is empty`() {
            assertTrue(emptySolveService.getSolves().isEmpty())
        }

        @Test
        fun `getSolves returns all stored solves when service is populated`() {
            val solves = populatedSolveService.getSolves()
            assertEquals(4, solves.size)
            assertEquals(listOf(solve1, solve2, solve3, solve4), solves)
        }
    }

    @Nested
    inner class GenerateScrambleTests {
        @Test
        fun `generateScramble produces exact number of moves specified by event scrambleLength`() {
            val scramble3x3 = emptySolveService.generateScramble(event3x3)
            val movesList3x3 = scramble3x3.split(" ")
            assertEquals(21, movesList3x3.size)

            val scramble2x2 = emptySolveService.generateScramble(event2x2)
            val movesList2x2 = scramble2x2.split(" ")
            assertEquals(9, movesList2x2.size)
        }

        @Test
        fun `generateScramble only uses moves from event possibleMoves`() {
            val scramble = emptySolveService.generateScramble(event2x2)
            val moves = scramble.split(" ")

            assertTrue(moves.all { it in event2x2.possibleMoves })
        }

        @Test
        fun `generateScramble never repeats the same base face on consecutive moves`() {
            // Run multiple times to account for randomness
            repeat(25) {
                val scramble = emptySolveService.generateScramble(event3x3)
                val moves = scramble.split(" ")

                for (i in 1 until moves.size) {
                    val prevBase = moves[i - 1].trimEnd('\'', '2')
                    val currBase = moves[i].trimEnd('\'', '2')
                    assertNotEquals(
                        prevBase,
                        currBase,
                        "Consecutive moves '${moves[i - 1]}' and '${moves[i]}' share base face '$currBase'",
                    )
                }
            }
        }

        @Test
        fun `generateScramble returns empty string when scrambleLength is 0`() {
            val zeroLengthEvent = Event("Custom", moves3x3, 0)
            assertEquals("", emptySolveService.generateScramble(zeroLengthEvent))
        }
    }

    @Nested
    inner class DrawScrambleTests {
        @Test
        fun `drawScramble prints cube representation to console for valid NxN event`() {
            val originalOut = System.out
            val outputStream = ByteArrayOutputStream()
            System.setOut(PrintStream(outputStream))

            try {
                emptySolveService.drawScramble(event3x3, "R U R' U'")
                val printed = outputStream.toString()
                assertTrue(printed.isNotBlank(), "Expected cube state to be printed to console")
            } finally {
                System.setOut(originalOut)
            }
        }

        @Test
        fun `drawScramble returns early without printing if event id has no valid NxN prefix`() {
            val invalidEvent = Event("Pyraminx", listOf("U", "L", "R", "B"), 11)
            val originalOut = System.out
            val outputStream = ByteArrayOutputStream()
            System.setOut(PrintStream(outputStream))

            try {
                emptySolveService.drawScramble(invalidEvent, "U L R B")
                assertEquals("", outputStream.toString())
            } finally {
                System.setOut(originalOut)
            }
        }
    }

    @Nested
    inner class PersistenceTests {
        @Test
        fun `saving and loading an empty collection in JSON doesn't crash app`() {
            val storingSolves = SolveService(JSONSerializer(emptyTestFile))
            storingSolves.store()

            val loadedSolves = SolveService(JSONSerializer(emptyTestFile))
            loadedSolves.load()

            assertEquals(0, storingSolves.getSolves().size)
            assertEquals(0, loadedSolves.getSolves().size)
        }

        @Test
        fun `saving solves to JSON and loading them preserves all data`() {
            val storingSolves = SolveService(JSONSerializer(populatedTestFile))
            storingSolves.addSolve(solve1)
            storingSolves.addSolve(solve2)
            storingSolves.addSolve(solve3)
            storingSolves.store()

            val loadedSolves = SolveService(JSONSerializer(populatedTestFile))
            loadedSolves.load()

            assertEquals(3, loadedSolves.getSolves().size)
            assertEquals(storingSolves.getSolves(), loadedSolves.getSolves())
        }
    }

    @Nested
    inner class DeleteSolveTests {
        @Test
        fun `deleteSolve returns false when service is empty`() {
            assertFalse(emptySolveService.deleteSolve(0))
        }

        @Test
        fun `deleteSolve returns false when id does not exist`() {
            assertFalse(populatedSolveService.deleteSolve(99))
            assertEquals(4, populatedSolveService.getSolves().size)
        }

        @Test
        fun `deleteSolve removes matching solve and returns true`() {
            assertTrue(populatedSolveService.deleteSolve(1))
            val remainingSolves = populatedSolveService.getSolves()
            assertEquals(3, remainingSolves.size)
            assertFalse(remainingSolves.any { it.id == 1 })
        }
    }

    @Nested
    inner class DeleteSolvesByUserTests {
        @Test
        fun `deleteSolvesByUser returns 0 when service is empty`() {
            assertEquals(0, emptySolveService.deleteSolvesByUser(0))
        }

        @Test
        fun `deleteSolvesByUser returns 0 when user has no solves`() {
            assertEquals(0, populatedSolveService.deleteSolvesByUser(99))
            assertEquals(4, populatedSolveService.getSolves().size)
        }

        @Test
        fun `deleteSolvesByUser removes all solves for matching user and preserves others`() {
            // userRef 0 has solve1 (id 0) and solve2 (id 1); userRef 1 has solve3 and solve4
            val removedCount = populatedSolveService.deleteSolvesByUser(0)

            assertEquals(2, removedCount)
            val remainingSolves = populatedSolveService.getSolves()
            assertEquals(2, remainingSolves.size)
            assertTrue(remainingSolves.all { it.userRef == 1 })
        }
    }
}
