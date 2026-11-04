package service

import model.Solve

class SolveService {
    private val solves = ArrayList<Solve>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    fun addSolve(solve: Solve) {
        solve.id = getId()
        solves.add(solve)
    }

    fun getSolves(): List<Solve> {
        return solves
    }
}