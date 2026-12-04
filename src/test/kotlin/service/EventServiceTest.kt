package service

import model.Event
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.JSONSerializer
import java.io.File

class EventServiceTest {
    private lateinit var emptyEventService: EventService
    private lateinit var populatedEventService: EventService

    private val emptyTestFile = File("empty-events-test.json")
    private val populatedTestFile = File("populated-events-test.json")

    private val moves2x2 = listOf("R", "R'", "R2", "U", "U'", "U2", "F", "F'", "F2")
    private val moves3x3 =
        listOf(
            "R",
            "R'",
            "R2",
            "L",
            "L'",
            "L2",
            "F",
            "F'",
            "F2",
            "B",
            "B'",
            "B2",
            "U",
            "U'",
            "U2",
            "D",
            "D'",
            "D2",
        )
    private val moves4x4 =
        moves3x3 +
            listOf(
                "Rw",
                "Rw'",
                "Rw2",
                "Fw",
                "Fw'",
                "Fw2",
                "Uw",
                "Uw'",
                "Uw2",
            )
    private val moves5x5 =
        moves3x3 +
            listOf(
                "Rw",
                "Rw'",
                "Rw2",
                "Lw",
                "Lw'",
                "Lw2",
                "Fw",
                "Fw'",
                "Fw2",
                "Bw",
                "Bw'",
                "Bw2",
                "Uw",
                "Uw'",
                "Uw2",
                "Dw",
                "Dw'",
                "Dw2",
            )
    private val moves6x6 =
        moves5x5 +
            listOf(
                "3Rw",
                "3Rw'",
                "3Rw2",
                "3Fw",
                "3Fw'",
                "3Fw2",
                "3Uw",
                "3Uw'",
                "3Uw2",
            )
    private val moves7x7 =
        moves5x5 +
            listOf(
                "3Rw",
                "3Rw'",
                "3Rw2",
                "3Lw",
                "3Lw'",
                "3Lw2",
                "3Fw",
                "3Fw'",
                "3Fw2",
                "3Bw",
                "3Bw'",
                "3Bw2",
                "3Uw",
                "3Uw'",
                "3Uw2",
                "3Dw",
                "3Dw'",
                "3Dw2",
            )

    private val allEvents =
        listOf(
            Event("2x2", moves2x2, 9),
            Event("3x3", moves3x3, 21),
            Event("3x3 Blindfolded", moves3x3, 21),
            Event("3x3 One Handed", moves3x3, 21),
            Event("4x4", moves4x4, 44),
            Event("5x5", moves5x5, 60),
            Event("6x6", moves6x6, 80),
            Event("7x7", moves7x7, 100),
        )

    @BeforeEach
    fun setUp() {
        val emptySerializer = JSONSerializer(emptyTestFile)
        emptySerializer.write(emptyList<Event>())
        emptyEventService = EventService(emptySerializer)

        val populatedSerializer = JSONSerializer(populatedTestFile)
        populatedSerializer.write(allEvents)
        populatedEventService = EventService(populatedSerializer)
        populatedEventService.load()
    }

    @AfterEach
    fun tearDown() {
        if (emptyTestFile.exists()) emptyTestFile.delete()
        if (populatedTestFile.exists()) populatedTestFile.delete()
    }

    @Nested
    inner class LoadEvents {
        @Test
        fun `load reads empty JSON array without crashing`() {
            emptyEventService.load()
            assertTrue(emptyEventService.getEvents().isEmpty())
        }

        @Test
        fun `load populates all 8 events with exact ids, moves, and scramble lengths`() {
            val loadedEvents = populatedEventService.getEvents()
            assertEquals(8, loadedEvents.size)

            val event2x2 = populatedEventService.findEventById("2x2")
            assertEquals(moves2x2, event2x2?.possibleMoves)
            assertEquals(9, event2x2?.scrambleLength)

            val event3x3 = populatedEventService.findEventById("3x3")
            assertEquals(moves3x3, event3x3?.possibleMoves)
            assertEquals(21, event3x3?.scrambleLength)

            val event3x3Bld = populatedEventService.findEventById("3x3 Blindfolded")
            assertEquals(moves3x3, event3x3Bld?.possibleMoves)
            assertEquals(21, event3x3Bld?.scrambleLength)

            val event3x3Oh = populatedEventService.findEventById("3x3 One Handed")
            assertEquals(moves3x3, event3x3Oh?.possibleMoves)
            assertEquals(21, event3x3Oh?.scrambleLength)

            val event4x4 = populatedEventService.findEventById("4x4")
            assertEquals(moves4x4, event4x4?.possibleMoves)
            assertEquals(44, event4x4?.scrambleLength)

            val event5x5 = populatedEventService.findEventById("5x5")
            assertEquals(moves5x5, event5x5?.possibleMoves)
            assertEquals(60, event5x5?.scrambleLength)

            val event6x6 = populatedEventService.findEventById("6x6")
            assertEquals(moves6x6, event6x6?.possibleMoves)
            assertEquals(80, event6x6?.scrambleLength)

            val event7x7 = populatedEventService.findEventById("7x7")
            assertEquals(moves7x7, event7x7?.possibleMoves)
            assertEquals(100, event7x7?.scrambleLength)
        }

        @Test
        fun `calling load multiple times replaces existing list rather than duplicating events`() {
            assertEquals(8, populatedEventService.getEvents().size)
            populatedEventService.load()
            assertEquals(8, populatedEventService.getEvents().size)
        }
    }

    @Nested
    inner class GetEvents {
        @Test
        fun `getEvents returns an empty list before load is called`() {
            assertTrue(emptyEventService.getEvents().isEmpty())
        }

        @Test
        fun `getEvents returns all 8 events in order when populated`() {
            val events = populatedEventService.getEvents()

            assertEquals(8, events.size)
            assertEquals(
                listOf(
                    "2x2",
                    "3x3",
                    "3x3 Blindfolded",
                    "3x3 One Handed",
                    "4x4",
                    "5x5",
                    "6x6",
                    "7x7",
                ),
                events.map { it.id },
            )
        }
    }

    @Nested
    inner class FindEvents {
        @Test
        fun `findEventById returns the matching event when it exists`() {
            val found = populatedEventService.findEventById("6x6")

            assertNotNull(found)
            assertEquals("6x6", found?.id)
            assertEquals(moves6x6, found?.possibleMoves)
            assertEquals(80, found?.scrambleLength)
        }

        @Test
        fun `findEventById returns null when id does not exist in populated service`() {
            assertNull(populatedEventService.findEventById("Pyraminx"))
        }

        @Test
        fun `findEventById returns null when service is empty`() {
            assertNull(emptyEventService.findEventById("3x3"))
        }

        @Test
        fun `findEventById is case sensitive`() {
            assertNull(populatedEventService.findEventById("3x3 blindfolded"))
        }
    }
}
