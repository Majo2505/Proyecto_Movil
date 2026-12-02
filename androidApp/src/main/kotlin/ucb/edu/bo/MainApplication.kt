package ucb.edu.bo

import android.app.Application
import ucb.edu.bo.di.initKoinAndroid
import ucb.edu.bo.scheduler.SyncScheduler

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoinAndroid(this)
        val scheduler = SyncScheduler(this)
        scheduler.schedulePeriodicalSync()
        scheduler.syncNow()
    }
}
