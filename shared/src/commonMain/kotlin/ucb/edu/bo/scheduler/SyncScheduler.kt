package ucb.edu.bo.scheduler

expect class SyncScheduler(context: Any?) {
    fun schedulePeriodicalSync()
    fun syncNow()
}
