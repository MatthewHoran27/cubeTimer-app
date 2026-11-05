package service

import model.Solve
import persistence.Serializer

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
}