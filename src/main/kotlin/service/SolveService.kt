package service

import model.Solve
import model.Event
import persistence.Serializer
import utils.NxNCube

class SolveService(serializerType: Serializer) {
    private var solves = ArrayList<Solve>()
    private var serializer: Serializer = serializerType
    private var lastId = 0
    private fun getId(): Int = lastId++

    fun load() {
        val array = serializer.read(Array<Solve>::class.java)
        solves = array.toCollection(ArrayList())
    }

    //@Throws(Exception::class)
    fun store() {
        serializer.write(solves)
    }
    fun addSolve(solve: Solve) {
        solve.id = getId()
        solves.add(solve)
    }

    fun getSolves(): List<Solve> {
        return solves
    }

    fun generateScramble(event: Event): String {
        val scramble = mutableListOf<String>()

        for (i in 0 until event.scrambleLength) {
            val lastBaseMove = scramble.lastOrNull()?.let { getBaseMove(it) }

            val validMoves = event.possibleMoves.filter { move ->
                getBaseMove(move) != lastBaseMove
            }

            scramble.add(validMoves.random())
        }

        return scramble.joinToString(" ")
    }

    private fun getBaseMove(move: String): String {
        return move.trimEnd('\'', '2')
    }

    fun drawScramble(event: Event, scramble: String) {
        val size = event.id.substringBefore("x").toIntOrNull() ?: return
        val cube = NxNCube(size, event.possibleMoves)
        cube.applyScramble(scramble)
        cube.printToConsole()
    }
}