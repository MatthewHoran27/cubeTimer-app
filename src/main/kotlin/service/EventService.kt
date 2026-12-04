package service

import model.Event
import persistence.Serializer

class EventService(serializerType: Serializer) {
    private var events = ArrayList<Event>()
    private var serializer: Serializer = serializerType

    fun load() {
        val array = serializer.read(Array<Event>::class.java)
        events = array.toCollection(ArrayList())
    }

    fun getEvents(): List<Event> {
        return events
    }

    fun findEventById(id: String): Event? {
        return events.find { it.id == id }
    }
}