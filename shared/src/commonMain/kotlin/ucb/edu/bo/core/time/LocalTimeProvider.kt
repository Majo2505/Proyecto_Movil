package ucb.edu.bo.core.time

data class LocalMoment(val dayOfWeek: Int, val minuteOfDay: Int, val dayOfYear: Int = 1)

interface LocalTimeProvider {
    fun now(): LocalMoment
}
