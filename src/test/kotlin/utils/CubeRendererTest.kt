package utils

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream
import java.io.PrintStream

class CubeRendererTest {
    private val originalOut = System.out
    private lateinit var outputStream: ByteArrayOutputStream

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
    private val moves4x4 =
        moves3x3 +
            listOf(
                "Rw",
                "Rw'",
                "Rw2",
                "Fw",
                "Fw'",
                "Fw2",
                "Uw",
                "Uw'",
                "Uw2",
            )
    private val moves6x6 =
        moves4x4 +
            listOf(
                "Lw",
                "Lw'",
                "Lw2",
                "Bw",
                "Bw'",
                "Bw2",
                "Dw",
                "Dw'",
                "Dw2",
                "3Rw",
                "3Rw'",
                "3Rw2",
                "3Fw",
                "3Fw'",
                "3Fw2",
                "3Uw",
                "3Uw'",
                "3Uw2",
            )

    @BeforeEach
    fun setUp() {
        outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))
    }

    @AfterEach
    fun tearDown() {
        System.setOut(originalOut)
    }

    /**
     * Captures printToConsole() output and parses the ANSI background codes
     * into a map of faces ("U", "L", "F", "R", "B", "D") -> List<List<FaceColor>>.
     */
    private fun captureCubeState(cube: NxNCube): Map<String, List<List<FaceColor>>> {
        outputStream.reset()
        cube.printToConsole()
        val lines = outputStream.toString().lines().filter { it.isNotBlank() }
        val size = cube.size

        assertEquals(size * 3, lines.size, "Expected ${size * 3} non-blank lines for ${size}x$size cube")

        val ansiToColor = FaceColor.entries.associateBy { it.ansiBg }
        val ansiRegex = Regex("\u001B\\[48;2;\\d+;\\d+;\\d+m")

        fun parseColors(line: String): List<FaceColor> =
            ansiRegex
                .findAll(line)
                .map { ansiToColor[it.value] ?: error("Unknown ANSI color: ${it.value}") }
                .toList()

        val uFace = (0 until size).map { r -> parseColors(lines[r]) }
        val middleRows = (size until size * 2).map { r -> parseColors(lines[r]).chunked(size) }
        val lFace = middleRows.map { it[0] }
        val fFace = middleRows.map { it[1] }
        val rFace = middleRows.map { it[2] }
        val bFace = middleRows.map { it[3] }
        val dFace = (size * 2 until size * 3).map { r -> parseColors(lines[r]) }

        return mapOf(
            "U" to uFace,
            "L" to lFace,
            "F" to fFace,
            "R" to rFace,
            "B" to bFace,
            "D" to dFace,
        )
    }

    private fun assertFaceSolidColor(
        face: List<List<FaceColor>>,
        expected: FaceColor,
    ) {
        face.forEach { row ->
            assertTrue(row.all { it == expected }, "Expected entire face to be $expected, but got $face")
        }
    }

    @Nested
    inner class InitializationAndPrinting {
        @Test
        fun `new 3x3 cube initializes in solved state with standard WCA color scheme`() {
            val cube = NxNCube(3, moves3x3)
            val state = captureCubeState(cube)

            assertFaceSolidColor(state.getValue("U"), FaceColor.W)
            assertFaceSolidColor(state.getValue("L"), FaceColor.O)
            assertFaceSolidColor(state.getValue("F"), FaceColor.G)
            assertFaceSolidColor(state.getValue("R"), FaceColor.R)
            assertFaceSolidColor(state.getValue("B"), FaceColor.B)
            assertFaceSolidColor(state.getValue("D"), FaceColor.Y)
        }

        @Test
        fun `printToConsole outputs ANSI reset codes after every sticker`() {
            val cube = NxNCube(2, moves2x2)
            cube.printToConsole()
            val output = outputStream.toString()

            val resetCount = Regex(Regex.escape(FaceColor.RESET)).findAll(output).count()
            // 6 faces * 2x2 stickers = 24 stickers
            assertEquals(24, resetCount)
        }
    }

    @Nested
    inner class BlankAndInvalidScrambles {
        @Test
        fun `blank or whitespace scramble leaves cube in solved state`() {
            val cube = NxNCube(3, moves3x3)
            cube.applyScramble("")
            cube.applyScramble("   ")

            val state = captureCubeState(cube)
            assertFaceSolidColor(state.getValue("U"), FaceColor.W)
            assertFaceSolidColor(state.getValue("F"), FaceColor.G)
        }

        @Test
        fun `unknown move tokens not in possibleMoves are safely ignored`() {
            val cube = NxNCube(2, moves2x2) // Does not contain L, D, B, or Rw
            cube.applyScramble("L D B Rw INVALID")

            val state = captureCubeState(cube)
            assertFaceSolidColor(state.getValue("U"), FaceColor.W)
            assertFaceSolidColor(state.getValue("F"), FaceColor.G)
        }
    }

    @Nested
    inner class SingleFaceTurns3x3 {
        @Test
        fun `R move cycles right columns of U, B, D, F accurately`() {
            val cube = NxNCube(3, moves3x3)
            cube.applyScramble("R")
            val state = captureCubeState(cube)

            // R face stays solid Red
            assertFaceSolidColor(state.getValue("R"), FaceColor.R)
            // L face unaffected (solid Orange)
            assertFaceSolidColor(state.getValue("L"), FaceColor.O)

            // Right column (col 2) of U becomes Green (from F)
            assertEquals(listOf(FaceColor.G, FaceColor.G, FaceColor.G), state.getValue("U").map { it[2] })
            // Right column (col 2) of F becomes Yellow (from D)
            assertEquals(listOf(FaceColor.Y, FaceColor.Y, FaceColor.Y), state.getValue("F").map { it[2] })
            // Right column (col 2) of D becomes Blue (from B)
            assertEquals(listOf(FaceColor.B, FaceColor.B, FaceColor.B), state.getValue("D").map { it[2] })
            // Left column (col 0) of B becomes White (from U)
            assertEquals(listOf(FaceColor.W, FaceColor.W, FaceColor.W), state.getValue("B").map { it[0] })
        }

        @Test
        fun `U move cycles top rows of F, L, B, R accurately`() {
            val cube = NxNCube(3, moves3x3)
            cube.applyScramble("U")
            val state = captureCubeState(cube)

            assertFaceSolidColor(state.getValue("U"), FaceColor.W)
            assertFaceSolidColor(state.getValue("D"), FaceColor.Y)

            // Top row (row 0): F <- R, L <- F, B <- L, R <- B
            assertEquals(listOf(FaceColor.R, FaceColor.R, FaceColor.R), state.getValue("F")[0])
            assertEquals(listOf(FaceColor.G, FaceColor.G, FaceColor.G), state.getValue("L")[0])
            assertEquals(listOf(FaceColor.O, FaceColor.O, FaceColor.O), state.getValue("B")[0])
            assertEquals(listOf(FaceColor.B, FaceColor.B, FaceColor.B), state.getValue("R")[0])
        }

        @Test
        fun `F move cycles adjacent edges of U, R, D, L accurately`() {
            val cube = NxNCube(3, moves3x3)
            cube.applyScramble("F")
            val state = captureCubeState(cube)

            assertFaceSolidColor(state.getValue("F"), FaceColor.G)
            assertFaceSolidColor(state.getValue("B"), FaceColor.B)

            // Bottom row of U becomes Orange (from L right col)
            assertEquals(listOf(FaceColor.O, FaceColor.O, FaceColor.O), state.getValue("U")[2])
            // Left col of R becomes White (from U bottom row)
            assertEquals(listOf(FaceColor.W, FaceColor.W, FaceColor.W), state.getValue("R").map { it[0] })
            // Top row of D becomes Red (from R left col)
            assertEquals(listOf(FaceColor.R, FaceColor.R, FaceColor.R), state.getValue("D")[0])
            // Right col of L becomes Yellow (from D top row)
            assertEquals(listOf(FaceColor.Y, FaceColor.Y, FaceColor.Y), state.getValue("L").map { it[2] })
        }

        @Test
        fun `L, D, and B moves execute without corrupting opposite faces`() {
            for (move in listOf("L", "D", "B")) {
                val cube = NxNCube(3, moves3x3)
                cube.applyScramble("$move $move'")
                val state = captureCubeState(cube)

                assertFaceSolidColor(state.getValue("U"), FaceColor.W)
                assertFaceSolidColor(state.getValue("L"), FaceColor.O)
                assertFaceSolidColor(state.getValue("F"), FaceColor.G)
                assertFaceSolidColor(state.getValue("R"), FaceColor.R)
                assertFaceSolidColor(state.getValue("B"), FaceColor.B)
                assertFaceSolidColor(state.getValue("D"), FaceColor.Y)
            }
        }
    }

    @Nested
    inner class ModifiersAndCubeIdentities {
        @Test
        fun `prime move inverts clockwise move`() {
            val cube = NxNCube(3, moves3x3)
            cube.applyScramble("R U F L D B B' D' L' F' U' R'")
            val state = captureCubeState(cube)

            assertFaceSolidColor(state.getValue("U"), FaceColor.W)
            assertFaceSolidColor(state.getValue("L"), FaceColor.O)
            assertFaceSolidColor(state.getValue("F"), FaceColor.G)
            assertFaceSolidColor(state.getValue("R"), FaceColor.R)
            assertFaceSolidColor(state.getValue("B"), FaceColor.B)
            assertFaceSolidColor(state.getValue("D"), FaceColor.Y)
        }

        @Test
        fun `double move equals two single clockwise moves`() {
            val cubeDouble = NxNCube(3, moves3x3)
            cubeDouble.applyScramble("R2 U2 F2")

            val cubeSingle = NxNCube(3, moves3x3)
            cubeSingle.applyScramble("R R U U F F")

            assertEquals(captureCubeState(cubeSingle), captureCubeState(cubeDouble))
        }

        @Test
        fun `sexy move (R U R' U') repeated 6 times returns 3x3 cube to solved state`() {
            val cube = NxNCube(3, moves3x3)
            cube.applyScramble("R U R' U' R U R' U' R U R' U' R U R' U' R U R' U' R U R' U'")
            val state = captureCubeState(cube)

            assertFaceSolidColor(state.getValue("U"), FaceColor.W)
            assertFaceSolidColor(state.getValue("L"), FaceColor.O)
            assertFaceSolidColor(state.getValue("F"), FaceColor.G)
            assertFaceSolidColor(state.getValue("R"), FaceColor.R)
            assertFaceSolidColor(state.getValue("B"), FaceColor.B)
            assertFaceSolidColor(state.getValue("D"), FaceColor.Y)
        }
    }

    @Nested
    inner class BigCubeWideMoves {
        @Test
        fun `Rw on 4x4 turns outer two right layers while leaving left two layers untouched`() {
            val cube = NxNCube(4, moves4x4)
            cube.applyScramble("Rw")
            val state = captureCubeState(cube)

            // Columns 0 and 1 of U remain White; columns 2 and 3 become Green
            assertEquals(
                listOf(FaceColor.W, FaceColor.W, FaceColor.G, FaceColor.G),
                state.getValue("U")[0],
            )
            // L face remains untouched
            assertFaceSolidColor(state.getValue("L"), FaceColor.O)
        }

        @Test
        fun `3Rw on 6x6 turns outer three right layers`() {
            val cube = NxNCube(6, moves6x6)
            cube.applyScramble("3Rw")
            val state = captureCubeState(cube)

            // First 3 columns of U remain White; last 3 columns become Green
            assertEquals(
                listOf(FaceColor.W, FaceColor.W, FaceColor.W, FaceColor.G, FaceColor.G, FaceColor.G),
                state.getValue("U")[0],
            )
            assertFaceSolidColor(state.getValue("L"), FaceColor.O)
        }

        @Test
        fun `wide moves and inverses cancel out on 6x6`() {
            val cube = NxNCube(6, moves6x6)
            cube.applyScramble("3Rw 3Uw 3Fw Rw Uw Fw Fw' Uw' Rw' 3Fw' 3Uw' 3Rw'")
            val state = captureCubeState(cube)

            assertFaceSolidColor(state.getValue("U"), FaceColor.W)
            assertFaceSolidColor(state.getValue("L"), FaceColor.O)
            assertFaceSolidColor(state.getValue("F"), FaceColor.G)
            assertFaceSolidColor(state.getValue("R"), FaceColor.R)
            assertFaceSolidColor(state.getValue("B"), FaceColor.B)
            assertFaceSolidColor(state.getValue("D"), FaceColor.Y)
        }
    }
}
