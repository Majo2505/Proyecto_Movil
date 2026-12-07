package ucb.edu.bo.core.time

import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSCalendarUnitWeekday
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate

class IosLocalTimeProvider : LocalTimeProvider {
    override fun now(): LocalMoment {
        val components = NSCalendar.currentCalendar.components(
            NSCalendarUnitWeekday or NSCalendarUnitHour or NSCalendarUnitMinute,
            fromDate = NSDate(),
        )
        val dayOfWeek = (components.weekday.toInt() + 5) % 7 + 1
        val minuteOfDay = components.hour.toInt() * 60 + components.minute.toInt()
        val dayOfYear = NSCalendar.currentCalendar.ordinalityOfUnit(
            NSCalendarUnitDay,
            inUnit = NSCalendarUnitYear,
            forDate = NSDate(),
        ).toInt()
        return LocalMoment(dayOfWeek, minuteOfDay, dayOfYear)
    }
}
