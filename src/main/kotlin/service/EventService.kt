package service

import model.Event
import persistence.Serializer

/**
 * Service class responsible for managing [Event] objects, including loading
 * persisted events and querying the in-memory collection.
 *
 * @param serializerType The [Serializer] implementation used to read persisted event data.
 */
class EventService(serializerType: Serializer) {
    private var events = ArrayList<Event>()
    private var serializer: Serializer = serializerType

    /**
     * Loads events from persistent storage into the in-memory [events] list
     * using the configured [serializer].
     */
    fun load() {
        val array = serializer.read(Array<Event>::class.java)
        events = array.toCollection(ArrayList())
    }

    /**
     * Retrieves all currently loaded events.
     *
     * @return A read-only [List] of [Event] objects.
     */
    fun getEvents(): List<Event> {
        return events
    }

    /**
     * Searches for an event matching the specified unique identifier.
     *
     * @param id The unique identifier of the event to find.
     * @return The matching [Event] if found, or `null` if no event matches [id].
     */
    fun findEventById(id: String): Event? {
        return events.find { it.id == id }
    }
}