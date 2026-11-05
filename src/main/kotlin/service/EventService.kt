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

    //@Throws(Exception::class)
    fun store() {
        serializer.write(events)
    }

    fun addEvent(event: Event, eventId: String) {
        event.id = eventId
        events.add(event)
    }

    fun getEvents(): List<Event> {
        return events
    }
}