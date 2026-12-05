@file:Suppress("NO_ACTUAL_FOR_EXPECT", "EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package ucb.edu.bo.core.database

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import ucb.edu.bo.discover.data.dao.EventDao
import ucb.edu.bo.discover.data.entity.EventEntity
import ucb.edu.bo.mood.data.dao.MoodEntryDao
import ucb.edu.bo.mood.data.entity.MoodEntryEntity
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
        MoodEntryEntity::class,
    ],
    version = 3,
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3)],
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun suggestionDao(): SuggestionDao

    abstract fun placeDao(): PlaceDao

    abstract fun eventDao(): EventDao

    abstract fun activityDao(): ActivityDao

    abstract fun classSessionDao(): ClassSessionDao

    abstract fun moodEntryDao(): MoodEntryDao
}

expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
