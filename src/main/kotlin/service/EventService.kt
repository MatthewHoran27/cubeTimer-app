package service

import model.Event
import model.User
import persistence.Serializer

class EventService(serializerType: Serializer) {
    private var events = ArrayList<Event>()
    private var serializer: Serializer = serializerType

    fun load() {
        val array = serializer.read(Array<Event>::class.java)
        events = array.toCollection(ArrayList())
    }

    //@Throws(Exception::class)
    fun store() {
        serializer.write(events)
    }

    fun addEvent(id: String, possibleMoves: List<String>, scrambleLength: Int): Boolean {
        if (findEventById(id) != null) {
            return false
        }

        val newEvent = Event(
            id = id,
            possibleMoves = possibleMoves,
            scrambleLength = scrambleLength,
        )

        events.add(newEvent)
        return true
    }

    fun getEvents(): List<Event> {
        return events
    }

    fun findEventById(id: String): Event? {
        return events.find { it.id == id }
    }
}