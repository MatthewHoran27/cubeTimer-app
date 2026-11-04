package service

import model.Event

class EventService {
    private val events = ArrayList<Event>()

    fun addEvent(event: Event, eventId: String) {
        event.id = eventId
        events.add(event)
    }

    fun getEvents(): List<Event> {
        return events
    }
}