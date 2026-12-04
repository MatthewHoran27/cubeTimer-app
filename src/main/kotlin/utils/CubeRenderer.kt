package utils

/**
 * Represents the six standard Rubik's Cube sticker colors along with their ANSI 24-bit
 * truecolor background escape sequences for console rendering.
 *
 * @property ansiBg The ANSI escape sequence setting the terminal background color.
 * @property label The single-character abbreviation representing the color (`W`, `O`, `G`, `R`, `B`, `Y`).
 */
enum class FaceColor(
    val ansiBg: String,
    val label: String,
) {
    W("\u001B[48;2;255;255;255m", "W"), // Pure White (Up)
    O("\u001B[48;2;255;105;0m", "O"), // Neon Orange (Left)
    G("\u001B[48;2;0;220;70m", "G"), // Bright Green (Front)
    R("\u001B[48;2;240;20;30m", "R"), // Vivid Red (Right)
    B("\u001B[48;2;0;115;255m", "B"), // Electric Blue (Back)
    Y("\u001B[48;2;255;230;0m", "Y"), // Bright Yellow (Down)
    ;

    companion object {
        /** ANSI escape sequence used to reset terminal styling back to default. */
        const val RESET = "\u001B[0m"
    }
}

/**
 * Encapsulates a parsed puzzle move instruction.
 *
 * @property face The target face identifier (`U`, `L`, `F`, `R`, `B`, or `D`).
 * @property depth The number of outer layers affected by the move (e.g., `1` for outer, `2` for wide).
 * @property turns The number of 90-degree clockwise quarter-turns (`1`, `2`, or `3` for counter-clockwise).
 */
private data class MoveSpec(
    val face: Char,
    val depth: Int,
    val turns: Int,
)

/**
 * Simulates an NxN Rubik's Cube puzzle state, supporting standard WCA-style move notations
 * (outer, wide, and multi-layer turns) and printing a 2D unfolded net to the console.
 *
 * @property size The dimension `N` of the NxN cube (e.g., `3` for a 3x3x3 cube).
 * @param possibleMoves The list of valid move notation strings allowed for this puzzle.
 */
class NxNCube(
    val size: Int,
    possibleMoves: List<String>,
) {
    private val last = size - 1

    // 0: U (White), 1: L (Orange), 2: F (Green), 3: R (Red), 4: B (Blue), 5: D (Yellow)
    private val faces =
        Array(6) { faceIdx ->
            Array(size) { Array(size) { FaceColor.entries[faceIdx] } }
        }

    private val moveMap: Map<String, MoveSpec> = possibleMoves.associateWith(::parseMoveToken)

    /**
     * Parses a raw move notation string (such as `"R"`, `"Uw'"`, or `"3Rw2"`) into a [MoveSpec].
     *
     * @param token The move token to parse.
     * @return The corresponding [MoveSpec] detailing face, layer depth, and quarter-turns.
     */
    private fun parseMoveToken(token: String): MoveSpec {
        val face = token.first { it in "ULFRBD" }

        val depth =
            when {
                token.first().isDigit() -> token.takeWhile { it.isDigit() }.toInt()
                'w' in token -> 2
                else -> 1
            }.coerceAtMost(size)

        val turns =
            when {
                token.endsWith("'") -> 3
                token.endsWith("2") -> 2
                else -> 1
            }

        return MoveSpec(face, depth, turns)
    }

    /**
     * Parses and applies a space-separated [scramble] sequence to the current cube state.
     *
     * Unrecognized move tokens not present in [moveMap] are ignored.
     *
     * @param scramble The space-separated move sequence to execute.
     */
    fun applyScramble(scramble: String) {
        if (scramble.isBlank()) return
        for (token in scramble.trim().split(" ")) {
            val spec = moveMap[token] ?: continue
            repeat(spec.turns) { turnClockwise(spec.face, spec.depth) }
        }
    }

    /**
     * Executes a single 90-degree clockwise turn on the given [face] up to [depth] layers deep,
     * rotating the primary face matrix, the opposite face (if [depth] equals [size]), and cycling
     * all adjacent edge slices.
     *
     * @param face The face character (`U`, `L`, `F`, `R`, `B`, or `D`) being turned.
     * @param depth The number of layers from the outer face to rotate.
     */
    private fun turnClockwise(
        face: Char,
        depth: Int,
    ) {
        val faceIdx =
            when (face) {
                'U' -> 0
                'L' -> 1
                'F' -> 2
                'R' -> 3
                'B' -> 4
                'D' -> 5
                else -> return
            }
        rotateFace(faceIdx)

        if (depth == size) {
            val oppIdx =
                when (face) {
                    'U' -> 5
                    'D' -> 0
                    'F' -> 4
                    'B' -> 2
                    'R' -> 1
                    'L' -> 3
                    else -> return
                }
            repeat(3) { rotateFace(oppIdx) }
        }

        for (d in 0 until depth) {
            when (face) {
                'U' -> {
                    cycleRows(intArrayOf(2, 1, 4, 3), d)
                }

                // F -> L -> B -> R
                'D' -> {
                    cycleRows(intArrayOf(2, 3, 4, 1), last - d)
                }

                // F -> R -> B -> L
                'F' -> {
                    val temp = faces[0][last - d].copyOf()
                    for (i in 0..last) {
                        faces[0][last - d][i] = faces[1][last - i][last - d]
                        faces[1][last - i][last - d] = faces[5][d][last - i]
                        faces[5][d][last - i] = faces[3][i][d]
                        faces[3][i][d] = temp[i]
                    }
                }

                'B' -> {
                    val temp = faces[0][d].copyOf()
                    for (i in 0..last) {
                        faces[0][d][i] = faces[3][i][last - d]
                        faces[3][i][last - d] = faces[5][last - d][last - i]
                        faces[5][last - d][last - i] = faces[1][last - i][d]
                        faces[1][last - i][d] = temp[i]
                    }
                }

                'R' -> {
                    // U right col <- F right col <- D right col <- B left col (inverted) <- U right col
                    val temp = Array(size) { faces[0][it][last - d] }
                    for (i in 0..last) {
                        faces[0][i][last - d] = faces[2][i][last - d]
                        faces[2][i][last - d] = faces[5][i][last - d]
                        faces[5][i][last - d] = faces[4][last - i][d]
                        faces[4][last - i][d] = temp[i]
                    }
                }

                'L' -> {
                    // U left col <- B right col (inverted) <- D left col <- F left col <- U left col
                    val temp = Array(size) { faces[0][it][d] }
                    for (i in 0..last) {
                        faces[0][i][d] = faces[4][last - i][last - d]
                        faces[4][last - i][last - d] = faces[5][i][d]
                        faces[5][i][d] = faces[2][i][d]
                        faces[2][i][d] = temp[i]
                    }
                }
            }
        }
    }

    /**
     * Rotates the `size x size` sticker grid of face index [f] 90 degrees clockwise in place.
     *
     * @param f The face index (`0..5`) to rotate.
     */
    private fun rotateFace(f: Int) {
        val copy = Array(size) { r -> Array(size) { c -> faces[f][r][c] } }
        for (r in 0..last) {
            for (c in 0..last) {
                faces[f][c][last - r] = copy[r][c]
            }
        }
    }

    /**
     * Performs a cyclic shift of a horizontal [row] across four faces specified by [faceOrder].
     *
     * @param faceOrder A four-element array of face indices ordered in the direction of rotation.
     * @param row The zero-based row index to cycle across the specified faces.
     */
    private fun cycleRows(
        faceOrder: IntArray,
        row: Int,
    ) {
        val temp = faces[faceOrder[0]][row].copyOf()
        faces[faceOrder[0]][row] = faces[faceOrder[3]][row].copyOf()
        faces[faceOrder[3]][row] = faces[faceOrder[2]][row].copyOf()
        faces[faceOrder[2]][row] = faces[faceOrder[1]][row].copyOf()
        faces[faceOrder[1]][row] = temp
    }

    /**
     * Renders the current cube state to standard output as a color-coded 2D unfolded net
     * (`U` on top; `L`, `F`, `R`, `B` across the middle; `D` on the bottom).
     */
    fun printToConsole() {
        val emptySpace = " ".repeat((size * 2) + 1)

        for (r in 0..last) println(emptySpace + formatRow(faces[0][r]))
        println()

        for (r in 0..last) {
            println(listOf(1, 2, 3, 4).joinToString(" ") { f -> formatRow(faces[f][r]) })
        }
        println()

        for (r in 0..last) println(emptySpace + formatRow(faces[5][r]))
    }

    /**
     * Formats a single [row] of stickers into a string of colored double-space terminal blocks.
     *
     * @param row The array of [FaceColor] stickers in a row.
     * @return An ANSI-formatted string representing the colored stickers.
     */
    private fun formatRow(row: Array<FaceColor>): String = row.joinToString("") { "${it.ansiBg}  ${FaceColor.RESET}" }
}
