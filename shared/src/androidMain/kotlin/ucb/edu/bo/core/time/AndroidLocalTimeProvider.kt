package ucb.edu.bo.core.time

import java.util.Calendar

class AndroidLocalTimeProvider : LocalTimeProvider {
    override fun now(): LocalMoment {
        val calendar = Calendar.getInstance()
        val dayOfWeek = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1
        val minuteOfDay = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        return LocalMoment(dayOfWeek, minuteOfDay, calendar.get(Calendar.DAY_OF_YEAR))
    }
}
