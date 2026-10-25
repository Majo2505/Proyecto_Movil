package ucb.edu.bo.core.database

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import ucb.edu.bo.discover.data.dao.EventDao
import ucb.edu.bo.discover.data.entity.EventEntity
import ucb.edu.bo.places.data.dao.PlaceDao
import ucb.edu.bo.places.data.entity.PlaceEntity
import ucb.edu.bo.schedule.data.dao.ClassSessionDao
import ucb.edu.bo.schedule.data.entity.ClassSessionEntity
import ucb.edu.bo.social.data.dao.ActivityDao
import ucb.edu.bo.social.data.entity.ActivityEntity
import ucb.edu.bo.suggestions.data.dao.SuggestionDao
import ucb.edu.bo.suggestions.data.entity.SuggestionEntity

@Database(
    entities = [
        SuggestionEntity::class,
        PlaceEntity::class,
        EventEntity::class,
        ActivityEntity::class,
        ClassSessionEntity::class,
    ],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun suggestionDao(): SuggestionDao

    abstract fun placeDao(): PlaceDao

    abstract fun eventDao(): EventDao

    abstract fun activityDao(): ActivityDao

    abstract fun classSessionDao(): ClassSessionDao
}

@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
