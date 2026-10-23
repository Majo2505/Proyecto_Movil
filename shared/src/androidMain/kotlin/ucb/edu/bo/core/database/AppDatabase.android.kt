package ucb.edu.bo.core.database

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

fun createAppDatabase(context: Context): AppDatabase {
    val appContext = context.applicationContext
    val file = appContext.getDatabasePath("breaku.db")
    return Room.databaseBuilder<AppDatabase>(context = appContext, name = file.absolutePath)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
