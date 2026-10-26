package ucb.edu.bo.schedule

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import ucb.edu.bo.core.time.LocalMoment
import ucb.edu.bo.schedule.domain.model.ClassSession
import ucb.edu.bo.schedule.domain.model.ScheduleStatus
import ucb.edu.bo.schedule.domain.model.TimelineItem
import ucb.edu.bo.schedule.domain.model.computeStatus
import ucb.edu.bo.schedule.domain.model.dayTimeline
import ucb.edu.bo.schedule.domain.model.formatTime
import ucb.edu.bo.schedule.domain.model.overlaps
import ucb.edu.bo.schedule.domain.model.parseTime

private fun lesson(id: Long, name: String, day: Int, start: String, end: String) = ClassSession(
    id = id,
    name = name,
    room = "A1",
    dayOfWeek = day,
    startMinute = requireNotNull(parseTime(start)),
    endMinute = requireNotNull(parseTime(end)),
)

private fun at(day: Int, time: String) = LocalMoment(day, requireNotNull(parseTime(time)))

class ScheduleCalculatorTest {

    private val monday = listOf(
        lesson(1, "Cálculo", 1, "08:00", "09:30"),
        lesson(2, "Móvil", 1, "10:30", "12:00"),
    )

    @Test
    fun parseTimeAceptaHorasValidasYRechazaInvalidas() {
        assertEquals(510, parseTime("08:30"))
        assertEquals(0, parseTime(" 0:00 "))
        assertNull(parseTime("24:00"))
        assertNull(parseTime("8.30"))
        assertNull(parseTime("abc"))
        assertEquals("07:05", formatTime(425))
    }

    @Test
    fun sinClasesDevuelveNoClasses() {
        assertEquals(ScheduleStatus.NoClasses, computeStatus(emptyList(), at(1, "10:00")))
    }

    @Test
    fun entreDosClasesCalculaLaBrechaYElAvance() {
        val status = computeStatus(monday, at(1, "10:00"))

        assertEquals(ScheduleStatus.Gap(30, "Móvil", "10:30", 0.5f), status)
    }

    @Test
    fun antesDeLaPrimeraClaseLaBrechaEmpiezaEnCero() {
        val status = computeStatus(monday, at(1, "07:00")) as ScheduleStatus.Gap

        assertEquals(60, status.freeMinutes)
        assertEquals(0f, status.progress)
    }

    @Test
    fun duranteUnaClaseDevuelveInClass() {
        val status = computeStatus(monday, at(1, "09:00"))

        assertEquals(ScheduleStatus.InClass("Cálculo", "A1", "09:30", 30), status)
    }

    @Test
    fun despuesDeLaUltimaClaseOEnUnDiaSinClasesDevuelveDayFinished() {
        assertEquals(ScheduleStatus.DayFinished, computeStatus(monday, at(1, "13:00")))
        assertEquals(ScheduleStatus.DayFinished, computeStatus(monday, at(2, "09:00")))
    }

    @Test
    fun timelineIntercalaLasBrechasEntreClases() {
        val timeline = dayTimeline(monday.reversed(), 1)

        assertEquals(3, timeline.size)
        assertEquals(TimelineItem.Free(570, 630), timeline[1])
        assertEquals(60, (timeline[1] as TimelineItem.Free).minutes)
    }

    @Test
    fun overlapsDetectaCrucesSoloElMismoDia() {
        assertTrue(overlaps(lesson(0, "Nueva", 1, "09:00", "10:00"), monday))
        assertFalse(overlaps(lesson(0, "Nueva", 1, "09:30", "10:30"), monday))
        assertFalse(overlaps(lesson(0, "Nueva", 2, "09:00", "10:00"), monday))
    }
}
