package ucb.edu.bo.core.time

data class LocalMoment(val dayOfWeek: Int, val minuteOfDay: Int)

interface LocalTimeProvider {
    fun now(): LocalMoment
}
