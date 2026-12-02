package utils

enum class FaceColor(val ansiBg: String, val label: String) {
    W("\u001B[48;2;255;255;255m", "W"), // Pure White (Up)
    O("\u001B[48;2;255;105;0m", "O"),   // Neon Orange (Left)
    G("\u001B[48;2;0;220;70m", "G"),    // Bright Green (Front)
    R("\u001B[48;2;240;20;30m", "R"),   // Vivid Red (Right)
    B("\u001B[48;2;0;115;255m", "B"),   // Electric Blue (Back)
    Y("\u001B[48;2;255;230;0m", "Y");   // Bright Yellow (Down)

    companion object {
        const val RESET = "\u001B[0m"
    }
}

private data class MoveSpec(
    val face: Char,
    val depth: Int,
    val turns: Int
)

class NxNCube(val size: Int, possibleMoves: List<String>) {
    private val last = size - 1

    // 0: U (White), 1: L (Orange), 2: F (Green), 3: R (Red), 4: B (Blue), 5: D (Yellow)
    private val faces = Array(6) { faceIdx ->
        Array(size) { Array(size) { FaceColor.entries[faceIdx] } }
    }

    private val moveMap: Map<String, MoveSpec> = possibleMoves.associateWith(::parseMoveToken)

    private fun parseMoveToken(token: String): MoveSpec {
        val face = token.first { it in "ULFRBD" }

        val depth = when {
            token.first().isDigit() -> token.takeWhile { it.isDigit() }.toInt()
            'w' in token -> 2
            else -> 1
        }.coerceAtMost(size)

        val turns = when {
            token.endsWith("'") -> 3
            token.endsWith("2") -> 2
            else -> 1
        }

        return MoveSpec(face, depth, turns)
    }

    fun applyScramble(scramble: String) {
        if (scramble.isBlank()) return
        for (token in scramble.trim().split(" ")) {
            val spec = moveMap[token] ?: continue
            repeat(spec.turns) { turnClockwise(spec.face, spec.depth) }
        }
    }

    private fun turnClockwise(face: Char, depth: Int) {
        val faceIdx = when (face) {
            'U' -> 0; 'L' -> 1; 'F' -> 2; 'R' -> 3; 'B' -> 4; 'D' -> 5
            else -> return
        }
        rotateFace(faceIdx)

        if (depth == size) {
            val oppIdx = when (face) {
                'U' -> 5; 'D' -> 0; 'F' -> 4; 'B' -> 2; 'R' -> 1; 'L' -> 3
                else -> return
            }
            repeat(3) { rotateFace(oppIdx) }
        }

        for (d in 0 until depth) {
            when (face) {
                'U' -> cycleRows(intArrayOf(2, 1, 4, 3), d)        // F -> L -> B -> R
                'D' -> cycleRows(intArrayOf(2, 3, 4, 1), last - d) // F -> R -> B -> L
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

    private fun rotateFace(f: Int) {
        val copy = Array(size) { r -> Array(size) { c -> faces[f][r][c] } }
        for (r in 0..last) {
            for (c in 0..last) {
                faces[f][c][last - r] = copy[r][c]
            }
        }
    }

    private fun cycleRows(faceOrder: IntArray, row: Int) {
        val temp = faces[faceOrder[0]][row].copyOf()
        faces[faceOrder[0]][row] = faces[faceOrder[3]][row].copyOf()
        faces[faceOrder[3]][row] = faces[faceOrder[2]][row].copyOf()
        faces[faceOrder[2]][row] = faces[faceOrder[1]][row].copyOf()
        faces[faceOrder[1]][row] = temp
    }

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

    private fun formatRow(row: Array<FaceColor>): String {
        return row.joinToString("") { "${it.ansiBg}  ${FaceColor.RESET}" }
    }
}